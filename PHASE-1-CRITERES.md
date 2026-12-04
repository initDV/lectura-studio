# Phase 1 — Critères de réussite (écrits avant toute mesure)

> **Règle de base** : ce document est figé **avant** le premier essai. Les seuils ne bougent pas après coup, même si le résultat est décevant.
> Rédigé le 4 décembre 2026 · **Approuvé le 4 décembre 2026, avec une modification** (C6 : 45 s de limite, 30 s de confort, ordinateur ancien).
> Les autres critères sont inchangés. Aucune mesure n'a encore été faite.

---

## 1. Ce que la Phase 1 doit prouver

**Une seule question** : la famille A (cœur web emballé par Tauri) sait-elle produire, **sur ta machine Linux et sur ton téléphone Android**, une vidéo de **15 secondes, 9:16, MP4 H.264 + AAC**, qui s'ouvre dans le lecteur du téléphone et reste acceptable pour TikTok ?

Ce n'est pas une démonstration jolie. C'est un **go / no-go**. Si c'est no-go, on bascule (section 6), sans s'entêter.

## 2. Les cibles de mesure

| Cible | Matériel | Qui mesure | Statut du test |
|---|---|---|---|
| **Linux** | HP ProBook sous Ubuntu (ton poste) | Toi, en cliquant un bouton dans l'application ; j'analyse le rapport produit | **Obligatoire** |
| **Android** | Ton téléphone | Toi, en cliquant un bouton dans l'application ; j'analyse le rapport produit | **Obligatoire** |
| **Windows** | Machine GitHub (automatisation) | Moi | **Informatif** — compilé et testé automatiquement, pas de critère go/no-go, pas testé par toi |

## 3. Le protocole, identique sur les deux cibles

1. L'application démarre **hors ligne** (mode avion sur Android).
2. Un écran unique affiche un personnage dans un décor simple et le texte de test (une phrase française de 15 s de parole environ).
3. L'écran propose un bouton **« Lancer la mesure »**.
4. L'application :
   - joue la scène 10 secondes en mesurant la fluidité image par image ;
   - synthétise la voix **localement** et mesure le temps de synthèse ;
   - exporte 15 s en 1080 × 1920, 30 images/s, H.264 + AAC ;
   - **relit son propre fichier** (démultiplexage) pour vérifier qu'il contient bien les deux pistes, la bonne durée et le bon nombre d'images ;
   - écrit un **rapport** lisible (JSON + texte) et enregistre la vidéo.
5. **Trois mesures consécutives**. On retient la **médiane**. Si l'écart entre la plus rapide et la plus lente dépasse 25 %, on recommence une série : le résultat n'est pas stable, donc il ne prouve rien.

## 4. Les critères go / no-go

### Obligatoires (un seul rouge = no-go sur cette cible)

| # | Critère | Seuil | Mesuré par |
|---|---|---|---|
| **C1** | Format du fichier | MP4, piste vidéo **H.264** (`avc1`), piste audio **AAC-LC** (`mp4a`), 1080 × 1920, 30 i/s, espace couleur yuv420p, index (`moov`) placé **avant** les données | Auto-vérification dans l'application + `ffprobe` si installé |
| **C2** | Durée et images | 15,0 s ± 0,2 s et **450 images ± 2** | Auto-vérification |
| **C3** | Synchronisation son / image | Décalage inférieur à **100 ms** sur toute la durée | Auto-vérification + ton œil (voir C7) |
| **C4** | Lecture sur le téléphone | Le fichier **s'ouvre et se lit jusqu'au bout** dans le lecteur par défaut du téléphone, son audible | **Toi** |
| **C5** | Acceptable pour TikTok | Téléversement en **brouillon** accepté sans erreur, aperçu non dégradé | **Toi** |
| **C6** | Temps d'export — Linux | **≤ 45 s** (3 × la durée de la vidéo). Confort : **≤ 30 s**. *Modifié par toi le 4 décembre : ordinateur ancien.* | Application |
| **C7** | Temps d'export — Android | **≤ 45 s** (soit 3 × la durée). Confort : ≤ 30 s | Application |
| **C8** | Fluidité de la scène | Aperçu ≥ **28 i/s** en moyenne **et** moins de **5 %** des images au-delà de 40 ms, sur 10 s | Application |
| **C9** | Voix hors ligne en français | Synthèse de 15 s de parole en **≤ 3 s** (Linux) et **≤ 6 s** (Android), sans réseau | Application |
| **C10** | Décodage différé | La vidéo exportée **ne saccade pas** et ses lèvres restent alignées (note ≥ 4/5) | **Toi** |

### Informatifs (ne bloquent pas, mais on les note)

| # | Critère | Seuil visé |
|---|---|---|
| C11 | Taille du fichier | ≤ 30 Mo pour 15 s |
| C12 | Débit vidéo | entre 4 et 12 Mbit/s |
| C13 | Taille de l'application installée | ≤ 150 Mo, modèle de voix compris |
| C14 | Démarrage de l'application | ≤ 3 s |
| C15 | Windows (automatisation seulement) | compilation réussie, fichier produit, format vérifié |

## 5. Comment se prend la décision

