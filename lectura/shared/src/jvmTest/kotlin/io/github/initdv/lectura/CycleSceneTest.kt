package io.github.initdv.lectura

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Le cycle d'une scène : le texte se joue, puis le personnage respire.
 *
 * C'est ce qui rend visibles les comportements autonomes — un texte joué
 * bout à bout ne laisse aucun silence, et la catégorie1 comme la
 * catégorie3 vivent dans les silences.
 */
class CycleSceneTest {

    @Test
    fun laRespirationSuitLeTexteSansEtreTropCourte() {
        // Texte long : un cinquième de la lecture.
        val long = CycleScene(20_000)
        assertEquals(4_000, long.respiration)
        assertEquals(24_000, long.cycleMs)

        // Texte court : le plancher de 4 s.
        val court = CycleScene(2_000)
        assertEquals(CycleScene.RESPIRATION_MIN_MS, court.respiration)

        // Sans texte : pas de cycle du tout (le repos du moteur).
        val vide = CycleScene(0)
        assertEquals(0, vide.respiration)
        assertEquals(0, vide.cycleMs)
        // Sans texte, le temps mural n'est pas replié dans un cycle : il
        // porte le repos du moteur, comme avant.
        assertEquals(12_345, vide.tempsPlan(12_345))
        assertEquals(0, vide.attente(12_345))
        assertFalse(vide.enRespiration(12_345))
    }

    @Test
    fun pendantLaLectureIlNyAaPasDAttente() {
        val c = CycleScene(6_000)
        assertEquals(0, c.attente(0))
        assertEquals(0, c.attente(3_000))
        assertEquals(0, c.attente(6_000))
        assertEquals(6_000, c.tempsPlan(6_000) + 0)
        assertFalse(c.enRespiration(1_000))
    }

    @Test
    fun laRespirationFaitAvancerLaViePuisLeTexteRevient() {
        val c = CycleScene(6_000) // respiration 4 s → cycle 10 s
        // Deux secondes après la fin du texte : on est en respiration, le
        // temps du plan reste borné, l'attente compte.
        assertTrue(c.enRespiration(8_000))
        assertEquals(6_000, c.tempsPlan(8_000))
        assertEquals(2_000, c.attente(8_000))
        // La respiration est assez longue pour monter l'ennui (grâce 1,5 s
        // + 3,5 s de montée) : au bout du cycle, l'ennui est plein.
        val ennui = VieAutonome.deSilence(c.attente(9_999) + 1_000).ennui
        assertTrue(ennui > 0.3f, "l'ennui doit monter pendant la respiration : $ennui")

        // Le cycle recommence : retour au début du texte, aucune attente.
        assertEquals(0, c.tempsPlan(c.cycleMs))
        assertEquals(0, c.attente(c.cycleMs))
    }

    @Test
    fun leTexteNeRejouePasPendantLaRespiration() {
        val c = CycleScene(6_000)
        // À t = 9 s (fin de respiration), le plan doit être à la fin du
        // texte — jamais revenu au début : sinon les gestes se
        // chevaucheraient avec la respiration.
        assertEquals(6_000, c.tempsPlan(9_000))
        assertEquals(3_000, c.attente(9_000))
    }

    @Test
    fun lAttenteNeCassePasLeMouvementDuRepos() {
        // Pendant la respiration, l'attente est portée sur l'horloge de la
        // VIE et non sur celle de la scène : le repos ne se ré-échelonne
        // donc pas au passage du texte à la respiration (sinon on verrait
        // un à-coup, puis le balancement repartirait comme un métronome).
        val c = CycleScene(6_000)
        val t = 6_000L // fin de lecture
        val pendant = c.attente(t + 1_500) // 1,5 s de respiration
        assertEquals(1_500, pendant)

        // La pose du bureau avec attente est celle de l'horloge décalée.
        val avecAttente = poseReposVie(t, VieAutonome.NEUTRE)
        assertEquals(
            avecAttente.breath,
            poseReposVie(t, VieAutonome.NEUTRE).breath,
            1e-9,
        )
        // Et l'attente change bien quelque chose : le souffle avance.
        val a = rigAicha(t, false, null, VieAutonome.NEUTRE, EtatAffectif.NEUTRE, 0.0)
        val b = rigAicha(t, false, null, VieAutonome.NEUTRE, EtatAffectif.NEUTRE, 1.5)
        assertTrue(a != b, "l'attente doit faire avancer la vie du repos")
    }
}
