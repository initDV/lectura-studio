# Choix de technologie — comparatif

> Objectif : viser **Android, Windows et Linux** avec **un seul projet** si possible, entièrement hors ligne, avec un **export vidéo de qualité**.
> Dernière mise à jour : 4 décembre 2026 · Phase 0 · Statut : proposition à valider.

---

## Comment lire ce document

Trois familles sont comparées, plus une quatrième en bonus :

- **A. Technologies web enveloppées** — on écrit l'application en HTML/CSS/JavaScript, puis on l'« emballe » dans une coquille native pour chaque système.
- **B. Moteur de jeu** — le logiciel est un projet de jeu vidéo (Godot), qui exporte pour Android, Windows et Linux.
- **C. Applications natives séparées** — un vrai programme par système (Java/Kotlin sur Android, C++/Qt sur Linux et Windows).
- **D. Bonus — code partagé non-web** — un langage unique compilé pour les trois systèmes (Kotlin Multiplatform / Compose Multiplatform).

Chaque famille est notée sur les huit critères que tu as demandés. Les notes vont de ⭐ (mauvais) à ⭐⭐⭐⭐⭐ (excellent) **pour ton contexte précis** — une personne seule, sans formation de développeur, avec des agents, sur du matériel modeste.

Un mot de vocabulaire utile avant de commencer :

| Terme | Traduction simple |
|---|---|
| **WebView** | Le moteur de navigateur intégré au système (Chrome sur Android, WebView2 sur Windows, WebKit sur Linux). Une application web enveloppée s'affiche dedans. |
| **Chromium** | Le moteur de Chrome/Edge. Le plus complet pour l'audio et la vidéo. |
| **WebCodecs** | L'API qui donne accès aux encodeurs vidéo du navigateur, image par image. C'est ce qui permet d'exporter une vraie vidéo depuis du JavaScript. |
| **MediaRecorder** | L'API d'enregistrement « simple » du navigateur. Facile, mais peu fiable hors Chromium. |
| **MP4 / H.264 / AAC** | Le format de fichier et les deux codecs attendus par TikTok, YouTube et Shorts. |
| **ONNX** | Un format de modèle d'intelligence artificielle (ici : la voix). Un « moteur » (ONNX Runtime) l'exécute hors ligne. |
| **Encodeur matériel** | Puce du téléphone ou de la carte graphique dédiée à l'encodage vidéo. Rapide et économe en batterie. |

---

## A. Technologies web enveloppées

L'interface, les animations et le moteur de lecture sont écrits **une fois** en web. Trois façons de l'emballer :

| Variante | Bureau (Windows, Linux) | Android | Poids indicatif |
|---|---|---|---|
| **A1. Tauri** | Coquille Rust + WebView **du système** (WebView2 sur Windows, WebKitGTK sur Linux) | Coquille Rust + WebView Android (Chromium) | 10 à 40 Mo + modèles de voix |
| **A2. Electron** | Chromium **embarqué** (rendu garanti identique partout) | *non pris en charge* → il faut Capacitor à côté | 150 à 250 Mo |
| **A3. Capacitor** (pour Android) | — | Coquille + WebView Android + pont natif | 8 à 20 Mo + modèles de voix |

*En pratique : A1 couvre Windows, Linux et Android avec un seul projet. A2 exige deux piles techniques (Electron pour le bureau, Capacitor pour Android).*

### Avantages

- **Un seul code source** pour les trois systèmes : une fonctionnalité écrite une fois, testée une fois.
- **Héritage direct de l'ancien projet Lectura** : JavaScript, personnages SVG, moteur de synchronisation texte ↔ son, voix ONNX via `onnxruntime-web`, format `.lectura`. C'est de très loin la famille qui réutilise le plus l'existant.
- **Les agents sont les plus à l'aise ici** : le web est le domaine le mieux documenté, les erreurs sont lisibles dans la console, les tests se lancent en une commande.
- **L'interface de montage est facile** : chronologie, glisser-déposer, panneaux, tout existe déjà en CSS et en bibliothèques libres.
- **Les sous-titres et le texte sont natifs** : rendu de texte, polices, accessibilité, zoom, tout est gratuit.
- **Tauri produit des binaires légers** (une dizaine de Mo) et des paquets `.deb`, `.AppImage`, `.msi`, `.apk`.
- **Mise à jour du rendu sans recompiler** : c'est le WebView du système qui évolue.

