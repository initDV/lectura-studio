package io.github.initdv.lectura

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Contenus des menus de la phase A.
 *
 * Rien ici ne touche au disque ni à un système de fichiers : les champs vivent
 * en mémoire le temps de la session. C'est volontaire — la phase A est une
 * interface, pas un moteur. Aucune boîte de dialogue système n'est ouverte :
 * tout se passe dans le panneau de droite.
 */

/** Version affichée dans Réglages. Tenue à la main pour l'instant. */
private const val VERSION = "0.2.0"

// ---------------------------------------------------------------- Projet

/**
 * Menu Projet : texte de la scène et actions — **deux cartes arrondies**
 * « Texte de la scène » (zone de saisie, Coller, Effacer, compteur) et
 * « Actions » (Lire, Enregistrer).
 *
 * Le texte est [texteScene] lui-même, sans état local — la même donnée
 * que le menu Texte, dans les deux sens. La lecture pilote l'[EtatAudio]
 * de l'atelier, dans cet ordre de préférence :
 * - avec une piste audio importée : bouche synchronisée sur l'audio ;
 * - **avec une voix choisie** ([voix], menu Voix) et un texte : synthèse
 *   hors ligne par l'ancien moteur ([VoixMoteur.synthetiser]) → la piste
 *   devient un audio comme un autre (bouche, gestes, export) ;
 * - **sans piste ni voix mais avec un texte** : **lecture simulée** — la
 *   bouche s'anime au rythme des syllabes estimées ([SimulateurParole]),
 *   les gestes s'activent, le sous-titre affiche le texte. Aucun son.
 * Pendant la lecture, le bouton devient « Arrêter » et une barre de
 * progression montre le temps écoulé ; pendant une synthèse, il est
 * inactif et la progression indique les fragments traités.
 */
