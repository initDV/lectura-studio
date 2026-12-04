# Vision — Lectura Studio

> Document de référence du produit. Il répond à trois questions : **à quoi ça sert**, **pour qui**, et **qu'est-ce qu'on livre d'abord**.
> Dernière mise à jour : 4 décembre 2026 · Phase 0 · Statut : **vision validée le 4 décembre 2026**, corrections ponctuelles possibles (voir ETAT.md, décision D1).

---

## 1. En une phrase

**Lectura Studio transforme un texte en vidéo pédagogique verticale** : des personnages animés disent le texte dans une scène, avec des sous-titres, des schémas et des hologrammes, puis on exporte une vidéo prête pour TikTok, YouTube ou Shorts.

## 2. Le problème que ça résout

Faire une vidéo pédagogique courte aujourd'hui, c'est enchaîner cinq métiers :

1. écrire le texte ;
2. enregistrer sa voix (micro, silence, reprises) ;
3. filmer ou animer quelque chose ;
4. monter, découper, caler le son ;
5. sous-titrer et exporter au bon format.

Chaque étape a son outil, souvent payant, souvent en ligne. Résultat : une vidéo de 60 secondes coûte plusieurs heures, et la plupart des enseignants abandonnent après quelques essais.

Lectura Studio supprime les étapes 2 à 5 : **on écrit, on choisit un personnage, on exporte**. Le texte reste la seule chose à écrire.

## 3. Pour qui

**Public principal** — celles et ceux qui expliquent quelque chose et veulent le publier en vidéo courte :

- enseignants du primaire, du secondaire et du supérieur ;
- formateurs, animateurs d'associations, agents de vulgarisation ;
- parents qui instruisent à la maison ;
- créateurs de contenu éducatif qui publient depuis un téléphone.

Leur point commun : **ils ne sont pas monteurs**, ils publient régulièrement (une vidéo par semaine ou par jour), et leur matériel est modeste.

**Public secondaire** — créateurs de contenu court qui veulent un personnage récurrent et une identité visuelle stable.

**Ce que le logiciel n'est pas** : un jeu vidéo, un montage de rushes filmés, un réseau social, un service en ligne, un logiciel payant.

## 4. Contraintes assumées dès le départ

Ces contraintes ne sont pas des options, elles orientent tous les choix techniques :

| Contrainte | Conséquence concrète |
|---|---|
| **Hors ligne complet** | Aucun compte, aucun serveur, aucune statistique. Tout fonctionne en mode avion. |
| **Gratuit** | Outils et bibliothèques gratuits uniquement. Pas de service payant caché. |
| **Trois systèmes** | Android, Windows, Linux, à partir d'un seul projet si possible. |
| **Matériel modeste** | Téléphones Android d'entrée de gamme, ordinateurs de quelques années. Démarrage rapide, application légère. |
| **Connexion coûteuse ou instable** | L'installation doit tenir dans un téléchargement raisonnable ; rien ne doit dépendre du réseau après installation. |
| **Une seule personne + des agents** | Le code doit être lisible, testable, et les outils faciles à installer depuis un terminal Linux. |
| **Vérifiable** | Chaque fin de phase produit quelque chose que tu ouvres : une vidéo, une application, une capture. |

## 5. Ce que fait le logiciel (à terme)

1. **Écrire** un texte, le découper en répliques.
2. **Choisir** un ou plusieurs personnages (dessins vectoriels), un décor.
3. **Écouter** le logiciel prononcer le texte avec une **voix locale**, pendant que la bouche et les gestes s'animent.
4. **Habiller** : sous-titres synchronisés, schémas, hologrammes.
5. **Mettre en scène** : caméra, transitions, musique et bruitages.
6. **Exporter** une vidéo MP4 verticale (9:16) et horizontale (16:9), prête à publier.

À terme, l'outil fonctionne comme un **logiciel de montage** : plusieurs scènes, une chronologie, des dialogues entre personnages, des décors, une caméra et du son.

## 6. La première version minimale (V1)

**La promesse à tenir : « je colle un texte, je clique, j'obtiens une vidéo verticale publiable ».**

La V1 contient **exactement** ceci — ni plus, ni moins :

| # | Élément de la V1 | Critère de réussite observable |
|---|---|---|
| 1 | **Un texte**, une seule scène, découpé en phrases | Une vidéo de 30 à 90 secondes à partir d'un texte collé |
| 2 | **Un personnage** dans un décor simple | Le personnage est visible, articulé, lisible sur téléphone |
| 3 | **Une voix hors ligne** en français, au moins une | Le son sort sans réseau, le débit est réglable |
| 4 | **Des sous-titres** synchronisés | Lisibles sur un téléphone, sans couper les mots |
| 5 | **Un export 9:16** (1080 × 1920), avec son | Le fichier s'ouvre sur téléphone, ordinateur, et se téléverse sur TikTok/YouTube |
| 6 | **Un écran unique** : texte, aperçu, bouton Exporter | Aucun manuel nécessaire ; un non-monteur comprend seul |

