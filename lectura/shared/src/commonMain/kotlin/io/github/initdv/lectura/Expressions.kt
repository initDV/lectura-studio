package io.github.initdv.lectura

/**
 * Les expressions de l'ancien Lectura — copiées de `expressions.js`,
 * **valeurs à l'identique** (38 entrées, dont `neutre`).
 *
 * Chaque expression combine yeux, sourcils, bouche, tête, bras et corps.
 * Toutes sont des nombres : deux expressions peuvent donc se fondre
 * ([poseDe]) et se mélanger. La pose de repos est [PoseExpression] sans
 * aucun écart (les expressions ne décrivent que ce qui change).
 *
 * Unités de l'ancien (conservées) : `r` rayon de l'œil (px), `lid`
 * ouverture 0..1, `gx`/`gy` regard (px), `brow*` hauteur de sourcil (px,
 * négatif = levé), `rot` inclinaison (+ triste, − fâché), `h` hauteur
 * minimale de bouche, `w` largeur, `my` décalage de bouche, `headR`/`headX`/
 * `headY` tête (degrés, px), `sway` balancement, `arm*`/`fore*` bras
 * (degrés), `swing` ampleur du balancement, `lean`/`bodyY` corps,
 * `bounce`/`tremble` mouvement, `tempo` rythme.
 */
data class PoseExpression(
    // yeux
    val r: Double = 11.0,
    val lid: Double = 1.0,
    val gx: Double = 0.0,
    val gy: Double = 0.0,
    // sourcils
    val browL: Double = 0.0,
    val browR: Double = 0.0,
    val rot: Double = 0.0,
    // bouche
    val h: Double = 0.0,
    val w: Double = 48.0,
    val my: Double = 0.0,
    // tête
    val headR: Double = 0.0,
    val headX: Double = 0.0,
    val headY: Double = 0.0,
    val sway: Double = 0.0,
    // bras
    val armL: Double = 0.0,
    val armR: Double = 0.0,
    val foreL: Double = 0.0,
    val foreR: Double = 0.0,
    val swing: Double = 1.0,
    // corps et mouvement
    val lean: Double = 0.0,
    val bodyY: Double = 0.0,
    val bounce: Double = 0.0,
    val tremble: Double = 0.0,
    val tempo: Double = 1.0,
    /** Geste joué au moment où l'expression est posée ('' = aucun). */
    val geste: String = "",
) {
    /** Les 24 champs numériques, dans l'ordre de `NEUTRE` de l'ancien. */
    fun nombres(): DoubleArray = doubleArrayOf(
        r, lid, gx, gy, browL, browR, rot, h, w, my,
        headR, headX, headY, sway, armL, armR, foreL, foreR, swing,
        lean, bodyY, bounce, tremble, tempo,
    )
}

/** Table `EXPRESSIONS` de `expressions.js` — recopiée entrée par entrée. */
object Expressions {

