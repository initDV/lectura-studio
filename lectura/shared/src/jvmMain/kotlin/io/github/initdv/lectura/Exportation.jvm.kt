package io.github.initdv.lectura

import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toAwtImage
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Desktop : le fichier est écrit tel quel dans le dossier Vidéos de
 * l'utilisateur (ou `Lectura/` dans son répertoire personnel s'il n'y
 * en a pas) — c'est là qu'on le retrouve.
 */
actual fun dossierExport(): String {
    val maison = System.getProperty("user.home") ?: "."
    val videos = File(maison, "Videos")
    val dossier = if (videos.isDirectory) videos else File(maison, "Lectura")
    dossier.mkdirs()
    return dossier.absolutePath
}

actual fun publierExport(fichier: String): String = fichier

actual fun heureDeFichier(): String =
    SimpleDateFormat("yyyyMMdd-HHmmss", Locale.ROOT).format(Date())

/**
 * RGBA8 depuis l'image de rendu Skiko : `getRGB` donne les pixels en
 * ARGB (quelle que soit la configuration interne du BufferedImage),
 * la conversion en octets R,G,B,A suit — un million de pixels par
 * frame, la boucle reste en primitives.
 */
actual fun extraireRgba(image: ImageBitmap): ByteArray {
    val awt = image.toAwtImage()
    val l = awt.width
    val h = awt.height
    val pixels = IntArray(l * h)
    awt.getRGB(0,0,l,h,pixels,0,l)
    val brut = ByteArray(l * h *4)
    for (i in pixels.indices) {
        val p = pixels[i]
        val d = i *4
        brut[d] = ((p shr 16) and 0xFF).toByte()     // R
        brut[d +1] = ((p shr 8) and 0xFF).toByte()   // G
        brut[d +2] = (p and 0xFF).toByte()           // B
        brut[d +3] = ((p shr 24) and 0xFF).toByte()   // A
    }
    return brut
}
