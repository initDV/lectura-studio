package io.github.initdv.lectura

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

/**
 * Les onze pictogrammes de la colonne de gauche.
 *
 * Tout est dessiné au trait, à la main : aucune bibliothèque d'icônes, aucun
 * fichier image. Chaque dessin est tracé dans une grille de 24 × 24 puis
 * agrandi à la taille demandée, ce qui garde des proportions cohérentes.
 *
 * Les onze formes sont volontairement très différentes les unes des autres :
 * un carré, un triangle, un cercle, une horloge… On doit pouvoir distinguer
 * un menu d'un autre d'un simple coup d'œil, sans lire le libellé.
 */
@Composable
fun Pictogramme(
    menu: Menu,
    couleur: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier) {
        val echelle = size.minDimension / 24f
        val trait = Stroke(width = 1.9f * echelle, cap = StrokeCap.Round, join = StrokeJoin.Round)

        // Repères : (0,0) en haut à gauche de la grille 24 × 24.
        fun p(x: Float, y: Float) = Offset(x * echelle, y * echelle)
        fun l(x1: Float, y1: Float, x2: Float, y2: Float) =
            drawLine(color = couleur, start = p(x1, y1), end = p(x2, y2), strokeWidth = trait.width, cap = trait.cap)

        fun chemin(bloc: Path.() -> Unit) {
            val c = Path().apply(bloc)
            drawPath(c, couleur, style = trait)
        }

        when (menu) {
            // Projet : une page cornée.
            Menu.Projet -> chemin {
                moveTo(6 * echelle, 3 * echelle)
                lineTo(14 * echelle, 3 * echelle)
                lineTo(19 * echelle, 8 * echelle)
                lineTo(19 * echelle, 21 * echelle)
                lineTo(6 * echelle, 21 * echelle)
                close()
                moveTo(14 * echelle, 3 * echelle)
                lineTo(14 * echelle, 8 * echelle)
                lineTo(19 * echelle, 8 * echelle)
            }

            // Personnages : une silhouette, tête et épaules.
            Menu.Personnages -> {
                drawCircle(color = couleur, radius = 3.6f * echelle, center = p(12f, 8f), style = trait)
                chemin {
                    moveTo(4.5f * echelle, 21f * echelle)
                    cubicTo(
                        4.5f * echelle, 15.5f * echelle,
                        8f * echelle, 13.5f * echelle,
                        12f * echelle, 13.5f * echelle,
                    )
                    cubicTo(
                        16f * echelle, 13.5f * echelle,
                        19.5f * echelle, 15.5f * echelle,
                        19.5f * echelle, 21f * echelle,
                    )
                }
            }

            // Décors : un paysage, un mont et un soleil.
            Menu.Decors -> {
                drawRect(
                    color = couleur,
                    topLeft = p(3f, 5f),
                    size = Size(18f * echelle, 14f * echelle),
                    style = trait,
                )
                chemin {
                    moveTo(3f * echelle, 19f * echelle)
                    lineTo(9.5f * echelle, 11.5f * echelle)
                    lineTo(13.5f * echelle, 16f * echelle)
                    lineTo(16f * echelle, 13.5f * echelle)
                    lineTo(21f * echelle, 19f * echelle)
                }
                drawCircle(color = couleur, radius = 1.8f * echelle, center = p(7.5f, 9f), style = trait)
            }

            // Texte : un T de titre et deux lignes de sous-titres.
            Menu.Texte -> {
                l(6f, 5f, 18f, 5f)
                l(12f, 5f, 12f, 10f)
                l(5f, 14f, 19f, 14f)
                l(5f, 19f, 15f, 19f)
            }

            // Caméra : un boîtier avec un objectif.
            Menu.Camera -> {
                chemin {
                    moveTo(3f * echelle, 8f * echelle)
                    lineTo(8f * echelle, 8f * echelle)
                    lineTo(9.5f * echelle, 5f * echelle)
                    lineTo(14.5f * echelle, 5f * echelle)
                    lineTo(16f * echelle, 8f * echelle)
                    lineTo(21f * echelle, 8f * echelle)
                    lineTo(21f * echelle, 19f * echelle)
                    lineTo(3f * echelle, 19f * echelle)
                    close()
                }
                drawCircle(color = couleur, radius = 3.4f * echelle, center = p(12f, 13f), style = trait)
            }

            // Son : un haut-parleur avec deux ondes.
            Menu.Son -> {
                chemin {
                    moveTo(3f * echelle, 9f * echelle)
                    lineTo(7f * echelle, 9f * echelle)
                    lineTo(12f * echelle, 5f * echelle)
                    lineTo(12f * echelle, 19f * echelle)
                    lineTo(7f * echelle, 15f * echelle)
                    lineTo(3f * echelle, 15f * echelle)
                    close()
                }
                chemin {
                    moveTo(15f * echelle, 9f * echelle)
                    cubicTo(
                        17f * echelle, 10.5f * echelle,
                        17f * echelle, 13.5f * echelle,
                        15f * echelle, 15f * echelle,
                    )
                }
                chemin {
                    moveTo(18f * echelle, 6f * echelle)
                    cubicTo(
                        22f * echelle, 9f * echelle,
                        22f * echelle, 15f * echelle,
                        18f * echelle, 18f * echelle,
                    )
                }
            }

            // Chronologie : une horloge.
            Menu.Chronologie -> {
                drawCircle(color = couleur, radius = 8.5f * echelle, center = p(12f, 12f), style = trait)
                l(12f, 7f, 12f, 12f)
                l(12f, 12f, 16f, 14.5f)
            }

            // Voix : un micro.
            Menu.Voix -> {
                drawRoundRectCompat(couleur, trait, echelle, 9f, 3f, 6f, 11f)
                chemin {
                    moveTo(5f * echelle, 11.5f * echelle)
                    cubicTo(
                        5f * echelle, 18f * echelle,
                        19f * echelle, 18f * echelle,
                        19f * echelle, 11.5f * echelle,
                    )
                }
                l(12f, 18f, 12f, 21f)
                l(9f, 21f, 15f, 21f)
            }

            // Export : une flèche qui sort d'un cadre.
            Menu.Export -> {
                chemin {
                    moveTo(3f * echelle, 5f * echelle)
                    lineTo(3f * echelle, 21f * echelle)
                    lineTo(19f * echelle, 21f * echelle)
                    lineTo(19f * echelle, 14f * echelle)
                }
                l(7f, 12f, 17f, 4f)
                chemin {
                    moveTo(12f * echelle, 4f * echelle)
                    lineTo(17f * echelle, 4f * echelle)
                    lineTo(17f * echelle, 9f * echelle)
                }
            }

            // Réglages : un engrenage simplifié, huit dents autour d'un cercle.
            Menu.Reglages -> {
                drawCircle(color = couleur, radius = 3.2f * echelle, center = p(12f, 12f), style = trait)
                repeat(8) { i ->
                    val a = i * kotlin.math.PI.toFloat() / 4f
                    val cx = kotlin.math.cos(a)
                    val cy = kotlin.math.sin(a)
                    l(12f + cx * 5.2f, 12f + cy * 5.2f, 12f + cx * 8.6f, 12f + cy * 8.6f)
                }
            }

            // Aide : un point d'interrogation, tracé et non composé en texte.
            Menu.Aide -> {
                chemin {
                    moveTo(8.5f * echelle, 8.5f * echelle)
                    cubicTo(
                        9f * echelle, 5f * echelle,
                        16f * echelle, 5f * echelle,
                        16f * echelle, 9.5f * echelle,
                    )
                    cubicTo(
                        16f * echelle, 13f * echelle,
                        12f * echelle, 12.5f * echelle,
                        12f * echelle, 16f * echelle,
                    )
                }
                drawCircle(color = couleur, radius = 1.3f * echelle, center = p(12f, 20f))
            }
        }
    }
}

/** Petit raccourci : un rectangle arrondi en trait, pour le micro. */
private fun DrawScope.drawRoundRectCompat(
    couleur: Color,
    trait: Stroke,
    echelle: Float,
    x: Float,
    y: Float,
    largeur: Float,
    hauteur: Float,
) {
    drawRoundRect(
        color = couleur,
        topLeft = Offset(x * echelle, y * echelle),
        size = Size(largeur * echelle, hauteur * echelle),
        cornerRadius = CornerRadius(3f * echelle, 3f * echelle),
        style = trait,
    )
}
