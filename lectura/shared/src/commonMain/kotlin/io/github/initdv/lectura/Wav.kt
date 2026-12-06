package io.github.initdv.lectura

import kotlin.math.sqrt

/**
 * Piste PCM décodée, en mémoire — le format de travail de la bouche.
 *
 * Le WAV est le premier format accepté : il se décode en Kotlin pur,
 * sans dépendance, sur les trois plateformes (choix D7 — voir le
 * rapport ; les formats compressés viendront en expect/actual dédié).
 */
data class PisteAudio(
    /** Échantillons −1..1, canaux mélangés en mono. */
    val echantillons: FloatArray,
    /** Fréquence d'échantillonnage, par seconde. */
    val cadence: Int,
) {
    val dureeMs: Long
        get() = if (cadence <= 0) 0L else echantillons.size * 1000L / cadence
}

class WavInvalide(message: String) : Exception(message)

/**
 * Décode un fichier WAV (RIFF) en PCM : entiers8/16/24/32 bits ou
 * flottants32 bits, mono ou stéréo (les canaux sont mélangés).
 * Toute structure hors périmètre lève [WavInvalide] — jamais de
 * décodage silencieusement faux.
 */
fun decoderWav(donnees: ByteArray): PisteAudio {
    fun octet(pos: Int): Int {
        if (pos !in donnees.indices) throw WavInvalide("truncation à l'octet $pos")
        return donnees[pos].toInt() and 0xFF
    }

    fun entier(pos: Int): Int =
        octet(pos) or (octet(pos + 1) shl 8) or (octet(pos + 2) shl 16) or (octet(pos + 3) shl 24)

    fun texte(pos: Int, n: Int): String {
        if (pos + n > donnees.size) throw WavInvalide("étiquette tronquée à $pos")
        return donnees.copyOfRange(pos, pos + n).decodeToString()
    }

    if (donnees.size < 44 || texte(0, 4) != "RIFF" || texte(8, 4) != "WAVE") {
        throw WavInvalide("ce n'est pas un fichier WAV (RIFF/WAVE)")
    }

    var format = 0
    var canaux = 0
    var cadence = 0
    var bits = 0
    var data: ByteArray? = null

    var pos = 12
    while (pos + 8 <= donnees.size) {
        val etiquette = texte(pos, 4)
        val taille = entier(pos + 4).let { if (it < 0) throw WavInvalide("taille de chunk négative") else it }
        val debut = pos + 8
        if (debut + taille > donnees.size) throw WavInvalide("chunk \"$etiquette\" tronqué")
        when (etiquette) {
            "fmt " -> {
                if (taille < 16) throw WavInvalide("chunk fmt trop court")
                // Les champs de fmt sont des entiers de16 bits sauf la
                // cadence (32 bits) : lire4 octets masque avec le champ
                // voisin (format=1 + canaux=1 donnait65537 = 0x00010001).
                format = entier(debut).let { it and 0xFFFF }
                canaux = entier(debut + 2).let { it and 0xFFFF }
                cadence = entier(debut + 4)
                bits = entier(debut + 14).let { it and 0xFFFF }
            }
            "data" -> data = donnees.copyOfRange(debut, debut + taille)
        }
        pos = debut + taille + (taille and 1) // chunks alignés sur paire
    }

    val morceau = data ?: throw WavInvalide("chunk data absent")
    if (canaux < 1 || canaux > 2) throw WavInvalide("$canaux canaux non pris en charge")
    if (cadence < 8_000 || cadence > 192_000) throw WavInvalide("cadence $cadence inattendue")
    val octetsParSample = bits / 8
    if (octetsParSample < 1) throw WavInvalide("$bits bits par échantillon")
    val parFrame = octetsParSample * canaux
    if (parFrame <= 0) throw WavInvalide("trame vide")
    val frames = morceau.size / parFrame
    val sorties = FloatArray(frames * canaux)

    fun petitEntier(debut: Int, octets: Int): Int {
        var v = octetDans(morceau, debut)
        for (i in 1 until octets) v = v or (octetDans(morceau, debut + i) shl (8 * i))
        return v
    }

    for (f in 0 until frames) {
        for (c in 0 until canaux) {
            val debut = f * parFrame + c * octetsParSample
            val v = when {
                format == 3 && bits == 32 -> Float.fromBits(petitEntier(debut, 4))
                format == 1 && bits == 8 -> (petitEntier(debut, 1) - 128) / 128f
                format == 1 && bits == 16 -> petitEntier(debut, 2).toShort() / 32768f
                format == 1 && bits == 24 -> petitEntier(debut, 3).let {
                    val signe = if (it and 0x800000 != 0) it or -0x1000000 else it
                    signe / 8388608f
                }
                format == 1 && bits == 32 -> petitEntier(debut, 4) / 2147483648f
                else -> throw WavInvalide("format $format / $bits bits non pris en charge")
            }
            sorties[f * canaux + c] = v
        }
    }

    // Mono : les canaux mélangés en moyenne.
    val mono = if (canaux == 1) sorties else FloatArray(frames) { i ->
        (sorties[i * 2] + sorties[i * 2 + 1]) * 0.5f
    }
    return PisteAudio(mono, cadence)
}

private fun octetDans(tampon: ByteArray, pos: Int): Int =
    if (pos in tampon.indices) tampon[pos].toInt() and 0xFF else throw WavInvalide("débordement à $pos")

/**
 * PCM16 bits little-endian, mono — le format parlé aux périphériques de
 * lecture (SourceDataLine sur desktop, AudioTrack sur Android).
 */
fun pcm16(piste: PisteAudio): ByteArray {
    val e = piste.echantillons
    val out = ByteArray(e.size * 2)
    for (i in e.indices) {
        val v = (e[i].coerceIn(-1f, 1f) * 32767f).toInt()
        out[i * 2] = (v and 0xFF).toByte()
        out[i * 2 + 1] = ((v shr 8) and 0xFF).toByte()
    }
    return out
}

/**
 * Enveloppe du son en [tMs] : RMS d'une fenêtre glissante, ramené à0..1.
 *
 * La parole se situe autour de0,1–0,25 de RMS ; le facteur4 place le
 * niveau courant dans la zone utile sans écrêter les transitoires.
 */
fun enveloppe(piste: PisteAudio, tMs: Long, fenetreMs: Int = 25): Float {
    val n = piste.echantillons.size
    if (n == 0 || piste.cadence <= 0) return 0f
    val centre = (tMs * piste.cadence / 1000L).toInt()
    val demi = (fenetreMs * piste.cadence) / 2000
    val debut = (centre - demi).coerceIn(0, n)
    val fin = (centre + demi).coerceIn(debut, n)
    if (fin <= debut) return 0f
    var somme = 0.0
    for (i in debut until fin) {
        val v = piste.echantillons[i].toDouble()
        somme += v * v
    }
    val rms = sqrt(somme / (fin - debut))
    return (rms * 4.0).coerceIn(0.0, 1.0).toFloat()
}