    private val TABLE: Map<String, PoseExpression> = mapOf(
        "neutre" to PoseExpression(),
        "content" to PoseExpression(h = 8, w = 56, browL = -3, browR = -3, headR = 3, armL = 8, armR = 8, foreL = 16, foreR = 16, sway = 1.5, geste = "hoche"),
        "concentre" to PoseExpression(r = 8, browL = 5, browR = 5, rot = -5, gx = 4, gy = 1, w = 42, headY = 3, headR = 2, armR = 6, foreR = 28, swing = 0.5),
        "surpris" to PoseExpression(r = 14, browL = -5, browR = -5, h = 12, w = 34, headY = -4, armL = 2, armR = 2, foreL = -234, foreR = -234, swing = 0.4, geste = "sursaut"),
        "enthousiaste" to PoseExpression(r = 12.5, browL = -5, browR = -5, h = 12, w = 58, headY = -3, armL = -195, armR = -195, foreL = 10, foreR = 10, bounce = 5, tempo = 1.5, swing = 0.6, geste = "sursaut_fort"),
        "rire" to PoseExpression(lid = 0.3, browL = -4, browR = -4, rot = 5, h = 14, w = 58, headY = -2, sway = 3, armL = 12, armR = 12, foreL = -70, foreR = -70, bounce = 3.5, tempo = 2.2, swing = 0.4, geste = "hoche"),
        "fier" to PoseExpression(lid = 0.8, gy = -2, browL = -3, browR = -3, h = 6, w = 54, headY = -5, headR = 4, armL = 28, armR = 28, foreL = -75, foreR = -75, swing = 0.3, geste = "hoche"),
        "tendre" to PoseExpression(lid = 0.7, browL = -2, browR = -2, rot = 8, h = 7, w = 44, headR = 9, sway = 2, armL = 6, armR = 6, foreL = -100, foreR = -100, swing = 0.3, tempo = 0.7),
        "sceptique" to PoseExpression(r = 10, gx = -3, gy = -2, browL = -7, browR = 3, rot = -3, w = 34, my = 1, headR = -8, armR = -220, foreR = 125, armL = 20, foreL = -70, swing = 0.3),
        "gene" to PoseExpression(r = 10, gx = -4, gy = 3, browL = -2, browR = -2, rot = 11, h = 5, w = 28, headR = -6, headY = 4, armR = -210, foreR = 40, armL = -3, swing = 0.3, tremble = 0.4),
        "triste" to PoseExpression(lid = 0.75, gy = 4, browL = 2, browR = 2, rot = 16, w = 32, my = 2, headY = 9, headR = -4, bodyY = 3, armL = -3, armR = -3, swing = 0.3, tempo = 0.6, geste = "hoche_lent"),
        "fatigue" to PoseExpression(r = 10, lid = 0.4, gy = 3, browL = 4, browR = 4, rot = 8, w = 40, my = 1, headY = 8, headR = 5, bodyY = 4, armL = -3, armR = -3, swing = 0.4, tempo = 0.5),
        "colere" to PoseExpression(r = 9.5, lid = 0.8, browL = 6, browR = 6, rot = -18, w = 60, my = 2, headY = 3, armL = 22, armR = 22, foreL = -55, foreR = -55, swing = 1.2, tremble = 1.5, tempo = 1.6, geste = "tremble"),
        "peur" to PoseExpression(r = 13.5, gx = -3, browL = -6, browR = -6, rot = 14, h = 9, w = 30, headY = 6, bodyY = 3, armL = -210, armR = -210, foreL = 120, foreR = 120, swing = 0.3, tremble = 2.2, tempo = 1.4, geste = "sursaut_double"),
        "curieux" to PoseExpression(browL = -4, browR = -4, r = 12, headR = 6, headX = 2, gx = 2, gy = -1, w = 46, armL = 4, armR = 4, swing = 0.4, tempo = 1.1, geste = "dodeline"),
        "inquiet" to PoseExpression(browL = 4, browR = 4, rot = 4, r = 9, lid = 0.85, headY = 4, w = 40, my = 1, bodyY = 2, armL = -3, armR = -3, swing = 0.3, tremble = 0.3, tempo = 0.8, geste = "secoue"),
        "emerveille" to PoseExpression(r = 14, browL = -6, browR = -6, h = 10, w = 34, headY = -5, armL = 6, armR = 6, foreL = -50, foreR = -50, swing = 0.4, tempo = 1.2, geste = "sursaut_fort"),
        "ennuye" to PoseExpression(lid = 0.5, browL = 2, browR = 2, r = 10, headR = 6, headY = 3, w = 44, my = 1, armL = 3, armR = 3, swing = 0.3, tempo = 0.7, geste = "secoue"),
        "degoute" to PoseExpression(browL = 3, browR = -3, r = 9, lid = 0.7, gx = -3, headY = 3, headR = -4, lean = -2, w = 36, my = 1, armR = 10, swing = 0.3, tempo = 0.9, geste = "secoue"),
        "soulage" to PoseExpression(lid = 0.5, browL = -2, browR = -2, h = 6, w = 52, headY = -2, bodyY = -1, armL = 4, armR = 4, foreL = 12, foreR = 12, swing = 0.4, tempo = 0.9, geste = "hoche"),
        "determine" to PoseExpression(browL = 3, browR = 3, rot = -3, r = 10, lid = 0.9, w = 46, h = 2, headR = -2, swing = 0.5, tempo = 1.3, geste = "hoche"),
        "malicieu" to PoseExpression(browL = -2, browR = 3, rot = -2, r = 11, lid = 0.85, gx = 3, h = 5, w = 46, my = -1, headR = -4, headY = -1, armR = 8, foreR = 20, swing = 0.4, tempo = 1.1, geste = "dodeline"),
        "reconnaissant" to PoseExpression(lid = 0.75, browL = -3, browR = -3, h = 7, w = 52, headR = 5, headY = -2, armL = 8, armR = 8, foreL = -85, foreR = -85, swing = 0.4, tempo = 0.9, geste = "hoche"),
        "nostalgique" to PoseExpression(lid = 0.65, browL = 1, browR = 1, rot = 5, h = 5, w = 42, my = 1, headR = 7, headY = 3, gx = -3, gy = -2, armL = 3, armR = 3, swing = 0.25, tempo = 0.65, geste = "hoche_lent"),
        "jaloux" to PoseExpression(r = 10, lid = 0.85, browL = 4, browR = -2, rot = 3, gx = -5, w = 38, my = 1, headR = -3, headY = 2, armL = 18, armR = 18, foreL = -60, foreR = -60, swing = 0.4, tempo = 1.1, geste = "secoue"),
        "amuse" to PoseExpression(lid = 0.6, browL = -3, browR = -3, rot = 4, h = 10, w = 54, headY = -2, headR = 4, sway = 2, armL = 6, armR = 6, foreL = -40, foreR = -40, swing = 0.5, bounce = 1.8, tempo = 1.5, geste = "dodeline"),
        "intimide" to PoseExpression(lid = 0.7, browL = 2, browR = 2, rot = 12, gx = -4, gy = 3, h = 4, w = 32, headY = 6, headR = -5, bodyY = 4, armL = -6, armR = -6, foreL = -30, foreR = -30, swing = 0.25, tremble = 0.4, tempo = 0.7),
        "rassurant" to PoseExpression(lid = 0.9, browL = -2, browR = -2, h = 8, w = 56, headR = 2, headY = -3, armL = 14, armR = 14, foreL = 25, foreR = 25, swing = 0.5, tempo = 1, geste = "hoche"),
        "impatient" to PoseExpression(r = 9, lid = 0.9, browL = 3, browR = 3, rot = -3, gx = 3, w = 40, headR = -2, headY = 1, armL = 5, armR = 5, foreL = -25, foreR = -25, swing = 0.6, bounce = 1.5, tempo = 1.8, geste = "tremble"),
        "compatissant" to PoseExpression(lid = 0.8, browL = 2, browR = 2, rot = 8, h = 5, w = 40, my = 1, headR = 6, headY = 3, armL = 10, armR = 10, foreL = -70, foreR = -70, swing = 0.3, tempo = 0.85, geste = "hoche"),
        "pensif" to PoseExpression(lid = 0.75, browL = 2, browR = 2, rot = 4, gx = -3, gy = -3, w = 40, my = 1, headR = 6, headY = 2, armL = 4, armR = 4, foreL = -55, foreR = -55, swing = 0.25, tempo = 0.7, geste = "hoche_lent"),
        "confus" to PoseExpression(r = 11, browL = -3, browR = 4, rot = -3, gx = -2, gy = 1, w = 40, my = -1, headR = -6, headY = 3, armL = 5, armR = 5, foreL = -20, foreR = 20, swing = 0.4, tempo = 0.9, geste = "sursaut_double"),
        "resigne" to PoseExpression(lid = 0.65, browL = 2, browR = 2, rot = 10, h = 4, w = 36, my = 2, headR = -3, headY = 6, bodyY = 3, armL = -2, armR = -2, swing = 0.25, tempo = 0.6, geste = "hoche_lent"),
        "excite" to PoseExpression(r = 12.5, lid = 0.95, browL = -4, browR = -4, h = 11, w = 56, headY = -3, headR = 2, armL = -180, armR = -180, foreL = 15, foreR = 15, swing = 0.7, bounce = 4, tremble = 0.5, tempo = 2, geste = "sursaut_fort"),
        "apaise" to PoseExpression(lid = 0.65, browL = -1, browR = -1, h = 6, w = 50, headR = 3, headY = 1, armL = 4, armR = 4, foreL = 10, foreR = 10, swing = 0.3, tempo = 0.75, geste = "hoche_lent"),
        "honteux" to PoseExpression(lid = 0.55, browL = 3, browR = 3, rot = 15, gx = -3, gy = 4, h = 3, w = 32, my = 1, headR = -4, headY = 8, bodyY = 4, armL = -4, armR = -4, swing = 0.2, tremble = 0.3, tempo = 0.6),
        "provocateur" to PoseExpression(lid = 0.85, browL = -3, browR = 3, rot = -4, gx = 2, h = 7, w = 52, my = -1, headR = -3, headY = -1, armL = 25, armR = 25, foreL = -70, foreR = -70, swing = 0.5, tempo = 1.3, geste = "dodeline"),
        "contemplatif" to PoseExpression(lid = 0.55, browL = -1, browR = -1, rot = 3, gy = -2, h = 5, w = 42, my = 1, headR = 4, headY = -2, armL = 3, armR = 3, foreL = -60, foreR = -60, swing = 0.2, tempo = 0.55, geste = "hoche_lent"),
    )

