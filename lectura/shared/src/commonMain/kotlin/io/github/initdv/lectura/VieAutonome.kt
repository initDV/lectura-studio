package io.github.initdv.lectura

import kotlin.math.floor
import kotlin.math.max
import kotlin.math.sin

/**
 * Catégorie 1 — vie autonome du personnage : les comportements qui ne
 * dépendent pas du texte (repos, ennui, fatigue, micro-mouvements).
 *
 * Le moteur v1.1.6 fournit déjà la base permanente (respiration3,4 s,
 * clignements irréguliers, regard qui erre, transferts de poids, main à la
 * hanche) : ce module ajoute ce qu'un cycle figé ne peut pas connaître —
 * un **état** (ennui, fatigue) et des **événements rares** (soupir,
 * agitation des pieds) déclenchés par le silence.
 *
 * Fondements (détails et sources dans `RECHERCHE-COMPORTEMENTS.md`) :
 *  - les couches de vie doivent être indépendantes et de cycles
 *    désynchronisés (ExodeUI, MoCap Online) ;
 *  - adaptateurs d'Ekman : un silence prolongé produit des gestes
 *    auto-directs — soupir, regard qui s'égare, pieds qui s'agitent ;
 *  - la fatigue étale la posture et ralentit clignements et transferts
 *    (« tired idle » des guides d'idle).
 *
 * Toutes les sorties sont des **deltas additives** posées sur la pose du
 * moteur. À [NEUTRE] les deltas sont exactement nuls : les références du
 * banc (repos v1.1.6) restent touchées à zéro pixel.
 */
data class VieAutonome(
    /** Ennui0..1 : croît dans le silence prolongé, retombe dès la parole. */
    val ennui: Float = 0f,
    /** Fatigue de fond0..1 (1.3 ; la catégorie3 l'alimentera par l'humeur). */
    val fatigue: Float = 0f,
) {
    companion object {
        /** Pas de vie autonome — pose de référence strictement inchangée. */
        val NEUTRE = VieAutonome()

        /** Silence avant que l'ennui ne commence (spec : « une à deux secondes »). */
        const val GRACE_SILENCE_MS = 1_500L
        /** Silence supplémentaire pour atteindre l'ennui plein (1,0). */
        const val MONTEE_ENNUI_MS = 3_500L
        /** Silence au-delà duquel une fatigue autonome s'installe (plafond0,35). */
        const val SEUIL_FATIGUE_MS = 30_000L
        /** Atteinte du plafond de fatigue autonome :150 s de silence en plus. */
        const val MONTEE_FATIGUE_MS = 150_000L
        /** Plafond de la fatigue autonome — la catégorie3 pourra pousser plus loin. */
        const val FATIGUE_AUTO_MAX = 0.35f

        /**
         * État de vie après [silenceMs] de silence (0 = la parole vient de
         * reprendre). [fatigue] est la fatigue de fond du projet (étape3) ;
         * un silence qui traîne en ajoute une autonome, sans aucun mot
         * déclencheur (spec1.3).
         */
        fun deSilence(silenceMs: Long, fatigue: Float = 0f): VieAutonome {
            val brut = (silenceMs - GRACE_SILENCE_MS).toDouble() / MONTEE_ENNUI_MS
            val ennui = brut.coerceIn(0.0, 1.0).toFloat()
            val auto = ((silenceMs - SEUIL_FATIGUE_MS).coerceAtLeast(0L)
                .toDouble() / MONTEE_FATIGUE_MS)
                .coerceAtMost(FATIGUE_AUTO_MAX.toDouble())
            val fat = max(fatigue.coerceIn(0f, 1f), auto.toFloat())
            return VieAutonome(ennui = ennui, fatigue = fat)
        }
    }
}

/**
 * Deltas additives de la vie autonome, dans les champs de la pose du
 * moteur v1.1.6 (`AichaMotion.Pose` côté Android, [PoseRepos] au bureau).
 * [t] : secondes sur l'horloge de la pose (scène en direct, ou instant
 * figé de l'export).
 */
