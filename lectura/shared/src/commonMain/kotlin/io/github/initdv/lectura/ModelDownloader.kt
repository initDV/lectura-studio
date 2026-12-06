package io.github.initdv.lectura

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/**
 * Interface commune KMP pour le téléchargement des modèles vocaux (Kokoro/Piper).
 *
 * Conception validée :
 * - Action explicite (appelée par l'interface utilisateur).
 * - Progression et reprise (HTTP Range).
 * - Intégrité (SHA-256).
 * - Stockage privé (Android filesDir, Linux ~/.lectura/models, Windows %LocalAppData%/LecturaStudio/models).
 * - Multiplateforme (commonMain pour la logique, androidMain/desktopMain pour le stockage/réseau).
 * - Permission INTERNET (Android).
 */

interface ModelDownloader {
    /** État du téléchargement : IDLE, DOWNLOADING, VERIFYING, COMPLETED, ERROR */
    sealed class State {
        object Idle : State()
        data class Downloading(val progress: Float, val bytesDownloaded: Long, val totalBytes: Long) : State()
        object Verifying : State()
        object Completed : State()
        data class Error(val message: String) : State()
    }

    /** Flux d'état du téléchargement */
    val stateFlow: StateFlow<State>

    /** Lance le téléchargement du modèle (URL, taille attendue, SHA-256 attendu, nom du fichier). */
    fun startDownload(url: String, expectedSize: Long, expectedSha256: String, fileName: String)

    /** Annule le téléchargement en cours. */
    fun cancel()

    /** Récupère le chemin du modèle téléchargé (si disponible). */
    fun getModelPath(fileName: String): File?
}

/**
 * Implémentation commune de la logique de téléchargement (KMP).
 * Les méthodes de stockage et réseau sont déléguées aux plateformes (androidMain/desktopMain).
 */
abstract class AbstractModelDownloader : ModelDownloader {
    private val _stateFlow = MutableStateFlow<State>(State.Idle)
    override val stateFlow: StateFlow<State> = _stateFlow.asStateFlow()

    protected abstract fun openConnection(url: String, rangeStart: Long): HttpURLConnection
    protected abstract fun getStorageDirectory(): File
    protected abstract fun dispatch(block: () -> Unit) // Dispatchers.IO ou équivalent

    private var isCancelled = false

    override fun startDownload(url: String, expectedSize: Long, expectedSha256: String, fileName: String) {
        dispatch {
            isCancelled = false
            _stateFlow.value = State.Downloading(0f, 0, expectedSize)

            val storageDir = getStorageDirectory()
            storageDir.mkdirs()
            val targetFile = File(storageDir, fileName)
            val tempFile = File(storageDir, "${fileName}.part")

            // Reprise : vérifier si le fichier partiel existe
            val rangeStart = if (tempFile.exists()) tempFile.length() else 0L
            if (rangeStart >= expectedSize) {
                _stateFlow.value = State.Completed
                return@dispatch
            }

            try {
                val connection = openConnection(url, rangeStart)
                connection.setRequestProperty("Range", "bytes=$rangeStart-")
                connection.connect()

                if (connection.responseCode != 200 && connection.responseCode != 206) {
                    _stateFlow.value = State.Error("Échec de la connexion : ${connection.responseCode}")
                    return@dispatch
                }

                val inputStream: InputStream = connection.inputStream
                val outputStream = FileOutputStream(tempFile, append = true)

                val buffer = ByteArray(8192)
                var bytesRead: Int
                var totalDownloaded = rangeStart

                while ((bytesRead = inputStream.read(buffer)) != -1 && !isCancelled) {
                    outputStream.write(buffer, 0, bytesRead)
                    totalDownloaded += bytesRead.toLong()
                    _stateFlow.value = State.Downloading(totalDownloaded.toFloat() / expectedSize, totalDownloaded, expectedSize)
                }

                outputStream.close()
                inputStream.close()
                connection.disconnect()

                if (isCancelled) {
                    _stateFlow.value = State.Idle
                    return@dispatch
                }

                // Vérification SHA-256
                _stateFlow.value = State.Verifying
                if (!verifySha256(tempFile, expectedSha256)) {
                    tempFile.delete()
                    _stateFlow.value = State.Error("Intégrité échouée (SHA-256)")
                    return@dispatch
                }

                // Renommage final
                if (targetFile.exists()) targetFile.delete()
                tempFile.renameTo(targetFile)
                _stateFlow.value = State.Completed

            } catch (e: Exception) {
                _stateFlow.value = State.Error(e.localizedMessage ?: "Erreur inconnue")
            }
        }
    }

    override fun cancel() {
        isCancelled = true
    }

    override fun getModelPath(fileName: String): File? {
        val file = File(getStorageDirectory(), fileName)
        return if (file.exists()) file else null
    }

    private fun verifySha256(file: File, expectedSha256: String): Boolean {
        val digest = MessageDigest.getInstance("SHA-256")
        val inputStream = file.inputStream()
        val buffer = ByteArray(8192)
        var bytesRead: Int
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            digest.update(buffer, 0, bytesRead)
        }
        inputStream.close()

        val hash = digest.digest().joinToString("") { "%02x".format(it) }
        return hash == expectedSha256
    }
}
