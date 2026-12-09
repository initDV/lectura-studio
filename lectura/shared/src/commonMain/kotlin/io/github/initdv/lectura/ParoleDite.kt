package io.github.initdv.lectura

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.max

/**
 * La parole dite : **une syllabe à la fois, avec la forme de bouche de
 * cette syllabe**.
 *
 * **La leçon de l'ancien Lectura.** Le proto pilotait la bouche syllabe par
 * syllabe : à chaque syllabe, il choisissait le visème de ses lettres
 * (`visemesNom` de `mouth.js`) et donnait à la bouche exactement cette
 * forme-là, pendant toute la durée de la syllabe. Le texte et la bouche ne
 * pouvaient pas se désaligner : c'est le même découpage qui produisait le
 * temps **et** la forme.
 *
 * Le premier portage avait perdu cela : il passait une forme interpolée à
 * `AichaMotion`, qui la lissait dans ses propres fenêtres de 22 ms et de
 * 37 ms — la bouche finissait par ne plus suivre ce qu'elle disait.
 *
 * **Ici, la forme est celle de la syllabe, tenue.** À chaque instant, on
 * trouve la syllabe en cours, on prend le visème du noyau (la voyelle
 * écrite) et l'ouverture suit l'enveloppe du modèle de parole (profonde au
 * cœur de la syllabe, refermée aux bords). Entre syllabes, deux images
 * suffisent pour ne pas claquer : ce n'est pas un lissage, c'est un
 * battement d'image.
 *
 * La durée vient de [SimulateurParole] — la même horloge que le sous-titre,
 * donc la bouche ne peut pas le contredire.
 */
@Stable
class ParoleDite(private val texte: String) {

    private data class Syllabe(
        val debutMs: Long,
        val finMs: Long,
        val viseme: Viseme,
        /** Texte de la syllabe (« bon », « jour ») — pour le diagnostic. */
        val texte: String,
        /**
         * Visème de l'attaque consonantique, quand le mot en a une : la
         * bouche se ferme sur le « b » de « bonjour » avant d'ouvrir le
         * « on ». C'est un des rares endroits où une consonne se voit.
         */
        val attaque: Viseme?,
    )

    private val syllabes: List<Syllabe>

    /** Durée de la parole (dernière syllabe), en millisecondes. */
    val dureeMs: Long

    /**
     * Niveau d'ouverture de la bouche (0..1) à un instant — la même
     * enveloppe de syllabe que [formeA], ramenée à une échelle de voix.
     * L'ancien dosait le balancement des bras avec `talk` lissé ; c'est
     * cette source-là qu'on lui donne (et non la forme elle-même).
     */
    fun niveauAu(tMs: Long): Double {
        val ouv = formeA(tMs)[1]
        // L'ouverture d'un « a » (~3,4 en unités de visème) correspond à
        // une bouche grande ouverte, soit le niveau 1.
        return (ouv / 3.42).coerceIn(0.0, 1.0)
    }

    /** Vrai si le texte n'a rien à dire (aucune syllabe). */
    val vide: Boolean
        get() = syllabes.isEmpty()

    /** Découpage lisible pour le diagnostic (une syllabe = une forme). */
    fun syllabesLues(): List<String> =
        syllabes.map { "${it.viseme.name}(${it.texte})" }

    init {
        val modele = SimulateurParole(texte)
        val liste = mutableListOf<Syllabe>()
        for (mot in modele.mots) {
            val parts = decouperEnSyllabes(mot.texte)
            if (parts.isEmpty()) continue
            val debut = mot.debutMs
            val fin = mot.finMs
            if (fin <= debut) continue
            val span = (fin - debut).toDouble()
            // Les syllabes d'un mot ne durent pas toutes pareil : une
            // voyelle longue porte, une consonne passe. On répartit la
            // durée du mot au prorata du nombre de lettres que chaque
            // syllabe apporte — c'est le découpage de l'ancien, qui
            // suivait les lettres du mot.
            val poids = parts.map { max(1, it.second.length) }
            val total = poids.sum().toDouble().coerceAtLeast(1.0)
            var t = debut
            for ((i, part) in parts.withIndex()) {
                val d = t
                val f = if (i == parts.size - 1) fin else (t + (span * poids[i] / total).toLong()).coerceAtMost(fin)
                val vraiFin = f.coerceAtLeast(d + 1)
                // Attaque : la première lettre de la syllabe, si c'est une
                // consonne qui a une forme à elle (b, m, p, f, v…).
                val attaque = attaqueDe(part.second)
                liste += Syllabe(d, vraiFin, part.first, part.second, attaque)
                t = vraiFin
            }
        }
        syllabes = liste
        dureeMs = liste.lastOrNull()?.finMs ?: 0L
    }

