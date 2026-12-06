package io.github.initdv.lectura

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlin.concurrent.thread

actual class LecteurAudio actual constructor(private val piste: PisteAudio) {
    private var piste2: AudioTrack? = null
    private var travailleur: Thread? = null

    @Volatile
    private var actif = false

    actual fun demarrer() {
        arreter()
        val format = AudioFormat.Builder()
            .setSampleRate(piste.cadence)
            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
            .build()
        val minimum = AudioTrack.getMinBufferSize(
            piste.cadence,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT,
        )
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build(),
            )
            .setAudioFormat(format)
            .setBufferSizeInBytes(maxOf(minimum, 8192))
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()
        track.play()
        piste2 = track
        actif = true
        val octets = pcm16(piste)
        travailleur = thread(name = "audio-lecteur", isDaemon = true) {
            var pos = 0
            while (actif && pos < octets.size) {
                val n = track.write(octets, pos, minOf(4096, octets.size - pos))
                if (n <= 0) break
                pos += n
            }
        }
    }

    actual fun arreter() {
        actif = false
        // stop() débloque un write en attente de buffer avant la libération.
        piste2?.let { runCatching { it.stop() } }
        travailleur?.join(200)
        travailleur = null
        piste2?.let { runCatching { it.release() } }
        piste2 = null
    }

    actual fun positionMs(): Long {
        val track = piste2 ?: return 0L
        if (piste.cadence <= 0) return 0L
        return track.playbackHeadPosition * 1000L / piste.cadence
    }
}
