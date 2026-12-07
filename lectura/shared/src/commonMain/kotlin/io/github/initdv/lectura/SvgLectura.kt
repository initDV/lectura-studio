package io.github.initdv.lectura

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser

/**
 * Interprétateur SVG pour les dessins du catalogue `characters/`.
 *
 * Port fidèle de l'interprète de l'ancien Lectura (`Svg.java`, Canvas
 * Android) vers Compose : un même fichier donne le même dessin sur
 * Android, Linux et Windows. Aucune bibliothèque externe — le fichier est
 * lu ici, analysé une seule fois, et le résultat reste en mémoire
 * ([MemoireSvg]).
 *
 * Règles, dans l'ordre :
 *  - strict : toute balise ou attribut hors du périmètre documenté est
 *    signalé dans [DocumentSvg.avertissements] — jamais ignoré en silence ;
 *  - le test du catalogue échoue si la liste n'est pas vide ;
 *  - `display="none"` : l'élément est compté mais jamais dessiné (règle
 *    SVG, pas un oubli) ;
 *  - `title` et `desc` : lus puis écartés volontairement (accessibilité) ;
 *  - trait et remplissage héritent des groupes, comme le veut la
 *    spécification ;
 *  - les transformations sont réappliquées à la descente : aucun chemin
 *    n'est réécrit, chaque forme reste dans le repère de son groupe.
 *
 * Périmètre réel des huit fichiers du catalogue (mesuré le 6 décembre) :
 * balises `svg g defs title desc rect circle ellipse line path use
 * clipPath` et leurs attributs. Toute extension au-delà doit être ajoutée
 * ici explicitement.
 */

// ------------------------------------------------------------ document

/** Un document analysé une fois, prêt à être dessiné autant de fois qu'il faut. */
class DocumentSvg(
    /** viewBox du fichier : x, y, largeur, hauteur. */
    val viewBoxX: Float,
    val viewBoxY: Float,
    val viewBoxLargeur: Float,
    val viewBoxHauteur: Float,
    /** Dessin racine (contenu de <svg>, hors defs). */
    val racine: NoeudSvg,
    /** Rien n'a été ignoré en silence : toute zone d'ombre est ici. */
    val avertissements: List<String>,
    /** Balises rencontrées, par nom — sert au test de couverture. */
    val compteurs: Map<String, Int>,
    /** Tous les `id` du fichier, dans l'ordre, pour le test d'unicité. */
    val ids: List<String>,
    /** id → nœud du flux de dessin : le rig d'animation s'accroche par `id`. */
    val index: Map<String, NoeudSvg>,
) {
    /** Rapport largeur / hauteur du viewBox — cadrage du dessin. */
    val rapport: Float = viewBoxLargeur / viewBoxHauteur
}

/** Nœud du dessin, résolu (transforms internes conservées). */
sealed class NoeudSvg {
    /** `id` du fichier s'il y en a un — l'animation s'y accroche. */
    abstract val id: String?

    /**
     * Un groupe : transformations réappliquées à la descente, opacité
     * propre, clip éventuel (en coordonnées locales du groupe — repère
     * du porteur pour `clip-path`, comme le veut la spécification).
     */
    class Groupe(
        val transform: List<TransfertSvg>,
        val opacite: Float,
        val clip: Path?,
        val enfants: List<NoeudSvg>,
        override val id: String? = null,
    ) : NoeudSvg()

    /** Une forme : tracé construit, pinceau complet. */
    class Forme(
        val path: Path,
        val pinceau: PinceauSvg,
        override val id: String? = null,
    ) : NoeudSvg()
}

/** Une opération de transformation SVG, telle que lue. */
sealed class TransfertSvg {
    data class Deplacer(val x: Float, val y: Float) : TransfertSvg()
    data class Etirer(val x: Float, val y: Float) : TransfertSvg()
    data class Tourner(val degres: Float, val pivotX: Float, val pivotY: Float) : TransfertSvg()

    /**
     * Matrice affine SVG `matrix(a b c d e f)` — x' = a·x + c·y + e,
     * y' = b·x + d·y + f. Sert aux transforms du fichier (cisaillements
     * compris) et à la cage du sweat, exactement comme `AichaRig`
     * (Android) et `rig.js` (web) la construisent.
     */
    data class Matrice(
        val a: Float,
        val b: Float,
        val c: Float,
        val d: Float,
        val e: Float,
        val f: Float,
    ) : TransfertSvg()

    /**
     * Pas une transformation : masque le nœud. Sert à la bouche animée —
     * les lèvres du repos du fichier ne doivent pas se superposer à la
     * bouche redessinée quand elle parle.
     */
    data object Cacher : TransfertSvg()

    /**
     * Pas une transformation : remplace le tracé d'une forme (le `d`).
     * Les doigts et les lèvres du catalogue sont des paths vides dans
     * le fichier — c'est le rig qui écrit leur géométrie, à chaque
     * frame, comme `rig.js` le faisait avec `path(id, d)`.
     */
    data class Tracer(val d: String) : TransfertSvg()

    /**
     * Pas une transformation : opacité forcée du nœud. Le fichier porte
     * `opacity="0"` (paumes) ou `0.75` (lignes) ; le rig décide de la
     * valeur du moment, comme `set(id, { opacity })` de l'ancien.
     * `0` dessine rien (équivalent `display:none` de l'ancien).
     */
    data class Opaquer(val valeur: Float) : TransfertSvg()
}

