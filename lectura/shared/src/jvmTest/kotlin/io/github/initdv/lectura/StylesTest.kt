package io.github.initdv.lectura

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Les styles de l'ancien, valeur pour valeur. */
class StylesTest {

    @Test
    fun lesHuitStylesDeLAncienExistent() {
        assertEquals(
            setOf("fluide", "saccade", "sec", "frappe", "flottant", "ondulant", "calme", "expressif"),
            StylesMouvement.noms,
        )
    }

    @Test
    fun lesValeursSontCellesDeLAncien() {
        val saccade = StylesMouvement.de("saccade")
        assertEquals(5.0, saccade.pas, "le cran de la saccade : 5°")
        val frappe = StylesMouvement.de("frappe")
        assertEquals(2.4, frappe.vitesse)
        assertEquals(0.5, frappe.amplitude)
        val flottant = StylesMouvement.de("flottant")
        assertEquals(5.0, flottant.flotte)
        val ondulant = StylesMouvement.de("ondulant")
        assertEquals(3.0, ondulant.ondule)
    }

    @Test
    fun leStyleInconnuRetombeSurFluide() {
        assertEquals(StylesMouvement.de("fluide"), StylesMouvement.de("style-qui-nexiste-pas"))
    }

    @Test
    fun lesReglagesDuProjetMultiplientLeStyle() {
        val s = StylesMouvement.de("sec", vitesseIdle = 2f, amplitudeBras = 0.5f)
        assertEquals(3.0, s.vitesse, "1,5 × 2")
        assertEquals(0.4, s.amplitude, "0,8 × 0,5")
        assertTrue(s.pas == 0.0, "un style sans saccade le reste")
    }
}
