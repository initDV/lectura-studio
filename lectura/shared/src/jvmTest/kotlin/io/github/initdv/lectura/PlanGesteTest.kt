package io.github.initdv.lectura

import kotlin.test.Test
import kotlin.test.assertEquals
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
    fun laDureePasséeAuMoteurEstEnMillisecondes() {
        // Le moteur divise par 1000 : on lui donne des millisecondes. Un
        // texte de ~3 s doit produire un plan de ~3 s, pas de 0,003 s.
        val texte = "Bonjour tout le monde. Voici la suite."
        val ms = TempsPlan.millisecondesPourLeMoteur(texte)
        val enSecondes = TempsPlan.secondes(ms)
        assertTrue(
            enSecondes in 2.0..12.0,
            "plan de $enSecondes s pour un texte de quelques secondes : unité fausse",
        )
        // Et la durée du plan couvre l'intégralité du texte dit.
        val dite = TempsPlan.dureeDiteMs(texte) / 1000.0
        assertTrue(
            TempsPlan.tempsDuPlanEstCoherent(ms, dite),
            "le plan ($enSecondes s) ne couvre pas le texte dit ($dite s) : personnage figé",
        )
    }

    @Test
    fun lesCuesTiennentDansLaDureeDuPlan() {
        val texte = "Bonjour tout le monde. Voici une phrase assez longue pour durer."
        val duree = TempsPlan.dureeDiteMs(texte)
        val cues = planGestes(texte, duree)
        assertTrue(cues.isNotEmpty(), "un texte doit produire des cues")
        val derniere = cues.maxOf { it.fin }
        assertTrue(
            TempsPlan.tempsDuPlanEstCoherent(TempsPlan.millisecondesPourLeMoteur(texte, duree), derniere),
            "la dernière cue finit à $derniere s, hors de la durée du plan",
        )
        // Sans le bogue : en passant des secondes au moteur, la durée
        // tombait à 0,003 s et AUCUNE cue n'était couverte.
        assertTrue(
            !TempsPlan.tempsDuPlanEstCoherent(derniere, derniere),
            "garde inefficace : elle doit détecter un plan trop court",
        )
    }

    @Test
    fun unTexteVideNeProduitAucunPlan() {
        assertEquals(0.0, TempsPlan.millisecondesPourLeMoteur(""), 1e-9)
        assertEquals(0.0, TempsPlan.secondes(0.0), 1e-9)
    }
}
