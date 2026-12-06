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
    /** Niveau de la parole0..1 : pilote la bouche synchronisée. */
    niveauVoix: Float = 0f,
    /** Texte de la scène : source des gestes. */
    texteScene: String = "",
    /** Durée de l'audio importé (0 = estimation du texte). */
    dureeAudioMs: Long = 0L,
    /** Position audio quand elle pilote les gestes (null = temps propre). */
    tAudio: Long? = null,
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
    val plan = remember(texteScene, dureeAudioMs) {
        if (texteScene.isBlank()) {
            emptyList()
        } else {
            val duree = if (dureeAudioMs > 0) {
                dureeAudioMs
            } else {
                // Estimation : ~14 caractères seconde (150 mots/minute).
                maxOf(5_000L, texteScene.length * 60L / 14)
            }
            planGestes(texteScene, duree)
        }
    }
    val cue = cueAuTemps(plan, (tAudio ?: temps) / 1000.0)
    val overrides = remember(id, temps, document, cue) {
        rigDuPersonnage(personnage, temps, document, cue)
    }

    if (document == null) {
        // Filet : catalogue absent — le dessin maison, validé depuis le
        // premier jour, prend le relais.
        RobotLectura(modifier = modifier)
        return
    }

    Canvas(modifier) {
        // La bouche animée n'existe que sur le visage des lectrices —
        // les robots n'ont pas de plan-visage, leur bouche reste celle du fichier.
        val aBouche = document.index.containsKey("plan-visage")
        val parle = aBouche && boucheParle(niveauVoix.toDouble())
        val carte = if (parle) {
            overrides + mapOf(
                "levres-repos" to listOf(TransfertSvg.Cacher),
                "bouche" to listOf(TransfertSvg.Cacher),
            )
        } else {
            overrides
        }
        dessiner(document, carte)
        if (parle) {
            val mouth = boucheAuNiveau(niveauVoix.toDouble())
            dessinerCoucheBouche(
                document = document,
                overrides = overrides,
                mouth = mouth,
                levres = niveauVoix.toDouble() * 1.4,
            )
        }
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
