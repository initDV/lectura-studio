package io.github.initdv.lectura

/**
 * Les couches d'expression vivante de l'ancien `character.js`, calculées
 * pour un instant — prêtes à être posées sur la pose du moteur.
 *
 * L'ancien les appliquait **toutes en même temps**, chacune avec son
 * enveloppe : c'est leur somme qui donne l'impression de vie. Une pose
 * seule, même bien faite, reste une photo.
 *
 *  - [pose] : l'expression fondue (visage, sourcils, bouche, tête, corps) ;
 *  - [impulsion] : le geste ponctuel amorti (hochement, sursaut…) ;
 *  - [scene] : le geste scénarisé (gratter, lunettes) ;
 *  - [micro] : le parasite d'épaule ou de coude ;
 *  - [reaction] : l'impulsion de ponctuation ;
 *  - [regardX]/[regardY] : le coup d'œil.
 *
 * À l'état vide, tout est exactement nul : la pose de référence du banc
 * reste intacte (c'est la garantie de non-régression, comme pour
 * [VieAutonome]).
 */
data class ExpressionVivante(
    val pose: PoseExpression = PoseExpression(),
    val impulsion: GestesParasites.Impulsion = GestesParasites.Impulsion(),
    val scene: GestesParasites.ScenePose = GestesParasites.ScenePose(),
    val micro: GestesParasites.Micro = GestesParasites.Micro(),
    val reaction: Reactions.Effet = Reactions.Effet(),
    val regardX: Double = 0.0,
    val regardY: Double = 0.0,
    /** Niveau de parole lissé (250 ms) : dose le balancement des bras. */
    val parleLisse: Double = 0.0,
    /**
     * Les canaux du visage du moteur pour l'expression posée
     * ([VisageExpression]) : c'est ce qui fait parler les deux systèmes
     * d'un même visage — mêmes 38 noms, même table.
     */
    val visage: VisageExpression? = null,
) {
    /** Vrai si rien ne s'ajoute à la pose du moteur. */
    val estVide: Boolean
        get() = pose == PoseExpression() &&
            !impulsion.actif &&
            scene == GestesParasites.ScenePose() &&
            micro == GestesParasites.Micro() &&
            reaction.estNul && regardX == 0.0 && regardY == 0.0 && visage == null

    companion object {
        /** Rien : la pose du moteur sort inchangée. */
        val VIDE = ExpressionVivante()
    }
}

/**
 * L'état vivant d'un personnage à un instant — le port de l'objet
 * `Character` de l'ancien, sans le DOM : il ne fait que produire des
 * nombres, la pose du moteur reste seule à dessiner.
 *
 * Ce qui est repris de `tick()` :
 *  - l'expression posée ([poserExpression]) et sa fusion (~0,3 s) ;
 *  - le lissage de la parole (250 ms) qui dose le balancement des bras ;
 *  - les clignements irréguliers (0,12 s, avec de temps en temps un
 *    double clignement) ;
 *  - le geste ponctuel, la scène, le parasite, la ponctuation, le regard.
 *
 * Ce qui n'est pas repris : les transformations SVG (l'ancien écrivait
 * des `transform` sur des `<g>` ; ici c'est [rigAicha] et le moteur Java
 * qui les calculent). Seules les **entrées** de ces transformations sont
 * produites ici.
 */
