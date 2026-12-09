package io.github.initdv.lectura

/**
 * Couche vivante côté téléphone : greffe [ExpressionVivante] sur la pose
 * du moteur Java (`AichaMotion.Pose`), juste avant `rig.draw`.
 *
 * Mêmes correspondances que le bureau ([PoseVivante.kt]) : c'est le même
 * moteur de vie qui alimente les deux, seules les écritures diffèrent.
 * À [ExpressionVivante.VIDE], retour immédiat — la pose du moteur sort
 * strictement inchangée (références du banc à zéro pixel).
 */
internal fun AichaMotion.Pose.appliquerVivant(v: ExpressionVivante) {
    if (v == ExpressionVivante.VIDE) return
    val e = v.pose
    // Yeux : `lid` = ouverture ; le moteur ferme par `blinkL/R`.
    val fermeture = (1.0 - e.lid).coerceIn(0.0, 1.0)
    blinkL = maxOf(blinkL, 0.92 * fermeture)
    blinkR = maxOf(blinkR, 0.92 * fermeture)
    // Regard : le coup d'œil de l'ancien, sur la même plage que le moteur.
    gazeX = (gazeX + v.regardX / 4.5 * 1.8 + e.gx / 20.0).coerceIn(-1.8, 1.8)
    gazeY += e.gy / 6.0 + v.regardY / 3.0
    // Tête : inclinaison et hochements ; la ponctuation s'y ajoute.
    val balancement = e.sway * kotlin.math.sin(v.parleLisse * 1.1)
    tilt += e.rot + e.headR + balancement + e.tremble * 0.6
    yaw = (yaw + e.headX / 2.0).coerceIn(-19.0, 19.0)
    pitch = (pitch + e.headY / 9.0 * 3.0 + v.reaction.headY / 3.0).coerceIn(-13.0, 13.0)
    // Corps : rebond, tremblement, tassement de l'expression.
    chest += e.bounce * 0.4 + e.tremble * 0.3
    breath += e.bounce * 0.8 + v.reaction.corpsY
    settle += e.bodyY * 0.5
    // Sourcils : le moteur n'a pas d'amplitude dédiée — `lids` porte la
    // tension du regard (0..1, comme l'ancien `focus`), borné.
    lids = (lids + kotlin.math.abs(e.rot) / 18.0).coerceIn(-1.0, 1.0)
    // Geste ponctuel : hochement, non, saut.
    tilt += v.impulsion.gy * 0.5
    neck += v.impulsion.gx * 0.2 + v.scene.headR * 0.5
    settle += v.impulsion.saut * 0.3
    // Corps penché et scène : même correspondance que le bureau.
    torse = (torse + e.lean * 0.6).coerceIn(-33.0, 33.0)
    weight += v.scene.gx * 0.3
    // Bras : l'expression, le parasite d'épaule et la scène de l'ancien.
    armL += e.armL + v.micro.epauleG
    armR += -(e.armR + v.micro.epauleD + v.scene.armR)
    flexL += e.foreL + v.micro.coudeG
    flexR += -(e.foreR + v.micro.coudeD + v.scene.foreR)
}
