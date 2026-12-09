package io.github.initdv.lectura

/**
 * Un visage tel que le moteur Java v1.1.6 le dessine (`AichaFaces` +
 * `AichaRig`) : les dix canaux de `expressions.json`, séparés en visage
 * et bouche.
 *
 * Pourquoi cette séparation : dans le moteur, les canaux 0, 8 et 9 passent
 * par la bouche (`smile` courbe les lèvres, `levres` ouvre, l'arcade donne
 * la moue) tandis que 1 à 7 vivent sur le visage (paupières, sourcils,
 * narines, joues). Un sourire se lit donc sur **les deux** — c'est ce qui
 * fait la différence entre un visage vivant et un masque.
 *
 * C'est le pont de l'unification : le même nom d'expression
 * (`expressions.js` et `expressions.json` portent les mêmes 38) donne ici
 * un [VisageExpression] que les deux rigs savent poser — le bureau par
 * [application], le téléphone par la pose du moteur. Une seule table pour
 * une seule expression, deux dessins.
 */
data class VisageExpression(
    /** Courbe des lèvres −1..1 : positif = sourire, négatif = moue. */
    val smile: Double = 0.0,
    /** Tension de l'intérieur du visage (paupière inférieure, joue). */
    val inner: Double = 0.0,
    /** Tension de l'extérieur (tempe, arcade). */
    val outer: Double = 0.0,
    /** Abaissement des paupières −1..1 (négatif = œil ouvert, positif = fermé). */
    val lid: Double = 0.0,
    /** Concentration : pli du front, narines, sourcils rapprochés. */
    val focus: Double = 0.0,
    /** Asymétrie −1..1 : le côté gauche et le côté droit ne disent pas la même chose. */
    val asym: Double = 0.0,
    /** Regard horizontal / vertical (unités du moteur, `gazeX` borné ±1,8). */
    val gazeX: Double = 0.0,
    val gazeY: Double = 0.0,
    /** Ouverture des lèvres 0..∞ (0 = bouche fermée). */
    val levres: Double = 0.0,
    /** Arcade : négatif = sourcils levés, positif = sourcils tombés. */
    val arcade: Double = 0.0,
) {
    /** Les dix valeurs, dans l'ordre des canaux de `expressions.json`. */
    fun nombres(): DoubleArray =
        doubleArrayOf(smile, inner, outer, lid, focus, asym, gazeX, gazeY, levres, arcade)

    /** Vrai si le visage ne change rien au repos (c'est le cas de `neutre`). */
    val estNeutre: Boolean
        get() = nombreNonNul() == 0

    private fun nombreNonNul(): Int = nombres().count { it != 0.0 }

    companion object {
        val NEUTRE = VisageExpression()

        /** Table de contrôle : les dix canaux de `expressions.json`. */
        fun deNombres(v: DoubleArray): VisageExpression = VisageExpression(
            smile = v.getOrElse(0) { 0.0 },
            inner = v.getOrElse(1) { 0.0 },
            outer = v.getOrElse(2) { 0.0 },
            lid = v.getOrElse(3) { 0.0 },
            focus = v.getOrElse(4) { 0.0 },
            asym = v.getOrElse(5) { 0.0 },
            gazeX = v.getOrElse(6) { 0.0 },
            gazeY = v.getOrElse(7) { 0.0 },
            levres = v.getOrElse(8) { 0.0 },
            arcade = v.getOrElse(9) { 0.0 },
        )

        /**
         * Les dix visages de `expressions.json` que le bureau porte ici,
         * valeur pour valeur (relevées du fichier des assets). Le test
         * [VisageExpressionTest] vérifie ces lignes contre le fichier : une
         * divergence de constante est signalée.
         *
         * Les autres expressions gardent leur description de `character.js`
         * ([Expressions]) : c'est elle qui donne la tête, les bras et le
         * corps, que le visage ne contient pas.
         */
        private val TABLE_VISAGES: Map<String, VisageExpression> = mapOf(
            "neutre" to NEUTRE,
            "content" to deNombres(doubleArrayOf(0.89, 0.2, 0.48, -0.13, 0.0, 0.07, 0.0, -0.12, -1.25, -1.8)),
            "surpris" to deNombres(doubleArrayOf(-0.31, -0.62, 0.11, -0.86, 0.22, 0.05, 0.0, 0.34, 2.15, -2.9)),
            "triste" to deNombres(doubleArrayOf(-0.97, 1.06, -0.85, -0.65, 0.15, -0.08, -0.27, 1.12, 0.0, 5.4)),
            "jaloux" to deNombres(doubleArrayOf(-0.32, -0.38, 0.03, -0.33, 0.68, 0.68, -1.16, 0.08, 0.0, 1.1)),
            "colere" to deNombres(doubleArrayOf(-0.88, 0.92, 0.74, 0.24, 1.0, -0.26, 0.0, 0.42, 0.35, 6.2)),
            "peur" to deNombres(doubleArrayOf(-0.58, -0.74, 0.58, -0.92, 0.34, -0.12, -0.85, 0.55, 1.65, -3.4)),
            "contemplatif" to deNombres(doubleArrayOf(0.21, 0.29, 0.1, -0.57, 0.02, 0.15, 0.47, -0.68, 0.31, -3.4)),
            "amuse" to deNombres(doubleArrayOf(0.72, 0.14, 0.31, -0.28, 0.0, 0.29, 0.0, -0.19, -0.95, -1.4)),
            "pensif" to deNombres(doubleArrayOf(0.12, 0.21, 0.08, -0.41, 0.44, -0.09, -0.38, 0.24, 0.0, 1.6)),
        )

        /** Visage de l'expression [nom] si le moteur en a un, sinon null. */
        fun de(nom: String): VisageExpression? = TABLE_VISAGES[nom]

        /** Noms couverts sur le bureau, pour le test de recoupement. */
        val noms: Set<String> get() = TABLE_VISAGES.keys
    }
}

