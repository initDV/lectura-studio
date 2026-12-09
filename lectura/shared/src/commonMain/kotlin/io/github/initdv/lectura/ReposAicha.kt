package io.github.initdv.lectura

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round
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

/** Identique à `AichaMotion.pulse` — repris par [VieAutonome]. */
internal fun pulse(t: Double, a: Double, b: Double, c: Double, d: Double): Double =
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
    /** Coup de talon du pied gauche (degrés,0 = à plat) — catégorie1. */
    val talonL: Double,
    /** Coup de talon du pied droit (idem). */
    val talonR: Double,
    /** Frôlement de la cuisse0..1 (catégorie1, main qui glisse). */
    val mainVetement: Double,
    /** Masse des bras (degrés d'épaule) : la fatigue les fait tomber. */
    val brasLourd: Double,
    /** Catégorie3 : sourcils de l'émotion (0..1) et sourire (−1..1). */
    val sourcilsEmotion: Double,
    val sourire: Double,
    /**
     * Sourcils de l'expression de l'ancien (`character.js`) : hauteur en px
     * (négatif = levé) et inclinaison (positif = triste, négatif = fâché).
     * Nuls au repos — les références du banc restent exactes.
     */
    val sourcilsHaut: Double = 0.0,
    val sourcilsInclinaison: Double = 0.0,
    /** Papillons de cils : `lid` de l'ancien (1 = ouvert). */
    val paupieres: Double = 1.0,
    /**
     * Hauteur propre à chaque sourcil (px, négatif = levé) : c'est le
     * désaccord des deux qui fait « sceptique » ou « jaloux ».
     */
    val sourcilsGauche: Double = 0.0,
    val sourcilsDroit: Double = 0.0,
    /** Ouverture des lèvres 0..1 (canal `levres` du moteur). */
    val levres: Double = 0.0,
    val hancheR: Double,
)

/** `acting()` nul — plan sans cue (ou avant la première). */
private val ACTING_VIDE = ActingGeste(
    intensity = 0.0, face = 0.0, gazeX = 0.0, gazeY = 0.0,
    neck = 0.0, tilt = 0.0, yaw = 0.0, pitch = 0.0,
    weight = 0.0, hip = 0.0, chest = 0.0, torse = 0.0, appui = 0.0,
)

/**
 * `AichaMotion.pose()` — plan vide, gain1, avec les termes de `acting()`
 * ([a] et son antériorité de 0,158 s pour l'inertie des cheveux).
 * [portLunettes] : le personnage porte des lunettes (la pièce
 * `lunettes` du fichier contient des enfants, comme le déterminait
 * l'ancien rig).
 */