/** Le pinceau complet d'une forme, héritage SVG compris. */
class PinceauSvg(
    /** Null = `fill="none"`. */
    val remplissage: Color?,
    /** Null = `stroke="none"`. */
    val trait: Color?,
    val epaisseur: Float,
    val extremite: StrokeCap,
    val jonction: StrokeJoin,
    val pointille: FloatArray?,
    val pointillePhase: Float,
    /** Opacité locale de la forme (attribut `opacity`). */
    val opacite: Float,
    /** Multiplicateur de remplissage (`fill-opacity`). */
    val opaciteRemplissage: Float,
)

// ------------------------------------------------------------ analyse

/**
 * Analyse un SVG une seule fois. [MemoireSvg] garde le résultat : le
 * fichier n'est jamais relu ni reconverti.
 */
fun analyserDocumentSvg(source: String): DocumentSvg {
    val avertissements = mutableListOf<String>()
    val compteurs = mutableMapOf<String, Int>()
    val ids = mutableListOf<String>()

    val racineXml = LecteurXml(source, avertissements).elementRacine()
    if (racineXml.nom != "svg") {
        throw SvgInvalide("la racine est <${racineXml.nom}>, pas <svg>")
    }

    fun noter(nom: String) {
        compteurs[nom] = (compteurs[nom] ?: 0) + 1
    }

    fun noterAttributs(el: ElementXml) {
        for (nom in el.attributs.keys) {
            if (nom !in ATTRIBUTS_CONNUS) {
                avertissements += "<${el.nom}> : attribut inconnu \"$nom\""
            }
        }
    }

    fun collecterIds(el: ElementXml) {
        el.attribut("id")?.let { ids += it }
        el.enfants.forEach { collecterIds(it) }
    }
    collecterIds(racineXml)

    val viewBox = racineXml.attribut("viewBox") ?: throw SvgInvalide("viewBox absent")
    val parties = viewBox.split(Regex("""[\s,]+""")).filter { it.isNotEmpty() }
    if (parties.size != 4) throw SvgInvalide("viewBox illisible : \"$viewBox\"")
    val vx = parties[0].toFloatSvg("viewBox")
    val vy = parties[1].toFloatSvg("viewBox")
    val vw = parties[2].toFloatSvg("viewBox")
    val vh = parties[3].toFloatSvg("viewBox")
    if (vw <= 0f || vh <= 0f) throw SvgInvalide("viewBox de taille nulle")

    // La racine : balise et attributs comptés comme partout ailleurs.
    noter("svg")
    noterAttributs(racineXml)

    // Les <defs> ne se dessinent pas : ils nourrissent les références.
    val defs = mutableMapOf<String, ElementXml>()
    fun collecterDefs(el: ElementXml) {
        if (el.nom == "defs") {
            noter("defs")
            noterAttributs(el)
            for (enfant in el.enfants) {
                // La balise defs est notée ci-dessus ; ses enfants sont
                // notés ici parce que le parcours du dessin les saute.
                noter(enfant.nom)
                noterAttributs(enfant)
                val id = enfant.attribut("id")
                if (id == null) {
                    avertissements += "<defs> : enfant <${enfant.nom}> sans id, inutilisable"
                } else if (defs.putIfAbsent(id, enfant) != null) {
                    avertissements += "id dupliqué dans les defs : \"$id\""
                }
                // Sous-elements d'un defs (clipPath…) : notés aussi.
                fun noterSous(e: ElementXml) {
                    e.enfants.forEach {
                        noter(it.nom)
                        noterAttributs(it)
                        noterSous(it)
                    }
                }
                noterSous(enfant)
            }
        }
        el.enfants.forEach { collecterDefs(it) }
    }
    collecterDefs(racineXml)

    val index = mutableMapOf<String, NoeudSvg>()
    val ctx = ContexteAnalyse(
        defs = defs,
        avertissements = avertissements,
        compteurs = compteurs,
        pileUse = listOf(),
        dansClone = false,
        index = index,
    )
    val enfants = construire(racineXml.enfants, ctx, StyleHeredite.DEFAUT)

    // unicité stricte des id
    val vus = mutableSetOf<String>()
    for (id in ids) {
        if (!vus.add(id)) avertissements += "id dupliqué : \"$id\""
    }

    return DocumentSvg(
        viewBoxX = vx,
        viewBoxY = vy,
        viewBoxLargeur = vw,
        viewBoxHauteur = vh,
        racine = NoeudSvg.Groupe(emptyList(), 1f, null, enfants),
        avertissements = avertissements,
        compteurs = compteurs.toMap(),
        ids = ids,
        index = index,
    )
}

/** Mémoire unique par fichier : on analyse une fois, on redessine à volonté. */
object MemoireSvg {
    private val documents = mutableMapOf<String, DocumentSvg>()

    /**
     * Le document du fichier [id]. La source n'est analysée qu'à la
     * première demande ; les suivantes renvoient l'objet construit.
     */
    fun document(id: String, source: String): DocumentSvg =
        documents.getOrPut(id) { analyserDocumentSvg(source) }

    /** Documents déjà analysés — visible pour les tests. */
    val taille: Int get() = documents.size
}

class SvgInvalide(message: String) : Exception(message)

// ------------------------------------------------------------ structure interne

private data class ContexteAnalyse(
    val defs: Map<String, ElementXml>,
    val avertissements: MutableList<String>,
    val compteurs: MutableMap<String, Int>,
    /** pile des <use> en cours : arrêt d'un cycle de référence. */
    val pileUse: List<String>,
    /** vrai pendant le clonage d'un <use> : les clones ne se comptent pas. */
    val dansClone: Boolean,
    /** id → nœud, rempli hors clonage (une entrée par id du flux de dessin). */
    val index: MutableMap<String, NoeudSvg>,
)

