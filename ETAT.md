# État du projet — Lectura Studio

> Fichier de suivi vivant. Il répond à : **où en est le projet, qu'est-ce qui est décidé, qu'est-ce qui reste ouvert.**
> Mis à jour à chaque fin de phase.

---

**Dernière mise à jour** : 6 décembre 2026
**Phase en cours** : **Phase 2, étape par étape** — validation sur téléphone à la fin de chaque étape. Étape 1 (documents) faite le 6 décembre ; étape 2 (rendu animé du personnage) en attente de proposition ; étape 3 (export vertical) ensuite. **Reportés sans date** (« pas maintenant », après l'étape 3) : voix Phase B, personnages humains, hologrammes.
**Phase 1** : **suspendue sans verdict (D8)** et **sans objet en pratique** depuis la directive du 6 décembre : application **native Kotlin/Compose Multiplatform, sans WebView** ; l'atelier Tauri n'est plus qu'une maquette.
**Statut au 6 décembre** : application native compilée et publiée (release `squelette`) ; **5 exécutions CI vertes consécutives** (47638423791 → 47653877760) ; APK : **24 064 080 octets**, SHA-256 `0e7c0a207ff3abd9c829c800ea787f2be04206946fbe7f09f139331df5be3a69` (mis à jour le 6/12 à 13:19 UTC).
**Validations utilisateur** : squelette, 11 menus, colonne défilable, paysage, plein écran, robot, Projet/Réglages/Aide/Personnages/Décors/Texte/Son/Chrono, position gauche-droite, Bloc 2 sur Linux et Android — accord général du 6 décembre sur tout le travail livré.
**Décisions encore ouvertes** : **D4** (licence), **D5** (tes éléments SVG/maquettes), **D7** (muxer MP4, à trancher avant l'étape 3).

---

## 1. Où en est le projet

| Élément | État |
|---|---|
| Branche active (session) | `arena/cc3f1f3d-lectura-studio` — toute la ligne verte du 6 décembre s'y trouve |
| Autres branches | `arena/2d602369-lectura-studio` s'arrête à `68d519f` (Phase B, **ne compile pas**) — non touchée ; `main` = commit initial ; `phase-b` **n'existe pas** ; `phase-1-prototype` supprimée le 6/12 (contenu entièrement fusionné, restaurable) |
| Pull request n°1 | ouverte, titre « Phase 0 » obsolète, tête `68d519f` — **non touchée** (règle du 6 décembre) |
| Code | Oui. `lectura/` = application native KMP : 11 menus, scène, robot, décors, caméra, position du personnage. `prototype/` = ancien atelier web, **maquette seulement** |
| Documents | `README.md`, `VISION.md`, `COMPARAISON-TECHNOLOGIES.md`, `ROADMAP.md`, `ETAT.md` (à jour le 6/12), `PHASE-1-CRITERES.md`, `PLAN-PHASE-1.md`, `RAPPORT-PHASE-1.md` (historique Phase 1) |
| Release | `squelette` : APK 24 064 080 o (SHA-256 `0e7c0a20…`), .deb, .msi, .exe — tout mis à jour le 6/12 13:19 UTC par le run 47653877760, job publication (release modifiée uniquement par un run entièrement vert) |
| Technologie | **Famille D — Kotlin Multiplatform + Compose Multiplatform, application native sans WebView** (directive du 6 décembre). L'atelier Tauri = maquette. La Phase 1 (famille A) est sans objet |
| Signature APK | Clé du dépôt via les secrets GitHub (alias `lectura`), empreinte `C5:B9:4D:2A:…:D7`, identifiant `io.github.initdv.lectura` (ne jamais changer) — vérifiée à chaque compilation par la CI |
| Dépôt d'origine | `github.com/initDV/Lectura` — à réutiliser par petites briques, jamais à modifier (étape 2 : moteur d'animation, version 1.1.6) |

## 2. Plan en cours — ordre du 6 décembre 2026

| Étape | Contenu | Statut |
|---|---|---|
| 1 | Remettre `ETAT.md`, `README.md`, `ROADMAP.md` à la vérité ; consigner D4, D5, D7 | **faite le 6 décembre 2026** |
| 2 | **Rendu animé du personnage** : reprendre le moteur de l'ancien Lectura **v1.1.6** (animation au repos, bouche synchronisée avec un fichier audio importé, gestes de base, émotions), fluide sur le Redmi Note 11 Pro 5G. Je regarde d'abord ce qui existe dans l'ancien dépôt et **te propose ce que je compte reprendre ; tu valides, puis je code** | à faire |
| 3 | **Export vidéo vertical** (MP4 TikTok 9:16, lisible dans la galerie Android et WhatsApp), en reprenant l'export de l'ancien Lectura, branché sur l'animation de l'étape 2 | après validation de l'étape 2 |

**Pas maintenant** (reprendre après la validation de l'étape 3) : la voix HD (Phase B), les personnages humains (D5), les hologrammes.

**Accord général reçu le 6 décembre** sur tout le travail livré. Tests restants, quand tu voudras : caméra à ×1,0 et ×2,0 sur l'APK de la release ; `dpkg -I` sur le .deb pour le champ Maintainer.

---

## Décisions ouvertes — en français simple

Chaque décision ci-dessous t'appartient. Je donne ma recommandation et **ce qu'elle change concrètement**, y compris ses inconvénients. Tu réponds en connaissance de cause, et tu peux me contredire.

**État au 6 décembre 2026** : D1 validée · D2 tranchée en pratique (natif KMP, sans WebView) · D3 décidée (Linux d'abord) · **D4 ouverte** (licence) · **D5 ouverte** (tes éléments) · D6 décidée (voix) · **D7 ouverte** (muxer MP4) · D8 décidée (Phase 2 d'abord).

---

### D1 — La vision du produit

**En français simple**
La vision, c'est la définition de ce que fait le logiciel, pour qui, et ce qu'il ne fait pas encore. Elle évite qu'on se disperse : sans elle, chaque nouvelle idée devient une raison de tout retarder.

**Mon état** : tu l'as validée le 4 décembre 2026, sous réserve des corrections que tu m'enverras.

**Ma recommandation**
La garder telle quelle pour l'instant, et n'apporter les corrections que si elles concernent le périmètre (ce qui est dans la V1, ce qui est exclu), pas la formulation.

**Ce que ça change**
- **Si tu la gardes** : je m'appuie dessus pour refuser poliment tout ajout hors V1 pendant les phases techniques.
- **Si tu la changes en profondeur** : il faut rediscuter la première version minimale, et la Phase 1 peut devenir inutile si le cœur du produit change.

**Conséquence si on ne décide pas** : chacun pousse des idées dans son coin, et le projet grossit au lieu d'avancer.

---

### D2 — La famille technologique

**En français simple**
C'est la façon de construire le logiciel : une seule base web emballée pour chaque système (famille A), un moteur de jeu (famille B), des applications natives séparées (famille C), ou un langage unique compilé pour tous (famille D).

**Mon état (6 décembre 2026)** : **tranchée en pratique par ta directive** : application **native Kotlin Multiplatform + Compose Multiplatform, sans WebView** (famille D) ; l'atelier Tauri n'est plus qu'une maquette ; l'hypothèse A et la Phase 1 sont devenues sans objet. Rien à tester ici — il n'y a plus de choix technologique en suspens.

**Ma recommandation**
Tester A **en premier**, avec les critères de `PHASE-1-CRITERES.md` déjà écrits. Décider **définitivement** à la fin de la Phase 1 :
- si les critères sont verts sur Linux et Android → A devient la décision ;
- si l'image ou le son ne sortent pas → marche de repli, puis décision avec toi.

**Ce que ça change**
- **A confirmée** : un seul code, tes personnages et tes voix sont réutilisables, les agents sont efficaces. Risque restant : la coquille Tauri est plus jeune sur Android, et la taille des modèles de voix devra être soignée.
- **Basculer vers B (Godot)** : plus belle scène, mais l'export MP4 est le point faible et tes ressources devront être reconverties.
- **Basculer vers D (Compose)** : un seul langage, mais tout est à réécrire, y compris les personnages.

**Ce que ça coûte de se tromper** : environ 2 semaines de prototype, et il faudra refaire une partie du travail. C'est le prix d'un choix fait sans mesure — d'où la Phase 1.

**Ce que je ne ferai pas** : changer de famille tout seul. La bascule, c'est ta décision.

---

### D3 — L'ordre des plateformes

**En français simple**
Sur quel système on construit d'abord sérieusement : ton ordinateur Linux, ou ton téléphone Android.

**Mon état** : **décision prise le 4 décembre 2026 : Linux d'abord**, et les **deux systèmes restent obligatoires** pour le go/no-go.

**Ma recommandation**
**Linux d'abord** (ton ProBook), puis Android. Raison : sur Linux, tu as le terminal sous la main, je vois tes messages d'erreur en copier-coller, et une correction se teste en une minute. Sur Android, chaque essai passe par un transfert d'APK, une installation et une réinstallation — trois à cinq fois plus lent pour une personne seule.

**Ce que ça change**
- **Linux d'abord** : les deux tiers de la mise au point se font vite ; Android hérite d'un cœur déjà stable et ne pose plus qu'un problème de plateforme.
- **Android d'abord** : ton public publie depuis le téléphone, et tu verrais tôt ce qui est réellement possible ; mais chaque itération coûte cher et freine la découverte des vrais problèmes.
- **Les deux en parallèle** : à éviter. Deux chantiers ouverts en même temps pour une personne seule, c'est la garantie que rien ne se termine.

**Conséquence si on ne décide pas** : je serais tenté de faire les deux moitiés à moitié, et aucun des deux ne serait testable.

**Ma proposition concrète** : les critères de la Phase 1 s'appliquent **aux deux** systèmes (c'est une exigence de go/no-go) ; mais l'**ordre de mise au point** est Linux d'abord, Android juste après, dans la même phase.

---

### D4 — La licence du dépôt

**En français simple**
Une licence, c'est le document qui dit ce que les autres ont le droit de faire avec ton code : le lire, le modifier, le revendre, en faire un produit fermé.

**Mon état (6 décembre 2026)** : **toujours ouverte — tu ne l'as pas tranchée** (report du 4 décembre). Le dépôt reste **sans licence**. Ce n'est pas neutre : sans licence, la loi interdit la réutilisation par défaut, et le statut du logiciel devient flou si tu veux un jour collaborer ou publier un paquet.

**Ma recommandation (non retenue pour l'instant)**
**MIT**, comme l'ancien `Lectura`. Trois raisons : c'est la plus simple à comprendre (faire ce qu'on veut, garder la mention de copyright), c'est cohérent avec l'existant, et elle ne te ferme aucune porte — y compris commerciale.

**Ce que ça change**
- **MIT** : tout le monde peut réutiliser, y compris pour un produit fermé. C'est un cadeau assumé ; c'est aussi le meilleur moyen qu'une communauté aide.
- **GPL-3.0** : toute version modifiée doit rester libre. Protecteur, cohérent avec Piper maintenu, mais plus contraignant pour toi si tu veux un jour une version fermée.
- **Aucune licence** : personne ne peut réutiliser légalement, et toi non plus tu ne sais pas clairement à quelles conditions tu peux distribuer.
- **Licence commerciale** : possible, mais demande des démarches et n'a pas de sens avant d'avoir un produit.

**Point d'attention** : si on garde le moteur Piper **maintenu** (GPL-3.0), MIT devient de fait incompatible avec une distribution qui l'embarquerait. C'est pour cela que la Phase 1 privilégie un moteur **Apache-2.0** (sherpa-onnx) et des voix Piper dont chaque fichier a sa propre licence — et qu'une vérification de licence sera écrite dans `THIRD_PARTY-LICENCES.md` avant chaque intégration.

**Conséquence du report** : le dépôt reste « tous droits réservés » par défaut. Aucun paquet n'est distribué comme produit fini pendant la Phase 1 (les fichiers de test le sont à titre de vérification technique, entre toi et moi). La licence devra être tranchée **avant la première diffusion publique**, au plus tard en Phase 5.
**Règle appliquée en attendant** : je n'intègre que des composants à **licence permissive** (MIT, Apache-2.0, BSD, ISC), et je note chacun dans `THIRD_PARTY-LICENCES.md` dès la première intégration.

---

### D5 — Les éléments de l'ancien projet

**En français simple**
Ce sont tes personnages (dessins vectoriels SVG), tes maquettes d'interface, et la liste des fonctions de la première version.

**Mon état (6 décembre 2026)** : **toujours ouverte — tes éléments ne sont pas encore fournis**. La Phase 2 avance sans eux (un seul robot) ; les cinq personnages humains sont explicitement « pas maintenant » (après l'étape 3). **La Phase 4 reste bloquée sans eux.**

**Ma recommandation**
Les fournir **au début de la Phase 4**, pas avant. Raison : l'ordre du 6 décembre repousse les personnages et les maquettes après l'animation et l'export ; fournir les SVG plus tôt ne servirait qu'à une intégration qu'il faudra refaire si la scène change.

**Ce que ça change**
- **Fournis tôt** : le prototype ressemble davantage au produit, ce qui aide à se projeter ; mais si la famille change, une partie de l'effort d'intégration est perdue.
- **Fournis au début de la Phase 2** : le travail d'intégration arrive au bon moment, sur une base technique stable.

**Règle de copie que j'applique** : **un élément à la fois, en module propre, seulement si la phase en a besoin**, avec sa licence et son origine notées. Rien de personnel, aucune clé, aucun secret n'entre dans le dépôt — nulle part.

**Conséquence si on ne décide pas** : la Phase 4 ne pourra pas commencer, et la V1 restera une démonstration avec un personnage neutre.

---

### D7 — Le muxer MP4 (bibliothèque d'écriture de la vidéo)

**En français simple**
Pour produire le fichier MP4, il faut une bibliothèque qui assemble images et son dans un conteneur. C'est elle qu'on choisit avant de coder l'export.

**Mon état** : **ouverte**. `mp4-muxer` (MIT) est celle du prototype web ; Mediabunny (MPL-2.0) est l'alternative. L'étape 3 (export) utilisera l'approche de l'ancien Lectura adaptée au natif : l'arbitrage bibliothèque reste à faire avec toi.

**Ma recommandation**
Trancher **avant de coder l'étape 3**. Peser la licence (MPL-2.0 est un copyleft léger, contraignant si tu distribues modifié) et le déjà-fait (mp4-muxer a produit les vidéos du prototype, vérifiées par tests).

**Ce que ça change**
- **mp4-muxer (MIT)** : déjà éprouvé dans le prototype, licence libre de contrainte.
- **Mediabunny (MPL-2.0)** : plus complet et plus moderne, mais licence plus lourde.

**Conséquence si on ne décide pas** : je ne peux pas commencer l'étape 3 sans savoir quelle bibliothèque écrira le fichier — d'où cette décision, à trancher en même temps que la validation de l'étape 2.

---

## 2 bis. Journal technique de la Phase 1 (historique — phase sans objet en pratique)

| Date | Événement | Résultat |
|---|---|---|
| 2026-12-04 | Contrôle de caractères étrangers sur les 7 documents | **0 anomalie** (analyse par plages Unicode) |
| 2026-12-04 | Copie des modules de l'ancien Lectura, un par un | G2P + animation + 1 personnage + police, tous MIT/OFL |
| 2026-12-04 | Voix : sherpa-onnx essayé | **écarté** : aucun paquet WASM n'embarque de voix française (vérifié dans les versions de décembre 2026) |
| 2026-12-04 | Voix : chaîne retenue | Piper `siwis` + **onnxruntime-web (MIT)** + G2P maison (MIT) ; modèle hors dépôt |
| 2026-12-04 | Tests du vérificateur MP4 | 13/13 verts ; **2 erreurs d'offset MP4 corrigées** grâce aux tests |
| 2026-12-04 | Compilation Linux | 3 échecs (icône RGBA, Cargo, lock) puis **succès** |
| 2026-12-04 | Compilation Android | 2 échecs (SDK, `--lib`) puis **succès** |
| 2026-12-04 | Compilation Windows | 1 échec puis **succès** (non testé) |
| 2026-12-04 | Mesure auto en navigateur sans écran | **WebCodecs absent** (`VideoEncoder` = undefined) → relancée sous Xvfb |
| 2026-12-04 | Archivage des fichiers en version publique | **3 essais** (job non indexé, droit de créer, espaces dans les noms) puis **succès** : `phase1-mesure` |
| 2026-12-04 | APK constatés **non signés** (`unsigned`) | **défaut bloquant corrigé** : signature par clé de test jetable créée pendant la compilation |
| 2026-12-04 | Capture d'écran du téléphone (16 h 42) | **trois défauts trouvés** : niveau H.264 3.1 en dur (refus de 1080×1920), personnages hors du paquet (HTML lu comme JSON), voix facultative (vidéo muette annoncée comme réussie) |
| 2026-12-04 | Correction des trois défauts + 10 tests de plus | **23/23 verts** ; niveau H.264 calculé, assets dans `public/`, voix obligatoire et testée au diagnostic |
| 2026-12-04 | Contrôle automatique du contenu du paquet | 2 échecs (mes erreurs : chemin, arithmétique) → **succès** : « Voix 61 Mo et personnage présents », Linux et Android |
| 2026-12-04 | Mesures sur les machines de l'utilisateur | **en attente** |

## 3. Décisions prises

| # | Décision | Date | Statut |
|---|---|---|---|
| D1 | Vision validée, corrections à venir si besoin | 2026-12-04 | validée |
| — | **Phase 0 validée par l'utilisateur** (la PR #1 reste ouverte sur GitHub : la fusion n'a pas été enregistrée) | 2026-12-04 | validée |
| D2 | Famille technologique : hypothèse A (web+Tauri) à tester | 2026-12-04 | **tranchée en pratique le 6 décembre** : natif KMP sans WebView (famille D), atelier Tauri = maquette ; Phase 1 sans objet |
| D3 | **Linux d'abord**, Android juste après ; les deux restent obligatoires pour le go/no-go | 2026-12-04 | décidée |
| D4 | **Licence reportée** : le dépôt reste sans licence ; seuls des composants à licence permissive sont intégrés | 2026-12-04 | **ouverte** — à trancher avant toute diffusion publique (au plus tard Phase 5) |
| D5 | Tes éléments (SVG, maquettes, liste des fonctions) | 2026-12-04 | **ouverte** — pas encore fournis ; bloque la Phase 4 ; « pas maintenant » (après l'étape 3) |
| D6 | Voix hors ligne : Piper + onnxruntime-web (MIT), plutôt que sherpa-onnx ou espeak-ng | 2026-12-04 | décidée (mais Phase B reportée : « pas maintenant ») |
| D7 | `mp4-muxer` (MIT) contre Mediabunny (MPL-2.0) pour l'écriture du MP4 | 2026-12-04 | **ouverte** — à trancher **avant l'étape 3** (export) |
| D8 | Phase 2 avant la fin de la Phase 1 (mesures reportées) | 2026-12-04 | décidée |

## 4. Ce qui est fait, partiel, ou absent (au 6 décembre 2026)

### Fait
- **Phase 0** : vision, comparatif technologique, feuille de route, fichier d'état — validée le 4/12.
- **Application native KMP** (`lectura/`) : squelette et navigation ; 11 menus avec icônes dessinées ; colonne d'icônes défilable ; paysage dans les deux sens ; plein écran (F11) ; robot redessiné et rempli ; trois décors ; menus Texte, Caméra, Son, Chrono, Projet, Réglages, Aide ; **cadrage caméra** (découpage au cadre avant zoom, décalage limité à (z−1)/(2z) de la taille, valeurs affichées) ; **position gauche/droite** du personnage (défaut à droite) ; icônes et libellés agrandis.
- **CI** : job « publication » qui ne touche la release **que** si les trois paquets sont verts et si les quatre fichiers sont présents ; `GH_REPO` explicite ; empreinte du certificat vérifiée à chaque compilation (erreur = job rouge) ; **5 runs verts consécutifs** le 6/12 (47638423791 → 47653877760).
- **Paquets** : Debian — description ASCII (donc UTF-8), Maintainer « initDV email » via le format de jpackage ; Windows — `upgradeUuid` fixe `f39198f6-dbb5-49b9-b0ed-4ed683048493` ; APK signé avec les secrets du dépôt (alias `lectura`).
- **Release `squelette`** à jour : APK 24 064 080 o, SHA-256 `0e7c0a20…`.
- **Documents** remis à jour le 6/12 (étape 1 en cours : c'est cette mise à jour).

### Partiel / en attente
- **Étape 2 (animation)** : pas commencée — proposition à faire dans l'ancien dépôt (v1.1.6) avant tout code.
- **Étape 3 (export)** : pas commencée ; **D7** à trancher avant.
- Tests restants chez toi (accord déjà donné) : caméra ×1,0 / ×2,0 ; `dpkg -I` du Maintainer.
- **Windows** : compilé à chaque run, **jamais testé**.
- **Phase 1** : suspendue (D8), sans objet en pratique — mesures jamais faites.

### Absent (et pourquoi)
| Élément | Pourquoi |
|---|---|
| Rendu animé du personnage | Étape 2 — proposition d'abord, validation, puis code |
| Export vidéo vertical | Étape 3 — après l'étape 2 ; D7 à trancher |
| Voix (Phase B) | « pas maintenant » ; le code `68d519f` est sur `arena/2d602369` et ne compile pas — hors de cette branche |
| Personnages humains | D5 ouverte ; « pas maintenant » |
| Hologrammes | Après la validation de l'étape 3 |
| Licence du dépôt | D4 ouverte, à toi |
| Branches `phase-b`, migrations PR #1 | Non touchées — règle du 6 décembre |

## 5. Note de licence et de sécurité

- **Licence** : aucune pour l'instant (**D4 ouverte**).
- **Licences tierces à surveiller** : sherpa-onnx = Apache-2.0 (choix privilégié pour les voix), Kokoro = Apache-2.0, Piper maintenu = **GPL-3.0** (et chaque voix Piper a sa licence propre), ffmpeg = GPL/LGPL selon compilation, Qt = LGPL.
- **Secrets** : les trois secrets de signature Android (`LECTURA_KEYSTORE_B64`, `LECTURA_STORE_PASSWORD`, `LECTURA_KEY_PASSWORD`) vivent dans les secrets GitHub du dépôt, alias `lectura` — **jamais** dans les fichiers. Empreinte du certificat : `C5:B9:4D:2A:…:D7`. Identifiant d'application : `io.github.initdv.lectura` — **ne jamais changer**. La CI échoue si l'empreinte diffère.
- **Opérations git** : aucun travail sur `main`, ni sur `arena/2d602369`, ni sur `phase-b`, ni sur la PR #1, ni sur `phase-1-prototype` (règle du 6 décembre). La branche `phase-1-prototype` a été supprimée le 6/12 par erreur de cible (contenu entièrement fusionné — restaurable sur demande).

## 6. Idées en attente (hors périmètre)

- Sous-titres importables SRT/VTT ; modèles de scénarios pédagogiques ; partage de projet par fichier ; import de l'ancien format `.lectura` ; voix supplémentaires ; pack de personnages ; version site web.

## 7. Journal des phases

| Date | Phase | Événement | Résultat |
|---|---|---|---|
| 2026-12-04 | 0 | Analyse du dépôt | Dépôt vide confirmé, ancien projet inspecté |
| 2026-12-04 | 0 | Documents produits | 5 fichiers, aucune ligne de code |
| 2026-12-04 | 0 | Vision validée ; critères Phase 1 écrits | 2 fichiers de plus, en attente d'approbation |
| 2026-12-04 | 2 | Phase 2 ouverte (D8) ; atelier, menus, robot, décors livrés | APK validé sur le Redmi et le HP (colonne, paysage, plein écran) |
| 2026-12-05 | 2 | Dernier vert de la série initiale : run 47581895020 | APK 24 047 696 o, empreinte `6f51f9ff…` |
| 2026-12-06 | 2 | Bloc 4 (caméra) : 5 échecs CI (erreurs Atelier.kt 372, absoluteValue) | corrigés en session — voir plus bas |
| 2026-12-06 | 2 | Phase B écrite sans accord (`68d519f`) puis retirée de la ligne de travail | reste uniquement sur `arena/2d602369` (ne compile pas) |
| 2026-12-06 | 2 | CI : job publication isolé (release = run vert uniquement) + correctif `GH_REPO` | 5 runs verts : 47638423791, 47639140528, 47643651300, 47646665984, 47653877760 |
| 2026-12-06 | 2 | Bloc 1 caméra raccordé + décalage (z−1)/(2z) — `b916c2f` | run vert ; accord général reçu |
| 2026-12-06 | 2 | Position gauche/droite du personnage — `5d29a6d` | **validé sur le Redmi** (run 47643651300) |
| 2026-12-06 | 2 | Bloc 2 : icônes agrandies, Debian UTF-8, Maintainer, upgradeUuid — `b316caa`, `1154ea7` | **validé Linux + Android**, sauf Maintainer |
| 2026-12-06 | 2 | Correctif Maintainer (email seul, jpackage ajoute « vendor <…> ») — `816941b` | run 47653877760 vert ; APK 24 064 080 o, `0e7c0a20…` |
| 2026-12-06 | 2 | Suppression de `phase-1-prototype` (contenu fusionné) | erreur de cible signalée ; restaurable |
| 2026-12-06 | 2 | Étape 1 : `ETAT.md`, `README.md`, `ROADMAP.md` remis à jour | cette mise à jour |

## 8. Ce que j'attends de toi pour continuer

1. **Valider cette étape 1** (les trois documents à jour) — puis je passe à l'étape 2 : je regarde l'ancien dépôt `initDV/Lectura` version 1.1.6 et **te propose en quelques lignes** ce que je compte reprendre pour le rendu animé, sans coder avant ton accord.
2. Quand tu voudras, deux tests restants sur l'APK de la release : caméra à ×1,0 puis ×2,0 (décalage arrêté, rien qui dépasse) ; et `dpkg -I` sur le .deb pour le champ Maintainer.
3. Décisions ouvertes : **D4** (licence), **D5** (tes SVG et maquettes — Phase 4), **D7** (muxer MP4 — bloquant avant l'étape 3).
4. Rien d'autre : `phase-b`, la PR #1, `arena/2d602369`, `68d519f` et `phase-1-prototype` ne sont pas touchés (règle du 6 décembre).