@Composable
fun ContenuProjet(
    texteScene: String,
    onTexteScene: (String) -> Unit,
    voix: String,
    audio: EtatAudio,
    export: ExportEtat,
    onDemarrerExport: () -> Unit,
) {
    var retour by remember { mutableStateOf("") }
    var syntheseEnCours by remember { mutableStateOf(false) }
    var progressionSynthese by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    val portee = rememberCoroutineScope()
    val sansAudio = !audio.charge && !audio.enLecture
    val rienAJouer = texteScene.isBlank() && sansAudio

    /** Clé de la piste synthétisée pour ce couple voix|texte. */
    fun cleVoix() = "$voix|$texteScene"

    /** true si la piste en mémoire correspond à ce qu'il faut jouer/exporter. */
    fun pisteValide(): Boolean = when {
        !audio.charge -> false
        !audio.synthetisee -> true // piste importée : prioritaire, comme avant
        else -> audio.cleSynthese == cleVoix()
    }

    /**
     * Synthétise le texte avec la voix choisie, puis exécute [agir].
     * En cas d'échec, [surEchec] garde l'application utilisable (message +
     * repli sur la lecture simulée pour Lire, export sans voix pour
     * Enregistrer).
     */
    fun synthetiserEt(agir: () -> Unit, surEchec: (String) -> Unit) {
        if (syntheseEnCours) return
        val cle = cleVoix()
        syntheseEnCours = true
        progressionSynthese = null
        portee.launch {
            try {
                val wav = VoixMoteur.synthetiser(texteScene, voix) { v, t ->
                    progressionSynthese = v to t
                }
                audio.chargerSynthese(cle, wav)
                agir()
            } catch (e: CancellationException) {
                // Menu changé pendant la synthèse : on abandonne proprement,
                // sans faux message ni lecture « de repli » intempestive.
                throw e
            } catch (e: Throwable) {
                // Exception du moteur comme Error de liaison : la lecture
                // retombe sur la bouche simulée, jamais de crash.
                surEchec(e.message ?: "erreur inconnue")
            } finally {
                syntheseEnCours = false
                progressionSynthese = null
            }
        }
    }

    fun demarrerLecture() {
        when {
            syntheseEnCours -> Unit
            audio.enLecture -> {
                audio.arreter()
                retour = "Lecture arrêtée."
            }
            audio.charge && !audio.synthetisee -> {
                audio.basculerLecture(texteScene)
                retour = "Lecture en cours : gestes, bouche et audio synchronisés."
            }
            texteScene.isBlank() -> retour = "Écris un texte ou importe un audio d'abord"
            voix.isBlank() -> {
                audio.basculerLecture(texteScene)
                retour = "Lecture simulée lancée : bouche et gestes au rythme " +
                    "du texte, pas de son."
            }
            pisteValide() -> {
                audio.basculerLecture(texteScene)
                retour = "Lecture en cours : voix synthétisée, gestes et bouche " +
                    "synchronisés."
            }
            else -> synthetiserEt(
                agir = {
                    audio.basculerLecture(texteScene)
                    retour = "Lecture en cours : voix synthétisée, gestes et " +
                        "bouche synchronisés."
                },
                surEchec = { raison ->
                    // Une piste synthétisée périmée ne doit pas être jouée :
                    // on l'oublie, puis on retombe sur la bouche simulée.
                    if (audio.synthetisee && audio.cleSynthese != cleVoix()) audio.oublier()
                    audio.basculerLecture(texteScene)
                    retour = "Synthèse impossible : $raison. Lecture simulée."
                },
            )
        }
    }

    fun lancerEnregistrement() {
        if (syntheseEnCours) return
        if (voix.isNotBlank() && texteScene.isNotBlank() && !pisteValide()) {
            // La piste manque ou le texte a changé depuis la dernière
            // synthèse : la voix doit être dans la vidéo. Si la synthèse
            // échoue, l'export part quand même (bouche muette, comme avant).
            synthetiserEt(
                agir = onDemarrerExport,
                surEchec = { raison ->
                    retour = "Synthèse impossible : $raison. Export sans voix."
                    onDemarrerExport()
                },
            )
        } else {
            onDemarrerExport()
        }
    }

    // -------------------------------------------------- Texte de la scène
    Encart(titre = "Texte de la scène") {
        ZoneTexteScene(valeur = texteScene, onValeur = onTexteScene)
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "${texteScene.length} caractères",
                color = Sourdine,
                fontSize = 10.sp,
            )
            Spacer(Modifier.weight(1f))
            // Capturé ici : `LocalClipboardManager.current` n'est
            // accessible que depuis un composable, pas dans le clic.
            val pressePapiers = LocalClipboardManager.current
            BoutonMini(texte = "Coller", onClic = {
                val duPressePapiers = pressePapiers.getText()?.text
                if (duPressePapiers.isNullOrEmpty()) {
                    retour = "Le presse-papiers est vide."
                } else {
                    onTexteScene(texteScene + duPressePapiers)
                    retour = "Texte collé depuis le presse-papiers."
                }
            })
            Spacer(Modifier.width(6.dp))
            BoutonMini(texte = "Effacer", onClic = {
                onTexteScene("")
                retour = "Texte effacé."
            })
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = "La même donnée que le menu Texte : ce qui est écrit ici " +
                "apparaît là-bas, et l'inverse. Le collage du presse-papiers " +
                "est pris en compte.",
            color = Sourdine,
            fontSize = 10.sp,
            lineHeight = 14.sp,
        )
    }

    Spacer(Modifier.height(14.dp))

    // ------------------------------------------------------------- Actions
    Encart(titre = "Actions") {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BoutonLire(
                actif = !syntheseEnCours,
                enLecture = audio.enLecture,
                onClic = ::demarrerLecture,
            )
            BoutonEnregistrer(
                onClic = ::lancerEnregistrement,
                actif = export !is ExportEtat.EnCours && !syntheseEnCours,
            )
        }

        if (syntheseEnCours) {
            Spacer(Modifier.height(10.dp))
            Text(
                text = progressionSynthese
                    ?.let { (v, t) -> "Synthèse en cours… fragment $v / $t" }
                    ?: "Synthèse en cours…",
                color = Violet,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                modifier = Modifier.testTag("synthese-en-cours"),
            )
        }

        if (audio.enLecture) {
            Spacer(Modifier.height(10.dp))
            ProgressionLecture(audio = audio)
        }

        // Messages d'état visibles sans cliquer : on sait tout de suite
        // pourquoi Lire ne joue rien, avant même d'appuyer.
        if (rienAJouer) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Écris un texte ou importe un audio d'abord",
                color = RougeExport,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                modifier = Modifier.testTag("rien-a-jouer"),
            )
        } else if (sansAudio) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = if (voix.isBlank()) {
                    "Pas de voix : bouche simulée. Importe un audio " +
                        "pour le son réel."
                } else {
                    "Voix choisie : Lire synthétisera le texte avec cette " +
                        "voix (menu Voix)."
                },
                color = RougeExport,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                modifier = Modifier.testTag("sans-audio"),
            )
        }

        when (export) {
            is ExportEtat.EnCours -> {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Export en cours… ${(export.progression * 100).toInt()} %",
                    color = Violet,
                    fontSize = 12.sp,
                )
            }
            is ExportEtat.Termine -> {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Vidéo enregistrée : ${export.fichier}",
                    color = VertExport,
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                )
            }
            is ExportEtat.Echec -> {
                Spacer(Modifier.height(8.dp))
                Text(text = export.message, color = RougeExport, fontSize = 11.sp)
            }
            else -> Unit
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = "Même moteur que le menu Export : scène rendue image par " +
                "image en1080×1920 vertical, puis encodée.",
            color = Sourdine,
            fontSize = 10.sp,
            lineHeight = 14.sp,
        )

        if (retour.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = retour,
                color = Sourdine,
                fontSize = 11.sp,
                lineHeight = 15.sp,
                modifier = Modifier.testTag("retour-projet"),
            )
        }
    }
}

