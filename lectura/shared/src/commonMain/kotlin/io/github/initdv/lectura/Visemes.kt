package io.github.initdv.lectura

/**
 * Les visèmes du français — ce que la bouche doit **vraiment** faire.
 *
 * Le moteur v1.1.6 ne connaissait qu'UNE forme parlée (le « a ») et un
 * niveau d'ouverture : d'où une bouche qui s'ouvre et se ferme sans
 * jamais articuler. Ici chaque voyelle a sa géométrie (arrondissement,
 * largeur, ouverture) et chaque consonne sa position de langue/dents.
 *
 * Fondements : la classification articulatoire des voyelles (degré
 * d'aperture, arrondissement, antériorité) et la morphologie du conduit
 * vocal — « o »/« ou » sont ronds et fermés, « a » large et très ouvert,
 * « i » étiré en largeur, « é » à mi-ouverture non arrondie.
 *
 * Repères du fichier (`aicha.svg`) : bouche fermée à y ≈ 11, ouverture
 * maximale ≈ 16 (le menton descend à 17,2). Les six champs sont
 * EXACTEMENT ceux de `mouth` du moteur, ce qui permet aux deux
 * plateformes de dessiner la même bouche.
 */
enum class Viseme(
    /** Largeur : 1 = largeur de repos, >1 = étiré ; <1 = pincé. */
    val largeur: Double,
    /** Ouverture des lèvres (unités du moteur, 0 = fermé). */
    val ouverture: Double,
    /** Arrondissement 0..1 : lèvres en avant, bouche ronde. */
    val rond: Double,
    /** Descente du menton. */
    val machoire: Double,
    /** Dents visibles (serrement / dentale). */
    val dents: Double,
    /** Langue visible 0..1. */
    val langue: Double,
) {
    /**
     * « a » : la plus ouverte, large, non arrondie. Valeurs de la table
     * de référence du moteur (`AichaMouth`, SHAPES[0]) : le « a » doit
     * rester exactement celui du repos parlé d'origine.
     */
    A(1.02, 3.42, 0.10, 1.64, 0.0, 0.12),

    /** « an/am/en » : ouverte et sombre, légèrement arrondie. */
    A_NASAL(0.97, 2.85, 0.20, 1.35, 0.0, 0.25),

    /** « e/é » : mi-ouverte, largeur moyenne. */
    E(1.10, 1.55, 0.0, 0.75, 0.10, 0.35),

    /** « è/ê/ai » : plus ouverte, non arrondie. */
    E_OUVERT(1.06, 2.20, 0.0, 1.05, 0.05, 0.30),

    /** « i » : étirée en largeur, presque fermée. */
    I(1.30, 0.80, 0.0, 0.35, 0.15, 0.45),

    /** « o/au/eau » : ronde, fermée, lèvres en avant. */
    O(0.76, 1.60, 0.88, 0.72, 0.0, 0.15),

    /** « ou » : la plus ronde et la plus fermée des voyelles. */
    OU(0.64, 0.90, 1.0, 0.40, 0.0, 0.08),

    /**
     * « u » (tu, lune) : ronde et étroite aussi, mais un peu plus ouverte
     * que « ou » — c'est le seul écart visible entre les deux, et il suffit
     * (les lèvres ne peuvent pas faire plus).
     */
    U(0.70, 1.30, 1.0, 0.55, 0.0, 0.25),

    /** « eu/œu » : ronde à mi-ouverture, plus large que le o. */
    EU(0.94, 1.50, 0.55, 0.72, 0.0, 0.20),

    /** Schwa de « le, de, ce » : à peine ouverte, neutre. */
    SCHWA(0.98, 1.05, 0.15, 0.50, 0.05, 0.25),

    /** « m, b, p » : lèvres fermées. */
    BILABIALE(1.0, 0.0, 0.10, 0.0, 0.0, 0.0),

    /** « f, v » : lèvre inférieure sous les dents du haut. */
    LABIODENTALE(1.02, 0.55, 0.05, 0.15, 0.35, 0.10),

    /** « l, n, d, t » : pointe de langue levée, bouche entrouverte. */
    DENTALE(1.0, 1.05, 0.05, 0.40, 0.20, 0.85),

    /** « s, z, ch, j » : dents serrées, bouche très peu ouverte. */
    Sifflante(1.09, 0.60, 0.0, 0.20, 0.75, 0.35),

    /** « r » : bouche entrouverte, langue en arrière. */
    R(1.0, 1.20, 0.10, 0.25, 0.05, 0.30),

    /** « k, g, q » : entrouverte, langue en arrière. */
    VELAIRE(1.0, 0.85, 0.10, 0.30, 0.0, 0.10),

    /** Pause, respiration : bouche au repos. */
    REPOS(1.0, 0.0, 0.0, 0.0, 0.0, 0.0),
    ;

    /** Les six champs au format du moteur : [w, speech, rond, jaw, bite, tongue]. */
    fun forme(): DoubleArray =
        doubleArrayOf(largeur, ouverture, rond, machoire, dents, langue)

    companion object {
        /** Les groupes orthographiques, du plus long au plus court. */
        val GROUPES: List<Pair<String, Viseme>> = listOf(
            "eaux" to O,
            "eau" to O,
            "ain" to E_OUVERT,
            "ein" to E_OUVERT,
            "oin" to EU,
            "ion" to EU,
            "ou" to OU,
            "au" to O,
            "oi" to EU,
            "ai" to E_OUVERT,
            "ei" to E_OUVERT,
            "an" to A_NASAL,
            "am" to A_NASAL,
            "en" to A_NASAL,
            "em" to A_NASAL,
            "on" to O,
            "om" to O,
            "in" to E_OUVERT,
            "im" to E_OUVERT,
            "un" to EU,
            "um" to EU,
            "eu" to EU,
            "ch" to Sifflante,
            "ph" to LABIODENTALE,
            "qu" to VELAIRE,
            "gn" to DENTALE,
        )

        /** Visème d'une lettre seule. */
        fun deLettre(c: Char): Viseme = when (c.lowercaseChar()) {
            'a' -> A
            'e' -> E
            'é', 'è', 'ê', 'ë' -> E_OUVERT
            'i', 'y', 'î', 'ï' -> I
            'o', 'ô', 'ö' -> O
            'u', 'ù', 'û', 'ü' -> U
            'œ', 'æ' -> EU
            'b', 'p', 'm' -> BILABIALE
            'f', 'v' -> LABIODENTALE
            'l', 'n', 'd', 't' -> DENTALE
            's', 'z', 'c', 'ç', 'j', 'x' -> Sifflante
            'r' -> R
            'k', 'g', 'q', 'h', 'w' -> VELAIRE
            else -> SCHWA
        }

        /**
         * Découpe un mot en visèmes. Les groupes l'emportent sur la lettre
         * seule : c'est ce qui distingue « ou » (très rond) de « u »
         * (étroit) et fait toute la différence à l'œil.
         */
        fun deMot(mot: String): List<Viseme> {
            val m = mot.lowercase()
            val out = mutableListOf<Viseme>()
            var i = 0
            while (i < m.length) {
                val reste = m.substring(i)
                val groupe = GROUPES.firstOrNull { reste.startsWith(it.first) }
                if (groupe != null) {
                    out += groupe.second
                    i += groupe.first.length
                    continue
                }
                val c = m[i]
                if (c.isLetter()) out += deLettre(c)
                i++
            }
            return out
        }
    }
}

