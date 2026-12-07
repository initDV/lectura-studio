package io.github.initdv.lectura

import android.graphics.Bitmap
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Canvas
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.json.JSONObject
import java.io.File
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.system.measureTimeMillis

/**
 * Banc de mesures sur émulateur Android (job `emulateur` de la CI).
 *
 * Ce que le banc produit, toujours écrit dans `files/banc.json` (la CI
 * le transforme en annotations de run — les journaux ne sont pas
 * lisibles depuis l'extérieur) :
 *
 *  1. Rendus **repos** (t=0) et **pleine respiration** (t=850 ms, pic de
 *     souffle) des cinq lectrices, comparés pixel par pixel aux
 *     références générées depuis l'ancien Lectura v1.1.6 (mêmes SVG
 *     posés par rig.js). Le repos est asserté (≤6 %) ; le souffle est
 *     rapporté.
 *  2. **Écart d'ancrage manches/torse** : le point d'épaule de
 *     `bras-l/r` (pivot de rotation) doit suivre la cage du sweat.
 *     Mesuré avec le rig actuel (`ancrage_ecart_px`) et avec le
 *     comportement d'avant correction (`ancrage_ecart_avant_px` =
 *     rotations seules), à t=850 ms où la cage est non nulle.
 *  3. **Export de 2 secondes** (60 images @ 30 i/s,1080×1920, résolution
 *     courante `FormatExport`) : temps de rendu et d'encodage par
 *     image, puis contrôle du MP4 produit (durée, dimensions, nombre
 *     d'images, cadence, régularité des PTS, piste audio).
 */
