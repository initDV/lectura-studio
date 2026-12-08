package io.github.initdv.lectura

/**
 * Catégorie2 côté téléphone : les traits d'intention que le moteur Java ne
 * porte pas, appliqués sur `AichaMotion.Pose` après `pose()` — sourcils de
 * question, paumes ouvertes, buste qui avance, main près du visage.
 *
 * Mêmes valeurs et mêmes bornes que le bureau (`ReposAicha.kt`) : les
 * deux plateformes doivent jouer la même scène.
 *
 * Aucune cue active → rien n'est touché (le repos du moteur sort
 * strictement inchangé). Aucun fichier Java n'est modifié : le moteur
 * donne la cue jouée et la pose, cette couche ne fait que les relire.
 */
internal fun AichaMotion.Pose.appliquerTraits(plan: AichaMotion.Plan, t: Double) {
    val cue = plan.cueAuTemps(t) ?: return
    // L'instant normalisé dans la cue : les traits montent et retombent
    // avec la phrase, comme au bureau.
    val u = ((t - cue.start) / (cue.end - cue.start)).coerceIn(0.0, 1.0)
    appliquerTraits(TraitsIntention.de(cue.kind, u), cue.cote)
}

/** Traits déjà résolus (le bureau passe par `TraitsIntention.de` aussi). */
internal fun AichaMotion.Pose.appliquerTraits(trait: TraitsIntention, cote: Int) {
    if (trait == TraitsIntention.AUCUN) return
    // 2.2 — sourcils qui montent : la paupière supérieure se relève d'un
    // demi-pixel (course utile 1,6 px sur une tête de 40 px).
    if (trait.sourcils > 0.0) lids = (lids + 0.16 * trait.sourcils).coerceIn(-1.0, 1.0)
    // 2.2 — buste qui avance pour mieux écouter : la tête suit d'un
    // demi-degré, bornée comme le moteur (pitch ∈ [−13 ; 13]).
    if (trait.busteAvant > 0.0) {
        pitch = (pitch + 0.9 * trait.busteAvant).coerceIn(-13.0, 13.0)
        chest += 0.5 * trait.busteAvant
    }
    // 2.1 — paumes ouvertes, du côté qui mène seulement.
    if (trait.paumes > 0.0 && cote != 0) {
        if (cote < 0) openL += 0.32 * trait.paumes else openR += 0.32 * trait.paumes
    }
    // 2.4 — main gauche près du menton (sans le couvrir) : poignet qui
    // tourne et main qui remonte de 2,6 px, bornés comme le moteur.
    if (trait.mainVisage > 0.0) {
        wristL = (wristL - 4.0 * trait.mainVisage).coerceIn(-19.0, 19.0)
        flexL = (flexL + 4.0 * trait.mainVisage).coerceIn(0.0, 112.0)
    }
}

/** La cue du plan à l'instant [t] (secondes), ou null. */
internal fun AichaMotion.Plan.cueAuTemps(t: Double): AichaMotion.Cue? {
    for (c in cues) if (t >= c.start && t < c.end) return c
    return null
}

/** Le côté qui mène à l'instant [t] (0 si aucune cue). */
internal fun AichaMotion.Plan.coteAuTemps(t: Double): Int = cueAuTemps(t)?.cote ?: 0

/** Côté (`side`/`hand`) de la cue jouée — lecture publique de `AichaMotion.Cue`. */
internal val AichaMotion.Cue.cote: Int get() = side
