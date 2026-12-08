package io.github.initdv.lectura

import kotlin.math.PI
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Les gestes (bloc2b.4) — port du moteur v1.1.6, prolongé par la
 * catégorie2 (`Intention.kt`).
 *
 * Table `GESTURES`, `acting()` et `hands()` d'`AichaMotion` : à chaque
 * cue (salut, question, nuance…), la pose gagne des termes de tête,
 * de torse et de bras. Le plan de cues vient du texte de la scène,
 * découpé en phrases — la moitié « planification » du moteur d'origine
 * (SpeechPlan, annotations de gestes, émotions) n'est pas portée : les
 * cues suivent les phrases et la durée de l'audio.
 *
 * Écarts assumés, à valider au téléphone :
 *  - bras = rotation d'épaule + poignet (le warp de manche du moteur
 *    n'est pas porté ; le coude suit par la même rotation) ;
 *  - jambes et marches hors périmètre (le repos debout suffit).
 */

/** Une cue : une fenêtre de geste sur la ligne de temps (secondes). */
data class CueGeste(
    val debut: Double,
    val fin: Double,
    val kind: String,
    /** −1 / +1 : le côté qui mène (comme `side` du moteur). */
    val cote: Int,
) {
    val duree: Double get() = fin - debut
}

/**
 * Table `AichaMotion.GESTURES` : [0] = paramètres de main
 * (épaule, coude, ouverture, poignet, pli, index, hanche),
 * [1] = tête (yaw, tilt, pitch, regard).
 */
private val GESTURES: Map<String, Array<DoubleArray>> = mapOf(
    "salut" to arrayOf(
        doubleArrayOf(16.0, 78.0, .94, 6.0, 0.0, 0.0, 0.0),
        doubleArrayOf(7.2, 3.1, -2.1, .17),
    ),
    "presente" to arrayOf(
        doubleArrayOf(7.0, 43.0, .90, 8.0, 0.0, 0.0, 0.0),
        doubleArrayOf(11.3, 4.1, 3.2, .55),
    ),
    "confie" to arrayOf(
        doubleArrayOf(0.0, 41.0, .66, -3.0, .77, 0.0, 0.0),
        doubleArrayOf(3.3, 5.1, 5.5, .11),
    ),
    "marque" to arrayOf(
        doubleArrayOf(5.0, 34.0, .82, 3.0, 0.0, 0.0, .9),
        doubleArrayOf(6.5, 2.7, 3.6, .18),
    ),
    "ouvre" to arrayOf(
        doubleArrayOf(6.0, 44.0, .90, 8.0, 0.0, .75, 0.0),
        doubleArrayOf(5.5, -3.9, -5.3, -.37),
    ),
    "hoche" to arrayOf(
        doubleArrayOf(),
        doubleArrayOf(3.2, 2.2, 11.8, .26),
    ),
    "nuance" to arrayOf(
        doubleArrayOf(0.0, 34.0, .67, -3.0, .66, .12, 0.0),
        doubleArrayOf(12.0, 4.2, -2.7, -.32),
    ),
    "question" to arrayOf(
        doubleArrayOf(4.0, 28.0, .68, 3.0, 0.0, .15, 0.0),
        doubleArrayOf(9.9, 7.1, -6.7, -.36),
    ),
    "accent" to arrayOf(
        doubleArrayOf(5.0, 36.0, .80, 3.0, 0.0, .22, 0.0),
        doubleArrayOf(7.2, -3.9, 7.1, .18),
    ),
    "illustre" to arrayOf(
        doubleArrayOf(8.0, 52.0, .98, 17.0, .10, 0.0, 0.0),
        doubleArrayOf(13.0, 3.6, 3.0, .53),
        doubleArrayOf(27.0, -4.4),
    ),
    "explique" to arrayOf(
        doubleArrayOf(9.0, 54.0, .98, 14.0, .08, .55, 0.0),
        doubleArrayOf(9.0, 3.1, 3.8, .37),
        doubleArrayOf(15.0, -3.1),
    ),
    "enumere" to arrayOf(
        doubleArrayOf(7.0, 50.0, .76, 9.0, .18, 0.0, .98),
        doubleArrayOf(6.0, 3.2, 6.1, .18),
        doubleArrayOf(11.0, -2.1),
    ),
    "compare" to arrayOf(
        doubleArrayOf(8.0, 60.0, .96, 17.0, .09, .98, 0.0),
        doubleArrayOf(15.0, 4.2, 4.4, .46),
        doubleArrayOf(23.0, 5.0),
    ),
    "rejouit" to arrayOf(
        doubleArrayOf(17.0, 77.0, .98, 11.0, .05, 1.0, 0.0),
        doubleArrayOf(9.0, -6.4, -8.3, -.48),
        doubleArrayOf(19.0, 3.5),
    ),
    "ecoute" to arrayOf(
        doubleArrayOf(),
        doubleArrayOf(15.2, 5.8, 6.6, .78),
    ),
)