/** Héritage SVG : ces propriétés descendent des groupes vers les formes. */
private class StyleHeredite(
    val remplissage: Color? = Color.Black,
    val trait: Color? = null,
    val epaisseur: Float = 1f,
    val extremite: StrokeCap = StrokeCap.Butt,
    val jonction: StrokeJoin = StrokeJoin.Miter,
    val pointille: FloatArray? = null,
    val pointillePhase: Float = 0f,
    val opaciteRemplissage: Float = 1f,
) {
    companion object {
        val DEFAUT = StyleHeredite()
    }
}

// ------------------------------------------------------------ construction

private fun construire(
    elements: List<ElementXml>,
    ctx: ContexteAnalyse,
    style: StyleHeredite,
): List<NoeudSvg> {
    val sortie = mutableListOf<NoeudSvg>()
    for (el in elements) {
        // Comptage : sauf pendant un clonage <use>, où la balise d'origine
        // a déjà été comptée une fois.
        fun noter() {
            if (!ctx.dansClone) {
                ctx.compteurs[el.nom] = (ctx.compteurs[el.nom] ?: 0) + 1
                for (nom in el.attributs.keys) {
                    if (nom !in ATTRIBUTS_CONNUS) {
                        ctx.avertissements += "<${el.nom}> : attribut inconnu \"$nom\""
                    }
                }
            }
        }

        when (el.nom) {
            "title", "desc" -> {
                // Accessibilité, pas un dessin : lus puis écartés — volontaire.
                noter()
            }

            "defs" -> {
                // Déjà compté et réservé par la collecte : jamais dessiné.
            }

            "svg" -> {
                ctx.avertissements += "<svg> imbriqué non traité"
                noter()
            }

            "g" -> {
                noter()
                if (el.estMasque()) {
                    // display="none" : tout le sous-arbre est lu et compté
                    // (les balises sont dans le fichier), jamais dessiné.
                    el.enfants.forEach { noterArbre(it, ctx) }
                    continue
                }
                val transform = lireTransform(el, ctx)
                val opacite = lireOpacite(el, ctx)
                val clip = lireClip(el, ctx)
                val styleEnfant = styleAvec(el, style, ctx)
                val enfants = construire(el.enfants, ctx.copy(), styleEnfant)
                val groupe = NoeudSvg.Groupe(transform, opacite, clip, enfants, el.attribut("id"))
                if (!ctx.dansClone) el.attribut("id")?.let { ctx.index[it] = groupe }
                sortie += groupe
            }

            "use" -> {
                noter()
                if (el.estMasque()) {
                    el.enfants.forEach { noterArbre(it, ctx) }
                    continue
                }
                val ref = (el.attribut("href") ?: el.attribut("xlink:href"))?.removePrefix("#")
                if (ref == null) {
                    ctx.avertissements += "<use> sans href"
                    continue
                }
                if (ref in ctx.pileUse) {
                    ctx.avertissements += "<use> : cycle de référence vers \"$ref\""
                    continue
                }
                val cible = ctx.defs[ref]
                if (cible == null) {
                    ctx.avertissements += "<use> : référence introuvable \"$ref\""
                    continue
                }
                val sousCtx = ctx.copy(pileUse = ctx.pileUse + ref, dansClone = true)
                val transformUse = lireTransform(el, sousCtx)
                val opaciteUse = lireOpacite(el, sousCtx)
                val clipUse = lireClip(el, sousCtx)
                val enfants = construire(listOf(cible), sousCtx, style)
                val groupe = NoeudSvg.Groupe(transformUse, opaciteUse, clipUse, enfants, el.attribut("id"))
                if (!ctx.dansClone) el.attribut("id")?.let { ctx.index[it] = groupe }
                sortie += groupe
            }

            "clipPath" -> {
                // Hors defs : hors périmètre des fichiers du catalogue.
                if (!ctx.dansClone) {
                    ctx.avertissements += "<clipPath> hors <defs> non traité"
                }
                noter()
            }

            "rect", "circle", "ellipse", "line", "path" -> {
                noter()
                if (el.estMasque()) continue // compté, jamais dessiné
                sortie += construireForme(el, style, ctx) ?: continue
            }

            else -> {
                ctx.avertissements += "balise inconnue \"<${el.nom}>\" (non dessinée)"
                noter()
            }
        }
    }
    return sortie
}

/** Compte tout un sous-arbre (balises et attributs) sans le dessiner. */
private fun noterArbre(el: ElementXml, ctx: ContexteAnalyse) {
    if (ctx.dansClone) return
    ctx.compteurs[el.nom] = (ctx.compteurs[el.nom] ?: 0) + 1
    for (nom in el.attributs.keys) {
        if (nom !in ATTRIBUTS_CONNUS) {
            ctx.avertissements += "<${el.nom}> : attribut inconnu \"$nom\""
        }
    }
    el.enfants.forEach { noterArbre(it, ctx) }
}