### Inconvénients

- **Le WebView n'est pas le même partout**, et c'est le cœur du problème : WebView2 (Windows) et WebView Android sont des Chromium récents et complets ; **WebKitGTK (Linux) est en retard** sur l'audio et la vidéo.
- Sur Linux, `MediaRecorder` peut n'avoir **aucun format disponible** selon la version de WebKitGTK et les greffons GStreamer installés ; les fichiers produits peuvent manquer de métadonnées de durée et être illisibles par le lecteur intégré.
- **WebCodecs** (le bon outil pour exporter) est complet sur Chrome/Edge 94+, Firefox 130+ (bureau seulement), Safari 26+, mais **Firefox Android ne l'a pas** — sans importance ici puisque Tauri n'utilise pas Firefox.
- **Le rendu peut varier** entre les trois systèmes (polices, anticrénelage, gestion des couleurs). Une même vidéo ne sera pas identique au pixel près.
- **L'encodage est délégué à la machine** : sur un vieux téléphone ou un Linux sans encodeur matériel, l'export peut être lent.
- **Le son AAC n'est pas garanti** : les encodeurs du navigateur n'incluent pas l'AAC partout (absent en Firefox et sur Linux de bureau). Or TikTok attend un MP4 avec H.264 + AAC. Le son devra donc soit être encodé par un outil natif, soit sortir en Opus (accepté par YouTube, pas garanti sur TikTok).
- **Tauri sur Android est plus jeune** que Tauri sur bureau : certains greffons mobiles sont récents, et la documentation Android est moins fournie. C'est là que Capacitor peut servir de repli.
- **A2 (Electron) pèse lourd** et n'a pas de chemin Android : une deuxième pile à maintenir.

### Difficulté pour une personne seule avec des agents

⭐⭐⭐⭐⭐ **La plus faible.** C'est la famille où un agent produit du code correct du premier coup le plus souvent, où l'erreur est explicite, et où le prototype peut se faire dans un simple navigateur avant même d'emballer quoi que ce soit.

### Qualité de l'export vidéo

⭐⭐⭐⭐ **Très bonne si l'on encode en H.264 via WebCodecs** et que l'on écrit soi-même le conteneur MP4 (bibliothèques libres telles que `mp4-muxer` ou `mediabunny`). Qualité identique à un encodeur logiciel classique, 1080 × 1920 à 30 images/s sans difficulté.
⭐⭐ **Médiocre si l'on se contente de `MediaRecorder`** : format WebM sur Linux, métadonnées manquantes, synchronisation approximative.
⭐⭐⭐⭐⭐ **Sur Android**, si le WebView est récent, l'encodeur matériel est accessible et l'export est rapide.

### Fonctionnement hors ligne

⭐⭐⭐⭐⭐ Excellent. Une application enveloppée est installée : elle n'a besoin d'aucun réseau. C'était déjà le contrat de l'ancien Lectura.

### Voix de synthèse locale

⭐⭐⭐⭐ Très bonne. Deux voies :

1. **ONNX Runtime Web** + modèles Piper ou Kokoro embarqués — exactement ce que fait déjà l'ancien projet (voix Siwis, Tom, Estelle, Gilles…). Le modèle pèse 20 à 130 Mo selon la voix.
2. **Passer par du code natif** via la coquille Tauri (Rust) ou un greffon Capacitor : le moteur `sherpa-onnx` (Apache-2.0) tourne alors à pleine vitesse au lieu de tourner dans le navigateur.

Réserves : le Web Speech API du système n'est pas embarquable et dépend des voix installées par l'utilisateur ; sur Android, il faut installer les données de la voix française dans les réglages du téléphone.

