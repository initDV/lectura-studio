package io.github.initdv.lectura

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/**
 * Catégorie1 — vie autonome : ennui dans le silence, fatigue, enveloppes
 * rares, et surtout la garantie « NEUTRE = zéro delta » qui protège les
 * références du banc v1.1.6.
 */
class VieAutonomeTest : TestDeBase() {

    @Test
    fun ennuiRespecteLaGracePuisMonte() {
        assertEquals(0f, VieAutonome.deSilence(0L).ennui)
        assertEquals(0f, VieAutonome.deSilence(VieAutonome.GRACE_SILENCE_MS).ennui)
        //1,5 s de grâce +3,5 s de montée → plein à5 s de silence.
        assertEquals(1f, VieAutonome.deSilence(5_000L).ennui)
        // Croissance monotone.
        val a = VieAutonome.deSilence(2_500L).ennui
        val b = VieAutonome.deSilence(3_500L).ennui
        assertTrue(a in 0f..1f && b > a, "ennui non monotone : $a → $b")
    }

    @Test
    fun laParoleRemetLAEnnuiAZero() {
        assertEquals(0f, VieAutonome.deSilence(0L).ennui)
        assertEquals(0f, VieAutonome.deSilence(100L).ennui)
    }

    @Test
    fun fatigueAutonomeDansUnSilenceTresLong() {
        // Rien avant30 s (spec1.3 : « sans mot déclencheur fort », mais
        // pas instantané non plus), puis croissance plafonnée.
        assertEquals(0f, VieAutonome.deSilence(29_000L).fatigue)
        val lente = VieAutonome.deSilence(60_000L).fatigue
        assertTrue(lente > 0f && lente < VieAutonome.FATIGUE_AUTO_MAX, "fatigue=$lente")
        assertEquals(
            VieAutonome.FATIGUE_AUTO_MAX,
            VieAutonome.deSilence(10 * 60_000L).fatigue,
        )
        // La fatigue du projet (étape3) passe avant l'autonome.
        assertEquals(
            0.8f,
            VieAutonome.deSilence(0L, fatigue = 0.8f).fatigue,
        )
    }

    @Test
    fun deltasExactementNullesAuRepos() {
        // Les références du banc (repos v1.1.6) dépendent de cette identité :
        // à NEUTRE, aucun champ ne doit bouger, à aucun instant.
        for (t in listOf(0.0, 0.85, 1.0, 5.0, 17.4, 60.0, 3_600.0)) {
            assertEquals(DeltaVie(), VieAutonome.NEUTRE.deltas(t), "t=$t")
        }
        // Idem pour un état qui reste à zéro (parole en cours).
        assertEquals(DeltaVie(), VieAutonome(0f, 0f).deltas(42.0))
    }

    @Test
    fun ennuiTasseLeCorpsEtBaisseLeRegard() {
        val d = VieAutonome(ennui = 1f).deltas(10.0)
        assertTrue(d.torse > 0.0, "torse pas affaissé")
        assertTrue(d.pitch > 0.0, "tête pas en avant")
        assertTrue(d.gazeY > 0.0, "regard pas vers le bas")
        assertTrue(d.gazeX != 0.0, "regard pas qui s'égare")
        assertTrue(d.weight != 0.0, "pas de transfert de poids")
        // Contre-point de hanche du moteur : −0,35 du poids, plus le coup
        // de talon (pulsation, bornée à ±0,4).
        assertTrue(
            kotlin.math.abs(d.hip + 0.35 * d.weight) <= 0.4 + 1e-9,
            "hanche découplée du poids : hip=${d.hip} weight=${d.weight}",
        )
    }

    @Test
    fun fatiguePencheEtRalentit() {
        val d = VieAutonome(fatigue = 1f).deltas(10.0)
        assertTrue(d.pitch > 0.0 && d.settle > 0.0, "posture pas affaissée")
        // Clignement long : il tombe dans une fenêtre de5,2 s ; sur12 s
        // il s'en présente forcément un.
        var vu = 0.0
        for (i in 0 until 1_200) vu = maxOf(vu, VieAutonome(fatigue = 1f).deltas(i / 100.0).blink)
        assertTrue(vu > 0.5, "pas de clignement long : $vu")
        assertTrue(d.flexL > 0.0 && d.flexR > 0.0, "coudes pas plus lourds")
        assertTrue(d.tilt != 0.0, "tête pas penchée")
        // Respiration plus lente : à une autre phase du temps, le delta
        // change de signe (sinusoïde ~7 s contre3,4 s au repos).
        val a = VieAutonome(fatigue = 1f).deltas(1.0).breath
        val b = VieAutonome(fatigue = 1f).deltas(4.5).breath
        assertTrue(a * b < 0.0, "respiration pas plus lente : $a / $b")
    }

