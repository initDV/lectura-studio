# Rapport voix — les quatre questions (8 décembre 2026)

Réponse au message en attente : **simplifier le menu Projet, supprimer le
message en double, faire une bouche simulée pour Lire, et répondre à quatre
questions sur la voix.**

**Rien n'a été branché.** Aucune dépendance ajoutée, aucun code de synthèse
raccordé, aucune ligne de Gradle modifiée : seul ce document est ajouté.
Les étapes de branchement de la section 4 attendent ton accord.

---

## 0. Vérification du reste du message (déjà fait, CI verte)

Les trois points d'interface étaient déjà réalisés et validés par la CI avant
ce rapport — l'arbre de travail est **identique au commit `b255696`**, dont le
run « Lectura — squelette natif » du 8 décembre 12 h 47 est **vert**
(tests du module partagé, APK signé, .deb, .msi/.exe, capture, banc émulateur).

| Demande | État | Où |
|---|---|---|
| Enlever le bloc nom du projet (Nouveau, Ouvrir, Sauvegarder) et la section « État » | fait | `MenusPhaseA.kt` : il ne reste que deux cartes — **« Texte de la scène »** (zone, Coller, Effacer, compteur) et **« Actions »** (Lire, Enregistrer) |
| Supprimer le message « Importe un audio… » en double | fait | un seul message permanent : **« Pas de voix : bouche simulée. Importe un audio pour le son réel. »** (test du banc : un seul nœud, l'ancien texte n'existe plus dans le code) |
| Lire doit animer la bouche sans audio importé | fait | `ParoleSimulee.kt` (`SimulateurParole`) + `EtatAudio.basculerLecture` : enveloppe de syllabes → même `niveau` que l'audio réel → bouche et gestes animés, sous-titre affiché, Arrêter + barre de progression. Aucun son, et le message le dit |

---

## 1. État et empreintes des modèles

### État général

- **Dans le dépôt : aucun modèle.** Les assets Android font 332 Ko au total,
  uniquement du JSON (catalogue `hd-voices.json` — 12 voix, `g2p.json`,
  `prononciation.json`, direction `lectrices.json`, personnages…). Aucun
  fichier `.onnx`.
- **Sur l'appareil : aucun modèle.** Rien ne peut en installer un aujourd'hui :
  le menu **Voix est `inerte = true`** (`Menu.kt`), aucun code Kotlin n'appelle
  `Hd.download(...)`, et le moteur n'est même pas instancié (`Hd`, `Refs`,
  `Project` ne sont jamais construits). Par conception : *« No voice downloads
  on launch »* — aucun réseau au lancement.
- **Le moteur lui-même est copié mais absent de l'APK** : `Hd.supported()` /
  `Kokoro.supported()` vérifient `Class.forName("ai.onnxruntime.…")` et
  `com.k2fsa.sherpa.onnx.…` → aujourd'hui **false** partout (voir §2).

### Les trois sources de modèles

| Voix | Moteur | Où elle se télécharge | Empreinte |
|---|---|---|---|
| **Estelle** (`estelle`) | Pocket (ORT) | archive GitHub `ByBrawe/Okuvia-models` → `fr-pocket-tts-202610-preset.zip` | **SHA-256 codé en dur** (voir ci-dessous) |
| **Siwis kokoro** (`kokoro-siwis`) | Sherpa-ONNX | archive GitHub `k2-fsa/sherpa-onnx` → `kokoro-int8-multi-lang-v1_0.tar.bz2` | **SHA-256 codé en dur** |
| **10 voix Piper** : siwis, tom, upmc, gilles, mls_f1‑f3, mls_m1‑m3 | Piper via ORT | `https://initdv.github.io/Lectura/models/` (`index.json` puis `.onnx` + `.onnx.json`) | **SHA-256 par fichier, lu dans `index.json` distant** (non présent dans le dépôt) |

### Empreintes codées en dur (`VoicePacks.java`)

| Archive | Taille exacte | SHA-256 déclaré |
|---|---|---|
| `fr-pocket-tts-202610-preset.zip` (Estelle) | **193 598 080 o** (184,6 Mio) | `6068d9e5fa2b91c92bda8a3d874c34a3f99799cd5bef45634644b4e37febf718` |
| `kokoro-int8-multi-lang-v1_0.tar.bz2` (Kokoro) | **132 353 410 o** (126,2 Mio) | `72c347230107ef8a31098ec4d468a605244beef5f1ed00db97efa13518800653` |

