// scenario.js — le document de travail de l'atelier.
//
// Un scénario est une suite de SCÈNES. Chaque scène a un cadre (format), un décor, et une suite
// de RÉPLIQUES : le personnage dit une phrase, avec une expression et une durée.
//
// Règle de conception : ce module ne touche ni au dessin, ni à la voix, ni au fichier MP4.
// Il décrit seulement CE QUI doit être dit et montré. Le dessin (scene.js) et l'export
// (export-mp4.js) restent inchangés : c'est ce qui garantit que l'atelier produit exactement
// la même vidéo que celle qui a été mesurée en Phase 1.
//
// Une scène porte aussi son CONTENU : un titre, des points à retenir, ou un hologramme.
// (Décision du 4 décembre 2026 : le personnage est rangé à gauche pour libérer cette place.)
//
// Tout est en JavaScript pur : testable sans navigateur.

import { contenuParDefaut, problemesContenu } from './contenu.js';
import { DISPOSITION_DEFAUT, DISPOSITIONS_CONNUES } from './disposition.js';

/** Formats de sortie. 1080 x 1920 est celui de la Phase 1 ; les autres sont des proportions. */
export const FORMATS = {
  vertical: { nom: 'Vertical 9:16', largeur: 1080, hauteur: 1920, usage: 'TikTok, Shorts, Reels' },
  carre: { nom: 'Carré 1:1', largeur: 1080, hauteur: 1080, usage: 'Publications carrées' },
  paysage: { nom: 'Paysage 16:9', largeur: 1920, hauteur: 1080, usage: 'YouTube' },
};

/** Décors disponibles. Le rendu viendra de scene.js ; ici, seule la description. */
export const DECORS = {
  nuit: { nom: 'Nuit violette', fond: ['#0d0d12', '#171327', '#0d0d12'], sol: '#141020', accent: '#9b45e0' },
  clair: { nom: 'Studio clair', fond: ['#f7f5ff', '#e9e4ff', '#f7f5ff'], sol: '#ded7f5', accent: '#7b2fd0' },
  ardoise: { nom: 'Ardoise', fond: ['#12181a', '#1b262a', '#12181a'], sol: '#162024', accent: '#3ddc84' },
};

/** Durées proposées pour une réplique, en secondes. */
export const DUREES = [2, 3, 4, 5, 6, 8, 10];

const CARACTERES_MAX = 280;
const REPLIQUES_MAX = 40;
const SCENES_MAX = 12;

let compteur = 0;
/** Identifiant unique et lisible : utile pour retrouver une réplique dans le document. */
export function nouvelId(prefixe = 'r') {
  compteur += 1;
  return `${prefixe}${compteur}`;
}

/** Une réplique vide, prête à être remplie. */
export function nouvelleReplique(texte = '', expression = 'neutre', duree = 4) {
  return { id: nouvelId('rep'), texte, expression, duree };
}

/** Une scène vide. */
export function nouvelleScene({ decor = 'nuit', format = 'vertical', contenu = null } = {}) {
  return {
    id: nouvelId('sc'), decor, format,
    disposition: DISPOSITION_DEFAUT,
    contenu: contenu || contenuParDefaut(),
    repliques: [nouvelleReplique()],
  };
}

/** Un scénario neuf : une scène, une réplique, un personnage. */
export function nouveauScenario({ titre = 'Sans titre', personnage = 'robot_lectura' } = {}) {
  return {
    version: 1,
    titre,
    personnage,
    scenes: [nouvelleScene()],
    modifie: new Date().toISOString(),
  };
}

// ---------------------------------------------------------------------------
// Lecture et calculs
// ---------------------------------------------------------------------------

/** Durée totale d'une scène, en secondes. */
export function dureeScene(scene) {
  return (scene?.repliques || []).reduce((total, r) => total + (Number(r.duree) || 0), 0);
}

/** Durée totale du scénario, en secondes. */
export function dureeTotale(scenario) {
  return (scenario?.scenes || []).reduce((total, s) => total + dureeScene(s), 0);
}

/**
 * Répartit les répliques d'une scène sur la ligne de temps.
 * @returns {{debut:number, fin:number, replique:object}[]} en secondes
 */
export function planningScene(scene) {
  const plan = [];
  let curseur = 0;
  for (const r of scene?.repliques || []) {
    const duree = Number(r.duree) || 0;
    plan.push({ debut: curseur, fin: curseur + duree, replique: r });
    curseur += duree;
  }
  return plan;
}