    /** Les quatre expressions de base du moteur B3, garanties présentes. */
    val DE_BASE = listOf("neutre", "content", "concentre", "surpris")

    fun de(nom: String): PoseExpression = TABLE[nom] ?: TABLE.getValue("neutre")

    fun existe(nom: String): Boolean = TABLE.containsKey(nom)

    /** Noms connus, dans l'ordre de l'ancien (le premier est `neutre`). */
    val noms: List<String> get() = TABLE.keys.toList()

    /** Nombre d'expressions — garde de non-régression du portage. */
    val nombre: Int get() = TABLE.size

    /** Geste associé à une expression ('' si aucun), comme `gesteDe`. */
    fun gesteDe(nom: String): String = TABLE[nom]?.geste ?: ""

    /** Expression inconnue → `neutre` (comportement de `expressionJouable`). */
    fun jouable(nom: String): String = if (TABLE.containsKey(nom)) nom else "neutre"
}

/**
 * Fusion d'expressions — port de `poseDe` de `expressions.js`, formules
 * **identiques**.
 *
 * [force] dose l'écart au repos (0 à 1,25) ; [melange] + [poids] (0 à
 * 0,5) mélangent une seconde expression, d'où les expressions combinées
 * (« surpris + content »). Les bras font exception : une émotion légère
 * (force < 0,56) ne se lit que sur le visage et la tête ; au-delà, les
 * bras prennent la pose entière — une demi-pose de bras ressemble à un
 * geste raté.
 */