private fun styleAvec(el: ElementXml, parent: StyleHeredite, ctx: ContexteAnalyse): StyleHeredite {
    var remplissage = parent.remplissage
    var trait = parent.trait
    var epaisseur = parent.epaisseur
    var extremite = parent.extremite
    var jonction = parent.jonction
    var pointille = parent.pointille
    var pointillePhase = parent.pointillePhase
    var opaciteRemplissage = parent.opaciteRemplissage

    el.attribut("fill")?.let { remplissage = couleurSvg(it, "fill", ctx) }
    el.attribut("stroke")?.let { trait = couleurSvg(it, "stroke", ctx) }
    el.attribut("stroke-width")?.let { epaisseur = it.toFloatSvg("stroke-width") }
    el.attribut("stroke-linecap")?.let {
        extremite = when (it) {
            "butt" -> StrokeCap.Butt
            "round" -> StrokeCap.Round
            "square" -> StrokeCap.Square
            else -> {
                ctx.avertissements += "stroke-linecap inconnu \"$it\""
                extremite
            }
        }
    }
    el.attribut("stroke-linejoin")?.let {
        jonction = when (it) {
            "miter" -> StrokeJoin.Miter
            "round" -> StrokeJoin.Round
            "bevel" -> StrokeJoin.Bevel
            else -> {
                ctx.avertissements += "stroke-linejoin inconnu \"$it\""
                jonction
            }
        }
    }
    el.attribut("stroke-dasharray")?.let {
        pointille = if (it == "none") {
            null
        } else {
            lireNombres(it, "stroke-dasharray", ctx)?.takeIf { n -> n.isNotEmpty() }
        }
    }
    el.attribut("stroke-dashoffset")?.let { pointillePhase = it.toFloatSvg("stroke-dashoffset") }
    el.attribut("fill-opacity")?.let { opaciteRemplissage = it.toFloatSvg("fill-opacity") }
    el.attribut("fill-rule")?.let {
        // Hors périmètre : nos huit fichiers n'en contiennent pas.
        ctx.avertissements += "fill-rule hors périmètre (valeur \"$it\", rendu en nonzero)"
    }

    return StyleHeredite(
        remplissage, trait, epaisseur, extremite, jonction,
        pointille, pointillePhase, opaciteRemplissage,
    )
}

private fun construireForme(el: ElementXml, style: StyleHeredite, ctx: ContexteAnalyse): NoeudSvg.Forme? {
    val local = styleAvec(el, style, ctx)
    val opacite = lireOpacite(el, ctx)
    val pinceau = PinceauSvg(
        remplissage = local.remplissage,
        trait = local.trait,
        epaisseur = local.epaisseur,
        extremite = local.extremite,
        jonction = local.jonction,
        pointille = local.pointille,
        pointillePhase = local.pointillePhase,
        opacite = opacite,
        opaciteRemplissage = local.opaciteRemplissage,
    )

    val path = Path()
    when (el.nom) {
        "rect" -> {
            val x = el.attribut("x")?.toFloatSvg("x") ?: 0f
            val y = el.attribut("y")?.toFloatSvg("y") ?: 0f
            val w = (el.attribut("width") ?: throw SvgInvalide("rect sans width")).toFloatSvg("width")
            val h = (el.attribut("height") ?: throw SvgInvalide("rect sans height")).toFloatSvg("height")
            val rx = el.attribut("rx")?.toFloatSvg("rx")
            val ry = el.attribut("ry")?.toFloatSvg("ry")
            if (rx == null && ry == null) {
                path.addRect(Rect(x, y, x + w, y + h))
            } else {
                val arrondiX = rx ?: ry ?: 0f
                val arrondiY = ry ?: rx ?: 0f
                path.addRoundRect(RoundRect(x, y, x + w, y + h, CornerRadius(arrondiX, arrondiY)))
            }
        }

        "circle" -> {
            val cx = (el.attribut("cx") ?: throw SvgInvalide("circle sans cx")).toFloatSvg("cx")
            val cy = (el.attribut("cy") ?: throw SvgInvalide("circle sans cy")).toFloatSvg("cy")
            val r = (el.attribut("r") ?: throw SvgInvalide("circle sans r")).toFloatSvg("r")
            path.addOval(Rect(cx - r, cy - r, cx + r, cy + r))
        }

        "ellipse" -> {
            val cx = (el.attribut("cx") ?: throw SvgInvalide("ellipse sans cx")).toFloatSvg("cx")
            val cy = (el.attribut("cy") ?: throw SvgInvalide("ellipse sans cy")).toFloatSvg("cy")
            val rx = (el.attribut("rx") ?: throw SvgInvalide("ellipse sans rx")).toFloatSvg("rx")
            val ry = (el.attribut("ry") ?: throw SvgInvalide("ellipse sans ry")).toFloatSvg("ry")
            path.addOval(Rect(cx - rx, cy - ry, cx + rx, cy + ry))
        }

        "line" -> {
            val x1 = (el.attribut("x1") ?: throw SvgInvalide("line sans x1")).toFloatSvg("x1")
            val y1 = (el.attribut("y1") ?: throw SvgInvalide("line sans y1")).toFloatSvg("y1")
            val x2 = (el.attribut("x2") ?: throw SvgInvalide("line sans x2")).toFloatSvg("x2")
            val y2 = (el.attribut("y2") ?: throw SvgInvalide("line sans y2")).toFloatSvg("y2")
            path.moveTo(x1, y1)
            path.lineTo(x2, y2)
        }

        "path" -> {
            // Sans d : pièce vide. C'est un état réel du catalogue — les
            // lèvres, doigts et cavité des cinq lectrices sont des paths
            // vides dans le SVG, remplis par le moteur d'animation. Le
            // dessin actuel les ignore, comme l'ancien Lectura au repos.
            val d = el.attribut("d")
            if (!d.isNullOrBlank()) {
                try {
                    path.addPath(pathSvg(d), Offset.Zero)
                } catch (e: Exception) {
                    ctx.avertissements += "path illisible (${e.message})"
                }
            }
        }
    }
    val forme = NoeudSvg.Forme(path, pinceau, el.attribut("id"))
    if (!ctx.dansClone) el.attribut("id")?.let { ctx.index[it] = forme }
    return forme
}

