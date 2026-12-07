package io.github.initdv.lectura

import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.PathMeasure
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.junit.runner.RunWith
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.File
import kotlin.math.hypot
import kotlin.system.measureTimeMillis

/**
 * Banc de mesures sur émulateur Android (job `emulateur` de la CI).
 *
 * Le dessin Android passe par **l'ancien moteur Java v1.1.6** (copié tel
 * quel dans androidMain) : ce banc le pilote directement (`Svg`,
 * `AichaRig`, `AichaMotion`) sur les fichiers des assets.
 *
 * Ce que le banc produit, toujours écrit dans `files/banc.json` (la CI
 * le transforme en annotations de run — les journaux ne sont pas
 * lisibles depuis l'extérieur) :
 *
 *  1. **Rendus repos** (wait=0) et **souffle** (wait=850 ms) des cinq
 *     lectrices, comparés pixel par pixel aux références v1.1.6
 *     (`references/<id>-repos|souffle.svg`). Repos asserté ≤6 % ;
 *     souffle rapporté.
 *  2. **Liaisons du cycle de17,4 s** : pour chacune des cinq
 *     lectrices à **20 instants** couvrant le cycle (`wait` de0 à
 *     17400 ms) —
 *     - **mains collées au poignet** : distance entre la position de
 *       la main (translation du nœud `poignet-l/r`, là où le rig pose
 *       `hand`) et le tracé de la manche correspondante (l'extrémité
 *       de l'avant-bras dessiné), en pixels ;
 *     - **pieds liés à la hanche** : chaîne hanche–genou–cheville de
 *       `AichaGeometry.legs` — longueurs d'os constantes et distance
 *       hanche–cheville dans la portée de la jambe (`reachable`).
 *  3. **Export de 2 secondes** (60 images @30 i/s,1080×1920, FormatExport)
 *     rendu par le moteur Java : temps de rendu et d'encodage par
 *     image, puis contrôle du MP4 (durée, dimensions, images, cadence,
 *     régularité des PTS, piste audio).
 */
