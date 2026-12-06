# Feuille de route — Lectura Studio

> **Une seule phase à la fois.** Une phase n'est terminée que quand tu l'as validée. Une branche par phase. Aucun travail annexe.
> Dernière mise à jour : 6 décembre 2026 · Phase 0 clôturée · Phase 1 suspendue (D8) et devenue sans objet en pratique · **Phase 2 en cours : étape 1 (documents) faite, étape 2 (rendu animé) en attente**.

---

## Comment se lit ce tableau

- **Ce que je verrai** : ce que tu pourras ouvrir, regarder ou utiliser à la fin de la phase. Si tu ne peux pas le voir, la phase n'est pas finie.
- **Le test que je ferai** : la manipulation précise que tu fais pour valider. Elle est courte et sans ambiguïté.
- **Statut** : `à faire`, `en cours`, `livré — en attente de ta validation`, `validé`, `reporté`.
- **Date de validation** : la date où *tu* valides. Reste vide tant que la validation n'a pas eu lieu.

---

## Tableau des phases

| Phase | Objectif | Ce que je verrai | Le test que je ferai | Statut | Date de validation |
|---|---|---|---|---|---|
| **0 — Cadrage** | Vision, comparatif technologique, feuille de route, fichier d'état | VISION.md, COMPARAISON-TECHNOLOGIES.md, ROADMAP.md, ETAT.md | Je relis et je valide la vision | **validé** (vision) — PR #1 en attente de fusion après relecture | 2026-12-04 |
| **1 — Prototype technique** | Prouver que la famille A produit une vidéo **15 s, 9:16, MP4 H.264 + AAC** sur Linux et Android, avec un temps d'export et une fluidité mesurés | Le critère écrit (`PHASE-1-CRITERES.md`), le plan (`PLAN-PHASE-1.md`), puis un paquet Linux, un APK Android, une vidéo de 15 s, un rapport de mesure et un tableau GO / NO-GO | J'installe sur mon ProBook, je clique sur « Lancer la mesure », j'ouvre la vidéo ; je fais pareil sur mon téléphone **en mode avion**, puis je téléverse la vidéo en brouillon sur TikTok | **suspendu sans verdict** (D8) — et **sans objet en pratique** depuis la directive du 6 décembre : l'application est native KMP, la famille A n'est plus en jeu. À clore formellement si tu le décides | |
| **2 — Cœur de la V1 sur ordinateur** | De « je colle un texte » à « voici un MP4 » : interface réelle, texte découpé, personnage, voix, sous-titres | Une application Linux installable : je colle un texte, je choisis une voix, je clique sur Exporter, j'obtiens une 1080 × 1920 sous-titrée | Je colle un de mes textes de cours (30 à 90 s), j'exporte, j'ouvre sur mon téléphone et je juge sur pièce | **en cours, par étapes** — livré et validé : interface et navigation (11 menus, colonne défilable, paysage, plein écran), robot et trois décors, menus du bloc 4, cadrage caméra corrigé (run 47653877760), position gauche/droite du personnage, petites corrections (icônes, paquets Debian/Windows). Restent : **étape 2 — rendu animé du personnage**, **étape 3 — export vertical**. La voix est reportée (« pas maintenant ») | |
| **3 — Android et Windows** | Porter le même cœur sur Android et Windows ; vérifier le hors ligne réel | Un APK et un exécutable Windows avec les mêmes fonctions qu'en phase 2 | En **mode avion**, j'installe l'APK, je crée une vidéo, je l'exporte, je la lis et je la partage | **en grande partie fait** : l'application native tourne déjà sur les trois systèmes depuis le même code ; Android validé sur le Redmi, Linux validé, Windows compilé mais **jamais testé** ; reste le test Windows et la vérification du hors ligne en mode avion | |
| **4 — Personnages et maquettes (V1 complète)** | Intégrer tes personnages vectoriels et tes maquettes, élément par élément, en modules propres | L'application de la V1 conforme à tes maquettes, avec ton catalogue de personnages | Je fais ma première vraie vidéo de cours, sans aide, et je la publie | à faire — dépend de **D5** (ouverte) ; reporté après l'étape 3 (ordre du 6 décembre : « pas maintenant ») | |
| **5 — Fiabilisation et publication** | Qualité, accessibilité, réglages, gestion d'erreurs, vraie signature Android, installation propre | Une version numérotée, notes de version, captures, paquets signés | J'installe sur une machine vierge et sur mon téléphone, en mode avion, et je refais une vidéo | à faire | |
| **Après — V2 / V3** | Le studio de montage (scènes, chronologie, dialogues, caméra, son), puis la couche pédagogique (schémas, hologrammes) | À définir ensemble après la V1 | À définir ensemble | hors périmètre actuel | |

