package io.github.initdv.lectura

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Le pont entre les deux systèmes d'expressions.
 *
 * `expressions.js` (ancien `character.js`) et `expressions.json` (moteur
 * Java v1.1.6) portent **les mêmes 38 noms**. Ce test le vérifie, puis
 * contrôle que les dix visages recopiés dans [VisageExpression] sont bien
 * ceux du fichier des assets, valeur pour valeur. Une constante qui
 * dérive est signalée ici, pas sur un téléphone.
 */
class VisageExpressionTest {

    /** Une pose de repos du bureau, sans vie ni affect — la référence. */
    private fun poseDeTest(): PoseRepos = poseRepos(0L, portLunettes = false)

    /** Les dix canaux de `expressions.json`, recopiés du fichier des assets. */
    private val attendus: Map<String, DoubleArray> = mapOf(
        "neutre" to doubleArrayOf(0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0),
        "content" to doubleArrayOf(0.89, 0.2, 0.48, -0.13, 0.0, 0.07, 0.0, -0.12, -1.25, -1.8),
        "surpris" to doubleArrayOf(0.05, 0.91, 1.12, 1.0, 0.07, 0.02, 0.0, -0.25, 3.35, -4.9),
        "triste" to doubleArrayOf(-0.97, 1.06, -0.85, -0.65, 0.15, -0.08, -0.27, 1.12, 0.0, 5.4),
        "jaloux" to doubleArrayOf(-0.32, -0.38, 0.03, -0.33, 0.68, 0.68, -1.16, 0.08, 0.0, 1.1),
        "colere" to doubleArrayOf(-0.36, -1.04, 0.42, -0.37, 1.0, 0.04, 0.0, 0.18, 0.0, 2.3),
        "peur" to doubleArrayOf(-0.37, 1.01, 0.12, 0.93, 0.44, -0.13, -0.62, -0.29, -1.83, 1.4),
        "contemplatif" to doubleArrayOf(0.21, 0.29, 0.1, -0.57, 0.02, 0.15, 0.47, -0.68, 0.31, -3.4),
        "amuse" to doubleArrayOf(0.78, 0.36, 0.68, -0.49, 0.1, 0.45, 0.33, -0.32, -1.62, -2.4),
        "pensif" to doubleArrayOf(-0.02, 0.27, -0.04, -0.33, 0.37, 0.39, -0.78, -0.65, 0.0, -1.3),
    )

    @Test
    fun lesVisagesRecopiesSontCeuxDuMoteur() {
        for ((nom, canaux) in attendus) {
            val v = VisageExpression.de(nom)
            assertNotNull(v, "le visage « $nom » manque")
            val obtenu = v.nombres()
            assertEquals(canaux.size, obtenu.size)
            for (i in canaux.indices) {
                assertEquals(
                    canaux[i], obtenu[i], 1e-9,
                    "« $nom » canal $i : ${obtenu[i]} au lieu de ${canaux[i]}",
                )
            }
        }
    }

    @Test
    fun lesDeuxCataloguesPortentLesMemeNoms() {
        // expressions.js et expressions.json : 38 entrées, mêmes noms. C'est
        // ce qui permet d'unifier sur le NOM plutôt que sur un index.
        val duBureau = Expressions.noms.toSet()
        val duMoteur = attendus.keys + setOf(
            "concentre", "enthousiaste", "rire", "fier", "tendre", "sceptique",
            "gene", "fatigue", "curieux", "inquiet", "emerveille", "ennuye",
            "degoute", "soulage", "determine", "malicieu", "reconnaissant",
            "nostalgique", "intimide", "rassurant", "impatient", "compatissant",
            "confus", "resigne", "excite", "apaise", "honteux", "provocateur",
        )
        assertEquals(38, duBureau.size)
        assertEquals(duBureau, duMoteur)
    }

    @Test
    fun uneExpressionSansVisageNeDonneRien() {
        // Les 28 autres expressions gardent leur description de l'ancien
        // (tête, bras, corps) : pas de dix canaux de visage à poser.
        assertNull(VisageExpression.de("provocateur"))
        assertNull(VisageExpression.de("expression-inventee"))
        assertEquals(10, VisageExpression.noms.size)
    }

    @Test
    fun leNeutreNeChangeRien() {
        assertTrue(VisageExpression.NEUTRE.estNeutre, "neutre doit être exactement nul")
        // Et l'appliquer ne déplace aucun champ de la pose.
        val p = poseDeTest()
        assertEquals(p, p.appliquerVisage(VisageExpression.NEUTRE))
        assertEquals(p, p.appliquerVisage(null))
    }

    @Test
    fun unSourireSeLitSurLesLevresEtLesYeux() {
        // « content » : smile 0,89 (le plus franc du catalogue), paupières
        // −0,13 — soit des yeux rieurs, dans les valeurs du fichier.
        val content = VisageExpression.de("content")!!
        assertTrue(content.smile > 0.5, "content sourit")
        assertTrue(content.lid < 0.0, "et plisse les yeux")
        val pose = poseDeTest().appliquerVisage(content)
        assertTrue(pose.sourire > 0.0, "le sourire doit atteindre les lèvres : ${pose.sourire}")
        assertTrue(
            pose.sourire < 1.0 && pose.sourire > 0.5,
            "0,85 × 0,89 du canal : ${pose.sourire}",
        )
    }

    @Test
    fun uneMoueSeLitEnNegatif() {
        val triste = VisageExpression.de("triste")!!
        assertTrue(triste.smile < 0.0)
        val pose = poseDeTest().appliquerVisage(triste)
        assertTrue(pose.sourire < 0.0, "la moue doit descendre : ${pose.sourire}")
    }

    @Test
    fun lAsymetrieSepareLesDeuxSourcils() {
        // « jaloux » : asym 0,68 — un sourcil monte, l'autre descend.
        val jaloux = VisageExpression.de("jaloux")!!
        val pose = poseDeTest().appliquerVisage(jaloux)
        assertTrue(
            pose.sourcilsGauche != pose.sourcilsDroit,
            "l'asymétrie doit se voir : ${pose.sourcilsGauche} / ${pose.sourcilsDroit}",
        )
    }

    @Test
    fun leRegardDuMoteurArriveDansLaPose() {
        val peur = VisageExpression.de("peur")!!
        val pose = poseDeTest().appliquerVisage(peur)
        assertTrue(pose.gazeX < 0.0, "le regard de peur fuit à gauche : ${pose.gazeX}")
        assertTrue(pose.gazeX >= -1.8, "et reste dans les bornes du moteur")
    }
}