### Taille de l'application

⭐⭐⭐⭐ 10 à 40 Mo (Tauri) ou 8 à 20 Mo (Capacitor), plus 20 à 130 Mo de modèles de voix — ces derniers n'étant souvent pas dans l'installateur mais téléchargés à la première utilisation, puis conservés.
⚠️ Electron : 150 à 250 Mo, ce qui contredit la contrainte de matériel modeste.

### Risques

| Risque | Gravité | Parade |
|---|---|---|
| **WebKitGTK incapable d'exporter correctement sur Linux** | Élevée — c'est le point qui peut faire tomber toute la famille | Mesurer **dès la Phase 1** sur les trois systèmes ; prévoir un plan B : encodeur natif en « sidecar » lancé par Tauri (ffmpeg ou `openh264`) |
| Écart de rendu entre systèmes | Moyenne | Accepter la différence, ou rendre dans un canevas puis encoder ce canevas |
| Export lent sur téléphone d'entrée de gamme | Moyenne | Exporter en 720p / 30 i/s par défaut sur mobile, 1080p sur ordinateur |
| **AAC impossible dans le navigateur sur Linux** | Moyenne | Encoder le son en Opus, ou passer par l'encodeur natif en sidecar (ffmpeg) pour produire un MP4 conforme |
| Complexité de la coquille Tauri (Rust, compilation) | Moyenne | La coquille reste mince ; les agents gèrent bien le Rust d'empaquetage, la logique reste en web |
| Dépendance à l'écosystème npm | Faible | Versions figées, licences vérifiées à chaque ajout |

---

## B. Moteur de jeu (Godot 4)

Godot 4.6 est sorti le 26 janvier 2026 (4.7 depuis juin 2026). C'est un moteur 2D/3D gratuit, en GDScript, qui exporte pour Windows, Linux, Android et Web depuis un seul projet.

### Avantages

- **Un seul projet pour les trois systèmes**, avec un vrai éditeur visuel : scènes, nœuds, animation, caméra, particules — tout ce qui sert aux hologrammes, aux schémas et à la mise en scène.
- **Rendu 2D/3D identique partout** (même moteur graphique), et animations fluides à 60 i/s.
- **Le « mode Movie Maker » enregistre image par image**, à cadence fixe, sans dépendre de la puissance de la machine : la vidéo ne saute jamais une image.
- **Excellent pour la partie « scène »** : caméra, profondeur, éclairage, transitions, effets.
- **Exécutables natifs légers** (30 à 70 Mo) et APK Android correct.
- Communauté nombreuse, documentation de qualité, beaucoup d'exemples.

### Inconvénients

