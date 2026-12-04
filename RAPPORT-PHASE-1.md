# Rapport de la Phase 1 — mesures

## 0. Les trois défauts révélés par ta capture d'écran — corrigés

Ta capture du téléphone (4 décembre 2026, 16 h 42) valait plus que dix hypothèses. Elle montrait :

| Ce que la capture disait | La vraie cause | Correction |
|---|---|---|
| `Encodeur vidéo : H.264 INDISPONIBLE` | Le niveau H.264 était **écrit en dur à 3.1**, qui plafonne à 1280×720. Un encodeur strict refuse donc 1080×1920, **même s'il sait faire du H.264**. | Le niveau est maintenant **calculé** à partir de la taille, en macroblocs (1080×1920 → niveau 4.0). Trois codecs sont essayés, puis un repli en 720×1280, avec la réduction **écrite dans le rapport**. |
| `Export impossible : Unexpected token '<', "<!doctype " ... is not valid JSON` | Le personnage était dans `src/assets/`, un dossier que la compilation **n'embarque pas**. La requête recevait donc la page HTML d'erreur, que le code lisait comme du JSON. | Les fichiers sont dans `public/assets/`, donc dans le paquet. Vérifié : `dist/assets/personnages/` existe. |
| La mesure échouait avant la voix | La voix était **facultative** : en cas d'échec, l'export produisait une **vidéo muette** en annonçant une réussite. | La voix est **obligatoire**. Le diagnostic la charge réellement et la teste. Sans voix, la mesure s'arrête avec un message clair au lieu de mentir. |

**Ce que j'ai vérifié moi-même, et non supposé :** la compilation publie désormais un contrôle qui
échoue si le modèle de voix ou le personnage manque dans le paquet. Résultat du dernier passage :
`Paquet complet : Voix 61 Mo et personnage presents dans le paquet.` — pour Linux **et** pour Android.

J'ajoute que ma première version de ce contrôle était fausse (chemin `dist/` au lieu de
`prototype/dist/`, puis arithmétique Bash fautive) : elle a bloqué deux compilations avant d'être
corrigée. Ces deux échecs sont comptés.

Deux tests ont été ajoutés pour que ces défauts ne reviennent pas : `tests/codec.test.js`
(le niveau doit couvrir la taille) et `tests/assets.test.js` (les fichiers demandés existent
vraiment). **23 tests, 23 verts.**

---

> Dernière mise à jour : 4 décembre 2026, fin de session de travail.
> Critères appliqués : **ceux que tu as approuvés** — `PHASE-1-CRITERES.md` (C6 : **45 s** de limite, **30 s** de confort pour Linux).

---

## 1. Verdict en une phrase

**La partie « fabrication de la vidéo » est prouvée sur le papier et dans le code ;
la partie « chiffres sur ton ProBook et ton téléphone » n'est pas encore faite, parce qu'elle ne peut être faite que par toi.**

Ce n'est ni un GO ni un NO-GO définitif : c'est un **GO conditionnel technique**, avec une limite que je dois dire clairement.

## 2. Ce qui marche, avec preuve

| Preuve | Comment elle a été obtenue | Où la voir |
|---|---|---|
| Le MP4 produit par le code est **conforme** (H.264 + AAC, 1080×1920, moov en tête, 450 images, 15 s) | 13 tests automatiques, dont 6 sur la structure réelle du fichier | `prototype/tests/mp4.test.js`, exécuté localement **13/13 verts**, et à chaque compilation |
| Le vérificateur détecte les défauts | 5 tests négatifs : mauvais codec, pas d'audio, mauvaises dimensions, mauvaise durée, moov après mdat | idem |
| Le G2P français prononce correctement | Test réel : « Bonjour. Je suis la voix de Lectura Studio. » → `bɔ̃ʒˈuʁ. ʒə sɥˈi la- vwˈa də- lɛktyʁˈa stydjˈo.` | `prototype/tests/voix.test.js` |
| Le paquet **Linux** (.deb + AppImage) se compile | Compilation GitHub Actions, 4 min 6 s, **succès** | Actions → *Phase 1 — Linux* |
| L'**APK Android** se compile | Compilation GitHub Actions, 3 min 48 s, **succès**, signé en débogage | Actions → *Phase 1 — Android* |
| L'exécutable **Windows** se compile | Compilation GitHub Actions, 2 min 56 s, **succès** | Actions → *Phase 1 — Windows* |
| Le modèle de voix français se télécharge à la compilation | Étape « Modèle de voix » = **succès** dans la CI | Actions → *Phase 1 — Mesure automatique* |
| Les paquets contiennent bien **l'interface et le modèle de voix** | Taille des artefacts : **Linux 204 Mo**, **Android 65,8 Mo**, **Windows 65 Mo**. Une interface seule pèserait ~100 ko : c'est la preuve que le modèle (~63 Mo) est embarqué | Actions, section *Artifacts* |

