package io.github.initdv.lectura

import kotlin.math.PI
import kotlin.math.sin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Bloc2b.3 — audio importé : décodeur WAV, enveloppe, PCM16, bouche.
 * Le WAV de test est construit à la main, octet par octet, pour que le
 * test ne dépende d'aucun fichier externe.
 */
class AudioTest : TestDeBase() {

    /** WAV PCM16 mono little-endian. */
    private fun wav(cadence: Int, echantillons: ShortArray): ByteArray {
        val donnees = ByteArray(echantillons.size * 2)
        for (i in echantillons.indices) {
            donnees[i * 2] = (echantillons[i].toInt() and 0xFF).toByte()
            donnees[i * 2 + 1] = ((echantillons[i].toInt() shr 8) and 0xFF).toByte()
        }
        val tailleFichier = 36 + donnees.size
        val sortie = ByteArray(44 + donnees.size)
        fun ecrireTexte(pos: Int, t: String) { for (i in t.indices) sortie[pos + i] = t[i].toByte() }
        fun ecrireEntier(pos: Int, v: Int) {
            sortie[pos] = (v and 0xFF).toByte()
            sortie[pos + 1] = ((v shr 8) and 0xFF).toByte()
            sortie[pos + 2] = ((v shr 16) and 0xFF).toByte()
            sortie[pos + 3] = ((v shr 24) and 0xFF).toByte()
        }
        ecrireTexte(0, "RIFF")
        ecrireEntier(4, tailleFichier)
        ecrireTexte(8, "WAVE")
        ecrireTexte(12, "fmt ")
        ecrireEntier(16, 16)
        ecrireEntier(20, 1) // PCM
        ecrireEntier(22, 1) // mono
        ecrireEntier(24, cadence)
        ecrireEntier(28, cadence * 2)
        ecrireEntier(32, 2)
        ecrireEntier(34, 16)
        ecrireTexte(36, "data")
        ecrireEntier(40, donnees.size)
        donnees.copyInto(sortie, 44)
        return sortie
    }

    @Test
    fun unWavValideSeDecode() {
        val cadence = 8000
        val bruts = ShortArray(800) { i -> (sin(2 * PI * i / 80.0) * 20000).toInt().toShort() }
        val piste = decoderWav(wav(cadence, bruts))
        assertEquals(cadence, piste.cadence)
        assertEquals(bruts.size, piste.echantillons.size)
        assertEquals(100L, piste.dureeMs)
        // Un échantillon au premier tour : sin(0) =0.
        assertTrue(kotlin.math.abs(piste.echantillons[0]) < 0.01f)
        // L'amplitude suit la source (20000/32768 ≈0,61).
        val max = piste.echantillons.max()
        assertTrue(max in 0.55f..0.67f, "amplitude inattendue : $max")
    }

    @Test
    fun unFichierEtrangerEstRefuse() {
        assertFailsWith<WavInvalide> { decoderWav(ByteArray(64) { 0x42 }) }
        assertFailsWith<WavInvalide> { decoderWav("RIFF".toByteArray() + ByteArray(60)) }
    }

    @Test
    fun unWavTronqueEstRefuse() {
        val complet = wav(8000, ShortArray(100) { 1000 })
        assertFailsWith<WavInvalide> { decoderWav(complet.copyOfRange(0, 60)) }
    }

    @Test
    fun lEnveloppeSuitLeNiveau() {
        val silence = PisteAudio(FloatArray(8000), 8000)
        assertEquals(0f, enveloppe(silence, 500L))
        val fort = PisteAudio(FloatArray(8000) { 0.5f }, 8000)
        val niveau = enveloppe(fort, 500L)
        assertTrue(niveau in 0.9f..1.0f, "niveau fort inattendu : $niveau")
        val nulle = enveloppe(fort, 5_000L) // hors piste
        assertEquals(0f, nulle)
    }

    @Test
    fun lePcm16FaitAllerRetour() {
        val piste = PisteAudio(floatArrayOf(0f, 0.5f, -0.5f, 1f, -1f), 8000)
        val octets = pcm16(piste)
        assertEquals(10, octets.size)
        // Réinterprétation : 0,5 ≈ 16383.
        val v = (octets[2].toInt() and 0xFF) or ((octets[3].toInt() shl 8) and 0xFF00)
        val signe = if (v >= 0x8000) v - 0x10000 else v
        assertTrue(signe in 16300..16450, "pcm16 inattendu : $signe")
    }

    @Test
    fun laBoucheSuitLeNiveau() {
        val repos = boucheAuNiveau(0.0)
        assertEquals(1.0, repos[0], 1e-9)
        assertEquals(0.0, repos[1], 1e-9)
        val ouvert = boucheAuNiveau(1.0)
        assertTrue(ouvert[1] > 3.0, "ouverture maximale inattendue : ${ouvert[1]}")
        val demi = boucheAuNiveau(0.5)
        assertTrue(demi[1] in 0.5..2.5, "ouverture médiane inattendue : ${demi[1]}")
        assertFalse(boucheParle(0.01))
        assertTrue(boucheParle(0.5))
    }
}
