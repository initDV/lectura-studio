# Guide de test — Phase 1

> Ce que tu fais toi-même. Compte **10 minutes** sur Linux, **10 minutes** sur Android.
> Commande par commande, geste par geste. Si quelque chose échoue, copie-moi le message exact.

---

## Les liens à utiliser (les seuls)

Ces liens pointent vers une **version stable**. Contrairement aux pages de compilation, il n'y a
**aucune archive à extraire** : le clic télécharge directement le fichier.

| Ce que tu télécharges | Lien direct |
|---|---|
| **Linux, sans installation** (recommandé) `.AppImage`, 140 Mo | https://github.com/initDV/lectura-studio/releases/download/phase1-mesure/Lectura.Studio.Mesure_0.1.0_amd64.AppImage |
| **Linux, installation classique** `.deb`, 65 Mo | https://github.com/initDV/lectura-studio/releases/download/phase1-mesure/Lectura.Studio.Mesure_0.1.0_amd64.deb |
| **Android, téléphone récent** (arm64-v8a), 69 Mo | https://github.com/initDV/lectura-studio/releases/download/phase1-mesure/Lectura-Studio-Mesure-arm64-v8a.apk |
| **Android, téléphone ancien** (armeabi-v7a), 68 Mo | https://github.com/initDV/lectura-studio/releases/download/phase1-mesure/Lectura-Studio-Mesure-armeabi-v7a.apk |
| Page de la version (tous les fichiers) | https://github.com/initDV/lectura-studio/releases/tag/phase1-mesure |
| Exécutable Windows (informatif, tu ne le testes pas) | https://github.com/initDV/lectura-studio/releases/download/phase1-mesure/lectura-studio-mesure.exe |