internal fun poseRepos(
    tMs: Long,
    portLunettes: Boolean,
    a: ActingGeste = ACTING_VIDE,
    aPrecedent: ActingGeste = ACTING_VIDE,
    vie: VieAutonome = VieAutonome.NEUTRE,
    affect: EtatAffectif = EtatAffectif.NEUTRE,
    /**
     * Attente hors lecture (secondes) : pendant la respiration du cycle,
     * c'est elle qui fait vivre le personnage du bureau. 0 = rien ne
     * change (références du banc intactes).
     */
    attente: Double = 0.0,
    /** Expression vivante : seuls ses sourcils et ses paupières entrent ici. */
    vivant: ExpressionVivante = ExpressionVivante.VIDE,
): PoseRepos {
    val t = tMs / 1000.0
    // L'attente est portée sur le temps de la VIE, pas sur celui de la
    // scène : le mouvement propre du repos (poids, déhanchement, coup de
    // tête) ne doit pas être ré-échelonné au passage du texte à la
    // respiration — sinon on verrait un à-coup, puis le balancement se
    // relancerait comme un métronome.
    val horloge = t + attente
    val activity = smooth(0.0, 0.32, horloge)
    val foyer = sin(horloge * 0.91 - 0.32) + 0.27 * sin(horloge * 1.63)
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
    // Port de `AichaMotion.pose()` avec les termes de `acting()` : le
    // repos d'origine n'est jamais « pur » — l'appui du geste module le
    // repos (1 − .84·bound(a.appui)), qui entre dans le dehanche, donc
    // dans weight/hip/chest/torse. Le fusionner après coup (base + a)
    // laissait le torse et le bassin hors référence (8,34 % au souffle).
    val aAppui = a.appui.coerceIn(0.0, 1.0)
    val repos = activity * (0.64 + 0.36 * cos(0.51 * horloge - 0.23)) * (1 - 0.84 * aAppui)
    val dehanche = 2.35 * repos * (1 - appui) + 4.4 * hanche
    val torse = bound((a.torse + 13 * repos - 27 * hanche) * (1 - lunettes), -33.0, 33.0)
    val lids = max(0.58 * talon, 0.62 * relache)

    val breath = activity * (0.52 * sin(1.83 * horloge - 0.29) + 0.16 * sin(2.43 * horloge + 0.30)) +
        5.2 * talon - 8 * relache
    val weight = a.weight + activity * 0.88 * foyer + dehanche - 0.5 * lunettes - 4.6 * fatigue
    val settle = 0.26 * activity * (1 - cos(horloge * 1.19)) + 1.9 * fatigue +
        (1.1 * activity + 1.2 * hanche + a.ressort)
    val hip = a.hip + activity * -0.46 * foyer - 0.45 * dehanche + bassin
    val chest = a.chest + activity * 0.62 * foyer + 0.56 * dehanche - 0.83 * bassin +
        0.5 * a.busteAvant
    val neckDeg = a.neck + 0.64 * tete + 1.35 * tourne
    val tilt = a.tilt + activity * 0.56 * sin(horloge * 1.51) + 1.15 * tete -
        0.75 * lunettes + 2.15 * hanche
    val yawDeg = bound(a.yaw + 2.4 * tete + 14.6 * tourne - 6.4 * hanche, -19.0, 19.0)
    // Catégorie2.2 : le buste avance légèrement en question (mieux écouter
    // la réponse) — la tête suit d'un demi-degré, jamais plus.
    val pitchDeg = bound(
        a.pitch + 0.29 * settle + 1.4 * lunettes + 3.4 * fatigue +
            0.9 * a.busteAvant,
        -13.0, 13.0,
    )
    val gazeX = bound(a.gazeX + coup + 1.72 * regard, -1.8, 1.8)
    val gazeY = a.gazeY + 0.75 * talon + 1.3 * relache + 0.45 * regard
    // Inertie des cheveux : décalage de phase de 0,158 s (v1.1.6).
    fun phase(v: ActingGeste) = v.tilt + v.neck * 1.65 + v.yaw * 0.21 + v.pitch * 0.25
    val inertia = bound((phase(aPrecedent) - phase(a)) * 0.94, -5.1, 5.1)
    val hairL = inertia + activity * 0.24 * sin(horloge * 2.3)
    val hairR = 0.79 * inertia + activity * 0.29 * sin(horloge * 2.11 + 0.5)
    val ajuste = -0.9 * lunettes * pulse(q, GLASSES[1], 3.78, GLASSES[2], 4.23)
    val blinkBase = max(lids, blink(t))
    val hancheR = max(0.0, hanche)

    // Catégorie1 : vie autonome (ennui, fatigue) — deltas additives,
    // nulles à VieAutonome.NEUTRE (références du banc intactes). Mêmes
    // bornes réappliquées qu'au téléphone (PoseVie.kt) : les deux côtés
    // doivent rester rigoureusement jumeaux. L'horloge de la vie inclut
    // l'attente, comme au téléphone : soupirs et pieds agités se
    // produisent pendant les respirations, pas au rythme des phrases.
    val d = vie.deltas(horloge)
    // Catégorie3 : le corps de l'émotion (Ibañez) — joie qui redresse et
    // ouvre, tristesse qui tasse, surprise qui relève le haut du corps.
    // Nul pour l'état NEUTRE : la pose de référence ne bouge pas.
    val e = affect.corps()
    return PoseRepos(
        t = t,
        breath = breath + d.breath,
        weight = weight + d.weight,
        settle = settle + d.settle,
        hip = hip + d.hip,
        chest = chest + d.chest + e.chest,
        torse = (torse + d.torse).coerceIn(-BornesVie.TORSE, BornesVie.TORSE),
        neckDeg = neckDeg + d.neck,
        tilt = tilt + d.tilt + e.tilt,
        yawDeg = (yawDeg + d.yaw).coerceIn(-BornesVie.YAW, BornesVie.YAW),
        pitchDeg = (pitchDeg + d.pitch + e.pitch).coerceIn(-BornesVie.PITCH, BornesVie.PITCH),
        gazeX = (gazeX + d.gazeX).coerceIn(-BornesVie.GAZE_X, BornesVie.GAZE_X),
        gazeY = gazeY + d.gazeY + e.gazeY,
        hairL = hairL,
        hairR = hairR,
        lunettes = lunettes,
        ajuste = ajuste,
        blinkL = max(blinkBase, d.blink),
        blinkR = maxOf(blink(t - 0.009), lids, d.blink),
        coup = coup,
        tete = tete,
        ourlet = ourlet,
        talonL = d.talonL,
        talonR = d.talonR,
        mainVetement = d.mainVetement,
        brasLourd = d.brasLourd,
        sourcilsEmotion = e.sourcils,
        sourire = e.sourire,
        hancheR = hancheR,
        // Sourcils et paupières de l'expression vivante : nuls/ouverts au
        // repos, donc sans effet tant qu'aucune expression n'est posée.
        sourcilsHaut = vivant.pose.browL,
        sourcilsInclinaison = vivant.pose.rot,
        paupieres = vivant.pose.lid,
        sourcilsGauche = 0.16 * vivant.pose.browL,
        sourcilsDroit = 0.16 * vivant.pose.browR,
    )
}

