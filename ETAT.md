# État du projet — Lectura Studio

> Fichier de suivi vivant. Il répond à : **où en est le projet, qu'est-ce qui est décidé, qu'est-ce qui reste ouvert.**
> Mis à jour à chaque fin de phase.

---

**Dernière mise à jour** : 4 décembre 2026
**Phase en cours** : **Phase 2 — Interface** (ouverte par ta décision du 4 décembre 2026), la Phase 1 reste **suspendue sans verdict**.
**Statut** : Phase 1 non conclue — la voix est bloquée par un fichier du moteur absent du paquet.
**Décision écrite de toi, le 4 décembre 2026 à 18 h** : « On va construire l'interface d'abord. » Choix **B** : la Phase 2 s'ouvre, la décision GO/NO-GO est **reportée**, pas annulée.
**Ce que cette décision change** : on construit l'interface sur un socle **prouvé sur ton téléphone** (H.264 accepté en 1080×1920, AAC présent, personnage chargé). Le point non prouvé — la **voix** — reste à corriger ; l'interface est dessinée pour pouvoir s'en passer proprement le temps de la réparation.

---

## 1. Où en est le projet

| Élément | État |
|---|---|
| Branche de travail | `arena/2d602369-lectura-studio` (aucun travail direct sur `main`) |
| Code | Aucun. La Phase 0 ne produit que des documents. |
| Documents produits | `README.md`, `VISION.md`, `COMPARAISON-TECHNOLOGIES.md`, `ROADMAP.md`, `ETAT.md`, `PHASE-1-CRITERES.md`, `PLAN-PHASE-1.md`, `RAPPORT-PHASE-1.md` |
| Prototype | `prototype/` : scène, export MP4, vérificateur, voix, tests, coquille Tauri, guide de test |
| Technologie | **Famille A retenue comme hypothèse à tester**, pas comme décision définitive. La Phase 1 doit la confirmer ou l'infirmer. |
| Dépôt distant | `github.com/initDV/lectura-studio` |
| Dépôt d'origine (ancien projet) | `github.com/initDV/Lectura` — à réutiliser par petites briques, jamais à modifier |

## 2. Démarrage de la Phase 1 : les trois feux verts nécessaires

| # | Ce qu'il faut | État |
|---|---|---|
| 1 | Vision relue par toi | ☑ validée (le 4 décembre 2026) |
| 2 | Critères de réussite approuvés (`PHASE-1-CRITERES.md`) | ☑ approuvés le 4 décembre (C6 : 45 s / 30 s) |
| 3 | Plan de la Phase 1 approuvé (`PLAN-PHASE-1.md`) | ☑ approuvé le 4 décembre |

> Règle : aucun code de Phase 1 avant les cases 2 et 3.

---

## Décisions ouvertes — en français simple

Chaque décision ci-dessous t'appartient. Je donne ma recommandation et **ce qu'elle change concrètement**, y compris ses inconvénients. Tu réponds en connaissance de cause, et tu peux me contredire.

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

**Mon état** : tu as choisi **A comme hypothèse à tester**, pas comme engagement. C'est la bonne posture : on ne saura qu'après avoir mesuré.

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

**Mon état** : **décision prise le 4 décembre 2026 : on reporte**. Le dépôt reste **sans licence** pour l'instant. Ce n'est pas neutre : sans licence, la loi interdit la réutilisation par défaut, et le statut du logiciel devient flou si tu veux un jour collaborer ou publier un paquet.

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

**Mon état** : pas encore fournis. La Phase 1 n'en a pas besoin (un dessin simple suffit), la Phase 2 peut s'en passer, mais **la Phase 4 est bloquée sans eux**.

**Ma recommandation**
Les fournir **au début de la Phase 2**, pas avant. Raison : tant que le tuyau technique n'est pas prouvé, enrichir les dessins ne sert à rien et risque de faire perdre du temps si la technologie change.

**Ce que ça change**
- **Fournis tôt** : le prototype ressemble davantage au produit, ce qui aide à se projeter ; mais si la famille change, une partie de l'effort d'intégration est perdue.
- **Fournis au début de la Phase 2** : le travail d'intégration arrive au bon moment, sur une base technique stable.

**Règle de copie que j'applique** : **un élément à la fois, en module propre, seulement si la phase en a besoin**, avec sa licence et son origine notées. Rien de personnel, aucune clé, aucun secret n'entre dans le dépôt — nulle part.

**Conséquence si on ne décide pas** : la Phase 4 ne pourra pas commencer, et la V1 restera une démonstration avec un personnage neutre.

---

