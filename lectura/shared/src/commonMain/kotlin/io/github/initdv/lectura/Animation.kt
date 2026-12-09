package io.github.initdv.lectura

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Moteur d'animation (bloc 2b).
 *
 * Un rig produit, à chaque instant, une carte id → opérations que le dessin
 * applique avant la pose du nœud. Le dessin reste le même fichier, la même
 * analyse, la même mémoire : seul le delta par frame change.
 *
 * Les rythmes du repos sont ceux du moteur v1.1.6 (RobotChoreo) — même
 * période de respiration, mêmes fenêtres de vie — adaptés aux pièces du
 * SVG du catalogue.
 */

/** Instants de la boucle d'animation, en millisecondes écoulées. */
@Composable
fun tempsAnime(): Long {
    var t by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        var depart = -1L
        while (true) {
            withFrameNanos { nanos ->
                if (depart < 0) depart = nanos
                t = (nanos - depart) / 1_000_000L
            }
        }
    }
    return t
}

/**
 * Repos du robot : respiration, inclinaison, bras, regard, sourcils.
 *
 * Rythmes de `RobotChoreo.sample()` en version repos (sans accents) :
 * respiration `0.5 − 0.5·cos(2πt/3.6)` (période 3,6 s), inclinaison
 * lente, balancement des bras autour des pivots d'épaule de
 * [FicheRobotLectura], regard et sourcils en sinusoïdes décalées.
 */
fun rigRobot(tMs: Long): Map<String, List<TransfertSvg>> {
    val t = tMs / 1000.0
    val deuxPi = 2 * PI
    val souffle = 0.5 - 0.5 * cos(deuxPi * t / 3.6)
    val y = ((souffle - 0.5) * 2.4).toFloat()
    val tilt = (0.6 * sin(t * 1.22)).toFloat()
    val regard = (1.0 * sin(t * 0.9)).toFloat()
    val brasL = (1.4 * sin(t * 1.10)).toFloat()
    val brasR = (1.4 * sin(t * 1.10 + 1.1)).toFloat()
    val sourcil = (0.7 * sin(t * 1.4)).toFloat()
    return mapOf(
        "body" to listOf(TransfertSvg.Deplacer(0f, y), TransfertSvg.Tourner(tilt, 120f, 360f)),
        "arm-l" to listOf(TransfertSvg.Tourner(brasL, 128f, 248f)),
        "arm-r" to listOf(TransfertSvg.Tourner(brasR, 112f, 248f)),
        "eye-l" to listOf(TransfertSvg.Deplacer(regard, 0f)),
        "eye-r" to listOf(TransfertSvg.Deplacer(regard, 0f)),
        "brow-l" to listOf(TransfertSvg.Deplacer(0f, -sourcil)),
        "brow-r" to listOf(TransfertSvg.Deplacer(0f, sourcil)),
    )
}

/**
 * Rig du personnage à l'instant [tMs] : la carte d'overrides du dessin.
 * Robots = [rigRobot] (mêmes pièces sur les deux fichiers) ;
 * lectrices = [rigAicha] (repos du moteur v1.1.6) ; [document] sert à
 * déterminer si le personnage porte des lunettes.
 */
fun rigDuPersonnage(
    personnage: Personnage,
    tMs: Long,
    document: DocumentSvg? = null,
    cue: CueGeste? = null,
    vie: VieAutonome = VieAutonome.NEUTRE,
    affect: EtatAffectif = EtatAffectif.NEUTRE,
    /**
     * Attente hors lecture (secondes) — la respiration du cycle. Elle fait
     * avancer la vie sans ré-échelonner le repos ; 0 = rien ne change.
     */
    attente: Double = 0.0,
    /**
     * Couches vivantes de l'ancien (expression, geste, scène, parasite,
     * ponctuation, coup d'œil). Vide par défaut : le repos de référence
     * reste intact.
     */
    vivant: ExpressionVivante = ExpressionVivante.VIDE,
): Map<String, List<TransfertSvg>> =
    when (personnage) {
        // Les robots suivent le repos : leurs pièces n'ont pas le
        // maillage de gestes des lectrices (voir Gestes.kt).
        Personnage.RobotLectura, Personnage.RobotRouge -> rigRobot(tMs)
        else -> rigAicha(tMs, lunettesDuDocument(document), cue, vie, affect, attente, vivant)
    }
