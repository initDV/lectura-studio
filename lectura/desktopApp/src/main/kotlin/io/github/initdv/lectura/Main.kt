package io.github.initdv.lectura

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
        Atelier()
    }
}