fun poseDe(
    nom: String,
    force: Double = 1.0,
    melange: String = "",
    poids: Double = 0.0,
): PoseExpression {
    val a = Expressions.de(nom)
    val b = if (melange.isNotEmpty() && Expressions.existe(melange)) Expressions.de(melange) else null
    val f = bound(force, 0.0, 1.25)
    val p = if (b != null) bound(poids, 0.0, 0.5) else 0.0
    val fm = palier(f)
    val base = PoseExpression().nombres()
    val va = a.nombres()
    val vb = b?.nombres()
    val out = DoubleArray(base.size) { i ->
        val n = base[i]
        if (i in MEMBRES) {
            n + (va[i] - n) * fm
        } else {
            val v = if (vb != null) va[i] + (vb[i] - va[i]) * p else va[i]
            n + (v - n) * f
        }
    }
    // Bornes de l'ancien : l'œil reste dans sa monture, la bouche dans le
    // visage.
    out[0] = bound(out[0], 6.0, 15.0)      // r
    out[1] = bound(out[1], 0.15, 1.0)      // lid
    out[8] = bound(out[8], 20.0, 64.0)     // w
    return depuisNombres(out, a.geste)
}

/** Indices des champs membres (bras) dans [PoseExpression.nombres]. */
private val MEMBRES = setOf(14, 15, 16, 17) // armL, armR, foreL, foreR

/** `palier(f)` de l'ancien : les bras ne bougent qu'au-delà de 0,56. */
private fun palier(f: Double): Double {
    val x = bound((f - 0.56) / 0.08, 0.0, 1.0)
    return x * x * (3 - 2 * x)
}

internal fun depuisNombres(v: DoubleArray, geste: String = ""): PoseExpression = PoseExpression(
    r = v[0], lid = v[1], gx = v[2], gy = v[3],
    browL = v[4], browR = v[5], rot = v[6],
    h = v[7], w = v[8], my = v[9],
    headR = v[10], headX = v[11], headY = v[12], sway = v[13],
    armL = v[14], armR = v[15], foreL = v[16], foreR = v[17], swing = v[18],
    lean = v[19], bodyY = v[20], bounce = v[21], tremble = v[22], tempo = v[23],
    geste = geste,
)

/**
 * Rapproche [pose] de [cible] (lissage exponentiel) : [a] = part du
 * chemin parcourue pendant cette image, [aBras] = la même chose pour les
 * bras, plus lents que le visage. Port de `approcher` de l'ancien.
 */
fun approcher(pose: PoseExpression, cible: PoseExpression, a: Double, aBras: Double = a): PoseExpression {
    val p = pose.nombres()
    val c = cible.nombres()
    for (i in p.indices) {
        p[i] += (c[i] - p[i]) * if (i in MEMBRES) aBras else a
    }
    return depuisNombres(p, cible.geste)
}
