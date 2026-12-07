package io.github.initdv.lectura

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.abs

/**
 * La bouche synchronisée (bloc 2b.3).
 *
 * Port de `AichaMouth` + `AichaRig.mouth()` : la forme parlée par défaut
 * (« a » du tableau SHAPES) est mixée avec le repos selon le niveau de
 * l'audio, et les six tracés de la bouche sont redessinés à chaque frame
 * dans le repère du visage. Les pièces du fichier (`levres-repos`,
 * `bouche`) sont masquées par l'override pendant qu'on parle — voir
 * [TransfertSvg.Cacher].
 *
 * Écart assumé : `visage-peau`/`visage-ombre` (le menton qui descend)
 * restent ceux du fichier ; viendront avec les visèmes du texte.
 */

internal fun mix(a: Double, b: Double, u: Double): Double = a + (b - a) * u

private val REST_MOUTH = doubleArrayOf(1.0, 0.0, 0.0, 0.0, 0.0, 0.0)

/** SHAPES[0] du moteur d'origine : la voyelle ouverte « a ». */
private val FORME_PARLEE = doubleArrayOf(1.02, 3.42, 0.10, 1.64, 0.0, 0.12)

/**
 * Forme de bouche pour un niveau de parole [env] (0 = repos,
 *1 = bouche grande ouverte). Fondu linéaire, comme le blend du moteur.
 */
fun boucheAuNiveau(env: Double): DoubleArray {
    val k = env.coerceIn(0.0, 1.0)
    if (k <= 0.0) return REST_MOUTH
    return DoubleArray(6) { i -> REST_MOUTH[i] + (FORME_PARLEE[i] - REST_MOUTH[i]) * k }
}

/** Vrai quand la bouche doit être redessinée et les pièces masquées. */
fun boucheParle(env: Double): Boolean = env > 0.02

private fun curve(
    p: Path,
    x1: Double, y1: Double,
    x2: Double, y2: Double,
    x3: Double, y3: Double,
) = p.cubicTo(
    x1.toFloat(), y1.toFloat(),
    x2.toFloat(), y2.toFloat(),
    x3.toFloat(), y3.toFloat(),
)

private fun quad(p: Path, x1: Double, y1: Double, x2: Double, y2: Double) =
    p.quadraticBezierTo(x1.toFloat(), y1.toFloat(), x2.toFloat(), y2.toFloat())

private fun upper(p: Path, b: Double, b0: Double, b1: Double, u: Double, r: Double) {
    curve(p, -b * b0, u, -b * b1, u, 0.0, u)
    curve(p, b * b1, u, b * b0, u, b, r)
}

private fun lower(p: Path, b: Double, b0: Double, b1: Double, d: Double, l: Double) {
    curve(p, b * b0, d, b * b1, d + 0.08, 0.0, d)
    curve(p, -b * b1, d + 0.08, -b * b0, d, -b, l)
}

/**
 * Dessine la bouche animée — port exact de `AichaRig.mouth`, styles
 * (couleurs, opacités de fichier) repris sur les pièces d'origine.
 * [mouth] vient de [boucheAuNiveau] ; [levres], [smile], [asym],
 * [focus] sont les champs de la pose.
 */
