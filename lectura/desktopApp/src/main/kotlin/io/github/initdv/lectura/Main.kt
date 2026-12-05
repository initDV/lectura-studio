package io.github.initdv.lectura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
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
    // F11 bascule le plein écran. L'état est mémorisé ici, pas dans un
    // contrôleur de fenêtre : c'est ce que Window lit pour se redimensionner.
    var pleinEcran by remember { mutableStateOf(false) }

    Window(
        onCloseRequest = ::exitApplication,
        title = "Lectura Studio",
        state = rememberWindowState(size = DpSize(1100.dp, 620.dp)),
        // En plein écran, on retire aussi la barre de titre : sinon la fenêtre
        // occupe tout l'écran mais garde un bandeau, ce qui n'est pas du plein
        // écran. « undecorated » est la seule façon de l'enlever en Compose.
        undecorated = pleinEcran,
        onPreviewKeyEvent = { evenement ->
            if (evenement.type == KeyEventType.KeyDown && evenement.key == Key.F11) {
                pleinEcran = !pleinEcran
                true
            } else {
                false
            }
        },
    ) {
        // Une seule aire racine, peinte : plus de zone grise ou noire entre
        // le contenu et le bord de la fenêtre. Mesuré sur capture : la bande
        // qui restait en bas venait de la fenêtre, pas de la mise en page.
        Box(modifier = Modifier.fillMaxSize().background(Color(0xFF0E0B14))) {
            Atelier()
        }
    }
}
