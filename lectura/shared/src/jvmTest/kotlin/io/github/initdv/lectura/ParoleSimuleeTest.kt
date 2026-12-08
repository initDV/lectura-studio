package io.github.initdv.lectura

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Chronologie de phrases du sous-titre de la scène : le découpage et les
 * durées viennent du même modèle que la bouche ([SimulateurParole]), le
 * sous-titre qui « suit la lecture » ne peut donc pas désaccorder la
 * bouche. Le point sensible : une durée réelle différente de l'estimation
 * (synthèse vocale, audio importé) étire les bornes proportionnellement.
 */
class ParoleSimuleeTest {

    @Test
    fun decoupeEnPhrases() {
        val p = SimulateurParole("Bonjour tout le monde. Comment ça va ? Très bien !")
        assertEquals(
            listOf("Bonjour tout le monde.", "Comment ça va ?", "Très bien !"),
            p.phrases,
        )
    }

    @Test
    fun phraseAuFilDuTemps() {
        val p = SimulateurParole("Une première phrase. Une seconde phrase.")
        assertEquals("Une première phrase.", p.phraseA(0L, p.dureeMs))
        assertEquals("Une seconde phrase.", p.phraseA(p.dureeMs - 1, p.dureeMs))
        // Après la fin : la dernière phrase reste affichée.
        assertEquals("Une seconde phrase.", p.phraseA(p.dureeMs + 5_000L, p.dureeMs))
    }

    @Test
    fun dureeReelleEtireLesBornes() {
        // Durée réelle double : à mi-chemin réel correspond le même instant
        // estimé qu'à mi-chemin du modèle → la même phrase, quoi qu'il arrive.
        val p = SimulateurParole("Alpha beta gamma. Delta epsilon zeta.")
        val attendu = p.phraseA(p.dureeMs / 2, p.dureeMs)
        assertEquals(attendu, p.phraseA(p.dureeMs, p.dureeMs * 2))
    }

    @Test
    fun phraseFinaleSansPonctuation() {
        val p = SimulateurParole("Pas de point final")
        assertEquals(listOf("Pas de point final"), p.phrases)
        assertEquals("Pas de point final", p.phraseA(0L, p.dureeMs))
    }

    @Test
    fun texteVideSansPhrase() {
        val p = SimulateurParole("   ")
        assertTrue(p.phrases.isEmpty())
        assertEquals("", p.phraseA(0L, 0L))
    }
}