- **L'export vidéo n'est pas prévu pour l'utilisateur final** : la documentation de Godot indique explicitement que le mode Movie Maker « n'est pas conçu pour que les utilisateurs enregistrent pendant qu'ils jouent ». Il faut lancer le projet en ligne de commande avec `--write-movie`, et **quitter le moteur pour arrêter l'enregistrement**.
- **Les formats de sortie natifs sont AVI/MJPEG, OGV/Theora et PNG+WAV** : aucun n'est accepté directement par TikTok, YouTube ou Shorts. Il faut **convertir en MP4/H.264 hors du moteur**.
- **FFmpeg est sous licence GPL** si l'on active les encodeurs qui vont avec (x264) : l'inclure peut contaminer la licence du projet. Les alternatives sont d'appeler un ffmpeg installé à part, de payer une licence de codec, ou d'écrire son propre `MovieWriter` en GDExtension (C++) — un travail conséquent.
- **Un APK qui appelle un exécutable externe est difficile** : sur Android, on ne lance pas ffmpeg aussi simplement que sur un ordinateur.
- **Écrire une interface de montage dans un moteur de jeu est pénible** : champs de texte, curseurs, listes, glisser-déposer, zoom — tout est à recréer. Le moteur brille pour la scène, pas pour les formulaires.
- **Raréfaction des compétences** : GDScript est un langage de niche ; les agents y sont moins fiables qu'en JavaScript, et la documentation hors ligne est moins riche.
- **Binaire de développement lourd** (l'éditeur pèse plusieurs centaines de Mo) — anecdotique si l'on a de la place, mais à savoir.

### Difficulté pour une personne seule avec des agents

⭐⭐⭐ **Moyenne.** Le moteur fait beaucoup de choses seul (animation, scène, export multiplateforme), mais il faudra mettre les mains dans du C++ (GDExtension) pour l'export MP4 — la partie la plus dure du projet se retrouve alors dans sa partie la moins accessible.

### Qualité de l'export vidéo

⭐⭐⭐⭐ **Excellente en qualité d'image** (aucune image perdue), ⭐⭐ **en praticité** (AVI ou séquence PNG à reconvertir). Une vidéo de 60 s en PNG pèse plusieurs gigaoctets avant conversion.
Sur Android, l'export utilisateur est le point faible : le mode Movie Maker est prévu pour le développement, pas pour le produit fini.

### Fonctionnement hors ligne

⭐⭐⭐⭐⭐ Excellent. Un jeu installé fonctionne hors ligne et les modèles de voix se placent dans les ressources.

### Voix de synthèse locale

⭐⭐⭐ Possible via des extensions (`godot-sherpa-onnx`, appels natifs). Le mode Movie Maker enregistre de l'audio, mais **on ne l'entend pas pendant l'enregistrement** (le son part directement dans le fichier). Il faut vérifier l'existence de greffons Android à jour avant de s'engager.

### Taille de l'application

⭐⭐⭐ 30 à 70 Mo pour l'exécutable, plus les modèles de voix. Correct, sans être exceptionnel.

### Risques

| Risque | Gravité | Parade |
|---|---|---|
| **Export MP4 utilisateur impossible ou très coûteux** (GPL, GDExtension, Android) | **Critique** — c'est la fonction centrale du produit | Faire de la Phase 1 un test d'export MP4 réel sur les trois systèmes, avant d'écrire autre chose |
| Interface de montage à réécrire entièrement | Élevée | Accepter une interface moins riche, ou mélanger Godot + interface web |
| Compétences et aide des agents plus faibles en GDScript / C++ | Moyenne | Prévoir plus de temps, des tests plus nombreux |
| Dépendance à un moteur unique (Godot) | Faible | Godot est libre et pérenne |

---

## C. Applications natives séparées

Trois programmes distincts :

- **Android** : Java ou Kotlin, rendu par `Canvas`/`View` ou Jetpack Compose ; voix par `sherpa-onnx` (AAR Android) ; vidéo par `MediaCodec` + `MediaMuxer` (encodeur matériel, MP4 direct).
- **Windows et Linux** : C++ ou Rust, interface Qt 6 ; rendu par Qt Quick/QML ; vidéo par ffmpeg ou GStreamer ; voix par `sherpa-onnx`.

### Avantages

- **La meilleure qualité d'export possible**, et de loin : `MediaCodec` encode en H.264 avec la puce du téléphone, vite et sans chauffer ; sur ordinateur, ffmpeg fait ce qu'il veut.
- **Performance et taille optimales** : l'application ne traîne pas de navigateur.
- **Contrôle total** : accès au système de fichiers, aux notifications, au partage Android, aux codecs du système.
- **Aucune surprise de WebView** : ce qui marche sur une machine marche sur toutes les mêmes machines.
- **Cohérent avec l'existant Android** de l'ancien projet, déjà natif Java (`io.github.initdv.lectura`).

### Inconvénients

- **Trois codes à maintenir** : chaque fonctionnalité se fait trois fois, chaque bug se corrige trois fois. Pour une personne seule, c'est le facteur limitant.
- **Qt Quick/QML et Java Android n'ont presque rien en commun** : ni le langage, ni les composants d'interface, ni les tests.
- **La licence de Qt** mérite une vérification (LGPL : liaison dynamique et obligation de fournir les sources du Qt modifié ; usage commercial possible sous conditions).
- **FFmpeg en GPL** pose la même question de licence que pour Godot.
- **Les agents sont moins efficaces** : trois chaînes de compilation, trois façon de déboguer, des erreurs en C++ souvent cryptiques.
- **Il faut un environnement de compilation Android** (SDK, NDK) et un environnement desktop, en plus.

### Difficulté pour une personne seule avec des agents

⭐⭐ **La plus élevée.** Chaque écran existe en trois exemplaires. C'est la voie des équipes, pas d'une personne seule.

### Qualité de l'export vidéo

⭐⭐⭐⭐⭐ **La meilleure.** H.264 matériel sur Android, réglages fins sur ordinateur.

### Fonctionnement hors ligne

⭐⭐⭐⭐⭐ Excellent, par construction.

### Voix de synthèse locale

⭐⭐⭐⭐⭐ Excellente : `sherpa-onnx` fournit des binaires pour Android, Windows et Linux, avec des voix Piper françaises (Siwis, Tom) sous licence libre par voix.

### Taille de l'application

⭐⭐⭐⭐ Android : 10 à 25 Mo. Desktop : 30 à 60 Mo. Très bon.

### Risques

| Risque | Gravité | Parade |
|---|---|---|
| **Charge de travail × 3** | **Critique** pour une personne seule | Réduire à Android + Linux seulement, et reporter Windows |
| Compilation croisée et signatures Android | Moyenne | Automatiser tôt (CI), documenter chaque étape |
| Licences (Qt LGPL, ffmpeg GPL) | Moyenne | Choisir des encodeurs libres de contrainte (OpenH264, encodeurs du système) |
| Compétences C++/Java à maintenir par une seule personne | Élevée | Se limiter à une interface simple, privilégier Qt Quick (QML, proche du web) |

---

## D. Bonus — Code partagé non-web : Compose Multiplatform (Kotlin)

Un seul code Kotlin, **une seule interface**, compilée pour Android (Jetpack Compose) et bureau Windows/Linux (JVM + Skia). JetBrains le déclare **stable en production** pour Android, iOS et bureau.

### Avantages

- **Un seul projet, un seul langage, une seule interface** — le rêve de la section « un seul projet si possible ».
- Rendu graphique identique partout (même moteur Skia que Chrome pour le dessin).
- Android natif de fait (accès complet aux API), donc `MediaCodec` accessible pour l'export.
- Beaucoup d'exemples récents et un écosystème qui a mûri en 2025-2026 (Sony, Booking l'utilisent en production).

