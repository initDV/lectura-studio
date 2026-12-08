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

## Catégorie 2 — comportements liés au texte (LIVRÉ)

- Le moteur possède déjà16 cues (`salut`, `question`, `explique`,
  `enumere`, `hoche`, `nuance`, `accent`, `rejouit`…) et les motifs de
  texte du plan ancien (HELLO, CONTRAST→nuance, YES→hoche, CHEERS→rejouit,
  `?`→question, `!`→accent/rejouit). **Bureau** : câblé (`planGestes`).
  **Android** : pas encore — la chaîne de cues ancienne exige l'audio ;
  à brancher avec les cues Kotlin (même package → accès à `Plan`/`Cue`).
- **Livré** (`Intention.kt`, `TraitsIntention.kt`) : l'intention d'une
  phrase se lit dans sa ponctuation puis dans des marqueurs de discours
  français, et choisit l'un des15 gestes du moteur (aucun geste inventé) :
  explication→`explique`, présentation→`presente`, montrer→`illustre`,
  énumération→`enumere`, comparaison→`compare`, question→`question`,
  affirmation→`hoche`, conclusion→`marque`, hésitation→`nuance`,
  insistance→`accent`, rassurer→`confie`, joie→`rejouit`. Table complète :
  voir `Intention.kt` (une dizaine de marqueurs par famille, avec les
  variantes sans accent).
- **Traits que le moteur ne portait pas** : sourcils qui se soulèvent et
  buste qui avance en question (2.2), paumes ouvertes du côté qui mène en
  explication (2.1), main près du menton en hésitation (2.4), hochement
  tenu jusqu'à la fin de l'affirmation (2.3). Bornés au rig.
- **Android était muet** : le texte n'y avait aucun effet (plan vide).
  Il joue désormais le même plan de cues que le bureau (`PlanGeste.kt`),
  donc exactement la même catégorie2.
- Régulateurs (Ekman) : le hochement en fin d'affirmation, l'inclinaison
  en question — déjà dans les cues `hoche`/`question`, désormais choisis
  par le contenu et non plus seulement par un tour de rôle.

## Catégorie 3 — sentiments (LIVRÉ)

- **Humeur de fond (autonome)** — `HumeurDeFond` : détendue (base),
  un peu fatiguée, en attente, de bonne humeur, concentrée. Chacune est
  un point du plan de Russell ; la détendue est le zéro de référence.
- **Émotions liées au texte** — `EmotionTexte` : content/soulagé,
  enthousiaste, curieux, surpris, pensif/sceptique, tendre, gêné, triste.
  Détection par familles de marqueurs français ; les visages joués sont
  ceux du catalogue du moteur (`expressions.json`, 37 profils) ; l'intensité
  monte avec les répétitions (Plutchik).
- **Combinaison** — `EtatAffectif` : valence/éveil = humeur (0,6) +
  émotion (0,85), mesurés DEPUIS l'état détendu (d'où zéro delta à
  l'état neutre). Une personne fatiguée qui annonce une bonne nouvelle
  reste fatiguée ET contente : la fatigue passe à la catégorie1 (plancher,
  sans écraser une fatigue de projet plus forte), la joie au corps et au
  visage. Inversement, « détendue + mauvaise nouvelle » devient triste —
  vérifié par test (l'humeur ne compense plus l'émotion).
- **Corps** (Ibañez) : joie → poitrine ouverte ; tristesse → tête et
  regard bas ; surprise → haut du corps relevé. Bornés au moteur.
- **Interface** : menu Personnages → section « Humeur de fond » (5 choix)
  à côté de la fatigue, avec la règle de combinaison affichée.

## Vérification globale (fin de parcours)

- **Cohabitation** : les deltas des catégories 1 et 3 sont **additifs**
  (jamais des remplacements) ; les gestes de la catégorie2 passent par les
  cues du moteur, qui gardent leur propre pulsation — un soupir d'ennui
  pendant une phrase explicative ne coupe ni le geste ni la parole.
  L'ennui retombe dès que la voix reprend (`audio.niveau > 0,02`).
- **Combinaison humeur × émotion** : testée sur les deux sens (fatiguée +
  contente, détendue + triste) et sur la transmission à la vie autonome.
- **Non-régression** : à `VieAutonome.NEUTRE` et `EtatAffectif.NEUTRE`,
  tous les deltas sont nuls. Banc : **0 % de pixels divergents** au pire
  (seuil 6 %), pieds→hanche 0 px, mains→poignet 3,96 px (seuil 6 px),
  MP4 60 images à 30 i/s, p95 33,33 ms.
- **Tests** : 11 (cat1) + 6 (cat2) + 7 (cat3) = 24 tests neufs, tous verts
  au run 48167211664 (7/7 jobs).

## Retour de test sur téléphone (8 décembre) — perceptibilité

Trois catégories livrées, mais **peu visibles** à l'écran, et la bouche
n'articulait pas. Diagnostic, puis correctifs.

### Ce que le téléphone montrait, et pourquoi

1. **Gestes morts** : `AichaMotion.pose()` borne son temps
   (`t = bound(ms/1000, 0, duration)`) et la scène lui passait `0` — le
   plan ne progressait jamais. Corrigé : le temps du plan est le temps
   mural, replié dans le cycle de la scène.
2. **Plan écrasé sur 1 s** : hors lecture, `audio.dureeMs` vaut 0 ;
   `planDepuisTexte(texte, 0)` fabriquait un plan d'une seconde, toutes les
   cues empilées. Corrigé : durée estimée du texte, plancher 6 s.
3. **Vie autonome figée** : pulsations de soupir et agitation des pieds
   réduites à zéro sur `t = 0`. Corrigé en même temps que (1).
4. **Effet métronome** : le gain `1 + 0,3 × niveau` multipliait TOUT le
   corps (activity, foyer) — d'où la silhouette qui « pompe » au rythme de
   la voix. Le gain est figé à 1,0 ; le texte agit par les cues.
5. **Bouche sans articulation** : une seule forme parlée (le « a ») ouverte
   plus ou moins grand. Aucune voyelle, aucune consonne : la langue
   (≤ 0,12) et les dents n'étaient jamais dessinées.

### Ce qui rend un comportement visible

- **Le silence.** Les catégories 1 et 3 vivent dans les pauses : sans elles,
  rien ne se voit. La scène joue donc le texte **puis respire**
  (`CycleScene` : un cinquième de la lecture, au moins 4 s) — c'est le
  silence qui fait monter l'ennui (grâce 1,5 s + 3,5 s de montée) et qui
  laisse voir soupirs, pieds agités, humeur.
- **La respiration du geste.** Un corps qui bouge à chaque phrase bat la
  mesure : une phrase neutre sur deux ne reçoit pas de geste, les phrases
  porteuses d'intention gestent toujours.
- **L'articulation.** Ce qui se lit sur les lèvres n'est pas le volume mais
  la **géométrie** : « a » large et ouvert, « o » rond et fermé, « ou » plus
  encore, « i » étiré, « u » étroit, « eu » mi-ouvert et large. La langue
  sort sur les dentales (l, n, d, t), les dents se voient sur les
  sifflantes (s, z, ch, j). Voir `Visemes.kt` et `PartitionVisemes.kt`.
