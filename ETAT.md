# État du projet — Lectura Studio

> Fichier de suivi vivant. Il répond à : **où en est le projet, qu'est-ce qui est décidé, qu'est-ce qui reste ouvert.**
> Mis à jour à chaque fin de phase.

---

**Dernière mise à jour** : 4 décembre 2026
**Phase en cours** : Phase 0 — Cadrage
**Statut de la phase** : documents produits, **en attente de ta validation**

---

## 1. Où en est le projet

| Élément | État |
|---|---|
| Branche de travail | `arena/2d602369-lectura-studio` (aucun travail direct sur `main`) |
| Code | Aucun. Phase 0 produit uniquement des documents. |
| Documents produits | `README.md`, `VISION.md`, `COMPARAISON-TECHNOLOGIES.md`, `ROADMAP.md`, `ETAT.md` |
| Technologie choisie | **Non** — trois familles comparées, recommandation formulée, décision à toi |
| Dépôt distant | `github.com/initDV/lectura-studio` |
| Dépôt d'origine (ancien projet) | `github.com/initDV/Lectura` (à réutiliser, pas à modifier) |

## 2. Décisions ouvertes

Ces décisions ne bloquent pas la rédaction, mais bloquent la suite.

| # | Décision | Options | Qui décide | Quand |
|---|---|---|---|---|
| **D1** | Vision du produit | Valider VISION.md, ou corriger les sections 6 à 11 | Toi | Avant Phase 1 |
| **D2** | Famille technologique | A (web enveloppée) · B (Godot) · C (natif) · D (Compose Multiplatform) | Toi | Avant Phase 1 |
| **D3** | Ordre des plateformes | Linux d'abord · Android d'abord | Toi, sur mes recommandations | Avant Phase 2 |
| **D4** | Licence du nouveau dépôt | MIT (comme l'ancien Lectura) · autre · aucune licence pour l'instant | Toi | Avant la première publication |
| **D5** | Éléments de l'ancien projet à fournir | Personnages SVG, maquettes, liste des fonctions V1 | Toi | Avant Phase 4 (utile dès Phase 1 pour les personnages) |

## 3. Décisions prises

| # | Décision | Date | Statut |
|---|---|---|---|
| — | Aucune pour l'instant. | — | — |

## 4. Ce qui est fait, partiel, ou absent

### Fait

- Analyse du dépôt (vide) et du dépôt `initDV/Lectura` (225 commits, 393 fichiers, PWA + Android + Linux).
- Rédaction de la vision produit, du comparatif technologique et de la feuille de route.
- Vérification des faits techniques sensibles (WebCodecs, WebKitGTK, Godot MovieWriter, FFmpegKit, licences Piper/Kokoro, Compose Multiplatform).

### Partiel

- Les mesures de performance ne sont pas faites : c'est l'objet de la Phase 1. Les chiffres du comparatif sont des ordres de grandeur sourcés, pas des mesures sur ta machine.
- Les personnages, maquettes et fonctions exactes de la V1 viennent de toi : le document les décrit en attendant.

### Pas fait (et pourquoi)

| Élément | Pourquoi |
|---|---|
| Code applicatif | Volontaire : ta consigne pour cette mission est de n'écrire aucun code. |
| Licence du dépôt | Décision D4, à toi. Voir la note de licence ci-dessous. |
| `.gitignore`, CI, `package.json` | Prématuré tant que la technologie n'est pas choisie. |
| Mesures sur Android / Windows | Pas de machine ni de téléphone dans cet environnement ; décrit dans la Phase 1. |

## 5. Note de licence et de sécurité

- **Licence**: le dépôt n'a pas de licence. L'ancien Lectura est en **MIT**. Je recommande MIT pour ce dépôt aussi, pour la cohérence, mais je ne l'ajoute pas sans accord écrit (règle 3 de la feuille de route).
- **Licences de voix et de moteurs** à surveiller dès qu'une bibliothèque entre dans le projet : Piper maintenu = **GPL-3.0** (contamination si distribué), Kokoro = Apache-2.0, `sherpa-onnx` = Apache-2.0, ffmpeg = GPL/LGPL selon la compilation, Qt = LGPL. Chaque ajout sera noté dans `THIRD_PARTY_LICENSES.md` quand il y en aura.
- **Aucune opération git destructive** n'a été faite. Aucun commit n'a été poussé sur une autre branche. Rien n'a été modifié hors de la branche de travail.

## 6. Idées en attente (hors périmètre)

Notées pour ne pas les perdre, et **pas** travaillées tant que la phase en cours n'est pas validée.

- Sous-titres importables au format SRT/VTT.
- Modèles de scénarios pédagogiques (planches, cartes, chronologies).
- Partager un projet par fichier, sans serveur.
- Import de l'ancien format `.lectura`.
- Voix supplémentaires et autres langues.
- Pack de personnages réutilisable entre utilisateurs.
- Version site web (navigateur) en plus des trois systèmes.

## 7. Journal des phases

| Date | Phase | Événement | Résultat |
|---|---|---|---|
| 2026-12-04 | 0 | Démarrage, analyse du dépôt | Dépôt vide confirmé, ancien projet inspecté |
| 2026-12-04 | 0 | Documents produits | 5 fichiers, aucune ligne de code |

## 8. Ce que j'attends de toi pour continuer

1. Lire `VISION.md`, `COMPARAISON-TECHNOLOGIES.md` et `ROADMAP.md`.
2. Répondre avec : **vision validée** (ou corrections) et **famille technologique** (A, B, C ou D).
3. Si tu as déjà des éléments de l'ancien projet sous la main (personnages SVG, maquettes, liste des fonctions), les déposer quand tu veux — ils seront utilisés à la Phase 1 (partie 2) et à la Phase 4.

Ensuite, je crée la branche de la Phase 1 et je commence par la mesure technique.
