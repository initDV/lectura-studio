package io.github.initdv.lectura

import kotlin.math.max

/**
 * La partition de la bouche : quel visème à quel instant de la lecture.
 *
 * **Pourquoi.** Le moteur v1.1.6 ne dessinait qu'UNE seule forme parlée
 * (le « a ») ouverte plus ou moins grand selon le niveau sonore : la
 * bouche battait la mesure sans jamais articuler. Or on lit sur les
 * lèvres — un « o » est rond et fermé, un « ou » l'est plus encore, un
 * « i » s'étire, un « a » s'ouvre, une dentale montre la langue, une
 * sifflante montre les dents. La lisibilité ne vient donc pas du volume
 * mais de la **géométrie** de chaque visème et de leur **enchaînement**.
 *
 * **Calage.** Les mots et leurs bornes temporelles sont ceux du modèle de
 * parole simulée ([SimulateurParole]) : une seule horloge pour la bouche
 * et le sous-titre, impossible qu'ils se désaccordent. Chaque mot se
 * partage entre ses visèmes au prorata de leur durée naturelle (une
 * voyelle tient plus longtemps qu'une consonne).
 *
 * **Temps.** Le passage d'un visème au suivant est un **glissement** court
 * en début de segment, puis une tenue franche : les lèvres voyagent, elles
 * ne sautent pas. C'est ce qui distingue une bouche qui parle d'une
 * bouche qui clignote.
 */
class PartitionVisemes(texte: String) {

    /** Un visème tenu entre [debutMs] et [finMs], suivi de [precedent]. */
    internal class Segment(
        val debutMs: Long,
        val finMs: Long,
        val viseme: Viseme,
        val precedent: Viseme,
    )

    private val segments: List<Segment>

    /** Durée couverte par le texte parlé (hors silence final). */
    val dureeMs: Long

    init {
        val modele = SimulateurParole(texte)
        val liste = mutableListOf<Segment>()
        var curseur = 0L
        var dernier: Viseme = Viseme.REPOS
        for (mot in modele.mots) {
            // Silence entre deux mots (ponctuation, respiration) : la
            // bouche se referme — elle ne reste pas ouverte entre deux mots.
            if (mot.debutMs > curseur) {
                liste += Segment(curseur, mot.debutMs, Viseme.REPOS, dernier)
                dernier = Viseme.REPOS
            }
            val visemes = VisemesMot.de(mot.texte)
            val debut = max(curseur, mot.debutMs)
            val fin = mot.finMs
            if (fin <= debut || visemes.isEmpty()) {
                curseur = max(curseur, fin)
                continue
            }
            val poids = visemes.map { poidsDe(it) }
            val total = poids.sum().coerceAtLeast(1e-6)
            val span = (fin - debut).toDouble()
            var t = debut
            for ((i, v) in visemes.withIndex()) {
                val part = span * poids[i] / total
                val d = t
                val f = if (i == visemes.size - 1) fin else (t + part.toLong()).coerceAtMost(fin)
                val vraiFin = f.coerceAtLeast(d + 1)
                liste += Segment(d, vraiFin, v, dernier)
                dernier = v
                t = vraiFin
            }
            curseur = fin
        }
        segments = liste
        dureeMs = liste.lastOrNull()?.finMs ?: 0L
    }

    /** Vrai si la partition a de quoi animer une bouche. */
    val vide: Boolean
        get() = segments.isEmpty()

    /**
     * Forme de bouche à l'instant [tMs] (millisecondes de la partition),
     * avec un niveau sonore [niveau] 0..1 qui module l'ouverture — la
     * parole forte ouvre un peu plus, la parole faible un peu moins.
     */
    fun formeA(tMs: Long, niveau: Double = 1.0): DoubleArray {
        // Fin de la parole : la bouche est refermée, même si la dernière
        // syllabe était une consonne (sifflante, dentale) — on ne reste pas
        // bouche ouverte sur un mot qu'on a fini de dire.
        if (tMs < 0L || tMs >= dureeMs) return formeRepos()
        val seg = segmentA(tMs) ?: return formeRepos()
        val span = (seg.finMs - seg.debutMs).toDouble().coerceAtLeast(1.0)
        val u = ((tMs - seg.debutMs) / span).coerceIn(0.0, 1.0)
        // Glissement sur le premier tiers, puis tenue franche.
        val k = (u / 0.33).coerceIn(0.0, 1.0)
        val forme = melangeVisemes(seg.precedent, seg.viseme, lisser(k))
        // Le niveau module l'ouverture et le rond, jamais la largeur : une
        // bouche ne s'étire pas parce qu'on parle fort.
        val g = 0.82 + 0.18 * niveau.coerceIn(0.0, 1.0)
        forme[1] *= g
        forme[2] *= g
        forme[3] *= g
        return forme
    }

    /** Le visème visé à [tMs] — pour les tests et le diagnostic. */
    fun visemeA(tMs: Long): Viseme = segmentA(tMs)?.viseme ?: Viseme.REPOS

    private fun segmentA(tMs: Long): Segment? {
        var lo = 0
        var hi = segments.size - 1
        while (lo <= hi) {
            val mid = (lo + hi) / 2
            val s = segments[mid]
            when {
                tMs < s.debutMs -> hi = mid - 1
                tMs >= s.finMs -> lo = mid + 1
                else -> return s
            }
        }
        return null
    }

