package io.github.initdv.lectura

/**
 * Catégorie3 côté téléphone : le corps de l'humeur et de l'émotion.
 *
 * Même forme que `PoseTrait.kt` : on relit la pose du moteur après coup,
 * sans toucher au Java. Les émotions **ne remplacent pas** l'humeur —
 * les deux deltas s'additionnent, bornés comme au bureau.
 *
 * Les visages du catalogue (`expressions.json`, 37 profils) sont joués
 * par le moteur lui-même via `AichaFaces` : c'est `PlanGeste` qui y
 * branche l'état affectif (`face` de la cue + fenêtres de `moods`).
 */
internal fun AichaMotion.Pose.appliquerAffect(affect: EtatAffectif) {
    val e = affect.corps()
    if (e.estNul) return
    // Ibañez : joie = poitrine ouverte et buste vertical ; tristesse =
    // penché, tête basse, regard au sol ; surprise = haut du corps relevé.
    chest += e.chest
    tilt = (tilt + e.tilt).coerceIn(-19.0, 19.0)
    pitch = (pitch + e.pitch).coerceIn(-13.0, 13.0)
    gazeY += e.gazeY
    // Sourcils et sourire passent par les canaux du visage du moteur.
    lids = (lids + 0.16 * e.sourcils).coerceIn(-1.0, 1.0)
    smile = (smile + 0.35 * e.sourire).coerceIn(-1.0, 1.0)
}