### Inconvénients

- **Aucun héritage de l'ancien projet** (JavaScript) : tout est à réécrire.
- **Pas de version web** : impossible de faire un prototype dans un navigateur, et l'assistance des agents est moins bonne qu'en JavaScript.
- L'export vidéo reste à écrire séparément sur Android (MediaCodec) et sur bureau (ffmpeg ou FFMpegKitNext).
- L'outillage Kotlin sur Linux a progressé, mais reste plus lourd qu'un `npm run dev`.
- Courbe d'apprentissage réelle : coroutines, Gradle, gestion des dépendances multiplateformes.

### Difficulté pour une personne seule avec des agents

⭐⭐⭐ **Moyenne.** Un seul projet (bien), mais un écosystème plus exigeant et sans filet de sécurité côté web.

### Qualité de l'export vidéo

⭐⭐⭐⭐ Bonne sur Android (MediaCodec), ⭐⭐⭐ sur bureau (à implémenter).

### Fonctionnement hors ligne

⭐⭐⭐⭐⭐ Excellent.

### Voix de synthèse locale

⭐⭐⭐⭐ `sherpa-onnx` dispose de liaisons Java/Kotlin (JVM et Android).

### Taille de l'application

⭐⭐⭐ Android 20 à 40 Mo, bureau 40 à 80 Mo (la machine virtuelle Java alourdit un peu).

### Risques

