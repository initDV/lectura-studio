package io.github.initdv.lectura

import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Le gel du 8 décembre : `AichaMotion.Plan(double ms)` attend des
 * millisecondes et divise par 1000. Lui passer des secondes donnait un
 * plan de quelques millièmes de seconde — toutes les cues tombaient hors
 * de `plan.duration`, et le personnage restait immobile.
 *
 * Ce test est une garde : la durée du plan doit être en SECONDES réelles,
 * cohérente avec les cues qu'il contient.
 */
class PlanGesteTest {

    @Test
    fun lePlanDureAussiLongtempsQueSesCues() {
        val texte = "Bonjour tout le monde. Voici une phrase assez longue pour durer."
        val duree = 8_000L
        val plan = planDepuisTexte(texte, duree)

        assertTrue(plan.cues.isNotEmpty(), "un texte doit produire des cues")
        // La durée du plan, en secondes, doit couvrir la dernière cue.
        val derniere = plan.cues.maxOf { it.end }
        assertTrue(
            plan.duration >= derniere,
            "plan.duration = ${plan.duration} s mais la dernière cue finit à $derniere s " +
                "— les cues tombent hors du plan, le personnage est figé",
        )
        // Et la durée doit être du bon ordre de grandeur : 8 s, pas 0,008 s.
        assertTrue(
            plan.duration in 2.0..12.0,
            "plan.duration = ${plan.duration} s : unité de temps fausse",
        )
    }

    @Test
    fun laCueEstActiveAuMilieuDuTexte() {
        val plan = planDepuisTexte("Bonjour tout le monde. Voici la suite.", 8_000L)
        // À 2 s, une cue doit être active (sinon aucun geste ne s'affiche).
        val active = plan.cues.any { 2.0 >= it.start && 2.0 < it.end }
        assertTrue(active, "aucune cue active à 2 s : cues = ${plan.cues.map { "${it.start}..${it.end}" }}")
    }
}
