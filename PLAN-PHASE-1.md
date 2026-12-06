# Phase 1 — Ce que je vais faire, ce que tu verras, ce que tu testes

> Rédigé le 4 décembre 2026 · Aucun code écrit, aucune mesure faite. Ce document s'approuve **avant** de commencer.

---

## 1. En une phrase

Je construis une **mini-application** qui fait exactement une chose : un personnage dans un décor dit une phrase de 15 secondes, et un bouton produit une vidéo **MP4 H.264 + AAC, 9:16, 1080 × 1920**. Elle mesure elle-même sa vitesse et la fluidité de la scène, et écrit un rapport. Tu l'installes sur ton ProBook et sur ton téléphone, tu cliques, tu me renvoies le rapport et tu regardes la vidéo.

## 2. Ce que je fais, dans l'ordre

| Étape | Ce que je fais | Où |
|---|---|---|
| 1 | Je crée la branche `phase-1-prototype` | Ici, dans le dépôt |
| 2 | J'écris la page de mesure : scène, personnage, phrase de test, bouton, export MP4, rapport | Dépôt |
| 3 | J'écris les tests automatiques : format du fichier, durée, nombres d'images, présence du son | Dépôt, exécutés par GitHub |
| 4 | J'emballe la page dans **Tauri** pour Linux (`.deb` + `.AppImage`) et Windows (`.exe`) | Compilation par GitHub Actions |
| 5 | J'ajoute la **voix hors ligne** (licence permissive), chargée à part pour ne pas alourdir le paquet | Dépôt + compilation |
| 6 | Je prépare la **coquille Android** (Tauri mobile ou Capacitor si Tauri bloque) et l'APK | Compilation par GitHub Actions |
| 7 | Je publie les paquets en **artefacts de version** (liens de téléchargement) | GitHub |
| 8 | Je te donne le protocole, les liens, et j'attends tes rapports | Message + dépôt |
| 9 | J'analyse tes rapports et je rends un **GO / NO-GO** écrit, contre les critères de `PHASE-1-CRITERES.md` | Rapport de phase |

## 3. Ce que tu verras, concrètement

- **Un lien de téléchargement** pour un paquet Linux (`.deb` et/ou `.AppImage`) et un **APK Android**, plus un exécutable Windows produit par l'automatisation (tu ne le testeras pas, c'est assumé).
- **Une capture d'écran** de la mini-application qui tourne (produite par l'automatisation).
- **La vidéo de 15 s** générée automatiquement pendant les tests, que tu peux ouvrir avant même de lancer la tienne.
- **Un rapport de mesure** : temps de synthèse de la voix, temps de rendu, temps d'export, images/s de l'aperçu, taille du fichier, et le détail de la vérification du MP4.
- **Un tableau GO / NO-GO** : chaque critère C1 à C10, rouge ou vert, sur Linux et sur Android.

## 4. Ce que je ne peux pas faire (et qui reste à ta charge)

| Ce que je ne peux pas | Pourquoi | Ce que je fais à la place |
|---|---|---|
| Mesurer ton ProBook et ton téléphone | Ce sont des machines physiques, hors de mon environnement | L'application mesure elle-même et écrit le rapport ; tu le renvoies |
| Compiler ici | Mon environnement n'a ni Rust, ni Java, ni SDK Android, ni navigateur | La compilation passe par GitHub Actions ; je te donne les liens et les journaux |
| Installer l'APK à ta place | Ton téléphone est chez toi | Je te donne le protocole exact, en trois étapes |
| Juger si TikTok accepte la vidéo | Cela dépend de ton compte | Tu téléverses en brouillon ; c'est le critère C5 |

## 5. Le test que **tu** feras (le seul qui compte)

**Sur ton ProBook Ubuntu** — 5 minutes

1. Télécharger le `.deb` (ou le `.AppImage`) depuis le lien.
2. Installer et ouvrir.
3. Cliquer sur **« Lancer la mesure »**.
4. Attendre le message de fin, puis récupérer `rapport-linux.txt` et `rapport-linux.json`.
5. Ouvrir la vidéo produite et regarder si le son est synchronisé (note sur 5).

**Sur ton téléphone Android** — 5 minutes

1. Copier l'APK sur le téléphone et l'installer (autoriser l'installation hors magasin, le temps du test).
2. **Activer le mode avion.**
3. Ouvrir l'application, cliquer sur **« Lancer la mesure »**.
4. Récupérer `rapport-android.txt`.
5. **Ouvrir la vidéo** dans le lecteur du téléphone : est-ce qu'elle se lit jusqu'au bout, avec le son ?
6. **La téléverser en brouillon sur TikTok** : acceptée ou refusée ?

**Puis me répondre, en quatre lignes** : la vidéo s'ouvre (oui/non) · le son est synchronisé (note sur 5) · TikTok l'accepte (oui/non) · la scène est fluide à l'œil (note sur 5).

## 6. Ce que je ne fais pas dans cette phase

- Aucune interface de montage, aucune chronologie, aucune scène multiple.
- Aucun sous-titre stylé (seulement un sous-titre simple pour vérifier l'alignement).
- Aucun de tes personnages définitifs : un dessin simple suffit pour prouver le tuyau. Tes SVG seront intégrés **un par un, en modules propres**, en partie 2 et en Phase 4.
- Aucun travail sur `main` : tout se passe sur `phase-1-prototype`.
- Aucune clé de signature, aucun secret, aucun fichier personnel dans le dépôt.

## 7. Ce que je te demande maintenant

1. **Approuver les critères** de `PHASE-1-CRITERES.md` (ou corriger des seuils).
2. **Approuver ce plan** (ou dire ce qui manque).
3. Confirmer que la **PR #1 (vision) peut être fusionnée** une fois que tu l'as relue — je ne la fusionne pas avant ton feu vert.

Ensuite, je crée la branche et j'écris la page de mesure. Rien ne démarre avant ces trois réponses.
