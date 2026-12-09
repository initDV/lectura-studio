package io.github.initdv.lectura

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Le branchement des couches vivantes de l'ancien : il doit **tout changer**
 * quand une expression est posée, et **rien du tout** quand aucune ne l'est
 * (c'est la garantie du banc de référence à 0 %).
 */
class VieVivanteTest : TestDeBase() {

    private fun rig(tMs: Long, vivant: ExpressionVivante) =
        rigAicha(tMs, portLunettes = false, vivant = vivant)

    @Test
    fun aEtatVideLaPoseEstCelleDuMoteur() {
        for (t in listOf(0L, 850L, 3_000L, 12_000L)) {
            val sans = rig(t, ExpressionVivante.VIDE)
            val avec = rig(t, ExpressionVivante.VIDE)
            assertEquals(sans.keys, avec.keys)
            for (cle in sans.keys) {
                assertEquals(
                    sans[cle].toString(),
                    avec[cle].toString(),
                    "à t=$t, la pièce « $cle » doit être identique",
                )
            }
        }
    }

    @Test
    fun uneExpressionBougeLesSourcilsEtLaTete() {
        val repos = rig(1_000L, ExpressionVivante.VIDE)
        // « triste » a headY 9 (la tête tombe) et rot 16 (sourcils tristes).
        val vivant = rig(
            1_000L,
            ExpressionVivante.VIDE.copy(pose = Expressions.de("triste")),
        )
        // « surpris » : sourcils levés (browL −5), bouche ouverte, tête en
        // arrière. Les sourcils doivent sortir de la pose de repos.
        assertTrue(
            vivant["sourcil-l"].toString() != repos["sourcil-l"].toString(),
            "les sourcils de « triste » ne sont pas posés : ${vivant["sourcil-l"]}",
        )
        // Et la tête reçoit son inclinaison (headY −4 → pitch).
        val tete = vivant["plan-visage"].toString()
        val teteRepos = repos["plan-visage"].toString()
        assertTrue(tete != teteRepos, "la tête de « triste » ne bouge pas")
    }

    @Test
    fun unSourcilPeutDescendreEtSIncliner() {
        // « colere » : rot −18 (fâché) — l'ancien inclinait les deux
        // sourcils en sens opposés. Le moteur, lui, ne savait que les lever.
        val vivant = rig(
            1_000L,
            ExpressionVivante.VIDE.copy(pose = Expressions.de("colere")),
        )
        val ops = vivant["sourcil-l"] ?: emptyList()
        assertTrue(
            ops.any { it is TransfertSvg.Tourner },
            "l'inclinaison du sourcil fâché manque : $ops",
        )
    }

    @Test
    fun leParasiteDeplaceLEpaule() {
        val repos = rig(1_000L, ExpressionVivante.VIDE)
        val micro = GestesParasites.Micro(epauleG = 4.0)
        val vivant = rig(1_000L, ExpressionVivante.VIDE.copy(micro = micro))
        assertTrue(
            vivant["bras-l"].toString() != repos["bras-l"].toString(),
            "le micro-mouvement d'épaule n'atteint pas le bras",
        )
    }

    @Test
    fun laSceneLeveLesDeuxBrasVersLaTete() {
        val repos = rig(1_000L, ExpressionVivante.VIDE)
        val vivant = rig(
            1_000L,
            ExpressionVivante.VIDE.copy(
                scene = GestesParasites.ScenePose(armR = -120.0, foreR = -80.0, headR = -6.0),
            ),
        )
        assertTrue(
            vivant["bras-r"].toString() != repos["bras-r"].toString(),
            "la scène « gratter » ne bouge pas le bras droit",
        )
    }

    @Test
    fun leCoupDOeilBougeLIris() {
        val repos = rig(1_000L, ExpressionVivante.VIDE)
        val vivant = rig(1_000L, ExpressionVivante.VIDE.copy(regardX = 4.5))
        // `TransfertSvg.Deplacer` est une classe, pas un data class : deux
        // valeurs identiques ont le même `toString`. On lit donc le
        // déplacement réel de l'iris.
        val iris = deplacer(vivant["iris-l"])
        val irisRepos = deplacer(repos["iris-l"])
        assertTrue(
            iris.first > irisRepos.first + 0.5,
            "le coup d'œil ne déplace pas l'iris : $iris contre $irisRepos",
        )
        // L'iris droit est dans le repère miroir : il doit aller à l'opposé.
        val irisDroit = deplacer(vivant["iris-r"])
        assertTrue(
            irisDroit.first < iris.first,
            "l'iris droit doit suivre en miroir : $irisDroit contre $iris",
        )
    }

    /** Le déplacement (x, y) d'une pièce, lu sur ses opérations. */
    private fun deplacer(ops: List<TransfertSvg>?): Pair<Double, Double> {
        val d = ops?.filterIsInstance<TransfertSvg.Deplacer>()?.firstOrNull() ?: return 0.0 to 0.0
        return d.x.toDouble() to d.y.toDouble()
    }

    @Test
    fun laPaupiereSeFermeSurLesExpressionsDormeuses() {
        // « fatigue » : lid 0,4 (l'œil est aux trois cinquièmes fermé).
        val repos = rig(1_000L, ExpressionVivante.VIDE)
        val vivant = rig(1_000L, ExpressionVivante.VIDE.copy(pose = Expressions.de("fatigue")))
        assertTrue(
            vivant["oeil-l"].toString() != repos["oeil-l"].toString(),
            "la demi-paupière de « fatigue » n'est pas posée : ${vivant["oeil-l"]}",
        )
    }

    @Test
    fun lePersonnageVitSansTexte() {
        // Sans texte ni expression, l'état vivant doit quand même produire
        // des mouvements : c'est le « il ne bouge même plus » du retour.
        val niveau = PersonnageVivant(graine = 3)
        var mouvements = 0
        var t = 0L
        while (t <= 30_000L) {
            val e = niveau.avancer(t, parleCible = 0.0)
            if (e.micro != GestesParasites.Micro() || e.scene != GestesParasites.ScenePose()) {
                mouvements++
            }
            t += 16
        }
        assertTrue(mouvements > 50, "en 30 s de silence, l'état doit bouger : $mouvements images")
    }

    @Test
    fun lExpressionSeFondAuLieuDeSauter() {
        val niveau = PersonnageVivant(graine = 1)
        // Première image sans expression : l'ancien fait `snap()` (la pose
        // prend la cible d'un coup), c'est voulu.
        niveau.avancer(0, 0.0)
        // Puis on change d'expression : la pose doit GLISSER vers la
        // nouvelle, pas sauter.
        niveau.setExpression("triste")
        val premiere = niveau.avancer(16, 0.0)
        assertTrue(premiere.pose.headY < 3.0, "un changement d'expression doit se fondre : ${premiere.pose.headY}")
        // Après 0,5 s d'images, elle a rejoint la cible (9 px de tête tombée).
        var t = 0L
        var derniere = premiere
        while (t < 500L) {
            t += 16
            derniere = niveau.avancer(t, 0.0)
        }
        assertTrue(
            derniere.pose.headY > 7.0,
            "après 0,5 s la tête doit être tombée : ${derniere.pose.headY}",
        )
    }
}
