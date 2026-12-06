# Licences des composants tiers — prototype Phase 1

> Règle du projet (D4, décision du 4 décembre 2026) : **seuls des composants à licence permissive** sont intégrés.
> Chaque ajout est noté ici, avec son origine et sa licence. Aucun composant copié n'est ajouté sans cette ligne.

## Composants logiciels

| Composant | Rôle | Version | Licence | Origine |
|---|---|---|---|---|
| **mp4-muxer** | Assemble le conteneur MP4 | 5.2.2 | **MIT** | https://github.com/Vanilagy/mp4-muxer |
| **sherpa-onnx** | Moteur de voix hors ligne (WebAssembly) | 2.0.3 | **Apache-2.0** | https://github.com/k2-fsa/sherpa-onnx |
| **Vite** | Outil de compilation de l'interface | 6.x | **MIT** | https://vite.dev |
| **Tauri** (`tauri`, `tauri-cli`) | Coquille d'application | 2.x | **MIT / Apache-2.0** | https://tauri.app |
| **WebCodecs** | Encodeurs H.264 / AAC | — | API du navigateur (pas de licence à payer) | W3C |

## Ressources copiées depuis l'ancien projet Lectura

| Élément | Fichier(s) | Licence | Remarque |
|---|---|---|---|
| Convert G2P français | `src/voix/g2p_fr.js`, `g2p_lexique.js`, `nombres.js`, `horaire.js` | **MIT** (écrit pour Lectura) | Remplace espeak-ng (GPL) : c'est précisément pourquoi il a été écrit. |
| Animation du personnage | `src/personnage/{character,expressions,rig,mouth,svg}.js` | **MIT** | Code du projet Lectura. |
| Personnage « Robot Lectura » | `assets/personnages/robot_lectura.svg` + `.json` | **MIT** | Dessin du projet. |
| Police JetBrains Mono | `assets/polices/jetbrains-mono-latin.woff2` + `OFL-JetBrainsMono.txt` | **SIL OFL 1.1** | Police libre, embarquable. |

## Voix de synthèse

| Voix | Licence du modèle | Licence du jeu de données | Décision |
|---|---|---|---|
| `fr_FR-siwis-medium` (Piper) | MIT (dépôt `piper-voices`) | **CC BY 4.0** (SIWIS, Université d'Édimbourg) | **Retenue.** CC BY 4.0 autorise l'usage commercial avec attribution. L'attribution à afficher : « Voix Piper fr_FR-siwis-medium, entraînée sur le corpus SIWIS French Speech Synthesis Database (Université d'Édimbourg), CC BY 4.0. » |
| `fr_FR-upmc-medium` | CC BY-SA 4.0 | — | Écartée : la clause « partage à l'identique » crée un doute sur les vidéos produites. |
| Kokoro-82M | Apache-2.0 | — | Réserve pour plus tard (poids plus lourds : 92 Mo en int8). |

## Ce qui n'est PAS utilisé, et pourquoi

| Composant | Licence | Raison |
|---|---|---|
| espeak-ng | GPL-3.0 | Copyleft : remplacé par le G2P maison (MIT). |
| ffmpeg.wasm | GPL/LGPL selon compilation, ≈ 30 Mo | Trop lourd et trop lent dans un navigateur ; la mesure porte justement sur WebCodecs. |
| FFmpegKit | Retiré en janvier 2025 | Abandonné par son auteur ; binaires supprimés. |
| Piper (version maintenue `piper1-gpl`) | GPL-3.0 | Le moteur est en copyleft ; on préfère sherpa-onnx (Apache-2.0). |
| onnxruntime-web | MIT | Possible, mais non retenu : sherpa-onnx évite d'écrire le code VITS et la phonétisation à la main. |

## Modèle de voix : hors dépôt

Les fichiers `siwis.onnx` (~63 Mo) et `siwis.onnx.json` sont **téléchargés à la compilation** par
`tools/preparer-modele.mjs`, jamais committés : GitHub limite chaque fichier à 100 Mo et Git n'est pas fait
pour des binaires de cette taille.
