# lectura-studio

Logiciel de création de vidéos pédagogiques et de contenu : on écrit un texte, des personnages animés le disent
dans une scène, avec sous-titres, schémas et hologrammes, puis on exporte une vidéo pour TikTok, YouTube ou Shorts.

Objectif : **Android, Windows et Linux**, entièrement **hors ligne**, gratuit, sans compte.

## Documents du projet

| Fichier | Contenu |
|---|---|
| [VISION.md](VISION.md) | Ce que fait le logiciel, pour qui, la première version minimale, ce qui vient après |
| [COMPARAISON-TECHNOLOGIES.md](COMPARAISON-TECHNOLOGIES.md) | Comparatif des approches techniques, recommandation et alternative |
| [ROADMAP.md](ROADMAP.md) | Les phases, les objectifs, les tests de validation |
| [ETAT.md](ETAT.md) | Où en est le projet, décisions D1 à D8, journal, idées en attente |
| [PHASE-1-CRITERES.md](PHASE-1-CRITERES.md) | Les critères go / no-go de la Phase 1, écrits avant les mesures |
| [PLAN-PHASE-1.md](PLAN-PHASE-1.md) | Ce que je vais faire, ce que tu verras, le test que tu feras |

## Phase en cours

**Phase 2 — Cœur de la V1, en cours, étape par étape** (validation sur téléphone à la fin de chaque étape).
Branche active : `arena/cc3f1f3d-lectura-studio`.

**Technologie** : application **native Kotlin Multiplatform + Compose Multiplatform, sans WebView** (directive du
6 décembre 2026). L'atelier Tauri n'est plus qu'une maquette. La Phase 1 (famille A) est devenue sans objet.

**Validé sur tes appareils** (Redmi Note 11 Pro 5G, HP Ubuntu) : squelette, 11 menus avec icônes, colonne
d'icônes défilable, paysage dans les deux sens, plein écran, robot rempli, menus Projet / Réglages / Aide /
Personnages / Décors / Texte / Son / Chrono, position gauche-droite du personnage, Bloc 2 (paquets Linux et
Android). Cinq exécutions CI vertes consécutives le 6 décembre.

**Étapes suivantes** : étape 2 — rendu animé du personnage (reprise du moteur de l'ancien Lectura v1.1.6, à
proposer avant de coder) ; étape 3 — export vidéo vertical. **Reportés** (« pas maintenant ») : voix Phase B,
personnages humains, hologrammes.

**Décisions ouvertes** : D4 (licence), D5 (tes éléments SVG et maquettes), D7 (choix du muxer MP4, à trancher
avant l'étape 3) — détails dans [ETAT.md](ETAT.md).

## Règles du projet

- Une seule phase à la fois, validée avant la suivante.
- Une branche de travail par phase, jamais directement sur `main`.
- Aucune opération destructive ou de masse sans accord écrit.
- Chaque fin de phase donne un rapport et quelque chose à ouvrir et tester.

## Projet d'origine

Le projet [`initDV/Lectura`](https://github.com/initDV/Lectura) (application de lecture de texte avec personnages
animés, PWA + Android + Linux) fournit les personnages vectoriels, les voix hors ligne et le format de projet
`.lectura`. Il est réutilisé, pas modifié.
