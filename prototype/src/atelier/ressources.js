// ressources.js — le dessin du personnage, embarqué dans le code.
//
// Pourquoi pas un fetch comme dans l'application de mesure : parce que l'atelier doit pouvoir
// tenir dans UN SEUL fichier HTML, que tu ouvres d'un double-clic, sans rien extraire.
// Un fichier importé de cette façon est cousu dans le programme à la compilation.
// On utilise le dessin de SCÈNE, pas la vignette : il a les identifiants d'animation
// (robot-thigh-l, robot-shin-l, eye-l, brow-l, mouth…) et un cadre prévu pour la scène.
// Repris de l'ancien Lectura, cadre rogné sur la partie visible du robot.
import svgRobot from '../assets/personnages/robot_lectura_scene.svg?raw';
import ficheRobot from '../assets/personnages/robot_lectura.json';

export const PERSONNAGES = {
  robot_lectura: { nom: 'Robot Lectura', svg: svgRobot, fiche: ficheRobot },
};

export const PERSONNAGE_DEFAUT = 'robot_lectura';
