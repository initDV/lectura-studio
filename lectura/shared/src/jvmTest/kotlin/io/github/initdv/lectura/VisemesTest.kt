package io.github.initdv.lectura

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * L'articulation de la bouche : chaque voyelle doit avoir SA forme, et la
 * suite des voyelles doit se lire dans le temps. Un seul visème (« a »)
 * ouvert plus ou moins grand — l'état d'avant — échoue à tous ces tests.
 */
class VisemesTest {

    /**
     * Distance entre deux bouches dans les six champs du moteur. On ne
     * somme PAS les champs : un « i » étiré et étroit peut avoir la même
     * somme qu'un « ou » arrondi et ramassé — deux bouches opposées. La
     * géométrie se compare champ par champ, en distance euclidienne.
     */
    private fun distance(a: DoubleArray, b: DoubleArray): Double =
        kotlin.math.sqrt(a.indices.sumOf { (a[it] - b[it]) * (a[it] - b[it]) })

    @Test
    fun lesVoyellesOntChacuneLeurForme() {
        val formes = listOf(
            Viseme.A, Viseme.O, Viseme.OU, Viseme.I, Viseme.U,
            Viseme.E, Viseme.EU, Viseme.A_NASAL,
        ).associateWith { it.forme() }

        // Deux voyelles ne peuvent pas avoir la même géométrie : sinon on
        // ne lit rien sur les lèvres.
        for ((va, fa) in formes) {
            for ((vb, fb) in formes) {
                if (va == vb) continue
                assertTrue(
                    distance(fa, fb) > 0.25,
                    "$va et $vb ont quasiment la même bouche " +
                        "(distance ${distance(fa, fb)}) : ${fa.toList()} / ${fb.toList()}",
                )
            }
        }
    }

    @Test
    fun leOuestRondEtFermeLeAestLargeEtOuvert() {
        val a = Viseme.A.forme()
        val o = Viseme.O.forme()
        val ou = Viseme.OU.forme()

        // Le « a » est la bouche la plus ouverte, le « ou » la plus fermée.
        assertTrue(a[1] > o[1], "le a doit être plus ouvert que le o")
        assertTrue(o[1] > ou[1], "le o doit être plus ouvert que le ou")

        // L'arrondissement va croissant : a < o < ou, et le o/ou sont
        // réellement étroits (pas seulement « moins larges »).
        assertTrue(a[2] < o[2], "le o doit être plus rond que le a")
        assertTrue(o[2] < ou[2], "le ou doit être plus rond que le o")
        assertTrue(ou[0] < 0.8, "le ou doit être étroit : ${ou[0]}")
    }

    @Test
    fun leIestEtireLeUestEtrOit() {
        val i = Viseme.I.forme()
        val u = Viseme.U.forme()
        val a = Viseme.A.forme()

        assertTrue(i[0] > a[0], "le i s'étire plus que le a")
        assertTrue(u[0] < 0.8, "le u est étroit : ${u[0]}")
        assertTrue(u[2] > 0.8, "le u est arrondi : ${u[2]}")
        assertTrue(i[1] < 1.2, "le i est presque fermé : ${i[1]}")
    }

    @Test
    fun laLangueSeVoitSurLesDentales() {
        val dentale = Viseme.DENTALE.forme()
        assertTrue(dentale[5] >= 0.8, "la langue des dentales doit être franche : ${dentale[5]}")

        // Au repos, pas de langue : sinon le dessin ment sur la bouche fermée.
        assertEquals(0.0, Viseme.REPOS.forme()[5], 1e-9)
        // Les bilabiales non plus (m, b, p : lèvres closes).
        assertEquals(0.0, Viseme.BILABIALE.forme()[5], 1e-9)
    }

    @Test
    fun lesSifflantesMontrentLesDents() {
        assertTrue(Viseme.Sifflante.forme()[4] >= 0.6, "les dents des sifflantes : ${Viseme.Sifflante.forme()[4]}")
        assertTrue(Viseme.Sifflante.forme()[4] > Viseme.A.forme()[4])
    }

    @Test
    fun lesMotsSeDecoupentEnSyllabesLisibles() {
        // « bonjour » : deux syllabes, « bon » (nasale o) et « jour » (ou).
        val bonjour = ParoleDite.decouperEnSyllabes("bonjour")
        assertEquals(2, bonjour.size, "syllabes de bonjour : $bonjour")
        assertEquals(Viseme.O, bonjour[0].first, "le on de bonjour : $bonjour")
        assertEquals(Viseme.OU, bonjour[1].first, "le ou de bonjour : $bonjour")

        // « oui » : une seule syllabe, la voyelle ronde.
        val oui = ParoleDite.decouperEnSyllabes("oui")
        assertEquals(1, oui.size, "syllabes de oui : $oui")
        assertEquals(Viseme.OU, oui[0].first, "le ou de oui : $oui")

        // « maison » : deux syllabes, la nasale de fin est entendue.
        val maison = ParoleDite.decouperEnSyllabes("maison")
        assertEquals(2, maison.size, "syllabes de maison : $maison")
        assertEquals(Viseme.E_OUVERT, maison[0].first, "le ai de maison : $maison")
        assertEquals(Viseme.O, maison[1].first, "le on de maison : $maison")

        // Une voyelle étirée et une ronde ne mènent pas à la même bouche.
        assertTrue(
            ParoleDite.decouperEnSyllabes("lit")[0].first != ParoleDite.decouperEnSyllabes("loup")[0].first,
            "« lit » et « loup » ne doivent pas faire la même bouche",
        )
    }