**Les deux changements depuis la dernière fois :**
1. **Plus d'archive `.zip`.** Le fichier se télécharge directement : c'est ce qui faisait échouer
   `unzip` et la commande `./lectura-studio-mesure_0.1.0_amd64.deb` (le fichier n'était pas là).
2. **Les APK sont maintenant signés.** Ceux de la fois précédente ne l'étaient **pas**, et Android
   refuse purement et simplement un APK non signé. C'était très probablement la cause de
   « impossible de l'installer ».

---

## A. Sur ton ProBook Ubuntu (Linux)

### A1. Télécharger l'AppImage (une seule fois)

Cliquer sur ce lien — il télécharge **140 Mo**, c'est normal (le modèle de voix est dedans) :

https://github.com/initDV/lectura-studio/releases/download/phase1-mesure/Lectura.Studio.Mesure_0.1.0_amd64.AppImage

Le navigateur le place dans `~/Téléchargements`. Vérifier :

```bash
ls -lh ~/Téléchargements/Lectura*
```

Tu dois voir une ligne avec `...amd64.AppImage` et **140M**.

> Si tu ne vois rien : le téléchargement n'a pas abouti. Clique à nouveau sur le lien.

### A2. Rendre le fichier exécutable et le lancer — **sans `sudo`, sans mot de passe**

```bash
chmod +x ~/Téléchargements/Lectura.Studio.Mesure_0.1.0_amd64.AppImage
~/Téléchargements/Lectura.Studio.Mesure_0.1.0_amd64.AppImage
```

La fenêtre doit s'ouvrir avec **« Lectura Studio — mesure de la Phase 1 »**, trois boutons et un journal.

> **« Permission denied »** → la commande `chmod +x` n'a pas été faite, ou le chemin est faux.
> Refais les deux lignes ci-dessus, l'une après l'autre.
>
> **La fenêtre reste blanche ou se ferme aussitôt** → relance-la en gardant les messages :
> ```bash
> ~/Téléchargements/Lectura.Studio.Mesure_0.1.0_amd64.AppImage 2>&1 | head -40
> ```
> Copie-moi les 40 lignes : c'est un défaut à corriger de mon côté.

### A3. Les trois clics

1. Cliquer sur **« Lancer le diagnostic »**.
   → Un fichier `rapport-diagnostic.txt` arrive dans `~/Téléchargements`. **Garde-le.**
2. Cliquer sur **« Lancer la mesure »**.
   → Une barre de progression. À la fin, **4 fichiers** arrivent dans `~/Téléchargements` :
   `voix.wav`, `mesure-15s.mp4`, `rapport-mesure.txt`, `rapport-mesure.json`.
   → Compter **30 à 90 secondes**.
3. Ouvrir **`mesure-15s.mp4`** (double-clic) et le regarder jusqu'au bout.

### A4. Ce que tu vérifies et me dis

| Question | Réponse attendue |
|---|---|
| La vidéo s'ouvre-t-elle ? | oui / non |
| Entends-tu la voix ? | oui / non |
| La voix est-elle synchronisée avec les lèvres et le texte ? | note sur 5 |
| La scène te paraît-elle fluide (pas de saccade) ? | note sur 5 |
| Le sous-titre est-il lisible ? | oui / non |


### A4 bis. Si le diagnostic affiche un message en rouge

Recopie-moi la ligne exacte. Voici ce que chaque cas veut dire :

| Message | Sens | Suite |
|---|---|---|
| `H.264 INDISPONIBLE en 1080 x 1920` | Ton encodeur refuse la grande taille ; l'export tentera 720 x 1280 | Lance quand même la mesure : la vidéo sortira en 720 x 1280 et le rapport le dira |
| `Essais de codecs : ... non · ... non` | Aucun codec H.264 accepté | Envoie-moi la ligne : c'est un NO-GO matériel, pas ta faute |
| `Voix INUTILISABLE : ...` | Le modèle de voix ne se charge pas | Envoie-moi le message : la mesure s'arrêtera là, c'est voulu |
| `Voix chargée et testée : ...` | Tout va bien | Continue |

### A5. Ce que tu m'envoies

- `rapport-mesure.txt` et `rapport-mesure.json` (les deux, tels quels)
- `rapport-diagnostic.txt`
- tes 5 réponses ci-dessus

**Où** : `~/Téléchargements`. Tu peux les coller dans la conversation.

> **Seulement si tu préfères installer le `.deb`** (facultatif, demande ton mot de passe) :
> ```bash
> sudo apt install ~/Téléchargements/Lectura.Studio.Mesure_0.1.0_amd64.deb
> ```
> Puis lancer par le menu, en cherchant **« Lectura Studio Mesure »**.
> Si `sudo` refuse le mot de passe : **n'insiste pas**, l'AppImage de A2 fait exactement la même chose.

### A6. Un script pour te dire où tu en es

Depuis la racine du dépôt cloné (si tu l'as) :

```bash
node prototype/tools/verifier-artefacts.mjs ~/Téléchargements
```

Il liste ce qu'il trouve et signale ce qui manque. Si tu n'as pas le dépôt, saute cette étape.

---

## B. Sur ton téléphone Android

### B1. Choisir le bon APK — **c'est ici que ça a échoué la dernière fois**

Il y a deux fichiers pour deux générations de téléphones. Prendre **d'abord** celui-ci :

**APK 1 — Téléphone récent (la quasi-totalité depuis 2016) — `arm64-v8a`, 69 Mo**
https://github.com/initDV/lectura-studio/releases/download/phase1-mesure/Lectura-Studio-Mesure-arm64-v8a.apk

**APK 2 — Si l'APK 1 refuse de s'installer : téléphone ancien / entrée de gamme — `armeabi-v7a`, 68 Mo**
https://github.com/initDV/lectura-studio/releases/download/phase1-mesure/Lectura-Studio-Mesure-armeabi-v7a.apk

Ouvrir le lien **directement sur le téléphone** (dans Chrome). Le fichier arrive dans
**Téléchargements** du téléphone, avec un nom qui commence par `Lectura-Studio-Mesure-`.

> Le fichier doit peser environ **69 Mo**. S'il pèse quelques centaines de kilo-octets,
> c'est une page web enregistrée par erreur, pas l'APK.

### B2. Installer

1. Ouvrir le fichier depuis la notification de téléchargement, ou **Fichiers → Téléchargements**.
2. Android affiche **« Pour votre sécurité, votre téléphone n'est pas autorisé à installer
   des applications inconnues »** (ou une variante).
   → Appuyer sur **Paramètres**, puis activer **« Autoriser depuis cette source »** pour Chrome
   (ou pour Fichiers).
   → Revenir en arrière, puis appuyer sur **Installer**.
3. Si **Play Protect** affiche « Application non vérifiée » :
   → **Plus de détails** → **Installer quand même**. C'est normal : l'APK est signé avec une clé
   de test, pas avec une clé d'auteur.
4. Si Android demande de **désinstaller l'ancienne version**, accepter : l'ancienne ne s'installait pas.

Tu peux retirer l'autorisation « applications inconnues » après le test.

### B3. Le test, en mode avion

1. **Activer le mode avion** (balayer vers le bas → icône avion). Cela prouve que tout fonctionne
   hors ligne.
2. Ouvrir **« Lectura Studio Mesure »**.
3. Appuyer sur **« Lancer le diagnostic »**.
   → `rapport-diagnostic.txt` arrive dans **Téléchargements** du téléphone.
4. Appuyer sur **« Lancer la mesure »**.
   → Attendre 30 à 90 secondes. 4 fichiers arrivent dans **Téléchargements**.
5. Ouvrir **`mesure-15s.mp4`** (Galerie ou Fichiers).
6. **TikTok** : ouvrir TikTok, appuyer sur **+**, choisir **Importer**, sélectionner `mesure-15s.mp4`,
   ne rien modifier, aller jusqu'à l'écran de publication.
   → **Ne publie pas.** Il suffit d'arriver à l'aperçu sans message d'erreur.

### B3 bis. Si un message rouge apparaît sur le téléphone

C'est le cas le plus important : recopie-moi la ligne, ou fais une capture. Les messages possibles
sont les mêmes qu'en A4 bis (voir plus haut). Le diagnostic teste maintenant **la voix réelle**,
donc il prend une quinzaine de secondes de plus : c'est normal, il charge 61 Mo de modèle.

### B4. Ce que tu vérifies et me dis

| Question | Réponse attendue |
|---|---|
| La vidéo s'ouvre-t-elle dans le lecteur du téléphone ? | oui / non |
| Le son est-il audible et synchronisé ? | note sur 5 |
| Le fichier a-t-il été accepté par TikTok (aperçu sans erreur) ? | oui / non |
| La scène est-elle fluide à l'œil ? | note sur 5 |
| Le dossier Téléchargements contient-il bien les 4 fichiers ? | oui / non |

### B5. Ce que tu m'envoies

- `rapport-mesure.txt` (celui du téléphone, pas celui du PC)
- tes 5 réponses ci-dessus
- le **modèle** du téléphone et la **version d'Android** (Réglages → À propos du téléphone)

### B6. Si Android refuse encore l'installation — les causes, dans l'ordre

Le **message exact** désigne la cause. Recopie-le mot pour mot (ou une photo de l'écran).

| Message affiché | Cause | Ce que tu fais |
|---|---|---|
| « Application non installée », « incompatible avec votre appareil », « pas d'ABI compatible » | Mauvaise architecture | Prendre l'**APK 2** (`armeabi-v7a`) |
| « Application non installée » alors que l'APK 2 échoue aussi | Conflit avec l'ancienne version | Désinstaller « Lectura Studio Mesure » dans Réglages → Applications, puis réinstaller |
| « Votre appareil n'est pas compatible » / « nécessite une version plus récente » | Le téléphone est plus ancien qu'Android 7.0 (API 24) | Me dire la version d'Android : c'est bloquant pour cette voie |
| « Élément bloqué par Play Protect » | APK signé avec une clé de test | **Plus de détails → Installer quand même** |
| « Ce fichier est dangereux », rien ne se passe | Fichier incomplet (téléchargement interrompu) | Vérifier la taille (≈ 69 Mo), retélécharger |
| « Aucune application pour ouvrir ce type de fichier » | Le lien a été enregistré comme page web, pas comme fichier | Rouvrir le lien dans Chrome, ne pas « Enregistrer la page » |
| « Installation bloquée par une autre application » | Profil professionnel, antivirus, ou contrôle parental | Réessayer sur un compte personnel, ou désactiver temporairement |

**Ce qu'il me faut de toi, même si tu ne réussis pas :**
1. le **message exact** ;
2. la **version d'Android** (Réglages → À propos du téléphone → Version d'Android) ;
3. le **modèle** du téléphone.

Avec ces trois informations, je sais si le défaut est de mon côté (APK) ou du côté du téléphone —
et je propose alors la mesure sur ton ProBook seulement, avec une marche de repli.

---

## C. Ce que je fais de tes réponses

1. Je recopie tes chiffres dans le tableau **C1 → C10**, Linux et Android.
2. Je donne **GO**, **GO sous réserve** ou **NO-GO**, selon la règle écrite dans `PHASE-1-CRITERES.md`
   — pas selon mon impression.
3. Si NO-GO : j'applique **une seule** marche de repli, je remesure, et je m'arrête au plus tard
   après la deuxième marche.
4. Si GO : la suite, après ta validation.

## D. Rappel des limites, pour que rien ne soit une surprise

- Ce prototype **n'a pas** de timeline, pas de scènes multiples, pas de montage : c'est volontaire.
- La voix dépend d'un modèle d'environ 63 Mo téléchargé à la compilation par l'automatisation,
  **pas** embarqué dans le dépôt.
- Linux : paquets **non signés** (normal hors magasin d'applications). Android : signé avec une
  **clé de test jetable**, créée pendant la compilation et jamais conservée.
- Windows est compilé par l'automatisation **sans test** : tu n'as pas de PC Windows.