Après installation, les fichiers attendus sont aussi vérifiés un par un
(tailles exactes) :

| Pack | Fichiers installés | Total installé |
|---|---|---|
| Estelle | `flow_lm_main.onnx` 302 364 168 o · `flow_lm_flow.onnx` 39 081 891 o · `mimi_decoder.onnx` 41 422 037 o · `text_conditioner.onnx` 16 388 310 o · `tokenizer.model` · `voices/estelle.preset` · `manifest.json` · `MODEL_LICENSE.txt` · `VOICE_ATTRIBUTION.md` | **403 130 552 o (384,5 Mio)** |
| Kokoro | `model.int8.onnx` 114 202 993 o · `voices.bin` 28 200 960 o · `tokens.txt` · `LICENSE` · `README.md` | **142 416 728 o (135,8 Mio)** |

### Mécanisme de vérification déjà en place (inchangé)

Taille exacte de l'archive **et** SHA-256 avant déballage → échec = archive
supprimée, rien d'installé ; allowlist stricte des entrées (zip/tar) ; taille
par fichier contrôlée au déballage ; installation **atomique** (staging puis
`ATOMIC_MOVE`) ; reprise via fichier `.part` ; contrôle d'espace disque ;
hôtes de téléchargement autorisés (github.com + sous-domaines
*.githubusercontent.com pour les packs ; initdv.github.io pour Piper) ;
`Pcm.interrupted()` partout (annulation propre) ; caches bornés (phrases
80 Mio, mémoire 8 Mio).

### Vérification indépendante (à faire sur ton HP, hors sandbox)

La sandbox de l'agent n'a pas le droit de télécharger les assets de release
(redirect hors hôtres autorisés) : je ne peux pas recalculer les empreintes
moi-même. Sur ta machine :

```bash
curl -sL "https://github.com/ByBrawe/Okuvia-models/releases/download/pocket-multilingual-preset-20261026/fr-pocket-tts-202610-preset.zip" | sha256sum
# attendu : 6068d9e5fa2b91c92bda8a3d874c34a3f99799cd5bef45634644b4e37febf718

curl -sL "https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/kokoro-int8-multi-lang-v1_0.tar.bz2" | sha256sum
# attendu : 72c347230107ef8a31098ec4d468a605244beef5f1ed00db97efa13518800653

curl -s "https://initdv.github.io/Lectura/models/index.json" | head -c 2000
# catalogue Piper : taille + sha256 de chaque voix
```

---

## 2. Poids de sherpa-onnx et ONNX Runtime

Mesuré aujourd'hui sur les sources officielles (API GitHub des releases ;
pages Maven). **Deux dépendances manquent réellement à l'APK** — tout le
code les appelle en réflexion (`OrtLocal`, `Kokoro`, `Hd.supported()`), donc
il suffit qu'elles soient présentes à l'exécution.

### sherpa-onnx (Apache-2.0) — nécessaire pour **1 voix sur 12** (kokoro-siwis)

| Artefact (release v2.0.3, 8 déc. 2026) | Poids |
|---|---|
| `sherpa-onnx-2.0.3.aar` (Android, 4 ABI, ONNX Runtime dynamique) | **52 411 426 o (50,0 Mio)** |
| `sherpa-onnx-static-link-onnxruntime-2.0.3.aar` (ONNX Runtime statique) | **39 999 115 o (38,1 Mio)** |
| Tranche arm64 seule (estimation d'après un tiers sur la2.0.1 : 49,4 → 12,5 Mio après découpe) | **≈ 12–13 Mio** |
| `sherpa-onnx-jvm-2.0.3.jar` (bureau) | 198 059 o |
| + natif bureau `…-linux-x64-….jar` / `…-win-x64-….jar` | 10 808 485 o (10,3 Mio) / 8 427 962 o (8,0 Mio) |

**Point important : sherpa-onnx n'est pas sur Maven Central** (demande
upstream ouverte : k2-fsa/sherpa-onnx#3981 ; confirmé par des tiers en
sept. 2026) — l'AAR se télécharge uniquement depuis GitHub Releases et se
**vendorise** (ou se publie en `mavenLocal` avec un POM minimal).

### ONNX Runtime Android (MIT) — nécessaire pour **11 voix sur 12** (Estelle + les 10 Piper)

