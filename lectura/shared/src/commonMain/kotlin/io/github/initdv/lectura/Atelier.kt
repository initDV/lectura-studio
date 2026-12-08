package io.github.initdv.lectura

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

// Jetons repris de l'atelier Tauri, qui reste la maquette de la disposition.
internal val Fond = Color(0xFF0E0B14)
internal val Panneau = Color(0xFF161221)
internal val Carte = Color(0xFF1F1A2B)
internal val Bord = Color(0xFF2E2739)
internal val Texte = Color(0xFFEDE9F5)
internal val Sourdine = Color(0xFF8B8398)
internal val Violet = Color(0xFFA76BFF)

/**
 * L'atelier.
 *
 * Disposition en paysage, identique sur les trois plateformes :
 *   [ icônes ]   [ scène ]   [ contenu du menu ]
 *
 * La colonne d'icônes ne porte que des symboles ; le menu choisi ouvre son
 * contenu complet dans la colonne de droite.
 */
@Composable
fun Atelier(
    modifier: Modifier = Modifier,
    /** Menu ouvert au départ. Surchargeable pour les tests. */
    menuInitial: Menu = Menu.DEPART,
    /**
     * Audio à piloter de l'extérieur (banc de tests) : l'atelier garde le
     * sien quand ce paramètre est absent, comme avant.
     */
    audioExterne: EtatAudio? = null,
) {
    var ouvert by remember { mutableStateOf(menuInitial) }

    // Etat de la scene. Il vit ici, pas dans un menu : la scene l'affiche, et
    // plusieurs menus le modifient. Le hisser evite qu'un choix se perde en
    // changeant d'onglet.
    var etat by remember { mutableStateOf(EtatScene()) }

    // Audio importé (menu Son) : piste, lecture, niveau — hors EtatScene,
    // la position avance en dehors des réglages.
    val audio = audioExterne ?: remember { EtatAudio() }

    // Export vidéo (menu Export) : l'overlay ne vit que pendant l'export.
    var export by remember { mutableStateOf<ExportEtat>(ExportEtat.Inactif) }

    Box(modifier = modifier.fillMaxSize()) {
    MaterialTheme(colorScheme = darkColorScheme(background = Fond, surface = Panneau)) {
        Row(
            // Les marges de sécurité sont appliquées ICI, sur la zone entière,
            // et non sur chaque colonne : le panneau de droite touchait le bord
            // de l'écran parce que sa marge n'existait pas. Le modifier
            // externe est porté par la Box racine, pas ici (sinon doublon).
            modifier = Modifier
                .fillMaxSize()
                .background(Fond)
                .padding(start = 8.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
            // Sans ces deux lignes, la Row se réduit à la hauteur de son plus
            // grand enfant (la colonne d'icônes) et l'interface n'occupe que
            // la moitié haute de la fenêtre. Vérifié sur capture.
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ColonneIcones(
                modifier = Modifier.width(68.dp).fillMaxHeight(),
                ouvert = ouvert,
                onChoisir = { ouvert = it },
            )

            Scene(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                etat = etat,
                audio = audio,
            )

            PanneauMenu(
                modifier = Modifier.widthIn(min = 260.dp, max = 360.dp).fillMaxHeight(),
                menu = ouvert,
                etat = etat,
                onEtat = { etat = it },
                audio = audio,
                export = export,
                onDemarrerExport = { export = ExportEtat.EnCours(0f) },
            )
        }
    }

    // Overlay d'export : rejoue la scène dans un layer1080×1920 et
    // l'encode. Il disparaît seul à la fin (ou sur erreur).
    if (export is ExportEtat.EnCours) {
        OverlayExport(
            etat = etat,
            audio = audio,
            onProgression = { export = ExportEtat.EnCours(it) },
            onTerminer = { export = it },
        )
    }
    }
}

/** Colonne de gauche : un pictogramme et un libellé court par menu. */
@Composable
private fun ColonneIcones(
    modifier: Modifier,
    ouvert: Menu,
    onChoisir: (Menu) -> Unit,
) {
    // Sur un ecran de faible hauteur, onze entrees ne tiennent pas : sans
    // defilement, les derniers menus seraient tout simplement inaccessibles.
    // Le clip est applique AVANT le scroll pour que le contenu defilant reste
    // coupe net aux coins arrondis.
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Panneau)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        for (menu in Menu.entries) {
            IconeMenu(
                menu = menu,
                actif = menu == ouvert,
                onChoisir = { onChoisir(menu) },
            )
        }
    }
}

