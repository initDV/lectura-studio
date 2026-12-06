package io.github.initdv.lectura

import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.SourceDataLine
import kotlin.concurrent.thread

actual class LecteurAudio actual constructor(private val piste: PisteAudio) {
    private var ligne: SourceDataLine? = null
    private var travailleur: Thread? = null

    @Volatile
    private var actif = false

    actual fun demarrer() {
        arreter()
        val format = AudioFormat(piste.cadence.toFloat(), 16, 1, true, false)
        val line = AudioSystem.getSourceDataLine(format)
        line.open(format)
        line.start()
        ligne = line
        actif = true
        val octets = pcm16(piste)
        travailleur = thread(name = "audio-lecteur", isDaemon = true) {
            var pos = 0
            while (actif && pos < octets.size) {
                val n = line.write(octets, pos, minOf(4096, octets.size - pos))
                if (n <= 0) break
                pos += n
            }
            if (actif) runCatching { line.drain() }
        }
    }

    actual fun arreter() {
        actif = false
        // stop() puis close() débloquent un write en attente de buffer.
        ligne?.let { runCatching { it.stop() } }
        travailleur?.join(200)
        travailleur = null
        ligne?.let { runCatching { it.close() } }
        ligne = null
    }

    actual fun positionMs(): Long {
        val line = ligne ?: return 0L
        if (piste.cadence <= 0) return 0L
        return line.longFramePosition * 1000L / piste.cadence
    }
}
