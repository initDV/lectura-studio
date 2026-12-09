package io.github.initdv.lectura

import kotlin.math.max
import kotlin.math.min

/**
 * Catégorie3 — les sentiments, en deux couches qui **se combinent**.
 *
 * 1. [HumeurDeFond] : l'humeur autonome, présente même sans mot déclencheur
 *    (3.1). Elle colore tout — la posture, la fatigue, l'ennui de la
 *    catégorie1 — sur une fenêtre longue et une amplitude basse.
 * 2. [EmotionTexte] : l'émotion ponctuelle, déclenchée par le contenu
 *    (3.2). Courte, plus forte, elle s'ajoute à l'humeur sans l'écraser.
 *
 * Fondements (sources dans `RECHERCHE-COMPORTEMENTS.md`) :
 *  - **Plutchik** : une émotion a une intensité (ennui → dégoût) et deux
 *    émotions voisines se composent en dyade (joie + confiance) ;
 *  - **Russell (circumplex)** : valence × éveil — une humeur est un point
 *    du plan, une émotion ponctuelle un déplacement sur ce même plan : les
 *    additionner est exactement la combinaison demandée (« un peu fatigué
 *    + content sur une bonne nouvelle ») ;
 *  - **Ibañez** : chaque émotion a une signature de posture (tristesse =
 *    penché et lent ; joie = vertical et détendu ; surprise = haut du
 *    corps) — d'où les quatre deltas de corps ci-dessous.
 *
 * Les visages sont ceux du catalogue du moteur (`expressions.json`, 37
 * profils) : aucune expression n'est inventée.
 */
enum class HumeurDeFond(
    val libelle: String,
    /** Plaisir −1..1 (valence de Russell). */
    val valence: Double,
    /** Éveil −1..1 (arousal de Russell). */
    val arousal: Double,
    /** Part de fatigue qu'elle installe dans la catégorie1 (0..1). */
    val fatigue: Double = 0.0,
    /** Part d'ennui qu'elle installe dans la catégorie1 (0..1). */
    val ennui: Double = 0.0,
    /** Profil de visage de fond (`expressions.json`) — « neutre » = aucun. */
    val visage: String = "neutre",
) {
    /** Neutre détendu (3.1) : la base de la scène. */
    Detendu("Détendue", 0.35, -0.25, visage = "apaise"),

    /** Légèrement fatigué (3.1) : épaules basses, souffle lent. */
    Fatigue("Un peu fatiguée", -0.15, -0.55, fatigue = 0.55, visage = "fatigue"),

    /** Légèrement ennuyé / en attente (3.1). */
    Ennui("En attente", -0.25, -0.45, ennui = 0.45, visage = "ennuye"),

    /** De bonne humeur calme (3.1) : sourire de fond, sans excès. */
    BonneHumeur("De bonne humeur", 0.6, 0.05, visage = "content"),

    /** Légèrement concentré / sérieux (3.1) : regard stable, sourcils bas. */
    Concentre("Concentrée", 0.0, 0.35, visage = "concentre"),
}

/**
 * Une émotion ponctuelle, lue dans le texte (3.2). Le [visage] est celui
 * du catalogue ; [valence]/[arousal] servent à la combinaison avec
 * l'humeur de fond.
 */
data class EmotionTexte(
    val visage: String,
    val force: Double,
    val valence: Double,
    val arousal: Double,
) {
    companion object {
        /**
         * Émotions et marqueurs français. Les familles reprennent et
         * enrichissent la liste du catalogue : content/soulagé, curieux,
         * pensif/sceptique, enthousiaste, tendre, surpris, gêné, triste.
         */
        private class Famille(
            val visage: String,
            val valence: Double,
            val arousal: Double,
            vararg mots: String,
        ) {
            val motif = Regex(
                """(?:^|[^\p{L}])(?:""" + mots.joinToString("|") + """)(?![\p{L}])""",
                RegexOption.IGNORE_CASE,
            )
        }

        private val FAMILLES = listOf(
            Famille(
                "content", 0.8, 0.15,
                "bravo", "génial", "genial", "parfait", "super", "merci",
                "réussi", "reussi", "réussite", "reussite", "bien joué",
                "bien joue", "ça marche", "ca marche", "content", "heureux",
                "heureuse", "soulagé", "soulage", "enfin",
            ),
            Famille(
                "enthousiaste", 0.9, 0.7,
                "fantastique", "extraordinaire", "formidable", "magnifique",
                "incroyable", "wow", "waouh", "trop bien", "excellent",
                "quel bonheur", "génialissime", "exceptionnel",
            ),
            Famille(
                "curieux", 0.3, 0.45,
                "curieux", "curieuse", "tiens", "ah bon", "vraiment",
                "intéressant", "interessant", "dis-moi", "dis moi",
                "comment ça", "comment ca", "pourquoi",
            ),
            Famille(
                "surpris", 0.1, 0.85,
                "surprise", "surpris", "surprise", "étonnant", "etonnant",
                "inattendu", "soudain", "tout à coup", "tout a coup",
                "oh là", "oh la", "sans blague",
            ),
            Famille(
                "pensif", -0.05, -0.1,
                "pensif", "pensive", "je réfléchis", "je reflechis",
                "voyons", "hmm", "peut-être", "peut-etre", "sans doute",
                "doute", "sceptique", "pas sûr", "pas sur",
            ),
            Famille(
                "tendre", 0.55, -0.15,
                "tendre", "doucement", "mon ami", "mon amie", "câlin",
                "calin", "affectueux", "avec le cœur", "avec le coeur",
                "prends soin", "gentil", "gentille",
            ),
            Famille(
                "gene", -0.25, 0.35,
                "gêné", "gene", "gênant", "genant", "désolé", "desole",
                "pardon", "excuse", "oups", "erreur", "zut",
            ),
            Famille(
                "triste", -0.7, -0.35,
                "triste", "tristesse", "dommage", "hélas", "helas",
                "malheureux", "pénible", "penible", "c'est dur",
                "c est dur", "perdu", "regret",
            ),
        )

        /** L'émotion la plus présente dans [texte], ou null. */
        fun de(texte: String): EmotionTexte? {
            if (texte.isBlank()) return null
            var meilleure: EmotionTexte? = null
            var meilleurScore = 0
            for (f in FAMILLES) {
                val score = f.motif.findAll(texte).count()
                if (score > meilleurScore) {
                    meilleurScore = score
                    meilleure = EmotionTexte(f.visage, 0.0, f.valence, f.arousal)
                }
            }
            val m = meilleure ?: return null
            // Force : une occurrence donne une émotion lisible mais pas
            // théâtrale ; les répétitions montent jusqu'à 1 (Plutchik :
            // l'intensité est une dimension à part entière).
            val force = min(1.0, 0.55 + 0.25 * (meilleurScore - 1))
            return m.copy(force = force)
        }
    }
}

