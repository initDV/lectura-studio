package io.github.initdv.lectura

import androidx.compose.ui.InternalComposeUiApi
import androidx.compose.ui.platform.registerSkikoComposeImplementation
import kotlin.test.BeforeTest

/**
 * Base des tests du bloc 2a.
 *
 * L'interprétateur SVG construit des `Path` Compose. Sur un JVM nu
 * (aucune scène, aucune fenêtre), Compose 1.13 n'enregistre plus
 * l'implémentation graphique Skiko de lui-même : chaque analyse lèverait
 * « No Compose UI graphics implementation is registered ». Les
 * constructeurs de scène le font normalement — il n'y en a pas dans les
 * tests, on le fait donc ici, avant chaque test.
 *
 * API interne de Compose, mais les jar sont ceux de la version exacte
 * du projet (1.13.0).
 */
abstract class TestDeBase {

    @BeforeTest
    fun enregistrerLeGraphismeCompose() {
        @OptIn(InternalComposeUiApi::class)
        registerSkikoComposeImplementation()
    }
}
