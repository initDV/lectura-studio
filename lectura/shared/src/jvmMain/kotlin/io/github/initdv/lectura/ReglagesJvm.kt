package io.github.initdv.lectura

import java.io.File

/**
 * Stockage des réglages sous Linux et Windows : un petit fichier texte.
 *
 * Format volontairement banal — une ligne `clé=valeur`, échappement
 * minimal (`\n`, `\\`) — pour qu'un réglage se lise à l'œil et se corrige
 * à la main si besoin. Il est écrit dans un fichier temporaire puis
 * déplacé : une coupure de courant au mauvais moment ne laisse pas un
 * fichier à moitié écrit (un réglage corrompu redeviendrait un défaut,
 * mais autant l'éviter).
 *
 * Emplacement : `$LECTURA_REGLAGES` si défini (tests, poste partagé),
 * sinon `~/.lectura-studio/reglages.txt`.
 */
actual object StockageReglages {

    private const val LIGNE_VIDE = "lectura.valeur.absente"

    private var fichierImpose: File? = null

    /**
     * Où lire et écrire. Surchargeable (tests, poste partagé) ; par défaut
     * `~/.lectura-studio/reglages.txt`, ou `$LECTURA_REGLAGES` s'il est
     * défini. Un `var` et non un `lazy` : les tests doivent pouvoir le
     * déplacer.
     */
    var fichier: File
        get() = fichierImpose ?: fichierParDefaut()
        set(valeur) {
            fichierImpose = valeur
        }

    private fun fichierParDefaut(): File {
        val impose = System.getenv("LECTURA_REGLAGES")
        return if (!impose.isNullOrBlank()) {
            File(impose)
        } else {
            File(System.getProperty("user.home"), ".lectura-studio/reglages.txt")
        }
    }

    actual fun lire(cle: String): String? = runCatching {
        val f = fichier
        if (!f.exists()) return null
        f.readLines(Charsets.UTF_8)
            .firstOrNull { it.startsWith("$cle=") }
            ?.substringAfter('=')
            ?.let(::desechapper)
            ?.takeIf { it != LIGNE_VIDE }
    }.getOrNull()

    actual fun ecrire(cle: String, valeur: String?) {
        runCatching {
            val toutes = if (fichier.exists()) {
                fichier.readLines(Charsets.UTF_8)
                    .filterNot { it.startsWith("$cle=") }
                    .toMutableList()
            } else {
                mutableListOf()
            }
            if (valeur != null) toutes += "$cle=${echapper(valeur)}"
            val dossier = fichier.parentFile
            if (dossier != null && !dossier.exists()) dossier.mkdirs()
            val tampon = File(fichier.absolutePath + ".tmp")
            tampon.writeText(toutes.joinToString("\n") + "\n", Charsets.UTF_8)
            // Remplacement atomique quand le système le permet.
            if (!tampon.renameTo(fichier)) {
                fichier.writeText(toutes.joinToString("\n") + "\n", Charsets.UTF_8)
                tampon.delete()
            }
        }
    }

    actual fun effacerTout() {
        runCatching { fichier.delete() }
    }

    /** Une valeur peut contenir des retours à la ligne (texte libre). */
    private fun echapper(v: String): String =
        if (v.isEmpty()) LIGNE_VIDE else v.replace("\\", "\\\\").replace("\n", "\\n")

    private fun desechapper(v: String): String {
        val out = StringBuilder()
        var i = 0
        while (i < v.length) {
            val c = v[i]
            if (c == '\\' && i + 1 < v.length) {
                out.append(if (v[i + 1] == 'n') '\n' else v[i + 1])
                i += 2
            } else {
                out.append(c)
                i++
            }
        }
        return out.toString()
    }
}