## 3. Ce que je n'ai pas pu faire, et pourquoi (sans détour)

### 3.1 Une découverte qui change la façon de mesurer

**Le Chromium « sans écran » n'expose pas WebCodecs dans cet environnement** : `VideoEncoder` et `AudioEncoder` sont `undefined`.
Résultat : un navigateur de laboratoire dit `webcodecs: false`, et **aucune mesure de vidéo n'y est possible**.
C'est la cause réelle de mes tentatives qui n'aboutissaient pas. La mesure a été relancée en mode **fenêtré sous Xvfb**, qui est le plus proche d'un vrai écran ; c'est la tentative **en cours** au moment de ce rapport.

> Conséquence importante pour toi : **ce n'est pas un défaut de ton ProBook**. C'est une particularité du navigateur sans écran des serveurs. Sur ton Ubuntu avec un affichage réel, `VideoEncoder` doit exister — le diagnostic intégré te le dira en une seconde.

### 3.2 Les limites de mon environnement de travail

| Limite | Effet concret |
|---|---|
| Pas de navigateur, pas de Rust, pas de Java, pas de SDK Android, pas de ffmpeg | Je ne compile ni ne mesure rien ici ; tout passe par GitHub Actions |
| Les **journaux GitHub** sont sur un domaine de stockage inaccessible depuis ici | Je ne peux pas lire les erreurs de compilation : j'ai dû les deviner, puis les faire afficher dans les « annotations » (visibles, elles) |
| Les **artefacts** (paquets, vidéos) sont sur le même domaine | Je n'ai **pas pu ouvrir moi-même** ni le `.deb`, ni l'APK, ni une vidéo produite |
| Pas d'accès aux serveurs de modèles (Hugging Face) | La voix ne peut être testée que dans la CI, pas chez moi |

### 3.3 Le test qui compte reste le tien

**Je ne peux pas te dire que « ça marche chez toi »** : je n'ai ni ton ProBook ni ton téléphone. Ce serait une promesse sans preuve, et je ne la ferai pas.

## 4. Les chiffres

### 4.1 Laboratoire (Chromium, serveur GitHub)

| Mesure | Valeur | Critère |
|---|---|---|
| H.264 disponible | **absent** en mode sans écran (`VideoEncoder` = undefined) | — |
| AAC disponible | absent en mode sans écran | — |
| Mesure en mode fenêtré (Xvfb) | lancée, non concluante dans le temps de cette session | — |
| Temps d'export 15 s | non mesuré | C6 ≤ 45 s |
| Fluidité | non mesurée | C8 ≥ 28 i/s |

> **Ce qui compte** : cette mesure de laboratoire n'est **pas** un critère go/no-go. Les critères portent sur **ton ProBook** et **ton téléphone**.

### 4.2 Ton ProBook Ubuntu — **à faire par toi**

| Mesure | Valeur | Critère |
|---|---|---|
| H.264 / AAC détectés | — | C1 |
| Temps d'export | — | C6 **≤ 45 s** (confort ≤ 30 s) |
| Fluidité | — | C8 ≥ 28 i/s |
| Voix | — | C9 ≤ 3 s |
| Vidéo qui s'ouvre | — | C4 |

### 4.3 Ton téléphone Android (mode avion) — **à faire par toi**

| Mesure | Valeur | Critère |
|---|---|---|
| Temps d'export | — | C7 ≤ 45 s (confort ≤ 30 s) |
| Fluidité | — | C8 ≥ 28 i/s |
| Voix | — | C9 ≤ 6 s |
| Lecture dans le lecteur | — | C4 |
| TikTok (brouillon) | — | C5 |

## 5. Les liens — version stable, fichiers directs

Les artefacts de compilation **expirent**. Ils ont donc été recopiés dans une **version publique**
(`phase1-mesure`), dont les liens ne changent pas et **téléchargent directement le fichier**, sans
compte GitHub et sans archive `.zip` à extraire.

| Cible | Lien direct | Poids |
|---|---|---|
| **Linux, sans installation** (`.AppImage`) | https://github.com/initDV/lectura-studio/releases/download/phase1-mesure/Lectura.Studio.Mesure_0.1.0_amd64.AppImage | 140 Mo |
| Linux, installation (`.deb`) | https://github.com/initDV/lectura-studio/releases/download/phase1-mesure/Lectura.Studio.Mesure_0.1.0_amd64.deb | 65 Mo |
| **Android récent** (`arm64-v8a`) | https://github.com/initDV/lectura-studio/releases/download/phase1-mesure/Lectura-Studio-Mesure-arm64-v8a.apk | 69 Mo |
| Android ancien (`armeabi-v7a`) | https://github.com/initDV/lectura-studio/releases/download/phase1-mesure/Lectura-Studio-Mesure-armeabi-v7a.apk | 68 Mo |
| Windows (non testé) | https://github.com/initDV/lectura-studio/releases/download/phase1-mesure/lectura-studio-mesure.exe | 69 Mo |
| Page de la version | https://github.com/initDV/lectura-studio/releases/tag/phase1-mesure | — |
| Guide pas à pas | `prototype/GUIDE-TEST.md` | — |