    /**
     * Forme de bouche à l'instant [tMs] de la parole.
     *
     * **Tenue, pas glissement** : au cœur de la syllabe la bouche a
     * exactement la forme de sa voyelle ; elle ne s'en écarte qu'aux tout
     * derniers instants (bord droit), pour rejoindre la forme de la
     * syllabe suivante. C'est ce qui rend chaque voyelle lisible à l'œil.
     */
    /**
     * Forme de la bouche quand la parole réelle dure [dureeReelleMs] et non
     * l'estimation des syllabes : une piste audio importée peut être deux
     * fois plus lente que la lecture estimée. On étire alors le découpage
     * sur la durée réelle — sans quoi la bouche se tairait à mi-voix.
     */
    fun formeAEchelle(tMs: Long, dureeReelleMs: Long): DoubleArray {
        if (dureeReelleMs <= 0L || dureeMs <= 0L) return formeA(tMs)
        val t = (tMs.toDouble() * dureeMs / dureeReelleMs).toLong()
        return formeA(t)
    }

    fun formeA(tMs: Long): DoubleArray {
        if (tMs < 0L || tMs >= dureeMs) return Viseme.REPOS.forme()
        val i = indiceSyllabe(tMs) ?: return Viseme.REPOS.forme()
        val s = syllabes[i]
        val span = (s.finMs - s.debutMs).toDouble().coerceAtLeast(1.0)
        val u = ((tMs - s.debutMs) / span).coerceIn(0.0, 1.0)

        // Enveloppe d'ouverture de la syllabe : FERMÉE aux deux bords,
        // pleine au milieu. Elle doit vraiment partir de zéro, sinon la
        // bouche ne se referme jamais entre deux syllabes et tout le mot
        // se lit bouche ouverte (constaté : ouverture plancher de 1,27).
        val enveloppe = (0.5 - 0.5 * kotlin.math.cos(2.0 * kotlin.math.PI * u)).let { it * it }

        // Forme de base : celle du visème de la syllabe.
        val base = s.viseme.forme()
        // La bouche se referme au bord droit vers la syllabe suivante (ou
        // vers le repos) : le passage dure au plus 45 ms, jamais plus de
        // 30 % de la syllabe — au-delà, ce serait un glissement permanent.
        val suivante = syllabes.getOrNull(i + 1)?.viseme ?: Viseme.REPOS
        val dureePassage = minOf(45.0, 0.30 * span)
        val versSuivante = if (span - (tMs - s.debutMs) < dureePassage) {
            ((dureePassage - (span - (tMs - s.debutMs))) / dureePassage).coerceIn(0.0, 1.0)
        } else {
            0.0
        }
        var forme = melangeVisemes(s.viseme, suivante, 0.5 * versSuivante * versSuivante)
        // Début de syllabe : si le mot ouvre sur une consonne visible
        // (b, m, p, f, v), la bouche prend sa forme sur les premiers
        // instants — puis rejoint la voyelle.
        val attaque = s.attaque
        if (attaque != null && u < 0.25 && attaque != s.viseme) {
            val k = (u / 0.25).coerceIn(0.0, 1.0)
            forme = melangeVisemes(attaque, s.viseme, k * k * (3 - 2 * k))
        }
        // L'ouverture suit l'enveloppe ; la largeur et l'arrondi restent
        // ceux de la voyelle (un « i » s'étire même dit doucement).
        val ouv = enveloppe
        return doubleArrayOf(
            forme[0],
            forme[1] * ouv,
            forme[2] * (0.7 + 0.3 * enveloppe),
            forme[3] * ouv,
            forme[4],
            base[5] * (0.6 + 0.4 * enveloppe),
        )
    }

    /** Le visème de la syllabe en cours — pour les tests et le diagnostic. */
    fun visemeA(tMs: Long): Viseme = indiceSyllabe(tMs)?.let { syllabes[it].viseme } ?: Viseme.REPOS

    private fun indiceSyllabe(tMs: Long): Int? {
        var lo = 0
        var hi = syllabes.size - 1
        while (lo <= hi) {
            val mid = (lo + hi) / 2
            val s = syllabes[mid]
            when {
                tMs < s.debutMs -> hi = mid - 1
                tMs >= s.finMs -> lo = mid + 1
                else -> return mid
            }
        }
        return null
    }

