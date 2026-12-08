package io.github.initdv.lectura

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Menu Voix : choix de la voix de lecture, téléchargement à la demande,
 * suppression. Branché sur l'ancien moteur via [VoixMoteur] — le catalogue
 * est lu sur disque, les modèles ne sont jamais embarqués dans l'APK.
 *
 * Aucun réseau au lancement : un téléchargement ne part que sur clic, avec
 * progression, taille exacte et SHA-256 vérifiés par le moteur avant
 * installation. Aucune boîte de dialogue : tout tient dans le panneau.
 */
@Composable
fun ContenuVoix(etat: EtatScene, onChange: (EtatScene) -> Unit) {
    val portee = rememberCoroutineScope()
    // null = catalogue en cours de lecture.
    var entrees by remember { mutableStateOf<List<VoixEntree>?>(null) }
    var erreur by remember { mutableStateOf<String?>(null) }
    // (id en cours de téléchargement, octets reçus / attendus)
    var telechargement by remember { mutableStateOf<Pair<String, Pair<Long, Long>>?>(null) }

    fun rafraichir() {
        portee.launch {
            val liste = withContext(Dispatchers.IO) { VoixMoteur.lister() }
            entrees = liste
        }
    }

    LaunchedEffect(Unit) { rafraichir() }

    // ------------------------------------------------------------- Moteur
    TitreBloc4("Moteur")
    if (VoixMoteur.supporte) {
        Text(
            text = "ONNX Runtime présent · synthèse hors ligne.",
            color = Texte,
            fontSize = 11.sp,
            lineHeight = 15.sp,
        )
    } else {
        Text(
            text = VoixMoteur.absence,
            color = Color(0xFFFF8A80),
            fontSize = 11.sp,
            lineHeight = 15.sp,
            modifier = Modifier.testTag("moteur-absent"),
        )
    }

    Spacer(Modifier.height(16.dp))
    TitreBloc4("Voix de lecture")

    val liste = entrees
    if (liste == null) {
        Text(text = "Lecture du catalogue…", color = Sourdine, fontSize = 11.sp)
    } else if (liste.isEmpty()) {
        Text(
            text = if (VoixMoteur.supporte) {
                "Catalogue de voix indisponible."
            } else {
                "Aucune voix tant que le moteur est absent."
            },
            color = Sourdine,
            fontSize = 11.sp,
            lineHeight = 15.sp,
        )
    } else {
        val choisie = liste.find { it.id == etat.voix }
        if (choisie != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Choisie : ${choisie.nom}",
                    color = Violet,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
                BoutonVoix(texte = "Retirer", choisi = false) {
                    onChange(etat.copy(voix = ""))
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        val enCours = telechargement?.first
        for (entree in liste) {
            CarteVoix(
                entree = entree,
                choisi = entree.id == etat.voix,
                telechargement = if (telechargement?.first == entree.id) {
                    telechargement?.second
                } else {
                    null
                },
                bloque = enCours != null,
                onChoisir = { onChange(etat.copy(voix = entree.id)) },
                onTelecharger = {
                    erreur = null
                    telechargement = entree.id to (0L to entree.taille)
                    portee.launch {
                        try {
                            VoixMoteur.telecharger(entree.id) { v, t ->
                                telechargement = entree.id to (v to t)
                            }
                        } catch (e: Throwable) {
                            erreur = "Téléchargement impossible : " +
                                (e.message ?: "erreur inconnue")
                        } finally {
                            telechargement = null
                            rafraichir()
                        }
                    }
                },
                onSupprimer = {
                    erreur = null
                    portee.launch {
                        try {
                            VoixMoteur.supprimer(entree.id)
                            if (etat.voix == entree.id) onChange(etat.copy(voix = ""))
                            rafraichir()
                        } catch (e: Throwable) {
                            erreur = "Suppression impossible : " +
                                (e.message ?: "erreur inconnue")
                        }
                    }
                },
            )
            Spacer(Modifier.height(8.dp))
        }
    }

    erreur?.let {
        Spacer(Modifier.height(6.dp))
        Text(
            text = it,
            color = Color(0xFFFF8A80),
            fontSize = 11.sp,
            lineHeight = 15.sp,
            modifier = Modifier.testTag("erreur-voix"),
        )
    }

    Spacer(Modifier.height(14.dp))
    Text(
        text = "Aucun modèle n'est embarqué : chaque voix se télécharge à la " +
            "demande (taille exacte et SHA-256 vérifiés avant installation), " +
            "puis « Lire » du menu Projet synthétise le texte avec elle.",
        color = Sourdine,
        fontSize = 10.sp,
        lineHeight = 14.sp,
    )
}

/** Une voix du catalogue : état, empreinte, actions. */
@Composable
private fun CarteVoix(
    entree: VoixEntree,
    choisi: Boolean,
    telechargement: Pair<Long, Long>?,
    bloque: Boolean,
    onChoisir: () -> Unit,
    onTelecharger: () -> Unit,
    onSupprimer: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(Carte, RoundedCornerShape(10.dp))
            .border(
                1.dp,
                if (choisi) Violet else Bord,
                RoundedCornerShape(10.dp),
            )
            .padding(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = entree.nom,
                color = if (choisi) Violet else Texte,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = when {
                    entree.installee -> "installée"
                    entree.partielle > 0L ->
                        "${tailleLisible(entree.partielle)} en cours"
                    else -> "à télécharger"
                },
                color = if (entree.installee) Violet else Sourdine,
                fontSize = 10.sp,
            )
        }
        Spacer(Modifier.height(3.dp))
        Text(
            text = "${entree.moteur} · ${tailleLisible(entree.taille)}" +
                if (entree.moteurPresent) "" else " · moteur absent",
            color = Sourdine,
            fontSize = 10.sp,
        )

        if (telechargement != null) {
            Spacer(Modifier.height(6.dp))
            val (recus, attendus) = telechargement
            val avance = if (attendus > 0) {
                (recus.toFloat() / attendus.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
            Text(
                text = "Téléchargement : ${tailleLisible(recus)} / " +
                    tailleLisible(attendus),
                color = Texte,
                fontSize = 10.sp,
            )
            Spacer(Modifier.height(3.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(Bord),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .fillMaxWidth(avance)
                        .background(Violet),
                )
            }
        } else if (!entree.installee) {
            Spacer(Modifier.height(7.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                BoutonVoix(
                    texte = "Télécharger",
                    choisi = false,
                    actif = entree.moteurPresent && !bloque,
                    onClic = onTelecharger,
                )
            }
        }

        Spacer(Modifier.height(7.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            BoutonVoix(
                texte = if (choisi) "Choisie" else "Utiliser",
                choisi = choisi,
                actif = entree.moteurPresent && (!choisi),
                onClic = onChoisir,
            )
            if (entree.installee) {
                BoutonVoix(texte = "Supprimer", choisi = false, onClic = onSupprimer)
            }
        }

        Spacer(Modifier.height(6.dp))
        Text(
            text = entree.attribution,
            color = Sourdine,
            fontSize = 9.sp,
            lineHeight = 12.sp,
        )
        Text(
            text = if (entree.empreinte.isNotEmpty()) {
                "SHA-256 : ${entree.empreinte.take(16)}…"
            } else {
                "SHA-256 vérifié au téléchargement (catalogue)"
            },
            color = Sourdine,
            fontSize = 9.sp,
            lineHeight = 12.sp,
        )
    }
}

/** Petit bouton de commande du menu Voix (le Bouton4 du bloc 4 est privé). */
@Composable
private fun BoutonVoix(
    texte: String,
    choisi: Boolean,
    actif: Boolean = true,
    onClic: () -> Unit,
) {
    Box(
        modifier = Modifier
            .background(
                if (choisi) Violet.copy(alpha = 0.18f) else Carte,
                RoundedCornerShape(8.dp),
            )
            .border(1.dp, if (choisi) Violet else Bord, RoundedCornerShape(8.dp))
            .clickable(enabled = actif, onClick = onClic)
            .padding(horizontal = 10.dp, vertical = 6.dp),
    ) {
        Text(
            text = texte,
            color = when {
                !actif -> Sourdine
                choisi -> Violet
                else -> Texte
            },
            fontSize = 11.sp,
        )
    }
}

/** Taille lisible à la française : « 184,6 Mo », « 512 Ko ». */
private fun tailleLisible(octets: Long): String {
    if (octets <= 0L) return "0 Mo"
    val megaoctets = octets / 1048576.0
    if (megaoctets < 1.0) return "${octets / 1024L} Ko"
    val entier = megaoctets.toLong()
    val dixiemes = ((megaoctets - entier) * 10).toLong()
    return "$entier,$dixiemes Mo"
}
