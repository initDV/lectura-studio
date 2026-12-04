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
| [ETAT.md](ETAT.md) | Où en est le projet, décisions D1 à D5 expliquées, idées en attente |
| [PHASE-1-CRITERES.md](PHASE-1-CRITERES.md) | Les critères go / no-go de la Phase 1, écrits avant les mesures |
| [PLAN-PHASE-1.md](PLAN-PHASE-1.md) | Ce que je vais faire, ce que tu verras, le test que tu feras |

## Phase en cours

**Phase 0 — Cadrage : clôturée.** Vision validée le 4 décembre 2026.
**Phase 1 — Prototype technique : critères écrits, en attente de ton approbation.** Aucun code écrit avant cet accord.
Famille technologique : **A (cœur web emballé par Tauri)**, retenue comme **hypothèse à tester** par la Phase 1.

## Règles du projet

- Une seule phase à la fois, validée avant la suivante.
- Une branche de travail par phase, jamais directement sur `main`.
- Aucune opération destructive ou de masse sans accord écrit.
- Chaque fin de phase donne un rapport et quelque chose à ouvrir et tester.

## Projet d'origine

Le projet [`initDV/Lectura`](https://github.com/initDV/Lectura) (application de lecture de texte avec personnages
animés, PWA + Android + Linux) fournit les personnages vectoriels, les voix hors ligne et le format de projet
`.lectura`. Il est réutilisé, pas modifié.
