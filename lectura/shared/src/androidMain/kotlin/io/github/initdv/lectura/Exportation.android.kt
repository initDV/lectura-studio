package io.github.initdv.lectura

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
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
 * RGBA8 depuis l'image de rendu.
 *
 * Le roundtrip `copyPixelsToBuffer` → `copyPixelsFromBuffer` dans le
 * bitmap logiciel de l'encodeur est bit-à-bit (même ordre mémoire des
 * deux côtés, comme l'ancien qui ne dessinait jamais ailleurs que dans
 * un ARGB_8888 logiciel). Certains rendus livrent pourtant un bitmap
 * **matériel** (HARDWARE, illisible par `copyPixelsToBuffer` : c'est
 * l'erreur qui bloquait l'export) ou en RGBA_F16 (16 bits/canal, taille
 * fausse) : on repasse d'abord par un bitmap logiciel ARGB_8888.
 */
actual fun extraireRgba(image: ImageBitmap): ByteArray {
    val source = image.asAndroidBitmap()
    val logiciel: Bitmap = when {
        source.config == Bitmap.Config.ARGB_8888 && !source.isRecycled -> source
        else -> {
            source.copy(Bitmap.Config.ARGB_8888, false)
                ?: Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
                    .also { Canvas(it).drawBitmap(source,0f,0f, null) }
        }
    }
    val buffer = ByteBuffer.allocate(logiciel.byteCount)
    logiciel.copyPixelsToBuffer(buffer)
    return buffer.array()
}
