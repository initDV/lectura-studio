package io.github.initdv.lectura

/**
 * Pont vers le moteur de voix (ancien moteur Java, `androidMain`).
 *
 * Le menu Voix et la lecture « Lire » passent par ici :
 *  - [supporte] dit si le runtime d'inférence est présent dans l'APK ;
 *  - [lister] donne l'état du catalogue (installée / à télécharger /
 *    empreinte), sans réseau ;
 *  - [telecharger] installe une voix à la demande (taille exacte +
 *    SHA-256 vérifiés par le moteur) ;
 *  - [synthetiser] transforme le texte de la scène en WAV, que
 *    [EtatAudio.chargerSynthese] joue ensuite comme un audio importé.
 *
 * Sur desktop (jvm), l'ancien moteur n'existe pas encore : le même objet
 * répond « absent » et le menu l'affiche — aucune dégradation silencieuse.
 */
data class VoixEntree(
    /** Identifiant du catalogue (`hd-voices.json`). */
    val id: String,
    /** Nom affiché. */
    val nom: String,
    /** Moteur : « pocket », « kokoro » ou « piper ». */
    val moteur: String,
    /** Octets à télécharger (ou déjà installés). */
    val taille: Long,
    /** true si les fichiers du modèle sont complets sur l'appareil. */
    val installee: Boolean,
    /** Octets déjà téléchargés d'une installation interrompue (0 sinon). */
    val partielle: Long,
    /** false : le runtime de CE moteur manque (ex. sherpa-onnx pour Kokoro). */
    val moteurPresent: Boolean,
    /** Mention d'attribution à conserver dans les vidéos publiées. */
    val attribution: String,
    /** Préfixe du SHA-256 déclaré (packs) ; vide pour le catalogue distant. */
    val empreinte: String,
)

expect object VoixMoteur {
    /** Runtime ONNX présent sur la plateforme (false sur desktop). */
    val supporte: Boolean

    /** Raison affichable quand le moteur est absent (vide sinon). */
    val absence: String

    /**
     * État du catalogue, lu sur disque uniquement — aucun téléchargement,
     * aucune initialisation de modèle. Liste vide tant que le moteur est
     * absent ou que le contexte Android n'est pas prêt.
     */
    fun lister(): List<VoixEntree>

    /**
     * Télécharge et installe la voix [id]. [onProgres] reçoit
     * (octets reçus, octets attendus) ; l'installation vérifie la taille
     * exacte de l'archive puis son SHA-256 avant tout déballage.
     */
    suspend fun telecharger(id: String, onProgres: (Long, Long) -> Unit)

    /** Supprime les fichiers d'une voix (et sa reprise en cours, s'il y en a). */
    suspend fun supprimer(id: String)

    /**
     * Synthétise [texte] avec la voix [id] et renvoie les octets WAV.
     * [onProgres] reçoit (fragment courant, total de fragments).
     * Lève une exception lisible si le moteur est absent, la voix non
     * installée, ou le texte invalide.
     */
    suspend fun synthetiser(texte: String, id: String, onProgres: (Int, Int) -> Unit): ByteArray
}
