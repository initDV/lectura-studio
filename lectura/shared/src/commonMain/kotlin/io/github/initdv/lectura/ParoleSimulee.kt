package io.github.initdv.lectura

import kotlin.math.PI
import kotlin.math.cos

/**
 * Enveloppe de parole **simulée** — pas de synthèse vocale.
 *
 * Quand il n'y a pas de piste audio importée mais qu'il y a un texte,
 * « Lire » fait parler le personnage de façon **visible** : la bouche s'anime
 * au rythme des syllabes estimées du texte. Ce fichier produit l'enveloppe
 * (0 = bouche fermée, 1 = grande ouverte) à chaque instant de la lecture
 * simulée, sans aucun moteur de voix ni son.
 *
 * Le découpage est purement heuristique (groupes de voyelles → syllabes,
 * durée fixe par syllabe, pauses aux signes de ponctuation) : c'est une
 * simulation du rythme de parole, pas une analyse acoustique. Elle pilote
 * exactement la même [boutacheAuNiveau] que la piste audio importée, donc
 * la bouche et les gestes réagissent comme pendant une vraie lecture.
 */
internal class SimulateurParole(texte: String) {

    private data class Bloc(val debutMs: Long, val finMs: Long)

    private val blocs: List<Bloc>
    val dureeMs: Long

    init {
        val SYL = 170L // ms par syllabe
        val ESPACE = 30L // amorce de fermeture entre syllabes
        val PAUSE_SENTENCE = 280L
        val PAUSE_VIRGULE = 150L
        val PAUSE_APRES_PONCTUATION = 180L

        val voyelles = "aeiouyàâäéèêëîïôöùûüæœ"
        val tokens = texte.split(Regex("\\s+")).filter { it.isNotEmpty() }
        val liste = mutableListOf<Bloc>()
        var t = 0L
        for (token in tokens) {
            val debut = token.trimStart()
            val premier = debut.firstOrNull()
            if (premier != null && premier in ".,;!?:…") {
                t += PAUSE_APRES_PONCTUATION
            }
            val mot = token.trimEnd('.', ',', ';', '!', '?', ':', '…')
            val nb = compterSyllabes(mot, voyelles)
            for (s in 0 until nb) {
                liste.add(Bloc(t, t + SYL))
                t += SYL
                if (s < nb - 1) t += ESPACE
            }
            if (token.any { it in ".;!?…" }) t += PAUSE_SENTENCE else if (token.contains(',')) t += PAUSE_VIRGULE
        }
        blocs = liste
        dureeMs = t
    }

    /**
     * Niveau de parole 0..1 à l'instant [tMs]. Enveloppe en cloche par
     * syllabe : 0 aux bords, 1 au milieu — la bouche s'ouvre et se ferme
     * au rythme des syllabes, 0 dans les pauses.
     */
    fun niveauA(tMs: Long): Float {
        val t = tMs.coerceAtLeast(0L)
        for (bloc in blocs) {
            if (t >= bloc.debutMs && t < bloc.finMs) {
                val span = bloc.finMs - bloc.debutMs
                if (span <= 0) return 0f
                val phase = (t - bloc.debutMs).toFloat() / span.toFloat()
                return (0.5f - 0.5f * cos(2.0 * PI * phase.toDouble())).toFloat()
            }
        }
        return 0f
    }

    /** Un mot compte une syllabe par groupe de voyelles, toujours au moins une. */
    private fun compterSyllabes(mot: String, voyelles: String): Int {
        if (mot.isEmpty()) return 0
        var n = 0
        var i = 0
        while (i < mot.length) {
            if (mot[i].lowercase() in voyelles) {
                n++
                while (i < mot.length && mot[i].lowercase() in voyelles) i++
            } else i++
        }
        return if (n == 0) 1 else n
    }
}