## 2 bis. Journal technique de la Phase 1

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
| D2 | Famille A (web + Tauri) retenue **comme hypothèse à tester** | 2026-12-04 | hypothèse, décision différée après Phase 1 |
| D3 | **Linux d'abord**, Android juste après ; les deux restent obligatoires pour le go/no-go | 2026-12-04 | décidée |
| D4 | **Licence reportée** : le dépôt reste sans licence ; seuls des composants à licence permissive sont intégrés | 2026-12-04 | décidée |
| D5 | Tes éléments (SVG, maquettes, liste des fonctions) arrivent **au début de la Phase 2** | 2026-12-04 | décidée |
| D6 | Voix hors ligne : Piper + onnxruntime-web (MIT), plutôt que sherpa-onnx ou espeak-ng | 2026-12-04 | décidée (contrainte de licence permissive respectée) |
| D7 | `mp4-muxer` (MIT) reste pour la Phase 1 ; arbitrage avec Mediabunny (MPL-2.0) **avant la Phase 2** | 2026-12-04 | **ouverte** |
| D8 | **Phase 2 ouverte avant le verdict Phase 1** : l'interface passe d'abord, la décision GO/NO-GO est reportée | 2026-12-04 | décidée par toi (choix B) |

## 4. Ce qui est fait, partiel, ou absent

### Fait
- Analyse du dépôt (vide) et de `initDV/Lectura` (225 commits, 393 fichiers, PWA + Android + Linux).
- Vision, comparatif technologique, feuille de route, fichier d'état.
- **Critères de réussite de la Phase 1, écrits avant toute mesure** (`PHASE-1-CRITERES.md`).
- **Plan de la Phase 1** (`PLAN-PHASE-1.md`).
- Vérification des faits sensibles : WebCodecs, WebKitGTK, Godot MovieWriter, FFmpegKit, licences Piper/Kokoro/sherpa-onnx, Compose Multiplatform.
- Vérification de l'environnement de travail : ni navigateur, ni Rust, ni Java/SDK Android, ni ffmpeg → la compilation passera par GitHub Actions.

### Partiel
- Aucune mesure réelle : c'est l'objet de la Phase 1.
- Les personnages, maquettes et fonctions exactes de la V1 viennent de toi.

### Absent (et pourquoi)
| Élément | Pourquoi |
|---|---|
| Code | Volontaire : la Phase 0 n'écrit pas de code. |
| Licence du dépôt | Décision D4, à toi. |
| `.gitignore`, CI | À poser au démarrage de la Phase 1. |
| Mesures | Machines physiques chez toi ; mon environnement n'a pas d'outils de compilation. |

## 5. Note de licence et de sécurité

- **Licence**: aucune pour l'instant (D4).
- **Licences tierces à surveiller** : sherpa-onnx = Apache-2.0 (choix privilégié pour les voix), Kokoro = Apache-2.0, Piper maintenu = **GPL-3.0** (et chaque voix Piper a sa licence propre), ffmpeg = GPL/LGPL selon compilation, Qt = LGPL.
- **Secrets** : aucune clé de signature, aucun fichier personnel, aucun secret n'a été ni ne sera copié dans le dépôt. Les APK de la Phase 1 sont **signés en débogage** ; la vraie signature viendra en Phase 5, avec les secrets propres à GitHub, jamais dans le dépôt.
- **Opérations git** : aucune opération destructive. Aucun travail sur `main`. La PR #1 n'est **pas** fusionnée : elle attend ta relecture.
- **Clé de signature Android** : une clé **de test jetable** est créée à chaque compilation, dans l'espace temporaire du serveur de compilation, et détruite avec lui. Elle n'est **jamais** enregistrée dans le dépôt ni publiée. Ce n'est pas une clé personnelle.

## 6. Idées en attente (hors périmètre)

- Sous-titres importables SRT/VTT ; modèles de scénarios pédagogiques ; partage de projet par fichier ; import de l'ancien format `.lectura` ; voix supplémentaires ; pack de personnages ; version site web.

## 7. Journal des phases

| Date | Phase | Événement | Résultat |
|---|---|---|---|
| 2026-12-04 | 0 | Analyse du dépôt | Dépôt vide confirmé, ancien projet inspecté |
| 2026-12-04 | 0 | Documents produits | 5 fichiers, aucune ligne de code |
| 2026-12-04 | 0 | Vision validée ; critères Phase 1 écrits | 2 fichiers de plus, en attente d'approbation |

## 8. Ce que j'attends de toi pour continuer

1. Télécharger l'AppImage Linux et l'APK Android — **liens directs, sans archive** :
   `https://github.com/initDV/lectura-studio/releases/tag/phase1-mesure` (détail dans `prototype/GUIDE-TEST.md`).
2. Faire les deux tests du `prototype/GUIDE-TEST.md` (10 minutes chacun).
3. M'envoyer `rapport-mesure.txt` de Linux et d'Android, avec tes réponses qualitatives (ouverture, synchronisation, TikTok, fluidité).
4. Dire si la **PR #1** peut être fusionnée — je ne la fusionne pas, c'est toi qui le feras.

Avec ces rapports : GO / NO-GO écrit, tableau des critères rempli, et décision D7 si on entre en Phase 2.
