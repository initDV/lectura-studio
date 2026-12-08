package io.github.initdv.lectura

/**
 * Catégorie2 côté téléphone : le texte devient un **plan de cues** du
 * moteur v1.1.6, exactement comme au bureau.
 *
 * Jusqu'ici Android jouait `AichaMotion.REST` : un plan vide, donc des
 * gestes uniquement dictés par la respiration et le niveau de voix. Les
 * phrases n'avaient aucun effet. Ici, le même `planGestes` que le bureau
 * (donc la même catégorie2 : intention → geste) alimente le plan Java.
 *
 * Le plan reste celui du moteur — aucune formule n'est réécrite :
 *  - `Plan.duration` borne le temps des cues ;
 *  - chaque `Cue` porte son geste, son côté et sa fenêtre ;
 *  - `hand` est posé selon la table du moteur (une cue sans paramètres
 *    de main — `hoche`, `ecoute` — ne lève pas le bras) ;
 *  - `speech` reçoit une fenêtre par phrase : c'est lui qui éteint le
 *    geste pendant la voix et laisse le repos entre les phrases.
 *
 * À texte vide, le plan a une durée nulle : `pose()` retrouve alors
 * exactement la pose du repos (références du banc intactes).
 */
internal fun planDepuisTexte(texte: String, dureeMs: Long): AichaMotion.Plan {
    val cues = planGestes(texte, dureeMs)
    val duree = if (cues.isEmpty()) 0.0 else maxOf(dureeMs, 1_000L) / 1000.0
    val plan = AichaMotion.Plan(duree)
    for (c in cues) {
        val cue = AichaMotion.Cue(
            c.debut,
            c.fin,
            c.kind,
            c.cote,
            "neutre",
            0.55,
        )
        // Même règle que `plan()` du moteur : un geste qui n'a pas de
        // paramètres de main ne lève pas le bras.
        cue.hand = if (aDesMains(c.kind)) c.cote else 0
        plan.cues.add(cue)
        plan.speech.add(AichaMotion.Interval(c.debut, c.fin))
        // `plan.moods` reste vide : les humeurs sont la catégorie3, et
        // `AichaFaces.sample` retombe alors sur le visage de la cue
        // (« neutre ») — le moteur d'origine fait exactement pareil.
    }
    return plan
}

/**
 * Gestes qui bougent les mains : ceux dont la table `GESTURES` du moteur
 * porte des paramètres ([0] non vide). `hoche` et `ecoute` n'en ont pas —
 * leur donner une main ferait lever un bras sans formule (le moteur
 * n'appelle `hands()` que pour ces gestes-là).
 */
private fun aDesMains(kind: String): Boolean = when (kind) {
    "salut", "presente", "confie", "marque", "ouvre", "nuance", "question",
    "accent", "illustre", "explique", "enumere", "compare", "rejouit" -> true
    else -> false
}
