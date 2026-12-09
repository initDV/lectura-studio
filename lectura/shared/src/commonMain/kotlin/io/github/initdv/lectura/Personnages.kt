package io.github.initdv.lectura

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Les personnages disponibles : les sept du catalogue `characters/`,
 * dans l'ordre de `index.json` de l'ancien Lectura (v1.1.6).
 *
 * L'enum reste l'unique porte d'entrée de la sélection : la scène et le
 * menu ne connaissent ni les fichiers, ni les rigs. Ajouter un
 * personnage au catalogue demande une entrée ici, rien d'autre.
 *
 * Les sept passent par l'interprétateur, Robot Lectura compris
 * (validé le 6 décembre). Le dessin à la main ([RobotLectura]) reste en
 * réserve dans le dépôt, servi seulement si un fichier manque —
 * voir [DessinPersonnage].
 */
enum class Personnage(
    val libelle: String,
    /** Id dans le catalogue ; nul seulement si le dessin est hors catalogue. */
    val id: String?,
) {
    Aicha("Aïcha", "aicha"),
    Charlotte("Charlotte", "charlotte"),
    Doriane("Doriane", "doriane"),
    Monique("Monique", "monique"),
    Prisca("Prisca", "prisca"),
    RobotLectura("Robot Lectura", FicheRobotLectura.ID),
    RobotRouge("Robot rouge", "robot_rouge"),
    ;

    companion object {
        val DEPART: Personnage = RobotLectura
    }
}

/**
 * Menu Personnages : une liste, un aperçu par ligne.
 *
 * L'aperçu de chaque ligne est le personnage lui-même, en petit. C'est plus
 * honnête qu'une vignette d'illustration qui ne correspondrait pas au dessin.
 */
