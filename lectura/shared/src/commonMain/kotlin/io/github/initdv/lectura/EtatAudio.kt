package io.github.initdv.lectura

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Le fichier audio importé : piste décodée, lecture, niveau courant.
 *
 * État hors [EtatScene] — la piste est lourde et la position avance
 * en dehors des réglages. La scène lit [niveau] à chaque frame (la
 * bouche s'ouvre dessus) et le menu Son affiche le même niveau.
 */
@Stable
class EtatAudio {
    var nom by mutableStateOf<String?>(null)
        private set
    var erreur by mutableStateOf<String?>(null)
        private set
    var enLecture by mutableStateOf(false)
        private set
    /** Niveau de la parole,0..1 — pilote la bouche et la barre du menu. */
    var niveau by mutableStateOf(0f)
        private set

    private var piste: PisteAudio? = null
    private var lecteur: LecteurAudio? = null

    val dureeMs: Long
        get() = piste?.dureeMs ?: 0L

    val charge: Boolean
        get() = piste != null

    /** Décode et retient la piste. Un format illisible reste visible en erreur. */
    fun charger(nomFichier: String, donnees: ByteArray) {
        arreter()
        try {
            piste = decoderWav(donnees)
            nom = nomFichier
            erreur = null
        } catch (e: Exception) {
            piste = null
            nom = null
            erreur = "Lecture impossible : ${e.message}. Convertissez le fichier en WAV."
        }
    }

    fun oublier() {
        arreter()
        piste = null
        nom = null
        erreur = null
    }

    fun basculerLecture() {
        val p = piste ?: return
        if (enLecture) {
            arreter()
        } else {
            val l = LecteurAudio(p)
            l.demarrer()
            lecteur = l
            enLecture = true
        }
    }

    fun arreter() {
        lecteur?.arreter()
        lecteur = null
        enLecture = false
        niveau = 0f
    }

    /** Position de lecture en millisecondes (0 hors lecture). */
    fun positionMs(): Long = lecteur?.positionMs() ?: 0L

    /**
     * Niveau de la parole à un instant donné — pour l'export, qui
     * rejoue la scène hors écran sans lecture réelle.
     */
    fun niveauA(tMs: Long): Float = piste?.let { enveloppe(it, tMs) } ?:0f

    /**
     * À chaque frame de la scène : le niveau au point de lecture.
     * Appelé depuis une boucle `withFrameNanos` (jamais depuis la
     * composition elle-même).
     */
    fun majNiveau() {
        val p = piste
        if (p == null || !enLecture) {
            if (niveau != 0f) niveau = 0f
            return
        }
        val pos = lecteur?.positionMs() ?: 0L
        if (p.dureeMs > 0 && pos >= p.dureeMs) {
            arreter()
            return
        }
        val v = enveloppe(p, pos)
        if (v != niveau) niveau = v
    }
}