**Ce qui est volontairement exclu de la V1** (et ne doit pas être commencé avant validation de la V1) :

plusieurs scènes · chronologie · dialogues entre deux personnages · caméra animée · musique et bruitages · schémas · hologrammes · décors multiples · éditeur de sous-titres fin · thèmes et couleurs personnalisables · plusieurs langues · import de projets · collaboration · version web publique.

> Règle : tout ce qui n'est pas dans ce tableau est **hors périmètre V1**. Si une idée arrive en route, elle va dans la section 8 ou dans ETAT.md, pas dans le travail en cours.

## 7. Ordre de livraison des plateformes

Le même cœur logiciel servira les trois systèmes. L'ordre de livraison reste à décider (décision **D2** dans ETAT.md) :

- **Proposition A** : Linux (ton poste, le plus rapide à déboguer) → Windows → Android.
- **Proposition B** : Android d'abord, parce que ton public publie depuis un téléphone.

Dans les deux cas, l'architecture doit rester la même : ce qui change, c'est l'enveloppe et le calendrier, pas le code.

## 8. Après la V1 — l'horizon

**V2 — le studio de montage**
Scènes multiples, chronologie, dialogues entre personnages, décors, caméra, musique et bruitages.

**V3 — la couche pédagogique**
Schémas animés, hologrammes, sous-titres stylés, modèles de scénarios pédagogiques (planches, cartes, chronologies), import de sous-titres SRT/VTT, formats 16:9 et carré.

**Plus tard, si utile**
Autres langues et autres voix, bibliothèque de personnages, partage de modèles entre utilisateurs (par fichiers, sans serveur), import de l'ancien format `.lectura`.

## 9. Héritage de l'ancien projet Lectura

Lectura Studio n'est pas un démarrage de zéro : l'ancien projet `initDV/Lectura` fournit déjà des briques précieuses.

| Brique de l'ancien projet | Réutilisation possible dans Studio |
|---|---|
| 43 personnages et 38 poses en **SVG** | Base des personnages animés |
| **10 voix françaises** hors ligne (Estelle, Siwis, Tom, Gilles, MLS…) | Base de la voix locale |
| Moteur de **synchronisation texte ↔ son** | Réutilisable presque tel quel |
| Format de projet **`.lectura` v1** | Point de départ pour enregistrer un projet |
| Habillage **terminal / sous-titres** | Base des sous-titres V1 |
| Habitude **hors ligne, sans compte, gratuit** | Le contrat moral du produit |

Ce qui change : Lectura était un **lecteur** (on lit un texte). Studio est un **créateur** (on fabrique une vidéo, avec des scènes, du montage et un export).

**Éléments attendus de ta part** (à fournir quand tu veux) : tes personnages vectoriels, tes maquettes d'interface, et la liste des fonctions de la V1. La Phase 1 technique n'en dépend pas ; la Phase 4 (écran de la V1) en dépendra.

## 10. Critères de réussite du produit

Ces chiffres sont des cibles, pas des promesses. Ils serviront à dire « ça marche » ou « ça ne marche pas ».

| Critère | Cible |
|---|---|
| Durée pour produire une vidéo de 60 s, par un non-monteur | moins de 10 minutes, première fois comprise |
| Temps d'export | inférieur à 2 × la durée de la vidéo |
| Fonctionnement | 100 % hors ligne, vérifié en mode avion |
| Taille de l'application installée | moins de 150 Mo |
| Démarrage | moins de 3 secondes sur un ordinateur modeste |
| Qualité du fichier | MP4 H.264 + AAC, 1080 × 1920, 30 images/s, son synchronisé |

## 11. Hypothèses à confirmer

J'ai écrit ce document avec ces hypothèses. Corrige celles qui sont fausses :

1. Le public principal **publie depuis un téléphone**, mais **produit** volontiers la vidéo sur un ordinateur.
2. La **langue de l'interface et des voix** est le français d'abord.
3. Le logiciel doit rester **gratuit et sans compte**, y compris à terme.
4. Une vidéo pédagogique type dure **30 à 90 secondes**.

---

**Pour valider ce document** : réponds simplement « vision validée », ou indique les phrases à changer. Tant qu'il n'est pas validé, la Phase 1 ne démarre pas.
