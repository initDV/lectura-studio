package io.github.initdv.lectura

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext

/**
 * Export vidéo (étape3) : bouton dans le menu Export, puis un overlay
 * qui rejoue la scène frame par frame dans un layer de1080×1920 et
 * pousse les images à l'encodeur de la plateforme (choix D7).
 */

internal val RougeExport = Color(0xFFFF8A80)
internal val VertExport = Color(0xFF8CFFB0)

// ------------------------------------------------------------ contenu du menu

@Composable
fun ContenuExport(
    etat: EtatScene,
    audio: EtatAudio,
    export: ExportEtat,
    onDemarrer: () -> Unit,
) {
    val capacites = encodeurDeLaPlateforme().capacites
    val duree = dureeScene(etat.texteScene, audio.dureeMs)

    TitreBloc4("Format")
    Text(
        text = "MP4 · ${FormatExport.LARGEUR}×${FormatExport.HAUTEUR} · " +
            "${FormatExport.IMAGES_PAR_SECONDE} i/s · cadre TikTok",
        color = Texte,
        fontSize = 12.sp,
    )
    Spacer(Modifier.height(6.dp))
    Text(
        text = "Durée : ${duree /1000} s" +
            if (audio.charge) " (audio importé)" else " (estimation du texte)",
        color = Sourdine,
        fontSize = 11.sp,
    )
    Spacer(Modifier.height(6.dp))
    Text(
        text = "Codecs : " + (capacites.codecs.joinToString().ifBlank { "aucun" }),
        color = Sourdine,
        fontSize = 11.sp,
    )

    Spacer(Modifier.height(14.dp))
    when {
        !capacites.disponible -> Text(
            text = capacites.raison ?: "Export indisponible.",
            color = RougeExport,
            fontSize = 12.sp,
        )
        export is ExportEtat.EnCours -> Text(
            text = "Export en cours… ${(export.progression *100).toInt()} %",
            color = Violet,
            fontSize = 12.sp,
        )
        else -> BoutonExport(
            texte = "Exporter la vidéo",
            onClic = onDemarrer,
        )
    }

    when (val e = export) {
        is ExportEtat.Termine -> {
            Spacer(Modifier.height(10.dp))
            Text(text = "Exporté : ${e.fichier}", color = VertExport, fontSize = 11.sp)
        }
        is ExportEtat.Echec -> {
            Spacer(Modifier.height(10.dp))
            Text(text = e.message, color = RougeExport, fontSize = 11.sp)
        }
        else -> Unit
    }

    Spacer(Modifier.height(14.dp))
    Text(
        text = "La scène est rendue hors écran, image par image, puis " +
            "encodée par le moteur de la plateforme. Rien n'est envoyé " +
            "sur le réseau.",
        color = Sourdine,
        fontSize = 10.sp,
        lineHeight = 15.sp,
    )
}