    @Test
    fun chaqueSyllabeDonneSaFormeEtSaDuree() {
        // La leçon de l'ancien Lectura : c'est le MÊME découpage qui donne le
        // temps et la forme. Une syllabe = une forme de bouche tenue.
        val parole = ParoleDite("Bonjour tout le monde.")
        assertFalse(parole.vide)
        assertTrue(parole.dureeMs > 500, "durée de la parole : ${parole.dureeMs}")

        // Les syllabes lues : « bon », « jour », « tout », « le », « mon »,
        // « de » — chacune avec sa forme.
        val lues = parole.syllabesLues()
        assertTrue(lues.size >= 5, "syllabes : $lues")
        assertTrue(lues.any { it.startsWith("OU") }, "le ou de bonjour/tout : $lues")
        assertTrue(lues.any { it.startsWith("O") }, "le on de bonjour/monde : $lues")
        // La première syllabe de « bonjour » ouvre sur un « b » : la bouche
        // se ferme (bilabiale) avant de dire le « on ».
        assertEquals(Viseme.BILABIALE, ParoleDite.attaqueDe("bonj"), "l'attaque du b")
        assertEquals(Viseme.LABIODENTALE, ParoleDite.attaqueDe("voi"), "l'attaque du v")
        assertEquals(null, ParoleDite.attaqueDe("jour"), "le j ne ferme pas les lèvres")

        // Et dans le temps : plusieurs formes différentes se succèdent.
        val vus = mutableSetOf<Viseme>()
        var t = 0L
        while (t < parole.dureeMs) {
            vus += parole.visemeA(t)
            t += 15
        }
        assertTrue(vus.size >= 3, "visèmes vus : $vus")
        assertTrue(Viseme.O in vus && Viseme.OU in vus, "les voyelles du texte : $vus")
    }

    @Test
    fun laFormeEstTenuePendantLaSyllabe() {
        // Au cœur d'une syllabe, la bouche a EXACTEMENT la forme de sa
        // voyelle : c'est ce qui la rend lisible (l'ancien faisait pareil).
        val parole = ParoleDite("Ma maison est ouverte.")
        var t = 0L
        var tenues = 0
        while (t < parole.dureeMs) {
            val v = parole.visemeA(t)
            val attendue = v.forme()
            val forme = parole.formeA(t)
            // Même largeur et même arrondi que le visème (seule
            // l'ouverture respire avec l'enveloppe de la syllabe).
            if (kotlin.math.abs(forme[0] - attendue[0]) < 0.01 &&
                kotlin.math.abs(forme[2] - attendue[2]) < 0.15 * attendue[2].coerceAtLeast(0.1)
            ) tenues++
            t += 10
        }
        assertTrue(tenues > 20, "la forme de la syllabe doit être tenue, pas glissée : $tenues images")
    }

    @Test
    fun lOuvertureRespireAvecLaSyllabe() {
        val parole = ParoleDite("papa mama")
        // Au cœur d'une syllabe ouverte, l'ouverture est proche du maximum ;
        // aux bords, elle se referme — c'est une bouche qui parle, pas un
        // robinet ouvert en permanence.
        val formes = mutableListOf<Double>()
        var t = 0L
        while (t < parole.dureeMs) {
            formes += parole.formeA(t)[1]
            t += 5
        }
        assertTrue(formes.max() > 1.5, "une voyelle ouverte doit s'ouvrir : ${formes.max()}")
        assertTrue(formes.min() < 0.15, "la bouche doit se refermer entre les syllabes : ${formes.min()}")
    }

    @Test
    fun unePisteAudioPlusLenteEtireLaBouche() {
        // Une voix deux fois plus lente que l'estimation : la bouche doit
        // encore parler à mi-piste, sinon elle se tairait à mi-voix.
        val parole = ParoleDite("Bonjour tout le monde.")
        val moitie = parole.dureeMs
        val double = parole.dureeMs * 2
        val forme = parole.formeAEchelle(moitie, double)
        assertFalse(estRepos(forme), "la bouche doit encore parler à mi-piste : $forme")
        // Et à la fin de l'estimation, elle ne l'est pas encore (la piste
        // continue) : c'est l'échelle qui le permet.
        assertFalse(estRepos(parole.formeAEchelle(parole.dureeMs - 20, double)))
        // Sans piste, rien ne change.
        assertEquals(
            parole.formeA(400).toList(),
            parole.formeAEchelle(400, 0L).toList(),
        )
    }

    @Test
    fun horsDeLaParoleLaBoucheEstFermee() {
        val parole = ParoleDite("Bonjour.")
        assertTrue(estRepos(parole.formeA(parole.dureeMs + 1)))
        assertTrue(estRepos(parole.formeA(-1)))
    }

    @Test
    fun aNiveauZeroLaBoucheEstCelleDuMoteur() {
        // Contrat du banc de référence : la forme historique ne bouge pas.
        val repos = boucheAuNiveau(0.0)
        assertEquals(1.0, repos[0], 1e-9)
        assertEquals(0.0, repos[1], 1e-9)
        val ouvert = boucheAuNiveau(1.0)
        assertTrue(ouvert[1] > 3.0, "l'ouverture maximale historique : ${ouvert[1]}")
        assertTrue(ouvert[1] < 3.6, "le a de référence : ${ouvert[1]}")
        assertEquals(3.42, Viseme.A.forme()[1], 1e-9)
    }
}