**Deux défauts trouvés et corrigés sur les fichiers remis la première fois :**

1. **Les APK n'étaient pas signés** (`app-arm64-release-unsigned.apk`). Android refuse
   toute installation d'un APK non signé — c'était très probablement la cause du
   « impossible de l'installer ». Ils sont maintenant signés avec une **clé de test jetable**,
   créée pendant la compilation et jamais conservée (aucune clé personnelle, conformément à D4).
2. **Les fichiers étaient dans une archive `.zip` qui conservait les sous-dossiers** (`deb/`,
   `appimage/`), d'où les commandes `unzip` et `./…deb` qui échouaient. La version publique
   supprime l'archive : le clic télécharge le fichier lui-même.

> Essais avant réussite de l'archivage : **3** (job jamais indexé, création seule, noms de fichiers
> avec espaces découpés par le shell). Chaque échec a été diagnostiqué par une annotation publiée
> par l'étape elle-même, les journaux GitHub restant inaccessibles depuis mon environnement.

## 6. Le budget de tentatives — état exact

| Nature | Linux | Android |
|---|---|---|
| Échecs de **compilation** | 3 (icône RGBA, Cargo, package-lock) → puis succès | 2 (SDK, `--lib` manquante) → puis succès |
| Échecs de **conditionnement** | — | 2 (APK `arm64` seul, puis APK **non signé**) → puis succès |
| Essais d'**archivage public** (hors budget de repli) | 3 (job non indexé, droit de créer, espace dans les noms) → puis succès | — |
| Contrôle du **paquet** (voix présente) | 2 échecs, tous deux de **mon** fait (mauvais chemin, arithmétique Bash) → puis succès | idem |
| Efforts sur la **mesure** (budget approuvé : 3) | **2 utilisés** : headless (WebCodecs absent), Xvfb (sans résultat) → arrêt décidé | 0 |
| Marches de repli (budget approuvé : 2) | **0 utilisée** | 0 |

**Je m'arrête ici** sur la mesure automatique : elle n'est pas un critère go/no-go (les critères portent sur **tes** machines). Poursuivre aurait consommé le budget sans apporter de preuve utile.

## 7. Ce qui est fait / partiel / pas fait

### Fait
- Prototype complet : scène 1080×1920, personnage animé, voix hors ligne, sous-titres, export, rapport.
- Vérificateur MP4 maison et ses 13 tests.
- Trois paquets compilés (Linux, Android, Windows).
- Guide de test pas à pas, commandes et gestes exacts.
- Chaîne de voix sous licences permissives uniquement (onnxruntime MIT, Piper MIT, G2P maison MIT, police OFL).

### Partiel
- Mesure de laboratoire : bloquée par l'absence de WebCodecs en mode sans écran ; relancée en mode fenêtré.
- Fluidité : mesurable seulement sur une machine avec affichage réel (la tienne).

### Pas fait, et pourquoi
- **Aucune mesure sur tes machines** : elles sont chez toi.
- **Aucun test TikTok** : il faut ton compte.
- **Interface de montage, scènes multiples** : hors périmètre de la Phase 1.
- **Tes personnages** : au début de la Phase 2 (D5).

## 8. Ma recommandation, en une phrase

**Télécharge le `.deb` et l'APK, fais les deux tests du `GUIDE-TEST.md` (10 minutes chacun), envoie-moi les deux `rapport-mesure.txt`.**
Avec ces deux fichiers, je remplis les tableaux 4.2 et 4.3 et je te donne le **GO ou le NO-GO écrit**, sans interprétation. Si c'est NO-GO, on applique **une** marche de repli, pas plus, comme convenu.

## 9. Les deux points à décider avant la suite

1. **`mp4-muxer` est marqué « remplacé par Mediabunny »** par son auteur. Ce n'est pas bloquant (il fonctionne), mais il faudra choisir avant la Phase 2 : rester sur `mp4-muxer` (MIT) ou passer à `Mediabunny` (MPL-2.0). Note : MPL-2.0 reste permissive, compatible avec ta règle.
2. **Le mode `--lib` de Tauri et ses frictions** (icônes RGBA, cible bibliothèque, Android) montrent que la coquille demande de l'entretien. Pour la Phase 2, je propose de garder la coquille **la plus mince possible** et de tout faire côté web.