// ------------------------------------------------------------ lectures d'attributs

private fun lireTransform(el: ElementXml, ctx: ContexteAnalyse): List<TransfertSvg> {
    val brut = el.attribut("transform") ?: return emptyList()
    if (brut.isBlank()) return emptyList() // présent mais vide : aucun effet (4 cas réels)
    val ops = mutableListOf<TransfertSvg>()
    val regex = Regex("""([A-Za-z]+)\s*\(([^)]*)\)""")
    var fin = 0
    for (m in regex.findAll(brut)) {
        fin = m.range.last + 1
        val nom = m.groupValues[1]
        val args = m.groupValues[2]
            .split(Regex("""[\s,]+""")).filter { it.isNotEmpty() }
            .map { it.toFloatSvg("transform") }
        when (nom) {
            "translate" -> when (args.size) {
                1 -> ops += TransfertSvg.Deplacer(args[0], 0f)
                2 -> ops += TransfertSvg.Deplacer(args[0], args[1])
                else -> ctx.avertissements += "translate : nombre d'arguments invalide"
            }

            "scale" -> when (args.size) {
                1 -> ops += TransfertSvg.Etirer(args[0], args[0])
                2 -> ops += TransfertSvg.Etirer(args[0], args[1])
                else -> ctx.avertissements += "scale : nombre d'arguments invalide"
            }

            "rotate" -> when (args.size) {
                1 -> ops += TransfertSvg.Tourner(args[0], 0f, 0f)
                3 -> ops += TransfertSvg.Tourner(args[0], args[1], args[2])
                else -> ctx.avertissements += "rotate : nombre d'arguments invalide"
            }

            "matrix" -> when (args.size) {
                6 -> ops += TransfertSvg.Matrice(
                    args[0], args[1], args[2], args[3], args[4], args[5],
                )
                else -> ctx.avertissements += "matrix : nombre d'arguments invalide"
            }

            else -> ctx.avertissements += "transformation \"$nom\" inconnue (non appliquée)"
        }
    }
    if (fin != brut.length && brut.substring(fin).isNotBlank()) {
        ctx.avertissements += "transformation mal formée : \"$brut\""
    }
    return ops
}

private fun lireOpacite(el: ElementXml, ctx: ContexteAnalyse): Float {
    val brut = el.attribut("opacity") ?: return 1f
    val v = brut.toFloatSvg("opacity")
    if (v < 0f || v > 1f) ctx.avertissements += "opacity hors de 0..1 : \"$brut\""
    return v.coerceIn(0f, 1f)
}

private fun lireClip(el: ElementXml, ctx: ContexteAnalyse): Path? {
    val brut = el.attribut("clip-path") ?: return null
    val ref = Regex("""url\(\s*#([\w-]+)\s*\)""").find(brut)?.groupValues?.get(1)
    if (ref == null) {
        ctx.avertissements += "clip-path non lisible : \"$brut\""
        return null
    }
    val cible = ctx.defs[ref]
    if (cible == null) {
        ctx.avertissements += "clip-path : référence introuvable \"$ref\""
        return null
    }
    if (cible.nom != "clipPath") {
        ctx.avertissements += "clip-path : \"$ref\" n'est pas un <clipPath>"
        return null
    }
    // Le clip est construit dans son propre repère (transform internes
    // seules) ; le repère du groupe porteur s'applique au dessin.
    val path = Path()
    for (enfant in cible.enfants) {
        when (enfant.nom) {
            "path" -> {
                val d = enfant.attribut("d") ?: continue
                try {
                    val morceau = PathParser().parsePathString(d).toPath()
                    path.addPath(morceau, Offset.Zero)
                } catch (e: Exception) {
                    ctx.avertissements += "clipPath : path illisible (${e.message})"
                }
            }

            "rect", "circle", "ellipse" -> {
                val forme = construireForme(enfant, StyleHeredite.DEFAUT, ctx)
                if (forme != null) path.addPath(forme.path, Offset.Zero)
            }

            else -> ctx.avertissements += "clipPath : élément <${enfant.nom}> non traité"
        }
        // Périmètre : aucun clipPath du catalogue n'a de transformation
        // interne. Si un jour il en a une, elle doit être supportée ici —
        // jamais perdue en silence.
        if (enfant.attribut("transform")?.isNotBlank() == true) {
            ctx.avertissements += "clipPath : transformation interne non appliquée " +
                "(hors périmètre du catalogue)"
        }
    }
    return path
}

// ------------------------------------------------------------ couleurs et nombres

private fun couleurSvg(valeur: String, nom: String, ctx: ContexteAnalyse): Color? {
    val v = valeur.trim()
    if (v == "none") return null
    if (v == "transparent") return Color.Transparent
    if (v.startsWith("#")) {
        val hex = v.substring(1)
        return try {
            when (hex.length) {
                3 -> Color(
                    red = "${hex[0]}${hex[0]}".toInt(16) / 255f,
                    green = "${hex[1]}${hex[1]}".toInt(16) / 255f,
                    blue = "${hex[2]}${hex[2]}".toInt(16) / 255f,
                )

                6 -> Color(
                    red = hex.substring(0, 2).toInt(16) / 255f,
                    green = hex.substring(2, 4).toInt(16) / 255f,
                    blue = hex.substring(4, 6).toInt(16) / 255f,
                )

                8 -> Color(
                    red = hex.substring(0, 2).toInt(16) / 255f,
                    green = hex.substring(2, 4).toInt(16) / 255f,
                    blue = hex.substring(4, 6).toInt(16) / 255f,
                    alpha = hex.substring(6, 8).toInt(16) / 255f,
                )

                else -> {
                    ctx.avertissements += "$nom : couleur \"$v\" illisible"
                    null
                }
            }
        } catch (e: NumberFormatException) {
            ctx.avertissements += "$nom : couleur \"$v\" illisible"
            null
        }
    }
    ctx.avertissements += "$nom : couleur \"$v\" hors périmètre (hex ou none)"
    return null
}

