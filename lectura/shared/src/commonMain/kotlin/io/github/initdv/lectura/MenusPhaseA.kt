package io.github.initdv.lectura

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
 * Menu Projet : nom, texte de la scène, lecture de l'aperçu, export vidéo
 * et actions de base.
 *
 * Le texte est [texteScene] lui-même, sans état local — la même donnée que
 * le menu Texte, dans les deux sens. La lecture pilote l'[EtatAudio] de
 * l'atelier (gestes, bouche, piste importée) et l'export réutilise
 * l'[ExportEtat] et le moteur du menu Export, à l'identique.
 */
@Composable
fun ContenuProjet(
    texteScene: String,
    onTexteScene: (String) -> Unit,
    audio: EtatAudio,
    export: ExportEtat,
    onDemarrerExport: () -> Unit,
) {
    var nom by remember { mutableStateOf("Nouveau projet") }
    var retour by remember { mutableStateOf("") }

    TitreBloc("Nom du projet")
    ChampTexte(valeur = nom, onValeur = { nom = it })

    Spacer(Modifier.height(18.dp))
    TitreBloc("Texte de la scène")
    ZoneTexteScene(valeur = texteScene, onValeur = onTexteScene)
    Spacer(Modifier.height(5.dp))
    Text(
        text = "La même donnée que le menu Texte : ce qui est écrit ici " +
            "apparaît là-bas, et l'inverse. Le collage du presse-papiers " +
            "est pris en compte.",
        color = Sourdine,
        fontSize = 10.sp,
        lineHeight = 14.sp,
    )

    Spacer(Modifier.height(18.dp))
    TitreBloc("Lecture")
    RangeeActions(
        listOf(
            (if (audio.enLecture) "Arrêter" else "Lire") to {
                if (audio.charge || audio.enLecture) {
                    audio.basculerLecture()
                    retour = if (audio.enLecture) {
                        "Lecture en cours : gestes, bouche et audio synchronisés."
                    } else {
                        "Lecture arrêtée."
                    }
                } else {
                    retour = "Aucun audio importé — importez un WAV dans le " +
                        "menu Son : la bouche et la durée le suivent."
                }
            },
        ),
    )

    Spacer(Modifier.height(18.dp))
    TitreBloc("Export vidéo")
    when {
        export is ExportEtat.EnCours -> Text(
            text = "Export en cours… ${(export.progression * 100).toInt()} %",
            color = Violet,
            fontSize = 12.sp,
        )
        else -> BoutonLarge(texte = "Enregistrer", onClic = onDemarrerExport)
    }
    when (val e = export) {
        is ExportEtat.Termine -> {
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Vidéo enregistrée : ${e.fichier}",
                color = VertExport,
                fontSize = 11.sp,
                lineHeight = 15.sp,
            )
        }
        is ExportEtat.Echec -> {
            Spacer(Modifier.height(6.dp))
            Text(text = e.message, color = RougeExport, fontSize = 11.sp)
        }
        else -> Unit
    }
    Spacer(Modifier.height(5.dp))
    Text(
        text = "Même moteur que le menu Export : scène rendue image par " +
            "image en1080×1920 vertical, puis encodée.",
        color = Sourdine,
        fontSize = 10.sp,
        lineHeight = 14.sp,
    )

    Spacer(Modifier.height(18.dp))
    TitreBloc("Actions")

    RangeeActions(
        listOf(
            "Nouveau" to { retour = "Projet vide préparé en mémoire." },
            "Ouvrir" to { retour = "L'ouverture d'un fichier viendra avec le moteur." },
            "Sauvegarder le projet" to { retour = "L'enregistrement sur disque viendra avec le moteur." },
        ),
    )

    if (retour.isNotEmpty()) {
        Spacer(Modifier.height(12.dp))
        Text(retour, color = Sourdine, fontSize = 11.sp, lineHeight = 15.sp)
    }

    Spacer(Modifier.height(18.dp))
    TitreBloc("État")
    Text(
        text = "Ce projet n'existe qu'en mémoire. Rien n'a encore été écrit sur le disque.",
        color = Sourdine,
        fontSize = 11.sp,
        lineHeight = 16.sp,
    )
}

/**
 * Grande zone de saisie du texte de la scène : multiligne, sans limite de
 * hauteur fixe (elle grandit avec le texte), et le collage du presse-papiers
 * est celui de [BasicTextField] — natif sur les trois plateformes.
 */
@Composable
private fun ZoneTexteScene(valeur: String, onValeur: (String) -> Unit) {
    BasicTextField(
        value = valeur,
        onValueChange = onValeur,
        textStyle = TextStyle(color = Texte, fontSize = 12.sp, lineHeight = 17.sp),
        cursorBrush = SolidColor(Violet),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 150.dp)
            .background(Carte, RoundedCornerShape(8.dp))
            .border(1.dp, Bord, RoundedCornerShape(8.dp))
            .padding(10.dp)
            .testTag("texte-scene"),
    )
}

/** Bouton large pleine largeur (action principale d'un bloc). */
@Composable
private fun BoutonLarge(texte: String, onClic: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Violet, RoundedCornerShape(8.dp))
            .clickable(onClick = onClic)
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(texte, color = Fond, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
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
        "Projet" to "Nom du projet et actions de base.",
        "Personnages" to "Qui parle et apparaît à l'écran.",
        "Décors" to "Le fond derrière le personnage.",
        "Texte" to "Style et taille des sous-titres.",
        "Caméra" to "Cadrage et zoom sur la scène.",
        "Son" to "Volumes et musique.",
        "Chrono" to "Ordre et durée des scènes.",
        "Voix" to "Synthèse vocale. Pas encore branché.",
        "Export" to "Rendu vidéo. Pas encore branché.",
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

/**
 * Champ de saisie intégré. BasicTextField et non un composant Material :
 * on garde la main sur le fond, le contour et la couleur du curseur, pour
 * que le champ ressemble au reste de l'atelier et non à un formulaire.
 */
@Composable
private fun ChampTexte(valeur: String, onValeur: (String) -> Unit) {
    BasicTextField(
        value = valeur,
        onValueChange = onValeur,
        singleLine = true,
        textStyle = TextStyle(color = Texte, fontSize = 12.sp),
        cursorBrush = SolidColor(Violet),
        modifier = Modifier
            .fillMaxWidth()
            .background(Carte, RoundedCornerShape(8.dp))
            .border(1.dp, Bord, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 9.dp),
    )
}

@Composable
private fun RangeeActions(actions: List<Pair<String, () -> Unit>>) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for ((libelle, action) in actions) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Carte, RoundedCornerShape(8.dp))
                    .border(1.dp, Bord, RoundedCornerShape(8.dp))
                    .clickable(onClick = action)
                    .padding(horizontal = 12.dp, vertical = 10.dp),
            ) {
                Text(libelle, color = Texte, fontSize = 12.sp)
            }
        }
    }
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