/**
 * La pose du bureau pour un état de vie et un instant — ouverte aux tests
 * (jeu vide, gain1, sans geste) pour vérifier les talons, le frôlement et
 * la garantie « NEUTRE = zéro ».
 */
internal fun poseReposVie(tMs: Long, vie: VieAutonome, portLunettes: Boolean = false): PoseRepos =
    poseRepos(tMs, portLunettes, ACTING_VIDE, ACTING_VIDE, vie)

/** Variante avec état affectif, pour les tests de la catégorie3. */
internal fun poseReposAffect(tMs: Long, affect: EtatAffectif, portLunettes: Boolean = false): PoseRepos =
    poseRepos(tMs, portLunettes, ACTING_VIDE, ACTING_VIDE, VieAutonome.NEUTRE, affect)

// ------------------------------------------------------------ géométrie (AichaGeometry)

/** Trois décimales, point décimal : format stable du SVG. */
private fun fmt(v: Double): String = (round(v * 1000) / 1000).toString()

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
 * [cue] : la geste active à cet instant. Null = le plan du moteur
 * d'origine insère toujours une cue « ecoute » [0 ; 2,4] (gap() de
 * planAicha) : pendant les 2,4 premières secondes, le repos est celui
 * de l'écoute, jamais un repos « pur ».
 */
