package io.github.initdv.lectura

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

/**
 * Les décors de la scène.
 *
 * L'ancien Lectura ne stockait aucun fichier de décor : `scene-decor.js`
 * construisait le SVG en mémoire à partir de quatre couleurs. On garde cette
 * idée — un décor est une palette et quelques traits — mais en Compose.
 *
 * Trois décors pour l'instant. En ajouter un ne demande qu'une entrée dans
 * l'enum et une fonction de dessin : c'est la même économie que l'original.
 */
enum class Decor(
    val libelle: String,
    val description: String,
    /** Couleur de repli sous le dessin, pendant le tracé. */
    val fond: Color,
) {
    SalleTech(
        libelle = "Salle tech",
        description = "Mur et sol en perspective, néon froid.",
        fond = Color(0xFF0E1825),
    ),
    StudioNuit(
        libelle = "Studio nuit",
        description = "Fond sombre, halo derrière le personnage.",
        fond = Color(0xFF120E1C),
    ),
    TableauNoir(
        libelle = "Tableau noir",
        description = "Tableau dense, craie claire, cadre de bois.",
        fond = Color(0xFF1A2320),
    ),
    ;

    companion object {
        val DEPART: Decor = SalleTech
    }
}

/** Dessine le décor, en remplissant toute la zone reçue. */
@Composable
fun FondDecor(decor: Decor, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        when (decor) {
            Decor.SalleTech -> salleTech()
            Decor.StudioNuit -> studioNuit()
            Decor.TableauNoir -> tableauNoir()
        }
    }
}

/**
 * Salle tech : mur et sol séparés par une ligne d'horizon, plus une grille en
 * perspective et un néon. Reprend la palette de `scene-decor.js` (mur #28324d,
 * sol #211a33, horizon #5ba5c9, néon #c67fa6), lue dans son bloc DEFAUT.
 */
private fun DrawScope.salleTech() {
    val w = size.width
    val h = size.height
    val horizon = h * 0.62f

    // mur
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF2E3A57), Color(0xFF28324D), Color(0xFF1C2337)),
            startY = 0f,
            endY = horizon,
        ),
        size = Size(w, horizon),
    )
    // sol
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF231C36), Color(0xFF211A33), Color(0xFF120E1D)),
            startY = horizon,
            endY = h,
        ),
        topLeft = Offset(0f, horizon),
        size = Size(w, h - horizon),
    )
    // ligne d'horizon lumineuse
    drawLine(
        color = Color(0xFF5BA5C9).copy(alpha = 0.75f),
        start = Offset(0f, horizon),
        end = Offset(w, horizon),
        strokeWidth = 1.5f,
    )

    // grille du sol, en perspective : les lignes convergent vers le centre
    val fuite = Offset(w / 2f, horizon)
    val grille = Color(0xFF7A6AA0).copy(alpha = 0.35f)
    for (i in -6..6) {
        val bas = Offset(w / 2f + i * (w / 7f), h)
        drawLine(grille, fuite, bas, strokeWidth = 1f)
    }
    for (i in 1..5) {
        val y = horizon + (h - horizon) * (i / 5f) * (i / 5f)
        drawLine(grille, Offset(0f, y), Offset(w, y), strokeWidth = 0.8f)
    }

    // néon rose en haut, comme la bande de l'original
    drawRect(
        brush = Brush.horizontalGradient(
            listOf(
                Color.Transparent,
                Color(0xFFC67FA6).copy(alpha = 0.22f),
                Color.Transparent,
            ),
        ),
        topLeft = Offset(0f, h * 0.10f),
        size = Size(w, h * 0.035f),
    )
}

/**
 * Studio nuit : un halo radial derrière le personnage, puis un sol sombre.
 * Le halo est ce qui distingue ce décor : il éclaire la silhouette sans
 * ajouter de détail qui distrairait du sous-titre.
 */
private fun DrawScope.studioNuit() {
    val w = size.width
    val h = size.height

    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFF3B2E5C), Color(0xFF1A1428), Color(0xFF0B0812)),
            center = Offset(w / 2f, h * 0.42f),
            radius = w * 0.72f,
        ),
        size = Size(w, h),
    )

    // sol : bande plus sombre, avec un liseré violet
    val horizon = h * 0.78f
    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF140F20), Color(0xFF08060F)),
            startY = horizon,
            endY = h,
        ),
        topLeft = Offset(0f, horizon),
        size = Size(w, h - horizon),
    )
    drawLine(
        color = Color(0xFFA76BFF).copy(alpha = 0.30f),
        start = Offset(0f, horizon),
        end = Offset(w, horizon),
        strokeWidth = 1.2f,
    )

    // deux éclats de projecteur aux coins, très discrets
    for (x in listOf(w * 0.12f, w * 0.88f)) {
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFB79BFF).copy(alpha = 0.18f), Color.Transparent),
                center = Offset(x, h * 0.08f),
                radius = w * 0.22f,
            ),
            radius = w * 0.22f,
            center = Offset(x, h * 0.08f),
        )
    }
}

/**
 * Tableau noir : fond dense et vert, craie claire, cadre de bois.
 * Les traits de craie sont volontairement irréguliers — c'est un décor de
 * cours, pas une grille technique.
 */
private fun DrawScope.tableauNoir() {
    val w = size.width
    val h = size.height

    drawRect(
        brush = Brush.verticalGradient(
            listOf(Color(0xFF1E2A26), Color(0xFF18211E), Color(0xFF121A17)),
            startY = 0f,
            endY = h,
        ),
        size = Size(w, h),
    )

    // poussière de craie : quelques taches très pâles
    val craie = Color(0xFFE8F2EA)
    for ((fx, fy, r) in listOf(
        Triple(0.22f, 0.28f, 0.10f),
        Triple(0.74f, 0.18f, 0.07f),
        Triple(0.58f, 0.55f, 0.12f),
        Triple(0.14f, 0.66f, 0.06f),
    )) {
        drawCircle(
            color = craie.copy(alpha = 0.035f),
            radius = w * r,
            center = Offset(w * fx, h * fy),
        )
    }

    // cadre de bois, sur les quatre bords
    val bois = Color(0xFF6B4A2F)
    val ep = (h * 0.028f).coerceAtLeast(3f)
    drawRect(bois, size = Size(w, ep))
    drawRect(bois, topLeft = Offset(0f, h - ep), size = Size(w, ep))
    drawRect(bois, size = Size(ep, h))
    drawRect(bois, topLeft = Offset(w - ep, 0f), size = Size(ep, h))

    // une ligne de craie et deux marques, comme un tableau déjà utilisé
    drawLine(
        color = craie.copy(alpha = 0.28f),
        start = Offset(w * 0.10f, h * 0.24f),
        end = Offset(w * 0.52f, h * 0.22f),
        strokeWidth = 1.6f,
        cap = StrokeCap.Round,
    )
    drawLine(
        color = craie.copy(alpha = 0.20f),
        start = Offset(w * 0.10f, h * 0.30f),
        end = Offset(w * 0.38f, h * 0.31f),
        strokeWidth = 1.4f,
        cap = StrokeCap.Round,
    )

    // un croquis au trait, discret : un schéma de circuit carré
    val tracé = Path().apply {
        moveTo(w * 0.12f, h * 0.58f)
        lineTo(w * 0.26f, h * 0.58f)
        lineTo(w * 0.26f, h * 0.70f)
        lineTo(w * 0.40f, h * 0.70f)
    }
    drawPath(
        tracé,
        color = craie.copy(alpha = 0.16f),
        style = Stroke(width = 1.3f, cap = StrokeCap.Round),
    )
}
