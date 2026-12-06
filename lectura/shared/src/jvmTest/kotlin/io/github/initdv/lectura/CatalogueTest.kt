package io.github.initdv.lectura

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Test de l'interprétateur sur les sept personnages réels du catalogue
 * (plus la scène du Robot Lectura).
 *
 * C'est la preuve demandée pour le bloc 2a : aucun tracé, clip ou
 * transformation n'est ignoré en silence sur les fichiers livrés, et
 * chaque pièce attendue par les deux rigs existe bien dans le dessin.
 */
class CatalogueTest : TestDeBase() {

    private val sept = listOf(
        "aicha", "charlotte", "doriane", "monique", "prisca",
        "robot_lectura", "robot_rouge",
    )

    // ---------------------------------------------------------- intégrité

    @Test
    fun leCatalogueContientLesSeptPersonnagesDansLOrdr() {
        assertEquals(sept, CataloguePersonnages.ordre, "ordre du menu")
        assertEquals(sept, CataloguePersonnages.svg.keys.toList(), "dessins")
        assertEquals(sept, CataloguePersonnages.fiches.keys.toList(), "fiches")
        for (id in sept) {
            assertTrue(CataloguePersonnages.svg[id]?.isNotBlank() == true, "$id : svg vide")
        }
    }

    @Test
    fun chaqueFichierSeParsSansLeMoindreAvertissement() {
        for (id in sept) {
            val doc = analyserDocumentSvg(CataloguePersonnages.svg.getValue(id))
            assertEquals(
                emptyList(),
                doc.avertissements,
                "$id : l'analyse doit être propre, voici ce qui a été signalé",
            )
        }
    }

    // ---------------------------------------------------------- couverture

    @Test
    fun chaqueBaliseDuFichierEstTraiteeExactementUneFois() {
        for (id in sept) {
            val source = CataloguePersonnages.svg.getValue(id)
            val doc = analyserDocumentSvg(source)
            for (balise in BALISES_CONNUES) {
                val dansLeTexte = Regex("<$balise[\\s/>]").findAll(source).count()
                val compteur = doc.compteurs[balise] ?: 0
                assertEquals(
                    dansLeTexte,
                    compteur,
                    "$id : <$balise> — $dansLeTexte dans le fichier, $compteur traités",
                )
            }
        }
    }

    @Test
    fun chaqueAttributDuFichierAppartientAuPerimetre() {
        for (id in sept) {
            val source = CataloguePersonnages.svg.getValue(id)
            val attributs = Regex("""\s([\w:.-]+)\s*=""")
                .findAll(source)
                .map { it.groupValues[1] }
                .toSet()
            val hors = attributs.filter { it !in ATTRIBUTS_CONNUS }
            assertEquals(
                emptyList<String>(),
                hors,
                "$id : attributs hors périmètre $hors",
            )
        }
    }

    @Test
    fun laSceneDuRobotSeParsSansAvertissement() {
        val source = CataloguePersonnages.svgScene.getValue("robot_lectura")
        val doc = analyserDocumentSvg(source)
        assertEquals(emptyList(), doc.avertissements, "scène du robot")
        assertEquals(409f, doc.viewBoxLargeur)
        assertEquals(588f, doc.viewBoxHauteur)
    }

    // ---------------------------------------------------------- structure

    @Test
    fun les84PiecesDuRigAichaSontPresentesDansLesCinqLectrices() {
        for (id in listOf("aicha", "charlotte", "doriane", "monique", "prisca")) {
            val doc = analyserDocumentSvg(CataloguePersonnages.svg.getValue(id))
            val manquantes = PIECES_RIG_AICHA.filter { it !in doc.ids }
            assertEquals(
                emptyList<String>(),
                manquantes,
                "$id : pièces du rig absentes du dessin",
            )
        }
    }

    @Test
    fun lesHuitPiecesCommunesDesRobotsSontPresentes() {
        for (id in listOf("robot_lectura", "robot_rouge")) {
            val doc = analyserDocumentSvg(CataloguePersonnages.svg.getValue(id))
            val manquantes = PIECES_RIG_ROBOT.filter { it !in doc.ids }
            assertEquals(
                emptyList<String>(),
                manquantes,
                "$id : pièces communes absentes du dessin",
            )
        }
    }

