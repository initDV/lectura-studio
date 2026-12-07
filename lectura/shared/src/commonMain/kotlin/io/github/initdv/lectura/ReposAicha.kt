package io.github.initdv.lectura

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

/**
 * Repos des lectrices — port fidèle du moteur v1.1.6.
 *
 * `AichaMotion.pose()` évalué sur un plan vide (aucune cue, aucune marche,
 * aucune parole) avec le gain de présence : il ne reste que la vie —
 * respiration, micro-poids, fatigue, clignements, regard, cheveux. Les
 * formules et constantes sont celles du moteur d'origine (fenêtres
 * GLASSES/FATIGUE/TERMINAL/HIP_REST, BLINKS, cycles de17,4 s), appliquées
 * aux pièces du SVG du catalogue.
 *
 * Écart assumé et documenté : le moteur d'origine redessinait les
 * contours (paupières, bouche, membres). Ici le repos s'exprime en
 * transformations sur les ids — le clignement est un aplatissement de
 * l'œil, la bouche reste au repos du fichier. Le redessin exact viendra
 * avec la parole (bouche synchronisée,2b.3).
 */

// ------------------------------------------------------------ helpers
// Identiques à AichaMotion : bound, mix, smooth, pulse.

internal fun bound(v: Double, lo: Double, hi: Double): Double = min(hi, max(lo, v))

internal fun smooth(a: Double, b: Double, t: Double): Double {
    val u = bound((t - a) / (b - a), 0.0, 1.0)
    return u * u * (3 - 2 * u)
}

private fun pulse(t: Double, a: Double, b: Double, c: Double, d: Double): Double =
    smooth(a, b, t) * (1 - smooth(c, d, t))

private val GLASSES = doubleArrayOf(2.62, 3.52, 3.94, 4.88)
private val FATIGUE = doubleArrayOf(5.64, 6.74, 7.18, 7.99)
private val TERMINAL = doubleArrayOf(9.62, 10.24, 10.73, 11.46)
private val HIP_REST = doubleArrayOf(12.08, 13.15, 15.54, 16.86)
private val BLINKS = doubleArrayOf(1.19, 4.02, 7.15, 10.76)

/** Clignements du moteur d'origine : quatre pics sur un cycle de 13,55 s. */
private fun blink(t: Double): Double {
    val q = t % 13.55
    var v = 0.0
    for (b in BLINKS) v = max(v, pulse(q, b - 0.061, b, b + 0.019, b + 0.132))
    return v
}

// ------------------------------------------------------------ pose

/** La pose de repos, champs exacts de `AichaMotion.Pose`. */
internal data class PoseRepos(
    val t: Double,
    val breath: Double,
    val weight: Double,
    val settle: Double,
    val hip: Double,
    val chest: Double,
    val torse: Double,
    val neckDeg: Double,
    val tilt: Double,
    val yawDeg: Double,
    val pitchDeg: Double,
    val gazeX: Double,
    val gazeY: Double,
    val hairL: Double,
    val hairR: Double,
    val lunettes: Double,
    val ajuste: Double,
    val blinkL: Double,
    val blinkR: Double,
    val coup: Double,
    val tete: Double,
    val ourlet: Double,
    val hancheR: Double,
)

/**
 * `AichaMotion.pose()` en plan vide, gain1 : la vie sans geste.
 * [portLunettes] : le personnage porte des lunettes (la pièce
 * `lunettes` du fichier contient des enfants, comme le déterminait
 * l'ancien rig).
 */
