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
    fun leMotSeDecoupeEnVisemesLisibles() {
        // « bonjour » : b – õ (nasal, le n est absorbé) – ʒ – u – r
        val bonjour = VisemesMot.de("bonjour")
        assertTrue(bonjour.first() == Viseme.BILABIALE, "attaque : $bonjour")
        assertTrue(Viseme.O in bonjour, "voyelle nasale du bonjour : $bonjour")
        assertTrue(Viseme.OU in bonjour || Viseme.U in bonjour, "le ou de bonjour : $bonjour")
        assertEquals(Viseme.R, bonjour.last(), "coda : $bonjour")

        // « maison » : m – ɛzɔ̃ – s… : la nasale de fin est entendue.
        val maison = VisemesMot.de("maison")
        assertTrue(Viseme.BILABIALE in maison, "le m de maison : $maison")

        // « oui » : une seule voyelle ronde, pas « o-u-i » étiré.
        assertTrue(Viseme.OU in VisemesMot.de("oui"), "le ou de oui")
    }

    @Test
    fun deuxMotsIdentiquesDonnentLaMemeArticulation() {
        assertEquals(VisemesMot.de("chocolat"), VisemesMot.de("chocolat"))
    }

    @Test
    fun laPartitionSuitLesSyllabesEtLeTemps() {
        val p = PartitionVisemes("Bonjour, le monde. Une autre phrase.")
        assertFalse(p.vide)
        assertTrue(p.dureeMs > 1_000, "durée de la partition : ${p.dureeMs}")

        // Les voyelles doivent apparaître au fil du temps, pas une seule
        // forme répétée : on échantillonne et on compte les visèmes vus.
        val vus = mutableSetOf<Viseme>()
        var t = 0L
        while (t < p.dureeMs) {
            vus += p.visemeA(t)
            t += 20
        }
        assertTrue(
            vus.size >= 6,
            "le texte doit produire plusieurs visèmes, vu : $vus",
        )
        assertTrue(Viseme.O in vus || Viseme.OU in vus, "des voyelles rondes : $vus")
        assertTrue(Viseme.REPOS in vus, "des fermetures (ponctuation) : $vus")

        // Le temps monotone ne doit pas osciller : à la fin, au repos.
        assertEquals(Viseme.REPOS, p.visemeA(p.dureeMs + 500))
    }

    @Test
    fun laPartitionBougePlusQueLeSeulNiveau() {
        val p = PartitionVisemes("Voilà une phrase pour lire sur les lèvres.")
        val formes = mutableListOf<DoubleArray>()
        var t = 0L
        while (t < p.dureeMs) {
            formes += p.formeA(t)
            t += 15
        }
        // L'écart maximal d'ouverture entre deux instants : une bouche qui
        // n'a qu'une forme ne varie que par le niveau, jamais autant.
        val ouvertureMax = formes.maxOf { it[1] }
        val ouvertureMin = formes.minOf { it[1] }
        assertTrue(ouvertureMax - ouvertureMin > 2.0, "l'ouverture doit varier : $ouvertureMin → $ouvertureMax")

        // Et la langue doit apparaître à un moment (dentales du texte).
        assertTrue(formes.any { it[5] > 0.5 }, "la langue doit être visible au moins une fois")
        assertTrue(formes.any { it[4] > 0.4 }, "les dents doivent être visibles au moins une fois")
    }

    @Test
    fun auReposLaBoucheArticulePuisSeRepose() {
        // Devant un texte affiché mais sans « Lire », le sous-titre montre
        // le texte en entier : la bouche doit le dire. Elle parcourt donc
        // la partition pendant la lecture, puis se referme pendant la
        // respiration du cycle — jamais ouverte sur la dernière syllabe.
        val p = PartitionVisemes("Bonjour, le monde. Comment allez-vous ?")
        val cycle = CycleScene(p.dureeMs)
        assertTrue(cycle.respiration >= CycleScene.RESPIRATION_MIN_MS)

        // Sur toute la lecture, la bouche s'ouvre vraiment à un moment.
        var maxOuverture = 0.0
        var t = 0L
        while (t < p.dureeMs) {
            maxOuverture = maxOf(maxOuverture, p.formeA(cycle.tempsPlan(t))[1])
            t += 20
        }
        assertTrue(maxOuverture > 1.5, "la bouche doit articuler au repos, pas rester fermée : $maxOuverture")

        // Pendant la respiration, le temps du plan est borné à la fin du
        // texte : plus aucune syllabe, la bouche se referme.
        val finLecture = p.dureeMs
        val pendant = finLecture + 1_000
        assertTrue(cycle.enRespiration(pendant))
        assertEquals(finLecture, cycle.tempsPlan(pendant))
        // Après la fin du texte, la bouche est refermée : on ne reste pas
        // entrouverte sur la dernière consonne quand la personne s'est tue.
        assertTrue(estRepos(p.formeA(p.dureeMs)), "fin de partition : bouche au repos")
        assertTrue(estRepos(p.formeA(p.dureeMs - 1)), "dernière milliseconde : bouche au repos")
        assertTrue(estRepos(p.formeA(-1)))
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
