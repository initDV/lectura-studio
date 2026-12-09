package io.github.initdv.lectura

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.sin

/**
 * Gestes parasites et gestes scénarisés — copiés de `character.js`
 * (bloc « Geste parasite » et table `GESTES_SCENES`), **durées, amplitudes
 * et fenêtres à l'identique**.
 *
 * Pourquoi ça change tout : dans l'ancien, le personnage ne restait
 * **jamais** figé. Quand rien ne se passait — pas de geste, pas de bras
 * levé, pas de parole — un micro-mouvement d'épaule ou de coude arrivait
 * toutes les 5,5 à 12 s ; une fois sur trois, c'était un geste scénarisé
 * (se gratter la tête, ajuster ses lunettes). C'est ce qui donne
 * l'impression d'un corps vivant plutôt que d'une pose.
 *
 * Le tirage est **déterministe** ([hasard]) : l'export d'une scène donne
 * exactement les mêmes mouvements que la scène vue à l'écran, et les tests
 * peuvent vérifier les fenêtres. L'ancien utilisait `Math.random()` —
 * l'esprit est conservé (irrégularité), la reproductibilité en plus.
 */
object GestesParasites {

    /** Durées des gestes ponctuels (`GESTES` de l'ancien), en millisecondes. */
    val DUREES: Map<String, Long> = mapOf(
        "hoche" to 650L,
        "secoue" to 750L,
        "sursaut" to 380L,
        "coucou" to 1400L,
        // Gestes expressifs (2026-11-16) : plus de variété selon l'émotion.
        "sursaut_fort" to 500L,    // saut vertical ample (enthousiaste, excité)
        "sursaut_double" to 700L,  // deux petits sauts (peur intense, surprise)
        "hoche_lent" to 1100L,     // hochement profond et lent (triste, contemplatif)
        "dodeline" to 800L,        // tête qui se balance latéralement (amusé, curieux)
        "tremble" to 500L,         // vibration rapide de la tête (colère contenue)
    )

    /** Un geste ponctuel amorti : tête, saut, salut, agitation. */
    data class Impulsion(
        val gx: Double = 0.0,
        val gy: Double = 0.0,
        val saut: Double = 0.0,
        val salut: Double = 0.0,
        val agite: Double = 0.0,
        val actif: Boolean = false,
    )

    /**
     * Port de la boucle de geste de `tick()` : [u] = avancement 0..1 du
     * geste, [k] = gain (réduction × réglage), [echelle] = facteur du
     * personnage (1 robot, ~0,55 humain).
     */
    fun impulsion(type: String, u: Double, k: Double, echelle: Double): Impulsion {
        if (u < 0.0 || u >= 1.0) return Impulsion()
        return when (type) {
            "hoche" -> Impulsion(gy = sin(u * 4 * PI) * 5 * (1 - u) * k * echelle)
            "hoche_lent" -> Impulsion(gy = sin(u * 2 * PI) * 7 * (1 - u) * k * echelle)
            "secoue" -> Impulsion(gx = sin(u * 6 * PI) * 5 * (1 - u) * k * echelle)
            "dodeline" -> Impulsion(
                gx = sin(u * 3 * PI) * 7 * (1 - u) * k * echelle,
                gy = sin(u * 2 * PI) * 2 * (1 - u) * k * echelle,
            )
            "tremble" -> Impulsion(gx = sin(u * 15 * PI) * 3 * (1 - u) * k * echelle)
            "coucou" -> Impulsion(
                salut = minOf(1.0, sin(u * PI) * 1.8),
                agite = sin(u * 10 * PI) * 22 * echelle,
            )
            "sursaut_fort" -> Impulsion(saut = -sin(u * PI) * 18 * k * echelle)
            "sursaut_double" -> Impulsion(saut = -abs(sin(u * 2 * PI)) * 12 * k * echelle)
            // Tout le reste (dont « sursaut ») : petit saut unique.
            else -> Impulsion(saut = -sin(u * PI) * 9 * k * echelle)
        }.copy(actif = true)
    }