@Composable
fun ContenuPersonnages(
    choisi: Personnage,
    onChoisir: (Personnage) -> Unit,
    position: PositionPersonnage,
    onPosition: (PositionPersonnage) -> Unit,
    fatigue: Float = 0f,
    onFatigue: (Float) -> Unit = {},
    humeur: HumeurDeFond = HumeurDeFond.Detendu,
    onHumeur: (HumeurDeFond) -> Unit = {},
    /** Expression directe de l'ancien ('' = aucune, c'est l'humeur qui parle). */
    expression: String = "",
    onExpression: (String) -> Unit = {},
) {
    Text(
        text = "PERSONNAGES",
        color = Sourdine,
        fontSize = 9.sp,
        fontWeight = FontWeight.SemiBold,
    )
    Spacer(Modifier.height(6.dp))

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (personnage in Personnage.entries) {
            val actif = personnage == choisi
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (actif) Violet.copy(alpha = 0.16f) else Carte,
                        RoundedCornerShape(10.dp),
                    )
                    .border(
                        1.dp,
                        if (actif) Violet else Bord,
                        RoundedCornerShape(10.dp),
                    )
                    .clickable { onChoisir(personnage) }
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 34.dp, height = 46.dp)
                        .background(Panneau, RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    // Le vrai personnage en petit — le même dessin que la scène.
                    DessinPersonnage(
                        personnage = personnage,
                        modifier = Modifier.size(width = 30.dp, height = 44.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(
                        text = personnage.libelle,
                        color = if (actif) Violet else Texte,
                        fontSize = 12.sp,
                        fontWeight = if (actif) FontWeight.SemiBold else FontWeight.Normal,
                    )
                    Text(
                        text = if (personnage == choisi) "Sur la scène" else "Choisir",
                        color = Sourdine,
                        fontSize = 10.sp,
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(16.dp))
    Text(
        text = "POSITION",
        color = Sourdine,
        fontSize = 9.sp,
        fontWeight = FontWeight.SemiBold,
    )
    Spacer(Modifier.height(6.dp))
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (cote in PositionPersonnage.entries) {
            val actif = cote == position
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (actif) Violet.copy(alpha = 0.16f) else Carte,
                        RoundedCornerShape(10.dp),
                    )
                    .border(
                        1.dp,
                        if (actif) Violet else Bord,
                        RoundedCornerShape(10.dp),
                    )
                    .clickable { onPosition(cote) }
                    .padding(horizontal = 10.dp, vertical = 9.dp),
            ) {
                Text(
                    text = cote.libelle,
                    color = if (actif) Violet else Texte,
                    fontSize = 12.sp,
                    fontWeight = if (actif) FontWeight.SemiBold else FontWeight.Normal,
                )
            }
        }
    }

    Spacer(Modifier.height(16.dp))
    Text(
        text = "ÉTAT",
        color = Sourdine,
        fontSize = 9.sp,
        fontWeight = FontWeight.SemiBold,
    )
    Spacer(Modifier.height(6.dp))
    Text(
        text = "Fatigue de fond — épaules affaissées, clignements plus " +
            "lents, gestes plus lourds. Elle colore la vie autonome et " +
            "se combinera avec les humeurs de la catégorie 3.",
        color = Sourdine,
        fontSize = 10.sp,
        lineHeight = 14.sp,
    )
    Spacer(Modifier.height(6.dp))
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for ((niveau, libelle) in NIVEAUX_FATIGUE) {
            val actif = kotlin.math.abs(fatigue - niveau) < 0.01f
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (actif) Violet.copy(alpha = 0.16f) else Carte,
                        RoundedCornerShape(10.dp),
                    )
                    .border(
                        1.dp,
                        if (actif) Violet else Bord,
                        RoundedCornerShape(10.dp),
                    )
                    .clickable { onFatigue(niveau) }
                    .padding(horizontal = 10.dp, vertical = 9.dp),
            ) {
                Text(
                    text = libelle,
                    color = if (actif) Violet else Texte,
                    fontSize = 12.sp,
                    fontWeight = if (actif) FontWeight.SemiBold else FontWeight.Normal,
                )
            }
        }
    }

    Spacer(Modifier.height(16.dp))
    Text(
        text = "HUMEUR DE FOND",
        color = Sourdine,
        fontSize = 9.sp,
        fontWeight = FontWeight.SemiBold,
    )
    Spacer(Modifier.height(6.dp))
    Text(
        text = "Elle colore le personnage même sans mot déclencheur, et se " +
            "combine avec l'émotion de ce qu'il dit — jamais l'une à la " +
            "place de l'autre.",
        color = Sourdine,
        fontSize = 10.sp,
        lineHeight = 14.sp,
    )
    Spacer(Modifier.height(6.dp))
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (choix in HUMEURS) {
            val actif = choix == humeur
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (actif) Violet.copy(alpha = 0.16f) else Carte,
                        RoundedCornerShape(10.dp),
                    )
                    .border(
                        1.dp,
                        if (actif) Violet else Bord,
                        RoundedCornerShape(10.dp),
                    )
                    .clickable { onHumeur(choix) }
                    .padding(horizontal = 10.dp, vertical = 9.dp),
            ) {
                Text(
                    text = choix.libelle,
                    color = if (actif) Violet else Texte,
                    fontSize = 12.sp,
                    fontWeight = if (actif) FontWeight.SemiBold else FontWeight.Normal,
                )
            }
        }
    }

    Spacer(Modifier.height(16.dp))
    Text(
        text = "EXPRESSIONS DE L'ANCIEN",
        color = Sourdine,
        fontSize = 9.sp,
        fontWeight = FontWeight.SemiBold,
    )
    Spacer(Modifier.height(6.dp))
    Text(
        text = "Les 38 expressions du catalogue d'origine, recopiées valeur " +
            "pour valeur. Posée ici, l'expression joue sur le visage, les " +
            "sourcils, la tête et les bras — l'humeur de fond se combine " +
            "avec elle.",
        color = Sourdine,
        fontSize = 10.sp,
        lineHeight = 14.sp,
    )
    Spacer(Modifier.height(6.dp))
    // Grille de vignettes : chaque case montre le visage de l'expression,
    // dessiné par le rig (yeux, sourcils, bouche), pas une icône à part.
    for (ligne in EXPRESSIONS_MENU.chunked(2)) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            for (nom in ligne) {
                val actif = nom == expression
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (actif) Violet.copy(alpha = 0.16f) else Carte,
                            RoundedCornerShape(10.dp),
                        )
                        .border(
                            1.dp,
                            if (actif) Violet else Bord,
                            RoundedCornerShape(10.dp),
                        )
                        .clickable { onExpression(if (actif) "" else nom) }
                        .padding(6.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier
                            .size(width = 34.dp, height = 44.dp)
                            .background(Panneau, RoundedCornerShape(6.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        // La vignette du visage : le personnage choisi, à
                        // l'instant figé, avec l'expression posée.
                        DessinPersonnage(
                            personnage = choisi,
                            modifier = Modifier.size(width = 30.dp, height = 42.dp),
                            tMs = 1_000L,
                            expression = nom,
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        text = libelleExpression(nom),
                        color = if (actif) Violet else Texte,
                        fontSize = 9.sp,
                        lineHeight = 11.sp,
                        fontWeight = if (actif) FontWeight.SemiBold else FontWeight.Normal,
                    )
                }
            }
            if (ligne.size == 1) Spacer(Modifier.weight(1f))
        }
        Spacer(Modifier.height(6.dp))
    }

    Spacer(Modifier.height(16.dp))
    Text(
        text = "Les sept personnages de l'ancien Lectura sont importés, " +
            "Robot Lectura compris (validé le 6 décembre). Le dessin à la " +
            "main reste en réserve dans le dépôt.",
        color = Sourdine,
        fontSize = 10.sp,
        lineHeight = 14.sp,
    )
}

