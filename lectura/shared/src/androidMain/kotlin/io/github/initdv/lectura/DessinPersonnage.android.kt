package io.github.initdv.lectura

import android.content.Context
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import org.json.JSONObject

/**
 * Android dessine avec **l'ancien moteur Java v1.1.6** (copié tel quel
 * dans androidMain : `Svg`, `AichaRig`, `AichaMotion`…) sur les
 * fichiers de personnages des assets (`characters/<id>.svg`).
 *
 * Le plan vient du texte (`planDepuisTexte`) : mêmes cues que le bureau,
 * donc même catégorie2 (intention → geste). Sans texte, le plan a une
 * durée nulle et `pose()` retrouve exactement la pose du repos ; le temps
 * est porté par `wait`, qui fait tourner le cycle de17,4 s.
 *
 * La **bouche**, elle, suit le niveau de parole passé par la scène
 * (`niveauVoix` = `audio.niveau`) : même fondu que le bureau,
 * [boucheAuNiveau] — au repos (niveau 0) c'est exactement
 * `REST_MOUTH`, la pose de référence du banc ne bouge pas d'un pixel.
 *
 * Filet : sans fichier de personnage (ou pièce SVG manquante), le
 * robot maison [RobotLectura] prend le relais, comme côté bureau.
 */
@Composable
actual fun DessinPersonnage(
    personnage: Personnage,
    modifier: Modifier,
    /** null = animation en direct (boucle de frames) ; une valeur = instant figé. */
    tMs: Long?,
    /** Niveau de la parole0..1 : pilote l'ouverture de la bouche. */
    niveauVoix: Float,
    /** Texte de la scène : source des gestes (catégorie2). */
    texteScene: String,
    /** Durée de l'audio importé (0 = estimation du texte). */
    dureeAudioMs: Long,
    /** Position audio : le plan est daté sur la durée, pas sur la lecture. */
    tAudio: Long?,
    vie: VieAutonome,
    affect: EtatAffectif,
) {
    val id = personnage.id
    val temps = tMs ?: tempsAnime()
    if (id == null) {
        RobotLectura(modifier = modifier, ouvertureBouche = niveauVoix)
        return
    }
    val context = LocalContext.current
    val moteur = remember(id) { moteurAicha(context, id) }
    val table = remember { visagesAicha(context) }
    // Catégorie2 : plan de cues du texte (mêmes intentions que le bureau).
    // Texte vide → plan de durée nulle, donc le repos exact du moteur.
    val plan = remember(texteScene, dureeAudioMs, affect) {
        planDepuisTexte(texteScene, dureeAudioMs, affect)
    }
    if (moteur == null) {
        RobotLectura(modifier = modifier, ouvertureBouche = niveauVoix)
        return
    }

    Canvas(modifier) {
        drawIntoCanvas { cval ->
            val rig = moteur.rig
            // Repos ancien : `wait` porte le temps mural, le cycle de
            //17,4 s sort de `vie = t + wait/1000` (t = 0 sur REST).
            // La bouche suit le niveau de la lecture (banc :0 → REST).
            // Le gain (3e arg) est modulé par le niveau de parole : au
            // repos (niveau 0) il reste 1,0 — pose de référence inchangée ;
            // pendant la parole il monte jusqu'à 1,3 (plafond du moteur),
            // ce qui active les gestes du corps en rythme avec la bouche.
            val gain = (1.0 + 0.3 * niveauVoix.toDouble()).coerceIn(0.0, 1.3)
            val pose = AichaMotion.pose(
                plan,
                0.0,
                gain,
                false,
                "",
                boucheAuNiveau(niveauVoix.toDouble()),
                temps.toDouble(),
                rig.glasses,
                table,
            )
            // Catégorie1 : vie autonome (ennui, fatigue) — deltas additives
            // nulles à NEUTRE, pose de référence du banc intacte.
            pose.appliquerVie(vie, temps / 1000.0)
            // Catégorie2 : traits d'intention (sourcils, paumes, buste) —
            // rien quand aucune cue n'est active.
            pose.appliquerTraits(plan, temps / 1000.0)
            // Catégorie3 : humeur de fond + émotion du texte (corps).
            pose.appliquerAffect(affect)
            rig.draw(pose, temps / 1000.0)
            moteur.svg.fit(cval.nativeCanvas, 0f, 0f, size.width, size.height, false)
        }
    }
}

/** Document + rig ancien pour un personnage des assets, ou null si absent. */
private fun moteurAicha(context: Context, id: String): MoteurAicha? = runCatching {
    val svg = Svg(context.assets.open("characters/$id.svg"))
    val fiche = JSONObject(
        context.assets.open("characters/$id.json").readBytes().decodeToString(),
    )
    val ancre = AichaGeometry.HipAnchor.read(fiche.optJSONArray("appuiHanche"))
    MoteurAicha(svg, AichaRig(svg, ancre))
}.getOrNull()

private class MoteurAicha(val svg: Svg, val rig: AichaRig)

/** Table des visages de l'ancien (expressions.json des assets). */
private fun visagesAicha(context: Context): AichaMotion.Visages = runCatching {
    val json = JSONObject(
        context.assets.open("expressions.json").readBytes().decodeToString(),
    )
    AichaMotion.Visages(json.optJSONObject("visages") ?: JSONObject())
}.getOrDefault(AichaMotion.Visages(JSONObject()))