/**
 * L'état affectif complet : humeur de fond + émotion du texte, et la
 * règle de combinaison (jamais d'écrasement).
 */
data class EtatAffectif(
    val humeur: HumeurDeFond = HumeurDeFond.Detendu,
    val emotion: EmotionTexte? = null,
) {
    /**
     * Valence et éveil combinés, **mesurés depuis l'état de repos**
     * (détendue = zéro) : c'est ce qui permet à `NEUTRE` de ne rien
     * déplacer dans la pose (références du banc).
     *
     * Pondération : l'humeur de fond colore (0,6), l'émotion ponctuelle
     * s'impose (0,85) — une personne détendue qui annonce une mauvaise
     * nouvelle est triste, pas « un peu moins détendue » (Plutchik : le
     * sentiment présent domine la teinte de fond, sans l'effacer).
     */
    val valence: Double
        get() = borne(
            (humeur.valence - HumeurDeFond.Detendu.valence) * 0.6 +
                (emotion?.valence ?: 0.0) * 0.85,
        )

    val arousal: Double
        get() = borne(
            (humeur.arousal - HumeurDeFond.Detendu.arousal) * 0.6 +
                (emotion?.arousal ?: 0.0) * 0.7,
        )

    /**
     * Force de l'expression au visage : l'humeur n'impose qu'un fond doux
     * (0,45), l'émotion du texte monte plus haut — et les deux s'additionnent.
     */
    val forceVisage: Double
        get() = min(
            1.0,
            0.45 * if (humeur == HumeurDeFond.Detendu) 0.5 else 1.0 +
                (emotion?.force ?: 0.0) * 0.75,
        )

    /** Fatigue transmise à la catégorie1 : celle du projet, relevée par l'humeur. */
    fun fatigue(projet: Float): Float = max(projet, humeur.fatigue.toFloat()).coerceIn(0f, 1f)

    /** Ennui minimal transmis à la catégorie1 (en attente = déjà un peu las). */
    fun ennuiMinimal(): Float = humeur.ennui.toFloat()

    /**
     * Deltas de corps de l'émotion ponctuelle (Ibañez) : la joie redresse
     * et ouvre, la tristesse tasse et ferme, la surprise relève le haut du
     * corps, la gêne détourne. Bornés comme le moteur (pitch ≤ 2°).
     */
    fun corps(): DeltaEmotion = DeltaEmotion(
        chest = 1.2 * valence - 0.6 * max(0.0, -arousal),
        tilt = 0.9 * (emotion?.valence ?: 0.0) * -1.0,
        pitch = 1.2 * max(0.0, -valence),
        gazeY = 0.35 * max(0.0, -valence),
        sourire = valence,
        sourcils = max(0.0, arousal) * 0.5,
    )

    private fun borne(v: Double): Double = min(1.0, max(-1.0, v))

    companion object {
        val NEUTRE = EtatAffectif()
    }
}

/** Deltas de corps d'une émotion (unités du moteur : degrés et poids). */
data class DeltaEmotion(
    val chest: Double = 0.0,
    val tilt: Double = 0.0,
    val pitch: Double = 0.0,
    val gazeY: Double = 0.0,
    val sourire: Double = 0.0,
    val sourcils: Double = 0.0,
) {
    val estNul: Boolean
        get() = chest == 0.0 && tilt == 0.0 && pitch == 0.0 &&
            gazeY == 0.0 && sourire == 0.0 && sourcils == 0.0
}

/**
 * Nom d'expression du catalogue de l'ancien à poser pour un état affectif
 * — le pont entre la catégorie 3 (`Humeur.kt`) et les 38 expressions
 * recopiées de `expressions.js`.
 *
 * L'émotion du texte l'emporte sur l'humeur de fond (règle d'[EtatAffectif] :
 * le sentiment présent domine la teinte de fond). L'état [EtatAffectif.NEUTRE]
 * ne pose **aucune** expression : la pose de référence du banc reste exacte.
 */
fun expressionDeFond(etat: EtatAffectif): String {
    val emotion = etat.emotion ?: return if (etat.humeur == HumeurDeFond.Detendu) "" else etat.humeur.visage
    // Les visages du catalogue de l'ancien : « gene » (sans accent) est
    // l'orthographe de expressions.js.
    return when (emotion.visage) {
        "gene", "triste", "content", "surpris", "curieux",
        "pensif", "tendre", "enthousiaste" -> emotion.visage
        else -> etat.humeur.visage
    }
}