// ------------------------------------------------------------ plan

/** Découpe le texte en cues, réparties sur [dureeMs] (audio ou estimation). */
fun planGestes(texte: String, dureeMs: Long): List<CueGeste> {
    val brut = texte.trim()
    if (brut.isEmpty()) return emptyList()

    // Phrases : coupure après ponctuation finale (esprit END du moteur).
    val phrases = mutableListOf<String>()
    val courante = StringBuilder()
    for (c in brut) {
        courante.append(c)
        if (c in ".!?;:…") {
            val t = courante.toString().trim()
            if (t.isNotEmpty()) phrases += t
            courante.clear()
        }
    }
    val reste = courante.toString().trim()
    if (reste.isNotEmpty()) phrases += reste
    if (phrases.isEmpty()) return emptyList()

    val duree = max(dureeMs,1_000L) / 1000.0
    val totalPoids = phrases.sumOf { max(it.length, 1).toDouble() }
    val debut = brut.take(44).lowercase()
    val salue = Regex("""(?:^|[^\p{L}])(?:bonjour|bonsoir|salut|coucou|hello|hi|hey)(?![\p{L}])""")
        .containsMatchIn(debut)

    val cues = mutableListOf<CueGeste>()
    var t =0.0
    var tour =0
    for ((i, phrase) in phrases.withIndex()) {
        val poids = max(phrase.length,1).toDouble() / totalPoids
        val fin = min(t + poids * duree, duree)
        val dureePhrase = fin - t
        if (dureePhrase <0.14) { t = fin; continue }

        // Catégorie2 : l'intention de la phrase (ponctuation puis contenu)
        // choisit le geste du moteur. La première phrase qui salue garde
        // le salut d'ouverture ; les phrases neutres tournent comme avant.
        val intention = if (i ==0 && salue) Intention.Salut else intentionDe(phrase)
        val kind = kindDe(intention, tour)
        val cote = if (tour %2 ==0)1 else -1
        // Respiration du geste : un humain ne gesticule pas à chaque
        // phrase. Une phrase neutre sur deux ne reçoit PAS de geste — elle
        // est dite en parlant, le corps tranquille (et, pendant ce temps,
        // le repos du moteur respire). Sans ces trous, les cues se
        // succédaient sans répit : le corps avait l'air de battre la
        // mesure, et aucune phrase ne se distinguait des autres.
        if (intention != Intention.Neutre || gesteDonne(tour)) {
            cues += CueGeste(t, fin, kind, cote)
            tour++
        }
        t = fin
    }
    return cues
}

/**
 * Une phrase neutre reçoit-elle un geste ? Une fois sur deux : les
 * phrases porteuses d'intention (question, explication, conclusion…)
 * gestent toujours — ce sont elles qu'on doit voir.
 */
