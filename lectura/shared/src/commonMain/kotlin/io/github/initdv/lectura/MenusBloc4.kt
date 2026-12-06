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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.absoluteValue

/**
 * Contenus des quatre menus du bloc 4.
 *
 * Aucun moteur d'encodage ici. Texte et Caméra agissent pour de vrai sur
 * l'aperçu — c'est la seule façon de juger un style de sous-titre ou un
 * cadrage. Son importe un WAV et le joue (bouche synchronisée) ; les
 * volumes et la musique restent mémorisés sans être lus. Chrono n'est
 * qu'un modèle.
 *
 * Aucune boîte de dialogue système : tout se règle dans le panneau de droite,
 * y compris la saisie des durées et des nouveaux titres.
 */

// ------------------------------------------------------------ Texte

@Composable
fun ContenuTexte(
    etat: SousTitre,
    onChange: (SousTitre) -> Unit,
    texteScene: String,
    onTexteScene: (String) -> Unit,
) {
    TitreBloc4("Texte de la scène")
    var saisie by remember(texteScene) { mutableStateOf(texteScene) }
    BasicTextField(
        value = saisie,
        onValueChange = {
            saisie = it
            onTexteScene(it)
        },
        textStyle = androidx.compose.ui.text.TextStyle(
            color = Texte,
            fontSize = 12.sp,
            lineHeight = 16.sp,
        ),
        cursorBrush = SolidColor(Violet),
        modifier = Modifier
            .fillMaxWidth()
            .background(Carte, RoundedCornerShape(8.dp))
            .border(1.dp, Bord, RoundedCornerShape(8.dp))
            .padding(8.dp),
    )
    Spacer(Modifier.height(4.dp))
    Text(
        text = "Les gestes du personnage suivent ce texte.",
        color = Sourdine,
        fontSize = 10.sp,
    )

    Spacer(Modifier.height(16.dp))
    TitreBloc4("Style")
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (style in StyleTexte.entries) {
            Bouton4(
                texte = style.libelle,
                choisi = style == etat.style,
                onClic = { onChange(etat.copy(style = style)) },
            )
        }
    }

    Spacer(Modifier.height(16.dp))
    TitreBloc4("Taille  ·  ${etat.taille.toInt()} pt")
    Commandes4(
        onMoins = {
            onChange(etat.copy(taille = (etat.taille - 2f).coerceAtLeast(SousTitre.TAILLE_MIN)))
        },
        onPlus = {
            onChange(etat.copy(taille = (etat.taille + 2f).coerceAtMost(SousTitre.TAILLE_MAX)))
        },
    )

    Spacer(Modifier.height(16.dp))
    TitreBloc4("Couleur")
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        for (couleur in CouleurTexte.entries) {
            val actif = couleur == etat.couleur
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .background(couleurArgbs(couleur.argb), RoundedCornerShape(8.dp))
                    .border(
                        if (actif) 2.dp else 1.dp,
                        if (actif) Violet else Bord,
                        RoundedCornerShape(8.dp),
                    )
                    .clickable { onChange(etat.copy(couleur = couleur)) },
            )
        }
    }
    Spacer(Modifier.height(5.dp))
    Text(etat.couleur.libelle, color = Sourdine, fontSize = 10.sp)

    Spacer(Modifier.height(18.dp))
    Text(
        text = "Le sous-titre change en direct sur l'aperçu, au centre. " +
            "Le texte lui-même appartiendra à chaque scène du chrono.",
        color = Sourdine,
        fontSize = 10.sp,
        lineHeight = 14.sp,
    )
}

/** Petit raccourci pour ne pas importer Color dans ce fichier. */
private fun couleurArgbs(argb: Int) = androidx.compose.ui.graphics.Color(argb)

// ------------------------------------------------------------ Caméra

