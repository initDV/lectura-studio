package io.github.initdv.lectura

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Implémentation JVM (Linux/Windows) de ModelDownloader.
 * Stockage :
 *   - Linux : ~/.lectura/models
 *   - Windows : %LocalAppData%/LecturaStudio/models
 */
class DesktopModelDownloader : AbstractModelDownloader() {

    override fun openConnection(url: String, rangeStart: Long): HttpURLConnection {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.setRequestProperty("User-Agent", "LecturaStudio/1.0")
        connection.connectTimeout = 10000
        connection.readTimeout = 30000
        return connection
    }

    override fun getStorageDirectory(): File {
        val os = System.getProperty("os.name").lowercase()
        return if (os.contains("windows")) {
            File(System.getenv("LocalAppData") ?: System.getProperty("user.home") + "/AppData/Local", "LecturaStudio/models")
        } else {
            // Linux / macOS
            File(System.getProperty("user.home"), ".lectura/models")
        }
    }

    override fun dispatch(block: () -> Unit) {
        // Utilisation de Dispatchers.IO pour les opérations réseau/fichier sur JVM
        withContext(Dispatchers.IO) { block() }
    }
}
