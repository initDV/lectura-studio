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
    /** Visème courant : articulation lue sur le texte (null = niveau seul). */
    viseme: DoubleArray?,
    /** Texte de la scène : source des gestes. */
    texteScene: String,
    /** Durée de l'audio importé (0 = estimation du texte). */
    dureeAudioMs: Long,
    /** Position audio quand elle pilote les gestes (null = temps propre). */
    tAudio: Long?,
    vie: VieAutonome,
    affect: EtatAffectif,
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
    val dureeScene = remember(texteScene, dureeAudioMs) {
        when {
            texteScene.isBlank() -> 0L
            dureeAudioMs > 0 -> dureeAudioMs
            // Estimation : ~14 caractères seconde (150 mots/minute).
            else -> maxOf(5_000L, texteScene.length * 60L / 14)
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
    val cue = cueAuTemps(plan, cycle.tempsPlan(tempsBase) / 1000.0)
    val attente = cycle.attente(tempsBase)
    val overrides = remember(id, temps, document, cue, vie, affect, attente) {
        rigDuPersonnage(personnage, temps, document, cue, vie, affect, attente / 1000.0)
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
        val articulate = viseme != null
        val parle = aBouche && (articulate || boucheParle(niveauVoix.toDouble()))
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
            val mouth = viseme ?: boucheAuNiveau(niveauVoix.toDouble())
            dessinerCoucheBouche(
                document = document,
                overrides = overrides,
                mouth = mouth,
                levres = niveauVoix.toDouble() * 1.4,
            )
        }
    }
}

