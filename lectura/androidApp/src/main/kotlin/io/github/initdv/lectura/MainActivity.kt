package io.github.initdv.lectura

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : ComponentActivity() {

    private lateinit var controleur: WindowInsetsControllerCompat

    // Sélecteur de fichier audio (menu Son) : enregistré avant l'état
    // STARTED, comme l'exige l'API des résultats d'activité.
    private val selecteurAudio = registerForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            ImportAudio.depuisUri(uri, contentResolver)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Contexte pour l'export vidéo (dossier cache + publication
        // MediaStore) — posé avant la première composition.
        Contextes.application = applicationContext
        // Réglages retenus d'une session à l'autre (personnage, voix,
        // expression) : les préférences doivent être prêtes AVANT la
        // première composition, sinon l'atelier démarre sur les défauts et
        // réécrit ces défauts par-dessus les vrais réglages.
        StockageReglages.preparer(this)

        // Dessiner sous les barres système, puis se protéger avec les marges :
        // c'est ainsi qu'on évite qu'un bord de l'interface passe sous l'encoche
        // ou sous la barre de navigation.
        enableEdgeToEdge()

        controleur = WindowCompat.getInsetsController(window, window.decorView)
        ImportAudio.lancer = { types -> selecteurAudio.launch(types) }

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

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        // Le système rappelle les barres dès qu'on quitte la fenêtre : il faut
        // les remasquer au retour, sinon le plein écran se perd au premier
        // changement de fenêtre.
        if (hasFocus) masquerBarresSysteme()
    }

    /**
     * Plein écran immersif.
     *
     * Les barres disparaissent, mais un glissement depuis un bord les fait
     * réapparaître temporairement. Elles se remasquent seules ensuite :
     * c'est le comportement SWIPE, pas un masquage définitif.
     */
    private fun masquerBarresSysteme() {
        controleur.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controleur.hide(WindowInsetsCompat.Type.systemBars())
    }

    override fun onResume() {
        super.onResume()
        // Après un retour d'arrière-plan, les barres sont revenues.
        masquerBarresSysteme()
    }
}
