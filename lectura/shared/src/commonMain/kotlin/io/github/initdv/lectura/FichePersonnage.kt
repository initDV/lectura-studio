package io.github.initdv.lectura

/**
 * Fiche d'un personnage du catalogue `characters/`.
 *
 * Les deux rigs coexistent, comme dans l'ancien Lectura :
 *  - `rig = "aicha"` : les cinq lectrices, dessin articulé (appuiHanche) ;
 *  - `rig = null` : les robots, dessin simple (pivots des épaules,
 *    couleurs du tracé).
 *
 * Aucune de ces valeurs n'est lue pour l'affichage statique du bloc 2a :
 * elles sont là pour que le moteur d'animation (bloc 2b) trouve la
 * structure réelle sans recharger les JSON.
 */
data class FichePersonnage(
    /** Identifiant = nom de fichier, sans extension. */
    val id: String,
    /** Nom affiché dans le menu. */
    val nom: String,
    /** `"aicha"` pour les lectrices, null pour les robots. */
    val rig: String? = null,
    /** Rôle dans l'ancien catalogue (`"base"` pour les deux robots). */
    val role: String? = null,
    /** Point d'appui au sol (lectrices), coordonnées du dessin. */
    val appuiHancheX: Float? = null,
    val appuiHancheY: Float? = null,
    /** Dessin de scène articulé, quand il existe (Robot Lectura). */
    val svgScene: String? = null,
    /** Couleurs du tracé (robots). */
    val couleurContour: String? = null,
    val couleurRemplissage: String? = null,
    val couleurYeux: String? = null,
    val couleurBouche: String? = null,
    /** Pivots d'articulation, en coordonnées du dessin (robots). */
    val pivots: Map<String, Pair<Float, Float>> = emptyMap(),
    /** Style d'animation : fluide, saccade, sec, frappe… */
    val styleMouvement: String = "fluide",
    /** Multiplicateur de vitesse du repos. */
    val vitesseIdle: Float = 1f,
    /** Multiplicateur d'ampleur des bras. */
    val amplitudeBras: Float = 1f,
    /** Voix suggérée (hauteur, vitesse) — relevée du JSON d'origine. */
    val voixHauteur: Float = 1f,
    val voixVitesse: Float = 1f,
    /** Accessoires nommés (antenne_double, …). */
    val accessoires: List<String> = emptyList(),
)
