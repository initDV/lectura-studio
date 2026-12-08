package io.github.initdv.lectura

/**
 * Catégorie2 — les traits d'intention que le moteur v1.1.6 ne portait
 * pas, appliqués **par-dessus** ses cues (aucun geste nouveau : les15
 * cues du moteur restent la base, les deux plateformes jouent les mêmes).
 *
 * Ce que chaque intention ajoute (spécification2.1 → 2.5) :
 *
 *  - **question** : sourcils qui se soulèvent, buste qui avance pour mieux
 *    écouter la réponse, main qui s'ouvre vers l'interlocuteur (le moteur
 *    ne fait que la tête) ;
 *  - **explication / présentation / comparaison** : paumes qui s'ouvrent
 *    vers l'interlocuteur, buste plus expansif ;
 *  - **hésitation** : main qui monte près de la bouche, regard qui s'égare
 *    (le geste `nuance` du moteur, enrichi) ;
 *  - **affirmation / conclusion** : hochement net puis mains qui se
 *    posent — le geste du moteur, tenu jusqu'au bout de la phrase.
 *
 * Morphologie : toutes les valeurs restent dans les bornes du rig
 * (sourcils : 1,6 px de course pour la tête de 40 px ; buste : 1,4° de
 * plus que le torse du moteur ; paumes : 0,32 d'ouverture, l'amplitude
 * exacte que le moteur réserve à `face` dans drawHand).
 *
 * Fondements : illustrateurs et régulateurs d'Ekman & Friesen, kinesics
 * (sourcils hauts = question, inclinaison = curiosité) — voir
 * `RECHERCHE-COMPORTEMENTS.md`.
 */
data class TraitsIntention(
    /** Sourcils qui montent (0..1) — question, surprise légère. */
    val sourcils: Double = 0.0,
    /** Buste qui avance (0..1) — question, écoute active. */
    val busteAvant: Double = 0.0,
    /** Paumes ouvertes vers l'interlocuteur (0..1) — expliquer, présenter. */
    val paumes: Double = 0.0,
    /** Main qui monte près de la bouche (0..1) — hésitation, réflexion. */
    val mainVisage: Double = 0.0,
) {
    companion object {
        val AUCUN = TraitsIntention()

        /** Les traits d'une intention, à l'instant [u] dans sa phrase (0..1). */
        fun de(kind: String, u: Double): TraitsIntention {
            if (u < 0.0 || u > 1.0) return AUCUN
            // Enveloppe commune : montée douce, tenue, retombée en fin de
            // phrase (les traits suivent la voix, ils ne claquent pas).
            val tenue = enveloppe(u)
            return when (kind) {
                "question" -> TraitsIntention(
                    sourcils = 1.0 * tenue,
                    busteAvant = 0.85 * tenue,
                    paumes = 0.35 * tenue,
                )
                "explique" -> TraitsIntention(paumes = 1.0 * tenue, busteAvant = 0.35 * tenue)
                "presente" -> TraitsIntention(paumes = 0.85 * tenue)
                "compare" -> TraitsIntention(paumes = 0.9 * tenue, busteAvant = 0.2 * tenue)
                "enumere" -> TraitsIntention(paumes = 0.6 * tenue)
                "nuance" -> TraitsIntention(
                    mainVisage = 1.0 * tenue,
                    // Regard qui part vers le haut-côté pendant la recherche.
                    sourcils = 0.45 * tenue,
                )
                "hoche", "marque" -> TraitsIntention(busteAvant = 0.4 * tenue)
                else -> AUCUN
            }
        }

        /**
         * Enveloppe du trait dans la phrase : montée après le premier
         * dixième, tenue, retombée sur le dernier cinquième — les gestes
         * du moteur, eux, ont leur propre pulsation.
         */
        private fun enveloppe(u: Double): Double {
            val montee = smooth(0.10, 0.34, u)
            val chute = 1.0 - smooth(0.72, 0.98, u)
            return montee * chute
        }
    }
}