internal fun gesteDonne(tour: Int): Boolean = tour % 2 == 1

/** La cue active à l'instant [t] (secondes), ou null. */
fun cueAuTemps(cues: List<CueGeste>, t: Double): CueGeste? {
    for (c in cues) if (t >= c.debut && t < c.fin) return c
    return null
}

// ------------------------------------------------------------ acting / hands

/** Les termes de tête et de torse d'une cue — port d'`acting()`. */
internal data class ActingGeste(
    val intensity: Double,
    val face: Double,
    val gazeX: Double,
    val gazeY: Double,
    val neck: Double,
    val tilt: Double,
    val yaw: Double,
    val pitch: Double,
    val weight: Double,
    val hip: Double,
    val chest: Double,
    val torse: Double,
    val appui: Double,
    /** Ressort de « rejouit » (0 pour les autres gestes). */
    val ressort: Double =0.0,
    /**
     * Catégorie2 — traits propres à l'intention, que le moteur ne portait
     * pas : sourcils de question (2.2), buste qui avance, ouverture des
     * paumes, main qui monte près du visage. Nuls pour les gestes du
     * moteur d'origine (compatibilité des références).
     */
    val sourcils: Double =0.0,
    val busteAvant: Double =0.0,
    val paumes: Double =0.0,
    val mainVisage: Double =0.0,
)

private fun pulseGeste(t: Double, a: Double, b: Double, c: Double, d: Double): Double =
    smoothGeste(a, b, t) * (1 - smoothGeste(c, d, t))

private fun smoothGeste(a: Double, b: Double, t: Double): Double {
    val u = ((t - a) / (b - a)).coerceIn(0.0, 1.0)
    return u * u * (3 - 2 * u)
}

internal fun actingGeste(cue: CueGeste?, t: Double): ActingGeste {
    val span = cue?.duree ?:1.0
    val u = if (cue == null) -1.0 else (t - cue.debut) / span
    val kind = cue?.kind ?: ""
    val compare = kind == "compare"
    val g = GESTURES[kind] ?: GESTURES.getValue("ecoute")
    val head = g[1]
    val body = g.getOrNull(2)
    val side = cue?.cote ?:1

    val intensity = 1.0 * (.22 + .78 * smoothGeste(.14, .91, span))
    val look = intensity * pulseGeste(u, 0.0, .155, .66, .95)
    val neck = intensity * pulseGeste(u, min(.18, .068 / span), .32, .61, .96)
    val skull = intensity * pulseGeste(u, min(.25, .105 / span), .39, .65,1.0)
    val support = intensity * pulseGeste(u, .015, .305, .65, .98)
    val turn = when {
        compare ->1 -2 * smoothGeste(.49, .76, u)
        kind == "nuance" ->2 * smoothGeste(.24, .63, u) -1
        else ->1.0
    }
    val eyes = if (compare)1 -2 * smoothGeste(.38, .63, u) else turn
    val nod = if (kind == "hoche") {
        skull * (1 - .69 * pulseGeste(u, .40, .58, .60, .77)) -
            intensity *1.9 /11.8 * pulseGeste(u, .13, .26, .29, .39)
    } else {
        skull
    }
    val listen = kind == "ecoute"
    val face = pulseGeste(u, .04, .255, .68,1.0)

    // `poids` : même valeur pour le poids et son contre-point de hanche
    // (v1.1.6 : `hip: -.35 * poids` — le port avait hip figé à0).
    val poids = side * support * (if (compare) turn else 1.0) * (body?.get(1) ?:2.66)
    val ressort = if (kind == "rejouit") {
        intensity * (2.7 * pulseGeste(u,.025,.21,.31,.53) +
            3.15 * pulseGeste(u,.02,.24,.69,.99))
    } else {
        0.0
    }

    // Catégorie2 : traits d'intention (sourcils de question, paumes
    // ouvertes, main près du visage, buste qui avance). Nuls pour les cues
    // que la table ne connaît pas — les gestes du moteur restent intacts.
    val traits = if (cue == null) TraitsIntention.AUCUN else TraitsIntention.de(kind, u)

    return ActingGeste(
        intensity = intensity,
        face = face,
        gazeX = (side * look * (if (listen)1.8 else 1.35) * eyes).coerceIn(-1.8,1.8),
        gazeY = look * head[3],
        neck = side * neck * (if (listen)1.94 else 1.41) * turn,
        tilt = side * skull * head[1] * turn,
        yaw = (side * skull * head[0] * turn).coerceIn(-19.0,19.0),
        pitch = nod * head[2],
        weight = poids,
        hip = -0.35 * poids,
        ressort = ressort,
        chest = if (body != null) {
            .42 * (side * support * (if (compare) turn else 1.0) * body[1])
        } else {
            (if (g[0].size >4 && g[0][4] >.4) -1.33 else 1.25) * side * support
        },
        torse = (body?.get(0) ?:10.0) * side * support * turn,
        appui = support,
        sourcils = traits.sourcils,
        busteAvant = traits.busteAvant,
        paumes = traits.paumes,
        mainVisage = traits.mainVisage,
    )
}