| Résultat | Conclusion | Suite |
|---|---|---|
| Tous les obligatoires verts sur **Linux et Android** | **GO** | Famille A confirmée. Phase 1 partie 2 (le vrai prototype avec sous-titres), puis Phase 2. |
| Linux vert, Android rouge sur **C7 ou C8 seulement** (lenteur, fluidité) | **GO sous réserve** | On continue, avec un objectif de performance ajouté à un correctif dédié. Le format n'est pas en cause. |
| Rouge sur **C1, C2, C3, C4 ou C5** sur **une** cible | **NO-GO sur cette cible** | On applique la marche de repli correspondante (section 6), une seule fois, et on remesure. |
| Rouge sur une cible **après la marche de repli** | **NO-GO** | On arrête la famille A pour cette cible. La décision de changer de famille est **la tienne**. |
| Rouge sur **les deux** cibles | **NO-GO global** | Bascule vers l'alternative, avec un rapport chiffré qui explique pourquoi. |

**Budget d'effort, écrit d'avance** : au maximum **trois tentatives par cible**, et **deux marches de repli au total**. Au-delà, je m'arrête et je te rends le rapport. Je n'enchaîne pas les correctifs en espérant que ça passe.

## 6. L'échelle de repli (dans cet ordre, jamais sauter une marche)

| Marche | Si… | Alors… | Coût |
|---|---|---|---|
| **0** | Tout est vert | Rien à faire | — |
| **1** | Linux : **son** refusé ou absent (AAC) | Encoder le son avec un outil natif lancé par Tauri, l'image restant produite par le web | Moyen : un binaire à empaqueter |
| **2** | Linux : **image** refusée (WebKitGTK ne sait pas encoder en H.264) | Confier l'encodage complet à un outil natif lancé par Tauri ; l'interface reste web | Plus lourd : dépendance externe à surveiller (licence) |
| **3** | Android : format ou vitesse inacceptables | Encodeur natif Android (`MediaCodec` + `MediaMuxer`) exposé à l'interface web par un greffon | Moyen : vraie compétence Android |
| **4** | Deux marches n'ont pas suffi | **Bascule de famille** : B (Godot) ou D (Compose) — **décidée avec toi**, jamais par moi seul | Élevé : on réécrit |

Chaque marche est mesurée avec **les mêmes critères** (C6 : 45 s de limite, 30 s de confort). Un repli qui passe les critères est un succès, pas un échec : ce qui compte est que tu aies ta vidéo.

## 7. Ce qui ne compte pas comme un échec

- Le premier export est lent parce que le modèle de voix se charge : on ignore le premier essai, on garde les suivants.
- Un `ffprobe` absent : ce n'est pas une erreur, l'auto-vérification intégrée le remplace.
- Une différence de couleur ou de police entre les systèmes : ce n'est pas un critère de cette phase.
- Une lenteur de la machine pendant une compilation : ce n'est pas une mesure de produit.

## 8. Ce que je ne peux pas faire depuis mon environnement

Pour être clair avant de commencer : **mon bac à sable n'a ni navigateur, ni Rust, ni Java, ni SDK Android, ni ffmpeg.** Je ne peux donc pas :

- mesurer ton ProBook ni ton téléphone (personne ne le peut à ma place) ;
- compiler l'application ici.

Ce que je fais à la place :

- j'écris le code et les tests ;
- je lance la **compilation et les tests automatiques par GitHub Actions** (Linux et Windows) et je te donne les liens ;
- les paquets produits (`.deb`, `.AppImage`, `.apk`) sont publiés en artefact de version, **signés en débogage** pour cette phase — aucune clé de signature personnelle n'entre dans le dépôt ;
- j'analyse les rapports que l'application produit chez toi.

## 9. Ton rôle — le test que tu fais toi-même

Trois étapes, moins de dix minutes :

1. **Sur ton ProBook Ubuntu** : télécharger le paquet depuis le lien que je donne, l'installer, ouvrir l'application, cliquer sur **« Lancer la mesure »**, attendre, puis me renvoyer les deux fichiers produits (`rapport-linux.txt` et `rapport-linux.json`) et **ouvrir la vidéo**.
2. **Sur ton téléphone Android** : installer l'APK, **activer le mode avion**, ouvrir l'application, cliquer sur **« Lancer la mesure »**, me renvoyer `rapport-android.txt`, puis **ouvrir la vidéo dans le lecteur du téléphone** et **la téléverser en brouillon sur TikTok**.
3. **Me dire**, en une phrase chacun : la vidéo s'ouvre-t-elle ? (oui/non) · le son est-il synchronisé ? (note sur 5) · TikTok l'accepte-t-il ? (oui/non) · la scène est-elle fluide à l'œil ? (note sur 5).

## 10. Validation de ces critères

Tant que ce document n'est pas approuvé, **aucune mesure n'est lancée** et **aucun code n'est écrit**.

- [x] J'approuve les critères C1 à C10 et les seuils — **approuvé le 4 décembre 2026**, avec C6 ramené à 45 s / 30 s.
- [x] J'approuve la règle de décision et l'échelle de repli — **approuvé**.
- [x] J'approuve le budget d'effort (3 tentatives par cible, 2 marches) — **approuvé**.

**Version applicable : celle-ci.** Tout changement de seuil ultérieur sera écrit ici, daté, et jamais appliqué rétroactivement à une mesure déjà faite.