@RunWith(AndroidJUnit4::class)
class BancEmulateurTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val lectrices = listOf("aicha", "charlotte", "doriane", "monique", "prisca")
    private val erreurs = mutableListOf<String>()
    private val resultats = JSONObject()

    /** Une instance de moteur par personnage (Svg mutable, repassé à chaque frame). */
    private val moteurs = mutableMapOf<String, Moteur>()

    @Test
    fun banc() {
        try {
            phaseReferences()
        } catch (e: Throwable) {
            erreurs += "references: ${e.javaClass.simpleName}: ${e.message}"
        }
        try {
            phaseLiaisons()
        } catch (e: Throwable) {
            erreurs += "liaisons: ${e.javaClass.simpleName}: ${e.message}"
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

    // ------------------------------------------------------ moteur ancien

    private class Moteur(val svg: Svg, val rig: AichaRig, val visages: AichaMotion.Visages)

    private fun moteur(id: String): Moteur = moteurs.getOrPut(id) {
        val svg = Svg(context.assets.open("characters/$id.svg"))
        val fiche = JSONObject(
            context.assets.open("characters/$id.json").readBytes().decodeToString(),
        )
        val ancre = AichaGeometry.HipAnchor.read(fiche.optJSONArray("appuiHanche"))
        val visages = runCatching {
            val json = JSONObject(
                context.assets.open("expressions.json").readBytes().decodeToString(),
            )
            AichaMotion.Visages(json.optJSONObject("visages") ?: JSONObject())
        }.getOrDefault(AichaMotion.Visages(JSONObject()))
        Moteur(svg, AichaRig(svg, ancre), visages)
    }

    /** Pose de repos à l'instant `waitMs` du cycle, dessinée dans un bitmap. */
    private fun renduMoteur(id: String, waitMs: Double, larg: Int, haut: Int): ImageBitmap {
        val m = moteur(id)
        val pose = AichaMotion.pose(
            AichaMotion.REST,
            0.0,
            1.0,
            false,
            "",
            AichaMotion.REST_MOUTH,
            waitMs,
            m.rig.glasses,
            m.visages,
        )
        m.rig.draw(pose, waitMs / 1000.0)
        val bmp = Bitmap.createBitmap(larg, haut, Bitmap.Config.ARGB_8888)
        m.svg.fit(android.graphics.Canvas(bmp), 0f, 0f, larg.toFloat(), haut.toFloat(), false)
        return bmp.asImageBitmap()
    }

    private fun reference(nom: String): ImageBitmap {
        val flux = instrumentation.context.assets.open("references/$nom.svg")
        val svg = Svg(ByteArrayInputStream(flux.readBytes()))
        val bmp = Bitmap.createBitmap(202, 288, Bitmap.Config.ARGB_8888)
        svg.fit(android.graphics.Canvas(bmp), 0f, 0f, 202f, 288f, false)
        return bmp.asImageBitmap()
    }

    // ------------------------------------------------------------ références

    private fun phaseReferences() {
        val reposPct = JSONObject()
        val soufflePct = JSONObject()
        for (id in lectrices) {
            val repos = renduMoteur(id, 0.0, 202, 288)
            val refRepos = reference("$id-repos")
            val pctRepos = pourcentDivergent(repos, refRepos)
            reposPct.put(id, arrondi(pctRepos))
            assertTrue(
                "$id : repos ${"%.2f".format(pctRepos)} % divergent (>6 %) — " +
                    "le moteur v1.1.6 s'écarte de la référence",
                pctRepos <= 6.0,
            )

            val souffle = renduMoteur(id, 850.0, 202, 288)
            val refSouffle = reference("$id-souffle")
            val pctSouffle = pourcentDivergent(souffle, refSouffle)
            soufflePct.put(id, arrondi(pctSouffle))
        }
        resultats.put("comparaison_repos_pct", reposPct)
        resultats.put("comparaison_souffle_pct", soufflePct)

        // Deux images plein format pour lecture humaine (artefacts du run).
        ecrirePng(renduMoteur("aicha", 0.0, 1080, 1920), "banc-aicha-repos.png")
        ecrirePng(renduMoteur("aicha", 850.0, 1080, 1920), "banc-aicha-souffle.png")
    }

    // -------------------------------------------------------------- liaisons

    /**
     * Mesures sur le cycle de17,4 s : mains au poignet, pieds liés à la
     * hanche — cinq lectrices,20 instants, tout est rapporté dans
     * `banc.json`, les assertions portent sur le pire cas.
     */
    private fun phaseLiaisons() {
        val instants = (0 until 20).map { it * 17400.0 / 19.0 }
        var pireMain = 0.0
        var pireMainQui = ""
        var pireVarOs = 0.0
        var pireVarOsQui = ""
        var pirePortee = 0.0
        var pirePorteeQui = ""
        var inatteignables = 0
        val mainParLectrice = JSONObject()
        val jambeParLectrice = JSONObject()

        for (id in lectrices) {
            val m = moteur(id)
            var maxMain = 0.0
            var maxMainQui = ""
            var maxVarOs = 0.0
            var maxPortee = 0.0
            var porteeMin = Double.MAX_VALUE
            var porteeMax = 0.0

            for (wait in instants) {
                val pose = AichaMotion.pose(
                    AichaMotion.REST, 0.0, 1.0, false, "",
                    AichaMotion.REST_MOUTH, wait, m.rig.glasses, m.visages,
                )
                m.rig.draw(pose, wait / 1000.0)

                // --- mains collées au poignet -----------------------------
                for (cote in listOf("l", "r")) {
                    val poignet = checkNotNull(m.svg.get("poignet-$cote")) {
                        "$id : nœud poignet-$cote absent"
                    }
                    val manche = checkNotNull(m.svg.get("bras-$cote")) {
                        "$id : nœud bras-$cote absent"
                    }
                    val monde = matriceMonde(poignet)
                    val main = FloatArray(2)
                    monde.mapPoints(main)
                    val distance = distanceAuTracé(manche, main[0], main[1])
                    if (distance > maxMain) {
                        maxMain = distance
                        maxMainQui = "$id $cote wait=${"%.0f".format(wait)} ms"
                    }
                }

                // --- pieds liés à la hanche -------------------------------
                val jambes = AichaGeometry.legs(pose)
                for ((i, jambe) in jambes.withIndex()) {
                    val cote = if (i == 0) "l" else "r"
                    if (!jambe.reachable) inatteignables++
                    val lOs = distance3(jambe.hip, jambe.knee)
                    val sOs = distance3(jambe.knee, jambe.ankle)
                    val portee = distance3(jambe.hip, jambe.ankle)
                    // Les longueurs d'os doivent rester constantes : si la
                    // chaîne hanche–pied se rompait, elles varieraient.
                    val reference = osReference(id, cote)
                    val varOs = maxOf(
                        kotlin.math.abs(lOs - reference.first),
                        kotlin.math.abs(sOs - reference.second),
                    )
                    if (varOs > maxVarOs) {
                        maxVarOs = varOs
                        pireVarOsQui = "$id $cote wait=${"%.0f".format(wait)} ms"
                    }
                    // Le pied reste dans la portée de la jambe.
                    val marge = 0.05
                    val ecart = maxOf(
                        (kotlin.math.abs(lOs - sOs) - portee).coerceAtLeast(0.0) - marge,
                        (portee - (lOs + sOs)).coerceAtLeast(0.0) - marge,
                    ).coerceAtLeast(0.0)
                    if (ecart > maxPortee) {
                        maxPortee = ecart
                        pirePorteeQui = "$id $cote wait=${"%.0f".format(wait)} ms"
                    }
                    porteeMin = minOf(porteeMin, portee)
                    porteeMax = maxOf(porteeMax, portee)
                }
            }

            mainParLectrice.put(id, arrondi(maxMain))
            jambeParLectrice.put(
                id,
                JSONObject()
                    .put("var_os_px", arrondi(maxVarOs))
                    .put("hanche_cheville_min_px", arrondi(if (porteeMin == Double.MAX_VALUE) 0.0 else porteeMin))
                    .put("hanche_cheville_max_px", arrondi(porteeMax)),
            )
            if (maxMain > pireMain) {
                pireMain = maxMain
                pireMainQui = maxMainQui
            }
            if (maxVarOs > pireVarOs) {
                pireVarOs = maxVarOs
                pireVarOsQui = "$id (pire sur20 instants)"
            }
            if (maxPortee > pirePortee) {
                pirePortee = maxPortee
                pirePorteeQui = "$id (pire sur20 instants)"
            }
        }

        resultats.put("main_poignet_px_max", arrondi(pireMain))
        resultats.put("main_poignet_par_lectrice", mainParLectrice)
        resultats.put("jambe_var_os_px_max", arrondi(pireVarOs))
        resultats.put("jambe_portee_ecart_px_max", arrondi(pirePortee))
        resultats.put("jambe_inatteignables", inatteignables)
        resultats.put("jambe_par_lectrice", jambeParLectrice)
        resultats.put("cycle_instants", instants.size)

        assertTrue(
            "main décrochée du poignet : ${"%.3f".format(pireMain)} px ($pireMainQui) — " +
                "attendu ≤2 px sur les20 instants ×5 lectrices",
            pireMain <= 2.0,
        )
        assertTrue(
            "os de jambe variables : ${"%.3f".format(pireVarOs)} px ($pireVarOsQui) — " +
                "la hanche ne tient plus le pied (attendu ≤0,05 px)",
            pireVarOs <= 0.05,
        )
        assertTrue(
            "pied hors de portée : écart ${"%.3f".format(pirePortee)} px " +
                "($pirePorteeQui) ; $inatteignables jambe(s) inatteignable(s) — " +
                "attendu écart ≤0 px et0 inatteignable",
            pirePortee <= 0.0 && inatteignables == 0,
        )
    }

    /** Référence d'os prise à la première frame (pose de repos, stable). */
    private val osDeReference = mutableMapOf<String, Pair<Double, Double>>()

    private fun osReference(id: String, cote: String): Pair<Double, Double> =
        osDeReference.getOrPut("$id-$cote") {
            val m = moteur(id)
            val pose = AichaMotion.pose(
                AichaMotion.REST, 0.0, 1.0, false, "",
                AichaMotion.REST_MOUTH, 0.0, m.rig.glasses, m.visages,
            )
            val jambe = AichaGeometry.legs(pose)[if (cote == "l") 0 else 1]
            distance3(jambe.hip, jambe.knee) to distance3(jambe.knee, jambe.ankle)
        }

    private fun distance3(a: AichaGeometry.Vec, b: AichaGeometry.Vec): Double =
        kotlin.math.sqrt(
            (a.x - b.x) * (a.x - b.x) + (a.y - b.y) * (a.y - b.y) + (a.z - b.z) * (a.z - b.z),
        )

    /** Matrice monde d'un nœud : local ∘ parents jusqu'à la racine. */
    private fun matriceMonde(node: Svg.Node): Matrix {
        val m = Matrix()
        var n: Svg.Node? = node
        while (n != null) {
            val locale = n.transform ?: n.staticTransform
            if (locale != null) m.preConcat(locale)
            n = n.parent
        }
        return m
    }

    /**
     * Distance (px) entre le point `x,y` (monde) et les tracés de `node`
     * (aussi rapportés au monde) — le manche est un groupe dont les
     * enfants `path` sont réécrits à chaque frame par le rig ; c'est ce
     * tracé qui se termine au niveau du poignet : si la main décrochait,
     * cette distance grandirait.
     */
    private fun distanceAuTracé(node: Svg.Node, x: Float, y: Float): Double {
        // Pour chaque sous-tracé : point le plus proche de la main
        // (fond de l'arête), puis milieu du segment reliant les deux
        // flancs à ±3 px le LONG du contour — le centre géométrique
        // de l'extrémité. La fenêtre est paramétrique (et non
        // euclidienne) : les deux bords symétriques s'annulent, la
        // demi-largeur du manche ne fausse pas la distance.
        var meilleur = Double.MAX_VALUE
        val aVisiter = ArrayDeque<Svg.Node>()
        aVisiter.add(node)
        while (aVisiter.isNotEmpty()) {
            val courant = aVisiter.removeFirst()
            for (enfant in courant.children) aVisiter.add(enfant)
            val path = courant.outline() ?: continue
            if (path.isEmpty) continue
            val monde = matriceMonde(courant)
            val mesure = PathMeasure(path, false)
            val point = FloatArray(2)
            do {
                val longueur = mesure.length
                if (longueur <= 0f) continue
                val echantillon = mutableListOf<Triple<Float, Float, Float>>()
                var d = 0f
                while (d <= longueur) {
                    if (mesure.getPosTan(d, point, null)) {
                        monde.mapPoints(point)
                        echantillon += Triple(point[0], point[1], d)
                    }
                    d += 1f
                }
                if (echantillon.isEmpty()) continue
                val proche = echantillon.minBy { (px, py, _) -> hypot((px - x).toDouble(), (py - y).toDouble()) }
                val dStar = proche.third
                fun a(delta: Float): Triple<Float, Float, Float> {
                    val vise = dStar + delta
                    return echantillon.minBy { (_, _, d) ->
                        val ecart = kotlin.math.abs(d - vise)
                        minOf(ecart, longueur - ecart)
                    }
                }
                val avant = a(-3f)
                val apres = a(3f)
                // Milieu du segment reliant les deux flancs à ±3 px le
                // long du contour : centre de larête, sans biais de
                // demi-largeur (symétrie des bords).
                val cx = (avant.first + apres.first) / 2
                val cy = (avant.second + apres.second) / 2
                val distance = hypot((cx - x).toDouble(), (cy - y).toDouble())
                if (distance < meilleur) meilleur = distance
            } while (mesure.nextContour())
        }
        if (meilleur == Double.MAX_VALUE) {
            error("aucun tracé mesurable sous ${node.attr("id")}")
        }
        return meilleur
    }

    // ---------------------------------------------------------------- export

    private fun phaseExport() {
        val larg = FormatExport.LARGEUR
        val haut = FormatExport.HAUTEUR
        val ips = FormatExport.IMAGES_PAR_SECONDE
        val frames = 60 // 2 secondes à30 i/s

        // Image de chauffe (JIT) hors mesure.
        renduMoteur("aicha", 0.0, larg, haut)

        // Séquence PARESSEUSE : l'encodeur consomme une trame à la fois
        // (une RGBA de1080×1920 =8 Mo — en tenir60 ferait60×8 Mo = OOM).
        var renduMs = 0L
        var rendus = 0
        val images = (0 until frames).asSequence().map { i ->
            val t = i * 1000L / ips
            var image: ImageBitmap? = null
            val d = measureTimeMillis {
                image = renduMoteur("aicha", t.toDouble(), larg, haut)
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
