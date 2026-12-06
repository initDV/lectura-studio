package io.github.initdv.lectura

import javax.swing.JFileChooser
import javax.swing.filechooser.FileNameExtensionFilter
import javax.swing.SwingUtilities

actual object ImportAudio {
    actual var rappel: ((nom: String, donnees: ByteArray) -> Unit)? = null

    actual fun ouvrir() {
        SwingUtilities.invokeLater {
            val choix = JFileChooser()
            choix.dialogTitle = "Choisir un audio (WAV)"
            choix.fileFilter = FileNameExtensionFilter("Fichier WAV (.wav)", "wav")
            val retour = choix.showOpenDialog(null)
            if (retour == JFileChooser.APPROVE_OPTION) {
                val fichier = choix.selectedFile ?: return@invokeLater
                val donnees = runCatching { fichier.readBytes() }.getOrNull() ?: return@invokeLater
                rappel?.invoke(fichier.name, donnees)
            }
        }
    }
}
