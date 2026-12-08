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
 *
 * Le même modèle sert aussi de **chronologie de phrases** au sous-titre de
 * la scène ([phrases], [phraseA]) : la phrase en cours affichée pendant la
 * lecture est calée sur les mêmes durées que la bouche — une seule source
 * pour les deux, impossible qu'ils désaccordent.
 */
internal class SimulateurParole(texte: String) {

    private data class Bloc(val debutMs: Long, val finMs: Long)

    /**
     * Un mot du texte et les bornes de sa prononciation : de la première
     * syllabe à la dernière. C'est l'unité de la partition de visèmes —
     * la bouche articule mot par mot, sur la même horloge que le sous-titre.
     */
    data class Mot(val texte: String, val debutMs: Long, val finMs: Long)

    /** Une phrase du texte, du début de sa première syllabe à sa pause. */
    private data class Phrase(val texte: String, val debutMs: Long, val finMs: Long)

    private val blocs: List<Bloc>
    val dureeMs: Long

    /** Phrases du texte, dans l'ordre — finies par . ; ! ? … ou la fin du texte. */
    val phrases: List<String>

    private val bornes: List<Phrase>

    /** Mots du texte, avec le début et la fin de leur prononciation. */
    val mots: List<Mot>

    init {
        val SYL = 170L // ms par syllabe
        val ESPACE = 30L // amorce de fermeture entre syllabes
        val PAUSE_SENTENCE = 280L
        val PAUSE_VIRGULE = 150L
        val PAUSE_APRES_PONCTUATION = 180L

        val voyelles = "aeiouyàâäéèêëîïôöùûüæœ"
        // Mêmes jetons que l'ancien split(\\s+) : les bornes de caractères
        // servent à reconstituer la phrase telle qu'écrite (ponctuation
        // comprise), sans retoucher au texte.
        val tokens = Regex("\\S+").findAll(texte).toList()
        val liste = mutableListOf<Bloc>()
        val mots = mutableListOf<Mot>()
        val enCours = mutableListOf<Phrase>()
        var t = 0L
        var premier = 0 // index du premier jeton de la phrase en cours
        var tDebut = 0L // début de la phrase en cours
        for ((index, jeton) in tokens.withIndex()) {
            if (index == premier) tDebut = t
            val debut = jeton.value.trimStart()
            val premierCaractere = debut.firstOrNull()
            if (premierCaractere != null && premierCaractere in ".,;!?:…") {
                t += PAUSE_APRES_PONCTUATION
            }
            val mot = jeton.value.trimEnd('.', ',', ';', '!', '?', ':', '…')
            val nb = compterSyllabes(mot, voyelles)
            val motDebut = t
            for (s in 0 until nb) {
                liste.add(Bloc(t, t + SYL))
                t += SYL
                if (s < nb - 1) t += ESPACE
            }
            if (nb > 0 && mot.isNotBlank()) {
                mots += Mot(mot, motDebut, t)
            }
            if (jeton.value.any { it in ".;!?…" }) {
                t += PAUSE_SENTENCE
                enCours.add(
                    Phrase(
                        texte = texte.substring(tokens[premier].range.first, jeton.range.last + 1),
                        debutMs = tDebut,
                        finMs = t,
                    ),
                )
                premier = index + 1
            } else if (jeton.value.contains(',')) {
                t += PAUSE_VIRGULE
            }
        }
        // Texte sans ponctuation finale : tout le reste est la dernière phrase.
        if (premier < tokens.size) {
            enCours.add(
                Phrase(
                    texte = texte.substring(tokens[premier].range.first, tokens.last().range.last + 1),
                    debutMs = tDebut,
                    finMs = t,
                ),
            )
        }
        blocs = liste
        this.mots = mots
        bornes = enCours
        phrases = enCours.map { it.texte }
        dureeMs = t
    }

    /**
     * Phrase à afficher à l'instant [tMs] d'une lecture de [dureeReelle]
     * millisecondes. La chronologie du modèle est étirée ou comprimée
     * proportionnellement : la synthèse vocale et l'audio importé ne durent
     * pas exactement comme l'estimation du texte.
     */
    fun phraseA(tMs: Long, dureeReelle: Long): String {
        if (bornes.isEmpty()) return ""
        val t = if (dureeReelle > 0 && dureeMs > 0 && dureeReelle != dureeMs) {
            tMs * dureeMs / dureeReelle
        } else {
            tMs
        }
        for (phrase in bornes) {
            if (t < phrase.finMs) return phrase.texte
        }
        return bornes.last().texte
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
