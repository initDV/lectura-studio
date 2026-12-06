package io.github.initdv.lectura

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Contexte de l'application, posé par MainActivity. */
object Contextes {
    var application: Context? = null
}

/**
 * Android : l'export est écrit en cache puis publié dans
 * `Movies/Lectura/` via MediaStore — le fichier apparaît dans la
 * galerie sans permission (scoped storage, API29+ = minSdk).
 */
actual fun dossierExport(): String {
    val ctx = Contextes.application ?: error("application non initialisée")
    val dossier = File(ctx.cacheDir, "exports")
    dossier.mkdirs()
    return dossier.absolutePath
}

actual fun publierExport(fichier: String): String {
    val ctx = Contextes.application ?: return fichier
    val source = File(fichier)
    if (!source.exists()) return fichier
    val nom = source.name
    val taille = source.length()

    return try {
        val valeurs = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, nom)
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            if (Build.VERSION.SDK_INT >=29) {
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/Lectura")
                put(MediaStore.Video.Media.IS_PENDING,1)
            }
        }
        val uri: Uri = ctx.contentResolver.insert(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI, valeurs,
        ) ?: return fichier
        ctx.contentResolver.openOutputStream(uri)?.use { sortie ->
            FileInputStream(source).use { entree -> entree.copyTo(sortie) }
        }
        if (Build.VERSION.SDK_INT >=29) {
            valeurs.clear()
            valeurs.put(MediaStore.Video.Media.IS_PENDING,0)
            ctx.contentResolver.update(uri, valeurs, null, null)
        }
        source.delete()
        "Movies/Lectura/$nom ($taille octets)"
    } catch (e: Exception) {
        fichier
    }
}

actual fun heureDeFichier(): String =
    SimpleDateFormat("yyyyMMdd-HHmmss", Locale.ROOT).format(Date())

/**
 * RGBA8 depuis l'image de rendu : le Bitmap Android est déjà en
 * RGBA_8888 (ordre mémoire R,G,B,A) — un copy suffit.
 */
actual fun extraireRgba(image: ImageBitmap): ByteArray {
    val bitmap: Bitmap = image.asAndroidBitmap()
    val buffer = ByteBuffer.allocate(bitmap.byteCount)
    bitmap.copyPixelsToBuffer(buffer)
    return buffer.array()
}
