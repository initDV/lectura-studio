package io.github.initdv.lectura

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier

@Composable
actual fun DessinPersonnage(
    personnage: Personnage,
    modifier: Modifier,
    /** null = animation en direct (boucle de frames) ; une valeur = instant figé. */
    tMs: Long?,
    /** Niveau de la parole0..1 : ouverture de la bouche par défaut. */
    niveauVoix: Float,
    /** Visème forcé (instantané figé) : null = la bouche suit le texte. */
    viseme: DoubleArray?,
    /** Texte de la scène : source des gestes. */
    texteScene: String,
    /** Durée de l'audio importé (0 = estimation du texte). */
    dureeAudioMs: Long,
    /** Position audio quand elle pilote les gestes (null = temps propre). */
    tAudio: Long?,
    vie: VieAutonome,
    affect: EtatAffectif,
    /** Expression directe de l'ancien catalogue ('' = l'humeur seule). */
    expression: String = "",
) {
    val id = personnage.id
    val temps = tMs ?: tempsAnime()
    val source = id?.let { CataloguePersonnages.svg[it] }
    val document = remember(id, source) {
        if (id != null && source != null) {
            MemoireSvg.document(id, source)
        } else {
            null
        }
    }
    // La parole dite : une syllabe, une forme de bouche, et SA durée.
    // Gestes, bouche et sous-titre partagent ce découpage.
    val parole = remember(texteScene) { ParoleDite(texteScene) }
    val dureeScene = remember(texteScene, dureeAudioMs, parole) {
        when {
            dureeAudioMs > 0 -> dureeAudioMs
            parole.dureeMs > 0 -> parole.dureeMs
            else -> 0L
        }
    }
    val plan = remember(texteScene, dureeScene) {
        if (dureeScene <= 0L) emptyList() else planGestes(texteScene, dureeScene)
    }
    // Cycle lecture + respiration : le texte se joue, puis le personnage
    // vit (ennui, soupir, humeur). Hors lecture, pas de cue active : le
    // repos du moteur reprend la main — c'est là que la vie se voit.
    val cycle = remember(dureeScene) { CycleScene(dureeScene) }
    val tempsBase = tAudio ?: temps
    val tPlan = cycle.tempsPlan(tempsBase)
    val cue = cueAuTemps(plan, tPlan / 1000.0)
    // Bouche : la forme de la syllabe en cours (une syllabe = une forme),
    // tenue pendant toute la durée de la syllabe — la méthode de l'ancien
    // Lectura, qui garantissait que la bouche suive le texte.
    val formeSyllabe = remember(tPlan, parole) {
        if (parole.dureeMs > 0L && tPlan < parole.dureeMs && !cycle.enRespiration(tempsBase)) {
            parole.formeAEchelle(tPlan, dureeScene)
        } else {
            null
        }
    }
    val attente = cycle.attente(tempsBase)
    // -------------------------------------------------------------- vivant
    // Les couches de l'ancien `character.js` : expression posée, geste
    // ponctuel, scène (gratter, lunettes), parasite, ponctuation, coup
    // d'œil. Une instance par scène : elle porte l'état que `tick()`
    // gardait dans l'objet Character (phase, clignements, fenêtres).
    //
    // L'expression de fond vient de l'humeur (Humeur.kt) ; sans texte et
    // sans humeur elle est vide, et la pose de référence du banc reste
    // exacte (0 % de pixels divergents).
    val niveauVivant = remember(id, texteScene) {
        PersonnageVivant(
            style = StylesMouvement.de(CataloguePersonnages.fiches[id]?.styleMouvement ?: "fluide"),
            graine = (id?.hashCode() ?: 0) and 0x7fffffff,
        )
    }
    val reactions = remember(texteScene, dureeScene) {
        Reactions.plan(texteScene, dureeScene)
    }
    val parleNiveau = if (parole.dureeMs > 0L && tPlan < parole.dureeMs) {
        parole.niveauAu(tPlan)
    } else {
        niveauVoix.toDouble()
    }
    val etat = etatVivant(
        tMs = tempsBase,
        niveau = niveauVivant,
        // L'expression choisie dans le menu l'emporte (c'est ce que faisait
        // `setExpression`) ; sinon c'est l'humeur qui parle.
        expression = if (expression.isNotEmpty()) expression else expressionDeFond(affect),
        force = if (expression.isNotEmpty()) 1.0 else affect.forceVisage,
        parle = parleNiveau,
        reactions = reactions,
    )
    val overrides = remember(id, temps, document, cue, vie, affect, attente, etat) {
        rigDuPersonnage(personnage, temps, document, cue, vie, affect, attente / 1000.0, etat)
    }

    if (document == null) {
        // Filet : catalogue absent — le dessin maison, validé depuis le
        // premier jour, prend le relais. Sa bouche suit le niveau de la
        // lecture, comme les lectrices.
        RobotLectura(modifier = modifier, ouvertureBouche = niveauVoix)
        return
    }

    Canvas(modifier) {
        // La bouche animée n'existe que sur le visage des lectrices —
        // les robots n'ont pas de plan-visage, leur bouche reste celle du fichier.
        val aBouche = document.index.containsKey("plan-visage")
        val mouth = viseme ?: formeSyllabe
        val parle = aBouche && (mouth != null || boucheParle(niveauVoix.toDouble()))
        val carte = if (parle) {
            overrides + mapOf(
                "levres-repos" to listOf(TransfertSvg.Cacher),
                "bouche" to listOf(TransfertSvg.Cacher),
            )
        } else {
            overrides
        }
        dessiner(document, carte)
        if (parle) {
            val formee = mouth ?: boucheAuNiveau(niveauVoix.toDouble())
            dessinerCoucheBouche(
                document = document,
                overrides = overrides,
                mouth = formee,
                levres = niveauVoix.toDouble() * 1.4,
            )
        }
    }
}