private fun lireNombres(valeur: String, nom: String, ctx: ContexteAnalyse): FloatArray? {
    val morceaux = valeur.split(Regex("""[\s,]+""")).filter { it.isNotEmpty() }
    return try {
        morceaux.map { it.toFloatSvg(nom) }.toFloatArray()
    } catch (e: SvgInvalide) {
        ctx.avertissements += "$nom : ${e.message}"
        null
    }
}

private fun String.toFloatSvg(nom: String): Float = toFloatOrNull()
    ?: throw SvgInvalide("$nom : nombre illisible \"$this\"")

// ------------------------------------------------------------ dessin

/**
 * Dessine le document dans le Canvas courant : le viewBox est mis à
 * l'échelle pour tenir, centré (`xMidYMid meet`, défaut SVG).
 *
 * [overrides] : id → opérations appliquées AVANT la pose du nœud — c'est le
 * moteur d'animation : chaque frame produit sa carte, le dessin l'applique.
 */
fun DrawScope.dessiner(
    document: DocumentSvg,
    overrides: Map<String, List<TransfertSvg>>? = null,
) {
    val e = minOf(
        size.width / document.viewBoxLargeur,
        size.height / document.viewBoxHauteur,
    )
    val dx = (size.width - document.viewBoxLargeur * e) / 2f - document.viewBoxX * e
    val dy = (size.height - document.viewBoxHauteur * e) / 2f - document.viewBoxY * e
    withTransform({
        translate(left = dx, top = dy)
        scale(e, e, pivot = Offset.Zero)
    }) {
        dessinerNoeud(document.racine, overrides)
    }
}

/**
 * Matrice SVG `matrix(a b c d e f)` en matrice Compose (16 floats,
 * rangée ×4 + colonne — convention de `Matrix.map`) :
 * x' = a·x + c·y + e, y' = b·x + d·y + f.
 */
internal fun matriceSvg(op: TransfertSvg.Matrice): Matrix = Matrix(
    floatArrayOf(
        op.a, op.b,0f,0f,
        op.c, op.d,0f,0f,
        0f,0f,1f,0f,
        op.e, op.f,0f,1f,
    ),
)

/** Construit un [Path] depuis un attribut `d` SVG (M/Q/C/… du catalogue). */
private fun pathSvg(d: String): Path = PathParser().parsePathString(d).toPath()

private fun DrawScope.dessinerNoeud(
    noeud: NoeudSvg,
    overrides: Map<String, List<TransfertSvg>>?,
) {
    val ops = overrides?.let { o -> noeud.id?.let { id -> o[id] } }
    if (ops != null && ops.contains(TransfertSvg.Cacher)) {
        return // masqué par l'override : jamais dessiné cette frame.
    }
    // Opacité forcée par le rig : remplace celle du fichier (paume à 0
    // doit devenir 1). Égale à 0 → rien dessiner, comme l'ancien.
    val opacite = ops?.filterIsInstance<TransfertSvg.Opaquer>()?.lastOrNull()?.valeur
    if (opacite != null && opacite <= 0f) return
    // Tracé réécrit par le rig (doigts, lèvres) : le `d` du fichier est
    // vide, le moteur fournit le sien.
    val tracer = ops?.filterIsInstance<TransfertSvg.Tracer>()?.lastOrNull()

    val dessinerCorps = {
        if (tracer != null && noeud is NoeudSvg.Forme) {
            dessinerForme(NoeudSvg.Forme(pathSvg(tracer.d), noeud.pinceau, noeud.id), opacite)
        } else {
            dessinerNoeudCorps(noeud, overrides, opacite)
        }
    }

    if (ops != null && ops.isNotEmpty()) {
        // Delta d'animation : appliqué dans le repère du parent, avant la
        // pose propre du nœud — la pièce bouge depuis sa place de base.
        withTransform({
            for (op in ops) {
                when (op) {
                    is TransfertSvg.Deplacer -> translate(op.x, op.y)
                    is TransfertSvg.Etirer -> scale(op.x, op.y, pivot = Offset.Zero)
                    is TransfertSvg.Tourner -> rotate(op.degres, Offset(op.pivotX, op.pivotY))
                    is TransfertSvg.Matrice -> transform(matriceSvg(op))
                    is TransfertSvg.Cacher -> Unit // filtré ci-dessus
                    is TransfertSvg.Tracer -> Unit // pas une transformation
                    is TransfertSvg.Opaquer -> Unit // traitée en opacité
                }
            }
        }) {
            dessinerCorps()
        }
    } else {
        dessinerCorps()
    }
}

