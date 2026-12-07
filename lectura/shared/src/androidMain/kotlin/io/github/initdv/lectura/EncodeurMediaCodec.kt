package io.github.initdv.lectura

import android.graphics.Bitmap
import android.media.MediaCodec
import android.media.MediaCodecInfo
import android.media.MediaFormat
import android.media.MediaMuxer
import android.opengl.EGL14
import android.opengl.EGLConfig
import android.opengl.EGLContext
import android.opengl.EGLDisplay
import android.opengl.EGLExt
import android.opengl.EGLSurface
import android.opengl.GLES20
import android.opengl.GLUtils
import android.view.Surface
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder

/**
 * Export MP4 sur Android — reprise fidèle de `MediaExport.java` (v1.1.6).
 *
 * Méthode de l'ancien moteur, inchangée :
 *  - rasterisation dans un **bitmap logiciel ARGB_8888** (jamais un
 *    bitmap matériel) ;
 *  - upload GL (`texSubImage2D`) vers une texture, puis le quad est
 *    dessiné dans la **surface d'entrée du codec** (`COLOR_FormatSurface`)
 *    avec le PTS par `eglPresentationTimeANDROID` — c'est le seul
 *    passage vers MediaCodec de l'ancien code ;
 *  - `MediaMuxer` MP4, `fastStart` (moov en tête) et vérification du
 *    fichier produit avant publication.
 *
 * Le rendu de la scène reste Compose (menu Export inchangé) : les images
 * arrivent en RGBA et sont recopiées dans le bitmap logiciel, comme
 * l'ancien recopiait son `Picture` dans le sien.
 */
object EncodeurMediaCodec : Encodeur {

    override val capacites = Encodeur.Capacites(
        disponible = true,
        codecs = listOf("H.264 (MediaCodec, surface EGL)"),
    )

