package io.github.initdv.lectura

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform

/**
 * Dessin du robot Lectura, repris de `characters/robot_lectura.svg`.
 *
 * Le SVG d'origine fait 2,2 Ko de rectangles, cercles et lignes. Il est
 * reproduit ici trait pour trait plutôt que chargé : aucune bibliothèque SVG,
 * donc aucun octet ajouté à l'APK et un rendu identique sur les trois
 * plateformes.
 *
 * Tout est découpé en parties nommées, et chaque partie qui bougera en phase B
 * est dessinée dans son propre repère, autour de son pivot :
 *
 *   - bras gauche et droit : rotation autour de PIVOT_EPAULE_G / _D
 *   - tête  : rotation autour de la base du cou
 *   - bouche : ouverture pour la synchronisation labiale
 *
 * Les autres parties (jambes, corps, yeux) sont dessinées en place ; les
 * jambes et les yeux ne bougent pas dans le JSON d'origine.
 */
@Composable
fun RobotLectura(
    modifier: Modifier = Modifier,
    /** Rotation du bras gauche en degrés, autour de l'épaule. 0 = position du SVG. */
    angleBrasGauche: Float = 0f,
    /** Rotation du bras droit en degrés, autour de l'épaule. */
    angleBrasDroit: Float = 0f,
    /** Rotation de la tête en degrés, autour de la base du cou. */
    angleTete: Float = 0f,
    /** Ouverture de la bouche, de 0 (trait) à 1 (ouvert). */
    ouvertureBouche: Float = 0f,
) {
    Canvas(modifier) {
        // Le viewBox 240 x 600 est mis à l'échelle pour tenir dans la zone.
        val e = minOf(size.width / FicheRobotLectura.VIEWBOX_LARGEUR,
            size.height / FicheRobotLectura.VIEWBOX_HAUTEUR)
        val lw = 3f * e

        withTransform({
            translate(
                left = (size.width - FicheRobotLectura.VIEWBOX_LARGEUR * e) / 2f,
                top = (size.height - FicheRobotLectura.VIEWBOX_HAUTEUR * e) / 2f,
            )
            scale(e, e, pivot = Offset.Zero)
        }) {
            ombreSol(lw)
            jambes(lw)
            corps(lw)
            brasGauche(lw, angleBrasGauche)
            brasDroit(lw, angleBrasDroit)
            tete(lw, angleTete, ouvertureBouche)
        }
    }
}

// --------------------------------------------------------------------- parties

/** Ellipse d'ombre sous les pieds, immobile. */
private fun DrawScope.ombreSol(lw: Float) {
    drawOval(
        color = Color(FicheRobotLectura.OMBRE),
        topLeft = Offset(18f, 552f),
        size = Size(204f, 28f),
    )
}

/**
 * Jambes : deux segments chacune, cuisse et tibia, reliés par une rotule.
 * Le SVG ne bouge pas les jambes : elles sont donc dessinées d'un bloc.
 */
private fun DrawScope.jambes(lw: Float) {
    val contour = Color(FicheRobotLectura.CONTOUR)
    val fond = Color(FicheRobotLectura.REMPLISSAGE)

    for (x in listOf(70f, 136f)) {
        // cuisse
        formeArrondie(x, 354f, 33f, 72f, 16f, fond, contour, lw)
    }
    for (x in listOf(65f, 131f)) {
        // tibia
        formeArrondie(x, 431f, 42f, 117f, 20f, fond, contour, lw)
    }
    // rotules
    for (cx in listOf(86f, 152f)) {
        drawCircle(contour, radius = 9f, center = Offset(cx, 424f))
        drawCircle(fond, radius = 9f - lw / 2f, center = Offset(cx, 424f))
    }
}

/** Corps : le torse arrondi, sa barre, et le cou. */
private fun DrawScope.corps(lw: Float) {
    val contour = Color(FicheRobotLectura.CONTOUR)
    val fond = Color(FicheRobotLectura.REMPLISSAGE)

    formeArrondie(62f, 222f, 117f, 132f, 30f, fond, contour, lw)
    // barre du torse
    formeArrondie(85f, 259f, 72f, 12f, 6f, Color(FicheRobotLectura.BARRE), null, 0f)
}

/**
 * Bras gauche : deux segments verticaux, tournés autour de l'épaule.
 *
 * Le pivot vient du JSON : (34, 224). C'est le centre du segment haut du bras,
 * pas son sommet — c'est ainsi que l'ancien code le définit, et le respecter
 * maintenant évite de tout redessiner en phase B.
 */
private fun DrawScope.brasGauche(lw: Float, angle: Float) {
    bras(
        pivot = FicheRobotLectura.PIVOT_EPAULE_G,
        xSegment = 20f,
        angle = angle,
        lw = lw,
    )
}

private fun DrawScope.brasDroit(lw: Float, angle: Float) {
    bras(
        pivot = FicheRobotLectura.PIVOT_EPAULE_D,
        xSegment = 194f,
        angle = angle,
        lw = lw,
    )
}

