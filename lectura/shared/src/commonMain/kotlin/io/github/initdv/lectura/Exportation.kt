package io.github.initdv.lectura

import androidx.compose.ui.graphics.ImageBitmap

/**
 * Export vidéo (étape3) — choix D7 du6 décembre :
 *  - Android : MediaCodec + MediaMuxer natifs (encodeur du matériel) ;
 *  - desktop : ffmpeg externe en pipe rawvideo, détecté sur la machine.
 *
 * La scène est rendue dans un [androidx.compose.ui.graphics.layer.GraphicsLayer]
 * de1080×1920 pixels (cadre TikTok), frame par frame, puis poussée à
 * l'encodeur — le rendu à l'écran ne change jamais.
 */

/** Format de sortie : portrait1080×1920,30 images/seconde. */
object FormatExport {
    const val LARGEUR =1080
    const val HAUTEUR =1920
    const val IMAGES_PAR_SECONDE =30
}

/** État d'une session d'export. */
sealed interface ExportEtat {
    data object Inactif : ExportEtat
    data class EnCours(val progression: Float) : ExportEtat
    data class Termine(val fichier: String) : ExportEtat
    data class Echec(val message: String) : ExportEtat
}

/**
 * Durée de la scène : l'audio importé s'il y en a un, sinon l'estimation
 * du texte (~14 caractères/seconde). Même règle que les gestes.
 */
fun dureeScene(texte: String, dureeAudioMs: Long): Long = when {
    dureeAudioMs >0 -> dureeAudioMs
    texte.isBlank() ->10_000L
    else -> maxOf(5_000L, texte.length *60L /14)
}

/** Nombre de frames à encoder pour une durée donnée. */
fun nombreDeFrames(dureeMs: Long, imagesParSeconde: Int = FormatExport.IMAGES_PAR_SECONDE): Long =
    maxOf(1L, dureeMs * imagesParSeconde /1000)

/** RGBA8 brut d'une image de rendu, ligne par ligne. */
expect fun extraireRgba(image: ImageBitmap): ByteArray

/** Dossier où écrire l'export (crée le dossier s'il manque). */
expect fun dossierExport(): String

/**
 * Publie l'export là où l'utilisateur le retrouvera (galeries, dossier
 * vidéos). Retourne le chemin ou l'URI à afficher.
 */
expect fun publierExport(fichier: String): String

/** Horodatage de nom de fichier : `Lectura-20261206-213045.mp4`. */
expect fun heureDeFichier(): String

/** Nom complet du fichier d'export. */
fun nomFichierExport(): String = "Lectura-${heureDeFichier()}.mp4"
