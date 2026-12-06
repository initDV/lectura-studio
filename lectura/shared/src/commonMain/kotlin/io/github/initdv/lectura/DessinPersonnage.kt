package io.github.initdv.lectura

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

/**
 * Le personnage, tel qu'il s'affiche partout — vignette du menu comme
 * scène : le dessin réel de la sélection, jamais une illustration de
 * remplacement.
 *
 * Repli conservé : **Robot Lectura reste dessiné à la main**
 * ([RobotLectura], `DessinRobot.kt`) tant que son rendu SVG n'a pas été
 * validé. Tous les autres passent par l'interprétateur, avec le document
 * analysé une seule fois puis gardé en mémoire.
 *
 * Le `remember` est appelé à chaque recomposition, repli compris : une
 * condition placée avant lui ferait changer le nombre d'enregistrements
 * selon le personnage.
 */
@Composable
fun DessinPersonnage(personnage: Personnage, modifier: Modifier = Modifier) {
    val id = personnage.id
    val source = id?.let { CataloguePersonnages.svg[it] }
    val document = remember(id, source) {
        if (id != null && source != null && personnage != Personnage.RobotLectura) {
            MemoireSvg.document(id, source)
        } else {
            null
        }
    }

    if (document == null) {
        // Repli : le dessin maison, celui qui est validé depuis le début.
        RobotLectura(modifier = modifier)
        return
    }

    Canvas(modifier) {
        dessiner(document)
    }
}

/**
 * Rapport largeur / hauteur du cadrage d'un personnage, pour que la
 * scène puisse proportionner la zone sans déformer le dessin.
 * Repli : le viewBox du robot dessiné à la main (240 × 600).
 */
fun rapportDuPersonnage(personnage: Personnage): Float {
    val id = personnage.id
    val source = id?.let { CataloguePersonnages.svg[it] }
    if (id == null || source == null || personnage == Personnage.RobotLectura) {
        return FicheRobotLectura.VIEWBOX_LARGEUR / FicheRobotLectura.VIEWBOX_HAUTEUR
    }
    return MemoireSvg.document(id, source).rapport
}