| Risque | Gravité | Parade |
|---|---|---|
| Réécriture complète, zéro réutilisation | Élevée | Faire une Phase 1 très courte pour valider avant d'investir |
| Écosystème plus difficile à piloter par agents | Moyenne | Écrire des tests et des scripts d'exécution très tôt |
| Export vidéo en double (Android + bureau) | Moyenne | Commencer par une seule cible |

---

## Tableau de synthèse

| Critère | A. Web enveloppée (Tauri / Capacitor) | B. Moteur de jeu (Godot 4) | C. Natif séparé | D. Compose Multiplatform |
|---|---|---|---|---|
| **Un seul projet pour les 3 systèmes** | Oui (Tauri) | Oui | Non (3 codes) | Oui |
| **Réutilisation de l'ancien Lectura** | ⭐⭐⭐⭐⭐ totale | ⭐ faible | ⭐⭐ partielle (Android) | ❌ nulle |
| **Avantages** | Un code, léger, interface facile, agents efficaces | Scène et effets excellents, un projet, aucun rendu perdu | Performance et export au top, contrôle total | Un seul langage et une seule interface, natif Android |
| **Inconvénients** | WebView Linux en retard, rendu variable | Export MP4 dans un moteur non prévu pour ça, interface de montage à réécrire | Trois codes à maintenir | Tout à réécrire, outillage lourd |
| **Difficulté (seul + agents)** | ⭐⭐⭐⭐⭐ la plus faible | ⭐⭐⭐ moyenne | ⭐⭐ la plus élevée | ⭐⭐⭐ moyenne |
| **Qualité de l'export vidéo** | ⭐⭐⭐⭐ (WebCodecs) / ⭐⭐ (MediaRecorder) | ⭐⭐⭐⭐ image, ⭐⭐ praticité | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐ |
| **Hors ligne** | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐⭐ |
| **Voix locale** | ⭐⭐⭐⭐ ONNX Web, ou native via la coquille | ⭐⭐⭐ greffons à vérifier | ⭐⭐⭐⭐⭐ | ⭐⭐⭐⭐ |
| **Taille de l'application** | 10–40 Mo (+ voix) | 30–70 Mo | 10–60 Mo | 20–80 Mo |
| **Risque principal** | WebKitGTK sur Linux | Export MP4 utilisateur | Charge × 3 | Réécriture totale |

---

## Recommandation argumentée

**Je recommande la famille A, dans une configuration précise : un cœur web unique, emballé par Tauri sur Windows et Linux, et par Tauri (ou Capacitor) sur Android — avec, en secours, un encodeur natif lancé par la coquille.**

Pourquoi :

1. **C'est la seule famille qui réutilise l'ancien projet.** Tes 43 personnages SVG, tes 10 voix françaises hors ligne, ton moteur de synchronisation texte ↔ son et ton format `.lectura` sont en JavaScript. En choisissant le web, une grande partie de ces années de travail rentre directement dans Studio. En choisissant Godot, le natif ou Kotlin, il faut tout refaire — et c'est le facteur qui décide de la réussite d'un projet mené par une seule personne.

2. **C'est la famille la plus rapide à mettre entre les mains d'agents.** Le web est le domaine où une erreur est la plus lisible, où les tests s'écrivent le plus vite et où une correction est la plus certaine. Concrètement : des phases plus courtes, moins de régressions, des rapports plus faciles à vérifier pour toi.

3. **L'interface d'un logiciel de montage est d'abord une interface.** Chronologie, panneaux, champs de texte, glisser-déposer, sous-titres : tout cela est simple en web, laborieux dans un moteur de jeu.

4. **L'export est le point sensible, et il est traitable.** En encodant en H.264 avec WebCodecs et en écrivant le conteneur MP4 nous-mêmes, la qualité est au niveau attendu. Et si WebKitGTK déçoit sur Linux — ce qui est un risque réel, documenté — la coquille Tauri peut lancer un encodeur natif en tâche de fond. L'interface reste web, l'encodage devient natif : le meilleur des deux sans doubler le code.

5. **La taille et le hors ligne sont conformes aux contraintes** : une dizaine de Mo, aucun réseau, aucun compte.

