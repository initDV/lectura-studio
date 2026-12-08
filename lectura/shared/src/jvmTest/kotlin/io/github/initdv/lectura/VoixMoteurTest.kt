package io.github.initdv.lectura

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Pont de voix sur desktop : l'ancien moteur n'existe pas encore en jvm,
 * le pont doit le dire explicitement (aucune fausse promesse, aucun
 * téléchargement) et l'audio de synthèse doit se marquer proprement.
 */
class VoixMoteurTest {

    @Test
    fun moteurAbsentSurDesktop() {
        assertFalse(VoixMoteur.supporte, "le moteur de voix n'est pas encore porté en jvm")
        assertTrue(VoixMoteur.lister().isEmpty())
        assertTrue(VoixMoteur.absence.isNotBlank())
    }

    @Test
    fun syntheseEchoueeNeLaissePasDePiste() {
        val audio = EtatAudio()
        audio.chargerSynthese("voix|texte", byteArrayOf(1, 2, 3))
        assertFalse(audio.charge)
        assertFalse(audio.synthetisee)
        assertNull(audio.cleSynthese)
        assertNotNull(audio.erreur)
    }

    @Test
    fun pisteImporteeJamaisMarqueeSynthetisee() {
        val audio = EtatAudio()
        audio.charger("import.wav", byteArrayOf(1, 2, 3))
        assertFalse(audio.synthetisee)
        assertNull(audio.cleSynthese)
        audio.chargerSynthese("voix|texte", byteArrayOf(1, 2, 3))
        audio.charger("import.wav", byteArrayOf(1, 2, 3))
        assertFalse(audio.synthetisee, "un import remet le marqueur à faux")
        assertNull(audio.cleSynthese)
    }

    @Test
    fun cleDeSyntheseRejeteeSiTexteChange() {
        val audio = EtatAudio()
        audio.chargerSynthese("estelle|Bonjour", wavValide())
        assertTrue(audio.charge)
        assertTrue(audio.synthetisee)
        assertEquals("estelle|Bonjour", audio.cleSynthese)
        // La même voix mais un autre texte : la clé ne correspond plus.
        assertFalse(audio.cleSynthese == "estelle|Bonjour le monde")
        audio.oublier()
        assertFalse(audio.synthetisee)
        assertNull(audio.cleSynthese)
    }

    /** WAV PCM16 mono 8 kHz minimal (44 octets d'en-tête + 8 échantillons). */
    private fun wavValide(): ByteArray {
        val donnees = ByteArray(44 + 8 * 2)
        fun texte(pos: Int, s: String) {
            for ((i, c) in s.withIndex()) donnees[pos + i] = c.code.toByte()
        }
        fun entier(pos: Int, v: Int) {
            for (i in 0..3) donnees[pos + i] = ((v shr (8 * i)) and 0xFF).toByte()
        }
        fun court(pos: Int, v: Int) {
            donnees[pos] = (v and 0xFF).toByte()
            donnees[pos + 1] = ((v shr 8) and 0xFF).toByte()
        }
        texte(0, "RIFF")
        entier(4, 36 + 16)
        texte(8, "WAVE")
        texte(12, "fmt ")
        entier(16, 16)
        court(20, 1)
        court(22, 1)
        entier(24, 8000)
        entier(28, 16000)
        court(32, 2)
        court(34, 16)
        texte(36, "data")
        entier(40, 16)
        return donnees
    }
}
