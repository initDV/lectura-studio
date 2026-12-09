package io.github.initdv.lectura

/**
 * Styles de mouvement d'un personnage — copiés de `STYLES` de l'ancien
 * `character.js`, valeurs **à l'identique**.
 *
 * `v` = vitesse du repos, `a` = amplitude des bras, `pas` = saccade
 * (degrés : les angles sont arrondis au cran), `flotte` / `ondule` =
 * déplacement du corps (px). Le nom vient de la fiche du personnage
 * (`FichePersonnage.styleMouvement`), écrit par l'ancien catalogue.
 */
data class StyleMouvement(
    val vitesse: Double = 1.0,
    val amplitude: Double = 1.0,
    /** Saccade en degrés — 0 = mouvement continu. */
    val pas: Double = 0.0,
    /** Flottement vertical (px) — le corps monte et descend lentement. */
    val flotte: Double = 0.0,
    /** Ondulation latérale (px). */
    val ondule: Double = 0.0,
)

/**
 * Table `STYLES` de `character.js`, recopiée ligne à ligne. `fluide` sert
 * de défaut pour un style inconnu (comportement de l'ancien :
 * `STYLES[m.style] || STYLES.fluide`).
 */
object StylesMouvement {

    private val STYLES: Map<String, StyleMouvement> = mapOf(
        "fluide" to StyleMouvement(vitesse = 1.0, amplitude = 1.0),
        "saccade" to StyleMouvement(vitesse = 1.0, amplitude = 1.0, pas = 5.0),
        "sec" to StyleMouvement(vitesse = 1.5, amplitude = 0.8),
        "frappe" to StyleMouvement(vitesse = 2.4, amplitude = 0.5),
        "flottant" to StyleMouvement(vitesse = 0.5, amplitude = 0.8, flotte = 5.0),
        "ondulant" to StyleMouvement(vitesse = 0.6, amplitude = 1.0, ondule = 3.0),
        "calme" to StyleMouvement(vitesse = 0.7, amplitude = 1.2),
        "expressif" to StyleMouvement(vitesse = 1.2, amplitude = 1.5),
    )

    /** `motionParams(m)` de l'ancien : style × réglages du projet. */
    fun de(
        style: String,
        vitesseIdle: Float = 1f,
        amplitudeBras: Float = 1f,
    ): StyleMouvement {
        val s = STYLES[style] ?: STYLES.getValue("fluide")
        return s.copy(
            vitesse = vitesseIdle.toDouble() * s.vitesse,
            amplitude = amplitudeBras.toDouble() * s.amplitude,
        )
    }

    /** Noms connus, pour les tests et l'affichage. */
    val noms: Set<String> get() = STYLES.keys
}