internal fun poseRepos(tMs: Long, portLunettes: Boolean): PoseRepos {
    val t = tMs / 1000.0
    val activity = smooth(0.0, 0.32, t)
    val foyer = sin(t * 0.91 - 0.32) + 0.27 * sin(t * 1.63)
    val q = t % 17.4

    fun free(fen: DoubleArray): Double = pulse(q, fen[0], fen[1], fen[2], fen[3])

    val coup = activity * pulse(q, 0.74, 1.0, 1.58, 2.07)
    val tete = coup * coup
    val attire = free(GLASSES)
    val lunettes = if (portLunettes) attire else 0.0
    val ourlet = if (portLunettes) 0.0 else 0.88 * attire
    val hanche = free(HIP_REST) // bound(1.34·k) = 1 pour k = 1
    val appui = free(FATIGUE)
    val fatigue = appui
    val talon = smooth(0.28, 1.0, appui)
    val relache = if (q > FATIGUE[2]) bound(fatigue - talon, 0.0, 1.0) else 0.0
    val regard = free(TERMINAL)
    val tourne = regard * smooth(9.85, 10.42, q)
    val bassin = 1.95 * fatigue
    val repos = activity * (0.64 + 0.36 * cos(0.51 * t - 0.23))
    val dehanche = 2.35 * repos * (1 - appui) + 4.4 * hanche
    val torse = bound(13 * repos - 27 * hanche, -33.0, 33.0)
    val lids = max(0.58 * talon, 0.62 * relache)

    val breath = activity * (0.52 * sin(1.83 * t - 0.29) + 0.16 * sin(2.43 * t + 0.30)) +
        5.2 * talon - 8 * relache
    val weight = activity * 0.88 * foyer + dehanche - 0.5 * lunettes - 4.6 * fatigue
    val settle = 0.26 * activity * (1 - cos(t * 1.19)) + 1.9 * fatigue + 1.1 * activity
    val hip = activity * -0.46 * foyer - 0.45 * dehanche + bassin
    val chest = activity * 0.62 * foyer + 0.56 * dehanche - 0.83 * bassin
    val neckDeg = 0.64 * tete + 1.35 * tourne
    val tilt = activity * 0.56 * sin(t * 1.51) + 1.15 * tete - 0.75 * lunettes + 2.15 * hanche
    val yawDeg = bound(2.4 * tete + 14.6 * tourne - 6.4 * hanche, -19.0, 19.0)
    val pitchDeg = bound(1.4 * lunettes + 3.4 * fatigue, -13.0, 13.0)
    val gazeX = bound(coup + 1.72 * regard, -1.8, 1.8)
    val gazeY = 0.75 * talon + 1.3 * relache + 0.45 * regard
    val hairL = activity * 0.24 * sin(t * 2.3)
    val hairR = activity * 0.29 * sin(t * 2.11 + 0.5)
    val ajuste = -0.9 * lunettes * pulse(q, GLASSES[1], 3.78, GLASSES[2], 4.23)
    val blinkL = max(lids, blink(t))
    val blinkR = max(lids, blink(t - 0.009))
    val hancheR = max(0.0, hanche)

    return PoseRepos(
        t = t,
        breath = breath,
        weight = weight,
        settle = settle,
        hip = hip,
        chest = chest,
        torse = torse,
        neckDeg = neckDeg,
        tilt = tilt,
        yawDeg = yawDeg,
        pitchDeg = pitchDeg,
        gazeX = gazeX,
        gazeY = gazeY,
        hairL = hairL,
        hairR = hairR,
        lunettes = lunettes,
        ajuste = ajuste,
        blinkL = blinkL,
        blinkR = blinkR,
        coup = coup,
        tete = tete,
        ourlet = ourlet,
        hancheR = hancheR,
    )
}

// ------------------------------------------------------------ géométrie (AichaGeometry)

private fun rot(x: Double, y: Double, degres: Double, px: Double, py: Double): Pair<Double, Double> {
    if (degres == 0.0) return x to y
    val r = degres * PI / 180.0
    val c = cos(r)
    val s = sin(r)
    val dx = x - px
    val dy = y - py
    return px + dx * c - dy * s to py + dx * s + dy * c
}

/** `AichaGeometry.neck` : le cou porte la tête. */
private fun neckPoint(p: PoseRepos, x: Double, y: Double): Pair<Double, Double> {
    val (rx, ry) = rot(x, y, p.neckDeg, 0.0, 28.0)
    return rx + 0.015 * p.yawDeg to ry - 0.31 * p.breath
}

/** Repères des tresses (AichaRig.STRANDS), en coordonnées du viewBox. */
private val STRANDS = listOf(-10.0 to -12.0, -12.0 to -8.0, -13.5 to -3.0)

// ------------------------------------------------------------ rig

/**
 * Le repos des lectrices — et leurs gestes : la carte d'overrides du
 * dessin, calculée avec les formules ci-dessus et la géométrie d'origine
 * (pivots bassin0/77, buste0/72, crâne0/16.9, cou0/28 — coordonnées du
 * viewBox, comme le moteur d'origine qui remplaçait la matrice du nœud).
 *
 * [cue] : la geste active à cet instant — les termes de `acting()` et
 * `hands()` s'ajoutent au repos (port2b.4). Null = repos pur.
 */