private fun DrawScope.bras(pivot: Point, xSegment: Float, angle: Float, lw: Float) {
    val contour = Color(FicheRobotLectura.CONTOUR)
    val fond = Color(FicheRobotLectura.REMPLISSAGE)

    rotate(degrees = angle, pivot = Offset(pivot.x, pivot.y)) {
        formeArrondie(xSegment, 222f, 28f, 43f, 14f, fond, contour, lw)
        formeArrondie(xSegment, 267f, 28f, 58f, 14f, fond, contour, lw)
    }
}

/**
 * Tête : antenne, crâne, lunettes, yeux, sourcils, bouche.
 *
 * La tête tourne autour de la base du cou (120, 224), point où elle rencontre
 * le torse. Le SVG d'origine ne la fait pas tourner, mais le découpage est
 * posé maintenant pour que la phase B n'ait pas à refaire le dessin.
 */
private fun DrawScope.tete(lw: Float, angle: Float, ouverture: Float) {
    val contour = Color(FicheRobotLectura.CONTOUR)
    val fond = Color(FicheRobotLectura.REMPLISSAGE)

    rotate(degrees = angle, pivot = Offset(120f, 224f)) {
        // antenne
        drawLine(
            color = contour,
            start = Offset(120f, 27f),
            end = Offset(120f, 58f),
            strokeWidth = lw,
            cap = StrokeCap.Round,
        )
        drawCircle(contour, radius = 7f, center = Offset(120f, 20f))

        // crâne
        drawCircle(fond, radius = 66f, center = Offset(120f, 136f))
        drawCircle(contour, radius = 66f, center = Offset(120f, 136f), style = Stroke(lw))

        // branches des lunettes, qui dépassent du crâne
        drawLine(contour, Offset(64f, 122f), Offset(80f, 128f), lw, StrokeCap.Round)
        drawLine(contour, Offset(176f, 128f), Offset(192f, 122f), lw, StrokeCap.Round)

        // monture de chaque verre
        for (x in listOf(74f, 130f)) {
            drawRoundRect(
                color = contour,
                topLeft = Offset(x, 115f),
                size = Size(36f, 28f),
                cornerRadius = CornerRadius(12f, 12f),
                style = Stroke(lw),
            )
        }
        // pont entre les deux verres
        drawLine(contour, Offset(110f, 129f), Offset(130f, 129f), lw, StrokeCap.Round)

        // sourcils
        val sourcilG = Path().apply {
            moveTo(82f, 108f); quadraticBezierTo(92f, 100f, 102f, 108f)
        }
        val sourcilD = Path().apply {
            moveTo(138f, 108f); quadraticBezierTo(148f, 100f, 158f, 108f)
        }
        drawPath(sourcilG, contour, style = Stroke(lw, cap = StrokeCap.Round))
        drawPath(sourcilD, contour, style = Stroke(lw, cap = StrokeCap.Round))

        // yeux
        drawCircle(Color(FicheRobotLectura.YEUX), radius = 11f, center = Offset(92f, 129f))
        drawCircle(Color(FicheRobotLectura.YEUX), radius = 11f, center = Offset(148f, 129f))
        drawCircle(Color(FicheRobotLectura.REFLET), radius = 3f, center = Offset(88f, 125f))
        drawCircle(Color(FicheRobotLectura.REFLET), radius = 3f, center = Offset(144f, 125f))

        // bouche : un trait qui s'ouvre en ovale quand ouverture > 0
        val hauteur = 5f + ouverture * 26f
        if (hauteur <= 6f) {
            drawRoundRect(
                color = Color(FicheRobotLectura.BOUCHE),
                topLeft = Offset(96f, 163f),
                size = Size(48f, 5f),
                cornerRadius = CornerRadius(2.5f, 2.5f),
            )
        } else {
            drawOval(
                color = Color(FicheRobotLectura.BOUCHE),
                topLeft = Offset(96f, 163f - (hauteur - 5f) / 2f),
                size = Size(48f, hauteur),
            )
        }
    }
}

// ---------------------------------------------------------------- raccourcis

/**
 * Rectangle arrondi, rempli puis contourné.
 *
 * Le SVG dessine chaque segment de bras en deux fois : le remplissage, puis le
 * trait par-dessus. On fait pareil, sinon le trait serait mangé par le
 * remplissage voisin.
 */
private fun DrawScope.formeArrondie(
    x: Float,
    y: Float,
    largeur: Float,
    hauteur: Float,
    rayon: Float,
    fond: Color,
    contour: Color?,
    lw: Float,
) {
    drawRoundRect(
        color = fond,
        topLeft = Offset(x, y),
        size = Size(largeur, hauteur),
        cornerRadius = CornerRadius(rayon, rayon),
    )
    if (contour != null) {
        drawRoundRect(
            color = contour,
            topLeft = Offset(x, y),
            size = Size(largeur, hauteur),
            cornerRadius = CornerRadius(rayon, rayon),
            style = Stroke(lw),
        )
    }
}