    @Test
    fun soupirIrrégulierEtSeulementDansLEnnui() {
        // Sous le seuil d'ennui : jamais de soupir.
        assertEquals(0.0, soupirA(0.2, 0.0, 10.0))
        assertEquals(0.0, soupirA(0.34, 0.0, 10.0))
        // Ennui installé : le soupir se déclenche par fenêtres, avec des
        // durées différentes (6 à9 s) — on ne retombe jamais sur un rythme.
        var pics = 0
        var max = 0.0
        var precedent = 0.0
        var changements = 0
        for (i in 0 until 12_000) {
            val t = i / 100.0 //2 min, pas de100 ms
            val v = soupirA(1.0, 0.0, t)
            if (v > 0.5 && precedent <= 0.5) pics++
            if (v > max) max = v
            if (v == 0.0 && precedent != 0.0) changements++
            precedent = v
        }
        assertTrue(pics in 4..9, "soupirs toutes14–19 s en2 min : $pics")
        assertTrue(max > 0.9, "enveloppe de soupir jamais montée : $max")
        assertTrue(changements >= pics, "retombées manquantes")
        // La fatigue fait soupirer même sans ennui (1.3).
        var picsFatigue = 0
        for (i in 0 until 12_000) {
            if (soupirA(0.0, 1.0, i / 100.0) > 0.5) {
                if (i == 0 || soupirA(0.0, 1.0, (i - 1) / 100.0) <= 0.5) picsFatigue++
            }
        }
        assertTrue(picsFatigue in 3..11, "soupirs de fatigue : $picsFatigue")
    }

    @Test
    fun agitationDesPiedsSeuilleEtIrreguliere() {
        // Sous0,55 d'ennui : rien (pas de pieds qui bougent en silence bref).
        assertEquals(0.0, agitationA(0.5, 10.0))
        // Ennui marqué : des bourdes, jamais en continu.
        var actif = 0
        for (i in 0 until 6_000) {
            if (agitationA(1.0, i / 100.0) > 0.0) actif++
        }
        assertTrue(actif in 500..3_500, "bourdes ni absentes ni permanentes : $actif")
        // Périodes indépendantes : sur2 min, il existe des instants de
        // soupir sans agitation et inversement (jamais calés ensemble).
        var soupirSeul = false
        var agitationSeule = false
        for (i in 0 until 1_200) {
            val t = i / 10.0
            val s = soupirA(1.0, 0.0, t)
            val g = agitationA(1.0, t)
            if (s > 0.5 && g == 0.0) soupirSeul = true
            if (g > 0.5 && s == 0.0) agitationSeule = true
        }
        assertTrue(soupirSeul && agitationSeule, "soupirs et pieds calés ensemble")
    }

    @Test
    fun laMainFrotteLaCuisseSansEtrePermanente() {
        // Geste rare : présent dans une fenêtre d'ennui soutenu, absent
        // ailleurs (jamais un frôlement continu).
        var actif = 0
        for (i in 0 until 6_000) {
            if (VieAutonome(ennui = 1f).deltas(i / 100.0).mainVetement > 0.0) actif++
        }
        assertTrue(actif in 200..1_500, "frôlement ni absent ni permanent : $actif")
        // Éteint sous le demi-ennui.
        assertEquals(0.0, VieAutonome(ennui = 0.4f).deltas(12.0).mainVetement)
    }

    @Test
    fun lesPiedsSAgitentDUnCotePuisDeLAutre() {
        // Ennui marqué : les deux pieds ne battent jamais ensemble, et
        // l'appui se déplace vers le pied stable.
        var coteGauche = false
        var coteDroit = false
        for (i in 0 until 2_000) {
            val d = VieAutonome(ennui = 1f).deltas(i / 100.0)
            assertTrue(
                !(d.talonL > 0.0 && d.talonR > 0.0),
                "les deux talons se lèvent à t=${i / 100.0}",
            )
            if (d.talonL > 0.0) coteGauche = true
            if (d.talonR > 0.0) coteDroit = true
            if (d.talonL > 0.0 || d.talonR > 0.0) {
                assertTrue(d.pulsation > 0.0, "coup de talon sans pulsation du bassin")
            }
        }
        assertTrue(coteGauche && coteDroit, "un seul pied s'agite jamais")
    }

