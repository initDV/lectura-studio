// ressources.js — le dessin du personnage, embarqué dans le code.
//
// Pourquoi pas un fetch comme dans l'application de mesure : parce que l'atelier doit pouvoir
// tenir dans UN SEUL fichier HTML, que tu ouvres d'un double-clic, sans rien extraire.
// Un fichier importé de cette façon est cousu dans le programme à la compilation.
import svgRobot from '../assets/personnages/robot_lectura.svg?raw';
import ficheRobot from '../assets/personnages/robot_lectura.json';

export const PERSONNAGES = {
  robot_lectura: { nom: 'Robot Lectura', svg: svgRobot, fiche: ficheRobot },
};

export const PERSONNAGE_DEFAUT = 'robot_lectura';