| Artefact | Poids |
|---|---|
| `com.microsoft.onnxruntime:onnxruntime-android` **1.23.0** (sept. 2025) | 28,6 Mo (page Maven officielle) |
| `…:onnxruntime-android` **1.32.0** (14 nov. 2026, dernière version) | **59 335 382 o (56,6 Mio)** — poids + SHA-256 `8e8dbb412ed4939675a157702f0c1e3621b436a645af7f7244536ac20bfad628` documentés par un pin de CI tiers ; **à re-confirmer au premier build** (Maven Central inaccessible depuis la sandbox) |
| Tranche arm64 dans l'APK (estimation : 4 ABI dans l'AAR) | **≈ 15–20 Mio** |

Notes :
- Les artefacts par ABI (`onnxruntime-android-arm64`) sont **abandonnés**
  (dernière version 2021) : seule la variante toutes-ABI est vivante.
- Une version « réduite » d'ORT (opérateurs limités, 4,05 Mo) existe chez un
  tiers mais suppose de compiler ORT soi-même — hors périmètre pour l'instant.
- **Risque de collision à traiter** : l'AAR standard de sherpa embarque son
  propre `libonnxruntime.so` partagé, alors qu'ORT Android en fournit un
  autre → dans un même APK, deux versions du même `.so`. C'est exactement le
  cas d'usage de la variante **`static-link-onnxruntime` (38,1 Mio)** : ORT
  statiquement liée dans sherpa, plus de conflit. À retenir si les deux
  dépendances cohabitent.

### Budget total estimé dans l'APK (avant décision d'ABI)

| Combinaison | Ajout approximatif à l'APK |
|---|---|
| ORT seul (11 voix : Estelle + Piper) | ≈ 15–20 Mio (arm64 seul) |
| ORT + sherpa statique, arm64 seul | ≈ **30–35 Mio** |
| ORT + sherpa complet (4 ABI, non découpé) | ≈ 75–90 Mio |

Ces chiffres sont des estimations d'artefacts ; la mesure définitive se fait
sur l'APK de release (APK Analyzer / `unzip -l`) après le premier build avec
dépendances.

---

## 3. Mode d'intégration proposé

1. **Aucune dépendance au compile-time, comme aujourd'hui.** Le moteur Java
   appelle `ai.onnxruntime.*` et `com.k2fsa.sherpa.onnx.*` **uniquement par
   réflexion** (`OrtLocal`, `Kokoro.supported()`, `Hd.supported()`) — c'est
   voulu : le module se compile et se bench sans les libs, et l'UI peut dire
   « moteur absent » au lieu de planter. **On garde ce principe.**
2. **Ajout des libs dans `androidApp` (module application), pas dans
   `shared` (library)** :
   - `implementation("com.microsoft.onnxruntime:onnxruntime-android:1.32.0")`
     (Maven Central, MIT) ;
   - sherpa : AAR **vendorisé** depuis GitHub Releases v2.0.3 (empreinte
     SHA-256 enregistrée à côté, provenance documentée), déclaré
     `implementation(files("libs/…aar"))`. **Préférence : variante
     `static-link-onnxruntime`** (38,1 Mio) pour éviter le conflit de
     `libonnxruntime.so` avec l'item précédent.
   - Pourquoi pas `shared` : AGP refuse les `.aar` locaux dans un module qui
     produit lui-même un AAR (« Direct local .aar file dependencies are not
     supported when building an AAR »). Repli si AGP 9 refuse aussi dans
     l'app : publication `mavenLocal` avec POM minimal + coordinate.
3. **Version pinnée et tracée** dans `gradle/libs.versions.toml`, avec
   l'empreinte de l'AAR vendorisé consignée (et `THIRD_PARTY_LICENSES.md`
   mis à jour : ONNX Runtime = MIT, sherpa-onnx = Apache-2.0, voix = CC BY 4.0
   / licences par fichier).
