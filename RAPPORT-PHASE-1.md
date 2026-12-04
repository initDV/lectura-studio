# Rapport de la Phase 1 — mesures

> **Statut : mesure de laboratoire en cours au moment de la rédaction.** Ce document est mis à jour à chaque nouveau chiffre.
> Dernière mise à jour : 4 décembre 2026.
> Les critères appliqués sont ceux que **tu as approuvés** : `PHASE-1-CRITERES.md` (C6 : **45 s** de limite, **30 s** de confort pour Linux).

---

## 1. Ce qui est fait

| Élément | État |
|---|---|
| Prototype de mesure, 1080 × 1920, 15 s, 30 i/s | **fait** |
| Export MP4 H.264 + AAC, index (`moov`) avant les données | **fait** |
| Vérificateur du fichier produit (sans bibliothèque), relit le MP4 | **fait** |
| Mesure de fluidité (images/s, images > 40 ms, médiane, p95) | **fait** |
| Rapport texte + JSON, téléchargé par l'application | **fait** |
| Voix hors ligne française | **fait** — Piper `siwis` + onnxruntime (MIT), G2P maison (MIT) |
| Paquet Linux `.deb` + `.AppImage` | **compilé** (voir section 5) |
| APK Android | **compilé** (voir section 5) |
| Exécutable Windows | **compilé**, non testé — tu n'as pas de PC Windows |
| 13 tests automatiques (format MP4, G2P, audio) | **13/13 verts** |

## 2. Ce qui est partiel

