# L'atelier — comment l'essayer

> Version de travail de la **Phase 2**. Rien à installer, rien à extraire.

---

## Ce que tu télécharges

**Un seul fichier**, 46 ko, à ouvrir d'un double-clic :

https://github.com/initDV/lectura-studio/releases/download/phase1-mesure/atelier.html

### Sur Linux

1. Cliquer sur le lien. Le fichier `atelier.html` arrive dans `~/Téléchargements`.
2. Double-cliquer dessus. Il s'ouvre dans ton navigateur (Firefox ou Chromium).
3. C'est tout. Aucun mot de passe, aucune installation.

Si le double-clic n'ouvre rien, en terminal :

```bash
xdg-open ~/Téléchargements/atelier.html
```

> **Pourquoi un fichier HTML ?** Parce qu'il n'y a rien à installer, rien à signer,
> et qu'il contient tout : le programme, les couleurs, le dessin du personnage.
> Ce n'est pas un site web : il fonctionne **sans internet**, et le fichier reste sur ton disque.

### Sur Android

Le lien s'ouvre dans Chrome. Le fichier se télécharge mais **ne s'exécute pas**
dans le navigateur du téléphone : il faut le lire depuis un ordinateur, ou via
l'application « Fichiers » en choisissant « Ouvrir avec → Chrome ».
L'atelier est conçu pour l'écran large, pas pour le téléphone.

---

## Ce que tu verras

Quatre zones, comme la maquette que tu as choisie :

| Zone | Ce que c'est |
|---|---|
| **Gauche** | Le scénario : des lignes numérotées, une phrase par ligne, avec sa durée et son émotion |
| **Centre** | L'aperçu 9:16, exactement ce qui sortira dans le fichier |
| **Droite** | Les réglages : personnage, texte de la réplique, durée, décor, format |
| **Bas** | La ligne de temps : un bloc coloré par réplique |

Et dans « État du système », **une ligne dit la vérité** : la voix est en orange,
« à réparer — non testée ici ». Elle le restera tant que le moteur de voix n'est pas réparé.

---

## Le test que je te demande (5 minutes)

1. **Écris une phrase** dans la case « Réplique », à droite.
   → L'aperçu doit l'afficher en sous-titre. L'aperçu est peut-être noir au départ :
   cliquer sur **▶** sous l'aperçu.
2. **Changer la durée** (menu « Durée ») et regarder la ligne de temps s'allonger.
3. **Changer le décor** (menu « Décor ») et regarder les couleurs de l'aperçu changer.
4. **Cliquer sur « + Nouvelle scène »**, puis **ne rien écrire** dedans.
   → Le bouton « Exporter la vidéo » doit **se bloquer**, avec le message
   « Scène 2, réplique 1 : texte vide. » C'est voulu : on ne t'autorise pas à
   exporter un scénario qui ne veut rien dire.
5. **Fermer l'onglet, le rouvrir.**
   → Ton texte doit avoir été conservé.
6. Cliquer sur **▶** et regarder l'aperçu se jouer.

### Ce que je te demande de me dire

| Question | Réponse |
|---|---|
| L'atelier s'ouvre-t-il ? | oui / non |
| L'aperçu montre-t-il ton texte en sous-titre ? | oui / non |
| Le personnage est-il visible ? | oui / non |
| Ton texte est-il conservé quand tu fermes et rouvres ? | oui / non |
| Qu'est-ce qui te manque le plus, à première vue ? | en une phrase |

Si quelque chose ne va pas, **une capture d'écran** vaut mieux qu'une description.

---

## Ce qui n'est pas encore là — dit clairement

| Élément | État |
|---|---|
| Le personnage **bouge** (bouche, clignements, expressions) | **pas encore** : il est fixe dans l'aperçu. Défaut connu, à corriger avant de brancher l'export |
| **Exporter une vraie vidéo** | **pas encore** : le bouton existe et vérifie le scénario, mais il ne produit pas de fichier |
| **La voix** | **bloquée** : moteur de voix impossible à charger (fichier manquant dans le paquet) |
| Enregistrer plusieurs projets | pas encore : une seule sauvegarde, dans le navigateur |
| Déplacer les blocs de la ligne de temps | pas encore : on règle la durée par le menu |
| **Animer le personnage** | pas encore : il est *placé* à gauche, mais il ne joue pas encore ses expressions dans l'aperçu |
| Choisir la disposition **par scène** | oui : le menu « Disposition » s'applique à la scène sélectionnée, et chaque scène garde la sienne |

**Rien de tout cela n'est caché dans l'interface** : ce qui ne marche pas est affiché
comme ne marchant pas.

---

## Les fichiers du projet

| Fichier | Rôle |
|---|---|
| `prototype/atelier.html` | La page (pour la compilation) |
| `prototype/src/atelier/scenario.js` | Le document de travail : scènes, répliques, durées, sauvegarde |
| `prototype/src/atelier/dessin-atelier.js` | Le dessin : une seule fonction pour l'aperçu et pour l'export |
| `prototype/src/atelier/main-atelier.js` | L'écran : les quatre zones et leurs interactions |
| `prototype/src/atelier/ressources.js` | Le dessin du personnage, embarqué dans le fichier |
| `prototype/tests/scenario.test.js` | 18 tests sur le scénario |
| `prototype/tests/dessin-atelier.test.js` | 10 tests sur le dessin |
| `prototype/tools/essai-atelier.mjs` | Essai de bout en bout : l'atelier se construit, réagit et enregistre |

**52 tests au total, 52 verts.**