data class DeltaVie(
    val breath: Double = 0.0,
    val weight: Double = 0.0,
    val settle: Double = 0.0,
    val hip: Double = 0.0,
    val chest: Double = 0.0,
    val torse: Double = 0.0,
    val neck: Double = 0.0,
    val tilt: Double = 0.0,
    val yaw: Double = 0.0,
    val pitch: Double = 0.0,
    val gazeX: Double = 0.0,
    val gazeY: Double = 0.0,
    val blink: Double = 0.0,
    val flexL: Double = 0.0,
    val flexR: Double = 0.0,
    /** Pitch du pied gauche (degrés, >0 = talon qui se lève). */
    val talonL: Double = 0.0,
    /** Pitch du pied droit (idem) — chaussure bascule au bureau, `stepR` au téléphone. */
    val talonR: Double = 0.0,
    /** Pulsation du pied qui s'agite,0..1 (bassin, hanche). */
    val pulsation: Double = 0.0,
    /** Main qui frôle la cuisse,0..1 — auto-contact d'un ennui installé. */
    val mainVetement: Double = 0.0,
    /** Masse des bras, degrés d'épaule (fatigue : gestes plus lourds, 1.3). */
    val brasLourd: Double = 0.0,
)

/**
 * Bornes de la pose, réappliquées après deltas. Ce sont **celles du
 * moteur v1.1.6** (`AichaMotion.pose`) : le maillage du personnage est
 * habillé pour ces limites, les dépasser déforme la peau. L'ennui et la
 * fatigue saturent donc à ces bornes plutôt que de les franchir.
 */
internal object BornesVie {
    const val TORSE = 33.0
    const val YAW = 19.0
    const val PITCH = 13.0
    const val GAZE_X = 1.8
}

/**
 * Enveloppe du soupir0..~1,6 : déclenchée par l'ennui installé (≥0,35),
 * toutes les14 à19 s environ (durée tirée par fenêtre — jamais deux fois
 * le même rythme, l'irrégularité contrôlée de la recherche), avec une
 * montée d'épaules de0,5 s puis une retombée de2 s. La fatigue
 * l'amplifie et le rapproche (« soupirs plus marqués et plus fréquents »).
 */
internal fun soupirA(ennui: Double, fatigue: Double, t: Double): Double {
    // L'ennui fait soupirer ; la fatigue aussi, sans attendre l'ennui
    // (spec1.3 : « soupirs plus marqués et plus fréquents ») — mais un
    // peu moins souvent seule (0,75 de poids).
    val intensite = max(ennui, 0.75 * fatigue)
    if (intensite < 0.35) return 0.0
    val phase = phaseFenetre(t, 14.0 - 4.0 * fatigue, 5.0)
    val amplitude = (1.0 + 0.6 * fatigue).coerceAtMost(1.6)
    return pulse(phase, 0.0, 0.5, 0.7, 2.0) *
        smooth(0.35, 0.7, intensite) * amplitude
}

/**
 * Enveloppe des bourdes de pieds0..1 : adaptateurs d'impatience, seuil
 * d'ennui marqué (≥0,55), fenêtres de2,6 à3,6 s.
 */
internal fun agitationA(ennui: Double, t: Double): Double {
    if (ennui < 0.55) return 0.0
    val phase = phaseFenetre(t + 40.0, 2.6, 1.0) // décalé du soupir : jamais synchrones
    return pulse(phase, 0.0, 0.08, 0.2, 0.55) * smooth(0.55, 0.8, ennui)
}

/** Phase dans des fenêtres de durée irrégulière (hash déterministe du cycle). */
private fun phaseFenetre(t: Double, base: Double, plage: Double): Double {
    var debut = 0.0
    var i = 0
    while (i < 10_000) {
        val duree = base + plage * hash01(i)
        if (t < debut + duree) return t - debut
        debut += duree
        i++
    }
    return t - debut
}

/** Tirage déterministe0..1 (type hash GLSL) — reproductible aux tests et à l'export. */
private fun hash01(i: Int): Double {
    val x = sin(i * 12.9898 + 78.233) * 43758.5453
    return x - floor(x)
}

/**
 * Les deltas de la vie autonome à l'instant [t] (secondes).
 *
 * Signes calés sur les fenêtres du moteur : `pitch` + = tête en avant,
 * `settle` + = bassin qui s'enfonce, `gazeY` + = iris vers le bas,
 * `breath` + = souffle qui monte. Chaque terme est proportionnel à
 * ennui/fatigue/soupir/agitation — d'où des deltas **exactement nuls**
 * pour [VieAutonome.NEUTRE].
 */