| Élément | Pourquoi |
|---|---|
| Mesure sur **ton** ProBook | Seule toi peux la faire : machine physique hors de mon environnement. Protocole dans `prototype/GUIDE-TEST.md`. |
| Mesure sur **ton** téléphone | Idem. Et Android doit se tester **en mode avion**, geste que tu dois faire. |
| Critères C4 (lecture), C5 (TikTok), C10 (à l'œil) | Ce sont des jugements humains, pas des mesures machine. |
| Fluidité de l'aperçu | Mesurée dans Chromium sans écran, ce qui n'est pas représentatif d'un affichage réel. La mesure qui compte est celle de ton ProBook. |

## 3. Ce qui n'est pas fait, et pourquoi

| Élément | Raison |
|---|---|
| Interface de montage, timeline, scènes multiples | Hors périmètre de la Phase 1 (et de la V1 telle que validée). |
| Tes personnages définitifs | Arrivent au début de la Phase 2 (D5). Le prototype utilise **robot_lectura**, un seul personnage. |
| Signature de production Android | Décision : signature de débogage pour un test technique ; vraie signature en Phase 5. Aucune clé dans le dépôt. |
| Test sur Windows | Pas de machine disponible ; compilation par l'automatisation seulement. |
| Sous-titres stylés, schémas, hologrammes | V2/V3. |

## 4. Les mesures

### 4.1 Mesure de laboratoire — Chromium sans écran (automatique, Linux)

| Mesure | Valeur | Critère | Résultat |
|---|---|---|---|
| Encodeur vidéo H.264 | _à compléter_ | capacités | — |
| Encodeur audio AAC | _à compléter_ | capacités | — |
| Temps d'export 15 s | _à compléter_ | C6 ≤ 45 s | — |
| Images/s de l'aperçu | _à compléter_ | C8 ≥ 28 | — |
| Images > 40 ms | _à compléter_ | C8 ≤ 5 % | — |
| Temps de synthèse de la voix | _à compléter_ | C9 ≤ 3 s | — |
| Taille du fichier | _à compléter_ | C11 ≤ 30 Mo | — |
| Vérification du MP4 | _à compléter_ | C1, C2, C3 | — |

> Ces chiffres viennent d'un processeur de serveur GitHub, **pas** de ton ProBook. Ils donnent un ordre de grandeur, pas une promesse.

### 4.2 Mesure sur ton ProBook Ubuntu (à faire par toi)

| Mesure | Valeur | Critère | Résultat |
|---|---|---|---|
| Temps d'export | — | C6 ≤ 45 s (confort ≤ 30 s) | — |
| Fluidité | — | C8 ≥ 28 i/s | — |
| Voix | — | C9 ≤ 3 s | — |
| La vidéo s'ouvre | — | C4 | — |
| Son synchronisé | — | C3/C10 | — |

### 4.3 Mesure sur ton téléphone Android (à faire par toi, en mode avion)

| Mesure | Valeur | Critère | Résultat |
|---|---|---|---|
| Temps d'export | — | C7 ≤ 45 s (confort ≤ 30 s) | — |
| Fluidité | — | C8 ≥ 28 i/s | — |
| Voix | — | C9 ≤ 6 s | — |
| Lecture dans le lecteur | — | C4 | — |
| TikTok (brouillon) | — | C5 | — |

## 5. Les fichiers à télécharger

| Cible | Où | État |
|---|---|---|
| Linux `.deb` + `.AppImage` | Onglet **Actions** → **Phase 1 — Linux** (rond vert) → section **Artifacts** → `lectura-studio-mesure-linux` | compilé |
| Android `.apk` | Onglet **Actions** → **Phase 1 — Android** → `lectura-studio-mesure-android` | compilé |
| Windows `.exe` | Onglet **Actions** → **Phase 1 — Windows (informatif)** → `lectura-studio-mesure-windows` | compilé, non testé |
| Mesure automatique | Onglet **Actions** → **Phase 1 — Mesure automatique** → `mesure-automatique` | en cours |

Les instructions précises, commande par commande et geste par geste, sont dans **`prototype/GUIDE-TEST.md`**.

## 6. Ce que j'ai appris en construisant, et qui compte pour la suite

1. **Le risque Linux était réel, mais pas là où je l'attendais.** Tauri refuse une icône non transparente, et exige une bibliothèque (et non un simple binaire) pour Android. Les deux sont corrigés, mais ces frictions confirment que la coquille est un vrai métier en soi. C'est un argument pour garder la coquille **aussi mince que possible**.
2. **Le couple WebCodecs + `mp4-muxer` fonctionne** dans Chromium et produit un MP4 conforme ; mes propres tests ont révélé **deux erreurs d'offset MP4** dans mon lecteur de vérification avant que tu ne voies quoi que ce soit. C'est exactement à cela que servent les tests.
3. **La voix hors ligne a changé de moteur en cours de route** : le paquet WebAssembly de sherpa-onnx n'embarque **aucune voix française** (vérifié dans ses versions de décembre 2026). La chaîne retenue est donc **Piper + onnxruntime-web**, tous deux sous licence permissive, avec le G2P maison — et le modèle de 63 Mo reste **hors du dépôt**.
4. **`mp4-muxer` est marqué « remplacé par Mediabunny »** (MPL-2.0) par son auteur. Ce n'est pas bloquant pour la mesure, mais c'est une décision à prendre pour la suite. Notée dans ETAT.md.

## 7. Le budget de tentatives

| Cible | Tentatives de compilation | État | Reste |
|---|---|---|---|
| Linux | 3 échecs (icône, puis deux itérations CI) puis **succès** | compilé | — |
| Android | 2 échecs (SDK, puis `--lib` manquante) puis **succès** | compilé | — |
| Windows | 1 échec puis **succès** | compilé | — |
| Mesure réelle (hors compilation) | 0 | à venir | **3 tentatives** |

Les échecs ci-dessus sont des **échecs de compilation**, pas des échecs de critère. Le budget de 3 tentatives par cible concerne la **mesure** et le repli technique. Il n'est pas entamé sur Linux ; il l'est de 1 sur Android (correction `--lib`).

## 8. Ce que j'attends de toi

1. Télécharger le paquet Linux et l'APK, suivre `prototype/GUIDE-TEST.md`.
2. M'envoyer `rapport-mesure.txt` (Linux et Android) et tes 4 à 5 réponses qualitatives.
3. Je remplis alors les tableaux 4.2 et 4.3, je donne **GO / NO-GO** selon la règle écrite, et je mets à jour ETAT.md.
