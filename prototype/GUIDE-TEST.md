# Guide de test — Phase 1

> Ce que tu fais toi-même, une fois les paquets compilés. Compte **10 minutes** sur Linux, **10 minutes** sur Android.
> Commande par commande, geste par geste. Si quelque chose échoue, copie-moi le message exact.

---

## Liens directs (vérifiés le 4 décembre 2026, compilation `07a6cb2`)

| Ce que tu télécharges | Lien |
|---|---|
| **Paquet Linux** (`.deb` + `.AppImage`, 204 Mo) | https://github.com/initDV/lectura-studio/actions/runs/47353771944 |
| **APK Android** (65,8 Mo) | https://github.com/initDV/lectura-studio/actions/runs/47353771872 |
| Exécutable Windows (65 Mo, à titre informatif) | https://github.com/initDV/lectura-studio/actions/runs/47353771852 |
| Page de toutes les compilations | https://github.com/initDV/lectura-studio/actions |

Sur chaque page de compilation : descendre jusqu'à la section **Artifacts** (en bas), puis cliquer sur le nom de l'archive.
L'archive contient un `.zip` : l'extraire avant de chercher le `.deb` ou l'`.apk`.

---

## A. Sur ton ProBook Ubuntu (Linux)

### A0. Voir ce qui est réellement dans le dossier (sans risque, sans `sudo`)

```bash
ls -lh ~/Téléchargements
```