    @Test
    fun leRigDuBureauAppliqueLesTalons() {
        // Ennui marqué : les chaussures basculent sur leur orteil, et sur
        // un fichier du catalogue (pièces vérifiées par ReposAichaTest).
        val doc = MemoireSvg.document(
            Personnage.Aicha.id!!,
            CataloguePersonnages.svg[Personnage.Aicha.id]!!,
        )
        val lunettes = lunettesDuDocument(doc)
        var vu = false
        for (i in 300 until 900) { //30 s à90 s : agitation installée
            val rig = rigAicha(i * 100L, lunettes, vie = VieAutonome(ennui = 1f))
            val gauche = rig["chaussure-l"]?.any { it is TransfertSvg.Tourner } == true
            val droite = rig["chaussure-r"]?.any { it is TransfertSvg.Tourner } == true
            if (gauche || droite) vu = true
            assertTrue(!(gauche && droite), "les deux talons ensemble à t=$i")
        }
        assertTrue(vu, "les pieds ne s'agitent jamais")
        // Au repos exact : aucune op de pied dans la carte.
        val repos = rigAicha(850L, lunettes)
        assertTrue(!repos.containsKey("chaussure-l") && !repos.containsKey("chaussure-r"))
    }

    @Test
    fun laPoseExposeLesCoupDeTalonEtLeFrottement() {
        // La pose du bureau porte les deltas : ce sont eux que lisent les
        // ops `chaussure-*` et `poignet-l` (vérifié sur le rig ci-dessous).
        val repos = poseReposVie(850L, VieAutonome.NEUTRE)
        assertEquals(0.0, repos.talonL)
        assertEquals(0.0, repos.talonR)
        assertEquals(0.0, repos.mainVetement)
        var talon = 0.0
        var vetement = 0.0
        for (i in 0 until 6_000) {
            val p = poseReposVie(i * 100L, VieAutonome(ennui = 1f))
            talon = maxOf(talon, p.talonL, p.talonR)
            vetement = maxOf(vetement, p.mainVetement)
            assertTrue(!(p.talonL > 0.0 && p.talonR > 0.0), "deux talons à t=$i")
        }
        assertTrue(talon > 1.0, "talon jamais levé : $talon")
        assertTrue(vetement > 0.5, "main jamais sur la cuisse : $vetement")
    }

    @Test
    fun leFrottementDeLaCuissePasseParLePoignet() {
        // Trouve un instant de frôlement installé et vérifie que le poignet
        // gauche reçoit une op de plus (la main glisse) — et pas le droit.
        var vue = false
        val doc = MemoireSvg.document(
            Personnage.Aicha.id!!,
            CataloguePersonnages.svg[Personnage.Aicha.id]!!,
        )
        for (i in 0 until 4_000) {
            val t = i / 100.0
            val d = VieAutonome(ennui = 1f).deltas(t)
            if (d.mainVetement < 0.5) continue
            val rig = rigAicha(
                (t * 1000).toLong(),
                lunettesDuDocument(doc),
                vie = VieAutonome(ennui = 1f),
            )
            val gauche = rig.getValue("poignet-l")
            val droit = rig.getValue("poignet-r")
            assertTrue(gauche.size == 4, "poignet gauche sans frôlement : $gauche")
            assertTrue(droit.size == 3, "poignet droit touché : $droit")
            vue = true
            break
        }
        assertTrue(vue, "aucun frôlement trouvé en40 s d'ennui")
    }

    @Test
    fun lHorlogePartDuReposEtCompteLeSilence() {
        // Séquence d'images : 0 → 1,5 s de silence → parole → nouveau silence.
        val h = HorlogeVie()
        h.depart()
        val ms = 1_000_000L // 1 ms en nanos
        h.avancer(500 * ms, parle = false) // première image : zéro
        assertEquals(0L, h.silenceMs())
        h.avancer(1_000 * ms, parle = false)
        assertEquals(500L, h.silenceMs())
        h.avancer(2_000 * ms, parle = true) // la parole remet à zéro
        assertEquals(0L, h.silenceMs())
        h.avancer(3_400 * ms, parle = false)
        assertEquals(1_400L, h.silenceMs())
        // Publication throttlée : 1 image sur4.
        val p = HorlogeVie()
        p.depart()
        val publications = (1..16).count { i ->
            p.avancer(i * 16L * ms, parle = false)
            p.doitPublier()
        }
        assertEquals(4, publications)
    }

    @Test
    fun leRigDuBureauSansVieResteIdentique() {
        // Régression : le défaut (NEUTRE) doit produire exactement la même
        // carte que l'ancien code, références du banc comprises.
        val lunettes = false
        assertEquals(
            rigAicha(850L, lunettes),
            rigAicha(850L, lunettes, cue = null, vie = VieAutonome.NEUTRE),
        )
        // Avec de la vie, la scène change bien (sinon la catégorie1 ne
        // se verrait nulle part).
        val anime = rigAicha(850L, lunettes, cue = null, vie = VieAutonome(ennui = 1f))
        assertTrue(
            anime != rigAicha(850L, lunettes),
            "l'ennui ne bouge rien au bureau",
        )
    }
}
