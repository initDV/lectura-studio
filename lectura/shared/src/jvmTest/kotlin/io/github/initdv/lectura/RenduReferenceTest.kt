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

    @Test
    fun leSouffleDesManchesSuitLaCage() {
        // Pleine respiration (t=850 ms, pic de souffle) : les manches
        // doivent suivre la cage + le souffle du buste, comme dans
        // l'ancien moteur (AichaRig.sleeve / rig.js priseHanche).
        // Avant correction des manches :8,33 % au pire.
        val ecarts = mutableListOf<String>()
        for (id in lectrices) {
            val doc = document(id)
            val ref = reference(id, "souffle")
            val rig = rigAicha(850L, lunettesDuDocument(doc))
            val ici = rendu(doc, rig)
            val la = rendu(ref, null)
            val pourcent = pourcentDivergent(ici, la)
            println("souffle $id : ${"%.2f".format(pourcent)} % de pixels divergents")
            assertTrue(
                pourcent <= tolerancePourcent,
                "$id : ${"%.2f".format(pourcent)} % de pixels divergents " +
                    "(tolérance $tolerancePourcent %) à pleine respiration — " +
                    "les manches ne suivent pas la cage comme en v1.1.6",
            )
            ecarts += "$id=$pourcent"
        }
        assertTrue(ecarts.size == lectrices.size, "comparaison incomplète")
    }

    /**
     * DIAGNOSTIC TEMPORAIRE (étape manches) : compare pièce par pièce
     * le rendu du souffle contre la référence v1.1.6, en masquant tout
     * sauf la pièce (et sa chaîne d'ancêtres, pour garder le repère).
     * Échoue volontairement avec le tableau complet — les journaux CI
     * étant inaccessibles, le message d'assertion est le seul canal.
     */
    @Test
    fun diagnosticTemporairePiecesDuSouffle() {
        val doc = document("aicha")
        val ref = reference("aicha", "souffle")
        val rig = rigAicha(850L, lunettesDuDocument(doc))
        val ids = (doc.index.keys + ref.index.keys).sorted()
        val rapport = mutableListOf<String>()
        for (piece in ids) {
            val gardeNotre = chemin(doc.racine, piece) ?: continue
            val gardeRef = chemin(ref.racine, piece) ?: continue
            val notre = ids.associateWith { id ->
                if (id in gardeNotre) rig[id] ?: emptyList()
                else listOf(TransfertSvg.Cacher)
            }
            val laRef = ids.associateWith { id ->
                if (id in gardeRef) emptyList() else listOf(TransfertSvg.Cacher)
            }
            val pct = pourcentDivergent(rendu(doc, notre), rendu(ref, laRef))
            if (pct >0.01) rapport += "$piece=${"%.3f".format(pct)}"
        }
        assertTrue(false, "souffle par pièce : ${rapport.joinToString(", ")}")
    }

    /** Chemin (ids) de la racine jusqu'au nœud portant [cible], ou null. */
    private fun chemin(noeud: NoeudSvg, cible: String, prefixe: List<String> = emptyList()): List<String>? {
        val ici = if (noeud.id != null) prefixe + noeud.id!! else prefixe
        if (noeud.id == cible) return ici
        if (noeud is NoeudSvg.Groupe) {
            for (enfant in noeud.enfants) {
                chemin(enfant, cible, ici)?.let { return it }
            }
        }
        return null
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
