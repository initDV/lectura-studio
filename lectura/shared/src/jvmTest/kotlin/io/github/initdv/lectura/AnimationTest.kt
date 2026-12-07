package io.github.initdv.lectura

import kotlin.test.Test
import kotlin.test.assertTrue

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
    fun indexDuRobotContientToutesLesPiecesDuRig() {
        val doc = documentRobot()
        val id = Personnage.RobotLectura.id ?: error("id robot absent")
        val rig = rigRobot(0L)
        assertTrue(rig.isNotEmpty(), "le rig n'est pas vide")
        for (piece in rig.keys) {
            assertTrue(
                doc.index.containsKey(piece),
                "pièce \"$piece\" du rig absente de l'index du robot ($id)",
            )
        }
    }

    @Test
    fun rigRobotProduitDesOperationsFines() {
        for (t in listOf(0L, 400L, 1_600L, 3_600L, 7_300L, 12_000L)) {
            val rig = rigRobot(t)
            for ((piece, ops) in rig) {
                assertTrue(ops.isNotEmpty(), "$piece : ops vides à t=$t")
                for (op in ops) {
                    when (op) {
                        is TransfertSvg.Deplacer -> {
                            assertTrue(!op.x.isNaN() && !op.x.isInfinite(), "$piece x fini à t=$t")
                            assertTrue(!op.y.isNaN() && !op.y.isInfinite(), "$piece y fini à t=$t")
                        }
                        is TransfertSvg.Tourner -> {
                            assertTrue(!op.degres.isNaN() && !op.degres.isInfinite(), "$piece angle fini à t=$t")
                            assertTrue(!op.pivotX.isNaN() && !op.pivotY.isNaN(), "$piece pivots finis à t=$t")
                        }
                        is TransfertSvg.Etirer -> {
                            assertTrue(!op.x.isNaN() && !op.y.isNaN(), "$piece échelle finie à t=$t")
                        }
                        is TransfertSvg.Matrice -> {
                                val finies = listOf(op.a, op.b, op.c, op.d, op.e, op.f)
                                assertTrue(finies.all { !it.isNaN() && !it.isInfinite() }, "$piece matrice finie")
                        }
                        is TransfertSvg.Cacher -> {
                            // Masquage sans géométrie : le robot n'en
                            // produit pas, mais le when doit rester
                            // exhaustif face au sealed complet.
                            assertTrue(piece.isNotEmpty(), "pièce vide")
                        }
                        is TransfertSvg.Tracer -> {
                            // Tracé réécrit : le robot n'en produit pas
                            // (mêmes raisons que Cacher).
                            assertTrue(op.d.startsWith("M"), "$piece : d illisible")
                        }
                        is TransfertSvg.Opaquer -> {
                            assertTrue(
                                op.valeur in 0f..1f && !op.valeur.isNaN(),
                                "$piece : opacité ${op.valeur} hors [0;1]",
                            )
                        }
                    }
                }
            }
        }
    }

    @Test
    fun laRespirationBougeEntreDeuxInstants() {
        val repos = rigRobot(0L)
        val plusTard = rigRobot(1_800L) // demi-période de respiration
        val souffle0 = repos["body"] ?: error("body absent")
        val souffle1 = plusTard["body"] ?: error("body absent")
        val y0 = (souffle0.first() as TransfertSvg.Deplacer).y
        val y1 = (souffle1.first() as TransfertSvg.Deplacer).y
        assertTrue(y0 != y1, "la respiration ne bouge pas entre t=0 et t=1800")
    }

    @Test
    fun robotRougeRecoitLeMemeRigRobot() {
        val rig = rigDuPersonnage(Personnage.RobotRouge,1_000L)
        assertTrue(rig.isNotEmpty(), "robot rouge : rig vide")
        assertTrue(rig.containsKey("body"), "robot rouge : body absent")
    }

    @Test
    fun lAnalyseDuRobotRestePropre() {
        val doc = documentRobot()
        assertTrue(
            doc.avertissements.isEmpty(),
            "avertissements du robot : ${doc.avertissements}",
        )
        assertTrue(doc.index.isNotEmpty(), "index vide")
    }
}