@Composable
private fun BoutonExport(texte: String, onClic: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Violet, RoundedCornerShape(8.dp))
            .clickable(onClick = onClic)
            .padding(vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = texte,
            color = Fond,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

// ------------------------------------------------------------------- overlay

/**
 * Overlay plein écran pendant l'export : la scène rejouée dans un layer
 * de la taille exacte de la sortie, avec barre de progression.
 *
 * [onTerminer] rapporte le résultat (fichier publié ou message d'erreur).
 */
@Composable
fun OverlayExport(
    etat: EtatScene,
    audio: EtatAudio,
    onProgression: (Float) -> Unit,
    onTerminer: (ExportEtat) -> Unit,
) {
    val layer = rememberGraphicsLayer()
    val densite = LocalDensity.current
    val scope = rememberCoroutineScope()
    var tCourant by remember { mutableStateOf(0L) }
    var progression by remember { mutableStateOf(0f) }
    // Marque de début pour le temps estimé : écoulé / progression → reste.
    var debut by remember { mutableStateOf<kotlin.time.TimeSource.Monotonic.ValueTimeMark?>(null) }

    // Taille cible en dp : px / density — en dp, la taille demandée
    // produit exactement le nombre de pixels voulu.
    val largeurDp: Dp = with(densite) { FormatExport.LARGEUR.dp / density }
    val hauteurDp: Dp = with(densite) { FormatExport.HAUTEUR.dp / density }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Fond)
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
            Box(
                modifier = Modifier
                    .size(largeurDp, hauteurDp)
                    .drawWithContent {
                        // Receiver explicite : dans le block de record,
                        // drawContent() ne se résout pas tout seul.
                        val contenu = this
                        layer.record { contenu.drawContent() }
                        drawLayer(layer)
                    },
            ) {
                Scene(
                    modifier = Modifier.fillMaxSize(),
                    etat = etat,
                    audio = audio,
                    tMsPilotee = tCourant,
                    niveauPilote = audio.niveauA(tCourant),
                )
            }
        }
    }

    // Bandeau de progression, par-dessus le rendu (deuxième enfant du
    // scope : il se superpose au Box précédent).
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Bottom,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        LinearProgressIndicator(
            progress = { progression },
            modifier = Modifier.fillMaxWidth().height(6.dp),
        )
        Spacer(Modifier.height(8.dp))
        // Temps estimé : écoulé / progression extrapolé sur le reste.
        val marque = debut
        val resteS = if (marque != null && progression > 0.02f) {
            val ecoule = marque.elapsedNow()
            val facteur = ((1f - progression) / progression).toDouble()
            (ecoule * facteur).inWholeSeconds
        } else {
            null
        }
        Text(
            text = "Rendu et encodage de la vidéo… ${(progression *100).toInt()} %" +
                (resteS?.let { " · reste ≈ $it s" } ?: ""),
            color = Texte,
            fontSize = 13.sp,
        )
    }

    LaunchedEffect(Unit) {
        debut = kotlin.time.TimeSource.Monotonic.markNow()
        val duree = dureeScene(etat.texteScene, audio.dureeMs)
        val ips = FormatExport.IMAGES_PAR_SECONDE
        val frames = nombreDeFrames(duree, ips)
        val destination = "${dossierExport()}/${nomFichierExport()}"
        val encodeur = encodeurDeLaPlateforme()

        val canal = Channel<Encodeur.Image>(capacity =4)
        // Séquence bloquante alimentée par le canal : l'encodeur vit
        // sur IO et consomme au rythme de l'encodage (backpressure).
        val images = generateSequence {
            runBlocking {
                canal.receiveCatching().getOrNull()
            }
        }
        val encodage = scope.async(Dispatchers.IO) {
            try {
                encodeur.encoder(
                    images = images,
                    reglages = Encodeur.Reglages(
                        largeur = FormatExport.LARGEUR,
                        hauteur = FormatExport.HAUTEUR,
                        imagesParSeconde = ips,
                    ),
                    destination = destination,
                )
            } finally {
                runCatching { canal.close() }
            }
        }

        try {
            for (i in 0 until frames) {
                tCourant = i *1000L / ips
                // Frame1 : composer + dessiner la scène à cet instant ;
                // frame2 : le layer contient l'image prête à capter.
                withFrameNanos { }
                withFrameNanos { }
                val bitmap = layer.toImageBitmap()
                val rgba = withContext(Dispatchers.Default) {
                    extraireRgba(bitmap)
                }
                val image = Encodeur.Image(
                    FormatExport.LARGEUR, FormatExport.HAUTEUR, rgba,
                )
                // Backpressure sans deadlock : si l'encodeur s'arrête en
                // chemin, await() lève son erreur au lieu de bloquer ici.
                while (!canal.trySend(image).isSuccess) {
                    if (encodage.isCompleted) {
                        encodage.await()
                        error("l'encodeur s'est arrêté prématurément")
                    }
                    if (canal.isClosedForSend) {
                        error("canal d'images fermé prématurément")
                    }
                    withFrameNanos { }
                }
                progression = (i +1).toFloat() / frames
                onProgression(progression)
            }
            runCatching { canal.close() }
            encodage.await()
            val fichier = publierExport(destination)
            onTerminer(ExportEtat.Termine(fichier))
        } catch (e: Exception) {
            encodage.cancel()
            runCatching { canal.close() }
            onTerminer(ExportEtat.Echec(e.message ?: "Échec de l'export."))
        }
    }
}
