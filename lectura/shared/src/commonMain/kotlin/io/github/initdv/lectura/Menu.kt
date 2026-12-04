package io.github.initdv.lectura

/**
 * Les onze menus de l'atelier, dans l'ordre où ils apparaîtront dans la colonne
 * d'icônes de gauche.
 *
 * Bloc 1 : ce sont des entrées de navigation avec un texte provisoire.
 * Aucun moteur, aucun export — seul le squelette.
 */
enum class Menu(
    val libelle: String,
    /** Vrai quand le menu est visible mais ne fait encore rien. */
    val inerte: Boolean = false,
) {
    Projet("Projet"),
    Personnages("Personnages"),
    Decors("Décors"),
    Texte("Texte et sous-titres"),
    Camera("Caméra"),
    Son("Son"),
    Chronologie("Chronologie"),
    Voix("Voix", inerte = true),
    Export("Export", inerte = true),
    Reglages("Réglages"),
    Aide("Aide"),
    ;

    companion object {
        /** Le menu affiché à l'ouverture. */
        val DEPART: Menu = Projet
    }
}