---

## Détail de la Phase 1 — Prototype technique

> **Statut au 6 décembre 2026** : phase **suspendue sans verdict (D8)** et **sans objet en pratique** —
> l'application est native Kotlin/Compose Multiplatform ; la famille A (web + Tauri) n'est plus en jeu.
> Ce qui suit reste documenté pour l'historique.

**Le critère de réussite est écrit avant les mesures** : voir `PHASE-1-CRITERES.md`. Dix critères obligatoires (C1 à C10), cinq informatifs (C11 à C15), une règle de décision et une échelle de repli en cinq marches.

**Résumé des obligations** :

| Point | Linux (ProBook Ubuntu) | Android (ton téléphone) | Windows |
|---|---|---|---|
| Format | MP4 H.264 1080 × 1920, AAC-LC, 30 i/s, moov avant données | idem | idem (informatif) |
| Durée | 15,0 s ± 0,2 s, 450 images ± 2 | idem | idem |
| Export | **≤ 45 s (confort ≤ 30 s)** | ≤ 45 s (confort ≤ 30 s) | informatif |
| Fluidité | ≥ 28 i/s, moins de 5 % d'images longues | idem | informatif |
| Voix | synthèse ≤ 3 s, hors ligne | ≤ 6 s, hors ligne, **en mode avion** | informatif |
| Ouverture | dans le lecteur du téléphone | obligatoire | — |
| TikTok | — | brouillon accepté | — |

**Budget d'effort** : au maximum trois tentatives par cible et deux marches de repli. Au-delà, j'arrête et je rends un rapport — je ne m'entête pas.

**Si c'est no-go** : on applique la marche de repli numérotée (encodage audio natif, puis encodage complet natif, puis encodeur Android natif), et si deux marches ne suffisent pas, **je te rends un NO-GO écrit avec les chiffres** et nous décidons ensemble de basculer vers l'alternative (Godot ou Compose).

---

## Règles du projet (rappel)

1. **Une seule phase à la fois.** La suivante ne démarre pas sans ta validation écrite de la précédente.
2. **Aucun travail annexe.** Une idée qui apparaît en cours de phase va dans ETAT.md (« idées en attente »), pas dans le travail en cours.
3. **Aucune opération destructive ou de masse** (suppression, réécriture massive, changement de licence, réécriture d'historique) sans ton accord écrit.
4. **Une branche par phase**, jamais directement sur `main`. Chaque phase se termine par une proposition de fusion, que tu acceptes ou refuses.
5. **Je compile et je teste moi-même** — par l'automatisation GitHub, mon environnement n'ayant ni navigateur, ni Rust, ni Java, ni SDK Android, ni ffmpeg.
6. **Rapport obligatoire en fin de phase** : ce qui est fait, ce qui est partiel, ce qui n'est pas fait et pourquoi, le lien de ce que tu télécharges, les captures, et les tests réellement exécutés.
7. **Je ne dis jamais « terminé » sans un résultat que tu peux ouvrir et tester.**
8. **Je tiens à jour** cette feuille de route et le fichier d'état à chaque phase.
9. **Rien de personnel, aucune clé, aucun secret dans le dépôt.** Les copies depuis l'ancien projet se font **un élément à la fois**, en module propre, et seulement si la phase en a besoin.
