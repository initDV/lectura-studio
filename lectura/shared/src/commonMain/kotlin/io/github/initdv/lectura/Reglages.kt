package io.github.initdv.lectura

/**
 * Où les réglages sont écrits, selon la plateforme.
 *
 * **Un seul contrat** pour les trois cibles : Android écrit dans ses
 * préférences (`SharedPreferences`), Linux et Windows dans un fichier
 * texte sous `~/.lectura-studio/`. Le reste — quels réglages existent,
 * comment ils sont validés, quoi faire d'une valeur devenue introuvable —
 * est commun ([MagasinReglages]) : c'est là que le comportement est testé.
 *
 * Toute lecture est **tolérante** : une plateforme sans stockage (tests,
 * premier lancement) rend `null`, et le défaut prend le relais. Aucune
 * écriture ne doit faire planter l'application — un réglage perdu est
 * moins grave qu'une scène qui ne s'ouvre pas.
 */
expect object StockageReglages {

    /** Valeur enregistrée sous cette clé, ou null si absente/illisible. */
    fun lire(cle: String): String?

    /** Enregistre (ou efface si [valeur] est null). Ne lève jamais. */
    fun ecrire(cle: String, valeur: String?)

    /** Efface tout — réservé aux tests et à une remise à zéro. */
    fun effacerTout()
}

/**
 * Les réglages retenus d'une session à l'autre — ce que l'utilisateur
 * retrouve en rouvrant l'application.
 *
 * Le choix est assumé et étroit : ce qui **représente l'utilisateur**
 * (son personnage, sa voix, son humeur, son expression) est retenu ; ce
 * qui décrit **une vidéo en cours** (le texte de la scène, le décor, la
 * piste audio importée) ne l'est pas — rouvrir l'application sur la
 * vidéo de la veille serait une surprise, pas un service.
 */
data class ReglagesScene(
    /** Le personnage choisi (id du catalogue, ex. « aicha »). */
    val personnage: String = "",
    /** La voix choisie (id du catalogue `hd-voices.json`) ; vide = aucune. */
    val voix: String = "",
    /** L'expression posée du catalogue de l'ancien ; vide = l'humeur seule. */
    val expression: String = "",
) {
    companion object {
        /** Rien d'enregistré encore : chaque valeur retombera sur son défaut. */
        val VIDE = ReglagesScene()
    }
}

/**
 * Le magasin : écrit chaque réglage **dès qu'il change**, le relit au
 * démarrage et valide ce qu'il trouve.
 *
 * La règle qui compte, et qui a un test dédié : une voix ou un personnage
 * enregistré mais **devenu introuvable** (voix désinstallée, personnage
 * retiré du catalogue, valeur écrite à la main dans le fichier) retombe
 * sur le défaut, **sans planter**. C'est pour ça que [relire] prend des
 * fonctions de validation : c'est l'appelant qui sait ce qui existe
 * vraiment à cet instant (le catalogue des voix se lit sur le disque).
 */
