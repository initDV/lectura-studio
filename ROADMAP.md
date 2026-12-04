# Feuille de route — Lectura Studio

> **Une seule phase à la fois.** Une phase n'est terminée que quand tu l'as validée. Une branche par phase. Aucun travail annexe.
> Dernière mise à jour : 4 décembre 2026 · Phase 0 · Statut : proposition à valider.

---

## Comment se lit ce tableau

- **Ce que je verrai** : ce que tu pourras ouvrir, regarder ou utiliser à la fin de la phase. Si tu ne peux pas le voir, la phase n'est pas finie.
- **Le test que je ferai** : la manipulation précise que tu fais pour valider. Elle est courte et sans ambiguïté.
- **Statut** : `à faire`, `en cours`, `livré — en attente de ta validation`, `validé`, `reporté`.
- **Date de validation** : la date où *tu* valides. Elle reste vide tant que la validation n'a pas eu lieu.

---

## Tableau des phases

| Phase | Objectif | Ce que je verrai | Le test que je ferai | Statut | Date de validation |
|---|---|---|---|---|---|
| **0 — Cadrage** | Vision, comparatif technologique, feuille de route et fichier d'état | Trois documents lisibles sur GitHub : VISION.md, COMPARAISON-TECHNOLOGIES.md, ROADMAP.md (+ ETAT.md) | Je lis les trois documents et je réponds : vision validée (ou corrections) + famille technologique choisie | livré — en attente de ta validation | |
| **1 — Prototype technique** | Prouver que la technologie choisie sait produire une vidéo : un personnage dans une scène dit une phrase, on exporte une vidéo MP4 | Partie 1 : un rapport de mesures chiffrées (temps d'export, taille, lecture) sur Android, Windows et Linux. Partie 2 : un personnage animé qui dit une phrase, exporté en MP4 9:16, ouvert sur ton poste | Partie 1 : je lis les mesures et je confirme le choix technologique. Partie 2 : j'ouvre la vidéo exportée, j'entends la voix, je la regarde jusqu'au bout | à faire | |
| **2 — Cœur de la V1 sur ordinateur** | De « je colle un texte » à « voici un MP4 » : une vraie interface, un texte découpé en phrases, un personnage, une voix hors ligne, des sous-titres | Une petite application Linux installable (paquet `.deb` ou exécutable autonome) : je colle un texte, je choisis une voix, je clique sur Exporter, je récupère une vidéo 1080 × 1920 avec sous-titres | Je colle un de mes textes de cours (30 à 90 s), j'appuie sur Exporter, j'ouvre le fichier sur mon téléphone et je juge sur pièce | à faire | |
| **3 — Android et Windows** | Porter le même cœur sur Android et Windows, vérifier le hors ligne réel | Un APK Android installable et un exécutable Windows, avec les mêmes fonctions qu'en phase 2 | En **mode avion**, j'installe l'APK sur mon téléphone, je crée une vidéo, je l'exporte, je la lis et je la partage | à faire | |
| **4 — Maquettes et V1 complète** | Intégrer tes personnages vectoriels et tes maquettes, livrer la liste complète des fonctions de la V1 | L'application complète de la V1, conforme à tes maquettes, avec ton catalogue de personnages | Je fais ma première vraie vidéo de cours de bout en bout, sans aide, et je la publie | à faire | |
| **5 — Fiabilisation et publication** | Qualité, accessibilité, réglages, gestion d'erreurs, signature Android, installation propre | Une version numérotée, ses notes de version, ses captures, et un paquet signé pour Android et Linux | J'installe la version sur une machine vierge et sur mon téléphone, en mode avion, et je refais une vidéo | à faire | |
| **Après — V2 / V3** | Le studio de montage (scènes, chronologie, dialogues, caméra, son) puis la couche pédagogique (schémas, hologrammes) | À définir ensemble après la V1 | À définir ensemble | hors périmètre actuel | |

---

## Détail de la Phase 1 — Prototype technique

C'est la phase qui peut arriver dès maintenant. Elle se fait **sans tes personnages et sans tes maquettes** : on prouve le tuyau, pas le produit.

**Partie 1 — Mesure du terrain (aucune promesse, des chiffres)**

| Ce qui est mesuré | Comment | Ce que je te donne |
|---|---|---|
| La vidéo sort-elle d'un navigateur ? | Une page minimale qui dessine un carré animé et exporte 5 s en MP4 (WebCodecs + conteneur MP4) | Fichier MP4 + temps d'export |
| La vidéo sort-elle dans une coquille Tauri ? | La même page emballée, sur Linux et Windows | Fichier MP4 + temps d'export |
| La voix locale sort-elle ? | Synthèse d'une phrase française par ONNX (Piper ou Kokoro), sans réseau | Fichier WAV + temps de synthèse |
| La même chose tient-elle sur Android ? | APK minimal, WebView + export + voix | Fichier MP4 + temps d'export + version d'Android |
| Et Godot, pour comparer ? | Même carré animé, mode Movie Maker, conversion MP4 | Fichier MP4 + temps d'export + taille des fichiers intermédiaires |

**Partie 2 — Le prototype visible**

Un personnage (le tien, ou un dessin simple en attendant) dans une scène, qui dit une phrase en français, avec sous-titres, exporté en MP4 9:16. Tu l'ouvres, tu l'entends, tu le regardes.

**Quand la Phase 1 se termine** : quand tu as vu la vidéo et lu les mesures. À ce moment seulement, on confirme — ou on change — le choix technologique, et la Phase 2 peut commencer.

---

## Règles du projet (rappel)

1. **Une seule phase à la fois.** La suivante ne démarre pas sans ta validation écrite de la précédente.
2. **Aucun travail annexe.** Si une idée apparaît en cours de phase, elle va dans ETAT.md (section « idées en attente »), pas dans le travail en cours.
3. **Aucune opération destructive ou de masse** (suppression, réécriture massive, changement de licence, réécriture de l'historique) sans ton accord écrit.
4. **Une branche par phase**, jamais directement sur `main`. Chaque phase se termine par une proposition de fusion, que tu acceptes ou refuser.
5. **Je compile et je teste moi-même.** Je ne te donne jamais une instruction à exécuter pour découvrir une erreur que j'aurais dû voir.
6. **Rapport obligatoire en fin de phase** : ce qui est fait, ce qui est partiel, ce qui n'est pas fait et pourquoi, le lien de ce que tu télécharges, les captures, et les tests réellement exécutés (avec leur résultat).
7. **Je ne dis jamais « terminé » sans un résultat que tu peux ouvrir et tester.**
8. **Je tiens à jour** cette feuille de route et le fichier d'état ETAT.md à chaque phase.