    /**
     * Durée naturelle d'un visème : une voyelle ouverte tient, une
     * consonne occlusive ne fait que passer (un « p » est un claquement).
     */
    private fun poidsDe(v: Viseme): Double = when (v) {
        Viseme.A, Viseme.A_NASAL, Viseme.E_OUVERT, Viseme.O, Viseme.EU -> 1.25
        Viseme.E, Viseme.SCHWA -> 0.95
        Viseme.I, Viseme.U, Viseme.OU -> 1.1
        Viseme.BILABIALE, Viseme.VELAIRE -> 0.5
        Viseme.LABIODENTALE, Viseme.DENTALE, Viseme.Sifflante, Viseme.R -> 0.68
        Viseme.REPOS -> 1.0
    }
}

/**
 * Les visèmes d'un mot, dans l'ordre : attaque consonantique, noyau
 * vocalique, coda. Le noyau porte SON visème — c'est lui qu'on lit sur les
 * lèvres ; l'attaque et la coda prennent la consonne qui les commande.
 */
internal object VisemesMot {

    private const val VOYELLES = "aàâäeéèêëiîïoôöuùûüyæœ"

    fun de(mot: String): List<Viseme> {
        val m = mot.lowercase().filter { it.isLetter() }
        if (m.isEmpty()) return emptyList()
        val out = mutableListOf<Viseme>()
        var curseur = 0
        var i = 0
        while (i < m.length) {
            if (m[i] !in VOYELLES) {
                i++
                continue
            }
            var j = i + 1
            while (j < m.length && m[j] in VOYELLES) j++
            // Nasalisation : une voyelle suivie de n/m lui-même suivi
            // d'une consonne (ou de la fin) forme une voyelle nasale —
            // « bonjour » se lit b-õ-ʒ-u-r, pas b-o-n-…
            if (j < m.length && (m[j] == 'n' || m[j] == 'm')) {
                val apres = if (j + 1 < m.length) m[j + 1] else ' '
                if (apres !in VOYELLES) j++
            }
            // Attaque : la consonne au contact du noyau (la dernière) —
            // c'est elle qui donne sa forme aux lèvres à l'attaque.
            if (i > curseur) out += Viseme.deMot(m.substring(curseur, i)).lastOrNull() ?: Viseme.SCHWA
            out += visemeDuNoyau(m.substring(i, j))
            curseur = j
            i = j
        }
        if (out.isEmpty()) {
            // Mot sans voyelle (« pst », sigles) : on le lit consonantique.
            return Viseme.deMot(m)
        }
        // Coda : la consonne au contact du noyau (la première).
        if (curseur < m.length) {
            out += Viseme.deMot(m.substring(curseur)).firstOrNull() ?: Viseme.SCHWA
        }
        return out
    }

    /**
     * Visème d'un groupe de voyelles écrites. L'ordre des tests compte :
     * « ou » doit l'emporter sur « o », « eau » sur « e ».
     */
    private fun visemeDuNoyau(groupe: String): Viseme = when {
        // Les nasales d'abord : « ain » commence par « ai », et
        // « comment » finit par « ent » — l'ordre des tests décide du son.
        groupe.startsWith("ain") || groupe.startsWith("ein") -> Viseme.E_OUVERT
        groupe.startsWith("an") || groupe.startsWith("am") ||
            groupe.startsWith("en") || groupe.startsWith("em") -> Viseme.A_NASAL
        groupe.startsWith("on") || groupe.startsWith("om") -> Viseme.O
        groupe.startsWith("in") || groupe.startsWith("im") -> Viseme.E_OUVERT
        groupe.startsWith("un") || groupe.startsWith("um") -> Viseme.EU
        groupe.startsWith("ai") || groupe.startsWith("ei") -> Viseme.E_OUVERT
        groupe.startsWith("eau") -> Viseme.O
        groupe.startsWith("au") -> Viseme.O
        groupe.startsWith("ou") -> Viseme.OU
        groupe.startsWith("oi") -> Viseme.EU
        groupe.startsWith("eu") || groupe.startsWith("œ") -> Viseme.EU
        groupe.startsWith("u") -> Viseme.U
        groupe.startsWith("i") || groupe.startsWith("y") -> Viseme.I
        groupe.startsWith("o") -> Viseme.O
        groupe.startsWith("é") || groupe.startsWith("è") || groupe.startsWith("ê") -> Viseme.E_OUVERT
        groupe.startsWith("e") -> Viseme.E
        groupe.startsWith("a") || groupe.startsWith("â") || groupe.startsWith("à") -> Viseme.A
        else -> Viseme.deLettre(groupe.first())
    }
}

/**
 * Deux formes de bouche sont-elles la même ? Comparaison à un centième
 * près : la scène ne se recompose que quand l'articulation change
 * vraiment, pas à chaque image.
 */
fun memeViseme(a: DoubleArray?, b: DoubleArray?): Boolean {
    if (a === null || b === null) return a === null && b === null
    for (i in 0 until 6) {
        if (kotlin.math.abs(a[i] - b[i]) > 0.01) return false
    }
    return true
}

/** Douceur du glissement : départ et arrivée sans à-coup. */
private fun lisser(u: Double): Double {
    val x = u.coerceIn(0.0, 1.0)
    return x * x * (3 - 2 * x)
}