    override suspend fun encoder(
        images: Sequence<Encodeur.Image>,
        reglages: Encodeur.Reglages,
        destination: String,
    ) {
        val larg = reglages.largeur
        val haut = reglages.hauteur
        val ips = reglages.imagesParSeconde
        val fichier = File(destination)
        fichier.parentFile?.mkdirs()
        marque(fichier, "entree")

        // Clés de format identiques à MediaExport.video().
        val format = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, larg, haut).apply {
            setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatSurface)
            setInteger(MediaFormat.KEY_FRAME_RATE, ips)
            setInteger(
                MediaFormat.KEY_BIT_RATE,
                (larg * haut * ips /4).coerceIn(2_000_000,12_000_000),
            )
            setInteger(MediaFormat.KEY_I_FRAME_INTERVAL,2)
            setInteger(MediaFormat.KEY_COLOR_RANGE, MediaFormat.COLOR_RANGE_LIMITED)
            setInteger(MediaFormat.KEY_COLOR_STANDARD, MediaFormat.COLOR_STANDARD_BT709)
            setInteger(MediaFormat.KEY_COLOR_TRANSFER, MediaFormat.COLOR_TRANSFER_SDR_VIDEO)
            setInteger(
                MediaFormat.KEY_PROFILE,
                MediaCodecInfo.CodecProfileLevel.AVCProfileBaseline,
            )
        }

        var codec: MediaCodec? = null
        var fenetre: Surface? = null
        var egl: Egl? = null
        var muxer: MediaMuxer? = null
        var bitmap: Bitmap? = null
        try {
            // Vars non nulles locales : les closures (drain) capturent
            // celles-ci, le finally nettoie celles-là, y compris si une
            // exception arrive avant la fin de l'initialisation.
            val c = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC)
            codec = c
            marque(fichier, "codec=" + c.name)
            c.configure(format, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
            marque(fichier, "configure")
            val f = c.createInputSurface()
            fenetre = f
            marque(fichier, "surface")
            val e = Egl(f, larg, haut)
            egl = e
            marque(fichier, "egl")
            c.start()
            marque(fichier, "start")
            val m = MediaMuxer(fichier.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            muxer = m
            val bmp = Bitmap.createBitmap(larg, haut, Bitmap.Config.ARGB_8888)
            bitmap = bmp

            val info = MediaCodec.BufferInfo()
            var piste = -1
            var demarre = false
            var fini = false

            fun drain(attendre: Boolean) {
                while (true) {
                    val index = c.dequeueOutputBuffer(info, if (attendre)20_000L else 0L)
                    if (index == MediaCodec.INFO_TRY_AGAIN_LATER) return
                    if (index == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                        piste = m.addTrack(c.outputFormat)
                        m.start()
                        demarre = true
                        continue
                    }
                    if (index >=0) {
                        try {
                            if (info.size >0 && info.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG ==0) {
                                val tampon = c.getOutputBuffer(index)
                                    ?: throw IllegalStateException("tampon de sortie absent")
                                if (!demarre) throw IllegalStateException("piste non initialisée")
                                tampon.position(info.offset)
                                tampon.limit(info.offset + info.size)
                                m.writeSampleData(piste, tampon, info)
                            }
                            if (info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM !=0) fini = true
                        } finally {
                            c.releaseOutputBuffer(index,false)
                        }
                        if (fini) return
                    }
                }
            }

            var numero =0L
            for (image in images) {
                check(image.rgba.size == larg * haut *4) {
                    "image ${image.largeur}×${image.hauteur} : ${image.rgba.size} octets"
                }
                // Bitmap logiciel ARGB_8888, comme l'ancien :
                // canvas.drawPicture → ce même type de bitmap.
                bmp.copyPixelsFromBuffer(ByteBuffer.wrap(image.rgba))
                e.blit(bmp, numero *1_000_000L / ips)
                if (numero ==0L) marque(fichier, "blit-0")
                drain(false)
                numero++
            }
            check(numero >0) { "aucune image à encoder" }
            marque(fichier, "fin-boucle")
            c.signalEndOfInputStream()
            marque(fichier, "eos")
            val limite = System.currentTimeMillis() +10_000
            while (!fini) {
                drain(true)
                if (!fini && System.currentTimeMillis() > limite) {
                    throw IllegalStateException("l'encodeur ne répond plus")
                }
            }
            m.stop()
        } finally {
            runCatching { muxer?.release() }
            runCatching { bitmap?.recycle() }
            runCatching { egl?.close() }
            runCatching { fenetre?.release() }
            runCatching { codec?.release() }
        }

        // Même finition que l'ancien : moov en tête (lecture immédiate)
        // puis contrôle que le fichier produit est réellement décodable.
        marque(fichier, "faststart")
        fastStart(fichier)
        verify(fichier, larg, haut)
        marque(fichier, "fin")
    }

    /**
     * Marqueur d'étape d'export (diagnostic) : écrit l'étape courante
     * dans `encode-etape.txt` à côté de la destination, pour la relire
     * même quand les journaux CI sont inaccessibles.
     */
    private fun marque(fichier: File, etape: String) {
        runCatching { File(fichier.parentFile, "encode-etape.txt").writeText(etape) }
    }

    // -------------------------------------------------------- moov en tête

    /**
     * Déplace la boîte `moov` avant `mdat` — port de
     * `MediaExport.fastStart` (lecture immédiate du MP4 par tous les
     * lecteurs). Les offsets des échantillons (`stco`) sont décalés de
     * la taille du moov.
     */
    private fun fastStart(entree: File) {
        val resultat = File(entree.parentFile, "faststart-${entree.name}")
        var deplace = false
        try {
            val donnees = entree.readBytes()
            var pos =0
            var tete =0
            var mdat = -1
            var moov = -1
            var tailleMoov =0
            while (pos +8 <= donnees.size) {
                var n = boiteInt(donnees, pos).toLong() and 0xFFFFFFFFL
                val genre = boiteInt(donnees, pos +4)
                var h =8
                if (n ==1L) {
                    n = boiteLong(donnees, pos +8)
                    h =16
                }
                if (n ==0L) n = (donnees.size - pos).toLong()
                if (n < h || n > donnees.size - pos) {
                    throw IllegalStateException("boîte MP4 invalide")
                }
                when (genre) {
                    fourcc("ftyp") -> tete = pos + n.toInt()
                    fourcc("mdat") -> if (mdat <0) mdat = pos
                    fourcc("moov") -> {
                        moov = pos
                        tailleMoov = n.toInt()
                    }
                }
                pos += n.toInt()
            }
            if (moov <0 || mdat <0 || moov < mdat || tete > mdat) return // déjà en tête
            if (tailleMoov >32 *1024 *1024) return // moov géant : laisser tel quel

            // Le bloc moov est copié à part pour réécrire ses offsets.
            val ajuste = donnees.copyOfRange(moov, moov + tailleMoov)
            deplacerOffsets(ajuste, tete, tailleMoov)

            resultat.outputStream().use { sortie ->
                sortie.write(donnees,0, tete)
                sortie.write(ajuste)
                sortie.write(donnees, tete, moov - tete)
                sortie.write(donnees, moov + tailleMoov, donnees.size - moov - tailleMoov)
            }
            deplace = true
        } finally {
            if (deplace) resultat.renameTo(entree)
            resultat.delete()
        }
    }

    /** Parcourt le bloc `moov` et décale les offsets ≥ tete. */
    private fun deplacerOffsets(b: ByteArray, tete: Int, tailleMoov: Int) {
        fun parcourir(debut: Int, fin: Int) {
            var i = debut
            while (i +8 <= fin) {
                var n = boiteInt(b, i).toLong() and 0xFFFFFFFFL
                val genre = boiteInt(b, i +4)
                var h =8
                if (n ==1L) {
                    n = boiteLong(b, i +8)
                    h =16
                }
                if (n ==0L) n = (fin - i).toLong()
                if (n < h || n > fin - i) return
                val suivant = i + n.toInt()
                when (genre) {
                    fourcc("stco") -> {
                        val compte = boiteInt(b, i + h +4)
                        var j =0
                        while (j < compte && i + h +8 + j *4 +4 <= fin) {
                            val k = i + h +8 + j *4
                            val ancien = boiteInt(b, k).toLong() and 0xFFFFFFFFL
                            if (ancien >= tete) {
                                ecrireInt(b, k, (ancien + tailleMoov).toInt())
                            }
                            j++
                        }
                    }
                    fourcc("moov"), fourcc("trak"), fourcc("mdia"), fourcc("minf"), fourcc("stbl") ->
                        parcourir(i + h, suivant)
                }
                i = suivant
            }
        }
        parcourir(0, b.size)
    }

    // ------------------------------------------------------------- contrôle

    /** Contrôle minimal mais réel : la piste vidéo a les bonnes dimensions. */
    private fun verify(fichier: File, larg: Int, haut: Int) {
        val extracteur = android.media.MediaExtractor()
        try {
            extracteur.setDataSource(fichier.absolutePath)
            var video = false
            for (i in 0 until extracteur.trackCount) {
                val x = extracteur.getTrackFormat(i)
                val mime = x.getString(MediaFormat.KEY_MIME) ?: continue
                if (mime.startsWith("video/")) {
                    video = x.getInteger(MediaFormat.KEY_WIDTH) == larg &&
                        x.getInteger(MediaFormat.KEY_HEIGHT) == haut
                }
            }
            if (!video) throw IllegalStateException("piste vidéo absente ou dimensions incorrectes")
        } finally {
            extracteur.release()
        }
    }

    private fun fourcc(s: String): Int =
        ((s[0].code shl 24) or (s[1].code shl 16) or (s[2].code shl 8) or s[3].code)

    private fun boiteInt(b: ByteArray, pos: Int): Int =
        ((b[pos].toInt() and 0xFF) shl 24) or
            ((b[pos +1].toInt() and 0xFF) shl 16) or
            ((b[pos +2].toInt() and 0xFF) shl 8) or
            (b[pos +3].toInt() and 0xFF)

    private fun boiteLong(b: ByteArray, pos: Int): Long =
        ((boiteInt(b, pos).toLong() and 0xFFFFFFFFL) shl 32) or
            (boiteInt(b, pos +4).toLong() and 0xFFFFFFFFL)

    private fun ecrireInt(b: ByteArray, pos: Int, v: Int) {
        b[pos] = ((v ushr 24) and 0xFF).toByte()
        b[pos +1] = ((v ushr 16) and 0xFF).toByte()
        b[pos +2] = ((v ushr 8) and 0xFF).toByte()
        b[pos +3] = (v and 0xFF).toByte()
    }

    // ------------------------------------------------------------ EGL / GL

    /**
     * Port de `MediaExport.Egl` : contexte EGL2 sur la surface d'entrée
     * du codec, texture RGBA, quad plein écran, PTS par
     * `eglPresentationTimeANDROID`.
     */
    private class Egl(cible: Surface, private val larg: Int, private val haut: Int) : AutoCloseable {
        private var display: EGLDisplay = EGL14.EGL_NO_DISPLAY
        private var context: EGLContext = EGL14.EGL_NO_CONTEXT
        private var surface: EGLSurface = EGL14.EGL_NO_SURFACE
        private val vertex = ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder()).asFloatBuffer()
        private var programme =0
        private var texture =0
        private var xy =0
        private var uv =0

        init {
            try {
                display = EGL14.eglGetDisplay(EGL14.EGL_DEFAULT_DISPLAY)
                val version = IntArray(2)
                requiert(EGL14.eglInitialize(display, version,0, version,1))
                val spec = intArrayOf(
                    EGL14.EGL_RED_SIZE,8,
                    EGL14.EGL_GREEN_SIZE,8,
                    EGL14.EGL_BLUE_SIZE,8,
                    EGL14.EGL_RENDERABLE_TYPE, EGL14.EGL_OPENGL_ES2_BIT,
                    EGL_RECORDABLE_ANDROID,1,
                    EGL14.EGL_NONE,
                )
                val configs = arrayOfNulls<EGLConfig>(1)
                val compteur = IntArray(1)
                // Dernier argument = décalage dans `compteur` (0, comme
                // MediaExport) : passer1 sur un tableau de taille1 fait
                // échouer eglChooseConfig (« length - num_configOffset < 1 »).
                requiert(EGL14.eglChooseConfig(display, spec,0, configs,0,1, compteur,0) && compteur[0] ==1)
                context = EGL14.eglCreateContext(
                    display, configs[0], EGL14.EGL_NO_CONTEXT,
                    intArrayOf(EGL14.EGL_CONTEXT_CLIENT_VERSION,2, EGL14.EGL_NONE),0,
                )
                surface = EGL14.eglCreateWindowSurface(display, configs[0], cible, intArrayOf(EGL14.EGL_NONE),0)
                requiert(EGL14.eglMakeCurrent(display, surface, surface, context))
                val max = IntArray(1)
                GLES20.glGetIntegerv(GLES20.GL_MAX_TEXTURE_SIZE, max,0)
                if (maxOf(larg, haut) > max[0]) {
                    throw IllegalStateException("texture vidéo trop grande (limite GPU : ${max[0]})")
                }
                val sommet = shader(
                    GLES20.GL_VERTEX_SHADER,
                    "attribute vec2 aPos;attribute vec2 aUv;varying vec2 uv;" +
                        "void main(){uv=aUv;gl_Position=vec4(aPos,0.0,1.0);}",
                )
                val fragment = shader(
                    GLES20.GL_FRAGMENT_SHADER,
                    "#ifdef GL_FRAGMENT_PRECISION_HIGH\nprecision highp float;\n" +
                        "#else\nprecision mediump float;\n#endif\n" +
                        "varying vec2 uv;uniform sampler2D img;" +
                        "void main(){gl_FragColor=texture2D(img,uv);}",
                )
                programme = GLES20.glCreateProgram()
                GLES20.glAttachShader(programme, sommet)
                GLES20.glAttachShader(programme, fragment)
                GLES20.glLinkProgram(programme)
                val ok = IntArray(1)
                GLES20.glGetProgramiv(programme, GLES20.GL_LINK_STATUS, ok,0)
                if (ok[0] ==0) throw IllegalStateException(GLES20.glGetProgramInfoLog(programme))
                GLES20.glDeleteShader(sommet)
                GLES20.glDeleteShader(fragment)
                GLES20.glUseProgram(programme)
                GLES20.glGenTextures(1, ok,0)
                texture = ok[0]
                xy = GLES20.glGetAttribLocation(programme, "aPos")
                uv = GLES20.glGetAttribLocation(programme, "aUv")
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texture)
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR)
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR)
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE)
                GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE)
                vertex.put(
                    floatArrayOf(
                        -1f,-1f,0f,1f,
                        1f,-1f,1f,1f,
                        -1f,1f,0f,0f,
                        1f,1f,1f,0f,
                    ),
                )
                GLES20.glEnableVertexAttribArray(xy)
                GLES20.glEnableVertexAttribArray(uv)
                vertex.position(0)
                GLES20.glVertexAttribPointer(xy,2, GLES20.GL_FLOAT,false,16, vertex)
                vertex.position(2)
                GLES20.glVertexAttribPointer(uv,2, GLES20.GL_FLOAT,false,16, vertex)
                GLES20.glViewport(0,0, larg, haut)
                GLES20.glTexImage2D(
                    GLES20.GL_TEXTURE_2D,0, GLES20.GL_RGBA, larg, haut,0,
                    GLES20.GL_RGBA, GLES20.GL_UNSIGNED_BYTE, null,
                )
                verifierGl()
            } catch (e: Exception) {
                close()
                throw e
            }
        }

        fun blit(image: Bitmap, ptsUs: Long) {
            GLUtils.texSubImage2D(GLES20.GL_TEXTURE_2D,0,0,0, image)
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP,0,4)
            verifierGl()
            requiert(EGLExt.eglPresentationTimeANDROID(display, surface, ptsUs *1000))
            requiert(EGL14.eglSwapBuffers(display, surface))
        }

        private fun shader(kind: Int, source: String): Int {
            val s = GLES20.glCreateShader(kind)
            GLES20.glShaderSource(s, source)
            GLES20.glCompileShader(s)
            val ok = IntArray(1)
            GLES20.glGetShaderiv(s, GLES20.GL_COMPILE_STATUS, ok,0)
            if (ok[0] ==0) throw IllegalStateException(GLES20.glGetShaderInfoLog(s))
            return s
        }

        private fun verifierGl() {
            val code = GLES20.glGetError()
            if (code != GLES20.GL_NO_ERROR) {
                throw IllegalStateException("OpenGL :0x${Integer.toHexString(code)}")
            }
        }

        private fun requiert(ok: Boolean) {
            if (!ok) throw IllegalStateException("EGL :0x${Integer.toHexString(EGL14.eglGetError())}")
        }

        override fun close() {
            if (display != EGL14.EGL_NO_DISPLAY) {
                EGL14.eglMakeCurrent(
                    display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT,
                )
                if (surface != EGL14.EGL_NO_SURFACE) EGL14.eglDestroySurface(display, surface)
                if (context != EGL14.EGL_NO_CONTEXT) EGL14.eglDestroyContext(display, context)
                EGL14.eglReleaseThread()
                EGL14.eglTerminate(display)
            }
            display = EGL14.EGL_NO_DISPLAY
            context = EGL14.EGL_NO_CONTEXT
            surface = EGL14.EGL_NO_SURFACE
        }

        private companion object {
            const val EGL_RECORDABLE_ANDROID =0x3142
        }
    }
}
