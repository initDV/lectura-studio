# Recherches — comportements humains pour le personnage

Notes de recherche qui fondent les trois catégories du cahier des charges
(comportements autonomes, liés au texte, sentiments). Sources vérifiées le
8 décembre 2026, mappage vers le code à chaque section.

## Sources principales

**Animation de vie (repos, idle)**
- ExodeUI — *Idle Animation for UI Characters & Mascots* :
  couches indépendantes (respiration, clignements, regards), cycles de
  durées différentes pour qu'ils ne s'alignent jamais, fidgets rares.
  https://www.exodeui.com/learn/idle-animation-ui-characters/
- MoCap Online — *Idle Animation for Games Design Guide* :
  respiration 15–20 cycles/min (3–4 s), transfert de poids 4–8 s,
  asymétrie naturelle (contrapposto — jamais symétrique), micro-adjustments,
  variésation d'idle sur timer aléatoire (30–60 s), « tired idle » =
  expiration plus marquée, posture basse.
  https://mocaponline.com/blogs/mocap-news/idle-animation-game-dev-guide
- Makko — *The Idle Animation You Cannot Cheap Out On* :
  priorité silhouette (épaules > poitrine), un élément secondaire qui
  traîne (follow-through), le loop ne doit jamais se repérer (pas de pic
  distinct), variation idle à entrée aléatoire.
  https://blog.makko.ai/idle-animation-that-does-not-look-dead/
- Animatronics Street — *The Science of Making Animatronics Feel Alive* :
  irrégularité contrôlée (clignements, micro-saccades), jamais de mouvement
  parfaitement régulier, dérive musculaire dans les temps morts.
  https://animatronicsstreet.com/the-science-of-making-animatronics-feel-alive/
- Clignement humain : ~17/min au repos, ~26/min en conversation,
  ~4,5/min en lecture ; fermeture plus rapide que l'ouverture ; durée
  totale ~572 ms (source tutorial citée dans
  github.com/karem505/character-animation-skill — references/animation-fluidity.md).

**Communication non verbale (catégories 2 et 3)**
- Ekman & Friesen (1969) —5 catégories de gestes : **emblèmes** (salut,
  pouce levé), **illustrateurs** (expliquer, montrer, compter), **affiches
  d'affect** (sourire, froncement), **régulateurs** (hochement qui invite à
  continuer), **adaptateurs** (auto-touches : frotter, s'agiter des pieds —
  croissent quand on s'ennuie, stresse ou est mal à l'aise).
  https://en.wikipedia.org/wiki/Kinesics
- Kinesics (Birdwhistell, Ekman) : hochement = affirmation (dans la plupart
  des cultures), inclinaison de tête = curiosité/question, regard direct =
  intérêt, regard évité = réflexion/embarras, posture voûtée = tristesse ou
  lassitude. Interpréter par **grappes** de signaux, jamais un signe seul.
  https://barrierstocommunication.net/kinesics-in-communication/
- Ibañez (procedural animation) — mapping posture/vitesse par émotion :
  joie = détendu, vertical, traits relevés, haut du corps rapide ;
  colère = raide, lourd, asymétrique ; tristesse = lent, penché, traits
  tombés ; peur = déséquilibré, reculé ; surprise = haut du corps ;
  dégoût = bas du corps relevé. https://anamariaweston.co.uk/.../pi_presentation.pdf
- Émotions : **Ekman**6(+1) de base (joie, tristesse, peur, dégoût, colère,
  surprise, mépris) ; **Plutchik**8 petales avec3 niveaux d'intensité
  (ennui → dégoût → dégoût intense) et **dyades** = combinaisons de deux
  émotions adjacentes (joie+confiance = amour…) — modèle idéal pour
  « humeur de fond + émotion ponctuelle qui se combinent ».
  https://en.wikipedia.org/wiki/Emotion_classification
- **Russell (circumplex)** : valence × arousal — une humeur de fond se
  place sur ce plan (calme = valence +, arousal −), une émotion ponctuelle
  vient s'y ajouter sans la remplacer. https://imotions.com/blog/.../how-many-emotions/

**Morphologie (bornes des mouvements)**
- Amplitude articulaire (AAOS/Physiopedia) : épaule flexion180°,
  coude flexion140–150°, coude extension0°.
  https://www.physio-pedia.com/Range_of_Motion_Normative_Values
- Cou : flexion45–60°, extension50–70°, rotation65–75°/côté,
  flexion latérale35–45°. Le moteur plafonne la tête à ±19° (yaw) et
  ±13° (pitch). Les deltas d'ennui/fatigue y sont **ramenés** (`BornesVie`),
  pas élargis : au pire on sature à la moitié de la ROM clinique.
  https://bejoyland.com/blog/neck-range-of-motion-normal-values-exercises/
- Proportions :7–8 têtes, épaules1,5–2 largeurs de tête, coudes à la
  taille — le SVG du catalogue les porte ; nos deltas sont additives et
  bornés pour ne jamais les déformer.
- Colonne thoraco-lombaire : flexion90°, extension30° — le cisaillement
  de cage du moteur (0,38) reste très en deçà.

## Catégorie 1 — comportements autonomes (LIVRÉ)