private fun DrawScope.dessinerNoeudCorps(
    noeud: NoeudSvg,
    overrides: Map<String, List<TransfertSvg>>?,
    opaciteForcee: Float? = null,
) {
    when (noeud) {
        is NoeudSvg.Forme -> dessinerForme(noeud, opaciteForcee)

        is NoeudSvg.Groupe -> {
            val opacite = opaciteForcee ?: noeud.opacite
            val sansRegle = noeud.transform.isEmpty() &&
                noeud.clip == null &&
                opacite >= 1f
            if (sansRegle) {
                noeud.enfants.forEach { dessinerNoeud(it, overrides) }
                return
            }

            val dessinerEnfants = {
                val corps = {
                    if (noeud.clip != null) {
                        clipPath(noeud.clip) {
                            noeud.enfants.forEach { dessinerNoeud(it, overrides) }
                        }
                    } else {
                        noeud.enfants.forEach { dessinerNoeud(it, overrides) }
                    }
                }
                if (opacite < 1f) {
                    // Isolation du groupe : sans elle, deux formes
                    // superposées du groupe se verraient doublement.
                    val pinceau = Paint().apply { alpha = opacite }
                    drawContext.canvas.saveLayer(
                        Rect(0f, 0f, size.width, size.height),
                        pinceau,
                    )
                    try {
                        corps()
                    } finally {
                        drawContext.canvas.restore()
                    }
                } else {
                    corps()
                }
            }

            if (noeud.transform.isEmpty()) {
                dessinerEnfants()
            } else {
                withTransform({
                    for (op in noeud.transform) {
                        when (op) {
                            is TransfertSvg.Deplacer -> translate(op.x, op.y)
                            is TransfertSvg.Etirer -> scale(op.x, op.y, pivot = Offset.Zero)
                            is TransfertSvg.Tourner -> rotate(op.degres, Offset(op.pivotX, op.pivotY))
                            is TransfertSvg.Matrice -> transform(matriceSvg(op))
                            is TransfertSvg.Cacher -> Unit // hors des transforms du fichier
                            is TransfertSvg.Tracer -> Unit // n'existe que dans les overrides
                            is TransfertSvg.Opaquer -> Unit // idem — opacité, pas transform
                        }
                    }
                }) {
                    dessinerEnfants()
                }
            }
        }
    }
}

private fun DrawScope.dessinerForme(forme: NoeudSvg.Forme, opaciteForcee: Float? = null) {
    val p = forme.pinceau
    val opacite = opaciteForcee ?: p.opacite

    p.remplissage?.let { couleur ->
        if (opacite > 0f && p.opaciteRemplissage > 0f) {
            drawPath(
                path = forme.path,
                color = couleur.copy(alpha = couleur.alpha * opacite * p.opaciteRemplissage),
                style = Fill,
            )
        }
    }

    p.trait?.let { couleur ->
        if (opacite > 0f && p.epaisseur > 0f) {
            val effet = p.pointille?.takeIf { it.size >= 2 }?.let {
                PathEffect.dashPathEffect(it, p.pointillePhase)
            }
            drawPath(
                path = forme.path,
                color = couleur.copy(alpha = couleur.alpha * opacite),
                style = Stroke(
                    width = p.epaisseur,
                    cap = p.extremite,
                    join = p.jonction,
                    pathEffect = effet,
                ),
            )
        }
    }
}

// ------------------------------------------------------------ XML strict

internal class ElementXml(
    val nom: String,
    val attributs: Map<String, String>,
    val enfants: List<ElementXml>,
) {
    fun attribut(nom: String): String? = attributs[nom]

    /** Règle SVG : `display="none"` — compté, jamais dessiné. */
    fun estMasque(): Boolean {
        val valeur = attribut("display") ?: return false
        return if (valeur == "none") {
            true
        } else {
            false // display hors de "none" : visible (aucun cas dans le catalogue)
        }
    }
}

private class LecteurXml(private val texte: String, private val avertissements: MutableList<String>) {
    private var pos = 0

    fun elementRacine(): ElementXml {
        sauterPrologue()
        val racine = element()
        sauterBlancs()
        if (pos < texte.length) {
            val fin = minOf(pos + 40, texte.length)
            throw SvgInvalide("texte après l'élément racine : \"${texte.substring(pos, fin)}\"")
        }
        return racine
    }

    private fun sauterPrologue() {
        sauterBlancs()
        if (texte.startsWith("<?", pos)) {
            val fin = texte.indexOf("?>", pos)
            if (fin < 0) throw SvgInvalide("prologue XML non fermé")
            pos = fin + 2
            sauterBlancs()
        }
        while (texte.startsWith("<!--", pos)) {
            val fin = texte.indexOf("-->", pos)
            if (fin < 0) throw SvgInvalide("commentaire non fermé")
            pos = fin + 3
            sauterBlancs()
        }
    }

    private fun sauterBlancs() {
        while (pos < texte.length && texte[pos].isWhitespace()) pos++
    }