/**
 * Les traits faciaux du bureau, écrits à partir d'un [VisageExpression] —
 * la traduction qui manquait pour que les deux systèmes parlent d'un même
 * visage.
 *
 * Chaque ligne reprend la formule du moteur (`AichaRig.draw` pour les
 * paupières et les sourcils, `AichaGeometry.Face` pour le regard) avec les
 * mêmes coefficients, appliqués aux champs de [PoseRepos].
 */
internal fun PoseRepos.appliquerVisage(v: VisageExpression?): PoseRepos {
    if (v == null || v.estNeutre) return this
    // Paupières : le moteur ajoute 2·lids au relèvement du sourcil et
    // 1,05·smile à son abaissement (AichaRig, `raise`/`lower`). Le bureau
    // n'a qu'une amplitude de fermeture : on la dose des deux.
    val fermeture = (0.45 * v.lid + 0.35 * maxOf(0.0, v.smile)).coerceIn(-0.3, 0.85)
    // Sourcils : `out`/`in` du moteur donnent 1,5 px de course utile, et
    // l'arcade (canal 9) pèse 0,4 px par unité.
    val haut = 0.55 * v.outer - 0.35 * v.inner - 0.12 * v.arcade
    // Asymétrie : un côté monte, l'autre descend (le sourire en coin, le
    // sourcil haussé de « sceptique »).
    val asym = 0.6 * v.asym
    return copy(
        sourcilsHaut = sourcilsHaut + haut,
        sourcilsGauche = (sourcilsGauche + asym).coerceIn(-3.0, 3.0),
        sourcilsDroit = (sourcilsDroit - asym).coerceIn(-3.0, 3.0),
        paupieres = (paupieres * (1.0 - fermeture.coerceAtLeast(0.0))).coerceIn(0.15, 1.0),
        sourire = (sourire + 0.85 * v.smile).coerceIn(-1.0, 1.0),
        gazeX = (gazeX + v.gazeX).coerceIn(-1.8, 1.8),
        gazeY = gazeY + v.gazeY,
        levres = (levres + 0.2 * v.levres).coerceIn(0.0, 1.0),
    )
}
