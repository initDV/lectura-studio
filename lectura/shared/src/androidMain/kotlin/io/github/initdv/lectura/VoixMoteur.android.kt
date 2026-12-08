package io.github.initdv.lectura

import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.withContext
import java.util.concurrent.Executors

/**
 * Android : le pont du menu Voix vers l'ancien moteur Java (MoteurVoix).
 *
 * Un seul fil dédié porte toutes les opérations lourdes (téléchargement,
 * suppression, synthèse) : l'inférence et les écritures du moteur sont
 * sérialisées, comme dans l'ancienne application. [lister] reste libre —
 * il ne fait que lire des tailles de fichiers.
 */
private val fileurVoix = Executors.newSingleThreadExecutor { runnable ->
    Thread(runnable, "voix-moteur").apply { isDaemon = true }
}.asCoroutineDispatcher()

actual object VoixMoteur {

    actual val supporte: Boolean
        get() = MoteurVoix.present()

    actual val absence: String
        get() = if (supporte) {
            ""
        } else {
            "Runtime ONNX absent : la synthèse vocale n'est pas disponible " +
                "sur cet appareil."
        }

    actual fun lister(): List<VoixEntree> = MoteurVoix.lister().map { e ->
        VoixEntree(
            id = e.id,
            nom = e.nom,
            moteur = e.moteur,
            taille = e.taille,
            installee = e.installee,
            partielle = e.partielle,
            moteurPresent = e.moteurPresent,
            attribution = e.attribution,
            empreinte = e.empreinte,
        )
    }

    actual suspend fun telecharger(id: String, onProgres: (Long, Long) -> Unit): Unit =
        withContext(fileurVoix) {
            MoteurVoix.telecharger(id) { valeur, total -> onProgres(valeur, total) }
        }

    actual suspend fun supprimer(id: String): Unit = withContext(fileurVoix) {
        MoteurVoix.supprimer(id)
    }

    actual suspend fun synthetiser(
        texte: String,
        id: String,
        onProgres: (Int, Int) -> Unit,
    ): ByteArray = withContext(fileurVoix) {
        MoteurVoix.synthetiser(texte, id) { valeur, total ->
            onProgres(valeur.toInt(), total.toInt())
        }
    }
}