fun DrawScope.dessinerBouche(
    document: DocumentSvg,
    mouth: DoubleArray,
    levres: Double,
    smile: Double,
    asym: Double,
    focus: Double,
) {
    val w = mouth[0]
    val speech = mouth[1]
    val rond = mouth[2]
    val jaw = mouth[3]
    val bite = mouth[4]
    val tongue = mouth[5]

    val plusFort = maxOf(maxOf(speech, jaw), maxOf(bite, maxOf(rond, 3.4 * abs(1 - w))))
    val quiet = 1 - smooth(0.012, 0.14, plusFort)
    val open = quiet * abs(levres)
    val circle = quiet * smooth(0.0, 3.4, levres)
    val o = speech + open
    val round = bound(rond + 0.8 * circle, 0.0, 1.0)
    val j = jaw + 0.29 * open
    val joy = maxOf(0.0, smile)
    val down = maxOf(0.0, -smile)
    val press = 1 - 0.46 * quiet * focus
    val b = 4.78 * w + (1.06 * joy - 0.69 * down + 0.38 * focus) * (1 - round) - 2.32 * circle
    val core = 10.99 + j * 0.41 + 0.23 * round
    val coin = core - 1.87 * joy + 1.85 * down * press
    val l = coin + 0.51 * asym
    val r = coin - 0.57 * asym
    val u = core - 0.43 * o
    val d = core + 0.62 * o
    val b0 = mix(0.55, 0.82, round)
    val b1 = mix(0.22, 0.36, round)

    // Ordre du fichier : lèvres, cavité, dents, langue, reflet.
    val levreHaute = Path().apply {
        moveTo(b.toFloat(), r.toFloat())
        quad(this, b * 0.61, u - 1.02 * press, b * 0.29, u - 0.8 * press)
        quad(this, 0.0, u - (1.57 + 0.28 * round) * press, -b * 0.29, u - 0.8 * press)
        quad(this, -b * 0.64, u - 0.97 * press, -b, l)
        upper(this, b, b0, b1, u, r)
        close()
    }
    val levreBasse = Path().apply {
        moveTo(b.toFloat(), r.toFloat())
        lower(this, b, b0, b1, d, l)
        quad(this, -b * 0.72, d + 1.3 * press, 0.0, d + 1.71 * press - 0.23 * bite)
        quad(this, b * 0.72, d + 1.3 * press, b, r)
        close()
    }
    val cavite = Path().apply {
        moveTo(-b.toFloat(), l.toFloat())
        upper(this, b, b0, b1, u, r)
        lower(this, b, b0, b1, d, l)
        close()
    }
    val dents = Path().apply {
        moveTo((-b * 0.88).toFloat(), (u - 1.16).toFloat())
        lineTo((b * 0.88).toFloat(), (u - 1.16).toFloat())
        quad(this, b * 0.78, u + 0.83 + 0.37 * bite, b * 0.5, u + 0.91 + 0.55 * bite)
        quad(this, 0.0, u + 1.02 + 0.57 * bite, -b * 0.57, u + 0.88 + 0.51 * bite)
        quad(this, -b * 0.75, u + 0.77 + 0.44 * bite, -b * 0.88, u - 1.16)
        close()
    }
    val langue = Path().apply {
        moveTo((-b * 0.83).toFloat(), (d + 0.1).toFloat())
        quad(this, -b * 0.32, d - 0.68 - 0.4 * tongue, 0.19, d - 0.42 - 0.79 * tongue)
        quad(this, b * 0.49, d - 0.58 - 0.3 * tongue, b * 0.83, d + 0.1)
        lineTo((b * 0.83).toFloat(), (d + 2).toFloat())
        lineTo((-b * 0.83).toFloat(), (d + 2).toFloat())
        close()
    }
    val reflet = Path().apply {
        moveTo((-b * 0.24).toFloat(), (d + 0.92 * press).toFloat())
        quad(this, 0.0, d + 1.26 * press, b * 0.24, d + 0.91 * press)
    }

    verser(cavite, document, "cavite", 0.6 + 0.4 * smooth(0.01, 0.32, o))
    verser(dents, document, "dents", bound(smooth(0.18, 1.17, o) * (0.72 - 0.28 * round) + 0.68 * bite, 0.0, 1.0))
    verser(langue, document, "langue", bound(smooth(0.98, 2.83, o) * 0.62 + 0.52 * tongue, 0.0, 1.0))
    verser(levreHaute, document, "levre-haute")
    verser(levreBasse, document, "levre-basse")
    verser(reflet, document, "reflet-levre")
}

/** Remplit un tracé avec le style de la pièce d'origine du fichier. */
private fun DrawScope.verser(path: Path, document: DocumentSvg, id: String, alpha: Double = 1.0) {
    val forme = document.index[id] as? NoeudSvg.Forme ?: return
    val p = forme.pinceau
    val a = (p.opacite.toDouble() * p.opaciteRemplissage.toDouble() * alpha).coerceIn(0.0, 1.0)
    if (a <= 0.0) return
    p.remplissage?.let { couleur ->
        drawPath(
            path = path,
            color = couleur.copy(alpha = (couleur.alpha.toDouble() * a).toFloat()),
            style = Fill,
        )
    }
    p.trait?.let { trait ->
        drawPath(
            path = path,
            color = trait.copy(alpha = (trait.alpha.toDouble() * a).toFloat()),
            style = Stroke(width = p.epaisseur),
        )
    }
}

/**
 * Rejoue les transforms du visage (bassin → buste → tete → plan-visage)
 * puis dessine la bouche : la couche vit dans le même repère que les
 * pièces masquées.
 */
fun DrawScope.dessinerCoucheBouche(
    document: DocumentSvg,
    overrides: Map<String, List<TransfertSvg>>,
    mouth: DoubleArray,
    levres: Double,
) {
    withTransform({
        for (piece in listOf("bassin", "buste", "tete", "plan-visage")) {
            for (op in overrides[piece].orEmpty()) {
                when (op) {
                    is TransfertSvg.Deplacer -> translate(op.x, op.y)
                    is TransfertSvg.Etirer -> scale(op.x, op.y, pivot = Offset.Zero)
                    is TransfertSvg.Tourner -> rotate(op.degres, Offset(op.pivotX, op.pivotY))
                    is TransfertSvg.Matrice -> transform(matriceSvg(op))
                    is TransfertSvg.Cacher -> Unit
                    is TransfertSvg.Tracer -> Unit // hors des transforms de la bouche
                    is TransfertSvg.Opaquer -> Unit // opacité de la bouche : dessinBouche
                }
            }
        }
    }) {
        dessinerBouche(
            document = document,
            mouth = mouth,
            levres = levres,
            smile = 0.0,
            asym = 0.0,
            focus = 0.0,
        )
    }
}