fun rigAicha(
    tMs: Long,
    portLunettes: Boolean,
    cue: CueGeste? = null,
    vie: VieAutonome = VieAutonome.NEUTRE,
    affect: EtatAffectif = EtatAffectif.NEUTRE,
    attente: Double = 0.0,
    /**
     * Couches vivantes de l'ancien `character.js` (expression, geste
     * ponctuel, scène, parasite, ponctuation, coup d'œil). Vide par
     * défaut : la pose de référence du banc sort strictement inchangée.
     */
    vivant: ExpressionVivante = ExpressionVivante.VIDE,
): Map<String, List<TransfertSvg>> {
    // Cue par défaut du plan vide (v1.1.6) : écoute pendant les2,4 s.
    val cueEff = cue ?: if (tMs < 2400) CueGeste(0.0, 2.4, "ecoute", 1) else null
    val t = tMs / 1000.0
    val a = actingGeste(cueEff, t)
    val aPrecedent = actingGeste(cueEff, t - 0.158)
    // Les couches vivantes de l'ancien arrivent APRÈS le repos du moteur :
    // ce sont des deltas additives, exactement comme la vie autonome. À
    // [ExpressionVivante.VIDE], `p` et les gestes ne changent pas d'un
    // bit — les références du banc restent intactes.
    val p0 = poseRepos(tMs, portLunettes, a, aPrecedent, vie, affect, attente, vivant)
    val p = p0.avecVivant(vivant).appliquerVisage(vivant.visage)
    val vivantActif = vivant != ExpressionVivante.VIDE
    // Balancement des bras pendant la parole : l'ancien prenait
    // 7 × talkLissé × amplitude × swing (12 pour les humains, sinusoïdes
    // lentes). Ici, la source est le niveau de voix lissé.
    val balancement = if (vivantActif) 12.0 * vivant.parleLisse * 0.6 * vivant.pose.swing else 0.0
    val (mainL, mainR) = handsGeste(cueEff, t)
    // Côté qui mène : celui de la cue (même convention que `c.hand`).
    val coteMene = cueEff?.cote ?: 0

    // Bras : formules armL/armR de poseAicha (y compris les
    // contre-points en poids : −.16·weight / +.16·weight). Les poignets
    // (wristL/wristR de poseAicha) sont compris dans l'angle mesuré du
    // bloc poignet plus bas — seul l'angle total a été mesuré sur
    // l'ancien, aux deux points de calibration.
    // Épaules : la fatigue les fait tomber (brasLourd), même sens des deux
    // côtés — le poids du corps, pas un geste.
    // `armL`/`armR` comptent l'angle d'épaule ; l'expression de l'ancien y
    // ajoutait ses `armL`/`armR` (degrés) et le geste scénarisé, le
    // parasite ses micro-degrés. Signe du côté droit : l'ancien posait
    // `-o.armR` (le repère de son SVG est inversé).
    val armL = 0.55 + mainL[0] - 0.16 * p.weight - p.brasLourd +
        vivant.pose.armL + vivant.micro.epauleG + balancement
    val armR = 0.25 + mainR[0] + 0.16 * p.weight - p.brasLourd -
        vivant.pose.armR - vivant.micro.epauleD - vivant.scene.armR - balancement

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
        // Origine du cou (nx, ny −16.9) : le X n'est pas nul — l'ancien
        // translate(0.621 −0.181) à t=850 ms ; le figer à0 décalait toute
        // la tête (≈0,7 % de pixels par pièce du visage).
        TransfertSvg.Deplacer(nx.toFloat(), originY.toFloat()),
        TransfertSvg.Tourner(angle.toFloat(), 0f, 16.9f),
        TransfertSvg.Deplacer(0f, up.toFloat()),
        TransfertSvg.Etirer(sx.toFloat(), sy.toFloat()),
    )
    // Catégorie2.2 : sourcils qui se soulèvent (question). Le rig v1.1.6
    // redessine le tracé selon `out`/`in` ; ici, faute de ces entrées
    // (émotions = catégorie3), les deux sourcils montent d'un demi-pixel
    // — la course utile de la tête (40 px de haut) sans déformer l'arcade.
    // Op ajoutée SEULEMENT quand le trait est actif : à vide, la carte
    // reste celle du moteur, octet pour octet.
    // Catégorie3 : les sourcils de l'émotion s'ajoutent à ceux de l'intention.
    val sourcilsTotal = (a.sourcils + p.sourcilsEmotion).coerceAtMost(1.0)
    // Expression vivante : `browL`/`browR` de l'ancien sont des hauteurs en
    // px (négatif = levé) et `rot` une inclinaison (+ triste, − fâché). Le
    // moteur n'avait que le demi-pixel des traits d'intention ; on ajoute
    // la vraie course et l'axe de rotation, aux pivots des sourcils.
    val sourcilHaut = p.sourcilsHaut
    val sourcilRotation = p.sourcilsInclinaison
    if (sourcilsTotal > 0.0 || sourcilHaut != 0.0 || sourcilRotation != 0.0) {
        val monte = (-0.8 * sourcilsTotal).toFloat()
        // `browL` et `browR` peuvent différer (sceptique, jaloux, malicieux) :
        // c'est ce désaccord qui fait l'expression.
        // `sourcilsGauche`/`sourcilsDroit` viennent des canaux du visage du
        // moteur (asymétrie) ; `browL`/`browR` de la description de
        // l'ancien. Les deux s'additionnent : même nom, deux dessins.
        val hautL = monte + p.sourcilsGauche.toFloat()
        val hautR = monte + p.sourcilsDroit.toFloat()
        // Inclinaison symétrique autour du sourcil : l'ancien tournait
        // chacun en sens opposé, d'où l'asymétrie lisible (fâché / triste).
        val rotL = if (sourcilRotation != 0.0) -sourcilRotation.toFloat() else 0f
        val rotR = if (sourcilRotation != 0.0) sourcilRotation.toFloat() else 0f
        ops["sourcil-l"] = listOf(TransfertSvg.Deplacer(0f, hautL)) +
            if (rotL != 0f) listOf(TransfertSvg.Tourner(rotL, 0f, -9f)) else emptyList()
        ops["sourcil-r"] = listOf(TransfertSvg.Deplacer(0f, hautR)) +
            if (rotR != 0f) listOf(TransfertSvg.Tourner(rotR, 0f, -9f)) else emptyList()
    }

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

    // Catégorie3 — sourire de l'émotion : les lèvres au repos sont un
    // tracé fermé du fichier, non paramétré. Plutôt que de le redessiner
    // (risque de déformer le visage), on ajoute un rialto : le bord des
    // lèvres s'incurve de 1,1 px (la moitié de l'amplitude que le moteur
    // s'autorise, 1,06·joy) — lu comme un sourire sans toucher au reste
    // du visage. Op absente au repos : la carte reste celle du moteur.
    if (p.sourire != 0.0) {
        val courbe = 1.1 * p.sourire
        ops["levres-repos"] = listOf(
            TransfertSvg.Tracer(
                "M-5.2 ${fmt(11 - 0.5 * courbe)} Q0 ${fmt(11.6 + 1.6 * courbe)} 5.2 ${fmt(11 - 0.5 * courbe)}",
            ),
        )
    }

    // Clignement : aplatissement vertical de l'œil autour de son centre
    // (écart assumé au redessin exact des paupières — voir l'en-tête).
    // `lid` de l'ancien (1 = ouvert) ferme l'œil en continu (demi-paupière
    // des expressions « sceptique », « fatigue », « rire »), en plus du
    // clignement déjà calculé par le moteur.
    val fermetureLid = (1 - p.paupieres).coerceIn(0.0, 0.85)
    ops["oeil-l"] = listOf(
        TransfertSvg.Etirer(1f, (1 - 0.92 * p.blinkL).toFloat() * (1 - fermetureLid).toFloat()),
    )
    ops["oeil-r"] = listOf(
        TransfertSvg.Etirer(1f, (1 - 0.92 * p.blinkR).toFloat() * (1 - fermetureLid).toFloat()),
    )

    // Catégorie1 — pieds qui s'agitent : le talon se lève et la chaussure
    // bascule sur son orteil (le SVG n'a que la chaussure, pas la jambe :
    // la cheville suit le pantalon, c'est la bascule qui se lit). Le coup
    // est porté par [PoseRepos.talonL]/[talonR] (vie.deltas) ; op absente
    // du tout quand le pied est à plat — la carte reste alors identique
    // au moteur, octet pour octet.
    if (p.talonL > 0.0) {
        ops["chaussure-l"] = listOf(
            TransfertSvg.Tourner(-p.talonL.toFloat(), -17f, 231f),
        )
    }
    if (p.talonR > 0.0) {
        ops["chaussure-r"] = listOf(
            TransfertSvg.Tourner(p.talonR.toFloat(), 17f, 231f),
        )
    }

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
    // Rotation d'épaule : le moteur d'origine réécrivait les manches à
    // CHAQUE frame avec armL/armR — geste ou non (le contrepoids
    // −.16·weight existe aussi au repos). La rotation est donc toujours
    // posée sur la cage (0° à t=0, weight nul) ; seuls les poignets
    // restent liés au geste.
    // Coudes : l'expression de l'ancien ajoutait `foreL`/`foreR` (degrés),
    // le parasite ses micro-degrés, la scène son `foreR`. C'est le même
    // axe tourné que l'épaule, appliqué ici pour que la main suive — sans
    // cette ligne, une expression à bras levés ne bougeait que l'épaule.
    val coudeL = vivant.pose.foreL + vivant.micro.coudeG
    val coudeR = vivant.pose.foreR + vivant.micro.coudeD + vivant.scene.foreR
    ops["bras-l"] = suiviBuste + TransfertSvg.Tourner(
        (armL - 0.55).toFloat(), -22.5f, 35f,
    ) + if (coudeL != 0.0) listOf(TransfertSvg.Tourner(coudeL.toFloat(), -22.5f, 35f)) else emptyList()
    ops["bras-r"] = suiviBuste + TransfertSvg.Tourner(
        (-(armR - 0.25)).toFloat(), 22.5f, 35f,
    ) + if (coudeR != 0.0) listOf(TransfertSvg.Tourner((-coudeR).toFloat(), 22.5f, 35f)) else emptyList()
    // ------------------------------------------------------------ poignet
    // rig.js v1.1.6 drawHand : le transform DU FICHIER était réécrit à
    // CHAQUE frame — `move(arm.main) + turn(rot + wrist)` — là où le
    // fichier porte `translate(−33.1 101.7) rotate(7.1)`. Les ops du
    // moteur s'appliquent AVANT le transform du fichier (produit    // ops ∘ fichier) : elles valent donc cible ∘ fichier⁻¹ =
    // Deplacer(main) · Tourner(angle − 7.1) · Deplacer(33.1, −101.7).
    // Sans cet alignement les mains sont dessinées mais décalées
    // (~2–3 px) — mesure : le seuil dédié des mains restait au niveau
    // des mains absentes (1,27–1,66 %).
    // main/angle (angle = arm.rot + wrist, DÉJÀ wrist compris) :
    // linéarisés en poids sur les deux points mesurés sur l'ancien
    // (node poignet.mjs : t=0 w=0, t=850 w=3.6522802667300525).
    val poids = p.weight
    val mainLx = -35.04098482991892 - 0.17267784856162563 * poids
    val mainLy = 101.3919931665347 - 0.4318251345369504 * poids
    val mainRx = -34.74726001759467 + 0.5597607797423656 * poids
    val mainRy = 101.44738285047549 + 0.27405616937928273 * poids
    val angleL = 9.175016348901794 + 0.06748292436314617 * poids
    val angleR = 10.175016348901808 - 0.1715715031827728 * poids
    val poignetL = mutableListOf<TransfertSvg>(
        TransfertSvg.Deplacer(mainLx.toFloat(), mainLy.toFloat()),
        TransfertSvg.Tourner((angleL - 7.1).toFloat(), 0f, 0f),
        TransfertSvg.Deplacer(33.1f, -101.7f),
    )
    // Frôlement de la cuisse (catégorie1) : le poignet gauche tourne vers
    // le corps et la main glisse le long de la jambe — même ampleur que
    // l'ajustement de vêtement du moteur (5·ourlet). Op ajoutée seulement
    // quand la main frôle : à NEUTRE, la carte ne bouge pas d'un octet.
    if (p.mainVetement > 0.0) {
        poignetL.add(TransfertSvg.Tourner((6.0 * p.mainVetement).toFloat(), 0f, 0f))
    }
    // Catégorie2.4 — hésitation : la main gauche monte près du menton,
    // sans le couvrir (2,6 px de remontée, 4° de poignet). Op ajoutée
    // seulement quand le trait est actif.
    if (a.mainVisage > 0.0) {
        poignetL.add(TransfertSvg.Deplacer(0.6f * a.mainVisage.toFloat(), (-2.6 * a.mainVisage).toFloat()))
        poignetL.add(TransfertSvg.Tourner((-4.0 * a.mainVisage).toFloat(), 0f, 0f))
    }
    ops["poignet-l"] = poignetL
    ops["poignet-r"] = listOf(
        TransfertSvg.Deplacer(mainRx.toFloat(), mainRy.toFloat()),
        TransfertSvg.Tourner((angleR - 7.1).toFloat(), 0f, 0f),
        TransfertSvg.Deplacer(33.1f, -101.7f),
    )
    // drawHand aligne aussi la manche sur l'avant-bras :
    // resize(1/largeur, 1) + turn(avantBras − angle). À vide,
    // avantBras − angle = −wrist est CONSTANT — mesuré identique à
    // t=0 et t=850 : +0,9 (gauche) / −0,3 (droit) ;1/.68 arrondi
    // toFixed(3) = 1,471, exactement ce que la référence écrit.
    ops["manche-l"] = listOf(
        TransfertSvg.Etirer(1.471f, 1f),
        TransfertSvg.Tourner(0.9f, 0f, 0f),
    )
    ops["manche-r"] = listOf(
        TransfertSvg.Etirer(1.471f, 1f),
        TransfertSvg.Tourner(-0.3f, 0f, 0f),
    )

    // ------------------------------------------------------------ mains
    // rig.js v1.1.6 drawHand : à CHAQUE frame, `paume` passait à
    // opacity 1 + scale(largeur, 1), les `d` du pouce et des quatre
    // doigts étaient réécrits, `lignes` à .75·face et l'ombre de main
    // à .24·appui (display none sinon). Le fichier source porte paume
    // à opacity 0 et des paths doigts vides : sans cette écriture les
    // mains sont invisibles — le défaut « les mains ont disparu »
    // (mesure avant port : seuil dédié dépassé sur les cinq lectrices).
    //
    // Entrées mesurées sur l'ancien (node : poseAicha + brasAicha, plan
    // à vide, monture ou non, t=0 comme t=850) : ouvert = index =
    // prise = 0, largeur = .68, face = 0, appui = 0. Les gestes de
    // main (ouverture, prise, appui à la hanche) viendront avec les
    // cues qui les pilotent.
    // Catégorie2.1 : les paumes s'ouvrent vers l'interlocuteur quand elle
    // explique ou présente — même amplitude que le 0,32 du moteur, mais
    // seulement du côté qui mène (asymétrie naturelle, pas deux mains
    // symétriques).
    val face = 0.0 // smooth(.18, .77, ouvert) — ouvert nul (mesuré)
    val ouverturePaume = if (coteMene != 0) 0.32 * a.paumes else 0.0
    val largeur = 0.68 // .68 + .32·max(face, .78·hanche, .48·ourlet)
    val ombre = 0.0 // smooth(.94, 1, appui) — appui nul (mesuré)
    val largeurL = largeur + if (coteMene < 0) ouverturePaume else 0.0
    val largeurR = largeur + if (coteMene > 0) ouverturePaume else 0.0
    ops["paume-l"] = listOf(
        TransfertSvg.Etirer(largeurL.toFloat(), 1f),
        TransfertSvg.Opaquer(1f),
    )
    ops["paume-r"] = listOf(
        TransfertSvg.Etirer(largeurR.toFloat(), 1f),
        TransfertSvg.Opaquer(1f),
    )
    for (cote in listOf("l", "r")) {
        ops["lignes-$cote"] = listOf(TransfertSvg.Opaquer((0.75 * face).toFloat()))
        ops["ombre-main-$cote"] = listOf(TransfertSvg.Opaquer((0.24 * ombre).toFloat()))
        for (i in 0..3) {
            ops["doigt-$cote-$i"] = listOf(TransfertSvg.Tracer(dDoigt(0.0, 0.0, 0.0, i)))
        }
        ops["pouce-$cote"] = listOf(TransfertSvg.Tracer(dDoigt(0.0, 0.0, 0.0, 4)))
    }

    return ops
}