4. **Décision d'ABI à prendre** : garder les 4 ABI (APK lourd) ou
   `abiFilters = arm64-v8a` (APK léger ≈ 30 Mio, mais exclut les appareils
   32 bits — rares à partir d'Android 10 / minSdk 29). Ton Redmi est arm64
   dans les deux cas.
5. **Option alternative (à trancher)** : se passer de sherpa en réécrivant
   `Kokoro.java` sur `OrtLocal` (même patron que Piper/Estelle) → **une seule
   dépendance (ORT) pour les 12 voix**, −38 Mio, mais du code à écrire et à
   valider. Sherpa apporte le wrapper Kokoro déjà écrit et éprouvé.

**Ce qui ne bouge pas** : ni `gradle.properties`, ni le code du moteur, ni
les assets — tant que l'accord n'est pas donné.

---

## 4. Plan de branchement (à valider — rien n'est fait)

| # | Étape | Détail | Condition |
|---|---|---|---|
| 1 | Dépendances Android | ajouter ORT (+ sherpa vendorisé si on garde Kokoro) dans `androidApp` ; empreintes + licences consignées | ton accord ; D4 (licence) en tête |
| 2 | Preuve de vie | banc émulateur : `Hd.supported()` passe à true, `Kokoro.supported()` idem ; test d'installation d'une voix (téléchargement réel trop lourd pour la CI → mock léger + essai manuel sur le Redmi) | étape 1 verte |
| 3 | Menu Voix | retirer `inerte = true` ; écrire `ContenuVoix` : liste des 12 voix (`Hd.voiceStorage()`), état installé / disponible / absent, bouton **Télécharger** avec progression (`Hd.Progress` → état Compose), empreinte SHA-256 + attribution affichées, bouton **Supprimer**. Idées récupérables dans `MenuVoixDownload`/`ModelDownloader` de la branche `arena/2d602369` (cette branche ne compile pas : recopier proprement, pas fusionner) | étape 2 verte |
| 4 | Pont Kotlin → moteur | `VoixMoteur` en `androidMain` (+ `expect` dans `commonMain`) : contexte Android passé depuis `MainActivity`, synthèse **hors du thread UI**, annulation via `Pcm.interrupted()`, PCM → WAV | étape 3 |
| 5 | Raccord à « Lire » | si une voix choisie et installée : synthèse → `EtatAudio.charger(wav)` → **tout le reste marche déjà** (bouche, gestes, sous-titre, progression, export avec son). Sinon : comportement actuel (lecture simulée) — pas de régression | étape 4 |
| 6 | Export | `EtatAudio.niveauA(t)` (rejeu hors écran) fonctionne dès qu'il y a une piste : la synthèse fournit cette piste | étape 5 |
| 7 | Tests | banc émulateur étendu (menu Voix, téléchargement simulé) + essai manuel Redmi : durée de synthèse, mémoire, chaleur | étape 5 |
| 8 | Linux / Windows | **plus tard, avec la décision « couche de compat vs portage »** : le moteur Java ne vit que dans `androidMain`. sherpa fournit des jar bureau (198 Ko + 10,3 Mio linux / 8,0 Mio win), ORT aussi — rien de tout cela n'est branché avant cette décision | décision Linux |

### Vigilances repérées en route

- **`Refs` exige `jetbrains-mono.ttf` dans les assets** — fichier absent du
  dépôt (seul un `.woff2` existe dans `prototype/`). Tant que `Refs` n'est pas
  instancié, pas de souci ; à prévoir à l'étape 4 (fournir le TTF ou rendre
  la police optionnelle).
- **Kokoro = `tar.bz2` = réflexion vers `org.apache.commons.compress`** :
  troisième dépendance **optionnelle** (seule la voix kokoro en a besoin),
  absente de Gradle — à ajouter en même temps que sherpa si on la garde.
- **Pas de modèle dans l'APK ni dans le dépôt** : les poids vivent dans
  `filesDir/models` de l'appareil, téléchargés à la demande.
- **D6** (« Piper + onnxruntime-web, plutôt que sherpa-onnx ») concernait la
  chaîne **web** de la Phase 1 ; la chaîne **native Android** remet
  sherpa-onnx sur la table (Apache-2.0) — à réaffirmer explicitement quand
  tu répondras oui/non pour la voix.

---

### Sources externes (vérifiées le 8 décembre 2026)

- Releases sherpa-onnx v2.0.3 (poids des AAR/jars) :
  https://github.com/k2-fsa/sherpa-onnx/releases/tag/v2.0.3