@RunWith(AndroidJUnit4::class)
class BancEmulateurTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val lectrices = listOf("aicha", "charlotte", "doriane", "monique", "prisca")
    private val erreurs = mutableListOf<String>()
    private val resultats = JSONObject()

    @Test
    fun banc() {
        try {
            phaseReferences()
        } catch (e: Throwable) {
            erreurs += "references: ${e.javaClass.simpleName}: ${e.message}"
        }
        try {
            phaseAncrage()
        } catch (e: Throwable) {
            erreurs += "ancrage: ${e.javaClass.simpleName}: ${e.message}"
        }
        try {
            phaseExport()
        } catch (e: Throwable) {
            val diag = (e as? android.media.MediaCodec.CodecException)?.diagnosticInfo
            erreurs += "export: ${e.javaClass.simpleName}: ${e.message}" +
                (if (diag.isNullOrBlank()) "" else " [$diag]")
        }
        try {
            ecrireResultats()
        } catch (e: Throwable) {
            erreurs += "resultats: ${e.javaClass.simpleName}: ${e.message}"
        }
        if (erreurs.isNotEmpty()) {
            fail(erreurs.joinToString(" | "))
        }
    }

    // ------------------------------------------------------------ références

    private fun document(id: String): DocumentSvg {
        val source = CataloguePersonnages.svg[id] ?: error("source absente pour $id")
        return analyserDocumentSvg(source)
    }

    private fun reference(nom: String): DocumentSvg {
        val flux = instrumentation.context.assets.open("references/$nom.svg")
        return analyserDocumentSvg(flux.bufferedReader().readText())
    }

    private fun rendu(
        document: DocumentSvg,
        overrides: Map<String, List<TransfertSvg>>?,
        largeur: Int,
        hauteur: Int,
    ): ImageBitmap {
        val bitmap = ImageBitmap(largeur, hauteur)
        CanvasDrawScope().draw(
            density = Density(1f),
            layoutDirection = LayoutDirection.Ltr,
            canvas = Canvas(bitmap),
            size = Size(largeur.toFloat(), hauteur.toFloat()),
        ) {
            dessiner(document, overrides)
        }
        return bitmap
    }

    private fun pourcentDivergent(a: ImageBitmap, b: ImageBitmap): Double {
        val pa = a.toPixelMap()
        val pb = b.toPixelMap()
        var divergents = 0
        for (y in 0 until pa.height) {
            for (x in 0 until pa.width) {
                val ca = pa[x, y]
                val cb = pb[x, y]
                val ecart = maxOf(
                    kotlin.math.abs((ca.red - cb.red) * 255f),
                    kotlin.math.abs((ca.green - cb.green) * 255f),
                    kotlin.math.abs((ca.blue - cb.blue) * 255f),
                    kotlin.math.abs((ca.alpha - cb.alpha) * 255f),
                )
                if (ecart > 40f) divergents++
            }
        }
        return divergents * 100.0 / (pa.width * pa.height)
    }

    private fun phaseReferences() {
        val reposPct = JSONObject()
        val soufflePct = JSONObject()
        for (id in lectrices) {
            val doc = document(id)
            val lunettes = lunettesDuDocument(doc)

            val repos = rendu(doc, rigAicha(0L, lunettes), 202, 288)
            val refRepos = rendu(reference("$id-repos"), null, 202, 288)
            val pctRepos = pourcentDivergent(repos, refRepos)
            reposPct.put(id, arrondi(pctRepos))
            assertTrue(
                "$id : repos ${"%.2f".format(pctRepos)} % divergent (>6 %) — " +
                    "le rendu s'écarte de la référence v1.1.6",
                pctRepos <= 6.0,
            )

            val souffle = rendu(doc, rigAicha(850L, lunettes), 202, 288)
            val refSouffle = rendu(reference("$id-souffle"), null, 202, 288)
            val pctSouffle = pourcentDivergent(souffle, refSouffle)
            soufflePct.put(id, arrondi(pctSouffle))
        }
        resultats.put("comparaison_repos_pct", reposPct)
        resultats.put("comparaison_souffle_pct", soufflePct)

        // Deux images plein format pour lecture humaine (artefacts du run).
        val doc = document("aicha")
        val lunettes = lunettesDuDocument(doc)
        ecrirePng(rendu(doc, rigAicha(0L, lunettes), 1080, 1920), "banc-aicha-repos.png")
        ecrirePng(rendu(doc, rigAicha(850L, lunettes), 1080, 1920), "banc-aicha-souffle.png")
    }

    // --------------------------------------------------------------- ancrage

    /**
     * Applique une liste d'ops à un point : le point subit la liste de
     * droite à gauche (le dernier op est appliqué en premier), comme le
     * fait `withTransform` au dessin.
     */
    private fun appliquer(ops: List<TransfertSvg>, x: Float, y: Float): Pair<Float, Float> {
        var px = x
        var py = y
        for (op in ops.asReversed()) {
            when (op) {
                is TransfertSvg.Deplacer -> {
                    px += op.x
                    py += op.y
                }
                is TransfertSvg.Etirer -> {
                    px *= op.x
                    py *= op.y
                }
                is TransfertSvg.Tourner -> {
                    val r = Math.toRadians(op.degres.toDouble())
                    val dx = (px - op.pivotX).toDouble()
                    val dy = (py - op.pivotY).toDouble()
                    px = (dx * cos(r) - dy * sin(r) + op.pivotX).toFloat()
                    py = (dx * sin(r) + dy * cos(r) + op.pivotY).toFloat()
                }
                is TransfertSvg.Matrice -> {
                    val nx = op.a * px + op.c * py + op.e
                    val ny = op.b * px + op.d * py + op.f
                    px = nx
                    py = ny
                }
                is TransfertSvg.Cacher -> Unit
                is TransfertSvg.Tracer -> Unit // tracé, pas géométrie de repère
                is TransfertSvg.Opaquer -> Unit // opacité, pas géométrie de repère
            }
        }
        return px to py
    }

    private fun phaseAncrage() {
        val doc = document("aicha")
        val rig = rigAicha(850L, lunettesDuDocument(doc))
        val sweat = checkNotNull(rig["sweat"]) { "sweat absent" }
        // Avant correction : les bras ne recevaient que la rotation de
        // geste (aucune au repos) — on rejoue ce comportement.
        fun ancien(ops: List<TransfertSvg>): List<TransfertSvg> =
            ops.filter { it is TransfertSvg.Tourner }

        var pireAvant = 0.0
        var pireApres = 0.0
        for ((cote, pivot) in listOf("l" to (-22.5f to 35f), "r" to (22.5f to 35f))) {
            // Avant correction : pas d'entrée du tout au repos (aucune
            // opération n'était posée sur les bras hors geste).
            val bras = rig["bras-$cote"] ?: emptyList()
            val (sx, sy) = appliquer(sweat, pivot.first, pivot.second)
            val (ax, ay) = appliquer(bras, pivot.first, pivot.second)
            val (vx, vy) = appliquer(ancien(bras), pivot.first, pivot.second)
            pireApres = maxOf(pireApres, hypot((ax - sx).toDouble(), (ay - sy).toDouble()))
            pireAvant = maxOf(pireAvant, hypot((vx - sx).toDouble(), (vy - sy).toDouble()))
        }
        resultats.put("ancrage_ecart_avant_px", arrondi(pireAvant))
        resultats.put("ancrage_ecart_px", arrondi(pireApres))
        // Critère du guide (étape manches) : écart nul après correction.
        // `pireAvant` rejoue le comportement d'avant (rotations seules)
        // et reste rapporté dans le JSON pour le avant/après.
        assertTrue(
            "écart d'ancrage manches/torse = ${"%.3f".format(pireApres)} px " +
                "(attendu ≤0,05 ; avant correction : ${"%.3f".format(pireAvant)} px)",
            pireApres <= 0.05,
        )
    }

    // ---------------------------------------------------------------- export

    private fun phaseExport() {
        val larg = FormatExport.LARGEUR
        val haut = FormatExport.HAUTEUR
        val ips = FormatExport.IMAGES_PAR_SECONDE
        val frames = 60 // 2 secondes à30 i/s
        val doc = document("aicha")
        val lunettes = lunettesDuDocument(doc)

        // Image de chauffe (JIT) hors mesure.
        rendu(doc, rigAicha(0L, lunettes), larg, haut)

        // Séquence PARESSEUSE : l'encodeur consomme une trame à la fois
        // (une RGBA de1080×1920 =8 Mo — en tenir60 ferait60×8 Mo = OOM).
        var renduMs = 0L
        var rendus = 0
        val images = (0 until frames).asSequence().map { i ->
            val t = i * 1000L / ips
            var image: ImageBitmap? = null
            val d = measureTimeMillis {
                image = rendu(doc, rigAicha(t, lunettes), larg, haut)
            }
            renduMs += d
            rendus++
            Encodeur.Image(larg, haut, extraireRgba(image!!))
        }

        val fichier = File(context.filesDir, "banc-export.mp4")
        if (fichier.exists()) fichier.delete()
        val encodeur = encodeurDeLaPlateforme()
        // Marqueurs d'étape : si l'encodeur échoue, le JSON écrit à la
        // fin indique où s'est arrêtée la phase.
        resultats.put("export_etape", "avant_encode")
        // Le rendu est consommé à l'intérieur de l'encodeur (séquence
        // paresseuse) : le temps total contient les deux phases.
        var totalMs = 0L
        try {
            totalMs = measureTimeMillis {
                runBlocking {
                    encodeur.encoder(
                        images = images,
                        reglages = Encodeur.Reglages(larg, haut, ips),
                        destination = fichier.absolutePath,
                    )
                }
            }
        } catch (e: Throwable) {
            // Rendus déjà consommés avant l'échec : les rapporter quand
            // même (le timing n'existe que pendant la séquence).
            if (rendus > 0) {
                resultats.put("rendu_ms_par_image_partiel", arrondi(renduMs.toDouble() / rendus))
                resultats.put("rendus_effectues", rendus)
            }
            throw e
        }
        resultats.put("export_etape", "apres_encode")
        val encodageMs = totalMs - renduMs

        resultats.put("frames", frames)
        resultats.put("rendu_ms_par_image", arrondi(renduMs.toDouble() / frames))
        resultats.put("encodage_ms_par_image", arrondi(encodageMs.toDouble() / frames))
        resultats.put("export_total_ms", totalMs)
        resultats.put("mp4_octets", fichier.length())

        verifierMp4(fichier, larg, haut, frames, ips)
    }

    private fun verifierMp4(fichier: File, larg: Int, haut: Int, framesAttendues: Int, ips: Int) {
        assertTrue("MP4 absent (${fichier.length()} octets)", fichier.exists() && fichier.length() > 0)

        // Durée.
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(fichier.absolutePath)
            val duree = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: -1L
            resultats.put("mp4_duree_ms", duree)
            assertTrue("durée $duree ms (attendu ~2000 ±150)", duree in 1850L..2150L)
        } finally {
            retriever.release()
        }

        // Dimensions, nombre d'images, cadence, régularité des PTS,
        // présence d'une piste audio.
        val extracteur = MediaExtractor()
        try {
            extracteur.setDataSource(fichier.absolutePath)
            var piste = -1
            var audio = false
            var w = -1
            var h = -1
            for (i in 0 until extracteur.trackCount) {
                val format = extracteur.getTrackFormat(i)
                val mime = format.getString(MediaFormat.KEY_MIME) ?: continue
                if (mime.startsWith("video/")) {
                    piste = i
                    w = format.getInteger(MediaFormat.KEY_WIDTH)
                    h = format.getInteger(MediaFormat.KEY_HEIGHT)
                }
                if (mime.startsWith("audio/")) audio = true
            }
            resultats.put("mp4_piste_audio", audio)
            assertTrue("piste vidéo absente", piste >= 0)
            resultats.put("mp4_largeur", w)
            resultats.put("mp4_hauteur", h)
            assertTrue("dimensions ${w}×$h (attendu $larg×$haut)", w == larg && h == haut)

            extracteur.selectTrack(piste)
            val tampon = java.nio.ByteBuffer.allocate(16 * 1024 * 1024)
            val pts = mutableListOf<Long>()
            if (extracteur.readSampleData(tampon, 0) >= 0) {
                pts += extracteur.sampleTime
                while (extracteur.advance()) pts += extracteur.sampleTime
            }
            val images = pts.size
            resultats.put("mp4_images", images)
            assertTrue(
                "$images images (attendu $framesAttendues ±2)",
                images in (framesAttendues - 2)..(framesAttendues + 2),
            )

            if (images >= 2) {
                val premier = pts.first()
                val dernier = pts.last()
                val span = (dernier - premier) / 1e6
                val fps = (images - 1) / span
                val intervalles = (1 until images).map { (pts[it] - pts[it - 1]) / 1000.0 }
                val tries = intervalles.sorted()
                val p95 = tries[((tries.size - 1) * 0.95).toInt()]
                val max = tries.last()
                resultats.put("mp4_fps", arrondi(fps))
                resultats.put("mp4_p95_ms", arrondi(p95))
                resultats.put("mp4_max_ms", arrondi(max))
                assertTrue("cadence ${"%.2f".format(fps)} i/s (attendu29–31)", fps in 29.0..31.0)
                assertTrue("p95 des intervalles ${"%.1f".format(p95)} ms (attendu ≤37)", p95 <= 37.0)
                assertTrue("max des intervalles ${"%.1f".format(max)} ms (attendu ≤70)", max <= 70.0)
            }
        } finally {
            extracteur.release()
        }
    }

    // -------------------------------------------------------------- sorties

    private fun arrondi(v: Double): Double = kotlin.math.round(v * 100.0) / 100.0

    private fun ecrirePng(image: ImageBitmap, nom: String) {
        val bitmap: Bitmap = image.asAndroidBitmap()
        File(context.filesDir, nom).outputStream().use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    private fun ecrireResultats() {
        resultats.put("erreurs", org.json.JSONArray(erreurs))
        File(context.filesDir, "banc.json").writeText(resultats.toString(2))
    }
}
