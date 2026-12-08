package io.github.initdv.lectura

/**
 * Catégorie2 — l'intention d'une phrase, lue dans son contenu et sa
 * ponctuation, puis traduite en geste du moteur.
 *
 * Fondements (sources dans `RECHERCHE-COMPORTEMENTS.md`) : les
 * **illustrateurs** d'Ekman & Friesen (la main qui trace pendant qu'on
 * explique), les **régulateurs** (hochement d'affirmation, inclinaison de
 * question), et les marqueurs de discours du français oral (« euh »,
 * « par exemple », « d'abord », « donc », « en fait »).
 *
 * Le moteur v1.1.6 possède15 gestes : cette table ne crée aucun geste
 * nouveau — elle choisit le bon. C'est ce qui garde les deux plateformes
 * cohérentes (Android n'a que ces15 cues, bureau non plus).
 */
enum class Intention(val kind: String) {
    /** Ouverture de la scène : le salut de la première phrase. */
    Salut("salut"),

    /** Explique : les mains s'ouvrent, paumes vers l'interlocuteur. */
    Explication("explique"),

    /** Présente : une main ouverte qui avance (« voici », « par exemple »). */
    Presentation("presente"),

    /** Montre du doigt (index tendu) — « regarde », « tu vois là ». */
    Montre("illustre"),

    /** Énumère : comptage, balayage latéral. */
    Enumeration("enumere"),

    /** Compare : balancier d'une main à l'autre. */
    Comparaison("compare"),

    /** Question : tête inclinée, menton qui avance, regard direct. */
    Question("question"),

    /** Affirme/confirme : hochement net. */
    Affirmation("hoche"),

    /** Conclut : main qui se pose, geste de finalité. */
    Conclusion("marque"),

    /** Hésite/cherche ses mots : main près du visage, regard qui s'égare. */
    Hesitation("nuance"),

    /** Insiste : geste plus ample, accentué. */
    Insistance("accent"),

    /** Rassure : gestes doux, mains près du corps. */
    Reassurance("confie"),

    /** Joie marquée : ouverture des bras. */
    Joie("rejouit"),

    /** Rien de saillant : tournure générique du moteur. */
    Neutre(""),
}

/**
 * Marqueurs de discours — expressions françaises courantes, sans accents
 * obligatoires (le texte saisi au clavier peut en manquer).
 */
private class Marqueur(val intention: Intention, vararg mots: String) {
    private val motif = Regex(
        """(?:^|[^\p{L}])(?:""" + mots.joinToString("|") + """)(?![\p{L}])""",
        RegexOption.IGNORE_CASE,
    )
    fun trouve(texte: String): Boolean = motif.containsMatchIn(texte)
}

private val MARQUEURS = listOf(
    Marqueur(
        Intention.Explication,
        "c'est-à-dire", "c'est a dire", "autrement dit", "en d'autres termes",
        "autrement", "concrètement", "concretement", "parce que",
        "puisque", "ainsi", "de sorte que", "ce qui fait", "en clair",
    ),
    Marqueur(
        Intention.Presentation,
        "par exemple", "voici", "voilà", "voila", "prenons",
        "prenons l'exemple", "imagine", "imaginez", "suppose", "supposez",
    ),
    Marqueur(
        Intention.Montre,
        "regarde", "regardez", "tu vois", "vous voyez", "juste là",
        "juste la", "sous tes yeux", "sous vos yeux", "tiens", "tenez",
    ),
    Marqueur(
        Intention.Enumeration,
        "d'abord", "d abord", "ensuite", "enfin", "premièrement",
        "premierement", "deuxièmement", "deuxiemement", "troisièmement",
        "troisiemement", "pour commencer", "pour finir", "et aussi",
        "de plus", "par ailleurs",
    ),
    Marqueur(
        Intention.Comparaison,
        "par rapport", "au lieu de", "plutôt que", "plutot que", "tandis que",
        "alors que", "d'un côté", "d'un cote", "de l'autre", "contrairement",
        "à la différence", "a la difference", "mieux que", "moins que",
    ),
    Marqueur(
        Intention.Conclusion,
        "donc", "bref", "pour conclure", "en conclusion", "au final",
        "finalement", "en résumé", "en resume", "en somme", "voilà tout",
        "c'est tout", "pour résumer", "pour resumer",
    ),
    Marqueur(
        Intention.Hesitation,
        "euh", "heu", "hmm", "bah", "ben", "enfin bref", "je sais pas",
        "je ne sais pas", "comment dire", "attends", "voyons", "peut-être",
        "peut-etre", "je crois", "il me semble", "en fait",
    ),
    Marqueur(
        Intention.Reassurance,
        "tranquille", "tranquilles", "pas de souci", "pas de problème",
        "pas de probleme", "tout va bien", "c'est bon", "rassure",
        "n'inquiète", "n'inquiete", "ne t'inquiète", "ne t'inquiete",
        "doucement", "prends ton temps", "prends le temps",
    ),
    Marqueur(
        Intention.Insistance,
        "vraiment", "absolument", "surtout", "il faut", "essentiel",
        "crucial", "jamais", "toujours", "attention", "très important",
        "tres important", "n'oublie", "n'oubliez",
    ),
    Marqueur(
        Intention.Joie,
        "bravo", "génial", "genial", "super", "formidable", "merveilleux",
        "magnifique", "excellent", "quel bonheur", "youpi", "chouette",
    ),
)

/**
 * L'intention d'une phrase, dans l'ordre de priorité de la spécification :
 * ponctuation d'abord (une question reste une question), puis le contenu.
 */
fun intentionDe(phrase: String): Intention {
    val t = phrase.trim()
    if (t.isEmpty()) return Intention.Neutre
    if (t.endsWith("?")) return Intention.Question
    val exclamation = t.endsWith("!")
    val nu = t.trimEnd('.', '!', '…', ';', ':', ' ')
    // Le premier marqueur trouvé l'emporte, sauf question déjà traitée :
    // l'ordre de la liste est celui de la spécification (2.1 → 2.5).
    for (m in MARQUEURS) {
        if (m.trouve(nu)) return m.intention
    }
    // Un point d'exclamation sans marqueur : insistance (2.5) — la phrase
    // appuie sur ce qu'elle vient de dire.
    if (exclamation) return Intention.Insistance
    return Intention.Neutre
}

/**
 * Le geste à jouer pour une intention — [tour] départage les phrases
 * neutres (tournure générique du moteur, jamais deux fois le même geste).
 */
fun kindDe(intention: Intention, tour: Int): String =
    if (intention == Intention.Neutre) TURNS_GENERIQUES[tour % TURNS_GENERIQUES.size]
    else intention.kind

/** Tournures génériques — ordre exact du moteur v1.1.6. */
internal val TURNS_GENERIQUES = listOf(
    "presente", "confie", "marque", "ouvre", "hoche", "presente", "nuance", "confie",
)

/** Le côté qui mène : alterne d'une phrase à l'autre (asymétrie naturelle). */
fun coteDe(tour: Int): Int = if (tour % 2 == 0) 1 else -1
