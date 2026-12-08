package io.github.initdv.lectura

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.time.TimeSource
import kotlin.time.TimeMark

/**
 * Le fichier audio importé **ou** la lecture simulée du texte : piste
 * décodée, lecture, niveau courant.
 *
 * État hors [EtatScene] — la piste est lourde et la position avance en
 * dehors des réglages. La scène lit [niveau] à chaque frame (la bouche
 * s'ouvre dessus) et le menu Son affiche le même niveau.
 *
 * **Deux sources de parole** :
 * - une piste audio importée (menu Son) : la bouche suit l'enveloppe
 *   acoustique réelle ;
 * - **pas de piste mais un texte** : la lecture est **simulée** —
 *   [SimulateurParole] produit une enveloppe de syllabes qui pilote la
 *   bouche, les gestes et le sous-titre, sans son ni moteur vocal. Le
 *   message du menu dit alors « Pas de voix : bouche simulée. ».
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

    /** Lecture simulée (texte sans piste audio). */
    private var simulateur: SimulateurParole? = null
    private var debutSim: TimeMark? = null

    /** vrai si la parole vient d'une piste audio importée (et non simulée). */
    val audioCharge: Boolean
        get() = piste != null

    /**
     * vrai si la piste courante vient de la synthèse vocale (menu Voix)
     * et non d'un fichier importé — l'import remet le marqueur à faux.
     */
    var synthetisee by mutableStateOf(false)
        private set

    /**
     * Clé « voix|texte » de la dernière synthèse réussie : rejouer le même
     * texte avec la même voix réutilise la piste sans ré-inférer.
     */
    var cleSynthese by mutableStateOf<String?>(null)
        private set

    val dureeMs: Long
        get() = simulateur?.dureeMs ?: piste?.dureeMs ?: 0L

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
        synthetisee = false
        cleSynthese = null
    }

    /**
     * Décode une piste venue du moteur de voix ([VoixMoteur.synthetiser]) :
     * même mécanique que [charger], mais la piste est marquée synthétisée
     * et sa clé permet de la réutiliser à l'identique.
     */
    fun chargerSynthese(cle: String, donnees: ByteArray) {
        arreter()
        try {
            piste = decoderWav(donnees)
            nom = "Synthèse · voix de la scène"
            erreur = null
            synthetisee = true
            cleSynthese = cle
        } catch (e: Exception) {
            piste = null
            nom = null
            erreur = "Synthèse illisible : ${e.message}."
            synthetisee = false
            cleSynthese = null
        }
    }

    fun oublier() {
        arreter()
        piste = null
        nom = null
        erreur = null
        synthetisee = false
        cleSynthese = null
    }

    /**
     * Démarre ou arrête la lecture. Sans piste audio mais avec un texte,
     * démarre la **lecture simulée** : la bouche s'anime au rythme des
     * syllabes, les gestes s'activent, le sous-titre affiche le texte —
     * aucun son, aucun moteur vocal. Sans piste ni texte, rien ne se
     * démarre (le menu dit ce qui manque).
     */
    fun basculerLecture(texte: String = "") {
        if (enLecture) {
            arreter()
            return
        }
        val p = piste
        if (p != null) {
            val l = LecteurAudio(p)
            l.demarrer()
            lecteur = l
            enLecture = true
        } else if (texte.isNotBlank()) {
            demarrerSimulation(texte)
        }
    }

    private fun demarrerSimulation(texte: String) {
        arreter()
        simulateur = SimulateurParole(texte)
        debutSim = TimeSource.Monotonic.markNow()
        enLecture = true
    }

    fun arreter() {
        lecteur?.arreter()
        lecteur = null
        simulateur = null
        debutSim = null
        enLecture = false
        niveau = 0f
    }

    /** Position de lecture en millisecondes (0 hors lecture). */
    fun positionMs(): Long {
        val sim = simulateur ?: return lecteur?.positionMs() ?: 0L
        val debut = debutSim ?: return 0L
        val ecoulee = debut.elapsedNow().inWholeMilliseconds
        return ecoulee.coerceIn(0L, sim.dureeMs)
    }

    /**
     * Niveau de la parole à un instant donné — pour l'export, qui
     * rejoue la scène hors écran sans lecture réelle. Hors piste audio,
     * la lecture simulée n'a pas de rejouer figé : on renvoie 0 (l'export
     * du menu Projet attend une piste importée).
     */
    fun niveauA(tMs: Long): Float = piste?.let { enveloppe(it, tMs) } ?: 0f

    /**
     * À chaque frame de la scène : le niveau au point de lecture.
     * Appelé depuis une boucle `withFrameNanos` (jamais depuis la
     * composition elle-même).
     */
    fun majNiveau() {
        val sim = simulateur
        if (sim != null && enLecture) {
            val pos = positionMs()
            if (pos >= sim.dureeMs) {
                arreter()
                return
            }
            val v = sim.niveauA(pos)
            if (v != niveau) niveau = v
            return
        }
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
