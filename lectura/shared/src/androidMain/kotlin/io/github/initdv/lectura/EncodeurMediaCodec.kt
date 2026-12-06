package io.github.initdv.lectura

import android.media.Image
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer

/**
 * Export MP4 sur Android — choix D7 (rapport du6 décembre).
 *
 * **MediaCodec + MediaMuxer natifs** : le plus simple et le plus fiable
 * sur Android — encodeur matériel du téléphone, rien à installer, rien
 * à embarquer. C'est la voie de l'ancien Lectura (`MediaExport.java`),
 * ici sans EGL : les images RGBA sont converties en YUV420 dans les
 * plans du codec (`getInputImage`), ce qui reste portable d'un SoC à
 * l'autre.
 */
object EncodeurMediaCodec : Encodeur {

    override val capacites = Encodeur.Capacites(
        disponible = true,
        codecs = listOf("H.264 (MediaCodec)"),
    )

    override suspend fun encoder(
        images: Sequence<Encodeur.Image>,
        reglages: Encodeur.Reglages,
        destination: String,
    ) {
        val ips = reglages.imagesParSeconde
        val format = MediaFormat.createVideoFormat(
            MediaFormat.MIMETYPE_VIDEO_AVC,
            reglages.largeur,
            reglages.hauteur,
        ).apply {
            setInteger(
                MediaFormat.KEY_BIT_RATE,
                (reglages.largeur * reglages.hauteur * ips /4).coerceIn(2_000_000,12_000_000),
            )
            setInteger(MediaFormat.KEY_FRAME_RATE, ips)
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL,1)
            setInteger(
                MediaFormat.KEY_COLOR_FORMAT,
                MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible,
            )
        }

        val codec = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
        codec.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
        codec.start()
        val muxer = MediaMuxer(destination, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
        var piste = -1
        var muxerDemarre = false
        val info = MediaCodec.BufferInfo()
        val suivantes = images.iterator()

        fun drain(fin: Boolean) {
            while (true) {
                val sortie = codec.dequeueOutputBuffer(info, if (fin)10_000L else 0L)
                if (sortie <0) return
                val buffer = codec.getOutputBuffer(sortie)
                if (buffer != null && info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG ==0 && info.size >0) {
                    if (!muxerDemarre) {
                        piste = muxer.addTrack(codec.outputFormat)
                        muxer.start()
                        muxerDemarre = true
                    }
                    muxer.writeSampleData(piste, buffer, info)
                }
                val eos = info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM !=0
                codec.releaseOutputBuffer(sortie, false)
                if (eos) return
            }
        }

        try {
            var numero =0L
            var fini = false
            while (!fini) {
                val entree = codec.dequeueInputBuffer(10_000L)
                if (entree <0) {
                    drain(false)
                    continue
                }
                if (!suivantes.hasNext()) {
                    codec.queueInputBuffer(
                        entree,0,0, numero *1_000_000L / ips,
                        MediaCodec.BUFFER_FLAG_END_OF_STREAM,
                    )
                    fini = true
                } else {
                    val image = suivantes.next()
                    val img: Image = codec.getInputImage(entree)
                        ?: error("COLOR_FormatYUV420Flexible indisponible sur ce codec")
                    ecrireYuv420(img, image)
                    codec.queueInputBuffer(
                        entree,0, image.largeur * image.hauteur *3 /2,
                        numero *1_000_000L / ips,0,
                    )
                    numero++
                }
                drain(false)
            }
            drain(true)
        } finally {
            runCatching { codec.stop() }
            runCatching { codec.release() }
            runCatching { muxer.release() }
        }
    }

    /**
     * RGBA → YUV420 (BT.601) écrit directement dans les planes du codec,
     * strides compris — compatible YUV420Flexible (I420 comme NV12).
     */
    private fun ecrireYuv420(image: Image, source: Encodeur.Image) {
        val larg = image.width
        val haut = image.height
        val rgba = source.rgba
        val planY = image.planes[0]
        val planU = image.planes[1]
        val planV = image.planes[2]
        val bufY = planY.buffer
        val bufU = planU.buffer
        val bufV = planV.buffer
        val rowY = planY.rowStride
        val rowU = planU.rowStride
        val rowV = planV.rowStride
        val pixU = planU.pixelStride
        val pixV = planV.pixelStride

        for (y in 0 until haut) {
            var offsetLigne = y * larg *4
            for (x in 0 until larg) {
                val r = rgba[offsetLigne].toInt() and 0xFF
                val g = rgba[offsetLigne +1].toInt() and 0xFF
                val b = rgba[offsetLigne +2].toInt() and 0xFF
                offsetLigne +=4

                val yy = ((66 * r +129 * g +25 * b +128) shr 8) +16
                bufY.put(y * rowY + x, yy.coerceIn(0,255).toByte())

                if (y %2 ==0 && x %2 ==0) {
                    val uu = ((-38 * r -74 * g +128 * b +128) shr 8) +128
                    val vv = ((112 * r -94 * g -18 * b +128) shr 8) +128
                    val ligneU = (y shr 1) * rowU
                    val ligneV = (y shr 1) * rowV
                    val colonneU = (x shr 1) * pixU
                    val colonneV = (x shr 1) * pixV
                    bufU.put(ligneU + colonneU, uu.coerceIn(0,255).toByte())
                    bufV.put(ligneV + colonneV, vv.coerceIn(0,255).toByte())
                }
            }
        }
    }
}