@Composable
private fun IconeMenu(
    menu: Menu,
    actif: Boolean,
    onChoisir: () -> Unit,
) {
    val fond = if (actif) Violet.copy(alpha = 0.18f) else Color.Transparent
    val trait = if (actif) Violet else Color.Transparent
    val teinte = when {
        menu.inerte -> Sourdine
        actif -> Violet
        else -> Texte
    }

    Column(
        modifier = Modifier
            .width(62.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(fond)
            .border(1.dp, trait, RoundedCornerShape(10.dp))
            .clickable(enabled = true, onClick = onChoisir)
            // Le nom complet reste annoncé aux lecteurs d'écran, même si
            // l'écran n'affiche que le libellé court.
            .semantics { contentDescription = menu.libelle }
            .padding(vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Pictogramme(
            menu = menu,
            couleur = teinte,
            modifier = Modifier.size(21.dp),
        )
        Text(
            text = menu.libelleCourt,
            color = teinte,
            fontSize = 9.5.sp,
            fontWeight = if (actif) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
        )
    }
}

/**
 * Au centre : la scène du projet.
 *
 * Elle montre le plateau tel qu'il est : décor choisi, personnage dessus,
 * sous-titre réglé. Le zoom et le cadrage s'appliquent ici, et seulement ici :
 * c'est un aperçu, aucune image n'est rendue.
 */
@Composable
fun Scene(
    modifier: Modifier,
    etat: EtatScene,
    audio: EtatAudio,
    /** Instant figé pour l'export (null = animation en direct). */
    tMsPilotee: Long? = null,
    /** Niveau de parole piloté par l'export (null = niveau réel). */
    niveauPilote: Float? = null,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, Bord, RoundedCornerShape(16.dp)),
    ) {
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // Chronologie du texte : durée de chaque phrase, pour le
            // sous-titre qui suit la lecture — le même modèle que la
            // bouche du personnage, recalculé seulement si le texte change.
            val paroles = remember(etat.texteScene) { SimulateurParole(etat.texteScene) }
            // Partition de la bouche : un visème par syllabe, sur la même
            // horloge que le sous-titre (mêmes bornes de mots) — la bouche
            // articule au lieu de battre la mesure.
            val partition = remember(etat.texteScene) { PartitionVisemes(etat.texteScene) }
            // Cycle de la bouche hors lecture : le texte de la scène est
            // affiché en entier au repos (le sous-titre le montre) — il
            // serait faux de laisser la bouche fermée devant un texte
            // qu'on est censé dire. La bouche parcourt donc sa partition,
            // avec la même respiration que la scène.
            val cycleBouche = remember(partition) { CycleScene(partition.dureeMs) }
            // Visème affiché : la boucle de frames ne le republie que quand
            // la forme change réellement (une recomposition par visème, pas
            // une par image).
            var visemeCourant by remember { mutableStateOf<DoubleArray?>(null) }
            // Phrase affichée en lecture directe : la boucle de frames ne
            // la réécrit que quand la phrase change — une recomposition
            // par phrase, pas une par image.
            var phraseLecture by remember { mutableStateOf("") }
            // Vie autonome (catégorie1) : ennui mesuré dans la boucle de
            // frames, fatigue de fond du projet. NEUTRE tant que rien n'est
            // mesuré — la pose de référence reste intacte.
            var vie by remember { mutableStateOf(VieAutonome.NEUTRE) }

            // Silence courant pour le calcul de l'ennui. Horloge dédiée
            // (pas l'horloge d'animation de Compose) : la vie autonome suit
            // le temps réel du projet, et la scène s'ouvre sur le repos
            // exact — la parole, si elle démarre plus tard, repart de zéro.
            val horlogeVie = remember { HorlogeVie() }
            // La fatigue de fond (état réglé) est lue à la dernière valeur
            // SANS relancer la boucle : un changement de fatigue ne doit pas
            // remettre l'ennui à zéro.
            val fatigueCourante = rememberUpdatedState(etat.fatigue)
            // Catégorie3 : l'état affectif combine l'humeur de fond (réglée)
            // et l'émotion lue dans le texte — les deux à la fois.
            val affect = remember(etat.humeur, etat.texteScene) {
                EtatAffectif(etat.humeur, EmotionTexte.de(etat.texteScene))
            }
            val affectCourant = rememberUpdatedState(affect)

            // Niveau de la parole à chaque frame — la bouche du dessin
            // s'ouvre dessus. Boucle hors composition (jamais d'état écrit
            // depuis le corps d'un composable).
            LaunchedEffect(audio, etat.texteScene) {
                horlogeVie.depart()
                // Origine de la bouche au repos : le temps mural écoulé
                // depuis l'affichage de ce texte (remis à zéro s'il change).
                var origineBouche = -1L
                while (true) {
                    withFrameNanos { nanos ->
                        if (origineBouche < 0) origineBouche = nanos
                        val tempsMur = (nanos - origineBouche) / 1_000_000L
                        audio.majNiveau()
                        // Bouche : le visème du texte à l'instant de la
                        // lecture (même mise à l'échelle que le sous-titre).
                        val dureeParole = if (audio.dureeMs > 0) audio.dureeMs else partition.dureeMs
                        // Repos devant un texte affiché : la bouche parcourt
                        // sa partition, puis se referme pendant la
                        // respiration du cycle (sinon elle resterait ouverte
                        // sur la dernière syllabe jusqu'au passage suivant).
                        val instant = when {
                            tMsPilotee != null -> tMsPilotee
                            audio.enLecture -> audio.positionMs()
                            etat.texteScene.isNotBlank() &&
                                !cycleBouche.enRespiration(tempsMur) ->
                                cycleBouche.tempsPlan(tempsMur)
                            else -> null
                        }
                        val forme = instant?.let {
                            // La partition est mise à l'échelle sur la durée
                            // réelle de la parole, comme le sous-titre.
                            val t = if (dureeParole > 0 && dureeParole != partition.dureeMs) {
                                it * partition.dureeMs / dureeParole
                            } else {
                                it
                            }
                            partition.formeA(t)
                        }
                        if (!memeViseme(visemeCourant, forme)) visemeCourant = forme
                        // La parole (simulée ou piste) remet l'ennui à zéro ;
                        // un silence au-delà de la grâce le laisse monter
                        // (spec1.1/1.2). L'état n'est publié que toutes les
                        // quatre images : le rig ne se recalcule pas pour un
                        // ennui qui varie au dixième.
                        horlogeVie.avancer(nanos, parle = audio.niveau > 0.02f)
                        if (horlogeVie.doitPublier()) {
                            // La fatigue de fond vient du projet ET de
                            // l'humeur ; l'ennui de l'humeur s'ajoute au
                            // silence mesuré (plancher, pas plafond).
                            val v = VieAutonome.deSilence(
                                silenceMs = horlogeVie.silenceMs(),
                                fatigue = affectCourant.value.fatigue(fatigueCourante.value),
                            ).let { base ->
                                val plancher = affectCourant.value.ennuiMinimal()
                                if (plancher > base.ennui) {
                                    base.copy(ennui = plancher)
                                } else {
                                    base
                                }
                            }
                            if (v != vie) vie = v
                        }
                        val attendu = if (audio.enLecture) {
                            paroles.phraseA(audio.positionMs(), audio.dureeMs)
                        } else {
                            ""
                        }
                        if (phraseLecture != attendu) phraseLecture = attendu
                    }
                }
            }

            // Les dimensions du receveur sont capturées tout de suite : dans un
            // Box imbriqué, maxWidth et maxHeight ne sont plus résolubles
            // implicitement (vérifié : DSL_SCOPE_VIOLATION au build).
            val largeurScene = maxWidth
            val hauteurScene = maxHeight
            val zoom = etat.camera.zoom
            // Décalage = cadrage × taille de la scène. Limite selon le zoom :
            // à ×z, le décalage maximal est (z − 1) / (2z) de la taille.
            // À ×1,0, la limite est 0. À ×2,2, elle est (1,2 / 4,4) ≈ 0,27.
            val limite = ((zoom - 1f) / (2f * zoom)).coerceAtLeast(0f)
            val dx = -etat.camera.cadrageHorizontal.coerceIn(-limite, limite) * largeurScene.value
            val dy = -etat.camera.cadrageVertical.coerceIn(-limite, limite) * hauteurScene.value

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(16.dp)) // Découpage AVANT le graphicsLayer
                    .graphicsLayer {
                        scaleX = zoom
                        scaleY = zoom
                        translationX = dx * density
                        translationY = dy * density
                    },
            ) {
                FondDecor(decor = etat.decor, modifier = Modifier.fillMaxSize())

                Box(
                    modifier = Modifier
                        .fillMaxSize(),
                ) {
                    val hauteurPerso = hauteurScene * 0.72f
                    // Le cadrage suit le viewBox du dessin choisi :
                    // 0,40 pour le robot, ~0,70 pour les lectrices.
                    val largeurPerso = hauteurPerso * rapportDuPersonnage(etat.personnage)

                    DessinPersonnage(
                        personnage = etat.personnage,
                        modifier = Modifier
                            .align(
                                if (etat.positionPersonnage == PositionPersonnage.Gauche) {
                                    Alignment.BottomStart
                                } else {
                                    Alignment.BottomEnd
                                },
                            )
                            .padding(bottom = 6.dp)
                            .width(largeurPerso)
                            .height(hauteurPerso),
                        tMs = tMsPilotee,
                        niveauVoix = niveauPilote ?: audio.niveau,
                        viseme = visemeCourant,
                        texteScene = etat.texteScene,
                        dureeAudioMs = audio.dureeMs,
                        // L'export pilote le temps : la position de
                        // lecture ne doit pas prendre la main sur lui.
                        tAudio = if (tMsPilotee == null && audio.enLecture) {
                            audio.positionMs()
                        } else {
                            null
                        },
                        // Export = temps figé, donc ennui figé à0 (la
                        // lecture est continue, aucun silence >1,5 s) :
                        // deux exports d'un même projet se ressemblent.
                        vie = if (tMsPilotee != null) {
                            VieAutonome(
                                ennui = 0f,
                                fatigue = affect.fatigue(etat.fatigue),
                            )
                        } else {
                            vie
                        },
                        // Catégorie3 : humeur de fond + émotion ponctuelle,
                        // combinées (aucune des deux n'annule l'autre).
                        affect = affect,
                    )
                }
            }

            // Sous-titre : par-dessus le zoom, jamais agrandi. Un sous-titre
            // qui grossit avec le cadrage serait illisible et incorrect.
            // En lecture (ou à l'instant figé de l'export) c'est la phrase
            // en cours qui défile ; au repos, le texte complet. Trois lignes
            // maximum dans tous les cas : un long texte ne doit jamais
            // couvrir la scène.
            val dureeReelle = if (audio.dureeMs > 0) {
                audio.dureeMs
            } else {
                dureeScene(etat.texteScene, 0L)
            }
            val texteSousTitre = when {
                tMsPilotee != null -> paroles.phraseA(tMsPilotee, dureeReelle)
                audio.enLecture -> phraseLecture.ifBlank {
                    paroles.phraseA(audio.positionMs(), dureeReelle)
                }
                else -> etat.texteScene
            }
            SousTitreApercu(
                sousTitre = etat.sousTitre,
                texte = texteSousTitre.ifBlank { SousTitre.APERCU },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 14.dp)
                    .padding(horizontal = 10.dp),
            )

            // Étiquette discrète : ce qu'on voit est un aperçu, pas le rendu.
            Text(
                text = "Aperçu · ${etat.decor.libelle}",
                color = Texte.copy(alpha = 0.55f),
                fontSize = 10.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 10.dp, top = 8.dp),
            )
        }
    }
}

