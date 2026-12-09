package io.github.initdv.lectura

import kotlin.math.PI
import kotlin.math.sin

/**
 * Réactions à la ponctuation et coups d'œil — copiés de `character.js`,
 * **durées et amplitudes à l'identique**.
 *
 * Deux idées simples que le portage avait perdues :
 *  - **la ponctuation se voit** : un « ? » lève les sourcils 550 ms, un
 *    « ! » fait un petit sursaut 260 ms, des points de suspension
 *    détournent le regard 700 ms, une virgule incline la tête 220 ms.
 *    Aucun effet sur la voix ni sur la bouche — l'ancien y tenait ;
 *  - **le regard vit** : toutes les 2,2 à 5,7 s, un coup d'œil de 0,45 à
 *    1,15 s. Pendant la parole, il va vers l'interlocuteur (à droite) ;
 *    au repos, au hasard. C'est ce qui empêche le regard fixe de robot.
 */
object Reactions {

    /** Durées des réactions de ponctuation (ms), table `DUREES` de l'ancien. */
    val DUREES: Map<String, Long> = mapOf(
        "interro" to 550L,
        "excla" to 260L,
        "suspens" to 700L,
        "virgule" to 220L,
    )

    /** Ce que la ponctuation ajoute à la pose, à un instant donné. */
    data class Effet(
        /** Sourcils (px, négatif = levé) — « ? ». */
        val sourcils: Double = 0.0,
        /** Déplacement vertical du corps — « ! ». */
        val corpsY: Double = 0.0,
        /** Regard — « … ». */
        val gazeX: Double = 0.0,
        val gazeY: Double = 0.0,
        /** Inclinaison de tête — « , ». */
        val headR: Double = 0.0,
        /** Déplacement vertical de tête — « ? ». */
        val headY: Double = 0.0,
    ) {
        val estNul: Boolean
            get() = sourcils == 0.0 && corpsY == 0.0 && gazeX == 0.0 &&
                gazeY == 0.0 && headR == 0.0 && headY == 0.0
    }

    /**
     * Nature du signe qui suit [texte] : « ? », « ! », « … » ou « , ».
     * [null] si la phrase ne se termine par aucun signe marquant.
     */
    fun signeDe(texte: String): String? {
        val t = texte.trimEnd()
        if (t.isEmpty()) return null
        return when {
            t.endsWith("…") || t.endsWith("...") -> "suspens"
            t.endsWith("?") -> "interro"
            t.endsWith("!") -> "excla"
            t.endsWith(",") || t.endsWith(";") || t.endsWith(":") -> "virgule"
            else -> null
        }
    }

    /**
     * Réactions lues dans le texte : une par signe de ponctuation, à
     * l'instant où le mot qui le porte finit d'être dit. Dans l'ancien,
     * c'était la boucle de lecture qui appelait `reagir()` ; ici le plan
     * est calculé d'avance, ce qui rend la scène reproductible (et l'export
     * identique à l'écran).
     *
     * La ponctuation est lue sur les **jetons** du texte, pas sur le mot
     * nettoyé : `SimulateurParole` retire les signes de `Mot.texte`.
     */
    fun plan(texte: String, dureeMs: Long): List<Reaction> {
        val p = SimulateurParole(texte)
        if (p.dureeMs <= 0L) return emptyList()
        val echelle = if (dureeMs > 0L) dureeMs.toDouble() / p.dureeMs else 1.0
        val jetons = Regex("\\S+").findAll(texte).map { it.value }.toList()
        val out = mutableListOf<Reaction>()
        p.mots.forEachIndexed { i, mot ->
            val jeton = jetons.getOrNull(i) ?: return@forEachIndexed
            val signe = signeDe(jeton) ?: return@forEachIndexed
            val fin = (mot.finMs * echelle).toLong()
            // La réaction commence à la fin du mot : c'est le silence qui
            // suit la ponctuation qui la rend lisible.
            out += Reaction(signe, fin, fin + DUREES.getValue(signe))
        }
        return out
    }

    /** Une réaction sur la ligne de temps (ms). */
    data class Reaction(val type: String, val debutMs: Long, val finMs: Long)

    /** Effet de la réaction active à [tMs] (nul s'il n'y en a pas). */
    fun effet(reactions: List<Reaction>, tMs: Long, k: Double): Effet {
        val r = reactions.firstOrNull { tMs >= it.debutMs && tMs < it.finMs } ?: return Effet()
        val u = (tMs - r.debutMs).toDouble() / (r.finMs - r.debutMs).coerceAtLeast(1L)
        val env = sin(u * PI)
        return when (r.type) {
            "interro" -> Effet(sourcils = -16 * env * k, headY = -3 * env * k)
            "excla" -> Effet(corpsY = -4 * env * k)
            "suspens" -> Effet(gazeX = -2.5 * env * k, gazeY = -2 * env * k)
            "virgule" -> Effet(headR = 2.5 * env * k)
            else -> Effet()
        }
    }

    /**
     * Coups d'œil : le regard ne reste jamais fixe. Port de la boucle
     * `nextCoup` de l'ancien — première impulsion vers 1,5 s, puis un
     * coup d'œil de 0,45 à 1,15 s toutes les 2,2 à 5,7 s.
     */
    class Regard(private val reduced: Boolean = false, private val graine: Int = 0) {
        private var prochainMs = 1500L
        private var coupX = 0.0
        private var coupY = 0.0
        private var finMs = 0L
        private var tirage = 0

        /** Avance jusqu'à [tMs] ; [parle] 0..1 décide de la direction. */
        fun avancer(tMs: Long, parle: Double) {
            if (reduced) return
            if (tMs > prochainMs) {
                tirage++
                if (parle > 0.5) {
                    // Vers l'interlocuteur, à droite.
                    coupX = 4.5
                    coupY = 1.0
                } else {
                    coupX = (GestesParasites.hasard(tirage * 2, graine) - 0.5) * 6
                    coupY = (GestesParasites.hasard(tirage * 2 + 1, graine) - 0.5) * 3
                }
                finMs = tMs + 450L + (GestesParasites.hasard(tirage * 3, graine) * 700).toLong()
                prochainMs = finMs + 2200L + (GestesParasites.hasard(tirage * 4, graine) * 3500).toLong()
            }
        }

        /** Position visée du regard (px) à [tMs]. */
        fun cible(tMs: Long): Pair<Double, Double> =
            if (tMs < finMs) coupX to coupY else 0.0 to 0.0
    }
}