@Composable
fun ContenuCamera(etat: EtatScene, onChange: (EtatScene) -> Unit) {
    TitreBloc4("Zoom  ·  ×" + arrondi1(etat.camera.zoom))
    Commandes4(
        onMoins = {
            onChange(etat.copy(camera = etat.camera.copy(zoom = (etat.camera.zoom - 0.2f).coerceAtLeast(Camera.ZOOM_MIN))))
        },
        onPlus = {
            onChange(etat.copy(camera = etat.camera.copy(zoom = (etat.camera.zoom + 0.2f).coerceAtMost(Camera.ZOOM_MAX))))
        },
    )

    Spacer(Modifier.height(16.dp))
    TitreBloc4("Cadrage horizontal  ·  ${arrondi2(etat.camera.cadrageHorizontal)}")
    // Limite selon le zoom : à ×z, le décalage maximal est (z − 1) / (2z).
    // À ×1,0, la limite est 0. À ×2,2, elle est (1,2 / 4,4) ≈ 0,27.
    val limiteH = ((etat.camera.zoom - 1f) / (2f * etat.camera.zoom)).coerceAtLeast(0f)
    Commandes4(
        onMoins = {
            val nouveau = (etat.camera.cadrageHorizontal - 0.05f).coerceIn(-limiteH, limiteH)
            onChange(etat.copy(camera = etat.camera.copy(cadrageHorizontal = nouveau)))
        },
        onPlus = {
            val nouveau = (etat.camera.cadrageHorizontal + 0.05f).coerceIn(-limiteH, limiteH)
            onChange(etat.copy(camera = etat.camera.copy(cadrageHorizontal = nouveau)))
        },
    )

    Spacer(Modifier.height(16.dp))
    TitreBloc4("Cadrage vertical  ·  ${arrondi2(etat.camera.cadrageVertical)}")
    val limiteV = ((etat.camera.zoom - 1f) / (2f * etat.camera.zoom)).coerceAtLeast(0f)
    Commandes4(
        onMoins = {
            val nouveau = (etat.camera.cadrageVertical - 0.05f).coerceIn(-limiteV, limiteV)
            onChange(etat.copy(camera = etat.camera.copy(cadrageVertical = nouveau)))
        },
        onPlus = {
            val nouveau = (etat.camera.cadrageVertical + 0.05f).coerceIn(-limiteV, limiteV)
            onChange(etat.copy(camera = etat.camera.copy(cadrageVertical = nouveau)))
        },
    )

    Spacer(Modifier.height(14.dp))
    RangeeActions4(
        listOf("Réinitialiser le cadrage" to { onChange(etat.copy(camera = Camera())) }),
    )

    Spacer(Modifier.height(18.dp))
    Text(
        text = "Le cadrage et le zoom s'appliquent à l'aperçu seulement. " +
            "Aucune image n'est rendue.",
        color = Sourdine,
        fontSize = 10.sp,
        lineHeight = 14.sp,
    )
}

// ---------------------------------------------------------------- Son