// ------------------------------------------------------------ mains (rig.js)

/** rig.js `phalanges` : [x, y, longueur, écart] — auriculaire → pouce. */
private val PHALANGES = listOf(
    doubleArrayOf(-2.9, 7.1, 5.9, -0.30),
    doubleArrayOf(-1.0, 7.8, 7.7, -0.105),
    doubleArrayOf(1.0, 7.8, 8.1, 0.09),
    doubleArrayOf(2.7, 7.0, 6.8, 0.27),
    doubleArrayOf(2.8, 3.25, 6.1, 1.12),
)

/**
 * rig.js `doigtAicha` : les quatre points de la polyligne du doigt i
 * (auriculaire → index, puis pouce), en entrées de pose
 * [ouvert, index, prise]. `interp`/`bound` de math.js.
 */
private fun doigtAicha(
    ouvert: Double,
    index: Double,
    prise: Double,
    i: Int,
): List<Pair<Double, Double>> {
    val (x, y, l, ecart) = PHALANGES[i]
    val pouce = i == 4
    val courbure = 0.08 + (0.23 + 0.052 * (3 - i)) * (1 - ouvert) + prise * (0.72 - 0.16 * i)
    val pli = if (pouce) {
        0.25 + 0.24 * (1 - ouvert) + 0.49 * prise
    } else {
        // interp(courbure, i == 3 ? .02 : 1.16, index)
        val cible = if (i == 3) 0.02 else 1.16
        courbure + (cible - courbure) * index
    }
    val axe = if (pouce) {
        ecart * (0.64 + 0.36 * ouvert) + 0.37 * prise
    } else {
        ecart * (0.45 + 0.67 * ouvert)
    }
    val pas = pli * (if (pouce) -0.57 else 0.26 - 0.64 * prise)
    val points = mutableListOf(x to y)
    for ((j, fraction) in listOf(0.46, 0.31, 0.23).withIndex()) {
        val a = axe + j * pas
        val b = pli * (0.2 + 0.66 * j)
        val r = l * fraction
        val q = r * cos(b)
        val (px, py) = points[j]
        points += (px + q * sin(a)) to (py + q * cos(a))
    }
    return points
}