    /**
     * Gestes scénarisés : séquences multi-articulations jouées au repos.
     * Keyframes sur l'épaule droite, l'avant-bras droit, l'inclinaison de
     * tête et le décalage horizontal (`armR`, `foreR`, `headR`, `gx`).
     */
    enum class Scene(val dureeMs: Long) {
        Gratter(2000L),
        Lunettes(1500L),
    }

    private class Cle(val t: Double, val armR: Double, val foreR: Double, val headR: Double, val gx: Double)

    private val GRATTER = listOf(
        Cle(0.0, 0.0, 0.0, 0.0, 0.0),
        Cle(0.28, -120.0, -80.0, -6.0, -4.0),
        Cle(0.38, -125.0, -90.0, -6.0, -4.0),
        Cle(0.46, -120.0, -80.0, -6.0, -4.0),
        Cle(0.54, -125.0, -90.0, -6.0, -4.0),
        Cle(0.62, -120.0, -80.0, -6.0, -4.0),
        Cle(0.85, -120.0, -80.0, -6.0, -4.0),
        Cle(1.0, 0.0, 0.0, 0.0, 0.0),
    )
    private val LUNETTES = listOf(
        Cle(0.0, 0.0, 0.0, 0.0, 0.0),
        Cle(0.30, -140.0, -110.0, -2.0, 1.0),
        Cle(0.45, -145.0, -120.0, -2.0, 1.0),
        Cle(0.55, -140.0, -110.0, -2.0, 1.0),
        Cle(0.70, -142.0, -115.0, -2.0, 1.0),
        Cle(1.0, 0.0, 0.0, 0.0, 0.0),
    )

    /** Sortie d'une scène à [u] (0..1) : interpolation lissée entre keyframes. */
    data class ScenePose(
        val armR: Double = 0.0,
        val foreR: Double = 0.0,
        val headR: Double = 0.0,
        val gx: Double = 0.0,
    )

    fun scene(type: Scene, u: Double): ScenePose {
        if (u < 0.0 || u >= 1.0) return ScenePose()
        val kf = if (type == Scene.Gratter) GRATTER else LUNETTES
        var k1 = kf.first()
        var k2 = kf.last()
        for (i in 0 until kf.size - 1) {
            if (u >= kf[i].t && u <= kf[i + 1].t) {
                k1 = kf[i]
                k2 = kf[i + 1]
                break
            }
        }
        val f = (u - k1.t) / ((k2.t - k1.t).takeIf { it != 0.0 } ?: 1.0)
        val sm = f * f * (3 - 2 * f)
        fun m(a: Double, b: Double) = a + (b - a) * sm
        return ScenePose(
            armR = m(k1.armR, k2.armR),
            foreR = m(k1.foreR, k2.foreR),
            headR = m(k1.headR, k2.headR),
            gx = m(k1.gx, k2.gx),
        )
    }

    /** Un parasite : micro-mouvement sur une articulation, [amp] degrés. */
    enum class Articulation { Bras, EpauleG, EpauleD, CoudeG, CoudeD }