@Composable
fun ContenuSon(etat: Son, onChange: (Son) -> Unit, audio: EtatAudio) {
    TitreBloc4("Bouche synchronisée")
    Spacer(Modifier.height(6.dp))
    if (audio.erreur != null) {
        Text(
            text = audio.erreur ?: "",
            color = androidx.compose.ui.graphics.Color(0xFFFF8A80),
            fontSize = 11.sp,
            lineHeight = 15.sp,
        )
        Spacer(Modifier.height(6.dp))
    }
    Bouton4(
        texte = audio.nom ?: "Importer un audio (WAV)…",
        choisi = audio.charge,
        onClic = {
            ImportAudio.rappel = { nom, donnees -> audio.charger(nom, donnees) }
            ImportAudio.ouvrir()
        },
    )
    if (audio.charge) {
        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Bouton4(
                texte = if (audio.enLecture) "Pause" else "Lecture",
                choisi = audio.enLecture,
                onClic = { audio.basculerLecture() },
            )
            // Barre de niveau : le même signal que la bouche du dessin.
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(6.dp)
                    .background(Carte, RoundedCornerShape(3.dp)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(audio.niveau.coerceIn(0f, 1f))
                        .height(6.dp)
                        .background(Violet, RoundedCornerShape(3.dp)),
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Durée : ${formaterDuree((audio.dureeMs / 1000L).toInt())}",
            color = Sourdine,
            fontSize = 10.sp,
        )
    }

    Spacer(Modifier.height(16.dp))
    TitreBloc4("Voix  ·  ${etat.volumeVoix} %")
    Commandes4(
        onMoins = { onChange(etat.copy(volumeVoix = (etat.volumeVoix - 5).coerceIn(0, 100))) },
        onPlus = { onChange(etat.copy(volumeVoix = (etat.volumeVoix + 5).coerceIn(0, 100))) },
    )

    Spacer(Modifier.height(14.dp))
    TitreBloc4("Musique  ·  ${etat.volumeMusique} %")
    Commandes4(
        onMoins = { onChange(etat.copy(volumeMusique = (etat.volumeMusique - 5).coerceIn(0, 100))) },
        onPlus = { onChange(etat.copy(volumeMusique = (etat.volumeMusique + 5).coerceIn(0, 100))) },
    )

    Spacer(Modifier.height(14.dp))
    TitreBloc4("Effets  ·  ${etat.volumeEffets} %")
    Commandes4(
        onMoins = { onChange(etat.copy(volumeEffets = (etat.volumeEffets - 5).coerceIn(0, 100))) },
        onPlus = { onChange(etat.copy(volumeEffets = (etat.volumeEffets + 5).coerceIn(0, 100))) },
    )

    Spacer(Modifier.height(16.dp))
    TitreBloc4("Piste de musique")
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        for (piste in PisteMusique.entries) {
            val actif = piste == etat.musique
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (actif) Violet.copy(alpha = 0.16f) else Carte,
                        RoundedCornerShape(8.dp),
                    )
                    .border(1.dp, if (actif) Violet else Bord, RoundedCornerShape(8.dp))
                    .clickable { onChange(etat.copy(musique = piste)) }
                    .padding(horizontal = 10.dp, vertical = 8.dp),
            ) {
                Text(
                    text = piste.libelle,
                    color = if (actif) Violet else Texte,
                    fontSize = 11.sp,
                )
            }
        }
    }

    Spacer(Modifier.height(16.dp))
    Text(
        text = "Volumes et piste de musique : réglages mémorisés, rien " +
            "n'est encore lu. La bouche, elle, suit l'audio importé " +
            "(WAV) — aucun fichier n'est embarqué dans l'application.",
        color = Sourdine,
        fontSize = 10.sp,
        lineHeight = 14.sp,
    )
}

// -------------------------------------------------------------- Chrono

@Composable
fun ContenuChrono(
    scenes: List<SceneChrono>,
    onScenes: (List<SceneChrono>) -> Unit,
) {
    var nouveauTitre by remember { mutableStateOf("") }

    TitreBloc4("Scènes")
    Text(
        text = "${scenes.size} scène${if (scenes.size > 1) "s" else ""} · " +
            "total ${formaterDuree(scenes.sumOf { it.duree })}",
        color = Sourdine,
        fontSize = 10.sp,
    )
    Spacer(Modifier.height(8.dp))

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        for ((index, scene) in scenes.withIndex()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Carte, RoundedCornerShape(8.dp))
                    .border(1.dp, Bord, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${index + 1}.",
                    color = Sourdine,
                    fontSize = 10.sp,
                    modifier = Modifier.width(18.dp),
                )
                Column(Modifier.weight(1f)) {
                    Text(scene.titre, color = Texte, fontSize = 11.sp)
                    Text(formaterDuree(scene.duree), color = Sourdine, fontSize = 10.sp)
                }
                // durée : moins / plus
                MiniBouton("−") {
                    onScenes(
                        scenes.map {
                            if (it.id == scene.id) {
                                it.copy(duree = (it.duree - 1).coerceAtLeast(SceneChrono.DUREE_MIN))
                            } else it
                        },
                    )
                }
                MiniBouton("+") {
                    onScenes(
                        scenes.map {
                            if (it.id == scene.id) {
                                it.copy(duree = (it.duree + 1).coerceAtMost(SceneChrono.DUREE_MAX))
                            } else it
                        },
                    )
                }
                MiniBouton("✕") {
                    // On supprime par identifiant, pas par position : deux
                    // scènes peuvent porter le même titre.
                    onScenes(scenes.filterNot { it.id == scene.id })
                }
            }
        }
    }

    Spacer(Modifier.height(14.dp))
    TitreBloc4("Ajouter une scène")
    BasicTextField(
        value = nouveauTitre,
        onValueChange = { nouveauTitre = it },
        singleLine = true,
        textStyle = TextStyle(color = Texte, fontSize = 11.sp),
        cursorBrush = SolidColor(Violet),
        modifier = Modifier
            .fillMaxWidth()
            .background(Carte, RoundedCornerShape(8.dp))
            .border(1.dp, Bord, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
    )
    Spacer(Modifier.height(6.dp))
    RangeeActions4(
        listOf(
            "Ajouter" to {
                val titre = nouveauTitre.trim().ifEmpty { "Nouvelle scène" }
                // L'identifiant est le plus grand existant + 1 : il reste
                // unique même après des suppressions.
                val id = (scenes.maxOfOrNull { it.id } ?: 0) + 1
                onScenes(scenes + SceneChrono(id, titre, 10))
                nouveauTitre = ""
            },
        ),
    )

    Spacer(Modifier.height(16.dp))
    Text(
        text = "Ajout et suppression fonctionnent, mais rien n'est monté : " +
            "les durées ne sont lues par aucun moteur.",
        color = Sourdine,
        fontSize = 10.sp,
        lineHeight = 14.sp,
    )
}

