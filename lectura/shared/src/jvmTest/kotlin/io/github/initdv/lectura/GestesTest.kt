package io.github.initdv.lectura

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Bloc2b.4 — gestes : plan depuis le texte, cue au temps, acting/hands,
 * et le rig enrichi (bras seulement quand une cue est active).
 */
class GestesTest : TestDeBase() {

    @Test
    fun unTexteVideNaAucunGeste() {
        assertTrue(planGestes("",10_000L).isEmpty())
        assertTrue(planGestes("   ",10_000L).isEmpty())
    }

    @Test
    fun leTexteSeDecoupeEnPhrasesSaisies() {
        val cues = planGestes("Bonjour ! Comment ça va ? Très bien.",12_000L)
        assertEquals(3, cues.size, "phrases : $cues")
        // Salut d'ouverture, puis question, puis tournée générique.
        assertEquals("salut", cues[0].kind)
        assertEquals("question", cues[1].kind)
        // Les cues se suivent sans trou ni chevauchement.
        assertEquals(0.0, cues[0].debut,1e-9)
        for (i in 1 until cues.size) {
            assertEquals(cues[i -1].fin, cues[i].debut,1e-9, "trou/chevauchement à $i")
        }
        assertTrue(cues.last().fin <=12_000L /1000.0 +1e-9, "dépasse la durée")
    }

    @Test
    fun laCueSeTrouveAuBonMoment() {
        val cues = planGestes("Bonjour. Comment ça va ?",10_000L)
        val premiere = cues.first()
        assertEquals(premiere, cueAuTemps(cues, premiere.debut + .05))
        // Entre deux cues : aucune (les bornes sont fin/fin).
        assertEquals(null, cueAuTemps(cues, -1.0))
    }

    @Test
    fun actingSansCueEstNul() {
        val a = actingGeste(null,5.0)
        assertEquals(0.0, a.gazeX,1e-9)
        assertEquals(0.0, a.neck,1e-9)
        assertEquals(0.0, a.torse,1e-9)
    }

    @Test
    fun unSalutBougeLaTeteEtLeBras() {
        val cue = CueGeste(0.0,1.86, "salut", -1)
        val t =0.93 // mi-parcours
        val a = actingGeste(cue, t)
        assertTrue(a.intensity >0.5, "intensité faible : ${a.intensity}")
        assertTrue(a.yaw !=0.0 || a.tilt !=0.0, "tête immobile pendant le salut")
        val (m, _) = handsGeste(cue, t)
        assertTrue(m[0] >5.0, "épaule immobile pendant le salut : ${m[0]}")
    }

    @Test
    fun leRigAjouteLesBrasUniquementAvecUneCue() {
        val doc = MemoireSvg.document(
            Personnage.Aicha.id!!,
            CataloguePersonnages.svg.getValue(Personnage.Aicha.id!!),
        )
        val lunettes = lunettesDuDocument(doc)
        val repos = rigAicha(1_000L, lunettes)
        // Les manches sont TOUT le temps dans le rig (cage + respiration
        // du buste — correction du défaut « torse sans manches ») avec la
        // rotation de poids du moteur (−.16·weight, ≲1° — l'ancien
        // réécrivait les bras à chaque frame) ; seul un geste dépasse.
        val brasRepos = checkNotNull(repos["bras-l"]) { "manches absentes du rig au repos" }
        val rotationsRepos = brasRepos.filterIsInstance<TransfertSvg.Tourner>()
        assertTrue(rotationsRepos.size <= 1, "rotations de repos multiples : $rotationsRepos")
        rotationsRepos.singleOrNull()?.let {
            assertTrue(
                it.degres > -1.0 && it.degres < 1.0,
                "rotation de repos trop forte (geste sans cue ?) : ${it.degres}",
            )
        }
        assertTrue(
            brasRepos.any { it is TransfertSvg.Matrice },
            "la cage du buste doit s'appliquer aux manches au repos",
        )

        val avecCue = rigAicha(1_000L, lunettes, CueGeste(0.0,2.0, "salut", -1))
        for (piece in listOf("bras-l", "bras-r", "poignet-l", "poignet-r")) {
            assertTrue(piece in avecCue, "pièce \"$piece\" absente du rig de geste")
        }
        // Le bras gauche du salut lève l'épaule (v[0] =16). La rotation
        // vient après le suivi du buste dans la liste des ops.
        val epaule = avecCue.getValue("bras-l")
            .filterIsInstance<TransfertSvg.Tourner>().single().degres
        assertTrue(epaule >0.1, "épaule gauche immobile : $epaule")
    }

    @Test
    fun toutesLesCuesDuPlanOntUnRigValide() {
        val doc = MemoireSvg.document(
            Personnage.Prisca.id!!,
            CataloguePersonnages.svg.getValue(Personnage.Prisca.id!!),
        )
        val lunettes = lunettesDuDocument(doc)
        val cues = planGestes(
            "Bonjour ! Nous présentons l'atelier. Comparons les deux ? " +
                "Énumérons les points. Bravo !",
           15_000L,
        )
        assertTrue(cues.size >=4, "trop peu de cues : ${cues.size}")
        for (cue in cues) {
            val rig = rigAicha((cue.debut *1000).toLong(), lunettes, cue)
            assertTrue(rig.isNotEmpty(), "rig vide pour ${cue.kind}")
            for ((piece, ops) in rig) {
                assertTrue(piece in doc.index, "$piece absent du fichier (${cue.kind})")
                for (op in ops) {
                    when (op) {
                        is TransfertSvg.Deplacer ->
                            assertTrue(!op.x.isNaN() && !op.y.isNaN(), "$piece NaN")
                        is TransfertSvg.Tourner ->
                            assertTrue(!op.degres.isNaN(), "$piece angle NaN")
                        is TransfertSvg.Etirer ->
                            assertTrue(!op.x.isNaN() && !op.y.isNaN(), "$piece échelle NaN")
                        is TransfertSvg.Matrice ->
                            assertTrue(
                                listOf(op.a, op.b, op.c, op.d, op.e, op.f)
                                    .all { !it.isNaN() && !it.isInfinite() },
                                "$piece matrice finie",
                            )
                        is TransfertSvg.Cacher -> Unit
                        is TransfertSvg.Tracer ->
                            assertTrue(
                                op.d.startsWith("M") && !op.d.contains("NaN"),
                                "$piece : d illisible",
                            )
                        is TransfertSvg.Opaquer ->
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
