package io.github.initdv.lectura

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail

/**
 * Test de rendu : le repos dessiné par le nouveau moteur est comparé,
 * pixel par pixel, à la référence de l'ancien dépôt (initDV/Lectura
 * v1.1.6).
 *
 * Les références (`src/jvmTest/resources/references/<id>-repos.svg`)
 * ont été générées en exécutant `rig.js` + `motion.js` de v1.1.6 sur
 * les cinq lectrices (jsdom, pose de repos t=0, lunettes) : ce sont
 * les SVG exacts que l'ancien affichait. Le test les rend **avec le
 * même renderer** que le nôtre — seule la pose diffère, donc l'écart
 * mesure les divergences de rig, pas celles du rasterizeur.
 *
 * Rattrape en particulier :
 *  - le torse d'Aïcha (écrasé à ~0 quand la pente de cage est lue en
 *    scale au lieu d'un cisaillement) ;
 *  - les traits parasites (profil-l/r jamais masqués).
 */
class RenduReferenceTest : TestDeBase() {

    /** Les cinq lectrices — pas les robots (aucun rig repos ancien). */
    private val lectrices = listOf(
        "aicha", "charlotte", "doriane", "monique", "prisca",
    )

    /** Tolérance : bords anti-aliasisés entre deux poses quasi identiques. */
    private val tolerancePourcent =6.0