/** Nombre maximal de lignes du sous-titre — au-delà, « … ». */
private const val SOUS_TITRE_LIGNES = 3

/**
 * Le sous-titre tel qu'il apparaîtra.
 *
 * Le style « Contour » est obtenu en dessinant le texte plusieurs fois en noir
 * légèrement décalé, puis une fois dans la couleur choisie. Compose ne propose
 * pas de contour natif ; c'est l'approche qui donne le même résultat à
 * l'écran et à l'encodage, quand le moteur arrivera.
 *
 * Trois lignes maximum, toujours : un texte long (une scène entière
 * collée) ne doit jamais transformer le sous-titre en mur qui couvre le
 * personnage.
 */
@Composable
private fun SousTitreApercu(sousTitre: SousTitre, texte: String, modifier: Modifier = Modifier) {
    val poids = if (sousTitre.style == StyleTexte.Gras) FontWeight.Bold else FontWeight.Medium
    val couleur = Color(sousTitre.couleur.argb)

    Box(modifier, contentAlignment = Alignment.Center) {
        if (sousTitre.style == StyleTexte.Contour) {
            // Huit copies autour, décalées d'un demi-pixel d'épaisseur.
            for (dx in listOf(-1.4f, 0f, 1.4f)) {
                for (dy in listOf(-1.4f, 0f, 1.4f)) {
                    if (dx == 0f && dy == 0f) continue
                    Text(
                        text = texte,
                        color = Color.Black.copy(alpha = 0.85f),
                        fontSize = sousTitre.taille.sp,
                        fontWeight = poids,
                        maxLines = SOUS_TITRE_LIGNES,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.graphicsLayer {
                            translationX = dx * density
                            translationY = dy * density
                        },
                    )
                }
            }
        }
        Text(
            text = texte,
            color = couleur,
            fontSize = sousTitre.taille.sp,
            fontWeight = poids,
            maxLines = SOUS_TITRE_LIGNES,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** À droite : le contenu complet du menu choisi. */
@Composable
private fun PanneauMenu(
    modifier: Modifier,
    menu: Menu,
    etat: EtatScene,
    onEtat: (EtatScene) -> Unit,
    audio: EtatAudio,
    export: ExportEtat,
    onDemarrerExport: () -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Panneau)
            .border(1.dp, Bord, RoundedCornerShape(16.dp))
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
            .testTag("panneau-menu"),
    ) {
        Text(
            text = menu.libelle,
            color = Texte,
            fontSize = 18.sp,
            fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(4.dp))

        if (menu.inerte) {
            Etiquette("Pas encore branché")
            Spacer(Modifier.height(12.dp))
            Text(
                text = "Ce menu existe et reste sans effet, comme prévu.",
                color = Sourdine,
                fontSize = 12.sp,
            )
        } else {
            Spacer(Modifier.height(12.dp))
            ContenuDuMenu(
                menu = menu,
                etat = etat,
                onEtat = onEtat,
                audio = audio,
                export = export,
                onDemarrerExport = onDemarrerExport,
            )
        }
    }
}

/**
 * Le contenu propre a chaque menu.
 *
 * Un « when » exhaustif plutot qu'un defaut : ajouter un menu sans lui donner
 * de contenu ferait echouer la compilation, au lieu d'afficher une page vide
 * sans qu'on s'en apercoive.
 */
@Composable
private fun ContenuDuMenu(
    menu: Menu,
    etat: EtatScene,
    onEtat: (EtatScene) -> Unit,
    audio: EtatAudio,
    export: ExportEtat,
    onDemarrerExport: () -> Unit,
) {
    when (menu) {
        Menu.Projet -> ContenuProjet(
            texteScene = etat.texteScene,
            onTexteScene = { onEtat(etat.copy(texteScene = it)) },
            voix = etat.voix,
            audio = audio,
            export = export,
            onDemarrerExport = onDemarrerExport,
        )
        Menu.Personnages -> ContenuPersonnages(
            choisi = etat.personnage,
            onChoisir = { onEtat(etat.copy(personnage = it)) },
            position = etat.positionPersonnage,
            onPosition = { onEtat(etat.copy(positionPersonnage = it)) },
            fatigue = etat.fatigue,
            onFatigue = { onEtat(etat.copy(fatigue = it)) },
            humeur = etat.humeur,
            onHumeur = { onEtat(etat.copy(humeur = it)) },
        )
        Menu.Decors -> ContenuDecors(
            choisi = etat.decor,
            onChoisir = { onEtat(etat.copy(decor = it)) },
        )
        Menu.Texte -> ContenuTexte(
            etat = etat.sousTitre,
            onChange = { onEtat(etat.copy(sousTitre = it)) },
            texteScene = etat.texteScene,
            onTexteScene = { onEtat(etat.copy(texteScene = it)) },
        )
        Menu.Camera -> ContenuCamera(
            etat = etat,
            onChange = { onEtat(it) },
        )
        Menu.Son -> ContenuSon(
            etat = etat.son,
            onChange = { onEtat(etat.copy(son = it)) },
            audio = audio,
        )
        Menu.Chronologie -> ContenuChrono(
            scenes = etat.scenes,
            onScenes = { onEtat(etat.copy(scenes = it)) },
        )
        Menu.Reglages -> ContenuReglages()
        Menu.Aide -> ContenuAide()
        Menu.Export -> ContenuExport(
            etat = etat,
            audio = audio,
            export = export,
            onDemarrer = onDemarrerExport,
        )
        // La voix est branchée sur l'ancien moteur (VoixMoteur) : catalogue,
        // téléchargement à la demande, puis synthèse à la lecture.
        Menu.Voix -> ContenuVoix(etat = etat, onChange = onEtat)
    }
}

@Composable
private fun Etiquette(texte: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Carte)
            .border(1.dp, Bord, RoundedCornerShape(999.dp))
            .padding(horizontal = 9.dp, vertical = 3.dp),
    ) {
        Text(text = texte, color = Sourdine, fontSize = 10.sp)
    }
}