fun VieAutonome.deltas(t: Double): DeltaVie {
    val e = ennui.toDouble()
    val f = fatigue.toDouble()
    if (e <= 0.0 && f <= 0.0) return DeltaVie()

    val s = soupirA(e, f, t)
    val a = agitationA(e, t)

    // — Ennui : posture qui se tasse, regard qui baisse puis erre (1.2).
    val torse = 3.2 * e + 1.6 * f
    val pitch = 2.6 * e + 2.2 * f + 1.4 * s
    val neck = 1.3 * e + 0.9 * f
    // Coup de talon : le bassin s'enfonce d'un tiers de pixel et la hanche
    // contre-tourne — assez pour lire l'impatience sans casser la ligne.
    val settle = 1.0 * e + 0.9 * f + 0.6 * s + 0.35 * a
    val gazeY = 0.55 * e + 0.30 * f + 0.45 * s
    // Regard qui s'égare de côté et revient (lent, jamais mécanique).
    val gazeX = 0.45 * e * sin(t * 0.63)
    // Tête qui suit le regard très légèrement (silhouette !) et penche
    // en fatigue, avec une respiration latérale irrégulière.
    val yaw = 1.8 * e * sin(t * 0.29)
    val tilt = 1.1 * f * (0.6 + 0.4 * sin(t * 0.37)) + 0.7 * s
    // Transfert de poids : lent en fatigue (~15 s), irrégulier en ennui
    // (~8 s). Contre-point de hanche −0,35 : couplage v1.1.6.
    val weight = 1.4 * e * sin(t * 0.79 + 1.7) + 1.6 * f * sin(t * 0.41)
    val hip = -0.35 * weight + 0.40 * a * sin(t * 9.0)
    // Soupir : épaules qui montent puis retombent ; fatigue = souffle plus
    // lent et plus ample (période ~7 s contre3,4 s au repos).
    val breath = 2.8 * s + 1.1 * f * sin(t * 0.9)
    // Clignements plus lents et plus longs en fatigue (0,42 s /5,2 s).
    val blink = f * pulse(t % 5.2, 0.0, 0.16, 0.24, 0.45)
    // Bras plus lourds (1.3) : le coude cède et l'épaule tombe un peu —
    // gestes plus bas, moins amples, sans sortir des bornes du moteur.
    val flexL = 3.0 * f
    val flexR = 3.0 * f
    val brasLourd = 1.6 * f
    // Pieds qui s'agitent (adaptateurs d'impatience d'Ekman) : un talon
    // qui se lève et retombe par petits coups, côté qui alterne lentement
    // (les deux pieds ne battent jamais ensemble). Téléphone : `stepL/stepR`
    // lèvent vraiment le talon. Bureau : le SVG n'a pas de jambe — le coup
    // se lit dans la silhouette par `pulsation` (bassin qui s'enfonce).
    val cote = sin(t * 0.5)
    val fouille = a * (0.55 + 0.45 * sin(t * 7.1))
    val talonR = max(0.0, cote) * 7.0 * fouille
    val talonL = max(0.0, -cote) * 7.0 * fouille
    // Frôlement de la cuisse (1.2) : une fois toutes les19 à25 s environ,
    // lent — la main glisse le long de la jambe, sans jamais quitter le
    // corps. Extinction sous le demi-ennui : off au repos comme en parole.
    val vetement = pulse(phaseFenetre(t + 77.0, 19.0, 6.0), 0.0, 0.6, 1.1, 1.8) *
        smooth(0.5, 0.9, e)

    return DeltaVie(
        breath = breath,
        weight = weight,
        settle = settle,
        hip = hip,
        chest = 0.55 * e,
        torse = torse,
        neck = neck,
        tilt = tilt,
        yaw = yaw,
        pitch = pitch,
        gazeX = gazeX,
        gazeY = gazeY,
        blink = blink,
        flexL = flexL,
        flexR = flexR,
        talonL = talonL,
        talonR = talonR,
        pulsation = a,
        mainVetement = vetement,
        brasLourd = brasLourd,
    )
}
