package io.github.initdv.lectura

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Catégorie2 — l'intention se lit dans le texte, puis devient le bon geste
 * du moteur (aucun geste nouveau), avec les traits que le moteur ne porte
 * pas (sourcils, paumes, buste, main près du visage).
 */
class IntentionTest : TestDeBase() {

    @Test
    fun laPonctuationFaitLaQuestionEtLAffirmation() {
        assertEquals(Intention.Question, intentionDe("Comment ça va ?"))
        assertEquals(Intention.Insistance, intentionDe("C'est vraiment incroyable !"))
        assertEquals(Intention.Neutre, intentionDe("La leçon commence."))
        assertEquals(Intention.Neutre, intentionDe("   "))
    }

    @Test
    fun chaqueIntentionALaPrioriteDeLaSpecification() {
        // 2.1 explique / présente
        assertEquals(Intention.Explication, intentionDe("C'est-à-dire un cercle."))
        assertEquals(Intention.Presentation, intentionDe("Par exemple, le soleil."))
        // 2.5 autres intentions fréquentes
        assertEquals(Intention.Enumeration, intentionDe("D'abord on mesure."))
        assertEquals(Intention.Comparaison, intentionDe("Par rapport au carré."))
        assertEquals(Intention.Montre, intentionDe("Regarde ici."))
        assertEquals(Intention.Insistance, intentionDe("Il faut toujours vérifier."))
        assertEquals(Intention.Reassurance, intentionDe("Tranquille, on a le temps."))
        assertEquals(Intention.Joie, intentionDe("Bravo, c'est génial !"))
        // 2.3 conclut, 2.4 hésite
        assertEquals(Intention.Conclusion, intentionDe("Donc le résultat est juste."))
        assertEquals(Intention.Hesitation, intentionDe("Euh, comment dire…"))
    }

    @Test
    fun chaqueIntentionChoisitUneCueDuMoteur() {
        for (i in Intention.entries) {
            val kind = kindDe(i, 0)
            assertTrue(
                kind.isEmpty() || kind in GESTES_TEST,
                "« ${i.name} » pointe un geste inconnu : $kind",
            )
        }
        // Les phrases neutres tournent sur les tours génériques du moteur.
        assertTrue(kindDe(Intention.Neutre, 0) in TURNS_GENERIQUES)
        assertTrue(kindDe(Intention.Neutre, 3) in TURNS_GENERIQUES)
        assertEquals("question", kindDe(Intention.Question, 5))
    }

    @Test
    fun lePlanSuitLeContenuDeLaPhrase() {
        val cues = planGestes(
            "Bonjour ! Nous expliquons, c'est-à-dire simplement. " +
                "Le cercle est-il rond ? D'abord on mesure. Donc c'est fini.",
            18_000L,
        )
        // Toutes ces phrases portent une intention : chacune geste (aucune
        // n'est neutre, elles ne tombent donc pas dans la respiration du
        // geste). L'ordre des intentions est celui du texte.
        assertEquals(
            listOf("salut", "explique", "question", "enumere", "marque"),
            cues.map { it.kind },
            "phrases : ${cues.map { it.kind }}",
        )
        // Les cues montent dans le temps sans se chevaucher.
        for (i in 1 until cues.size) {
            assertTrue(cues[i].debut >= cues[i - 1].fin - 1e-9, "chevauchement à $i")
        }
    }

    @Test
    fun lesTraitsDIntentionSontBornesEtAsymetriques() {
        val question = TraitsIntention.de("question", 0.5)
        assertTrue(question.sourcils > 0.0, "pas de sourcils en question")
        assertTrue(question.busteAvant > 0.0, "buste immobile en question")
        val explication = TraitsIntention.de("explique", 0.5)
        assertTrue(explication.paumes > 0.0, "paumes fermées en explication")
        val hesitation = TraitsIntention.de("nuance", 0.5)
        assertTrue(hesitation.mainVisage > 0.0, "pas de main près du visage")
        // Hors de la phrase : rien.
        assertEquals(TraitsIntention.AUCUN, TraitsIntention.de("question", 1.4))
        // Les gestes sans trait déclaré restent nuls (repos intact).
        assertEquals(TraitsIntention.AUCUN, TraitsIntention.de("ecoute", 0.5))
        assertEquals(TraitsIntention.AUCUN, TraitsIntention.de("inconnu", 0.5))
    }

    @Test
    fun leBusteAvanceEtLaMainMonteSansSortirDesBornes() {
        val doc = MemoireSvg.document(
            Personnage.Aicha.id!!,
            CataloguePersonnages.svg.getValue(Personnage.Aicha.id!!),
        )
        val lunettes = lunettesDuDocument(doc)
        // Question : sourcils + buste ; le rig reste fini et borné.
        val question = CueGeste(0.0, 3.0, "question", 1)
        val rig = rigAicha(1_500L, lunettes, question)
        assertTrue("sourcil-l" in rig && "sourcil-r" in rig, "sourcils absents : ${rig.keys}")
        val monte = rig.getValue("sourcil-l").filterIsInstance<TransfertSvg.Deplacer>().single()
        assertTrue(monte.y < 0f, "sourcil qui ne monte pas : ${monte.y}")

        // Hésitation : main gauche qui monte près du menton.
        val hesite = CueGeste(0.0, 3.0, "nuance", -1)
        val rigH = rigAicha(1_500L, lunettes, hesite)
        val ops = rigH.getValue("poignet-l")
        assertTrue(ops.size >= 5, "main qui ne monte pas : $ops")

        // Explique : une paume s'ouvre, l'autre non (asymétrie).
        val explique = CueGeste(0.0, 3.0, "explique", 1)
        val rigE = rigAicha(1_500L, lunettes, explique)
        val largeurL = rigE.getValue("paume-l").filterIsInstance<TransfertSvg.Etirer>().single().x
        val largeurR = rigE.getValue("paume-r").filterIsInstance<TransfertSvg.Etirer>().single().x
        assertTrue(largeurR > largeurL, "paumes symétriques : $largeurL / $largeurR")
    }

    companion object {
        /** Les15 gestes du moteur — la catégorie2 n'en invente aucun. */
        private val GESTES_TEST = setOf(
            "salut", "presente", "confie", "marque", "ouvre", "hoche", "nuance",
            "question", "accent", "illustre", "explique", "enumere", "compare",
            "rejouit", "ecoute",
        )
    }
}