class PersonnageVivant(
    private val style: StyleMouvement = StyleMouvement(),
    private val reduced: Boolean = false,
    /** Réglage « mouvements » du projet (0..1,3). */
    private val gain: Double = 1.0,
    graine: Int = 0,
) {
    /** Pose courante, fondue vers la cible à chaque image. */
    var pose: PoseExpression = PoseExpression()
        private set
    private var cible: PoseExpression = PoseExpression()

    /** Expression demandée ('' = aucune), pour les gestes associés. */
    var expression: String = ""
        private set

    /** Force, mélange et poids de l'expression courante (garde du cache). */
    var force: Double = 1.0
        private set
    private var melange: String = ""
    private var poids: Double = 0.0

    /** Vrai si l'expression courante a un geste à jouer. */
    fun gesteDeLExpression(): String = Expressions.gesteDe(expression)

    /** Niveau de parole (0..1) et sa version lissée (250 ms). */
    var parle: Double = 0.0
        private set
    var parleLisse: Double = 0.0
        private set

    private var dernierMs: Long = 0L
    /**
     * Vrai tant qu'aucune image n'a été calculée. C'est un drapeau, pas
     * `dernierMs == 0` : au premier appel, t vaut souvent 0, et le test
     * restait vrai à la deuxième image — la pose sautait à chaque fois
     * au lieu de se fondre (bug trouvé par [VieVivanteTest]).
     */
    private var premiereImage = true
    private var phase = 0.0
    private var blinkFinMs = 0L
    private var prochainBlinkMs = 2000L
    private var clignements = 0

    /** Geste ponctuel en cours. */
    private var gesteType = ""
    private var gesteDebutMs = 0L

    /** Fin d'un geste de bras (bascule gauche/droite). */
    private var brasFinMs = 0L
    private var brasCote = 1

    /** Le moteur des parasites — exposé pour les tests et le diagnostic. */
    val parasites: GestesParasites.Moteur = GestesParasites.Moteur(reduced, graine)
    val regard: Reactions.Regard = Reactions.Regard(reduced, graine)

    fun setParle(v: Double) {
        parle = bound(v, 0.0, 1.0)
    }

    /** Change l'expression visée ; la pose y glisse en ~0,3 s. */
    /** N'applique que si l'expression demandée diffère de la courante. */
    fun siExpressionChange(nom: String, force: Double, melange: String, poids: Double) {
        if (nom == expression && force == this.force && melange == this.melange && poids == this.poids) return
        setExpression(nom, force, melange, poids)
    }

    fun setExpression(nom: String, force: Double = 1.0, melange: String = "", poids: Double = 0.0) {
        expression = if (nom.isEmpty()) "" else Expressions.jouable(nom)
        this.force = force
        this.melange = melange
        this.poids = poids
        cible = if (expression.isEmpty()) PoseExpression() else poseDe(expression, force, melange, poids)
    }

    /** Geste ponctuel : hoche, secoue, sursaut, coucou… (table [GestesParasites.DUREES]). */
    fun geste(tMs: Long, type: String = "bras") {
        val d = GestesParasites.DUREES[type]
        if (gesteType.isNotEmpty() && tMs - gesteDebutMs < (GestesParasites.DUREES[gesteType] ?: 0L) * 0.8) return
        if (brasFinMs != 0L && tMs < brasFinMs - 140) return
        // Un geste annule les parasites en cours (comme l'ancien).
        if (d != null) {
            gesteType = type
            gesteDebutMs = tMs
        } else {
            brasFinMs = tMs + 700
            brasCote = if (brasCote == 1) -1 else 1
        }
    }

    /** Cadence du repos (rad/s) — `phase` de l'ancien, avec le style du personnage. */
    fun phaseA(tMs: Long): Double = phase

    private fun dt(tMs: Long): Long =
        if (premiereImage) 0L else (tMs - dernierMs).coerceIn(0L, 100L)

    /**
     * Avance l'état jusqu'à [tMs] et rend les couches à poser sur la pose
     * du moteur. [reactions] vient du plan du texte, [parleCible] du
     * niveau de voix.
     */
    fun avancer(
        tMs: Long,
        parleCible: Double,
        reactions: List<Reactions.Reaction> = emptyList(),
        echelle: Double = 1.0,
        kBase: Double? = null,
    ): ExpressionVivante {
        val k = (if (reduced) 0.25 else 1.0) * (kBase ?: gain)
        setParle(parleCible)
        val dt = dt(tMs)
        // L'ancien fait `snap()` à la première image (la pose prend la
        // cible d'un coup), puis `approcher` à chaque image suivante.
        pose = if (premiereImage) {
            cible
        } else {
            approcher(pose, cible, 1 - kotlin.math.exp(-dt / 110.0), 1 - kotlin.math.exp(-dt / 190.0))
        }
        premiereImage = false
        dernierMs = tMs

        // Le rythme suit l'humeur (tempo de l'expression) sans à-coup.
        phase += (dt / 1000.0) * style.vitesse * pose.tempo
        // La source de parole est lissée sur 250 ms : sans ça, chaque
        // syllabe ferait sauter les bras d'un coup.
        parleLisse += (parle - parleLisse) * (1 - kotlin.math.exp(-dt / 250.0))

        // Clignements : 0,12 s, parfois deux d'affilée (12 % des fois).
        if (tMs > prochainBlinkMs) {
            clignements++
            blinkFinMs = tMs + 120L
            val double = GestesParasites.hasard(clignements, 7) < 0.12
            prochainBlinkMs = tMs + 120L + if (double) 170L else (2500L + (GestesParasites.hasard(clignements, 11) * 3000).toLong())
        }

        // Gestes ponctuels : fin de fenêtre.
        val gesteActif = gesteType.isNotEmpty() &&
            tMs - gesteDebutMs < (GestesParasites.DUREES[gesteType] ?: 0L)
        val brasActif = brasFinMs != 0L && tMs < brasFinMs
        val impulsion = if (gesteActif) {
            val duree = (GestesParasites.DUREES[gesteType] ?: 1L).toDouble()
            GestesParasites.impulsion(gesteType, (tMs - gesteDebutMs) / duree, k, echelle)
        } else {
            GestesParasites.Impulsion()
        }

        // Parasites et scènes : ils décident puis jouent.
        parasites.avancer(tMs, gesteActif, brasActif, parleLisse, echelle)
        val micro = parasites.micro(tMs, k)
        val scene = parasites.sceneA(tMs)
        regard.avancer(tMs, parleLisse)
        val (rx, ry) = regard.cible(tMs)
        val reaction = Reactions.effet(reactions, tMs, k)

        return ExpressionVivante(
            pose = pose,
            impulsion = impulsion,
            scene = scene,
            micro = micro,
            reaction = reaction,
            regardX = rx,
            regardY = ry,
            parleLisse = parleLisse,
            // Le visage du moteur pour l'expression courante : un seul nom,
            // deux façons de le dessiner (bureau et téléphone).
            visage = expression.takeIf { it.isNotEmpty() }?.let { VisageExpression.de(it) },
        )
    }

    /** Vrai pendant un clignement (0,12 s). */
    fun cligne(tMs: Long): Boolean = tMs < blinkFinMs
}