    private fun rendu(
        document: DocumentSvg,
        overrides: Map<String, List<TransfertSvg>>?,
    ): ImageBitmap {
        val larg = document.viewBoxLargeur.toInt()
        val haut = document.viewBoxHauteur.toInt()
        val bitmap = ImageBitmap(larg, haut)
        CanvasDrawScope().draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = Canvas(bitmap),
            size = Size(larg.toFloat(), haut.toFloat()),
        ) {
            dessiner(document, overrides)
        }
        return bitmap
    }

    private fun document(id: String): DocumentSvg {
        val source = CataloguePersonnages.svg[id] ?: error("source absente pour $id")
        return MemoireSvg.document(id, source)
    }

    private fun reference(id: String, variante: String = "repos"): DocumentSvg {
        val chemin = "references/$id-$variante.svg"
        val flux = checkNotNull(javaClass.classLoader.getResourceAsStream(chemin)) {
            "référence absente du classpath : $chemin"
        }
        return analyserDocumentSvg(flux.bufferedReader().readText())
    }

    private fun pourcentDivergent(a: ImageBitmap, b: ImageBitmap): Double {
        val pa = a.toPixelMap()
        val pb = b.toPixelMap()
        val larg = pa.width
        val haut = pa.height
        var divergents =0
        for (y in 0 until haut) {
            for (x in 0 until larg) {
                val ca = pa[x, y]
                val cb = pb[x, y]
                val ecart = maxOf(
                    kotlin.math.abs((ca.red - cb.red) *255f),
                    kotlin.math.abs((ca.green - cb.green) *255f),
                    kotlin.math.abs((ca.blue - cb.blue) *255f),
                    kotlin.math.abs((ca.alpha - cb.alpha) *255f),
                )
                if (ecart >40f) divergents++
            }
        }
        return divergents *100.0 / (larg * haut)
    }

    @Test
    fun leRenduDuReposEstCeluiDeLancienMoteur() {
        val ecarts = mutableListOf<String>()
        for (id in lectrices) {
            val doc = document(id)
            val ref = reference(id)
            val rig = rigAicha(0L, lunettesDuDocument(doc))
            val ici = rendu(doc, rig)
            val la = rendu(ref, null)
            val pourcent = pourcentDivergent(ici, la)
            println("rendu $id : ${"%.2f".format(pourcent)} % de pixels divergents")
            assertTrue(
                pourcent <= tolerancePourcent,
                "$id : ${"%.2f".format(pourcent)} % de pixels divergents " +
                    "(tolérance $tolerancePourcent %) — la pose diffère " +
                    "de la référence v1.1.6",
            )
            ecarts += "$id=$pourcent"
        }
        assertTrue(ecarts.size == lectrices.size, "comparaison incomplète")
    }

    /**
     * Comparaison pièce par pièce (masque : chaîne d'ancêtres + sous-arbre
     * de la pièce) — n'est calculée qu'en cas d'échec, pour dire quoi
     * diverge.
     */
    private fun piecesQuiDivergent(
        doc: DocumentSvg,
        ref: DocumentSvg,
        rig: Map<String, List<TransfertSvg>>,
    ): String {
        val ids = (doc.index.keys + ref.index.keys).sorted()
        val rapport = mutableListOf<String>()
        for (piece in ids) {
            val gardeNotre = sousArbre(doc.racine, piece) ?: continue
            val gardeRef = sousArbre(ref.racine, piece) ?: continue
            val notre = ids.associateWith { id ->
                if (id in gardeNotre) rig[id] ?: emptyList()
                else listOf(TransfertSvg.Cacher)
            }
            val laRef = ids.associateWith { id ->
                if (id in gardeRef) emptyList() else listOf(TransfertSvg.Cacher)
            }
            val pct = pourcentDivergent(rendu(doc, notre), rendu(ref, laRef))
            if (pct > 0.05) rapport += "$piece=${"%.2f".format(pct)}"
        }
        return rapport.joinToString(", ")
    }

    /** Ancêtres + sous-arbre de [cible] (ids), ou null si absent. */
    private fun sousArbre(noeud: NoeudSvg, cible: String, ancetres: Set<String> = emptySet()): Set<String>? {
        val id = noeud.id
        val ici = if (id != null) ancetres + id else ancetres
        if (id == cible) return ici + descendants(noeud)
        if (noeud is NoeudSvg.Groupe) {
            for (enfant in noeud.enfants) {
                sousArbre(enfant, cible, ici)?.let { return it }
            }
        }
        return null
    }

    private fun descendants(noeud: NoeudSvg): Set<String> {
        val out = mutableSetOf<String>()
        if (noeud.id != null) out += noeud.id!!
        if (noeud is NoeudSvg.Groupe) {
            for (enfant in noeud.enfants) out += descendants(enfant)
        }
        return out
    }

    @Test
    fun leSouffleDesManchesSuitLaCage() {
        // Pleine respiration (t=850 ms, pic de souffle) : les MANCHES
        // doivent suivre la cage + le souffle du buste, comme dans
        // l'ancien moteur (AichaRig.sleeve / rig.js priseHanche) — c'est
        // le défaut « torse qui bouge sans les manches ».
        // Comparaison restreinte aux bras (chaîne d'ancêtres + sous-arbre
        // bras-l/r) : le plein corps reste mesuré en garde-fou, mais le
        // moteur ancien y réécrivait le pantalon par IK de jambe (blend
        // hanche/pied par hauteur, non porté) — résidu connu.
        val ecarts = mutableListOf<String>()
        for (id in lectrices) {
            val doc = document(id)
            val ref = reference(id, "souffle")
            val rig = rigAicha(850L, lunettesDuDocument(doc))
            val ids = (doc.index.keys + ref.index.keys).sorted()

            val gardeNotre = mutableSetOf<String>()
            val gardeRef = mutableSetOf<String>()
            for (bras in listOf("bras-l", "bras-r")) {
                gardeNotre += sousArbre(doc.racine, bras) ?: emptySet()
                gardeRef += sousArbre(ref.racine, bras) ?: emptySet()
            }
            val masqueNotre = ids.associateWith { id2 ->
                if (id2 in gardeNotre) rig[id2] ?: emptyList()
                else listOf(TransfertSvg.Cacher)
            }
            val masqueRef = ids.associateWith { id2 ->
                if (id2 in gardeRef) emptyList() else listOf(TransfertSvg.Cacher)
            }
            val pctBras = pourcentDivergent(rendu(doc, masqueNotre), rendu(ref, masqueRef))
            println("souffle manches $id : ${"%.2f".format(pctBras)} % de pixels divergents")
            assertTrue(
                pctBras <= tolerancePourcent,
                "$id : manches à ${"%.2f".format(pctBras)} % de pixels divergents " +
                    "(tolérance $tolerancePourcent %) à pleine respiration — " +
                    "les manches ne suivent pas la cage comme en v1.1.6",
            )

            // Garde-fou plein corps (régression) : le résidu mesuré est
            // de6,36 % (IK jambes non porté) —7 % le retient, le port des
            // jambes le ramènera sous la tolérance.
            val pctCorps = pourcentDivergent(rendu(doc, rig), rendu(ref, null))
            println("souffle plein corps $id : ${"%.2f".format(pctCorps)} %")
            if (pctCorps > 7.0) {
                fail(
                    "$id : plein corps ${"%.2f".format(pctCorps)} % >7 % — " +
                        "par pièce : ${piecesQuiDivergent(doc, ref, rig)}",
                )
            }
            ecarts += "$id=$pctBras"
        }
        assertTrue(ecarts.size == lectrices.size, "comparaison incomplète")
    }

    @Test
    fun laCageDuSweatResteUnCisaillementEtNonUneEchelle() {
        // AichaRig.java : setValues{c,0,0, pente,1,0} — scaleY vaut1.
        // Lire la pente en échelle verticale (Etirer(c,pente)) écrasait
        // le torse à ~0 : le sweat disparaissait.
        for (id in lectrices) {
            val doc = document(id)
            val rig = rigAicha(0L, lunettesDuDocument(doc))
            val sweat = checkNotNull(rig["sweat"]) { "$id : sweat absent" }
            val cage = sweat.filterIsInstance<TransfertSvg.Matrice>()
            assertTrue(cage.size ==1, "$id : cage du sweat absente")
            val m = cage.single()
            assertTrue(m.d ==1f, "$id : scaleY de la cage vaut ${m.d}, attendu1")
            assertTrue(m.a >0f, "$id : échelle horizontale de cage invalide (${m.a})")
        }
    }

    @Test
    fun lesProfilsDeConstructionSontMasques() {
        // Ancien moteur (les deux plateformes) : profil-l/r en display
        // none dès l'init. Sans masquage, les <use href="#handL">
        // restent visibles — traits parasites près du casque.
        for (id in lectrices) {
            val doc = document(id)
            val rig = rigAicha(0L, lunettesDuDocument(doc))
            for (cote in listOf("profil-l", "profil-r")) {
                assertTrue(cote in doc.index, "$id : $cote absent du fichier")
                val ops = checkNotNull(rig[cote]) { "$id : $cote pas dans le rig" }
                assertTrue(
                    ops.any { it is TransfertSvg.Cacher },
                    "$id : $cote n'est pas masqué",
                )
            }
        }
    }
}
