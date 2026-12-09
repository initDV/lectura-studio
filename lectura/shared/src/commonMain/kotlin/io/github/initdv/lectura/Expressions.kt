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
        "content" to PoseExpression(h = 8.0, w = 56.0, browL = -3.0, browR = -3.0, headR = 3.0, armL = 8.0, armR = 8.0, foreL = 16.0, foreR = 16.0, sway = 1.5, geste = "hoche"),
        "concentre" to PoseExpression(r = 8.0, browL = 5.0, browR = 5.0, rot = -5.0, gx = 4.0, gy = 1.0, w = 42.0, headY = 3.0, headR = 2.0, armR = 6.0, foreR = 28.0, swing = 0.5),
        "surpris" to PoseExpression(r = 14.0, browL = -5.0, browR = -5.0, h = 12.0, w = 34.0, headY = -4.0, armL = 2.0, armR = 2.0, foreL = -234.0, foreR = -234.0, swing = 0.4, geste = "sursaut"),
        "enthousiaste" to PoseExpression(r = 12.5, browL = -5.0, browR = -5.0, h = 12.0, w = 58.0, headY = -3.0, armL = -195.0, armR = -195.0, foreL = 10.0, foreR = 10.0, bounce = 5.0, tempo = 1.5, swing = 0.6, geste = "sursaut_fort"),
        "rire" to PoseExpression(lid = 0.3, browL = -4.0, browR = -4.0, rot = 5.0, h = 14.0, w = 58.0, headY = -2.0, sway = 3.0, armL = 12.0, armR = 12.0, foreL = -70.0, foreR = -70.0, bounce = 3.5, tempo = 2.2, swing = 0.4, geste = "hoche"),
        "fier" to PoseExpression(lid = 0.8, gy = -2.0, browL = -3.0, browR = -3.0, h = 6.0, w = 54.0, headY = -5.0, headR = 4.0, armL = 28.0, armR = 28.0, foreL = -75.0, foreR = -75.0, swing = 0.3, geste = "hoche"),
        "tendre" to PoseExpression(lid = 0.7, browL = -2.0, browR = -2.0, rot = 8.0, h = 7.0, w = 44.0, headR = 9.0, sway = 2.0, armL = 6.0, armR = 6.0, foreL = -100.0, foreR = -100.0, swing = 0.3, tempo = 0.7),
        "sceptique" to PoseExpression(r = 10.0, gx = -3.0, gy = -2.0, browL = -7.0, browR = 3.0, rot = -3.0, w = 34.0, my = 1.0, headR = -8.0, armR = -220.0, foreR = 125.0, armL = 20.0, foreL = -70.0, swing = 0.3),
        "gene" to PoseExpression(r = 10.0, gx = -4.0, gy = 3.0, browL = -2.0, browR = -2.0, rot = 11.0, h = 5.0, w = 28.0, headR = -6.0, headY = 4.0, armR = -210.0, foreR = 40.0, armL = -3.0, swing = 0.3, tremble = 0.4),
        "triste" to PoseExpression(lid = 0.75, gy = 4.0, browL = 2.0, browR = 2.0, rot = 16.0, w = 32.0, my = 2.0, headY = 9.0, headR = -4.0, bodyY = 3.0, armL = -3.0, armR = -3.0, swing = 0.3, tempo = 0.6, geste = "hoche_lent"),
        "fatigue" to PoseExpression(r = 10.0, lid = 0.4, gy = 3.0, browL = 4.0, browR = 4.0, rot = 8.0, w = 40.0, my = 1.0, headY = 8.0, headR = 5.0, bodyY = 4.0, armL = -3.0, armR = -3.0, swing = 0.4, tempo = 0.5),
        "colere" to PoseExpression(r = 9.5, lid = 0.8, browL = 6.0, browR = 6.0, rot = -18.0, w = 60.0, my = 2.0, headY = 3.0, armL = 22.0, armR = 22.0, foreL = -55.0, foreR = -55.0, swing = 1.2, tremble = 1.5, tempo = 1.6, geste = "tremble"),
        "peur" to PoseExpression(r = 13.5, gx = -3.0, browL = -6.0, browR = -6.0, rot = 14.0, h = 9.0, w = 30.0, headY = 6.0, bodyY = 3.0, armL = -210.0, armR = -210.0, foreL = 120.0, foreR = 120.0, swing = 0.3, tremble = 2.2, tempo = 1.4, geste = "sursaut_double"),
        "curieux" to PoseExpression(browL = -4.0, browR = -4.0, r = 12.0, headR = 6.0, headX = 2.0, gx = 2.0, gy = -1.0, w = 46.0, armL = 4.0, armR = 4.0, swing = 0.4, tempo = 1.1, geste = "dodeline"),
        "inquiet" to PoseExpression(browL = 4.0, browR = 4.0, rot = 4.0, r = 9.0, lid = 0.85, headY = 4.0, w = 40.0, my = 1.0, bodyY = 2.0, armL = -3.0, armR = -3.0, swing = 0.3, tremble = 0.3, tempo = 0.8, geste = "secoue"),
        "emerveille" to PoseExpression(r = 14.0, browL = -6.0, browR = -6.0, h = 10.0, w = 34.0, headY = -5.0, armL = 6.0, armR = 6.0, foreL = -50.0, foreR = -50.0, swing = 0.4, tempo = 1.2, geste = "sursaut_fort"),
        "ennuye" to PoseExpression(lid = 0.5, browL = 2.0, browR = 2.0, r = 10.0, headR = 6.0, headY = 3.0, w = 44.0, my = 1.0, armL = 3.0, armR = 3.0, swing = 0.3, tempo = 0.7, geste = "secoue"),
        "degoute" to PoseExpression(browL = 3.0, browR = -3.0, r = 9.0, lid = 0.7, gx = -3.0, headY = 3.0, headR = -4.0, lean = -2.0, w = 36.0, my = 1.0, armR = 10.0, swing = 0.3, tempo = 0.9, geste = "secoue"),
        "soulage" to PoseExpression(lid = 0.5, browL = -2.0, browR = -2.0, h = 6.0, w = 52.0, headY = -2.0, bodyY = -1.0, armL = 4.0, armR = 4.0, foreL = 12.0, foreR = 12.0, swing = 0.4, tempo = 0.9, geste = "hoche"),
        "determine" to PoseExpression(browL = 3.0, browR = 3.0, rot = -3.0, r = 10.0, lid = 0.9, w = 46.0, h = 2.0, headR = -2.0, swing = 0.5, tempo = 1.3, geste = "hoche"),
        "malicieu" to PoseExpression(browL = -2.0, browR = 3.0, rot = -2.0, r = 11.0, lid = 0.85, gx = 3.0, h = 5.0, w = 46.0, my = -1.0, headR = -4.0, headY = -1.0, armR = 8.0, foreR = 20.0, swing = 0.4, tempo = 1.1, geste = "dodeline"),
        "reconnaissant" to PoseExpression(lid = 0.75, browL = -3.0, browR = -3.0, h = 7.0, w = 52.0, headR = 5.0, headY = -2.0, armL = 8.0, armR = 8.0, foreL = -85.0, foreR = -85.0, swing = 0.4, tempo = 0.9, geste = "hoche"),
        "nostalgique" to PoseExpression(lid = 0.65, browL = 1.0, browR = 1.0, rot = 5.0, h = 5.0, w = 42.0, my = 1.0, headR = 7.0, headY = 3.0, gx = -3.0, gy = -2.0, armL = 3.0, armR = 3.0, swing = 0.25, tempo = 0.65, geste = "hoche_lent"),
        "jaloux" to PoseExpression(r = 10.0, lid = 0.85, browL = 4.0, browR = -2.0, rot = 3.0, gx = -5.0, w = 38.0, my = 1.0, headR = -3.0, headY = 2.0, armL = 18.0, armR = 18.0, foreL = -60.0, foreR = -60.0, swing = 0.4, tempo = 1.1, geste = "secoue"),
        "amuse" to PoseExpression(lid = 0.6, browL = -3.0, browR = -3.0, rot = 4.0, h = 10.0, w = 54.0, headY = -2.0, headR = 4.0, sway = 2.0, armL = 6.0, armR = 6.0, foreL = -40.0, foreR = -40.0, swing = 0.5, bounce = 1.8, tempo = 1.5, geste = "dodeline"),
        "intimide" to PoseExpression(lid = 0.7, browL = 2.0, browR = 2.0, rot = 12.0, gx = -4.0, gy = 3.0, h = 4.0, w = 32.0, headY = 6.0, headR = -5.0, bodyY = 4.0, armL = -6.0, armR = -6.0, foreL = -30.0, foreR = -30.0, swing = 0.25, tremble = 0.4, tempo = 0.7),
        "rassurant" to PoseExpression(lid = 0.9, browL = -2.0, browR = -2.0, h = 8.0, w = 56.0, headR = 2.0, headY = -3.0, armL = 14.0, armR = 14.0, foreL = 25.0, foreR = 25.0, swing = 0.5, tempo = 1.0, geste = "hoche"),
        "impatient" to PoseExpression(r = 9.0, lid = 0.9, browL = 3.0, browR = 3.0, rot = -3.0, gx = 3.0, w = 40.0, headR = -2.0, headY = 1.0, armL = 5.0, armR = 5.0, foreL = -25.0, foreR = -25.0, swing = 0.6, bounce = 1.5, tempo = 1.8, geste = "tremble"),
        "compatissant" to PoseExpression(lid = 0.8, browL = 2.0, browR = 2.0, rot = 8.0, h = 5.0, w = 40.0, my = 1.0, headR = 6.0, headY = 3.0, armL = 10.0, armR = 10.0, foreL = -70.0, foreR = -70.0, swing = 0.3, tempo = 0.85, geste = "hoche"),
        "pensif" to PoseExpression(lid = 0.75, browL = 2.0, browR = 2.0, rot = 4.0, gx = -3.0, gy = -3.0, w = 40.0, my = 1.0, headR = 6.0, headY = 2.0, armL = 4.0, armR = 4.0, foreL = -55.0, foreR = -55.0, swing = 0.25, tempo = 0.7, geste = "hoche_lent"),
        "confus" to PoseExpression(r = 11.0, browL = -3.0, browR = 4.0, rot = -3.0, gx = -2.0, gy = 1.0, w = 40.0, my = -1.0, headR = -6.0, headY = 3.0, armL = 5.0, armR = 5.0, foreL = -20.0, foreR = 20.0, swing = 0.4, tempo = 0.9, geste = "sursaut_double"),
        "resigne" to PoseExpression(lid = 0.65, browL = 2.0, browR = 2.0, rot = 10.0, h = 4.0, w = 36.0, my = 2.0, headR = -3.0, headY = 6.0, bodyY = 3.0, armL = -2.0, armR = -2.0, swing = 0.25, tempo = 0.6, geste = "hoche_lent"),
        "excite" to PoseExpression(r = 12.5, lid = 0.95, browL = -4.0, browR = -4.0, h = 11.0, w = 56.0, headY = -3.0, headR = 2.0, armL = -180.0, armR = -180.0, foreL = 15.0, foreR = 15.0, swing = 0.7, bounce = 4.0, tremble = 0.5, tempo = 2.0, geste = "sursaut_fort"),
        "apaise" to PoseExpression(lid = 0.65, browL = -1.0, browR = -1.0, h = 6.0, w = 50.0, headR = 3.0, headY = 1.0, armL = 4.0, armR = 4.0, foreL = 10.0, foreR = 10.0, swing = 0.3, tempo = 0.75, geste = "hoche_lent"),
        "honteux" to PoseExpression(lid = 0.55, browL = 3.0, browR = 3.0, rot = 15.0, gx = -3.0, gy = 4.0, h = 3.0, w = 32.0, my = 1.0, headR = -4.0, headY = 8.0, bodyY = 4.0, armL = -4.0, armR = -4.0, swing = 0.2, tremble = 0.3, tempo = 0.6),
        "provocateur" to PoseExpression(lid = 0.85, browL = -3.0, browR = 3.0, rot = -4.0, gx = 2.0, h = 7.0, w = 52.0, my = -1.0, headR = -3.0, headY = -1.0, armL = 25.0, armR = 25.0, foreL = -70.0, foreR = -70.0, swing = 0.5, tempo = 1.3, geste = "dodeline"),
        "contemplatif" to PoseExpression(lid = 0.55, browL = -1.0, browR = -1.0, rot = 3.0, gy = -2.0, h = 5.0, w = 42.0, my = 1.0, headR = 4.0, headY = -2.0, armL = 3.0, armR = 3.0, foreL = -60.0, foreR = -60.0, swing = 0.2, tempo = 0.55, geste = "hoche_lent"),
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
