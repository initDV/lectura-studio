package io.github.initdv.lectura

/**
 * Catégorie1 côté téléphone : greffe les deltas de la vie autonome
 * ([VieAutonome.deltas]) sur `AichaMotion.Pose`, juste avant `rig.draw`.
 *
 * Mêmes formules et mêmes bornes que le côté bureau (`poseRepos` de
 * ReposAicha.kt) : les deux fichiers sont jumeaux, tout écart se verrait
 * d'un écran à l'autre. À [VieAutonome.NEUTRE], retour immédiat — la pose
 * du moteur sort strictement inchangée (références du banc à zéro pixel).
 *
 * [attenteVie] s'ajoute au temps de la scène : c'est le temps hors
 * lecture du cycle, celui pendant lequel la vie autonome doit se voir.
 *
 * Seul le téléphone porte les pieds (`stepL`/`stepR` consommés par
 * `AichaGeometry.legs`) : le SVG des lectrices n'a pas de pièces de
 * pieds côté bureau.
 */
internal fun AichaMotion.Pose.appliquerVie(
    vie: VieAutonome,
    t: Double,
    /** Temps hors lecture du cycle (secondes) ajouté à l'horloge de la vie. */
    attenteVie: Double = 0.0,
): Unit {
    // Le temps de la VIE n'est pas celui de la scène : l'attente du cycle
    // ([CycleScene.attente]) fait avancer la vie pendant les respirations,
    // sans devoir accélérer la scène. Sans ce temps propre, un soupir ou
    // des pieds agités devraient se glisser dans la lecture elle-même —
    // exactement ce qui donnait l'impression d'un corps qui bat la mesure.
    val d = vie.deltas(t + attenteVie)
    if (d == DeltaVie()) return

    breath = breath + d.breath
    weight = weight + d.weight
    settle = settle + d.settle
    hip = hip + d.hip
    chest = chest + d.chest
    torse = (torse + d.torse).coerceIn(-BornesVie.TORSE, BornesVie.TORSE)
    neck = neck + d.neck
    tilt = tilt + d.tilt
    yaw = (yaw + d.yaw).coerceIn(-BornesVie.YAW, BornesVie.YAW)
    pitch = (pitch + d.pitch).coerceIn(-BornesVie.PITCH, BornesVie.PITCH)
    gazeX = (gazeX + d.gazeX).coerceIn(-BornesVie.GAZE_X, BornesVie.GAZE_X)
    gazeY = gazeY + d.gazeY
    // Clignement : plus long en fatigue, jamais plus court (max, comme le
    // moteur qui prend le max des paupières et du clignement).
    blinkL = maxOf(blinkL, d.blink)
    blinkR = maxOf(blinkR, d.blink)
    // Frôlement de la cuisse : le poignet gauche glisse le long du corps
    // (même axe que l'ajustement de vêtement du moteur, borné ±19°).
    wristL = (wristL + 3.3 * d.mainVetement).coerceIn(-19.0, 19.0)
    // Bras plus lourds : l'épaule tombe et le coude cède (mêmes bornes).
    armL = (armL - d.brasLourd).coerceIn(-28.0, 60.0)
    armR = (armR - d.brasLourd).coerceIn(-28.0, 60.0)
    flexL = (flexL + d.flexL).coerceIn(0.0, 112.0)
    flexR = (flexR + d.flexR).coerceIn(0.0, 99.0)
    if (d.talonL != 0.0) stepL = avecTalon(stepL, d.talonL)
    if (d.talonR != 0.0) stepR = avecTalon(stepR, d.talonR)
}

/**
 * Talon qui se lève et pivote : pitch + lift (0,35× le pitch, comme les
 *7,25 de lift pour22 de pitch de la marche du moteur) et roll qui suit
 * (rapport −10/22 du moteur).
 */
private fun avecTalon(f: AichaMotion.Foot, pitch: Double): AichaMotion.Foot =
    AichaMotion.Foot(
        f.x,
        f.z,
        f.lift + 0.35 * pitch,
        f.pitch + pitch,
        f.roll - 0.45 * pitch,
        f.grounded,
    )
