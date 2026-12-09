package io.github.initdv.lectura

import androidx.compose.runtime.Immutable

/**
 * Tout ce que la scène doit savoir pour s'afficher.
 *
 * Un seul objet plutôt qu'une douzaine de paramètres : la scène est appelée
 * depuis un endroit, mais le panneau de droite la modifie depuis quatre menus
 * différents. Regrouper l'état évite d'oublier un paramètre en chemin.
 *
 * Tout est immuable : chaque réglage produit un nouvel objet, ce qui rend le
 * changement détectable par Compose sans dépendre d'un champ modifiable.
 */
@Immutable
data class EtatScene(
    val personnage: Personnage = Personnage.DEPART,
    val positionPersonnage: PositionPersonnage = PositionPersonnage.Droite,
    val decor: Decor = Decor.DEPART,
    val sousTitre: SousTitre = SousTitre(),
    /**
     * Le texte de la scène : ce qui sera dit. Le sous-titre d'aperçu
     * l'affiche, et les gestes (bloc2b) s'en déduisent.
     */
    val texteScene: String = "",
    /**
     * Voix de lecture choisie dans le menu Voix (id du catalogue) ;
     * vide = aucune — « Lire » fait alors une bouche simulée.
     */
    val voix: String = "",
    /**
     * Fatigue de fond du personnage0..1 (catégorie1.3) — alimentera la
     * vie autonome de la scène ; la catégorie3 (humeurs) y accédera.
     * Un silence très long en ajoute une part autonome (voir
     * [VieAutonome.deSilence]), sans réglage de l'utilisateur.
     */
    val fatigue: Float = 0f,
    /**
     * Humeur de fond (catégorie3.1) : elle colore tout le comportement,
     * même sans mot déclencheur, et se combine avec les émotions du
     * texte (3.2) — jamais l'une à la place de l'autre.
     */
    val humeur: HumeurDeFond = HumeurDeFond.Detendu,
    /**
     * Expression directe du catalogue de l'ancien (`expressions.js`),
     * choisie dans le menu Personnages. Vide = l'humeur seule décide.
     */
    val expression: String = "",
    val camera: Camera = Camera(),
    val son: Son = Son(),
    val scenes: List<SceneChrono> = SceneChrono.DEPART,
)

// -------------------------------------------------------------- personnage

/** Côté de la scène où le personnage se place. Défaut : à droite. */
enum class PositionPersonnage(val libelle: String) {
    Gauche("Personnage à gauche"),
    Droite("Personnage à droite"),
}

// ------------------------------------------------------------------ texte

/** Style de sous-titre. Trois choix lisibles, pas dix. */
enum class StyleTexte(val libelle: String) {
    Normal("Normal"),
    Gras("Gras"),
    Contour("Contour"),
}

/**
 * Réglages du sous-titre.
 *
 * Le contenu du texte n'est pas ici : il appartiendra à chaque scène du
 * chrono, en phase B. Pour l'instant, un texte d'aperçu fixe suffit à montrer
 * l'effet du style.
 */
@Immutable
data class SousTitre(
    val style: StyleTexte = StyleTexte.Normal,
    val taille: Float = 22f,
    val couleur: CouleurTexte = CouleurTexte.Blanc,
) {
    companion object {
        /** Le texte montré dans l'aperçu tant que le chrono n'est pas branché. */
        const val APERCU = "Voici à quoi ressemblera un sous-titre."

        const val TAILLE_MIN = 14f
        const val TAILLE_MAX = 36f
    }
}

/** Couleurs de sous-titre. Peu nombreuses, contrastées sur tous les décors. */
enum class CouleurTexte(val libelle: String, val argb: Int) {
    Blanc("Blanc", 0xFFFFFFFF.toInt()),
    Jaune("Jaune", 0xFFFFE066.toInt()),
    Cyan("Cyan", 0xFF7FE7FF.toInt()),
    Vert("Vert", 0xFF8CFFB0.toInt()),
}

// ----------------------------------------------------------------- caméra

/**
 * Cadrage et zoom, appliqués à l'aperçu seulement.
 *
 * Ce sont les deux réglages que l'utilisateur voit immédiatement. Le reste
 * (mouvement de caméra, trajectoire) viendra avec le moteur.
 */
@Immutable
data class Camera(
    /** 1 = plan large (toute la scène), 2 = serré sur le personnage. */
    val zoom: Float = 1f,
    /** Décalage horizontal, en fraction de largeur : -0,5 à +0,5. */
    val cadrageHorizontal: Float = 0f,
    /** Décalage vertical, en fraction de hauteur : -0,5 à +0,5. */
    val cadrageVertical: Float = 0f,
) {
    companion object {
        const val ZOOM_MIN = 1f
        const val ZOOM_MAX = 2.2f
        const val ZOOM_DEPART = 1f
    }
}

// --------------------------------------------------------------------- son

/**
 * Volumes et musique.
 *
 * Ce menu est inerte par décision : les valeurs s'affichent et se règlent,
 * mais rien ne les lit encore, parce qu'aucun moteur audio n'est branché.
 * Le modèle existe déjà pour que la phase B n'ait qu'à le consommer.
 */
@Immutable
data class Son(
    /** 0 à 100, pas de 0 à 1 : c'est ce qu'on lit dans l'interface. */
    val volumeVoix: Int = 80,
    val volumeMusique: Int = 25,
    val volumeEffets: Int = 40,
    val musique: PisteMusique = PisteMusique.Aucune,
)

/** Pistes de musique proposées. Aucune n'a de fichier : ce sont des noms. */
enum class PisteMusique(val libelle: String) {
    Aucune("Aucune"),
    Douce("Douce"),
    Neutre("Neutre"),
    Rythmée("Rythmée"),
}

// ------------------------------------------------------------------ chrono

/**
 * Une scène du montage : un titre et une durée.
 *
 * Les identifiants servent à supprimer la bonne ligne quand deux scènes ont le
 * même titre. Un simple index se serait décalé à chaque suppression.
 */
@Immutable
data class SceneChrono(
    val id: Int,
    val titre: String,
    /** Durée en secondes. */
    val duree: Int,
) {
    companion object {
        val DEPART: List<SceneChrono> = listOf(
            SceneChrono(1, "Introduction", 12),
            SceneChrono(2, "Schéma du circuit", 25),
            SceneChrono(3, "Conclusion", 8),
        )

        const val DUREE_MIN = 1
        const val DUREE_MAX = 600
    }
}
