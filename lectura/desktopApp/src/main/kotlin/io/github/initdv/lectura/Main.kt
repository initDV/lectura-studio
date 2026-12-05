package io.github.initdv.lectura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState

/**
 * Lancement sous Linux et Windows.
 *
 * La fenêtre s'ouvre en paysage, à la même proportion qu'un téléphone posé
 * sur le côté, pour que la disposition soit celle qu'on verra sur Android.
 */
fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Lectura Studio",
        state = rememberWindowState(size = DpSize(1100.dp, 620.dp)),
    ) {
        // Une seule aire racine, peinte : plus de zone grise ou noire entre
        // le contenu et le bord de la fenêtre. Mesuré sur capture : la bande
        // qui restait en bas venait de la fenêtre, pas de la mise en page.
        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0E0B14))) {
            Atelier()
        }
    }
}