/** Les mains — port de `hands()` :7 valeurs par main. */
internal fun handsGeste(cue: CueGeste?, t: Double): Pair<DoubleArray, DoubleArray> {
    val vide = doubleArrayOf(0.0,0.0,0.0,0.0,0.0,0.0,0.0)
    if (cue == null || cue.cote ==0) return vide to vide.copyOf()
    val v = GESTURES[cue.kind]?.get(0) ?: return vide to vide.copyOf()
    if (v.isEmpty()) return vide to vide.copyOf()
    val span = cue.duree
    val u = (t - cue.debut) / span
    val play = cue.kind == "rejouit"
    val compare = cue.kind == "compare"
    val force = min(1.0,1.12) * smoothGeste(.34, if (play).80 else .91, span)
    val open = force.coerceIn(0.0,1.0)
    val h = open * pulseGeste(u, .16, .46, .65,1.0)
    val late = force * v[5] * pulseGeste(u, if (play).13 else .29, if (play).49 else .64, .72,1.0)
    val side = if (cue.cote <0)0 else 1
    val m = if (side ==0) vide.copyOf() else vide.copyOf()
    val o = if (side ==0) vide.copyOf() else vide.copyOf()
    m[0] = v[0] * force * pulseGeste(u, .025, .33, .55,1.0)
    m[1] = v[1] * force * pulseGeste(u, .07, .42 + .05 * v[4], if (compare).51 else .63,1.0) *
        (if (compare)1 - .30 * smoothGeste(.49, .73, u) else 1.0)
    m[2] = v[2] * h * (if (compare)1 - .30 * smoothGeste(.48, .72, u) else 1.0)
    m[3] = v[3] * h * (if (cue.kind == "salut") sin((u - .4) * PI *6) else 1.0)
    m[4] = v[4] * smoothGeste(0.0, .6, force) * pulseGeste(u,0.0, .26, .72,1.0)
    m[5] = v[6] * open * pulseGeste(u, .32, .48, .58, .78)
    m[6] =0.0
    o[0] = (if (play)8.0 else if (compare)5.0 else 3.0) * late
    o[1] = (if (play)40.0 else if (compare)33 +20 * smoothGeste(.52, .76, u) else 27.0) * late
    o[2] = (if (play || compare).88 else .67) * late
    o[3] = (if (play)10.0 else if (compare)17.0 else -3.0) * late
    o[4] = (if (play).12 else if (compare).16 else 0.0) * late
    o[5] =0.0
    o[6] = if (cue.kind == "illustre") open.coerceIn(0.0,1.25) * pulseGeste(u, .015, .33, .69, .96) else 0.0
    return m to o
}