    @Test
    fun lesIdentifiantsSontUniquesDansChaqueFichier() {
        for (id in sept) {
            val doc = analyserDocumentSvg(CataloguePersonnages.svg.getValue(id))
            assertEquals(
                doc.ids.size,
                doc.ids.toSet().size,
                "$id : id dupliqué",
            )
        }
    }

    @Test
    fun leCadrageCorrespondAuViewBox() {
        val attendu = mapOf(
            "aicha" to 202f / 288f,
            "charlotte" to 202f / 288f,
            "doriane" to 202f / 288f,
            "monique" to 202f / 288f,
            "prisca" to 202f / 288f,
            "robot_lectura" to 240f / 600f,
            "robot_rouge" to 240f / 600f,
        )
        for ((id, rapport) in attendu) {
            val doc = analyserDocumentSvg(CataloguePersonnages.svg.getValue(id))
            assertEquals(rapport, doc.rapport, 0.001f, "$id : rapport du viewBox")
        }
    }

    @Test
    fun lesFichesPortentLesNomsAffiches() {
        val noms = sept.associateWith { CataloguePersonnages.fiches.getValue(it).nom }
        assertEquals(
            mapOf(
                "aicha" to "Aïcha",
                "charlotte" to "Charlotte",
                "doriane" to "Doriane",
                "monique" to "Monique",
                "prisca" to "Prisca",
                "robot_lectura" to "Robot Lectura",
                "robot_rouge" to "Robot rouge",
            ),
            noms,
        )
        assertTrue(CataloguePersonnages.fiches.getValue("aicha").rig == "aicha")
        assertTrue(CataloguePersonnages.fiches.getValue("robot_rouge").rig == null)
    }

    // ---------------------------------------------------------- rig

    /** Contrat src/modules/character-spec.js de l'ancien Lectura (84 pièces). */
    private val PIECES_RIG_AICHA = setOf(
        "aicha-sol", "bassin", "blanc-l", "blanc-r", "bord-bouche", "bouche", "bras-l", "bras-r",
        "buste", "cadre-iris-l", "cadre-iris-r", "cavite", "chaussure-l", "chaussure-r", "cil-l",
        "cil-r", "clip-bouche", "cordons", "cou", "cou-ombre", "dents", "doigt-l-0", "doigt-l-1",
        "doigt-l-2", "doigt-l-3", "doigt-r-0", "doigt-r-1", "doigt-r-2", "doigt-r-3", "embout-l",
        "embout-r", "front", "handL", "iris-l", "iris-r", "joues", "langue", "levre-basse",
        "levre-haute", "levres-repos", "lignes-l", "lignes-r", "limite-l", "limite-r", "liseres-r",
        "lunettes", "manche-l", "manche-r", "nez", "oeil-l", "oeil-r", "ombre-appui",
        "ombre-chaussure-l", "ombre-chaussure-r", "ombre-paupiere-l", "ombre-paupiere-r",
        "pantalon", "paume-l", "paume-r", "paupiere-basse-l", "paupiere-basse-r",
        "paupiere-haute-l", "paupiere-haute-r", "plan-visage", "pli-concentration", "poignet-l",
        "poignet-r", "pouce-l", "pouce-r", "profil-l", "profil-r", "reflet-levre", "sourcil-l",
        "sourcil-r", "sweat", "tete", "tresse-l-0", "tresse-l-1", "tresse-l-2", "tresse-r-0",
        "tresse-r-1", "tresse-r-2", "visage-ombre", "visage-peau",
    )

    /** Pièces communes aux deux robots (ADD_CHARACTER.md de l'ancien dépôt). */
    private val PIECES_RIG_ROBOT = setOf(
        "body", "arm-l", "arm-r", "mouth", "eye-l", "eye-r", "brow-l", "brow-r",
    )
}
