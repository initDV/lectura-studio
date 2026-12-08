package io.github.initdv.lectura

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Catégorie3 — humeurs de fond et émotions du texte, et surtout leur
 * **combinaison** : « un peu fatiguée + contente sur une bonne nouvelle ».
 */
class AffectTest : TestDeBase() {

    @Test
    fun chaqueEmotionDuTexteALaBonneFamille() {
        assertEquals("content", EmotionTexte.de("Bravo, c'est parfait !")?.visage)
        assertEquals("enthousiaste", EmotionTexte.de("Formidable, incroyable !")?.visage)
        assertEquals("surpris", EmotionTexte.de("Oh là, inattendu.")?.visage)
        assertEquals("triste", EmotionTexte.de("Dommage, c'est triste.")?.visage)
        assertEquals("gene", EmotionTexte.de("Oups, désolé.")?.visage)
        assertEquals("tendre", EmotionTexte.de("Doucement, mon ami.")?.visage)
        assertEquals("pensif", EmotionTexte.de("Hmm, peut-être.")?.visage)
        assertEquals("curieux", EmotionTexte.de("Tiens, intéressant.")?.visage)
        // Texte neutre : aucune émotion.
        assertNull(EmotionTexte.de("Le cercle a un rayon."))
        assertNull(EmotionTexte.de(""))
    }

    @Test
    fun lIntensiteMonteAvecLesOccurrences() {
        val une = assertNotNull(EmotionTexte.de("Bravo."))
        val trois = assertNotNull(EmotionTexte.de("Bravo ! Bravo ! Bravo !"))
        assertTrue(trois.force > une.force, "force plate : ${une.force} / ${trois.force}")
        assertTrue(une.force in 0.5..1.0 && trois.force <= 1.0)
    }

    @Test
    fun lesDeuxCouchesSeCombinentSansSAnnuler() {
        // Être fatiguée ET contente : les deux restent lisibles.
        val fatigueContente = EtatAffectif(
            humeur = HumeurDeFond.Fatigue,
            emotion = EmotionTexte.de("Bravo, c'est parfait !"),
        )
        assertTrue(
            fatigueContente.fatigue(0f) > 0.4f,
            "la fatigue de l'humeur est perdue : ${fatigueContente.fatigue(0f)}",
        )
        assertEquals("content", fatigueContente.emotion?.visage)
        assertTrue(
            fatigueContente.valence > HumeurDeFond.Fatigue.valence,
            "l'émotion ne colore pas la valence",
        )
        // Et l'inverse : humeur détendue + tristesse ponctuelle.
        val detendueTriste = EtatAffectif(
            humeur = HumeurDeFond.Detendu,
            emotion = EmotionTexte.de("Dommage, c'est triste."),
        )
        assertTrue(
            detendueTriste.valence < 0.0,
            "la tristesse n'abaisse pas la valence : ${detendueTriste.valence}",
        )
        // Les deux valences restent dans le plan de Russell.
        for (a in listOf(fatigueContente, detendueTriste)) {
            assertTrue(a.valence in -1.0..1.0 && a.arousal in -1.0..1.0)
        }
    }

    @Test
    fun chaqueHumeurAlimenteLaVieAutonome() {
        // Une humeur fatiguée relève la fatigue de la catégorie1…
        assertEquals(
            HumeurDeFond.Fatigue.fatigue.toFloat(),
            EtatAffectif(HumeurDeFond.Fatigue).fatigue(0f),
            "l'humeur n'alimente pas la fatigue",
        )
        // … sans jamais écraser une fatigue de projet plus forte.
        assertEquals(0.9f, EtatAffectif(HumeurDeFond.Fatigue).fatigue(0.9f))
        // Une humeur en attente installe un plancher d'ennui.
        assertTrue(EtatAffectif(HumeurDeFond.Ennui).ennuiMinimal() > 0.3f)
        assertEquals(0.0f, EtatAffectif(HumeurDeFond.Detendu).ennuiMinimal())
    }

    @Test
    fun leCorpsSuitLaValenceEtLEveil() {
        val joie = EtatAffectif(HumeurDeFond.Detendu, EmotionTexte.de("Bravo !"))
            .corps()
        assertTrue(joie.chest > 0.0, "la joie ne redresse pas la poitrine")
        assertTrue(joie.sourire > 0.0, "la joie ne sourit pas")
        val tristesse = EtatAffectif(HumeurDeFond.Detendu, EmotionTexte.de("Dommage."))
            .corps()
        assertTrue(tristesse.pitch > 0.0, "la tristesse ne baisse pas la tête")
        assertTrue(tristesse.gazeY > 0.0, "la tristesse ne baisse pas le regard")
        // La tristesse tasse la poitrine et baisse la tête, sans renverser
        // la posture (bornes du rig).
        assertTrue(tristesse.chest <= 0.0 && tristesse.pitch <= 1.0)
        // L'état NEUTRE ne bouge rien : banc intact.
        assertTrue(EtatAffectif.NEUTRE.corps().estNul)
    }

    @Test
    fun leRigNeBougePasAuReposEtBougeAvecLEmotion() {
        val doc = MemoireSvg.document(
            Personnage.Aicha.id!!,
            CataloguePersonnages.svg.getValue(Personnage.Aicha.id!!),
        )
        val lunettes = lunettesDuDocument(doc)
        // NEUTRE = même carte que le moteur (références du banc).
        assertEquals(
            rigAicha(850L, lunettes),
            rigAicha(850L, lunettes, cue = null, vie = VieAutonome.NEUTRE,
                affect = EtatAffectif.NEUTRE),
        )
        // Émotion : le corps et les lèvres changent, sans NaN.
        val joie = EtatAffectif(HumeurDeFond.Detendu, EmotionTexte.de("Bravo !"))
        val rig = rigAicha(850L, lunettes, affect = joie)
        assertTrue("levres-repos" in rig, "pas de sourire dans la carte : ${rig.keys}")
        assertTrue(rig != rigAicha(850L, lunettes), "l'émotion ne change rien")
        val pose = poseReposAffect(850L, joie)
        assertTrue(pose.sourire > 0.0 && pose.chest > 0.0)
        assertTrue(pose.pitchDeg.isFinite() && pose.gazeY.isFinite())
    }

    @Test
    fun lHumeurFatigueeColoreLeCorpsSansEmotion() {
        // Une humeur fatiguée, sans aucun mot déclencheur : le corps doit
        // déjà s'affaisser — preuve que la couche de fond n'est pas qu'un
        // visage. (L'humeur détendue est l'état de référence : neutre.)
        val fatigue = EtatAffectif(HumeurDeFond.Fatigue)
        val pose = poseReposAffect(850L, fatigue)
        val reference = poseReposAffect(850L, EtatAffectif.NEUTRE)
        assertTrue(pose.chest < reference.chest, "poitrine non affaissée")
        assertTrue(pose.pitchDeg > reference.pitchDeg, "tête non baissée")
        assertTrue(pose.gazeY > reference.gazeY, "regard non baissé")
    }
}