    /**
     * L'état d'un geste parasite en cours. Port de `this.parasite` +
     * `this.scene` de l'ancien, avec **les mêmes fenêtres** :
     *  - premier parasite entre 4 et 7 s ;
     *  - ensuite 5,5 à 9 s au repos, 12 à 18 s pendant la parole ;
     *  - une fois sur trois, un geste scénarisé à la place, puis 9 à 15 s
     *    de calme.
     *
     * [avancer] est appelé à chaque image ; il décide et joue. À
     * [reduced] (mouvement réduit demandé par le système), rien ne se
     * déclenche : l'ancien respectait déjà `prefers-reduced-motion`.
     */
    class Moteur(
        private val reduced: Boolean = false,
        private val graine: Int = 0,
    ) {
        /** Temps du prochain parasite (ms). */
        var prochainMs: Long = 4000L + (hasard(0, graine) * 3000).toLong()
            private set

        private var parasiteType: Articulation? = null
        private var parasiteDebut = 0L
        private var parasiteDuree = 0L
        private var parasiteAmp = 0.0

        var scene: Scene? = null
            private set
        private var sceneDebut = 0L

        /** Appelé après chaque décision : utile au diagnostic et aux tests. */
        var tirages: Int = 0
            private set

        /**
         * Avance jusqu'à [tMs]. [gesteActif] / [brasActif] viennent de
         * l'extérieur (un geste ponctuel ou un bras levé interdit le
         * parasite) ; [parle] = niveau de parole lissé (0..1), au-dessus de
         * 0,4 le personnage parle, on ne le dérange pas.
         */
        fun avancer(
            tMs: Long,
            gesteActif: Boolean,
            brasActif: Boolean,
            parle: Double,
            echelle: Double,
        ) {
            // Scène en cours ?
            val s = scene
            if (s != null && tMs - sceneDebut >= s.dureeMs) scene = null
            // Fin d'un parasite : la fenêtre écoulée le rend nul.
            if (tMs > prochainMs && !reduced && !gesteActif && !brasActif && scene == null && parle < 0.4) {
                tirages++
                if (hasard(tirages * 2, graine) < 0.35) {
                    val type = if (hasard(tirages * 2 + 1, graine) < 0.5) Scene.Gratter else Scene.Lunettes
                    scene = type
                    sceneDebut = tMs
                    prochainMs = tMs + 9000L + (hasard(tirages * 3, graine) * 6000).toLong()
                } else {
                    val types = Articulation.entries
                    val type = types[(hasard(tirages * 2 + 1, graine) * types.size).toInt().coerceIn(0, types.size - 1)]
                    parasiteType = type
                    parasiteDebut = tMs
                    parasiteDuree = 400L + (hasard(tirages * 3, graine) * 500).toLong()
                    // Coude : 5 à 10° ; épaule / bras : 3 à 8° — fois l'échelle.
                    parasiteAmp = ((if (type == Articulation.CoudeG || type == Articulation.CoudeD) 5.0 else 3.0) +
                        hasard(tirages * 4, graine) * 5.0) * echelle
                    prochainMs = tMs + if (parle > 0.3) {
                        12000L + (hasard(tirages * 5, graine) * 6000).toLong()
                    } else {
                        5500L + (hasard(tirages * 5, graine) * 3500).toLong()
                    }
                }
            }
        }

        /** Micro-mouvements en cours, en degrés (parasites). */
        data class Micro(
            val epauleG: Double = 0.0,
            val epauleD: Double = 0.0,
            val coudeG: Double = 0.0,
            val coudeD: Double = 0.0,
        )

        /** Valeur courante des parasites à [tMs] (0 si aucun). */
        fun micro(tMs: Long, k: Double): Micro {
            val type = parasiteType ?: return Micro()
            val u = (tMs - parasiteDebut).toDouble() / parasiteDuree
            if (u < 0.0 || u >= 1.0) return Micro()
            // Enveloppe en cloche : le micro-mouvement part de zéro et y revient.
            val a = parasiteAmp * sin(u * PI) * k
            return when (type) {
                Articulation.Bras -> Micro(epauleG = a, epauleD = -a)
                Articulation.EpauleG -> Micro(epauleG = a)
                Articulation.EpauleD -> Micro(epauleD = -a)
                Articulation.CoudeG -> Micro(coudeG = a)
                Articulation.CoudeD -> Micro(coudeD = -a)
            }
        }

        /** Scène en cours à [tMs] (pose interpolée, nulle hors scène). */
        fun sceneA(tMs: Long): ScenePose {
            val s = scene ?: return ScenePose()
            val u = (tMs - sceneDebut).toDouble() / s.dureeMs
            return GestesParasites.scene(s, u)
        }
    }

    /**
     * Tirage déterministe 0..1 (hash GLSL, comme [VieAutonome]) —
     * remplace `Math.random()` : mêmes gestes à l'export qu'à l'écran.
     */
    fun hasard(i: Int, graine: Int = 0): Double {
        val x = sin(i * 12.9898 + graine * 78.233) * 43758.5453
        return x - floor(x)
    }
}