/** Arrondi a une ou deux decimales, sans String.format. */
private fun arrondi1(v: Float): String {
    val dixiemes = (v * 10f + 0.5f).toInt()
    return "${dixiemes / 10},${dixiemes % 10}"
}
private fun arrondi2(v: Float): String {
    val centiemes = (v * 100f + 0.5f).toInt()
    val signe = if (centiemes < 0) "-" else ""
    val abs = centiemes.absoluteValue
    return "$signe${abs / 100},${(abs % 100).toString().padStart(2, '0')}"
}

/** 12 s, 1 min 05 s… Simple et lisible. */
private fun formaterDuree(secondes: Int): String {
    return if (secondes < 60) "${secondes} s"
    else "${secondes / 60} min ${(secondes % 60).toString().padStart(2, '0')} s"
}

// ------------------------------------------------------------- briques

@Composable
private fun TitreBloc4(texte: String) {
    Text(
        text = texte.uppercase(),
        color = Sourdine,
        fontSize = 9.sp,
        fontWeight = FontWeight.SemiBold,
    )
    Spacer(Modifier.height(6.dp))
}

/** Paire moins / plus. Le réglage se fait par pas fixes, sans curseur à viser. */
@Composable
private fun Commandes4(onMoins: () -> Unit, onPlus: () -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Bouton4(texte = "−", choisi = false, onClic = onMoins)
        Bouton4(texte = "+", choisi = false, onClic = onPlus)
    }
}

@Composable
private fun MiniBouton(texte: String, onClic: () -> Unit) {
    Box(
        modifier = Modifier
            .size(22.dp)
            .background(Panneau, RoundedCornerShape(6.dp))
            .border(1.dp, Bord, RoundedCornerShape(6.dp))
            .clickable(onClick = onClic),
        contentAlignment = Alignment.Center,
    ) {
        Text(texte, color = Texte, fontSize = 10.sp)
    }
    Spacer(Modifier.width(3.dp))
}

@Composable
private fun RangeeActions4(actions: List<Pair<String, () -> Unit>>) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for ((libelle, action) in actions) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Carte, RoundedCornerShape(8.dp))
                    .border(1.dp, Bord, RoundedCornerShape(8.dp))
                    .clickable(onClick = action)
                    .padding(horizontal = 12.dp, vertical = 9.dp),
            ) {
                Text(libelle, color = Texte, fontSize = 11.sp)
            }
        }
    }
}

@Composable
private fun Bouton4(texte: String, choisi: Boolean, onClic: () -> Unit) {
    Box(
        modifier = Modifier
            .background(
                if (choisi) Violet.copy(alpha = 0.18f) else Carte,
                RoundedCornerShape(8.dp),
            )
            .border(1.dp, if (choisi) Violet else Bord, RoundedCornerShape(8.dp))
            .clickable(onClick = onClic)
            .padding(horizontal = 10.dp, vertical = 7.dp),
    ) {
        Text(texte, color = if (choisi) Violet else Texte, fontSize = 11.sp)
    }
}
