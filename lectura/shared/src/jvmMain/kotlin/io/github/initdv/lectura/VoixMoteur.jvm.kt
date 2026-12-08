package io.github.initdv.lectura

/**
 * Desktop : l'ancien moteur de voix vit encore uniquement dans androidMain.
 * Le menu Voix affiche donc l'absence du moteur au lieu de faire semblant —
 * le branchement Linux/Windows viendra avec la décision « couche de
 * compatibilité ou portage ».
 */
actual object VoixMoteur {

    actual val supporte: Boolean
        get() = false

    actual val absence: String
        get() = "Le moteur de voix n'est pas encore branché sur Linux et " +
            "Windows (décision de portage en attente)."

    actual fun lister(): List<VoixEntree> = emptyList()

    actual suspend fun telecharger(id: String, onProgres: (Long, Long) -> Unit): Unit =
        error(absence)

    actual suspend fun supprimer(id: String): Unit = error(absence)

    actual suspend fun synthetiser(
        texte: String,
        id: String,
        onProgres: (Int, Int) -> Unit,
    ): ByteArray = error(absence)
}
