package io.github.initdv.lectura

/**
 * Sélecteur de fichier audio de la plateforme, en expect/actual :
 * JFileChooser sur desktop, document picker (SAF) sur Android.
 * Le résultat revient par [rappel] — nom du fichier + octets bruts.
 */
expect object ImportAudio {
    var rappel: ((nom: String, donnees: ByteArray) -> Unit)?
    fun ouvrir()
}
