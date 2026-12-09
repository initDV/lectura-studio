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
 * donc même catégorie2 (intention → geste). Le texte se joue **puis se
 * repose** (lecture + respiration) : sans cette respiration, les cues se
 * succédaient sans silence et les comportements des catégories1/3 — qui
 * vivent précisément dans les pauses — restaient invisibles. Sans texte,
 * le plan a une durée nulle et `pose()` retrouve exactement la pose du
 * repos ; le temps est porté par `wait`, qui fait tourner le cycle de
 * 17,4 s.
 *
 * La **bouche** articule : la scène fournit le visème courant
 * (`viseme`), calculé sur le texte et sur la position de lecture
 * ([ParoleDite]) ; à défaut, le niveau de parole donne l'ouverture
 * historique ([boucheAuNiveau], exactement `REST_MOUTH` à zéro — la pose
 * de référence du banc ne bouge pas d'un pixel).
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
    /** Niveau de la parole0..1 : ouverture de la bouche par défaut. */
    niveauVoix: Float,
    /**
     * Visème courant (6 champs du moteur : largeur, ouverture, rond,
     * menton, dents, langue). Null = bouche guidée par [niveauVoix].
     */
    viseme: DoubleArray?,
    /** Texte de la scène : source des gestes (catégorie2). */
    texteScene: String,
    /** Durée de l'audio importé (0 = estimation du texte). */
    dureeAudioMs: Long,
    /** Position audio : le plan est daté sur la durée, pas sur la lecture. */
    tAudio: Long?,
    vie: VieAutonome,
    affect: EtatAffectif,
    /** Expression directe de l'ancien catalogue ('' = l'humeur seule). */
    expression: String = "",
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
    if (moteur == null) {
        RobotLectura(modifier = modifier, ouvertureBouche = niveauVoix)
        return
    }

    // Durée de la scène : celle que le plan peut utiliser. Sans piste ni
    // lecture, `audio.dureeMs` vaut 0 — le plan serait alors écrasé sur
    // 1 s (toutes les cues dans la première seconde, jamais jouées) ; on
    // prend donc la durée estimée du texte, bornée bas pour que les
    // gestes aient de la place.
    // La parole dite : une syllabe, une forme de bouche, et SA durée. Le
    // temps des gestes, celui de la bouche et celui du sous-titre viennent
    // tous de ce découpage — trois choses qui ne peuvent plus diverger.
    val parole = remember(texteScene) { ParoleDite(texteScene) }
    val dureeScene = remember(texteScene, dureeAudioMs, parole) {
        when {
            // Une piste audio réelle impose son temps (la voix peut être
            // plus lente ou plus rapide que l'estimation).
            dureeAudioMs > 0 -> dureeAudioMs
            parole.dureeMs > 0 -> parole.dureeMs
            else -> 0L
        }
    }
    val plan = remember(texteScene, dureeScene, affect) {
        planDepuisTexte(texteScene, dureeScene, affect)
    }

    // Cycle de la scène : le texte se joue, puis le personnage respire
    // ([CycleScene]). Sans cette respiration, le texte rejouait bout à
    // bout — aucune pause de plus de 2 s, donc l'ennui ne montait jamais
    // et les comportements autonomes restaient invisibles.
    val cycle = remember(dureeScene) { CycleScene(dureeScene) }

    // -------------------------------------------------------------- vivant
    // Les couches de l'ancien `character.js` : expression posée, geste
    // ponctuel, scène (gratter, lunettes), parasite, ponctuation, coup
    // d'œil. Une instance par scène : elle porte l'état que `tick()`
    // gardait dans l'objet Character.
    val niveauVivant = remember(id, texteScene) {
        PersonnageVivant(
            style = StylesMouvement.de(CataloguePersonnages.fiches[id]?.styleMouvement ?: "fluide"),
            graine = (id?.hashCode() ?: 0) and 0x7fffffff,
        )
    }
    val reactions = remember(texteScene, dureeScene) {
        Reactions.plan(texteScene, dureeScene)
    }

    Canvas(modifier) {
        drawIntoCanvas { cval ->
            val rig = moteur.rig
            // Le gain reste 1,0 : il multiplie TOUT le corps (activity,
            // foyer) et faisait « pomper » la silhouette au rythme de la
            // voix — l'effet métronome. Le texte agit désormais par les
            // cues du plan, pas par un gain global.
            // Temps du plan : celui de la lecture, dans le cycle
            // lecture + respiration. Pendant la respiration il reste borné
            // à la fin du texte : plus aucune cue n'est active, `pose()`
            // retombe au repos — c'est là que la vie autonome se voit.
            // Sans texte (`dureeScene = 0`), le cycle est vide : le temps
            // mural passe tel quel et le moteur garde sa vie (respiration,
            // clignements, transferts de poids). Le figer à 0 — ce que
            // faisait `tempsPlan(0)` — laissait le personnage absolument
            // immobile dès que la scène n'avait pas de texte.
            val tPlan = cycle.tempsPlan(temps)
            // `wait` du moteur : le temps d'attente qui fait avancer la VIE
            // autonome (fenêtres de vie, clignements) indépendamment du
            // plan. Pendant la lecture il vaut 0 (le plan porte le temps) ;
            // pendant la respiration il compte l'attente — sans lui, la vie
            // resterait figée sur le dernier instant du texte, exactement
            // quand elle doit se voir.
            val attente = cycle.attente(temps)
            val pose = AichaMotion.pose(
                plan,
                // Sans cela la pose restait figée sur t=0 : aucun geste.
                tPlan.toDouble(),
                1.0,
                false,
                "",
                // Bouche : la forme de la syllabe en cours (une forme
                // tenue, comme l'ancien Lectura — pas un lissage). Pendant
                // la respiration et avant la première syllable : repos.
                viseme ?: if (dansLaParole(cycle, temps, parole)) {
                    parole.formeAEchelle(tPlan, dureeScene)
                } else {
                    boucheAuNiveau(niveauVoix.toDouble())
                },
                attente.toDouble(),
                rig.glasses,
                table,
            )
            // Catégorie1 : vie autonome (ennui, fatigue) — deltas additives
            // nulles à NEUTRE, pose de référence du banc intacte. L'horloge
            // de la vie est celle de la scène DÉCALÉE de l'attente : un
            // soupir ou des pieds agités se produisent donc pendant les
            // respirations, jamais au rythme des phrases.
            pose.appliquerVie(vie, temps / 1000.0, attente / 1000.0)
            // Catégorie2 : traits d'intention (sourcils, paumes, buste) —
            // rien quand aucune cue n'est active.
            pose.appliquerTraits(plan, tPlan / 1000.0)
            // Catégorie3 : humeur de fond + émotion du texte (corps).
            pose.appliquerAffect(affect)
            // Couche vivante de l'ancien : expression, geste, scène,
            // parasite, ponctuation, coup d'œil — les deltas additives que
            // `Character.tick()` écrivait dans son SVG. Tant qu'aucune
            // expression n'est posée et qu'aucune fenêtre n'est ouverte,
            // l'état est vide et `pose` sort inchangée (banc à zéro pixel).
            pose.appliquerVivant(
                etatVivant(
                    tMs = temps,
                    niveau = niveauVivant,
                    expression = if (expression.isNotEmpty()) expression else expressionDeFond(affect),
                    force = if (expression.isNotEmpty()) 1.0 else affect.forceVisage,
                    parle = if (dansLaParole(cycle, temps, parole)) {
                        parole.niveauAu(tPlan)
                    } else {
                        niveauVoix.toDouble()
                    },
                    reactions = reactions,
                ),
            )
            rig.draw(pose, temps / 1000.0)
            moteur.svg.fit(cval.nativeCanvas, 0f, 0f, size.width, size.height, false)
        }
    }
}

/**
 * Le temps du plan tombe-t-il dans la parole ? Pendant la respiration du
 * cycle, la bouche se repose : elle ne reste pas ouverte sur la dernière
 * syllabe. `niveauVoix` prend alors le relais (piste audio réelle, ou 0).
 */
private fun dansLaParole(cycle: CycleScene, temps: Long, parole: ParoleDite): Boolean =
    parole.dureeMs > 0L &&
        !cycle.enRespiration(temps) &&
        cycle.tempsPlan(temps) < parole.dureeMs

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