/**
 * Forme de bouche au repos — celle du fichier : lèvres closes, rien de
 * dessiné. Toute fin de parole y revient (fin de partition, respiration
 * du cycle, sortie de lecture) : une bouche ne reste pas entrouverte sur
 * la dernière consonne quand la personne s'est tue.
 */
fun formeRepos(): DoubleArray = Viseme.REPOS.forme()

/** Vrai si la forme est le repos (rien à redessiner, lèvres du fichier). */
internal fun estRepos(forme: DoubleArray): Boolean {
    for (i in 0 until 6) if (kotlin.math.abs(forme[i] - Viseme.REPOS.forme()[i]) > 0.01) return false
    return true
}

/** Forme interpolée entre deux visèmes ([u] = 0 → [a], 1 → [b]). */
fun melangeVisemes(a: Viseme, b: Viseme, u: Double): DoubleArray {
    val k = u.coerceIn(0.0, 1.0)
    val fa = a.forme()
    val fb = b.forme()
    return DoubleArray(6) { i -> fa[i] + (fb[i] - fa[i]) * k }
}

/** Vrai si le visème déforme la bouche : on dessine alors la bouche animée. */
fun Viseme.estActif(): Boolean =
    ouverture > 0.02 || rond > 0.05 || largeur > 1.02 || largeur < 0.98 || dents > 0.02
