package io.github.initdv.lectura

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Bloc 2b.1 — infrastructure d'animation : l'index des ids, le rig du
 * repos robot, et le lien entre les deux (chaque pièce du rig existe
 * bien dans le vrai fichier du catalogue).
 */
class AnimationTest : TestDeBase() {

    private fun documentRobot(): DocumentSvg {
        val id = Personnage.RobotLectura.id ?: error("id robot absent")
        val source = CataloguePersonnages.svg[id] ?: error("source robot absente")
        return MemoireSvg.document(id, source)
    }

    @Test
    fun `l'index du robot contient toutes les pièces du rig`() {
        val doc = documentRobot()
        val id = Personnage.RobotLectura.id ?: error("id robot absent")
        val rig = rigRobot(0L)
        assertTrue("le rig n'est pas vide", rig.isNotEmpty())
        for (piece in rig.keys) {
            assertTrue(
                "pièce \"$piece\" du rig absente de l'index du robot ($id)",
                doc.index.containsKey(piece),
            )
        }
    }

    @Test
    fun `le rig robot produit des opérations finies à chaque instant`() {
        for (t in listOf(0L, 400L, 1_600L, 3_600L, 7_300L, 12_000L)) {
            val rig = rigRobot(t)
            for ((piece, ops) in rig) {
                assertTrue("$piece : ops vides à t=$t", ops.isNotEmpty())
                for (op in ops) {
                    when (op) {
                        is TransfertSvg.Deplacer -> {
                            assertTrue("$piece x fini à t=$t", !op.x.isNaN() && !op.x.isInfinite())
                            assertTrue("$piece y fini à t=$t", !op.y.isNaN() && !op.y.isInfinite())
                        }
                        is TransfertSvg.Tourner -> {
                            assertTrue("$piece angle fini à t=$t", !op.degres.isNaN() && !op.degres.isInfinite())
                            assertTrue("$piece pivots finis à t=$t", !op.pivotX.isNaN() && !op.pivotY.isNaN())
                        }
                        is TransfertSvg.Etirer -> {
                            assertTrue("$piece échelle finie à t=$t", !op.x.isNaN() && !op.y.isNaN())
                        }
                    }
                }
            }
        }
    }

    @Test
    fun `le repos respire vraiment — deux instants différents donnent deux poses`() {
        val repos = rigRobot(0L)
        val plusTard = rigRobot(1_800L) // demi-période de respiration
        val souffle0 = repos["body"] ?: error("body absent")
        val souffle1 = plusTard["body"] ?: error("body absent")
        val y0 = (souffle0.first() as TransfertSvg.Deplacer).y
        val y1 = (souffle1.first() as TransfertSvg.Deplacer).y
        assertTrue("la respiration ne bouge pas entre t=0 et t=1800", y0 != y1)
    }

    @Test
    fun `les autres personnages restent au repos statique pour l'instant`() {
        for (p in Personnage.entries) {
            if (p == Personnage.RobotLectura) continue
            assertTrue(
                "$p : rig inattendu (port 2b.2)",
                rigDuPersonnage(p, 1_000L).isEmpty(),
            )
        }
    }

    @Test
    fun `l'analyse du robot reste propre après l'index`() {
        val doc = documentRobot()
        assertTrue(
            "avertissements du robot : ${doc.avertissements}",
            doc.avertissements.isEmpty(),
        )
        assertTrue("index vide", doc.index.isNotEmpty())
    }
}
