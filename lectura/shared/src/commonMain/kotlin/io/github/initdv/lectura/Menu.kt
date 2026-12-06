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
    /**
     * Libellé court, affiché sous l'icône dans la colonne de gauche.
     * Un seul mot par menu : la colonne ne fait que 62 dp de large.
     */
    val libelleCourt: String,
    /** Vrai quand le menu est visible mais ne fait encore rien. */
    val inerte: Boolean = false,
) {
    Projet("Projet", "Projet"),
    Personnages("Personnages", "Persos"),
    Decors("Décors", "Décors"),
    Texte("Texte et sous-titres", "Texte"),
    Camera("Caméra", "Caméra"),
    Son("Son", "Son"),
    Chronologie("Chronologie", "Chrono"),
    Voix("Voix", "Voix", inerte = true),
    Export("Export", "Export", inerte = true),
    Reglages("Réglages", "Réglages"),
    Aide("Aide", "Aide"),
    ;

    companion object {
        /** Le menu affiché à l'ouverture. */
        val DEPART: Menu = Projet
    }
}
