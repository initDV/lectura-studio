package io.github.initdv.lectura

/**
 * L'encodeur vidéo.
 *
 * Aucune implémentation n'est branchée dans ce bloc : l'export reste inerte.
 * Cette interface existe pour fixer la frontière dès maintenant, afin que le
 * moteur puisse être branché plus tard sans toucher à l'interface.
 *
 * À terme, une implémentation par plateforme :
 *  - Android : MediaCodec (déjà écrit dans l'ancien Lectura, `MediaExport.java`)
 *  - Linux   : ffmpeg, ou un encodeur embarqué
 *  - Windows : MediaFoundation, ou le même encodeur embarqué
 *
 * Le format de sortie et la qualité restent à décider ; c'est pour cela que
 * cette interface décrit l'entrée (des images) et la sortie (un fichier),
 * et rien du comment.
 */
interface Encodeur {

    /** Ce que l'encodeur sait produire. Renseigné par chaque implémentation. */
    val capacites: Capacites

    /**
     * Encode une suite d'images en un fichier vidéo.
     *
     * @param images images déjà dessinées, dans l'ordre, à la cadence demandée
     * @param reglages format, cadence, qualité
     * @param destination chemin du fichier à écrire
     */
    suspend fun encoder(
        images: Sequence<Image>,
        reglages: Reglages,
        destination: String,
    )

    /** Une image prête à encoder, en RGBA 8 bits, ligne par ligne. */
    class Image(
        val largeur: Int,
        val hauteur: Int,
        val rgba: ByteArray,
    )

    data class Reglages(
        val largeur: Int,
        val hauteur: Int,
        val imagesParSeconde: Int,
    )

    data class Capacites(
        /** Faux si la plateforme ne peut pas encoder du tout. */
        val disponible: Boolean,
        /** Exemple : « H.264 », « VP9 ». Vide si indisponible. */
        val codecs: List<String> = emptyList(),
        /** Explication lisible quand `disponible` est faux. */
        val raison: String? = null,
    )
}

/**
 * L'encodeur du bloc 1 : il n'encode rien.
 *
 * Il existe pour que l'interface puisse être construite et testée sans
 * dépendre d'un moteur, et pour que brancher un vrai encodeur soit un
 * remplacement d'objet — pas une réécriture.
 */
object AucunEncodeur : Encodeur {
    override val capacites = Encodeur.Capacites(
        disponible = false,
        raison = "L'export n'est pas encore branché.",
    )

    override suspend fun encoder(
        images: Sequence<Encodeur.Image>,
        reglages: Encodeur.Reglages,
        destination: String,
    ) {
        error("L'export n'est pas encore branché.")
    }
}

/**
 * Point d'assemblage. Chaque plateforme fournira son encodeur ici, le jour venu.
 * Tant qu'il renvoie [AucunEncodeur], l'export reste inerte partout.
 */
expect fun encodeurDeLaPlateforme(): Encodeur
