package io.github.initdv.lectura

/**
 * Fiche du personnage robot_lectura.
 *
 * Calquée champ pour champ sur `characters/robot_lectura.json` de l'ancien
 * dépôt. Les couleurs et les pivots ne sont pas décoratifs : le dessin les lit
 * tous les deux, et les pivots sont les points de rotation que la phase B
 * utilisera pour les mouvements. Si le dessin ne respecte pas les pivots, il
 * faudra le refaire — d'où leur présence dès maintenant.
 *
 * Les couleurs sont des entiers ARGB, pas des chaînes hexadécimales : elles
 * servent directement au dessin.
 */
object FicheRobotLectura {
    const val ID = "robot_lectura"
    const val NOM = "Robot Lectura"

    /** « #9b45e0 » — contour de toutes les formes. */
    const val CONTOUR = 0xFF9B45E0.toInt()

    /** « #1c1830 » — remplissage des formes. */
    const val REMPLISSAGE = 0xFF1C1830.toInt()

    /** « #3ddc84 » — les deux yeux. */
    const val YEUX = 0xFF3DDC84.toInt()

    /** « #38bdf8 » — la bouche. */
    const val BOUCHE = 0xFF38BDF8.toInt()

    /** Reflet dans chaque œil : « #d9ffe9 » dans le SVG, absent du JSON. */
    const val REFLET = 0xFFD9FFE9.toInt()

    /** Barre du torse : « #8b3fc9 ». */
    const val BARRE = 0xFF8B3FC9.toInt()

    /** Ombre au sol : « #16141f ». */
    const val OMBRE = 0xFF16141F.toInt()

    /** Fond des yeux : contour dans le SVG. */
    const val FOND_OEIL = 0xFF1C1830.toInt()

    /**
     * Pivots des épaules, dans le repère du dessin (viewBox 0 0 240 600).
     *
     * Lu tel quel dans le JSON. L'épaule gauche est à x=34, la droite à x=208 :
     * ce sont des points extérieurs au torse (qui va de x=62 à x=179), donc au
     * centre des bras. La phase B fera tourner chaque bras autour de ces points.
     */
    val PIVOT_EPAULE_G = Point(34f, 224f)
    val PIVOT_EPAULE_D = Point(208f, 224f)

    /** Repère du dessin, pour que l'appelant sache à quoi se rapportent les pivots. */
    const val VIEWBOX_LARGEUR = 240f
    const val VIEWBOX_HAUTEUR = 600f

    /** Mouvements décrits dans le JSON, conservés pour la phase B. */
    const val VITESSE_IDLE = 1f
    const val AMPLITUDE_BRAS = 1f
    const val STYLE_MOUVEMENT = "fluide"
}

/** Un point dans le repère du dessin. */
data class Point(val x: Float, val y: Float)
