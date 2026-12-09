package io.github.initdv.lectura

import kotlin.math.abs
import kotlin.math.max
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Les expressions recopiées de l'ancien : chaque valeur est vérifiée
 * contre `expressions.js`. Si quelqu'un retouche une constante, le test
 * dit laquelle.
 */
class ExpressionsTest {

    @Test
    fun lesTrenteHuitExpressionsDeLAncienSontLa() {
        assertEquals(38, Expressions.nombre, "expressions.js en compte 38")
        for (base in Expressions.DE_BASE) {
            assertTrue(Expressions.existe(base), "l'expression de base « $base » manque")
        }
    }

    @Test
    fun lesNomsSontCeuxDeLAncien() {
        val attendus = listOf(
            "neutre", "content", "concentre", "surpris",
            "enthousiaste", "rire", "fier", "tendre", "sceptique", "gene",
            "triste", "fatigue", "colere", "peur",
            "curieux", "inquiet", "emerveille", "ennuye", "degoute", "soulage",
            "determine", "malicieu",
            "reconnaissant", "nostalgique", "jaloux", "amuse", "intimide",
            "rassurant", "impatient", "compatissant",
            "pensif", "confus", "resigne", "excite", "apaise", "honteux",
            "provocateur", "contemplatif",
        )
        assertEquals(attendus, Expressions.noms, "ordre et noms de expressions.js")
    }

    @Test
    fun lesValeursSontCellesDeLAncien() {
        // Quelques points de contrôle pris dans expressions.js.
        val content = Expressions.de("content")
        assertEquals(8.0, content.h)
        assertEquals(56.0, content.w)
        assertEquals(-3.0, content.browL)
        assertEquals("hoche", Expressions.gesteDe("content"))

        val surpris = Expressions.de("surpris")
        assertEquals(14.0, surpris.r)
        assertEquals(12.0, surpris.h)
        assertEquals(-234.0, surpris.foreL, "les mains levées de « surpris »")

        val colere = Expressions.de("colere")
        assertEquals(-18.0, colere.rot)
        assertEquals(1.5, colere.tremble)
        assertEquals("tremble", Expressions.gesteDe("colere"))

        val enthousiaste = Expressions.de("enthousiaste")
        assertEquals(-195.0, enthousiaste.armL, "les bras en l'air")
        assertEquals(5.0, enthousiaste.bounce)

        // La pose de repos de l'ancien (NEUTRE) : r 11, w 48, tout le reste à zéro.
        val neutre = Expressions.de("neutre")
        assertEquals(11.0, neutre.r)
        assertEquals(48.0, neutre.w)
        assertEquals(1.0, neutre.lid)
        assertEquals(1.0, neutre.tempo)
    }

    @Test
    fun uneExpressionInconnueRetombeSurNeutre() {
        assertEquals("neutre", Expressions.jouable("expression-inventee"))
        assertEquals(Expressions.de("neutre"), Expressions.de("expression-inventee"))
        assertEquals("", Expressions.gesteDe("expression-inventee"))
    }

    @Test
    fun laFusionDoseLEcartAuRepos() {
        // force = 0 → rien ne bouge.
        val zero = poseDe("triste", force = 0.0)
        assertProche(PoseExpression().nombres(), zero.nombres(), "force 0 = repos")
        // force = 1 → la pose entière.
        val plein = poseDe("triste", force = 1.0)
        assertEquals(32.0, plein.w, "largeur de la bouche triste")
        assertTrue(plein.headY > 8.0, "la tête tombe")
    }

    @Test
    fun lesBrasNeBougentQuAuDelaDeLaMiForce() {
        // Sous 0,56, une émotion ne se lit que sur le visage : les bras
        // restent au repos (palier de l'ancien).
        val doux = poseDe("enthousiaste", force = 0.5)
        assertEquals(0.0, doux.armL, "pas de demi-pose de bras")
        val fort = poseDe("enthousiaste", force = 0.9)
        assertTrue(fort.armL < -100, "au-dessus du palier, les bras prennent la pose : ${fort.armL}")
    }

    @Test
    fun uneExpressionSeMelangeAUneAutre() {
        // « surpris + content » (l'exemple de l'ancien) : la bouche reste
        // dans les bornes du visage, et l'œil dans sa monture.
        val melange = poseDe("surpris", force = 1.0, melange = "content", poids = 0.4)
        assertTrue(melange.r in 6.0..15.0, "l'œil reste dans sa monture : ${melange.r}")
        assertTrue(melange.w in 20.0..64.0, "la bouche reste dans le visage : ${melange.w}")
        // Le mélange se situe entre les deux.
        val surpris = Expressions.de("surpris")
        val content = Expressions.de("content")
        assertTrue(melange.w > minOf(surpris.w, content.w) - 0.01)
        assertTrue(melange.w < maxOf(surpris.w, content.w) + 0.01)
    }

    @Test
    fun approcherRapprocheSansDepasser() {
        val repos = PoseExpression()
        val cible = poseDe("triste")
        var p = repos
        val premiers = mutableListOf<Double>()
        repeat(30) {
            p = approcher(p, cible, 1 - kotlin.math.exp(-16.7 / 110.0), 1 - kotlin.math.exp(-16.7 / 190.0))
            premiers += abs(p.w - cible.w)
        }
        // Monotone : chaque image s'approche (lissage exponentiel).
        for (i in 1 until premiers.size) {
            assertTrue(premiers[i] <= premiers[i - 1] + 1e-9, "l'approche doit être monotone")
        }
        assertTrue(premiers.last() < premiers.first(), "et converger")
    }

    private fun assertProche(attendu: DoubleArray, obtenu: DoubleArray, message: String) {
        for (i in attendu.indices) {
            assertTrue(abs(attendu[i] - obtenu[i]) < 1e-9, "$message (champ $i : ${obtenu[i]} ≠ ${attendu[i]})")
        }
    }
}
