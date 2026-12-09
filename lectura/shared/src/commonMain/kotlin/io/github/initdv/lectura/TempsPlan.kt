package io.github.initdv.lectura

import kotlin.math.max

/**
 * Les unités du temps du plan — la source du gel du 8 décembre.
 *
 * Le moteur Java expose `AichaMotion.Plan(double ms)` : il attend des
 * **millisecondes** et divise par 1000 pour obtenir sa durée en secondes.
 * Lui passer des secondes produisait un plan de 0,008 s : toutes les cues
 * tombaient hors de sa durée, `at()` ne trouvait jamais rien, et `pose()`
 * rendait la pose du repos à chaque image — un personnage figé.
 *
 * Ce fichier isole la conversion, en fonctions pures, pour qu'elle soit
 * vérifiée par des tests du module partagé (Android n'a pas de tests sur
 * l'hôte). Une erreur d'unité ne peut plus passer inaperçue : elle ferait
 * échouer [tempsDuPlanEstCoherent].
 */
object TempsPlan {

    /** Durée que le texte met réellement à être dit (millisecondes). */
    fun dureeDiteMs(texte: String): Long = ParoleDite(texte).dureeMs

    /**
     * Durée à passer à `AichaMotion.Plan(...)` : des **millisecondes**,
     * bornées pour qu'un texte très court garde un plan exploitable.
     */
    fun millisecondesPourLeMoteur(texte: String, dureeAudioMs: Long = 0L): Double {
        val duree = when {
            dureeAudioMs > 0L -> dureeAudioMs
            else -> dureeDiteMs(texte)
        }
        if (duree <= 0L) return 0.0
        return max(duree, 1_000L).toDouble()
    }

    /**
     * Durée du plan en SECONDES, telle que le moteur la calculera
     * (`ms / 1000`). C'est cette valeur que comparent les cues.
     */
    fun secondes(millisecondes: Double): Double = max(0.0, millisecondes / 1000.0)

    /**
     * Garde : la durée du plan couvre-t-elle la dernière cue ? Faux = le
     * plan est trop court pour ses cues (le personnage ne jouera rien).
     */
    fun tempsDuPlanEstCoherent(millisecondesPassées: Double, finDerniereCueSecondes: Double): Boolean =
        secondes(millisecondesPassées) + 1e-6 >= finDerniereCueSecondes
}