- sherpa-onnx absent de Maven Central (upstream #3981, confirmation tierce) :
  https://github.com/k2-fsa/sherpa-onnx/issues/3981 ·
  https://github.com/Juloc/AniLingo/pull/370
- ONNX Runtime Android 1.23.0 = 28,6 Mo :
  https://mvnrepository.com/artifact/com.microsoft.onnxruntime/onnxruntime-android/1.23.0
- ONNX Runtime Android 1.32.0 (dernière, 14/11/2026) + poids/SHA-256 pinnés :
  https://mvnrepository.com/artifact/com.microsoft.onnxruntime/onnxruntime-android ·
  https://github.com/lawkitt/mdoc/pull/941
- Découpe arm64 de l'AAR sherpa observée par un tiers (49,4 → 12,5 Mio) :
  https://github.com/oiupoyt/DSH-Android/pull/1

---

## 5. Avancement du branchement (feu vert donné le 8 décembre)

**Étapes 1 à 7 livrées** (commits `61a44bf` puis `30b8d79`) :

- **Étape 1 — APK** : `com.microsoft.onnxruntime:onnxruntime-android:1.32.0`
  déclaré dans `androidApp` (`libs.versions.toml`), MIT, Maven Central.
  L'ancien moteur y accède déjà en réflexion — aucune ligne du moteur copié
  n'a changé. `Hd.supported()` trouve le runtime sans compilation forcée.
  Reste : la voix `kokoro-siwis` affiche « moteur absent » (sherpa-onnx
  non intégré — reste de l'étape 8 du plan ci-dessus).
- **Étape 2 — pont** : `VoixMoteur.kt` (expect) + `VoixMoteur.android.kt` +
  `VoixMoteur.jvm.kt` + `MoteurVoix.java` (même paquet que le moteur, pour
  appeler ses méthodes package). Un seul fil « voix-moteur » sérialise
  téléchargement / suppression / synthèse (comme l'ancienne app).
  Filets : catalogue, synthèse, téléchargement et suppression attrapent
  `Throwable` — le menu dégrade (catalogue vide, bouche simulée), jamais
  de crash ; la CancellationException d'un changement de menu pendant la
  synthèse est relancée (pas de faux message).
- **Étape 3 — menu Voix** : `Menu.Voix` n'est plus inerte. Le panneau
  montre la ligne « ONNX Runtime présent · synthèse hors ligne. » (ou
  l'absence en rouge), les 12 voix avec état (installée / à télécharger /
  en cours), taille exacte, empreinte SHA-256 (16 premiers caractères),
  attribution, téléchargement avec barre de progression et messages
  d'erreur, suppression, choix (« Utiliser ») et « Retirer ». Aucun
  téléchargement au lancement — tout part d'un clic.
- **Étape 4 — Lire / Enregistrer** : la voix choisie déclenche la synthèse
  hors du thread UI (progression « Synthèse en cours (k/n) ») puis
  `EtatAudio.chargerSynthese` — bouche, gestes, sous-titre, progression et
  export utilisent la piste comme une piste importée. Texte inchangé +
  même voix → pas de ré-inférence (clé « voix|texte »). Échec →
  « Synthèse impossible : … Lecture simulée. » (Lire) ou « … Export sans
  voix. » (Enregistrer, qui part quand même). Sans voix → comportement
  précédent strictement identique (message « Pas de voix : bouche
  simulée … » conservé pour le banc). Sans piste et avec un texte,
  Enregistrer synthétise d'abord.
- **Étape 5 — polices** : `Refs.java` exigeait `jetbrains-mono.ttf`
  (absent de l'APK : le menu Voix aurait levé à l'ouverture) — police
  ajoutée (OFL, JetBrains Mono v2.304, 273 900 octets) avec son
  `OFL-JetBrainsMono.txt` en assets.
- **Étape 6 — tests** : section « Menu Voix » au banc émulateur (clic par
  l'action OnClick : l'icône « Voix » est hors écran en paysage, le tap au
  centre du nœud ne l'atteignait pas — premier échec `48132821104`
  corrigé) ; 4 tests JVM dans `VoixMoteurTest.kt` (pont absent sur
  desktop, marqueurs de piste synthétisée, clé rejetée si texte changé).
- **Étape 7 — CI** : **verte sur `48135731380` (`30b8d79`) — tous les
  jobs** : APK Android, tests JVM, Linux, Windows, captura d'écran,
  banc émulateur (section « Menu Voix » incluse) et publication dans la
  version « squelette » (APK 175 907 184 octets, taille vérifiée après
  dépôt). Le banc prouve au passage `Hd.supported() == true` dans l'APK
  (la ligne « ONNX Runtime présent » n'apparaît que si la classe
  `ai.onnxruntime.OrtEnvironment` est trouvée). Premier essai
  `48132821104` en échec sur le clic de l'icône « Voix » hors écran —
  corrigé (voir étape 6). Reste : **essai manuel sur Redmi** — choix
  d'une voix, téléchargement réel (taille + SHA-256), « Lire » avec la
  voix, export avec piste audio réelle, mémoire et chaleur.

**Non modifié, jamais** : `Hd`, `VoicePacks`, `Pcm`, `SpeechPlan`,
`VoiceRender`, `Project`, `Refs`, `ParoleSimulee` (copie intacte).
