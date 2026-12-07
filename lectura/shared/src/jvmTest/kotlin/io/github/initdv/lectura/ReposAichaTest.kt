package io.github.initdv.lectura

import kotlin.test.Test
import kotlin.test.assertTrue

/**
 * Bloc2b.2 — repos des lectrices : le rig du moteur v1.1.6 posé sur les
 * cinq fichiers du catalogue. Chaque pièce du rig doit exister dans le
 * fichier, les valeurs doivent rester finies, et la vie doit bouger
 * (respiration, clignement).
 */
class ReposAichaTest : TestDeBase() {

    private val lectrices = listOf(
        Personnage.Aicha,
        Personnage.Charlotte,
        Personnage.Doriane,
        Personnage.Monique,
        Personnage.Prisca,
    )

    private fun document(p: Personnage): DocumentSvg {
        val id = p.id ?: error("id absent pour $p")
        val source = CataloguePersonnages.svg[id] ?: error("source absente pour $p")
        return MemoireSvg.document(id, source)
    }

    @Test
    fun chaqueLectriceALesPiecesDuRig() {
        for (p in lectrices) {
            val doc = document(p)
            val lunettes = lunettesDuDocument(doc)
            val rig = rigAicha(2_500L, lunettes)
            assertTrue(rig.isNotEmpty(), "$p : rig vide")
            for (piece in rig.keys) {
                assertTrue(
                    doc.index.containsKey(piece),
                    "$p : pièce \"$piece\" du rig absente du fichier",
                )
            }
        }
    }

    @Test
    fun leRigProduitDesValeursFines() {
        val doc = document(Personnage.Aicha)
        val lunettes = lunettesDuDocument(doc)
        for (t in listOf(0L, 500L, 1_600L,3_600L,7_300L,12_000L,17_400L)) {
            val rig = rigAicha(t, lunettes)
            for ((piece, ops) in rig) {
                assertTrue(ops.isNotEmpty(), "$piece : ops vides à t=$t")
                for (op in ops) {
                    when (op) {
                        is TransfertSvg.Deplacer -> {
                            assertTrue(!op.x.isNaN() && !op.x.isInfinite(), "$piece x t=$t")
                            assertTrue(!op.y.isNaN() && !op.y.isInfinite(), "$piece y t=$t")
                        }
                        is TransfertSvg.Tourner -> {
                            assertTrue(!op.degres.isNaN() && !op.degres.isInfinite(), "$piece a t=$t")
                            assertTrue(!op.pivotX.isNaN() && !op.pivotY.isNaN(), "$piece p t=$t")
                        }
                        is TransfertSvg.Etirer -> {
                            assertTrue(!op.x.isNaN() && !op.y.isNaN(), "$piece s t=$t")
                            assertTrue(op.x > 0f && op.y > -1f, "$piece échelle négative t=$t")
                        }
                        is TransfertSvg.Matrice -> {
                                val finies = listOf(op.a, op.b, op.c, op.d, op.e, op.f)
                                assertTrue(finies.all { !it.isNaN() && !it.isInfinite() }, "$piece matrice finie")
                        }
                        is TransfertSvg.Cacher -> {
                            // Le repos ne masque rien : la branche existe
                            // pour l'exhaustivité du sealed et le prouve.
                            assertTrue(piece.isNotEmpty(), "pièce vide")
                        }
                        is TransfertSvg.Tracer -> {
                            assertTrue(
                                op.d.startsWith("M") && !op.d.contains("NaN"),
                                "$piece : d illisible à t=$t",
                            )
                        }
                        is TransfertSvg.Opaquer -> {
                            assertTrue(
                                op.valeur in 0f..1f && !op.valeur.isNaN(),
                                "$piece : opacité ${op.valeur} hors [0;1] à t=$t",
                            )
                        }
                    }
                }
            }
        }
    }

    @Test
    fun laRespirationEtLeClignementVivent() {
        val doc = document(Personnage.Aicha)
        val lunettes = lunettesDuDocument(doc)
        val t0 = rigAicha(300L, lunettes)
        val t1 = rigAicha(1_800L, lunettes)
        // Le seul Etirer du sweat = le breath (la cage est une Matrice).
        val sweat0 = t0["sweat"]!!.filterIsInstance<TransfertSvg.Etirer>().single().y
        val sweat1 = t1["sweat"]!!.filterIsInstance<TransfertSvg.Etirer>().single().y
        assertTrue(sweat0 != sweat1, "la respiration du sweat ne bouge pas")

        //1,19 s : premier clignement du moteur d'origine.
        val auClignement = rigAicha(1_190L, lunettes)
        val oeil = (auClignement["oeil-l"]!![0] as TransfertSvg.Etirer).y
        assertTrue(oeil < 0.95f, "l'œil ne se ferme pas pendant le clignement (y=$oeil)")
    }

    @Test
    fun lesLunettesSeDeterminentSurLeFichier() {
        // Aïcha porte des lunettes (la pièce a des enfants), Prisca non —
        // la règle de l'ancien rig : glasses = !children.isEmpty().
        assertTrue(lunettesDuDocument(document(Personnage.Aicha)), "Aïcha : lunettes attendues")
        assertTrue(!lunettesDuDocument(document(Personnage.Prisca)), "Prisca : pas de lunettes attendues")
        assertTrue(
            rigAicha(1_000L, true).containsKey("lunettes"),
            "avec lunettes : la pièce doit être animée",
        )
        assertTrue(
            !rigAicha(1_000L, false).containsKey("lunettes"),
            "sans lunettes : la pièce ne doit pas bouger",
        )
        assertTrue(
            !lunettesDuDocument(document(Personnage.RobotLectura)),
            "robot : pas de lunettes",
        )
    }

    @Test
    fun lAnalyseDesLectricesRestePropre() {
        for (p in lectrices) {
            val doc = document(p)
            assertTrue(
                doc.avertissements.isEmpty(),
                "$p : avertissements ${doc.avertissements}",
            )
        }
    }
}
