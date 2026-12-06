package io.github.initdv.lectura

import android.content.Context
import android.net.ConnectivityManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

/**
 * Implémentation Android de ModelDownloader.
 * Stockage : context.filesDir / "models" (privé, pas de permission externe).
 * Permission : INTERNET (déclarée dans AndroidManifest.xml).
 */
class AndroidModelDownloader(private val context: Context) : AbstractModelDownloader() {

    override fun openConnection(url: String, rangeStart: Long): HttpURLConnection {
        val connection = URL(url).openConnection() as HttpURLConnection
        connection.setRequestProperty("User-Agent", "LecturaStudio/1.0")
        connection.connectTimeout = 10000
        connection.readTimeout = 30000
        return connection
    }

    override fun getStorageDirectory(): File {
        return context.filesDir.resolve("models")
    }

    override fun dispatch(block: () -> Unit) {
        // Utilisation de Dispatchers.IO pour les opérations réseau/fichier sur Android
        withContext(Dispatchers.IO) { block() }
    }

    /** Vérifie la connexion réseau (INTERNET) */
    fun isNetworkAvailable(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val networkInfo = connectivityManager.activeNetworkInfo
        return networkInfo != null && networkInfo.isConnected
    }
}
