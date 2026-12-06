package io.github.initdv.lectura

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Composant d'interface pour le téléchargement des modèles vocaux.
 * Utilise le ModelDownloader injecté (Android ou Desktop).
 */
@Composable
fun MenuVoixDownload(
    downloader: ModelDownloader,
    modelUrl: String,
    expectedSize: Long,
    expectedSha256: String,
    fileName: String,
    onCompleted: () -> Unit
) {
    val state by downloader.stateFlow.collectAsState(initial = ModelDownloader.State.Idle)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Téléchargement du modèle vocal", style = androidx.compose.material3.MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(16.dp))

        when (state) {
            is ModelDownloader.State.Idle -> {
                Button(onClick = {
                    downloader.startDownload(modelUrl, expectedSize, expectedSha256, fileName)
                }) {
                    Text("Télécharger le modèle")
                }
            }
            is ModelDownloader.State.Downloading -> {
                CircularProgressIndicator(
                    progress = state.progress,
                    modifier = Modifier.size(48.dp)
                )
                Text("${(state.progress * 100).toInt()}% (${state.bytesDownloaded / 1024 / 1024} Mo / ${state.totalBytes / 1024 / 1024} Mo)")
                Button(onClick = { downloader.cancel() }) {
                    Text("Annuler")
                }
            }
            is ModelDownloader.State.Verifying -> {
                Text("Vérification de l'intégrité (SHA-256)...")
                CircularProgressIndicator(modifier = Modifier.size(32.dp))
            }
            is ModelDownloader.State.Completed -> {
                Text("Modèle téléchargé avec succès !", color = androidx.compose.ui.graphics.Color.Green)
                LaunchedEffect(Unit) {
                    // Attendre un court instant puis appeler le callback
                    onCompleted()
                }
            }
            is ModelDownloader.State.Error -> {
                Text("Erreur : ${state.message}", color = androidx.compose.ui.graphics.Color.Red)
                Button(onClick = {
                    downloader.startDownload(modelUrl, expectedSize, expectedSha256, fileName)
                }) {
                    Text("Réessayer")
                }
            }
        }
    }
}
