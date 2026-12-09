package io.github.initdv.lectura

import kotlin.math.abs
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Les gestes parasites et scénarisés de l'ancien : durées, amplitudes,
 * fenêtres. Ce sont eux qui font qu'un personnage ne reste jamais figé.
 */
class GestesParasitesTest {

    @Test
    fun lesDureesDesGestesSontCellesDeLAncien() {
        assertEquals(650L, GestesParasites.DUREES["hoche"])
        assertEquals(750L, GestesParasites.DUREES["secoue"])
        assertEquals(380L, GestesParasites.DUREES["sursaut"])
        assertEquals(1400L, GestesParasites.DUREES["coucou"])
        assertEquals(500L, GestesParasites.DUREES["sursaut_fort"])
        assertEquals(700L, GestesParasites.DUREES["sursaut_double"])
        assertEquals(1100L, GestesParasites.DUREES["hoche_lent"])
        assertEquals(800L, GestesParasites.DUREES["dodeline"])
        assertEquals(500L, GestesParasites.DUREES["tremble"])
        assertEquals(9, GestesParasites.DUREES.size, "GESTES de l'ancien")
    }

    @Test
    fun unHochementVaEtVient() {
        // Le hochement : 4π sur la fenêtre, amorti, nul aux deux bouts.
        val debut = GestesParasites.impulsion("hoche", 0.0, 1.0, 1.0)
        val milieu = GestesParasites.impulsion("hoche", 0.5, 1.0, 1.0)
        val fin = GestesParasites.impulsion("hoche", 0.999, 1.0, 1.0)
        assertEquals(0.0, debut.gy, 1e-9)
        assertTrue(abs(fin.gy) < 0.05, "le geste retombe : ${fin.gy}")
        // 4π sur la fenêtre : u = 0,125 donne sin(π/2) = 1, soit le maximum.
        val pic = GestesParasites.impulsion("hoche", 0.125, 1.0, 1.0)
        assertTrue(abs(pic.gy) > 0.1, "le hochement passe par un maximum : ${pic.gy}")
        // Hors fenêtre : rien du tout.
        assertTrue(!GestesParasites.impulsion("hoche", 1.2, 1.0, 1.0).actif)
    }

    @Test
    fun leSursautLEveLeCorps() {
        // Négatif = vers le haut (repère SVG de l'ancien).
        val u = GestesParasites.impulsion("sursaut", 0.5, 1.0, 1.0)
        assertTrue(u.saut < 0, "un sursaut lève le corps : ${u.saut}")
        val fort = GestesParasites.impulsion("sursaut_fort", 0.5, 1.0, 1.0)
        assertTrue(fort.saut < u.saut, "le sursaut fort est plus ample")
        val double = GestesParasites.impulsion("sursaut_double", 0.25, 1.0, 1.0)
        assertTrue(double.saut < 0, "le sursaut double saute aussi")
    }

    @Test
    fun leCoucouSalueDeLaMain() {
        val u = GestesParasites.impulsion("coucou", 0.5, 1.0, 1.0)
        assertTrue(u.salut > 0.9, "le bras se lève : ${u.salut}")
        assertTrue(abs(u.agite) <= 22.0, "la main s'agite dans la limite de l'ancien")
    }

    @Test
    fun lesDeuxScenesOntLesKeyframesDeLAncien() {
        assertEquals(2000L, GestesParasites.Scene.Gratter.dureeMs)
        assertEquals(1500L, GestesParasites.Scene.Lunettes.dureeMs)
        // Au début et à la fin, la main revient au corps. (À 0,999 on est
        // encore dans la dernière interpolation : la fin exacte est 1,0,
        // où l'ancien sortait de la scène.)
        assertEquals(GestesParasites.ScenePose(), GestesParasites.scene(GestesParasites.Scene.Gratter, 0.0))
        assertEquals(GestesParasites.ScenePose(), GestesParasites.scene(GestesParasites.Scene.Lunettes, 1.0))
        assertTrue(GestesParasites.scene(GestesParasites.Scene.Lunettes, 1.2) == GestesParasites.ScenePose())
        // Au milieu, la main est à la tête.
        val milieu = GestesParasites.scene(GestesParasites.Scene.Gratter, 0.5)
        assertTrue(milieu.armR < -100, "le bras monte vers la tête : ${milieu.armR}")
        assertTrue(milieu.headR < 0, "la tête se penche")
    }

    @Test
    fun unParasiteArriveViteQuandRienNeSePasse() {
        // Première fenêtre : 4 à 7 s (l'ancien ne laissait jamais plus de
        // 7 s sans un micro-mouvement).
        val m = GestesParasites.Moteur(reduced = false, graine = 3)
        assertTrue(m.prochainMs in 4_000L..7_000L, "premier parasite : ${m.prochainMs} ms")
        // À 10 s, il s'est forcément passé quelque chose.
        var bouge = false
        var t = 0L
        while (t <= 10_000L) {
            m.avancer(t, false, false, 0.0, 1.0)
            val micro = m.micro(t, 1.0)
            if (micro.epauleG != 0.0 || micro.epauleD != 0.0 || micro.coudeG != 0.0 || micro.coudeD != 0.0) bouge = true
            if (m.sceneA(t) != GestesParasites.ScenePose()) bouge = true
            t += 16
        }
        assertTrue(bouge, "en 10 s de silence, le personnage doit bouger")
    }

    @Test
    fun leSilenceNeDureJamaisTropLongtemps() {
        // Sur 60 s de repos, aucune fenêtre de plus de 16 s sans mouvement
        // (le maximum de l'ancien : 12 à 18 s pendant la parole, 9 à 15 s
        // pour les scènes).
        val m = GestesParasites.Moteur(reduced = false, graine = 11)
        var dernierMouvement = 0L
        var trouMax = 0L
        var t = 0L
        while (t <= 60_000L) {
            m.avancer(t, false, false, 0.0, 1.0)
            val micro = m.micro(t, 1.0)
            val bouge = micro.epauleG != 0.0 || micro.epauleD != 0.0 ||
                micro.coudeG != 0.0 || micro.coudeD != 0.0 ||
                m.sceneA(t) != GestesParasites.ScenePose()
            if (bouge) dernierMouvement = t
            trouMax = maxOf(trouMax, t - dernierMouvement)
            t += 16
        }
        assertTrue(trouMax <= 16_000L, "trou de ${trouMax} ms sans mouvement")
    }

    @Test
    fun reduitAucunParasite() {
        // `prefers-reduced-motion` : l'ancien ne déclenchait rien.
        val m = GestesParasites.Moteur(reduced = true, graine = 5)
        var t = 0L
        var bouge = false
        while (t <= 20_000L) {
            m.avancer(t, false, false, 0.0, 1.0)
            val micro = m.micro(t, 1.0)
            if (micro != GestesParasites.Micro() || m.sceneA(t) != GestesParasites.ScenePose()) bouge = true
            t += 16
        }
        assertTrue(!bouge, "mouvement réduit : aucun parasite")
    }

    @Test
    fun lesTiragesSontReproductibles() {
        // Deux tirages identiques donnent la même suite — l'export doit
        // ressembler à ce qu'on a vu à l'écran.
        fun suite(graine: Int): List<Long> {
            val m = GestesParasites.Moteur(false, graine)
            val out = mutableListOf<Long>()
            var t = 0L
            while (t <= 30_000L) {
                m.avancer(t, false, false, 0.0, 1.0)
                if (m.sceneA(t) != GestesParasites.ScenePose()) out += t
                t += 100
            }
            return out
        }
        assertEquals(suite(4), suite(4))
    }
}