    private fun element(): ElementXml {
        if (pos >= texte.length || texte[pos] != '<') throw SvgInvalide("s'attendait à \"<\" à $pos")
        pos++
        if (texte.startsWith("!", pos)) throw SvgInvalide("DOCTYPE ou CDATA non pris en charge")
        if (texte.startsWith("/", pos)) throw SvgInvalide("balise fermante inattendue à $pos")

        val nom = nom()
        val attributs = linkedMapOf<String, String>()

        while (true) {
            sauterBlancs()
            if (pos >= texte.length) throw SvgInvalide("balise <$nom> non fermée")
            when {
                texte.startsWith("/>", pos) -> {
                    pos += 2
                    return ElementXml(nom, attributs, emptyList())
                }

                texte[pos] == '>' -> {
                    pos++
                    val enfants = contenu(nom)
                    return ElementXml(nom, attributs, enfants)
                }

                else -> {
                    val nomAttr = nom()
                    sauterBlancs()
                    if (pos >= texte.length || texte[pos] != '=') {
                        throw SvgInvalide("attribut $nomAttr de <$nom> sans valeur")
                    }
                    pos++
                    sauterBlancs()
                    if (pos >= texte.length) throw SvgInvalide("valeur d'attribut manquante dans <$nom>")
                    val guillemet = texte[pos]
                    if (guillemet != '"' && guillemet != '\'') {
                        throw SvgInvalide("valeur d'attribut sans guillemet dans <$nom>")
                    }
                    pos++
                    val debut = pos
                    while (pos < texte.length && texte[pos] != guillemet) pos++
                    if (pos >= texte.length) throw SvgInvalide("valeur d'attribut non fermée dans <$nom>")
                    val valeur = texte.substring(debut, pos)
                    pos++
                    if (attributs.put(nomAttr, entites(valeur)) != null) {
                        throw SvgInvalide("attribut $nomAttr dupliqué dans <$nom>")
                    }
                }
            }
        }
    }

    private fun contenu(nomParent: String): List<ElementXml> {
        val enfants = mutableListOf<ElementXml>()
        while (true) {
            if (pos >= texte.length) throw SvgInvalide("<$nomParent> non fermé")
            if (texte.startsWith("</", pos)) {
                pos += 2
                val fermeture = nom()
                if (fermeture != nomParent) {
                    throw SvgInvalide("</$fermeture> ne ferme pas <$nomParent>")
                }
                sauterBlancs()
                if (pos >= texte.length || texte[pos] != '>') {
                    throw SvgInvalide("fermeture mal formée de <$nomParent>")
                }
                pos++
                return enfants
            }
            if (texte.startsWith("<!--", pos)) {
                val fin = texte.indexOf("-->", pos)
                if (fin < 0) throw SvgInvalide("commentaire non fermé")
                pos = fin + 3
                continue
            }
            if (texte.startsWith("<![CDATA[", pos)) throw SvgInvalide("CDATA non pris en charge")
            if (texte[pos] == '<') {
                enfants += element()
            } else {
                val debut = pos
                while (pos < texte.length && texte[pos] != '<') pos++
                val noyau = texte.substring(debut, pos)
                // title et desc SONT du texte : leur contenu est lu puis
                // écarté volontairement (accessibilité). Ailleurs, un texte
                // entre balises reste un avertissement — nos huit fichiers
                // n'en contiennent pas.
                if (noyau.isNotBlank() && nomParent !in TEXTES_VOLONTAIRES) {
                    avertissements += "texte entre balises écarté : \"${noyau.trim().take(40)}\""
                }
            }
        }
    }

    private fun nom(): String {
        val debut = pos
        while (pos < texte.length) {
            val c = texte[pos]
            if (c.isLetterOrDigit() || c == '-' || c == '_' || c == ':') pos++ else break
        }
        if (pos == debut) throw SvgInvalide("nom attendu à $pos")
        return texte.substring(debut, pos)
    }

    private fun entites(valeur: String): String {
        if ('&' !in valeur) return valeur
        val sortie = StringBuilder()
        var i = 0
        while (i < valeur.length) {
            val c = valeur[i]
            if (c != '&') {
                sortie.append(c)
                i++
                continue
            }
            val fin = valeur.indexOf(';', i)
            if (fin < 0) throw SvgInvalide("entité non fermée dans \"$valeur\"")
            val entite = valeur.substring(i + 1, fin)
            when {
                entite == "amp" -> sortie.append('&')
                entite == "lt" -> sortie.append('<')
                entite == "gt" -> sortie.append('>')
                entite == "quot" -> sortie.append('"')
                entite == "apos" -> sortie.append('\'')
                entite.startsWith("#x") || entite.startsWith("#X") ->
                    sortie.append(entite.drop(2).toInt(16).toChar())

                entite.startsWith("#") -> sortie.append(entite.drop(1).toInt().toChar())
                else -> throw SvgInvalide("entité & $entite ; non prise en charge")
            }
            i = fin + 1
        }
        return sortie.toString()
    }
}

// ------------------------------------------------------------ périmètre

/** Balises dont le texte est le contenu même, lu puis écarté volontairement. */
private val TEXTES_VOLONTAIRES = setOf("title", "desc")

/**
 * Balises du périmètre — mesurées sur les huit fichiers du catalogue.
 * Toute balise hors de cette liste tombe dans le `else` de [construire]
 * et devient un avertissement.
 */
internal val BALISES_CONNUES = setOf(
    "svg", "g", "defs", "title", "desc", "rect", "circle", "ellipse",
    "line", "path", "use", "clipPath",
)

/**
 * Attributs du périmètre — mesurés sur les huit fichiers du catalogue.
 * Toute balise hors de cette liste déclenche un avertissement à la
 * lecture, jamais un oubli silencieux.
 */
internal val ATTRIBUTS_CONNUS = setOf(
    "viewBox", "xmlns", "role", "aria-label", "aria-hidden", "aria-labelledby",
    "id", "fill", "fill-opacity", "stroke", "stroke-width", "stroke-linecap",
    "stroke-linejoin", "stroke-dasharray", "stroke-dashoffset", "opacity",
    "display", "transform", "clip-path",
    "x", "y", "width", "height", "rx", "ry",
    "cx", "cy", "r", "x1", "y1", "x2", "y2",
    "d", "href", "xlink:href",
)
