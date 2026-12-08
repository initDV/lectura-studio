package io.github.initdv.lectura

/**
 * Le cycle d'une scène : le texte se joue, **puis le personnage respire**.
 *
 * **Pourquoi ce cycle existe.** Les comportements des catégories 1 et 3
 * (ennui, soupir, pieds qui s'agitent, fatigue, humeur) vivent dans les
 * **pauses** : ils ne se voient que quand le texte se tait. Un texte joué
 * en boucle bout à bout ne laisse aucun silence de plus de 2 s — l'ennui
 * ne monte jamais, et l'utilisateur ne voit rien de ce qui a été livré.
 *
 * Le cycle est donc : `durée de lecture` puis `respiration`, répété. La
 * respiration est proportionnelle au texte (au moins 4 s), assez longue
 * pour que la vie autonome ait le temps de se lire.
 *
 * **Deux temps en sortent**, et ce sont ceux que consomme le moteur :
 *  - [tempsPlan] : le temps DANS la lecture (daté sur le plan de cues) ;
 *    pendant la respiration il reste borné à la fin du texte, et le plan
 *    n'a plus de cue active — la pose retombe au repos ;
 *  - [attente] : le temps d'attente hors lecture, celui que le moteur
 *    reçoit en `wait` pour faire avancer la vie (fenêtres de vie,
 *    clignements). Sans lui, la vie resterait figée sur le dernier
 *    instant du texte, exactement quand elle doit se voir.
 */
class CycleScene(
    val dureeLectureMs: Long,
    /** Respiration imposée (0 = calculée depuis le texte). */
    respirationMs: Long = 0L,
) {
    /** Durée de la respiration : un cinquième de la lecture, au moins 4 s. */
    val respiration: Long =
        if (dureeLectureMs <= 0L) {
            0L
        } else if (respirationMs > 0L) {
            respirationMs
        } else {
            maxOf(RESPIRATION_MIN_MS, dureeLectureMs / 5)
        }

    /** Durée d'un cycle complet (lecture + respiration). */
    val cycleMs: Long = dureeLectureMs + respiration

    /** Position dans le cycle, en millisecondes. */
    fun position(tempsMs: Long): Long = if (cycleMs > 0L) tempsMs % cycleMs else tempsMs

    /** Temps du plan de cues : borné à la lecture. */
    fun tempsPlan(tempsMs: Long): Long {
        val p = position(tempsMs)
        if (dureeLectureMs <= 0L) return 0L
        return p.coerceAtMost(dureeLectureMs)
    }

    /** Temps d'attente hors lecture (0 pendant la lecture). */
    fun attente(tempsMs: Long): Long =
        (position(tempsMs) - dureeLectureMs).coerceAtLeast(0L)

    /** Vrai pendant la respiration — le plan n'a plus de cue active. */
    fun enRespiration(tempsMs: Long): Boolean =
        dureeLectureMs > 0L && position(tempsMs) > dureeLectureMs

    companion object {
        /** Plancher de la respiration : le temps d'un soupir + une reprise. */
        const val RESPIRATION_MIN_MS = 4_000L
    }
}
