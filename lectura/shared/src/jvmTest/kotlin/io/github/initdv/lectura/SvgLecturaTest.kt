package io.github.initdv.lectura

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/**
 * Tests de l'interprétateur sur un dessin de synthèse qui exerce tout le
 * périmètre du catalogue : les huit balises, les transformations, le clip,
 * la référence <use>, les pointillés, l'opacité, display="none".
 *
 * Le test des sept fichiers réels est CatalogueTest ; celui-ci prouve que
 * l'interprèteur lui-même est complet avant même de lire le catalogue.
 */
class SvgLecturaTest : TestDeBase() {

    private val essai = """
        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 100 100" role="img">
          <title id="t">essai</title>
          <desc id="d">essai</desc>
          <defs>
            <g id="forme-def"><path d="M0 0 L10 0 L10 10 Z" fill="#abc"/></g>
            <clipPath id="clip1"><rect x="0" y="0" width="50" height="50"/></clipPath>
          </defs>
          <g id="scene" transform="translate(10 10) scale(2)" opacity="0.5" clip-path="url(#clip1)">
            <rect x="0" y="0" width="20" height="20" fill="#fff" stroke="#000"
                  stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <circle cx="30" cy="30" r="5" fill="#f00" opacity="0.8"/>
            <ellipse cx="60" cy="30" rx="8" ry="4" fill="#0f0"/>
            <line x1="0" y1="0" x2="10" y2="10" stroke="#00f"
                  stroke-dasharray="2.4 .7" stroke-dashoffset="1"/>
            <path d="M0 0 L10 0 Q20 10 30 0 Z" fill="#123456" fill-opacity="0.5"/>
            <path d="M5 5 L15 15" display="none"/>
            <use href="#forme-def" transform="rotate(45 50 50)"/>
            <g display="none"><rect x="0" y="0" width="1" height="1"/></g>
          </g>
        </svg>
    """.trimIndent()

    @Test
    fun analyseSansAucunAvertissement() {
        val doc = analyserDocumentSvg(essai)
        assertEquals(
            emptyList(),
            doc.avertissements,
            "l'analyse doit être propre : ${doc.avertissements}",
        )
    }

    @Test
    fun chaqueBaliseDuTexteEstCompteeExactementUneFois() {
        val doc = analyserDocumentSvg(essai)
        for (balise in BALISES_CONNUES) {
            val dansLeTexte = Regex("<$balise[\\s/>]").findAll(essai).count()
            val compteur = doc.compteurs[balise] ?: 0
            assertEquals(
                dansLeTexte,
                compteur,
                "balise <$balise> : $dansLeTexte dans le texte, $compteur traités",
            )
        }
    }

    @Test
    fun lesDeuxElementsMasquesNeSontPasDessines() {
        val doc = analyserDocumentSvg(essai)
        val formes = compterFormes(doc.racine)
        // rect, circle, ellipse, line, path visibles = 5 ;
        // le clone du <use> apporte le path de forme-def = 6 ;
        // 2 formes portent display="none" et ne doivent pas apparaître.
        assertEquals(6, formes, "formes dessinées")
        val groupes = compterGroupes(doc.racine)
        // la racine du document + scene + le groupe du use + forme-def
        // cloné ; le groupe masqué est absent (4, pas 3 : la racine compte).
        assertEquals(4, groupes, "groupes dessinés")
    }

    @Test
    fun viewBoxEtIdsSontLus() {
        val doc = analyserDocumentSvg(essai)
        assertEquals(100f, doc.viewBoxLargeur)
        assertEquals(100f, doc.viewBoxHauteur)
        assertEquals(1f, doc.rapport)
        assertTrue("t" in doc.ids && "clip1" in doc.ids && "forme-def" in doc.ids)
    }

    @Test
    fun uneBaliseInconnueDevientUnAvertissement() {
        val sale = essai.replace("<desc id=\"d\">essai</desc>", "<foo bar=\"1\"/>")
        val doc = analyserDocumentSvg(sale)
        assertTrue(
            doc.avertissements.any { it.contains("balise inconnue") },
            "une balise inconnue doit être signalée : ${doc.avertissements}",
        )
    }

    @Test
    fun unAttributInconnuDevientUnAvertissement() {
        val sale = essai.replace("role=\"img\"", "role=\"img\" data-extras=\"oui\"")
        val doc = analyserDocumentSvg(sale)
        assertTrue(
            doc.avertissements.any { it.contains("attribut inconnu") },
            "un attribut inconnu doit être signalé : ${doc.avertissements}",
        )
    }

    @Test
    fun unTransformInconnuDevientUnAvertissement() {
        val sale = essai.replace("translate(10 10)", "skewX(10)")
        val doc = analyserDocumentSvg(sale)
        assertTrue(
            doc.avertissements.any { it.contains("transformation") },
            "une transformation inconnue doit être signalée : ${doc.avertissements}",
        )
    }

    @Test
    fun memoireAnaliseUneSeuleFois() {
        MemoireSvg.document("essai", essai)
        val avant = MemoireSvg.taille
        MemoireSvg.document("essai", essai)
        MemoireSvg.document("essai", essai)
        assertEquals(avant, MemoireSvg.taille, "la source n'est analysée qu'une fois")
    }

    @Test
    fun unReferencementIntrouvableDevientUnAvertissement() {
        val sale = essai.replace("href=\"#forme-def\"", "href=\"#absent\"")
        val doc = analyserDocumentSvg(sale)
        assertTrue(
            doc.avertissements.any { it.contains("introuvable") },
            "une référence absente doit être signalée : ${doc.avertissements}",
        )
    }

    @Test
    fun unFichierSansViewBoxEstRefuse() {
        val sans = essai.replace(" viewBox=\"0 0 100 100\"", "")
        try {
            analyserDocumentSvg(sans)
            throw AssertionError("un SVG sans viewBox doit être refusé")
        } catch (e: SvgInvalide) {
            assertNotNull(e.message)
        }
    }

    private fun compterFormes(noeud: NoeudSvg): Int = when (noeud) {
        is NoeudSvg.Forme -> 1
        is NoeudSvg.Groupe -> noeud.enfants.sumOf { compterFormes(it) }
    }

    private fun compterGroupes(noeud: NoeudSvg): Int = when (noeud) {
        is NoeudSvg.Forme -> 0
        is NoeudSvg.Groupe ->
            1 + noeud.enfants.sumOf { compterGroupes(it) }
    }
}
