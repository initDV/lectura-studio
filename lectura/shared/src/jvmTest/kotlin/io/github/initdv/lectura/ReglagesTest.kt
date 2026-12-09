package io.github.initdv.lectura

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Persistance des réglages — ce qui doit survivre à la fermeture de
 * l'application.
 *
 * Le défaut rapporté le 9 décembre : « quand je quitte puis rouvre, la voix
 * et le personnage sont réinitialisés, rien n'est sélectionné ». Ces tests
 * prennent une vraie implémentation de stockage (le fichier de bureau) et
 * font le tour complet : écrire, relire, retrouver — puis le cas qui doit
 * ne pas planter, la valeur devenue introuvable.
 */
class ReglagesTest {

    private val magasin = MagasinReglages()

    @BeforeTest
    fun fichierTemporaire() {
        // Jamais dans le vrai dossier de l'utilisateur : un test qui écrit
        // dans `~/.lectura-studio` effacerait ses réglages réels.
        val tmp = java.io.File.createTempFile("lectura-reglages-test", ".txt")
        tmp.delete()
        StockageReglages.fichier = tmp
        magasin.effacer()
    }

    @AfterTest
    fun nettoyer() {
        magasin.effacer()
        StockageReglages.fichier.delete()
    }

    @Test
    fun unReglageEcritSeRelitAuDemarrage() {
        // L'utilisateur choisit une lectrice et une expression.
        magasin.ecrire(
            ReglagesScene(personnage = "prisca", voix = "voix-fr-01", expression = "jaloux"),
        )

        // Il quitte, il rouvre : un NOUVEAU magasin, comme au démarrage.
        val relus = MagasinReglages().relire(voixVivantes = setOf("voix-fr-01"))
        assertEquals("prisca", relus.personnage)
        assertEquals("voix-fr-01", relus.voix)
        assertEquals("jaloux", relus.expression)
    }

    @Test
    fun chaqueReglageSEcritToutSeul() {
        // Trois changements successifs, comme trois clics dans trois menus.
        magasin.ecrireSiChange(ReglagesScene(personnage = "aicha"))
        magasin.ecrireSiChange(ReglagesScene(personnage = "aicha", voix = "voix-fr-02"))
        magasin.ecrireSiChange(
            ReglagesScene(personnage = "aicha", voix = "voix-fr-02", expression = "tendre"),
        )

        val relus = MagasinReglages().relire(voixVivantes = setOf("voix-fr-02"))
        assertEquals("aicha", relus.personnage, "le premier réglage ne doit pas être perdu")
        assertEquals("voix-fr-02", relus.voix)
        assertEquals("tendre", relus.expression)
    }

    @Test
    fun rienDEnregistreDonneLesDefauts() {
        magasin.effacer()
        val relus = MagasinReglages().relire()
        // Le personnage de départ est toujours un vrai personnage : on ne
        // peut pas se retrouver sans rien de sélectionné.
        assertEquals(MagasinReglages.PERSONNAGE_DEFAUT, relus.personnage)
        assertTrue(relus.personnage.isNotEmpty(), "un défaut valide, jamais une chaîne vide")
        assertEquals("", relus.voix, "aucune voix par défaut : la lecture est simulée")
        assertEquals("", relus.expression)
    }

    @Test
    fun unPersonnageDisparuRetombeSurLeDefautSansPlanter() {
        // Un personnage enregistré qui n'est plus dans le catalogue (retiré
        // par une mise à jour, ou nom écrit à la main dans le fichier).
        magasin.ecrire(ReglagesScene(personnage = "personnage-supprime"))

        val relus = magasin.relire(personnagesVivants = setOf("aicha", "prisca"))
        assertEquals(
            MagasinReglages.PERSONNAGE_DEFAUT,
            relus.personnage,
            "un id inconnu ne doit jamais arriver à l'affichage",
        )
        // Et l'atelier s'ouvre sur un vrai personnage.
        val etat = etatDepuisReglages(relus)
        assertTrue(
            Personnage.entries.contains(etat.personnage),
            "l'état de départ doit viser un personnage réel",
        )
    }

    @Test
    fun uneVoixDisparueRetombeSurAucuneVoixSansPlanter() {
        // La voix a été désinstallée entre deux sessions.
        magasin.ecrire(ReglagesScene(personnage = "aicha", voix = "voix-desinstallee"))

        val relus = magasin.relire(voixVivantes = setOf("voix-fr-01", "voix-fr-02"))
        assertEquals("", relus.voix, "une voix absente du disque retombe sur « aucune voix »")
        // Et l'atelier ne garde pas une voix fantôme.
        assertEquals("", etatDepuisReglages(relus).voix)
    }

    @Test
    fun uneVoixConserveeSiLeCatalogueNEstPasLisible() {
        // Au démarrage, le catalogue peut mettre un instant à se lire :
        // `null` = « je ne sais pas encore ». On ne doit pas effacer le
        // choix de l'utilisateur pour autant.
        magasin.ecrire(ReglagesScene(voix = "voix-fr-01"))
        val relus = magasin.relire(voixVivantes = null)
        assertEquals("voix-fr-01", relus.voix)
    }

    @Test
    fun uneExpressionInconnueRetombeSurAucune() {
        magasin.ecrire(ReglagesScene(expression = "expression-inventee"))
        assertEquals("", magasin.relire().expression)
    }

    @Test
    fun uneValeurIllisibleNeFaitPasPlanter() {
        // Le fichier peut être corrompu, édité à la main, ou tronqué par
        // une coupure : la lecture rend `null` et le défaut prend le relais.
        StockageReglages.ecrire("reglages.personnage", "")
        val relus = MagasinReglages().relire()
        assertEquals(MagasinReglages.PERSONNAGE_DEFAUT, relus.personnage)
    }

    @Test
    fun lAtelierRetrouveLePersonnageEtLaVoixDeLaSessionPrecedente() {
        // Le tour complet tel que l'utilisateur le vit.
        val premier = MagasinReglages()
        var etat = etatDepuisReglages(premier.relire(voixVivantes = emptySet()))
        etat = etat.copy(personnage = Personnage.Prisca, voix = "voix-fr-01", expression = "amuse")
        premier.ecrireSiChange(reglagesDe(etat))

        // Fermeture puis réouverture.
        val second = MagasinReglages()
        val retrouve = etatDepuisReglages(second.relire(voixVivantes = setOf("voix-fr-01")))
        assertEquals(Personnage.Prisca, retrouve.personnage)
        assertEquals("voix-fr-01", retrouve.voix)
        assertEquals("amuse", retrouve.expression)
    }

    @Test
    fun leTexteDeLaSceneNEstPasRetenu() {
        // Choix assumé : ce qui décrit une vidéo en cours (le texte) n'est
        // pas un réglage. Rouvrir l'application sur le texte de la veille
        // serait une surprise.
        magasin.effacer()
        val etat = EtatScene(texteScene = "Un texte de la veille", personnage = Personnage.Aicha)
        magasin.ecrireSiChange(reglagesDe(etat))
        val relus = MagasinReglages().relire()
        assertEquals("", etatDepuisReglages(relus).texteScene)
        assertEquals(Personnage.Aicha, etatDepuisReglages(relus).personnage)
    }
}
