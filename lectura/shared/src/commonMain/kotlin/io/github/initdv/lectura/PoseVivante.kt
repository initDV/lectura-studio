package io.github.initdv.lectura

import kotlin.math.sin

/**
 * Traduction des expressions de l'ancien (`character.js`) dans les champs
 * de pose du moteur ([PoseRepos]) — le même rôle que l'écriture SVG de
 * l'ancien, mais sur des nombres.
 *
 * **Les échelles sont calculées, pas choisies.** L'ancien exprimait ses
 * expressions dans son propre repère (dessin d'origine de 200 × 330) ; le
 * moteur a le sien (degrés de cou, cage du sweat). Faute de table de
 * conversion, chaque famille d'effet est ramenée sur une plage que le
 * moteur s'autorise déjà :
 *
 * | geste de l'ancien | champ du moteur | plage du moteur |
 * |---|---|---|
 * | `lid` (1 = ouvert) | `blinkL/R` | 0,92 à l'œil fermé |
 * | `rot` + `headR` (degrés) | `tilt` | quelques degrés |
 * | `headY` (px, ±9) | `pitchDeg` | ±13° |
 * | `headX` (px) | `yawDeg` | ±19° |
 * | `gx`/`gy` + coup d'œil (px) | `gazeX/gazeY` | `gazeX` ±1,8 |
 * | `sway` (degrés) | `tilt` sinusoïdal | ±3° |
 * | `rot` (inclinaison) | `sourcilsEmotion` | 0..1 |
 * | `bounce`/`tremble` (px) | `breath`/`chest` | quelques px |
 *
 * C'est le **seul** endroit du portage qui n'est pas une recopie
 * littérale, parce que les deux repères ne sont pas les mêmes. Tout le
 * reste — durées, fenêtres, amplitudes de gestes, enveloppes, keyframes —
 * est repris à l'identique.
 */
internal fun PoseRepos.avecVivant(v: ExpressionVivante): PoseRepos {
    if (v == ExpressionVivante.VIDE) return this
    val e = v.pose
    // `lid` = ouverture (1 = ouvert) ; le moteur ferme l'œil par `blink`
    // (0,92 = fermé). Une expression à demi-paupière ferme donc l'œil.
    val fermeture = (1.0 - e.lid).coerceIn(0.0, 1.0)
    // Coup d'œil : 4,5 px (le maximum de l'ancien) = course pleine du regard.
    val regardX = v.regardX / 4.5 * 1.8
    // Balancement de la tête (sway) : oscillation lente, comme l'ancien.
    val balancement = e.sway * sin(t * 1.1)
    // Tremblement : le corps vibre ; 1,5 (colère) reste lisible.
    val tremble = e.tremble * sin(t * 3.1) * 0.6
    return copy(
        blinkL = maxOf(blinkL, 0.92 * fermeture),
        blinkR = maxOf(blinkR, 0.92 * fermeture),
        gazeX = (gazeX + regardX + e.gx / 20.0).coerceIn(-1.8, 1.8),
        gazeY = gazeY + e.gy / 6.0 + v.regardY / 3.0,
        tilt = tilt + e.rot + e.headR + balancement + tremble,
        pitchDeg = (pitchDeg + e.headY / 9.0 * 3.0 + v.reaction.headY / 3.0)
            .coerceIn(-13.0, 13.0),
        yawDeg = (yawDeg + e.headX / 2.0).coerceIn(-19.0, 19.0),
        // Inclinaison des sourcils : l'ancien, positif = triste. Le moteur
        // n'a qu'une amplitude 0..1 (sourcils qui montent) : on passe par
        // la valeur absolue, le signe ne se lit pas à cette échelle.
        sourcilsEmotion = (sourcilsEmotion + kotlin.math.abs(e.rot) / 18.0).coerceIn(0.0, 1.0),
        chest = chest + e.bounce * 0.4 + tremble * 0.3,
        breath = breath + e.bounce * 0.8 + v.reaction.corpsY,
        settle = settle + e.bodyY * 0.5,
        // Geste ponctuel : hochement (gy), non (gx), saut (via `settle`).
        tete = tete + v.impulsion.gy * 0.5 + v.impulsion.saut * 0.3,
        hairL = hairL + v.impulsion.gx * 0.4,
        hairR = hairR + v.impulsion.gx * 0.4,
        // Scène : la tête se penche (gratter, lunettes) et le corps suit.
        neckDeg = neckDeg + v.scene.headR * 0.5,
        // Corps penché : l'ancien le posait en rotation du bassin.
        torse = (torse + e.lean * 0.6).coerceIn(-33.0, 33.0),
        // Scène : la main tire la tête sur le côté (gx des keyframes).
        weight = weight + v.scene.gx * 0.3,
    )
}

/**
 * L'état vivant complet pour un instant : expression posée, geste en
 * cours, scène, parasite, ponctuation, coup d'œil. Pendant « nombres » de
 * `Character.tick()`.
 *
 * [parle] est le niveau de voix (0..1), [reactions] le plan de
 * ponctuation ; [graine] rend les tirages reproductibles.
 */
fun etatVivant(
    tMs: Long,
    niveau: PersonnageVivant,
    expression: String = "",
    force: Double = 1.0,
    melange: String = "",
    poids: Double = 0.0,
    parle: Double = 0.0,
    reactions: List<Reactions.Reaction> = emptyList(),
    echelle: Double = 1.0,
): ExpressionVivante {
    // L'expression ne change que si elle change : la pose cible n'est
    // recalculée qu'au changement, pas à chaque image.
    niveau.siExpressionChange(expression, force, melange, poids)
    return niveau.avancer(tMs, parle, reactions, echelle)
}
