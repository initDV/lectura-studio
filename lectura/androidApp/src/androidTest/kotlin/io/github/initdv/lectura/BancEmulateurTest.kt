package io.github.initdv.lectura

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentUris
import android.graphics.Bitmap
import android.graphics.Matrix
import android.graphics.PathMeasure
import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.provider.MediaStore
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.AnnotatedString
import androidx.activity.compose.setContent
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.json.JSONObject
import java.io.ByteArrayInputStream
import java.io.File
import kotlin.math.hypot
import kotlin.math.sin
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
 *       `hand`) et le contour du manche correspondant (enfants
 *       `path` réécrits, rapportés au monde), en pixels — seuil6 px
 *       (déformation de skinning≤4 px observée, décrochage>15 px) ;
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

    /**
     * Règle Compose SANS activité propre : elle ne lance rien, donc le test
     * `banc` (mesures) tourne sans concurrence d'interface. L'activité du
     * menu Projet est lancée à la main dans [phaseMenuProjet].
     */
    @get:Rule
    val compose: ComposeTestRule = createEmptyComposeRule()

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

    /**
     * Menu Projet : les boutons demandés, vérifiés par clics réels —
     *  1. sans rien à jouer, « Lire » affiche « Écris un texte ou importe
     *     un audio d'abord » (jamais un clic muet) ;
     *  2. texte de la scène : source unique avec le menu Texte (aller-
     *     retour), boutons « Effacer » / « Coller » et collage depuis le
     *     presse-papiers ;
     *  3. texte sans audio : « Lire » dit d'importer un audio ;
     *  4. « Lire » lance la lecture (barre de progression + temps) et
     *     « Arrêter » l'arrête ;
     *  5. « Enregistrer » lance l'export vertical — bandeau progression +
     *     temps estimé, puis chemin du fichier et MP4 de2 s publié.
     */
    @Test
    fun menuProjet() {
        try {
            phaseMenuProjet()
        } catch (e: Throwable) {
            erreurs += "menuProjet: ${e.javaClass.simpleName}: ${e.message}"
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
            "main détachée du manche : ${"%.3f".format(pireMain)} px ($pireMainQui) — " +
                "attendu ≤6 px sur les20 instants ×5 lectrices " +
                "(repos fichier0,9–1,7 px ; déformation de skinning " +
                "observée≤3,96 px ; décrochage réel>15 px)",
            pireMain <= 6.0,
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
    /**
     * Distance (px) entre la main (`x,y` en monde) et le contour du
     * manche — les enfants `path` réécrits par le rig, rapportés au
     * monde.
     *
     * Dans le fichier, la main est centrée dans le tissu (0,9–1,7 px
     * à l'échelle du banc) ; sur le cycle, le skinning ancien se
     * déforme au pli du coude et l'écart monte jusqu'à3,96 px
     * observés. Le seuil du test (6 px) garde une marge sur cette
     * déformation : un vrai décrochage (main détachée du manche)
     * ferait au-delà de15 px, largeur du bras.
     */
    private fun distanceAuTracé(node: Svg.Node, x: Float, y: Float): Double {
        var min = Double.MAX_VALUE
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
                var d = 0f
                while (d <= longueur) {
                    if (mesure.getPosTan(d, point, null)) {
                        monde.mapPoints(point)
                        min = minOf(min, hypot((point[0] - x).toDouble(), (point[1] - y).toDouble()))
                    }
                    d += 1f
                }
            } while (mesure.nextContour())
        }
        if (min == Double.MAX_VALUE) {
            error("aucun tracé mesurable sous ${node.attr("id")}")
        }
        return min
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

    // ------------------------------------------------------------ menu Projet

    /**
     * Les deux boutons du menu Projet, cliqués pour de vrai dans l'atelier.
     * L'audio fait2 s : la durée d'export en découle (dureeScene), donc
     * l'export de contrôle dure exactement2 s, comme demandé.
     */
    private fun phaseMenuProjet() {
        // Le WAV est chargé plus tard, après les vérifs « rien à jouer » :
        // sans audio et sans texte, le bouton Lire doit dire ce qui manque.
        val audio = EtatAudio()

        // L'atelier tourne en boucles de frames permanentes (niveau vocal,
        // export) : l'UI ne serait jamais « idle » et chaque interaction
        // lèverait ComposeNotIdleException. On fige l'horloge Compose pour
        // tout le test et on avance les frames à la main, au rythme réel
        // (voir [attendreReel]) — c'est ce qui laisse l'UI « idle ».
        compose.mainClock.autoAdvance = false

        val scenario = ActivityScenario.launch(MainActivity::class.java)
        try {
            scenario.onActivity { activite ->
                activite.setContent {
                    Atelier(
                        modifier = Modifier.fillMaxSize(),
                        menuInitial = Menu.Projet,
                        audioExterne = audio,
                    )
                }
            }

            // ---1. Rien à jouer : message clair au lieu d'un clic muet ---
            attendreReel(15_000, "champ texte-scene affiché") {
                compose.onAllNodes(hasTestTag("texte-scene")).fetchSemanticsNodes().isNotEmpty()
            }
            attendreReel(
                5_000,
                "message « Écris un texte ou importe un audio d'abord »",
                diagnostic = {
                    "nœuds=" + compose
                        .onAllNodesWithText("Écris un texte ou importe un audio d'abord")
                        .fetchSemanticsNodes().size
                },
            ) {
                compose.onAllNodesWithText("Écris un texte ou importe un audio d'abord")
                    .fetchSemanticsNodes().isNotEmpty()
            }
            cliquer(compose.onNodeWithText("Lire"))
            attendreReel(
                5_000,
                "clic Lire sur page vide : message conservé (clic jamais muet)",
                diagnostic = {
                    "permanents=" + compose
                        .onAllNodesWithText("Écris un texte ou importe un audio d'abord")
                        .fetchSemanticsNodes().size +
                        " · retour=" + compose
                            .onAllNodes(hasTestTag("retour-projet"))
                            .fetchSemanticsNodes().size +
                        " · « Lecture arrêtée »=" + compose
                            .onAllNodesWithText("Lecture arrêtée")
                            .fetchSemanticsNodes().size +
                        " · « Lecture en cours »=" + compose
                            .onAllNodesWithText("Lecture en cours", substring = true)
                            .fetchSemanticsNodes().size +
                        " · charge=${audio.charge} · enLecture=${audio.enLecture}"
                },
            ) {
                compose.onAllNodesWithText("Écris un texte ou importe un audio d'abord")
                    .fetchSemanticsNodes().isNotEmpty()
            }

            // ---2. Texte de la scène : source unique + collage ----------
            val champ = compose.onNode(hasTestTag("texte-scene"))
            // Clic d'abord : sans focus, InsertTextAtCursor est ignoré
            // silencieusement et le texte n'arriverait jamais à la scène.
            champ.performClick()
            // Texte long : la lecture simulée (rythme de syllabes) doit
            // durer assez pour que les vérifications UI passent avant
            // que le simulateur ne termine de lui-même.
            champ.performTextInput(
                "Bonjour la scène, voici un texte beaucoup plus long pour " +
                    "observer la lecture simulée du personnage, sa bouche " +
                    "animée au rythme des syllabes et ses gestes accompagnateurs",
            )
            // Le sous-titre de la scène affiche la même donnée (deux nœuds :
            // le champ de saisie et le sous-titre de la scène).
            attendreReel(
                10_000,
                "sous-titre de scène à jour",
                diagnostic = {
                    "champ=« ${champ.texteDuChamp()} » · nœuds=" +
                        compose.onAllNodesWithText("Bonjour la scène", substring = true)
                        .fetchSemanticsNodes().size
                },
            ) {
                compose.onAllNodesWithText("Bonjour la scène", substring = true)
                    .fetchSemanticsNodes().size >= 2
            }

            // Texte sans audio : message permanent « Pas de voix : bouche
            // simulée… » affiché — un seul nœud, pas de doublon.
            attendreReel(
                5_000,
                "message « Pas de voix : bouche simulée » (unique)",
                diagnostic = {
                    "nœuds « Pas de voix : bouche simulée »=" +
                        compose.onAllNodesWithText("Pas de voix : bouche simulée", substring = true)
                        .fetchSemanticsNodes().size +
                        " · nœuds « Importe un audio dans le menu Son »=" +
                        compose.onAllNodesWithText("Importe un audio dans le menu Son").fetchSemanticsNodes().size
                },
            ) {
                compose.onAllNodesWithText("Pas de voix : bouche simulée", substring = true)
                    .fetchSemanticsNodes().isNotEmpty()
            }

            // Clic Lire : lance la **lecture simulée** (pas de piste audio).
            // La bouche s'anime au rythme des syllabes, les gestes s'activent,
            // le sous-titre affiche le texte — enLecture passe à vrai.
            cliquer(compose.onNodeWithText("Lire"))
            attendreReel(
                5_000,
                "lecture simulée lancée (audio.enLecture)",
                diagnostic = {
                    "charge=${audio.charge} · enLecture=${audio.enLecture} · " +
                        "durée=${audio.dureeMs} ms · retour=" +
                        compose.onAllNodes(hasTestTag("retour-projet")).fetchSemanticsNodes().size
                },
            ) { audio.enLecture }
            attendreReel(5_000, "libellé Arrêter affiché (simulation)") {
                compose.onAllNodesWithText("Arrêter").fetchSemanticsNodes().isNotEmpty()
            }
            attendreReel(
                5_000,
                "barre de progression affichée (simulation)",
                diagnostic = {
                    "nœuds=" + compose
                        .onAllNodes(hasTestTag("progression-lecture"))
                        .fetchSemanticsNodes().size
                },
            ) {
                compose.onAllNodes(hasTestTag("progression-lecture"))
                    .fetchSemanticsNodes().isNotEmpty()
            }
            // Compté ici, avant que « Effacer » ne change le retour :
            //1 = le clic a écrit son message,0 = le clic est resté muet.
            val retourApresClic = compose
                .onAllNodes(hasTestTag("retour-projet"))
                .fetchSemanticsNodes().size
            // Arrête la simulation avant les tests suivants.
            cliquer(compose.onNodeWithText("Arrêter"))
            attendreReel(
                5_000,
                "lecture simulée arrêtée",
                diagnostic = { "enLecture=${audio.enLecture}" },
            ) { !audio.enLecture }

            // Collage depuis le presse-papiers : on peuple le presse-papiers
            // système, on en lit le contenu et on l'insère par le chemin du
            // collage (InsertTextAtCursor, ce que commitText déclenche au
            // moment du coller réel).
            val clipboard = context.getSystemService(ClipboardManager::class.java)
            clipboard.setPrimaryClip(ClipData.newPlainText("scene", "Texte collé"))
            val duPressePapiers = clipboard.primaryClip?.getItemAt(0)?.text?.toString()
                ?: error("presse-papiers vide après setPrimaryClip")
            val avantCollage = champ.texteDuChamp()
            champ.performSemanticsAction(SemanticsActions.InsertTextAtCursor) {
                it(AnnotatedString(duPressePapiers))
            }
            attendreReel(
                10_000,
                "texte collé dans le champ",
                diagnostic = {
                    val noeud = runCatching { champ.fetchSemanticsNode() }.getOrNull()
                    val editable = noeud?.config?.let { c ->
                        if (SemanticsProperties.EditableText in c) {
                            c[SemanticsProperties.EditableText].text
                        } else {
                            "absent"
                        }
                    } ?: "node introuvable"
                    "avant=« $avantCollage » · après=« ${champ.texteDuChamp()} » · " +
                        "editable=« $editable » · nœuds « Texte collé »=" +
                        compose.onAllNodesWithText("Texte collé").fetchSemanticsNodes().size
                },
            ) {
                champ.texteDuChamp().contains("Texte collé")
            }
            champ.assertTextContains("Texte collé", substring = true)

            // Les boutons « Effacer » et « Coller » de la carte Texte.
            cliquer(compose.onNodeWithText("Effacer"))
            attendreReel(5_000, "bouton Effacer : champ vidé") {
                champ.texteDuChamp().isEmpty()
            }
            cliquer(compose.onNodeWithText("Coller"))
            attendreReel(
                5_000,
                "bouton Coller : presse-papiers relu dans le champ",
                diagnostic = { "champ=« ${champ.texteDuChamp()} »" },
            ) {
                champ.texteDuChamp().contains("Texte collé")
            }

            // Aller-retour par le menu Texte : la même donnée, dans les deux sens.
            compose.onNodeWithContentDescription("Texte et sous-titres").performClick()
            attendreReel(10_000, "panneau Texte ouvert (un seul champ)") {
                compose.onAllNodes(hasSetTextAction()).fetchSemanticsNodes().size == 1
            }
            compose.onNode(hasSetTextAction()).assertTextContains("Texte collé", substring = true)
            compose.onNodeWithContentDescription("Projet").performClick()
            attendreReel(10_000, "panneau Projet rouvert") {
                compose.onAllNodes(hasTestTag("texte-scene")).fetchSemanticsNodes().isNotEmpty()
            }
            champ.assertTextContains("Texte collé", substring = true)

            // ---3. Lire → progression → Arrêter ------------------------
            // Le WAV de2 s arrive maintenant : sans lui, les messages
            // ci-dessus ; avec lui, la lecture démarre pour de vrai.
            audio.charger("banc-2s.wav", wavDeuxSecondes())
            assertTrue("WAV de2 s refusé par decoderWav", audio.charge)

            cliquer(compose.onNodeWithText("Lire"))
            attendreReel(
                5_000,
                "lecture lancée (audio.enLecture)",
                diagnostic = {
                    val noeud = runCatching { compose.onNodeWithText("Lire").fetchSemanticsNode() }
                        .getOrNull()
                    "charge=${audio.charge} · enLecture=${audio.enLecture} · " +
                        "erreur=${audio.erreur} · durée=${audio.dureeMs} ms · " +
                        "bounds=${noeud?.boundsInRoot} · " +
                        "OnClick=${noeud?.config?.let { SemanticsActions.OnClick in it }}"
                },
            ) { audio.enLecture }
            attendreReel(5_000, "libellé Arrêter affiché") {
                compose.onAllNodesWithText("Arrêter").fetchSemanticsNodes().isNotEmpty()
            }
            attendreReel(
                5_000,
                "barre de progression affichée pendant la lecture",
                diagnostic = {
                    "nœuds=" + compose
                        .onAllNodes(hasTestTag("progression-lecture"))
                        .fetchSemanticsNodes().size
                },
            ) {
                compose.onAllNodes(hasTestTag("progression-lecture"))
                    .fetchSemanticsNodes().isNotEmpty()
            }
            cliquer(compose.onNodeWithText("Arrêter"))
            attendreReel(
                5_000,
                "lecture arrêtée",
                diagnostic = { "enLecture=${audio.enLecture}" },
            ) { !audio.enLecture }

            // ---4. Enregistrer : export vertical, progression + reste ----
            cliquer(compose.onNodeWithText("Enregistrer"))
            attendreReel(60_000, "bandeau de progression de l'export") {
                compose.onAllNodesWithText("Rendu et encodage", substring = true)
                    .fetchSemanticsNodes().isNotEmpty()
            }
            attendreReel(60_000, "temps estimé affiché") {
                compose.onAllNodesWithText("reste ≈", substring = true)
                    .fetchSemanticsNodes().isNotEmpty()
            }
            attendreReel(180_000, "export terminé, chemin affiché") {
                compose.onAllNodesWithText("Vidéo enregistrée :", substring = true)
                    .fetchSemanticsNodes().isNotEmpty()
            }

            // Chemin affiché + fichier réellement publié (MediaStore).
            val texteChemin = compose
                .onAllNodesWithText("Vidéo enregistrée :", substring = true)
                .fetchSemanticsNodes()
                .first()
                .config[SemanticsProperties.Text]
                .joinToString(" ") { it.text }
            val nom = Regex("""Movies/Lectura/(\S+\.mp4)""").find(texteChemin)?.groupValues?.get(1)
                ?: error("chemin affiché inattendu : $texteChemin")
            val uri = trouverVideoMediaStore(nom) ?: error("$nom absent de MediaStore")
            verifierMp4Publie(uri)

            // Le panneau défile (action ScrollBy) : le texte d'aide sous
            // Enregistrer est atteignable au scroll, jamais coupé.
            // performScrollTo exigerait l'horloge automatique, figée ici
            // pour que l'atelier ne boucle pas — on prouve le défilement
            // par l'action de scroll elle-même.
            compose.onNode(hasTestTag("panneau-menu")).assert(hasScrollAction())
            attendreReel(5_000, "aide sous Enregistrer présente dans le panneau") {
                compose.onAllNodesWithText("Même moteur que le menu Export", substring = true)
                    .fetchSemanticsNodes().isNotEmpty()
            }
            compose
                .onNodeWithText("Même moteur que le menu Export", substring = true)
                .assertExists()

            // ---5. Menu Voix : branché, moteur présent, catalogue affiché --
            // Le menu n'est plus inerte : ouverture réelle, ligne moteur
            // (ONNX Runtime doit être dans l'APK) et catalogue du moteur
            // ancien affiché. Aucun téléchargement dans le banc.
            // Clic par l'action OnClick (et non performClick) : la colonne
            // d'icônes défile et « Voix » (8e) est hors de l'écran en
            // paysage — le tap au centre du nœud ne toucherait rien.
            cliquer(compose.onNodeWithContentDescription("Voix"))
            attendreReel(
                15_000,
                "panneau Voix ouvert (moteur + catalogue)",
                diagnostic = {
                    "nœuds ONNX Runtime=" + compose
                        .onAllNodesWithText("ONNX Runtime", substring = true)
                        .fetchSemanticsNodes().size +
                        " · nœuds Estelle=" + compose
                            .onAllNodesWithText("Estelle", substring = true)
                            .fetchSemanticsNodes().size +
                        " · nœuds MOTEUR=" + compose
                            .onAllNodesWithText("MOTEUR")
                            .fetchSemanticsNodes().size +
                        " · nœuds inerte=" + compose
                            .onAllNodesWithText("Pas encore branché")
                            .fetchSemanticsNodes().size
                },
            ) {
                compose.onAllNodesWithText("ONNX Runtime", substring = true)
                    .fetchSemanticsNodes().isNotEmpty() &&
                    compose.onAllNodesWithText("Estelle", substring = true)
                        .fetchSemanticsNodes().isNotEmpty() &&
                    compose.onAllNodesWithText("MOTEUR").fetchSemanticsNodes().isNotEmpty()
            }
            // Retour au Projet : la scène et son texte sont intacts.
            cliquer(compose.onNodeWithContentDescription("Projet"))
            attendreReel(10_000, "panneau Projet rouvert après Voix") {
                compose.onAllNodes(hasTestTag("texte-scene")).fetchSemanticsNodes().isNotEmpty()
            }
            champ.assertTextContains("Texte collé", substring = true)
            resultats.put(
                "menu_voix",
                JSONObject()
                    .put("moteur_present", true)
                    .put("catalogue_affiche", true)
                    .put("telechargements", 0),
            )

            resultats.put(
                "menu_projet",
                JSONObject()
                    .put("texte_source_unique", true)
                    .put("collage_presse_papiers", true)
                    .put("message_vide", true)
                    .put("boutons_coller_effacer", true)
                    .put("lecture_simulee", true)
                    .put("progression_lecture", true)
                    .put("panneau_defilant", true)
                    .put("retour_apres_clic", retourApresClic)
                    .put("export_mp4", "2 s ·1080×1920 · $nom"),
            )
        } finally {
            scenario.close()
        }
    }

    /**
     * Clic par l'action sémantique `OnClick` — l'appel exact que déclenche
     * un tap (le tap synthétique de `performClick` n'arrivait pas à
     * destination sur les boutons du panneau). Lève si le nœud n'a pas
     * d'action de clic.
     */
    private fun cliquer(interaction: SemanticsNodeInteraction) {
        interaction.performSemanticsAction(SemanticsActions.OnClick) { it() }
    }

    /**
     * Attente en temps réel avec l'horloge Compose figée : on avance une
     * frame à chaque pas et on laisse un peu de temps réel entre les pas —
     * assez pour que les boucles de l'atelier (rendu, encodage) avancent,
     * sans jamais donner la main à l'idling infini. Le timeout est réel,
     * contrairement à `waitUntil` qui suivrait l'horloge virtuelle.
     */
    private fun attendreReel(
        timeoutMs: Long,
        quoi: String,
        diagnostic: (() -> String)? = null,
        condition: () -> Boolean,
    ) {
        val fin = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < fin) {
            if (condition()) return
            compose.mainClock.advanceTimeByFrame()
            Thread.sleep(16)
        }
        if (!condition()) {
            val detail = diagnostic?.let { runCatching(it).getOrNull() }
            error("temps écoulé ($timeoutMs ms) en attendant : $quoi" + (detail?.let { " — $it" } ?: ""))
        }
    }

    /**
     * Texte courant d'un champ de saisie. Dans un BasicTextField, la valeur
     * éditable vit dans `EditableText` (et `InputText`) ; `Text` n'est que le
     * placeholder — le lire d'abord donnait toujours "".
     */
    private fun SemanticsNodeInteraction.texteDuChamp(): String {
        val config = fetchSemanticsNode().config
        if (SemanticsProperties.EditableText in config) {
            return config[SemanticsProperties.EditableText].text
        }
        if (SemanticsProperties.InputText in config) {
            return config[SemanticsProperties.InputText].text
        }
        if (SemanticsProperties.Text !in config) return ""
        return config[SemanticsProperties.Text].joinToString(" ") { it.text }
    }

    /** WAV PCM16 mono8 kHz,2 secondes de sinus — valide pour decoderWav. */
    private fun wavDeuxSecondes(): ByteArray {
        val cadence = 8000
        val frames = cadence * 2
        val donnees = ByteArray(44 + frames * 2)
        fun texte(pos: Int, s: String) {
            for ((i, c) in s.withIndex()) donnees[pos + i] = c.code.toByte()
        }
        fun entier(pos: Int, v: Int) {
            for (i in 0..3) donnees[pos + i] = ((v shr (8 * i)) and 0xFF).toByte()
        }
        fun court(pos: Int, v: Int) {
            donnees[pos] = (v and 0xFF).toByte()
            donnees[pos + 1] = ((v shr 8) and 0xFF).toByte()
        }
        texte(0, "RIFF")
        entier(4, 36 + frames * 2)
        texte(8, "WAVE")
        texte(12, "fmt ")
        entier(16, 16)
        court(20, 1) // format PCM
        court(22, 1) // mono
        entier(24, cadence)
        entier(28, cadence * 2) // octets par seconde
        court(32, 2) // octets par trame
        court(34, 16) // bits par échantillon
        texte(36, "data")
        entier(40, frames * 2)
        for (i in 0 until frames) {
            val v = (sin(2 * Math.PI * 220 * i / cadence) * 12000).toInt()
            court(44 + i * 2, v and 0xFFFF)
        }
        return donnees
    }

    /** URI MediaStore d'une vidéo déjà publiée, par nom de fichier. */
    private fun trouverVideoMediaStore(nom: String): android.net.Uri? {
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DISPLAY_NAME,
        )
        context.contentResolver.query(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            projection,
            "${MediaStore.Video.Media.DISPLAY_NAME}=?",
            arrayOf(nom),
            null,
        )?.use { curseur ->
            if (curseur.moveToFirst()) {
                val id = curseur.getLong(curseur.getColumnIndexOrThrow(MediaStore.Video.Media._ID))
                return ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id)
            }
        }
        return null
    }

    /** Le MP4 publié : durée ~2 s et cadre vertical1080×1920. */
    private fun verifierMp4Publie(uri: android.net.Uri) {
        val retriever = MediaMetadataRetriever()
        try {
            val afd = context.contentResolver.openAssetFileDescriptor(uri, "r")
                ?: error("flux illisible pour $uri")
            afd.use { retriever.setDataSource(it.fileDescriptor, it.startOffset, it.length) }
            val duree = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: -1L
            val largeur = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
                ?.toIntOrNull() ?: -1
            val hauteur = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                ?.toIntOrNull() ?: -1
            resultats.put("menu_projet_mp4_duree_ms", duree)
            resultats.put("menu_projet_mp4_largeur", largeur)
            resultats.put("menu_projet_mp4_hauteur", hauteur)
            assertTrue("MP4 publié : durée $duree ms (attendu ~2000 ±150)", duree in 1850L..2150L)
            assertTrue(
                "MP4 publié : ${largeur}×$hauteur (attendu1080×1920)",
                largeur == FormatExport.LARGEUR && hauteur == FormatExport.HAUTEUR,
            )
        } finally {
            retriever.release()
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
        // Les deux tests écrivent le même fichier dans un ordre non garanti :
        // on fusionne avec ce qui s'y trouve déjà (clés manquantes + erreurs
        // du test précédent) plutôt que d'écraser.
        val fichier = File(context.filesDir, "banc.json")
        val precedent = if (fichier.exists()) {
            runCatching { JSONObject(fichier.readText()) }.getOrNull()
        } else {
            null
        }
        if (precedent != null) {
            for (cle in precedent.keys()) {
                if (!resultats.has(cle)) resultats.put(cle, precedent.get(cle))
            }
        }
        // Erreurs : celles du test précédent passent en premier, puis les nôtres.
        val toutes = org.json.JSONArray()
        if (precedent?.has("erreurs") == true) {
            val avant = precedent.getJSONArray("erreurs")
            for (i in 0 until avant.length()) toutes.put(avant.get(i))
        }
        for (e in erreurs) toutes.put(e)
        resultats.put("erreurs", toutes)
        fichier.writeText(resultats.toString(2))
    }
}
