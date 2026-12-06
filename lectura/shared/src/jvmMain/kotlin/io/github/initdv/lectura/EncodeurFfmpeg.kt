package io.github.initdv.lectura

import java.io.File

/**
 * Export MP4 sur desktop — choix D7 (rapport du6 décembre).
 *
 * Décision : **ffmpeg en externe**, détecté sur la machine. C'est le
 * plus simple et le plus fiable côté code : aucun encodeur à embarquer
 * ni à maintenir, qualité maximale, multi-plateformes (Linux, Windows,
 * macOS) avec la même ligne. Hors ligne : aucune requête réseau —
 * ffmpeg travaille localement. L'alternative (embarquer un encodeur
 * H.264) alourdirait le paquet de dizaines de mégaoctets et exposerait
 * une chaîne native par plateforme.
 *
 * Les images arrivent en RGBA brut par pipe (`-f rawvideo`), ffmpeg
 * convertit en yuv420p et encode en H.264.
 */
object EncodeurFfmpeg : Encodeur {

    /** Chemin résolu de ffmpeg, ou null si absent. */
    var chemin: String? = null
        private set

    /** Cherche ffmpeg une fois (PATH, puis emplacements usuels). */
    fun detecter(): String? {
        chemin?.let { return it }
        val candidats = listOf("ffmpeg")
        for (nom in candidats) {
            val trouve = runCatching {
                val p = ProcessBuilder(nom, "-version")
                    .redirectErrorStream(true)
                    .start()
                val ok = p.waitFor() == 0
                p.destroy()
                ok
            }.getOrDefault(false)
            if (trouve) {
                chemin = nom
                return nom
            }
        }
        return null
    }

    override val capacites: Encodeur.Capacites
        get() = if (detecter() != null) {
            Encodeur.Capacites(disponible = true, codecs = listOf("H.264 (libx264)"))
        } else {
            Encodeur.Capacites(
                disponible = false,
                raison = "ffmpeg est introuvable sur cette machine. " +
                    "Installez-le (apt install ffmpeg / winget install ffmpeg) " +
                    "puis relancez l'export.",
            )
        }

    override suspend fun encoder(
        images: Sequence<Encodeur.Image>,
        reglages: Encodeur.Reglages,
        destination: String,
    ) {
        val exe = detecter() ?: error(capacites.raison ?: "ffmpeg introuvable")
        val fichier = File(destination)
        fichier.parentFile?.mkdirs()

        val processus = ProcessBuilder(
            exe, "-y",
            "-f", "rawvideo",
            "-pix_fmt", "rgba",
            "-s", "${reglages.largeur}x${reglages.hauteur}",
            "-r", reglages.imagesParSeconde.toString(),
            "-i", "-",
            "-c:v", "libx264",
            "-preset", "veryfast",
            "-pix_fmt", "yuv420p",
            "-movflags", "+faststart",
            fichier.absolutePath,
        )
            .redirectErrorStream(false)
            .start()

        val erreur = Thread {
            processus.errorStream.bufferedReader().use { r ->
                val dernieres = ArrayDeque<String>(40)
                for (ligne in r.lineSequence()) {
                    dernieres.addLast(ligne)
                    if (dernieres.size > 40) dernieres.removeFirst()
                }
                if (processus.exitValue() !=0) {
                    System.err.println("ffmpeg échec :\n${dernieres.joinToString("\n")}")
                }
            }
        }.apply { isDaemon = true; start() }

        processus.outputStream.use { sortie ->
            for (image in images) {
                check(image.rgba.size == image.largeur * image.hauteur *4) {
                    "image ${image.largeur}×${image.hauteur} : ${image.rgba.size} octets (attendu ${image.largeur * image.hauteur *4})"
                }
                sortie.write(image.rgba)
            }
            sortie.flush()
        }
        val code = processus.waitFor()
        erreur.join(2_000)
        if (code !=0) error("ffmpeg a échoué (code $code)")
    }
}