fun rigAicha(
    tMs: Long,
    portLunettes: Boolean,
    cue: CueGeste? = null,
): Map<String, List<TransfertSvg>> {
    val base = poseRepos(tMs, portLunettes)
    val a = actingGeste(cue, tMs / 1000.0)
    val (mainL, mainR) = handsGeste(cue, tMs / 1000.0)

    // Fusion repos + geste : pose() avec marches absentes (libres =1).
    val p = base.copy(
        neckDeg = base.neckDeg + a.neck,
        tilt = base.tilt + a.tilt,
        yawDeg = bound(base.yawDeg + a.yaw, -19.0, 19.0),
        pitchDeg = bound(base.pitchDeg + a.pitch, -13.0, 13.0),
        gazeX = bound(base.gazeX + a.gazeX, -1.8, 1.8),
        gazeY = base.gazeY + a.gazeY,
        weight = base.weight + a.weight,
        hip = base.hip + a.hip,
        chest = base.chest + a.chest,
        torse = bound(base.torse + a.torse, -33.0, 33.0),
    )
    // Bras : rotation d'épaule et de poignet (warp de manche non porté —
    // écart assumé, voir l'en-tête de Gestes.kt).
    val armL = 0.55 + mainL[0]
    val armR = 0.25 + mainR[0]
    val wristL = bound(-0.9 + mainL[3] + 5 * base.ourlet, -19.0, 19.0)
    val wristR = bound(0.3 + mainR[3], -19.0, 19.0)

    // Tête (AichaGeometry.Head) — origin, angle, échelles.
    val yawRad = p.yawDeg * PI / 180.0
    val h = abs(p.pitchDeg)
    val angle = p.tilt + 0.38 * p.neckDeg
    val (nx, ny) = neckPoint(p, 0.0, 16.9)
    val originY = ny - 16.9
    val up = 0.132 * p.pitchDeg
    val sx = cos(yawRad)
    val sy = 1 - 0.0041 * h
    val faceX = 2.36 * sin(yawRad) / 0.33
    val faceY = 0.12 * p.pitchDeg
    val rx = 1 - 0.059 * abs(p.yawDeg) / 20
    val ry = 1 - 0.006 * h

    // Cage du sweat (AichaGeometry.Cage) : matrice [c 0 / pente 1] —
    // exactement `setValues{c,0,0, pente,1,0}` d'AichaRig : le pente est
    // un CISAILLEMENT vertical (scaleY reste1). Lire la matrice comme un
    // scale écrasait le torse à ~0 : le sweat disparaissait.
    val torseRad = p.torse * PI / 180.0
    val cageC = cos(torseRad)
    val cageSlope = 0.38 * sin(torseRad)

    val ops = mutableMapOf<String, List<TransfertSvg>>()

    ops["bassin"] = listOf(
        TransfertSvg.Deplacer(p.weight.toFloat(), p.settle.toFloat()),
        TransfertSvg.Tourner(p.hip.toFloat(), 0f, 77f),
    )
    ops["buste"] = listOf(
        TransfertSvg.Deplacer(0f, (0.8 * p.settle).toFloat()),
        TransfertSvg.Tourner(p.chest.toFloat(), 0f, 72f),
    )
    // Ordre d'AichaRig : cage d'abord, puis `preScale(breath,0,72)` —
    // en liste SVG (premier = à gauche du produit) : T72 · S · T-72 · Cage.
    ops["sweat"] = listOf(
        TransfertSvg.Deplacer(0f, 72f),
        TransfertSvg.Etirer(
            (1 + 0.0086 * p.breath).toFloat(),
            (1 + 0.0105 * p.breath).toFloat(),
        ),
        TransfertSvg.Deplacer(0f, -72f),
        TransfertSvg.Matrice(cageC.toFloat(), cageSlope.toFloat(),0f,1f,0f,0f),
    )
    ops["tete"] = listOf(
        TransfertSvg.Deplacer(0f, originY.toFloat()),
        TransfertSvg.Tourner(angle.toFloat(), 0f, 16.9f),
        TransfertSvg.Deplacer(0f, up.toFloat()),
        TransfertSvg.Etirer(sx.toFloat(), sy.toFloat()),
    )
    ops["plan-visage"] = listOf(
        TransfertSvg.Deplacer(faceX.toFloat(), faceY.toFloat()),
        TransfertSvg.Etirer(rx.toFloat(), ry.toFloat()),
    )
    if (portLunettes) {
        ops["lunettes"] = listOf(TransfertSvg.Deplacer(0f, p.ajuste.toFloat()))
    }

    // Profils de construction : masqués par l'ancien moteur dès l'init
    // (`set('profil-l', { display:'none' })` d'AichaRig/rig.js). Sans
    // cela, les <use href="#handL"> restent visibles — petits traits
    // parasites près du casque.
    ops["profil-l"] = listOf(TransfertSvg.Cacher)
    ops["profil-r"] = listOf(TransfertSvg.Cacher)

    // Regard : l'iris droit vit dans le repère miroir de son œil.
    val gx = p.gazeX.toFloat()
    val gy = p.gazeY.toFloat()
    ops["iris-l"] = listOf(TransfertSvg.Deplacer(gx, gy))
    ops["iris-r"] = listOf(TransfertSvg.Deplacer(-gx, gy))

    // Clignement : aplatissement vertical de l'œil autour de son centre
    // (écart assumé au redessin exact des paupières — voir l'en-tête).
    ops["oeil-l"] = listOf(TransfertSvg.Etirer(1f, (1 - 0.92 * p.blinkL).toFloat()))
    ops["oeil-r"] = listOf(TransfertSvg.Etirer(1f, (1 - 0.92 * p.blinkR).toFloat()))

    // Tresses : rotation autour des pivots d'origine, miroir à droite.
    for (i in STRANDS.indices) {
        val (px, py) = STRANDS[i]
        val facteur = 1 - 0.061 * i
        val fris = 0.21 * sin(p.t * 4.2 + i * 0.95) * abs(p.hairL + p.hairR) * 0.16
        ops["tresse-l-$i"] = listOf(
            TransfertSvg.Tourner((p.hairL * facteur + fris).toFloat(), px.toFloat(), py.toFloat()),
        )
        ops["tresse-r-$i"] = listOf(
            TransfertSvg.Tourner((-p.hairR * facteur + fris).toFloat(), px.toFloat(), py.toFloat()),
        )
    }

    // Manches : la cage + la respiration du buste s'y appliquent
    // TOUJOURS (AichaRig.sleeve construit les manches dans le repère
    // cage ; rig.js réécrit leurs tracés avec priseHanche). Avant
    // correction, seules les rotations de geste étaient posées — et
    // seulement si cue ≠ null : le torse bougeait sans les manches
    // (défaut mesuré par le banc :2,2 px d'écart d'ancrage à t=850 ms).
    // Ordre de la liste : cage d'abord, geste ensuite (le point subit
    // la liste de droite à gauche — la cage reste l'extérieur, donc
    // l'épaule reste attachée au sweat pendant la rotation).
    val suiviBuste = listOf(
        TransfertSvg.Deplacer(0f, 72f),
        TransfertSvg.Etirer(
            (1 + 0.0086 * p.breath).toFloat(),
            (1 + 0.0105 * p.breath).toFloat(),
        ),
        TransfertSvg.Deplacer(0f, -72f),
        TransfertSvg.Matrice(cageC.toFloat(), cageSlope.toFloat(), 0f, 1f, 0f, 0f),
    )
    ops["bras-l"] = suiviBuste
    ops["bras-r"] = suiviBuste

    // Bras : delta depuis la pose de base du fichier (épaule ±22.5 /35,
    // poignet à l'extrémité de la manche ; le bras droit vit dans son
    // repère miroir, d'où l'angle inversé).
    if (cue != null) {
        ops["bras-l"] = suiviBuste + TransfertSvg.Tourner(
            (armL - 0.55).toFloat(), -22.5f, 35f,
        )
        ops["bras-r"] = suiviBuste + TransfertSvg.Tourner(
            (-(armR - 0.25)).toFloat(), 22.5f, 35f,
        )
        ops["poignet-l"] = listOf(
            TransfertSvg.Tourner(wristL.toFloat(), -33.1f, 101.7f),
        )
        ops["poignet-r"] = listOf(
            TransfertSvg.Tourner((-wristR).toFloat(), -33.1f, 101.7f),
        )
    }

    return ops
}

/** La pièce `lunettes` porte des enfants : le personnage a des lunettes. */
fun lunettesDuDocument(document: DocumentSvg?): Boolean {
    val noeud = document?.index?.get("lunettes") ?: return false
    return noeud is NoeudSvg.Groupe && noeud.enfants.isNotEmpty()
}
