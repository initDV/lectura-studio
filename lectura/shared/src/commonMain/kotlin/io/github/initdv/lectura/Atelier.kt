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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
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
) {
    var ouvert by remember { mutableStateOf(menuInitial) }

    // Etat de la scene : le personnage et le decor choisis. Il vit ici, pas
    // dans un menu : c'est la scene qui les affiche, et deux menus differents
    // les modifient. Le hisser evite qu'un choix se perde en changeant d'onglet.
    var personnage by remember { mutableStateOf(Personnage.DEPART) }
    var decor by remember { mutableStateOf(Decor.DEPART) }

    MaterialTheme(colorScheme = darkColorScheme(background = Fond, surface = Panneau)) {
        Row(
            // Les marges de sécurité sont appliquées ICI, sur la zone entière,
            // et non sur chaque colonne : le panneau de droite touchait le bord
            // de l'écran parce que sa marge n'existait pas.
            modifier = modifier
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
                modifier = Modifier.width(62.dp).fillMaxHeight(),
                ouvert = ouvert,
                onChoisir = { ouvert = it },
            )

            Scene(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                personnage = personnage,
                decor = decor,
            )

            PanneauMenu(
                modifier = Modifier.widthIn(min = 260.dp, max = 360.dp).fillMaxHeight(),
                menu = ouvert,
                personnage = personnage,
                onPersonnage = { personnage = it },
                decor = decor,
                onDecor = { decor = it },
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
            .width(56.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(fond)
            .border(1.dp, trait, RoundedCornerShape(10.dp))
            .clickable(enabled = true, onClick = onChoisir)
            // Le nom complet reste annoncé aux lecteurs d'écran, même si
            // l'écran n'affiche que le libellé court.
            .semantics { contentDescription = menu.libelle }
            .padding(vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Pictogramme(
            menu = menu,
            couleur = teinte,
            modifier = Modifier.size(19.dp),
        )
        Text(
            text = menu.libelleCourt,
            color = teinte,
            fontSize = 8.5.sp,
            fontWeight = if (actif) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
        )
    }
}

/**
 * Au centre : la scène du projet.
 *
 * Elle montre le plateau tel qu'il est : le décor choisi, avec le personnage
 * dessus. Le contenu change dès qu'on sélectionne un décor ou un personnage
 * dans le panneau de droite, mais le menu ouvert, lui, n'y change rien.
 */
@Composable
private fun Scene(
    modifier: Modifier,
    personnage: Personnage,
    decor: Decor,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .border(1.dp, Bord, RoundedCornerShape(16.dp)),
    ) {
        // Le décor remplit la scène.
        FondDecor(decor = decor, modifier = Modifier.fillMaxSize())

        // Le personnage se tient au centre, à hauteur de plateau : ses pieds
        // reposent sur le bas de l'aperçu, pas au milieu.
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val hauteurPerso = maxHeight * 0.72f
            val largeurPerso = hauteurPerso * 0.40f

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 6.dp),
            ) {
                RobotLectura(
                    modifier = Modifier
                        .width(largeurPerso)
                        .height(hauteurPerso),
                )
            }

            // Étiquette discrète : ce qu'on voit est un aperçu, pas le rendu.
            Text(
                text = "Aperçu · ${decor.libelle}",
                color = Texte.copy(alpha = 0.55f),
                fontSize = 10.sp,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 10.dp, top = 8.dp),
            )
        }
    }
}

/** À droite : le contenu complet du menu choisi. */
@Composable
private fun PanneauMenu(
    modifier: Modifier,
    menu: Menu,
    personnage: Personnage,
    onPersonnage: (Personnage) -> Unit,
    decor: Decor,
    onDecor: (Decor) -> Unit,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Panneau)
            .border(1.dp, Bord, RoundedCornerShape(16.dp))
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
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
                personnage = personnage,
                onPersonnage = onPersonnage,
                decor = decor,
                onDecor = onDecor,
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
    personnage: Personnage,
    onPersonnage: (Personnage) -> Unit,
    decor: Decor,
    onDecor: (Decor) -> Unit,
) {
    when (menu) {
        Menu.Projet -> ContenuProjet()
        Menu.Personnages -> ContenuPersonnages(choisi = personnage, onChoisir = onPersonnage)
        Menu.Decors -> ContenuDecors(choisi = decor, onChoisir = onDecor)
        Menu.Reglages -> ContenuReglages()
        Menu.Aide -> ContenuAide()
        // Les blocs suivants viendront ici, un par un.
        Menu.Texte, Menu.Camera, Menu.Son,
        Menu.Chronologie -> TexteProvisoire()
        // Voix et Export restent inertes jusqu'a la phase B.
        Menu.Voix, Menu.Export -> TexteProvisoire()
    }
}

@Composable
private fun TexteProvisoire() {
    Text(
        text = TEXTE_PROVISOIRE,
        color = Sourdine,
        fontSize = 12.sp,
        lineHeight = 18.sp,
    )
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

/** Texte provisoire : chaque menu sera rempli à son propre bloc. */
private const val TEXTE_PROVISOIRE =
    "Le contenu de ce menu viendra à l'étape suivante. Pour l'instant, il n'y a " +
        "que la disposition et la navigation."
