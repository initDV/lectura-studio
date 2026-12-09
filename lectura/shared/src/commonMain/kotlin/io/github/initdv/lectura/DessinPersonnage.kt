package io.github.initdv.lectura

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Le personnage, tel qu'il s'affiche partout — vignette du menu comme
 * scène : le dessin réel de la sélection, jamais une illustration de
 * remplacement.
 *
 * **Deux dessins, un contrat.** La signature est commune ; le corps
 * appartient à la plateforme :
 *
 *  - **Bureau (Linux/Windows)** : l'interprétateur et le rig partagé
 *    (`SvgLectura`, `rigDuPersonnage`), inchangés.
 *  - **Android** : l'ancien moteur Java v1.1.6 copié tel quel
 *    (`AichaRig`, `Svg`… dans androidMain), qui pilote directement les
 *    fichiers de personnages empaquetés dans les assets.
 *
 * Le dessin à la main (`DessinRobot.kt`, [RobotLectura]) reste dans le
 * dépôt comme filet des deux côtés : si un fichier du catalogue venait
 * à manquer, le robot maison assure.
 *
 * Le `remember` est appelé à chaque recomposition, filet compris : une
 * condition placée avant lui ferait changer le nombre d'enregistrements
 * selon le personnage.
 */
@Composable
expect fun DessinPersonnage(
    personnage: Personnage,
    modifier: Modifier = Modifier,
    /** null = animation en direct (boucle de frames) ; une valeur = instant figé. */
    tMs: Long? = null,
    /** Niveau de la parole0..1 : ouverture de la bouche par défaut. */
    niveauVoix: Float = 0f,
    /**
     * Visème courant (six champs du moteur : largeur, ouverture, rond,
     * menton, dents, langue) — l'articulation lue sur le texte
     * ([ParoleDite]). Null : la bouche suit [niveauVoix].
     */
    viseme: DoubleArray? = null,
    /** Texte de la scène : source des gestes. */
    texteScene: String = "",
    /** Durée de l'audio importé (0 = estimation du texte). */
    dureeAudioMs: Long = 0L,
    /** Position audio quand elle pilote les gestes (null = temps propre). */
    tAudio: Long? = null,
    /**
     * Vie autonome (catégorie1) : ennui/fatigue mesurés par la scène.
     * NEUTRE = pose de référence strictement inchangée.
     */
    vie: VieAutonome = VieAutonome.NEUTRE,
    /**
     * Catégorie3 : humeur de fond + émotion du texte, combinées. NEUTRE
     * (détendue, sans émotion) = pose de référence inchangée.
     */
    affect: EtatAffectif = EtatAffectif.NEUTRE,
    /**
     * Expression directe de l'ancien catalogue (`expressions.js`), posée
     * par-dessus l'humeur. Vide = l'humeur seule décide (comportement
     * historique : pose de référence intacte).
     */
    expression: String = "",
)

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