| Demande | Réponse | Où |
|---|---|---|
| Transfert de poids irrégulier | cycle du moteur (`foyer`, `dehanche`) + delta lent ~8 s dans l'ennui ; ~15 s (plus lent, plus marqué) en fatigue | `VieAutonome.deltas` (weight/hip) |
| Pieds (talon, pivot, grattement) | fenêtres `FATIGUE` du moteur (le talon se lève déjà : `stepR.pitch = 22·talon`) + **bourdes alternées** pendant l'agitation : la chaussure bascule sur son orteil (op `chaussure-l/r`, pivot ±17,231), le bassin s'enfonce | `agitationA` + `pulsation` + `ReposAicha` (ops chaussures) / `PoseVie.kt` (`Foot` Android) |
| Respiration visible | cycle3,4 s du moteur + soupir (épaules qui montent) + souffle plus lent (~7 s) en fatigue | `soupirA` |
| Clignements irréguliers |4 pics irréguliers/13,55 s du moteur + clignements plus lents en fatigue (0,42 s/5,2 s) | `blink` fatigue |
| Regards qui se déplacent | `foyer` + fenêtre `TERMINAL` du moteur + regard qui baisse/erre dans l'ennui | `deltas` (gazeX/gazeY) |
| Main à la hanche / vêtement | fenêtres `HIP_REST` (ourlet) et `GLASSES` (ajuste) du moteur — déjà actives | moteur v1.1.6 |
| Oscillation du corps | `balancier`/`repos` du moteur + poids lent en ennui | moteur + deltas |
| Ennui (silence >1–2 s) | **état `ennui`** : grâce1,5 s puis montée3,5 s → soupirs (toutes14–19 s, épaules qui montent puis retombent), regard qui s'égare et baisse, posture qui se tasse, pieds qui s'agitent (adaptateurs d'Ekman) | `VieAutonome.deSilence` + `soupirA`/`agitationA` |
| Fatigue (état) | **état `fatigue`** : épaules/torse affaissés, tête penchée, clignements plus lents, bras plus lourds (coude qui cède), respiration plus lente, soupirs marqués, transfert plus lent — alimenté par l'humeur (cat3) + dérive autonome dans un silence >30 s | `deltas` (fatigue) |
| Micro-mouvements pendant la parole | déjà fournis par le moteur : `activity`/`foyer` tournent sous la parole, clignements non calés sur les pauses ; les deltas de vie s'y ajoutent sans rien supprimer (somme, jamais remplacement) | moteur v1.1.6 + `ReposAicha`/`PoseVie` |

**Garantie de non-régression** : à `VieAutonome.NEUTRE`, tous les deltas
sont exactement nuls — les références du banc (repos v1.1.6, rendus
`wait=0`/`wait=850`) sont touchées à zéro pixel.

## Catégorie 2 — comportements liés au texte (À FAIRE)

- Le moteur possède déjà16 cues (`salut`, `question`, `explique`,
  `enumere`, `hoche`, `nuance`, `accent`, `rejouit`…) et les motifs de
  texte du plan ancien (HELLO, CONTRAST→nuance, YES→hoche, CHEERS→rejouit,
  `?`→question, `!`→accent/rejouit). **Bureau** : câblé (`planGestes`).
  **Android** : pas encore — la chaîne de cues ancienne exige l'audio ;
  à brancher avec les cues Kotlin (même package → accès à `Plan`/`Cue`).
- Enrichissements prévus (mapping sur les cues existantes) : expliquer
  (`par exemple`, `c'est-à-dire` → `explique`/`ouvre`), énumération
  (chiffres, `d'abord/ensuite` → `enumere`), montrer (`voici`, `regarde`
  → `illustre`), hésitation (`euh`, `peut-être`, `je crois` → `confie`
  + regard qui s'égare), insister (`!` répété → `accent` plus ample),
  rassure (`tranquille`, `c'est bon` → `confie` doux), conclusion
  (`donc`, `bref` → `marque`/`hoche`).
- Régulateurs (Ekman) : le hochement en fin d'affirmation, l'inclinaison
  en question — déjà dans les cues `hoche`/`question`.

## Catégorie 3 — sentiments (À FAIRE)

- **Humeur de fond (autonome)** : Plutchik intensité faible + circumplex
  Russell (valence × arousal) →6 humeurs : neutre-détendu, légèrement
  fatigué, ennuyé, de bonne humeur, concentré, inquiet léger.
- **Émotions liées au texte** : détection par marqueurs (merci/bravo →
  joie, dommage/triste → tristesse, wow/incroyable → surprise, euh/peur →
  crainte…) enrichissant la liste existante (`expressions.json`/`Visages`
  du moteur : `neutre`, `concentre`… + les profils du catalogue).
- **Combinaison** : humeur de fond (fenêtre longue, amplitude basse) +
  émotion ponctuelle (fenêtre courte sur une phrase) — le moteur a déjà
  la mécanique (`Plan.moods` fenêtres + `AichaFaces.sample`) ; la
  combinaison se fait en additionnant les enveloppes, jamais en écrasant
  (dyades de Plutchik : les deux restent lisibles).