/** Humeurs de fond offertes au menu (catégorie3.1). */
private val HUMEURS = listOf(
    HumeurDeFond.Detendu,
    HumeurDeFond.Fatigue,
    HumeurDeFond.Ennui,
    HumeurDeFond.BonneHumeur,
    HumeurDeFond.Concentre,
)

/**
 * Les 38 expressions de l'ancien `expressions.js`, offertes aussi au menu.
 *
 * L'ancien laissait l'auteur choisir n'importe quel sentiment du catalogue
 * (`neutre`, `content`, `jaloux`, `contemplatif`…) ; le portage n'en
 * proposait que cinq. Elles sont posées comme expression directe — c'est
 * exactement ce que faisait `setExpression` dans `character.js`.
 */
private val EXPRESSIONS_MENU = Expressions.noms.filter { it != "neutre" }

/** Nom lisible d'une expression : « malicieu » → « Malicieux ». */
private fun libelleExpression(nom: String): String =
    nom.replaceFirstChar { it.uppercase() }.replace('-', ' ')

/** Niveaux proposés au menu Personnages (état de fond, catégorie1.3). */
private val NIVEAUX_FATIGUE = listOf(
    0f to "Reposée",
    0.35f to "Un peu fatiguée",
    0.7f to "Fatiguée",
    1f to "Épuisée",
)

/**
 * Menu Décors : la liste, chaque ligne prévisualisée par le décor lui-même.
 * La vignette est dessinée par la même fonction que la scène : ce qu'on voit
 * dans la liste est exactement ce qu'on aura sur la scène.
 */
@Composable
fun ContenuDecors(choisi: Decor, onChoisir: (Decor) -> Unit) {
    Text(
        text = "DÉCORS",
        color = Sourdine,
        fontSize = 9.sp,
        fontWeight = FontWeight.SemiBold,
    )
    Spacer(Modifier.height(6.dp))

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (decor in Decor.entries) {
            val actif = decor == choisi
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        if (actif) Violet.copy(alpha = 0.16f) else Carte,
                        RoundedCornerShape(10.dp),
                    )
                    .border(
                        1.dp,
                        if (actif) Violet else Bord,
                        RoundedCornerShape(10.dp),
                    )
                    .clickable { onChoisir(decor) }
                    .padding(6.dp),
            ) {
                Column {
                    // Vignette : le décor réel, en petit.
                    // Le clip est indispensable : les décors dessinent des
                    // lignes qui dépassent volontairement du cadre (perspective,
                    // halos, cercles de craie). Sans lui, elles bavent sur la
                    // ligne voisine de la liste.
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(decor.fond),
                    ) {
                        FondDecor(decor = decor, modifier = Modifier.fillMaxSize())
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = decor.libelle,
                            color = if (actif) Violet else Texte,
                            fontSize = 12.sp,
                            fontWeight = if (actif) FontWeight.SemiBold else FontWeight.Normal,
                        )
                        if (actif) {
                            Spacer(Modifier.width(6.dp))
                            Text("· sur la scène", color = Sourdine, fontSize = 10.sp)
                        }
                    }
                    Text(decor.description, color = Sourdine, fontSize = 10.sp)
                }
            }
        }
    }

    Spacer(Modifier.height(14.dp))
    Text(
        text = "L'ancien Lectura construisait son décor à partir de quatre " +
            "couleurs. En ajouter un ne demande ici qu'une entrée et une fonction.",
        color = Sourdine,
        fontSize = 10.sp,
        lineHeight = 14.sp,
    )
}