/**
 * Grande zone de saisie du texte de la scène : multiligne, sans limite de
 * hauteur fixe (elle grandit avec le texte), texte d'exemple en grisé tant
 * qu'elle est vide, et le collage du presse-papiers est celui de
 * [BasicTextField] — natif sur les trois plateformes.
 */
@Composable
private fun ZoneTexteScene(valeur: String, onValeur: (String) -> Unit) {
    BasicTextField(
        value = valeur,
        onValueChange = onValeur,
        textStyle = TextStyle(color = Texte, fontSize = 12.sp, lineHeight = 17.sp),
        cursorBrush = SolidColor(Violet),
        decorationBox = { champ ->
            Box {
                if (valeur.isEmpty()) {
                    Text(
                        text = EXEMPLE_TEXTE,
                        color = Sourdine.copy(alpha = 0.65f),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                    )
                }
                champ()
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 120.dp)
            .background(Carte, RoundedCornerShape(8.dp))
            .border(1.dp, Bord, RoundedCornerShape(8.dp))
            .padding(10.dp)
            .testTag("texte-scene"),
    )
}

/** Texte d'exemple grisé dans la zone de la scène, tant qu'elle est vide. */
private const val EXEMPLE_TEXTE =
    "Exemple : Bonjour ! Aujourd'hui, nous allons découvrir les personnages…"

// ----------------------------------------------------------------- Actions

/**
 * Bouton Lire / Arrêter : grand bouton à icône de lecture. La décision
 * (piste importée, voix choisie, synthèse, bouche simulée) appartient à
 * [ContenuProjet] : ce bouton ne fait que l'appeler, inactif pendant une
 * synthèse — on ne lance jamais deux synthèses en parallèle.
 */
@Composable
private fun RowScope.BoutonLire(
    actif: Boolean,
    enLecture: Boolean,
    onClic: () -> Unit,
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (enLecture) Carte else Texte,
                RoundedCornerShape(10.dp),
            )
            .then(
                if (enLecture) {
                    Modifier.border(1.dp, RougeExport, RoundedCornerShape(10.dp))
                } else {
                    Modifier
                },
            )
            .alpha(if (actif) 1f else 0.55f)
            .clickable(enabled = actif, onClick = onClic)
            .padding(vertical = 11.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (enLecture) {
                IcArret(couleur = RougeExport)
            } else {
                IcLecture(couleur = Fond)
            }
            Text(
                text = if (enLecture) "Arrêter" else "Lire",
                color = if (enLecture) Texte else Fond,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

/** Bouton Enregistrer : grand bouton violet à icône de caméra. */
@Composable
private fun RowScope.BoutonEnregistrer(onClic: () -> Unit, actif: Boolean) {
    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (actif) Violet else Violet.copy(alpha = 0.45f),
                RoundedCornerShape(10.dp),
            )
            .clickable(enabled = actif, onClick = onClic)
            .padding(vertical = 11.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IcCamera(couleur = Fond)
            Text(
                text = "Enregistrer",
                color = Fond,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

/**
 * Barre de progression de la lecture : temps écoulé sur la durée du WAV,
 * mise à jour en temps réel pendant que [EtatAudio.enLecture] est vrai.
 */
@Composable
private fun ProgressionLecture(audio: EtatAudio) {
    var position by remember { mutableStateOf(0L) }
    LaunchedEffect(audio) {
        while (audio.enLecture) {
            position = audio.positionMs()
            delay(120)
        }
        position = 0L
    }
    val duree = audio.dureeMs
    val avance = if (duree > 0) {
        (position.toFloat() / duree.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("progression-lecture"),
    ) {
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(texteTemps(position), color = Texte, fontSize = 10.sp)
            Spacer(Modifier.weight(1f))
            Text(texteTemps(duree), color = Sourdine, fontSize = 10.sp)
        }
        Spacer(Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(Bord, RoundedCornerShape(3.dp)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(avance)
                    .background(Violet, RoundedCornerShape(3.dp)),
            )
        }
    }
}

/** «0:04 » — temps en minutes:secondes. */
private fun texteTemps(ms: Long): String {
    val s = ms / 1000
    val reste = (s % 60).toString().padStart(2, '0')
    return "${s / 60}:$reste"
}

// ----------------------------------------------------------------- Icônes

/** Triangle de lecture, dessiné au trait comme les pictogrammes du menu. */
@Composable
private fun IcLecture(couleur: Color, taille: Dp = 13.dp) {
    Canvas(Modifier.size(taille)) {
        val path = Path().apply {
            moveTo(0f, 0f)
            lineTo(size.width, size.height / 2f)
            lineTo(0f, size.height)
            close()
        }
        drawPath(path, couleur, style = Fill)
    }
}

/** Carré d'arrêt. */
@Composable
private fun IcArret(couleur: Color, taille: Dp = 12.dp) {
    Canvas(Modifier.size(taille)) {
        val m = size.width * 0.16f
        drawRoundRect(
            color = couleur,
            topLeft = Offset(m, m),
            size = Size(size.width - 2 * m, size.height - 2 * m),
            cornerRadius = CornerRadius(2f, 2f),
        )
    }
}

/** Caméra d'enregistrement : corps arrondi, viseur, bosse. */
@Composable
private fun IcCamera(couleur: Color, taille: Dp = 15.dp) {
    Canvas(Modifier.size(taille)) {
        val w = size.width
        val h = size.height
        val trait = Stroke(width = w * 0.13f)
        drawRoundRect(
            color = couleur,
            topLeft = Offset(0f, h * 0.30f),
            size = Size(w, h * 0.70f),
            cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
            style = trait,
        )
        drawRect(
            color = couleur,
            topLeft = Offset(w * 0.26f, h * 0.16f),
            size = Size(w * 0.30f, h * 0.16f),
            style = trait,
        )
        drawCircle(
            color = couleur,
            radius = w * 0.20f,
            center = Offset(w / 2f, h * 0.65f),
            style = trait,
        )
    }
}

// ----------------------------------------------------------------- Briques

/**
 * Carte arrondie du menu Projet : titre en petites capitales puis le
 * contenu, sur le fond `Carte` de l'application.
 */
@Composable
private fun Encart(titre: String, contenu: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Carte, RoundedCornerShape(14.dp))
            .border(1.dp, Bord, RoundedCornerShape(14.dp))
            .padding(12.dp),
    ) {
        Text(
            text = titre.uppercase(),
            color = Sourdine,
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(8.dp))
        contenu()
    }
}

/** Petit bouton de seconde ligne (Coller, Effacer). */
@Composable
private fun BoutonMini(texte: String, onClic: () -> Unit) {
    Box(
        modifier = Modifier
            .background(Carte, RoundedCornerShape(8.dp))
            .border(1.dp, Bord, RoundedCornerShape(8.dp))
            .clickable(onClick = onClic)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Text(texte, color = Texte, fontSize = 11.sp)
    }
}

// -------------------------------------------------------------- Réglages

@Composable
fun ContenuReglages() {
    var langue by remember { mutableStateOf("Français") }

    TitreBloc("Langue")
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (code in listOf("Français", "English")) {
            BoutonChoix(
                texte = code,
                choisi = code == langue,
                onClic = { langue = code },
            )
        }
    }

    Spacer(Modifier.height(18.dp))
    TitreBloc("À propos")
    Text(
        text = "Lectura Studio — montage vidéo hors ligne pour vidéos éducatives.",
        color = Texte,
        fontSize = 12.sp,
        lineHeight = 17.sp,
    )
    Spacer(Modifier.height(6.dp))
    Text(
        text = "Aucun réseau, aucune collecte. Tout reste sur la machine.",
        color = Sourdine,
        fontSize = 11.sp,
        lineHeight = 16.sp,
    )

    Spacer(Modifier.height(18.dp))
    TitreBloc("Version")
    LigneInfo("Application", VERSION)
    LigneInfo("Identifiant Android", "io.github.initdv.lectura")
    // Ces deux nombres ne sont pas encore lus depuis la configuration Gradle :
    // ils sont recopiés ici. À brancher sur la vraie source à la phase B.
    LigneInfo("Cible Android", "Android 10 minimum, cible la plus récente")
    LigneInfo("Bureau", "Linux et Windows, même interface")
}

// ------------------------------------------------------------------ Aide

@Composable
fun ContenuAide() {
    TitreBloc("Se repérer")
    Text(
        text = "La colonne de gauche ouvre un menu. La scène au centre montre " +
            "toujours l'aperçu du projet, quel que soit le menu ouvert.",
        color = Sourdine,
        fontSize = 11.sp,
        lineHeight = 16.sp,
    )

    Spacer(Modifier.height(14.dp))
    TitreBloc("Menus")
    val descriptions = listOf(
        "Projet" to "Texte de la scène, Lire et Enregistrer.",
        "Personnages" to "Qui parle et apparaît à l'écran.",
        "Décors" to "Le fond derrière le personnage.",
        "Texte" to "Style et taille des sous-titres.",
        "Caméra" to "Cadrage et zoom sur la scène.",
        "Son" to "Volumes et musique.",
        "Chrono" to "Ordre et durée des scènes.",
        "Voix" to "Choix de la voix, téléchargement, synthèse hors ligne.",
        "Export" to "Rendu vidéo vertical 1080×1920.",
        "Réglages" to "Langue, à propos, version.",
        "Aide" to "Cette page.",
    )
    for ((titre, texte) in descriptions) {
        Spacer(Modifier.height(7.dp))
        Row {
            Text(
                text = titre,
                color = Texte,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.width(96.dp),
            )
            Text(texte, color = Sourdine, fontSize = 11.sp, lineHeight = 15.sp)
        }
    }

    Spacer(Modifier.height(16.dp))
    TitreBloc("Raccourcis")
    LigneInfo("F11", "Plein écran de la fenêtre (bureau)")
    LigneInfo("Glissement de bord", "Fait revenir les barres système (Android)")
}

// ------------------------------------------------------------- briques

@Composable
private fun TitreBloc(texte: String) {
    Text(
        text = texte.uppercase(),
        color = Sourdine,
        fontSize = 9.sp,
        fontWeight = FontWeight.SemiBold,
    )
    Spacer(Modifier.height(6.dp))
}

@Composable
private fun BoutonChoix(texte: String, choisi: Boolean, onClic: () -> Unit) {
    Box(
        modifier = Modifier
            .background(
                if (choisi) Violet.copy(alpha = 0.18f) else Carte,
                RoundedCornerShape(8.dp),
            )
            .border(
                1.dp,
                if (choisi) Violet else Bord,
                RoundedCornerShape(8.dp),
            )
            .clickable(onClick = onClic)
            .padding(horizontal = 10.dp, vertical = 7.dp),
    ) {
        Text(texte, color = if (choisi) Violet else Texte, fontSize = 11.sp)
    }
}

@Composable
private fun LigneInfo(cle: String, valeur: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(cle, color = Sourdine, fontSize = 11.sp, modifier = Modifier.width(112.dp))
        Text(valeur, color = Texte, fontSize = 11.sp, lineHeight = 15.sp)
    }
}
