package io.github.initdv.lectura

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.Modifier

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Dessiner sous les barres système, puis se protéger avec les marges :
        // c'est ainsi qu'on évite qu'un bord de l'interface passe sous l'encoche
        // ou sous la barre de navigation.
        enableEdgeToEdge()

        setContent {
            Atelier(
                modifier = Modifier
                    .fillMaxSize()
                    // Marges de sécurité de la barre d'état et de la barre de
                    // navigation, encoche et barre gestuelle comprises.
                    .windowInsetsPadding(WindowInsets.safeDrawing),
            )
        }
    }
}