    companion object {
        /** Voyelles écrites du français (accents compris). */
        internal const val VOYELLES = "aàâäeéèêëiîïoôöuùûüyæœ"

        /**
         * Découpe un mot en syllabes : noyau = groupe de voyelles écrites,
         * avec ses consonnes d'attaque et de coda. Renvoie (visème, texte).
         * C'est le découpage de l'ancien Lectura, qui lisait le visème sur
         * les lettres de la syllabe.
         */
        internal fun decouperEnSyllabes(mot: String): List<Pair<Viseme, String>> {
            val m = mot.lowercase().filter { it.isLetter() }
            if (m.isEmpty()) return emptyList()
            val out = mutableListOf<Pair<Viseme, String>>()
            var i = 0
            while (i < m.length) {
                if (m[i] !in VOYELLES) {
                    i++
                    continue
                }
                var j = i + 1
                while (j < m.length && m[j] in VOYELLES) j++
                // Nasalisation : une voyelle suivie de n/m dans la même
                // syllabe (« on », « an », « in ») — le n appartient au
                // noyau, pas à la consonne suivante.
                if (j < m.length && (m[j] == 'n' || m[j] == 'm')) j++
                // Les consonnes qui suivent appartiennent à cette syllabe
                // jusqu'à la voyelle suivante : c'est le découpage simple
                // et régulier de l'ancien (une forme par noyau).
                var k = j
                while (k < m.length && m[k] !in VOYELLES) k++
                val noyau = m.substring(i, j)
                out += visemeDuNoyau(noyau) to m.substring(i, k)
                i = k
            }
            if (out.isEmpty()) {
                // Mot sans voyelle (« pst », sigle) : une seule forme.
                return listOf((Viseme.deMot(m).firstOrNull() ?: Viseme.SCHWA) to m)
            }
            // L'attaque (consonnes d'avant la première voyelle) compte dans
            // la durée de la première syllabe : « bon-jour » dure comme
            // « bonjour ».
            if (m[0] !in VOYELLES) {
                val (v, t) = out[0]
                out[0] = v to (m.substring(0, m.indexOfFirst { it in VOYELLES }) + t)
            }
            return out
        }

        /**
         * Visème de la consonne qui ouvre une syllabe, si elle a une forme
         * lisible sur les lèvres. Les occlusives (b, p, m) ferment la
         * bouche, les labiodentales (f, v) montrent les dents — le reste
         * ne se voit pas et vaut mieux que rien (null).
         */
        internal fun attaqueDe(syllabe: String): Viseme? {
            val c = syllabe.firstOrNull { it.isLetter() }?.lowercaseChar() ?: return null
            return when (c) {
                'b', 'p', 'm' -> Viseme.BILABIALE
                'f', 'v' -> Viseme.LABIODENTALE
                else -> null
            }
        }

        /**
         * Visème d'un noyau vocalique — même table que l'ancien `mouth.js` :
         * a → a, e/é → e, i/y → i, o/au/eau/on → o, ou/u → u, eu → eu.
         * L'ordre des tests compte (« ou » avant « o », « ain » avant « ai »).
         */
        internal fun visemeDuNoyau(noyau: String): Viseme {
            val g = noyau.lowercase()
            return when {
                g.startsWith("ain") || g.startsWith("ein") ||
                    g.startsWith("in") || g.startsWith("im") -> Viseme.I
                g.startsWith("an") || g.startsWith("am") ||
                    g.startsWith("en") || g.startsWith("em") -> Viseme.A_NASAL
                g.startsWith("on") || g.startsWith("om") -> Viseme.O
                g.startsWith("un") || g.startsWith("um") -> Viseme.EU
                g.startsWith("ai") || g.startsWith("ei") -> Viseme.E_OUVERT
                g.startsWith("eau") || g.startsWith("au") -> Viseme.O
                g.startsWith("ou") -> Viseme.OU
                g.startsWith("oi") -> Viseme.EU
                g.startsWith("eu") || g.startsWith("œ") || g.startsWith("œu") -> Viseme.EU
                g.startsWith("u") -> Viseme.U
                g.startsWith("i") || g.startsWith("y") -> Viseme.I
                g.startsWith("o") -> Viseme.O
                g.startsWith("é") || g.startsWith("è") || g.startsWith("ê") -> Viseme.E_OUVERT
                g.startsWith("e") -> Viseme.E
                g.startsWith("a") || g.startsWith("â") || g.startsWith("à") -> Viseme.A
                else -> Viseme.SCHWA
            }
        }
    }
}