- un fichier `lectura-studio-mesure-linux.zip` d'environ **204 Mo** → passe en A2
- un dossier `lectura-studio-mesure-linux/` (GitHub l'a peut-être déjà dézippé) → passe en A2, sans `unzip`
- rien de tout cela → va en A1, le téléchargement n'a pas abouti

### A1. Télécharger le paquet

1. Ouvrir directement : **https://github.com/initDV/lectura-studio/actions/runs/47353771944**
2. Descendre jusqu'à la section **Artifacts** (en bas de page).
3. Cliquer sur **`lectura-studio-mesure-linux`** (**204 Mo** : le modèle de voix de 63 Mo est dedans, c'est normal).
4. Vérifier qu'il est bien enregistré :
   ```bash
   ls -lh ~/Téléchargements/*.zip
   ```
   Si rien n'apparaît : `find ~ -name "*.zip" -size +100M 2>/dev/null` (il est ailleurs).

### A2. Extraire, puis **trouver** le paquet

L'archive ne place pas les fichiers à sa racine : elle conserve le chemin de compilation,
donc le `.deb` se trouve dans un sous-dossier **`deb/`**. C'est ce qui a fait échouer la commande
précédente.

```bash
cd ~/Téléchargements
# Si vous avez le .zip :
unzip -o lectura-studio-mesure-linux.zip -d lectura-mesure
# Si GitHub a déjà créé un dossier, adaptez simplement le chemin ci-dessous.
find ~/Téléchargements -maxdepth 4 \( -name "*.deb" -o -name "*.AppImage" \) 2>/dev/null
```

La dernière commande affiche le **chemin exact**. Exemple de ce qu'elle renvoie :

```
/home/rak/Téléchargements/lectura-mesure/deb/lectura-studio-mesure_0.1.0_amd64.deb
/home/rak/Téléchargements/lectura-mesure/appimage/lectura-studio-mesure_0.1.0_amd64.AppImage
```

**Installer le `.deb`** (remplace le chemin par celui affiché) :
```bash
sudo apt install "/home/rak/Téléchargements/lectura-mesure/deb/lectura-studio-mesure_0.1.0_amd64.deb"
```

**Ou lancer l'`.AppImage`, sans installation et sans `sudo`** :
```bash
chmod +x "/home/rak/Téléchargements/lectura-mesure/appimage/lectura-studio-mesure_0.1.0_amd64.AppImage"
"/home/rak/Téléchargements/lectura-mesure/appimage/lectura-studio-mesure_0.1.0_amd64.AppImage"
```

> Le `.AppImage` est souvent plus simple : pas de mot de passe, rien à installer, rien à désinstaller.
> Si le `.deb` pose problème, essaie l'`.AppImage` en premier.

### A3. Lancer l'application

- Par le menu : chercher **« Lectura Studio Mesure »**.
- Ou en ligne de commande : `lectura-studio-mesure`

La fenêtre s'ouvre. Tu dois voir **« Lectura Studio — mesure de la Phase 1 »**, trois boutons et un journal.

> **Si la fenêtre reste blanche ou se ferme aussitôt** : lance-la depuis un terminal
> (`lectura-studio-mesure 2>&1 | head -40`) et envoie-moi les 40 lignes. C'est un défaut à corriger,
> pas une erreur de ta part.

### A4. Les trois clics

1. Cliquer sur **« Lancer le diagnostic »**.
   → Un fichier `rapport-diagnostic.txt` se télécharge dans `~/Téléchargements`. **Garde-le.**
2. Cliquer sur **« Lancer la mesure »**.
   → Barre de progression. À la fin, **4 fichiers** arrivent dans `~/Téléchargements` :
   `voix.wav`, `mesure-15s.mp4`, `rapport-mesure.txt`, `rapport-mesure.json`.
   → Compter : 30 à 90 secondes.
3. Ouvrir **`mesure-15s.mp4`** (double-clic) et le regarder jusqu'au bout.

### A5. Ce que tu vérifies et me dis

| Question | Réponse attendue |
|---|---|
| La vidéo s'ouvre-t-elle ? | oui / non |
| Entends-tu la voix ? | oui / non |
| La voix est-elle synchronisée avec les lèvres et le texte ? | note sur 5 |
| La scène te paraît-elle fluide (pas de saccade) ? | note sur 5 |
| Le sous-titre est-il lisible ? | oui / non |

### A6. Ce que tu m'envoies

- `rapport-mesure.txt` et `rapport-mesure.json` (les deux, tels quels)
- `rapport-diagnostic.txt`
- tes 5 réponses ci-dessus

**Où les trouver** : `~/Téléchargements`. Tu peux me les coller dans la conversation, ou les déposer dans le dépôt si tu préfères.

### A7. Si l'application ne démarre pas

```bash
lectura-studio-mesure 2>&1 | head -40
```
Copie-moi les 40 lignes. C'est le message d'erreur exact qui permet de corriger.

### A8. Un script pour te dire où tu en es

Depuis la racine du dépôt cloné (si tu l'as) :

```bash
node prototype/tools/verifier-artefacts.mjs ~/Téléchargements
```

Il liste ce qu'il trouve, donne la commande exacte à copier, et signale les archives non extraites.
Si tu n'as pas le dépôt, saute cette étape : les commandes de A2 suffisent.

---

## Dépannage Linux — les trois erreurs que tu as vues

| Message | Cause | Solution |
|---|---|---|
| `unzip: cannot find or open lectura-studio-mesure-linux.zip` | Le fichier n'est pas dans `~/Téléchargements` (téléchargement non abouti, ou autre nom, ou autre dossier) | `ls -lh ~/Téléchargements` puis `find ~ -name "*.zip" -size +100M 2>/dev/null` |
| `sudo: Authentication failed` | Le mot de passe tapé n'est pas celui du compte (ou pas de droits `sudo`) | Utiliser l'**AppImage** (A2, seconde option) : aucun mot de passe n'est demandé |
| `Le fichier ./lectura-studio-mesure_0.1.0_amd64.deb ... n'est pas pris en charge` | Le fichier n'existe pas à cet endroit : il est dans `deb/` après extraction | Utiliser le **chemin exact** donné par `find` (A2) |

**Astuce** : dans un terminal, `Tab` complète automatiquement les noms de fichiers.
Tape `sudo apt install "./lectura-mesure/deb/lect` puis `Tab` : le nom se complète tout seul, ce qui évite les fautes.

---

## B. Sur ton téléphone Android

### B1. Télécharger l'APK

1. Ouvrir directement : **https://github.com/initDV/lectura-studio/actions/runs/47353771872**
2. Descendre jusqu'à la section **Artifacts** (en bas de la page).
3. Télécharger l'artefact **`lectura-studio-mesure-android`** (**65,8 Mo**), l'extraire.
4. Dans le dossier extrait, repérer le fichier `.apk` (chemin après extraction : généralement
   `app/outputs/apk/universal/release/app-universal-release.apk` ou `…/aarch64/release/app-aarch64-release.apk`).

### B2. Transférer et installer

**Par câble USB**
```bash
adb devices                      # doit afficher ton téléphone
adb install -r chemin/vers/app.apk
```
**Sans câble** : envoyer l'APK par courriel à toi-même ou par câble USB en mode « transfert de fichiers »,
puis l'ouvrir avec le gestionnaire de fichiers du téléphone.

À l'installation, Android demandera d'autoriser **« l'installation d'applications inconnues »** pour
l'application qui sert à ouvrir l'APK (Fichiers ou Chrome). C'est normal : **cet APK est signé en
débogage**, pas avec une clé d'auteur. Tu peux retirer l'autorisation après le test.

### B3. Le test, en mode avion

1. **Activer le mode avion** (balayer vers le bas → icône avion).
2. Ouvrir **« Lectura Studio Mesure »**.
3. Appuyer sur **« Lancer le diagnostic »**.
   → Le fichier `rapport-diagnostic.txt` arrive dans le dossier **Téléchargements** du téléphone.
4. Appuyer sur **« Lancer la mesure »**.
   → Attendre (30 à 90 secondes). 4 fichiers arrivent dans **Téléchargements**.
5. Ouvrir **`mesure-15s.mp4`** dans le lecteur du téléphone (Galerie ou Fichiers).
6. **TikTok** : ouvrir TikTok, appuyer sur **+**, choisir **Importer** (ou « Upload »), sélectionner
   `mesure-15s.mp4`, ne rien modifier, et aller jusqu'à l'écran de publication.
   → **Ne publie pas** : il suffit d'arriver à l'aperçu sans message d'erreur.

### B4. Ce que tu vérifies et me dis

| Question | Réponse attendue |
|---|---|
| La vidéo s'ouvre-t-elle dans le lecteur du téléphone ? | oui / non |
| Le son est-il audible et synchronisé ? | note sur 5 |
| Le fichier a-t-il été accepté par TikTok (aperçu sans erreur) ? | oui / non |
| La scène est-elle fluide à l'œil ? | note sur 5 |
| Le dossier Téléchargements contient-il bien les 4 fichiers ? | oui / non |

### B5. Ce que tu m'envoies

- `rapport-mesure.txt` (le fichier du téléphone, pas celui du PC)
- tes 5 réponses ci-dessus
- le modèle du téléphone et la version d'Android (Réglages → À propos du téléphone)

### B6. Si Android refuse l'installation — les six causes possibles

Il faut **le message exact**, mot pour mot : c'est lui qui désigne la cause.

| Message affiché | Cause | Solution |
|---|---|---|
| **« Application non installée »** sans autre détail, ou **« incompatible avec votre appareil »** | L'APK ne contient pas l'architecture du téléphone (il était compilé pour `arm64` seulement) | **APK corrigé** (multi-architectures) : retélécharger |
| **« Votre appareil n'est pas compatible »**, **« nécessite une version plus récente d'Android »** | Tauri vise **Android 7.0 (API 24)** minimum ; si le téléphone est plus ancien, c'est bloquant | Me dire la version d'Android (Réglages → À propos) |
| **« Élément bloqué par Play Protect »** | Play Protect refuse un APK signé en débogage | Appuyer sur **« Installer quand même »** / **Plus de détails → Installer quand même** |
| **« Ce fichier est dangereux »** ou l'installation ne démarre pas | Fichier incomplet (`.zip` non extrait, ou téléchargement interrompu) | Extraire l'archive, vérifier la taille (65 Mo) |
| **« Aucune application pour ouvrir ce type de fichier »** | L'APK est encore **dans** le `.zip` | Extraire, puis ouvrir le `.apk` |
| **« Installation bloquée par une autre application »** | Un profil professionnel ou un antivirus bloque | Désactiver temporairement, ou tester sur un autre compte |

**Ce qu'il me faut de toi, même si tu ne réussis pas :**
1. le **message exact** (une photo de l'écran suffit, ou le texte tapé à la main) ;
2. la **version d'Android** (Réglages → À propos du téléphone → Version d'Android) ;
3. le **modèle** du téléphone.

Avec ces trois informations, je sais si le problème vient de l'APK (de mon côté) ou du téléphone (et je propose alors la mesure sur ton ProBook seulement, avec une marche de repli).

---

## C. Ce que je fais de tes réponses

1. Je recopie tes chiffres dans le tableau **C1 → C10**, Linux et Android.
2. Je donne **GO**, **GO sous réserve** ou **NO-GO**, selon la règle écrite dans `PHASE-1-CRITERES.md` — pas selon mon impression.
3. Si NO-GO : j'applique **une seule** marche de repli, je remesure, et je m'arrête au plus tard après la deuxième marche.
4. Si GO : je passe à la **partie 2** (vrai prototype avec sous-titres, puis Phase 2), après ta validation.

## D. Rappel des limites, pour que rien ne soit une surprise

- Ce prototype **n'a pas** de timeline, pas de scènes multiples, pas de montage : c'est volontaire.
- La voix dépend d'un modèle de ~63 Mo téléchargé à la compilation par l'automatisation, **pas** embarqué dans le dépôt.
- Les paquets sont **non signés** (Linux) et **signés en débogage** (Android) : c'est un test technique, pas une version publiable.
- Windows est compilé par l'automatisation **sans test** : tu n'as pas de PC Windows.