class MagasinReglages(
    private val stockage: StockageReglages = StockageReglages,
) {
    companion object {
        const val CLE_PERSONNAGE = "reglages.personnage"
        const val CLE_VOIX = "reglages.voix"
        const val CLE_EXPRESSION = "reglages.expression"

        /**
         * Personnage par défaut quand rien n'est enregistré, ou quand
         * l'enregistré n'existe plus : le départ du catalogue.
         */
        val PERSONNAGE_DEFAUT: String = Personnage.DEPART.id ?: ""

        /** Toutes les clés écrites — sert à la remise à zéro et aux tests. */
        val CLES = listOf(CLE_PERSONNAGE, CLE_VOIX, CLE_EXPRESSION)
    }

    /** Enregistre tout de suite ; ne lève jamais (un réglage perdu n'arrête rien). */
    fun ecrire(reglages: ReglagesScene) {
        runCatching {
            stockage.ecrire(CLE_PERSONNAGE, reglages.personnage)
            stockage.ecrire(CLE_VOIX, reglages.voix)
            stockage.ecrire(CLE_EXPRESSION, reglages.expression)
        }
    }

    /** N'écrit que si la valeur a changé — un glissement de menu n'écrit pas dix fois. */
    private var dernier: ReglagesScene? = null
    fun ecrireSiChange(reglages: ReglagesScene) {
        if (reglages == dernier) return
        dernier = reglages
        ecrire(reglages)
    }

    /**
     * Relit les réglages au démarrage et valide chaque valeur.
     *
     * @param personnagesVivants ids de personnages réellement disponibles ;
     *   une valeur absente de cette liste retombe sur [PERSONNAGE_DEFAUT].
     * @param voixVivantes ids de voix réellement installées. `null` = le
     *   catalogue n'est pas encore lisible (moteur absent, chargement) :
     *   la voix enregistrée est alors rendue telle quelle, sans être
     *   effacée — sinon un simple chargement lent ferait perdre le choix.
     */
    fun relire(
        personnagesVivants: Set<String> = Personnage.entries.mapNotNull { it.id }.toSet(),
        voixVivantes: Set<String>? = null,
    ): ReglagesScene {
        val brut = runCatching {
            ReglagesScene(
                personnage = stockage.lire(CLE_PERSONNAGE) ?: "",
                voix = stockage.lire(CLE_VOIX) ?: "",
                expression = stockage.lire(CLE_EXPRESSION) ?: "",
            )
        }.getOrElse { ReglagesScene.VIDE }

        // Personnage : une valeur absente, vide ou disparue du catalogue
        // retombe sur le défaut. Aucun id inventé ne peut arriver au dessin.
        val personnage = brut.personnage
            .takeIf { it in personnagesVivants }
            ?: PERSONNAGE_DEFAUT

        // Voix : idem, mais seulement si le catalogue est lisible. Un id
        // vide reste vide (l'utilisateur a le droit de ne pas vouloir de voix).
        val voix = when {
            brut.voix.isEmpty() -> ""
            voixVivantes == null -> brut.voix
            brut.voix in voixVivantes -> brut.voix
            else -> ""
        }

        // Expression : le catalogue de l'ancien est embarqué (aucune
        // disparition possible), mais une valeur écrite à la main pourrait
        // ne pas exister — on la valide quand même.
        val expression = brut.expression.takeIf { it.isEmpty() || Expressions.existe(it) } ?: ""

        return ReglagesScene(personnage = personnage, voix = voix, expression = expression)
    }

    /** Remise à zéro complète (tests, et menu « réinitialiser » à venir). */
    fun effacer() {
        runCatching {
            dernier = null
            stockage.effacerTout()
        }
    }
}

/**
 * Les réglages retenus, extraits de l'état de la scène — le seul endroit
 * qui sait quoi retenir. Volontairement limité : personnage, voix,
 * expression (voir [ReglagesScene]).
 */
fun reglagesDe(etat: EtatScene): ReglagesScene = ReglagesScene(
    personnage = etat.personnage.id ?: MagasinReglages.PERSONNAGE_DEFAUT,
    voix = etat.voix,
    expression = etat.expression,
)

/**
 * L'état de la scène au démarrage, à partir des réglages relus.
 *
 * Un personnage ou une voix enregistré mais introuvable est déjà retombé
 * sur son défaut par [MagasinReglages.relire] ; ici on ne fait que le
 * poser. Une valeur inconnue ne peut donc pas arriver à l'affichage —
 * c'est la garantie demandée au retour dans l'application.
 */
fun etatDepuisReglages(reglages: ReglagesScene): EtatScene {
    val base = EtatScene()
    val personnage = Personnage.entries.firstOrNull { it.id == reglages.personnage }
        ?: base.personnage
    val expression = reglages.expression.takeIf { it.isEmpty() || Expressions.existe(it) } ?: ""
    return base.copy(
        personnage = personnage,
        voix = reglages.voix,
        expression = expression,
    )
}