/** rig.js `f` : `Number(n.toFixed(3))` dans les templates `xy`. */
private fun f3(v: Double): String {
    // Arrondi à3 décimales sans dépendre de la locale du JVM —
    // le `d` est avalé par PathParser, seules les valeurs comptent.
    val arrondi = round(v * 1000.0) / 1000.0
    return arrondi.toString()
}

/**
 * rig.js `path(id, d)` : `M p0 Q p1 mid(p1,p2) Q p2 p3` — le tracé
 * écrit à chaque frame pour le pouce (`i=4`) et les quatre doigts.
 */
private fun dDoigt(ouvert: Double, index: Double, prise: Double, i: Int): String {
    val (a, b, c, d) = doigtAicha(ouvert, index, prise, i)
    val m = ((b.first + c.first) / 2.0) to ((b.second + c.second) / 2.0)
    return "M${f3(a.first)} ${f3(a.second)}" +
        " Q${f3(b.first)} ${f3(b.second)} ${f3(m.first)} ${f3(m.second)}" +
        " Q${f3(c.first)} ${f3(c.second)} ${f3(d.first)} ${f3(d.second)}"
}

/** La pièce `lunettes` porte des enfants : le personnage a des lunettes. */
fun lunettesDuDocument(document: DocumentSvg?): Boolean {
    val noeud = document?.index?.get("lunettes") ?: return false
    return noeud is NoeudSvg.Groupe && noeud.enfants.isNotEmpty()
}