/**
 * Quelle réplique est prononcée à l'instant t (secondes) d'une scène ?
 * Sert au sous-titre et au mouvement de bouche.
 */
export function repliqueA(scene, tSec) {
  const plan = planningScene(scene);
  return plan.find((p) => tSec >= p.debut && tSec < p.fin) || null;
}

/** Vrai si le texte tient dans la limite d'affichage d'un sous-titre. */
export function texteValide(texte) {
  const t = String(texte ?? '').trim();
  return t.length > 0 && t.length <= CARACTERES_MAX;
}

// ---------------------------------------------------------------------------
// Contrôles avant export : on refuse d'exporter un scénario qui ne veut rien dire
// ---------------------------------------------------------------------------

/**
 * Liste les problèmes qui empêchent un export sérieux.
 * @returns {{gravite:'bloquant'|'avertissement', scene:number, replique:number|null, message:string}[]}
 */
export function problemes(scenario) {
  const liste = [];
  if (!scenario || !Array.isArray(scenario.scenes) || scenario.scenes.length === 0) {
    return [{ gravite: 'bloquant', scene: 0, replique: null, message: 'Le scénario ne contient aucune scène.' }];
  }
  if (scenario.scenes.length > SCENES_MAX) {
    liste.push({ gravite: 'bloquant', scene: 0, replique: null, message: `Trop de scènes (${scenario.scenes.length} pour ${SCENES_MAX} au maximum).` });
  }
  scenario.scenes.forEach((scene, i) => {
    const n = i + 1;
    const repliques = scene?.repliques || [];
    if (repliques.length === 0) {
      liste.push({ gravite: 'bloquant', scene: n, replique: null, message: `Scène ${n} : aucune réplique.` });
    }
    if (repliques.length > REPLIQUES_MAX) {
      liste.push({ gravite: 'bloquant', scene: n, replique: null, message: `Scène ${n} : ${repliques.length} répliques (${REPLIQUES_MAX} au maximum).` });
    }
    if (!FORMATS[scene?.format]) {
      liste.push({ gravite: 'avertissement', scene: n, replique: null, message: `Scène ${n} : format inconnu, le vertical sera utilisé.` });
    }
    if (!DECORS[scene?.decor]) {
      liste.push({ gravite: 'avertissement', scene: n, replique: null, message: `Scène ${n} : décor inconnu, la nuit violette sera utilisée.` });
    }
    if (scene?.contenu) {
      for (const pc of problemesContenu(scene.contenu)) {
        liste.push({ gravite: pc.gravite, scene: n, replique: null, message: `Scène ${n} : ${pc.message}` });
      }
    }
    repliques.forEach((r, j) => {
      const m = j + 1;
      const texte = String(r?.texte ?? '').trim();
      if (!texte) {
        liste.push({ gravite: 'bloquant', scene: n, replique: m, message: `Scène ${n}, réplique ${m} : texte vide.` });
      } else if (texte.length > CARACTERES_MAX) {
        liste.push({ gravite: 'bloquant', scene: n, replique: m, message: `Scène ${n}, réplique ${m} : ${texte.length} caractères pour ${CARACTERES_MAX} au maximum (le sous-titre déborderait).` });
      }
      if (!(Number(r?.duree) > 0)) {
        liste.push({ gravite: 'bloquant', scene: n, replique: m, message: `Scène ${n}, réplique ${m} : durée nulle.` });
      } else if (Number(r.duree) > 15) {
        liste.push({ gravite: 'avertissement', scene: n, replique: m, message: `Scène ${n}, réplique ${m} : ${r.duree} s, c'est long pour un sous-titre.` });
      }
    });
  });
  return liste;
}

/** Vrai si aucun problème bloquant. */
export function exportable(scenario) {
  return problemes(scenario).every((p) => p.gravite !== 'bloquant');
}

// ---------------------------------------------------------------------------
// Modifications — toutes renvoient un nouveau scénario (jamais de mutation sur place)
// ---------------------------------------------------------------------------

const copie = (o) => JSON.parse(JSON.stringify(o));
const horodate = (s) => { s.modifie = new Date().toISOString(); return s; };

export function ajouterScene(scenario) {
  const s = copie(scenario);
  const derniere = s.scenes[s.scenes.length - 1];
  s.scenes.push(nouvelleScene({ decor: derniere?.decor || 'nuit', format: derniere?.format || 'vertical' }));
  return horodate(s);
}

