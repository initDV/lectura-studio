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
 * Validation du 6 décembre : les sept dessins passent par
 * l'interprétateur, **Robot Lectura compris**. Le dessin à la main
 * (`DessinRobot.kt`, [RobotLectura]) reste dans le dépôt comme filet :
 * si un fichier du catalogue venait à manquer, le robot maison
 * l'assure. Le document n'est analysé qu'une fois, puis gardé en
 * mémoire ([MemoireSvg]).
 *
 * Le `remember` est appelé à chaque recomposition, filet compris : une
 * condition placée avant lui ferait changer le nombre d'enregistrements
 * selon le personnage.
 */
@Composable
fun DessinPersonnage(
    personnage: Personnage,
    modifier: Modifier = Modifier,
    /** null = animation en direct (boucle de frames) ; une valeur = instant figé. */
    tMs: Long? = null,
) {
    val id = personnage.id
    val temps = tMs ?: tempsAnime()
    val source = id?.let { CataloguePersonnages.svg[it] }
    val document = remember(id, source) {
        if (id != null && source != null) {
            MemoireSvg.document(id, source)
        } else {
            null
        }
    }
    val overrides = remember(id, temps) {
        if (personnage.id == null) emptyMap() else rigDuPersonnage(personnage, temps)
    }

    if (document == null) {
        // Filet : catalogue absent — le dessin maison, validé depuis le
        // premier jour, prend le relais.
        RobotLectura(modifier = modifier)
        return
    }

    Canvas(modifier) {
        dessiner(document, overrides)
    }
}

/**
 * Rapport largeur / hauteur du cadrage d'un personnage, pour que la
 * scène puisse proportionner la zone sans déformer le dessin.
 * Filet : le viewBox du robot dessiné à la main (240 × 600).
 */
fun rapportDuPersonnage(personnage: Personnage): Float {
    val id = personnage.id
    val source = id?.let { CataloguePersonnages.svg[it] }
    if (id == null || source == null) {
        return FicheRobotLectura.VIEWBOX_LARGEUR / FicheRobotLectura.VIEWBOX_HAUTEUR
    }
    return MemoireSvg.document(id, source).rapport
}