**Ce qu'il faut accepter en échange** : un risque technique sur Linux qui doit être levé **avant** tout développement, un rendu qui ne sera pas identique au pixel près entre les systèmes, et une dépendance à l'écosystème npm qu'il faudra surveiller (licences, versions).

**La première décision de la Phase 1 doit donc être une mesure, pas une promesse** : la même page web, chargée dans les trois enveloppes, doit produire une vidéo MP4 de 5 secondes, ouverte et vérifiée. Si elle y arrive sur les trois, la voie est confirmée. Sinon, on active le plan de secours (encodeur natif en sidecar, ou repli sur la famille D).

---

## Alternative

**Si la priorité est la scène** — hologrammes, schémas animés, caméra, effets visuels, profondeur — plutôt que la réutilisation de l'existant, alors **B (Godot 4)** devient le meilleur choix : il produit ces images mieux et plus vite que du web, et le mode Movie Maker garantit qu'aucune image n'est perdue.

**Conditions à remplir avant de s'engager** :
1. un test d'export MP4 de bout en bout, lancé par un utilisateur, sur Windows, Linux **et** Android, avec une solution de licence propre (ffmpeg appelé à part, ou encodeur système) ;
2. une décision assumée sur l'interface de montage : plus austère, ou scindée en deux (Godot pour la scène + page web pour les formulaires).

**Deuxième alternative**, si tu veux purement et simplement un seul langage et une seule interface avec une qualité native : **D (Compose Multiplatform)**, à condition d'accepter de repartir de zéro côté code.

**Troisième alternative**, si Android est le seul vrai marché au départ : **C réduite à Android**, en Java (continuité avec l'ancien projet), puis Windows/Linux plus tard. C'est la voie la plus rapide vers un APK solide, au prix d'un deuxième projet plus tard.

---

## Ce que je te demande de décider

Tu n'as pas à choisir tout de suite en détail. Il suffit de dire laquelle de ces trois phrases est la tienne :

- **« Je veux réutiliser l'ancien Lectura et aller vite »** → famille **A**, telle que recommandée.
- **« Je veux la plus belle scène possible, quitte à réécrire »** → famille **B**, Godot.
- **« Je veux le plus fiable et le plus natif, même si c'est plus long »** → famille **C** ou **D**.

Tant que ce choix n'est pas fait, la Partie 1 de la Phase 1 (la mesure technique) est écrite pour être **portable** : elle mesurera la faisabilité de la famille A **et** de la famille B sur ta machine, afin que ta décision repose sur des chiffres et non sur des opinions.

---

## Sources techniques vérifiées (décembre 2026)

- MDN / caniuse, `VideoEncoder` et WebCodecs : Chrome/Edge 94+, Firefox 130+ (bureau), Safari 26+ (vidéo depuis 16.4, audio depuis 26) ; **Firefox Android : non supporté**.
- `tauri-apps/tauri` — tickets #14656 (MediaRecorder WebM illisible sous WebKitGTK) et #15472 (lecture de vidéos locales sous Linux) ; la documentation Tauri confirme WebKitGTK sur Linux.
- Godot — documentation `MovieWriter` : sorties AVI/MJPEG, OGV/Theora, PNG+WAV ; « non conçu pour que les utilisateurs enregistrent pendant qu'ils jouent ».
- Godot 4.6 : publié le 26 janvier 2026 ; 4.7 en juin 2026.
- FFmpegKit : retiré le 6 janvier 2025, archivé, binaires supprimés ; continuation FFmpegKitNext depuis juillet 2026.
- Piper : dépôt d'origine MIT archivé en octobre 2025 ; version maintenue `OHF-Voice/piper1-gpl` sous **GPL-3.0**. Voix françaises `fr_FR-siwis-medium` et `fr_FR-tom-medium`.
- Kokoro-82M : Apache-2.0 ; `sherpa-onnx` : Apache-2.0, binaires Android/Windows/Linux.
- Compose Multiplatform : stable pour Android, iOS et bureau (web en bêta).