export function supprimerScene(scenario, idScene) {
  const s = copie(scenario);
  if (s.scenes.length <= 1) return s; // on garde toujours une scène
  s.scenes = s.scenes.filter((x) => x.id !== idScene);
  return horodate(s);
}

export function ajouterReplique(scenario, idScene) {
  const s = copie(scenario);
  const scene = s.scenes.find((x) => x.id === idScene);
  if (scene) scene.repliques.push(nouvelleReplique());
  return horodate(s);
}

export function supprimerReplique(scenario, idScene, idReplique) {
  const s = copie(scenario);
  const scene = s.scenes.find((x) => x.id === idScene);
  if (scene && scene.repliques.length > 1) scene.repliques = scene.repliques.filter((r) => r.id !== idReplique);
  return horodate(s);
}

export function modifierReplique(scenario, idScene, idReplique, champs) {
  const s = copie(scenario);
  const scene = s.scenes.find((x) => x.id === idScene);
  const rep = scene?.repliques.find((r) => r.id === idReplique);
  if (rep) Object.assign(rep, champs);
  return horodate(s);
}

/** Remplace le contenu d'une scène (titre, points ou hologramme). */
export function modifierContenu(scenario, idScene, contenu) {
  const s = copie(scenario);
  const scene = s.scenes.find((x) => x.id === idScene);
  if (scene) scene.contenu = contenu;
  return horodate(s);
}

export function modifierScene(scenario, idScene, champs) {
  const s = copie(scenario);
  const scene = s.scenes.find((x) => x.id === idScene);
  if (scene) Object.assign(scene, champs);
  return horodate(s);
}

export function renommer(scenario, titre) {
  const s = copie(scenario);
  s.titre = String(titre || '').slice(0, 120) || 'Sans titre';
  return horodate(s);
}

// ---------------------------------------------------------------------------
// Sauvegarde locale — le fichier reste chez toi, rien ne part sur un serveur
// ---------------------------------------------------------------------------

const CLE = 'lectura-studio:scenario';

/** Enregistre le scénario dans le navigateur (une seule case, remplacée à chaque fois). */
export function sauvegarderLocal(scenario, stockage = undefined) {
  const s = stockage === undefined ? globalThis.localStorage : stockage;
  if (!s) return false; // pas de stockage disponible : on le dit, au lieu de faire croire à une réussite
  try {
    s.setItem(CLE, JSON.stringify(scenario));
    return true;
  } catch { return false; }
}

/** Relit le scénario enregistré, ou en crée un neuf. Ne lève jamais d'erreur. */
export function chargerLocal(stockage = undefined) {
  const s = stockage === undefined ? globalThis.localStorage : stockage;
  try {
    const brut = s?.getItem(CLE);
    if (!brut) return nouveauScenario();
    const lu = JSON.parse(brut);
    // Un fichier abîmé ne doit pas bloquer l'application : on repart d'un scénario neuf.
    if (!lu || !Array.isArray(lu.scenes) || lu.scenes.length === 0) return nouveauScenario();
    return completer(lu);
  } catch { return nouveauScenario(); }
}

/**
 * Complète un scénario relu du disque.
 *
 * Pourquoi c'est nécessaire : une sauvegarde faite avant le 4 décembre 2026 n'a
 * ni `disposition` ni `contenu`. Sans ce rattrapage, le personnage se dessine
 * AU CENTRE — la mise en scène d'avant — et l'écran ne correspond plus au menu.
 * Une vieille sauvegarde doit se lire comme une sauvegarde neuve.
 */
function completer(scenario) {
  return {
    ...scenario,
    scenes: scenario.scenes.map((scene) => ({
      ...scene,
      disposition: DISPOSITIONS_CONNUES.includes(scene.disposition) ? scene.disposition : DISPOSITION_DEFAUT,
      contenu: scene.contenu && scene.contenu.type ? scene.contenu : contenuParDefaut(),
      repliques: Array.isArray(scene.repliques) && scene.repliques.length ? scene.repliques : [nouvelleReplique()],
    })),
  };
}

/** Efface la sauvegarde locale. */
export function effacerLocal(stockage = undefined) {
  const s = stockage === undefined ? globalThis.localStorage : stockage;
  try { s?.removeItem(CLE); return true; } catch { return false; }
}

/** Pour les tests et l'export de fichier : limites publiées. */
export const LIMITES = { caracteresMax: CARACTERES_MAX, repliquesMax: REPLIQUES_MAX, scenesMax: SCENES_MAX };
