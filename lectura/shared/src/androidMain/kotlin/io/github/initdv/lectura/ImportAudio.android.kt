package io.github.initdv.lectura

import android.provider.OpenableColumns

actual object ImportAudio {
    actual var rappel: ((nom: String, donnees: ByteArray) -> Unit)? = null

    /**
     * Enregistré par la MainActivity : lance le sélecteur de documents
     * système. Sans activité (test, rendu), l'ouverture est un no-op.
     */
    var lancer: ((types: Array<String>) -> Unit)? = null

    actual fun ouvrir() {
        lancer?.invoke(arrayOf("audio/*"))
    }

    /** Appelé par la MainActivity avec l'uri choisie. */
    fun depuisUri(uri: android.net.Uri, lectureur: android.content.ContentResolver) {
        val donnees = lectureur.openInputStream(uri)?.use { it.readBytes() } ?: return
        var nom = "audio.wav"
        lectureur.query(uri, null, null, null, null)?.use { curseur ->
            val colonne = curseur.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (colonne >= 0 && curseur.moveToFirst()) {
                curseur.getString(colonne)?.let { nom = it }
            }
        }
        rappel?.invoke(nom, donnees)
    }
}
