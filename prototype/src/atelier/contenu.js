// contenu.js — ce qui s'affiche DANS la scène, à côté du personnage.
//
// Le personnage est désormais rangé à gauche : la place centrale est libre pour le contenu
// pédagogique. Ce module décrit les trois formes de contenu de la V1 :
//
//   titre      une grande phrase d'accroche
//   points     deux ou trois points à retenir (liste)
//   hologramme un schéma lumineux : axe, barres, cercle, étapes, triangle, onde
//
// Tout est en JavaScript pur : testable sans navigateur.
// Le dessin correspondant est dans dessin-atelier.js.

/** Les types de contenu proposés, dans l'ordre d'importance. */
export const CONTENUS = {
  aucun: { nom: 'Rien (personnage seul)', description: 'Seul le sous-titre apparaît.' },
  titre: { nom: 'Titre', description: 'Une grande phrase d’accroche, en haut à droite.' },
  points: { nom: 'Points à retenir', description: 'Deux ou trois points, en liste.' },
  hologramme: { nom: 'Hologramme', description: 'Un schéma lumineux qui se dessine tout seul.' },
};

/** Les formes d'hologramme disponibles. */
export const FORMES = {
  axe: { nom: 'Axe (repère)', description: 'Deux axes et une courbe.' },
  barres: { nom: 'Barres', description: 'Trois barres qui montent l’une après l’autre.' },
  cercle: { nom: 'Cercle', description: 'Un anneau qui se complète.' },
  etapes: { nom: 'Étapes', description: 'Des pastilles reliées par une ligne.' },
  triangle: { nom: 'Triangle', description: 'Un triangle qui se trace.' },
  onde: { nom: 'Onde', description: 'Une courbe qui oscille.' },
};

const TEXTES_MAX = 3;
const CARACTERES_TITRE = 90;
const CARACTERES_POINT = 110;

let compteur = 0;
const nouvelId = () => { compteur += 1; return `ct${compteur}`; };

/** Contenu vide : rien dans la scène. */
export function contenuVide() {
  return { id: nouvelId(), type: 'aucun' };
}

/** Un titre. */
export function contenuTitre(texte = '') {
  return { id: nouvelId(), type: 'titre', texte: String(texte) };
}

/** Des points à retenir. */
export function contenuPoints(points = ['', '', '']) {
  return { id: nouvelId(), type: 'points', points: points.slice(0, TEXTES_MAX) };
}

/** Un hologramme. `legende` apparaît sous le schéma. */
export function contenuHologramme(forme = 'axe', legende = '') {
  return { id: nouvelId(), type: 'hologramme', forme, legende: String(legende) };
}

/** Contenu par défaut d'une scène neuve : un titre vide, prêt à être rempli. */
export function contenuParDefaut() {
  return contenuTitre('');
}

/**
 * Décrit ce qui empêche le contenu d'être montré correctement.
 * @returns {{gravite:'bloquant'|'avertissement', message:string}[]}
 */
export function problemesContenu(contenu) {
  const liste = [];
  if (!contenu || !CONTENUS[contenu.type]) return liste; // « aucun » est toujours valide
  if (contenu.type === 'titre') {
    const t = String(contenu.texte ?? '').trim();
    // Vide = simple avertissement (une scène sans texte est permise) ; trop long = bloquant.
    if (!t) liste.push({ gravite: 'avertissement', message: 'Le titre est vide : rien ne s’affichera.' });
    else if (t.length > CARACTERES_TITRE) {
      liste.push({ gravite: 'bloquant', message: `Titre trop long : ${t.length} caractères pour ${CARACTERES_TITRE} au maximum.` });
    }
  }
  if (contenu.type === 'points') {
    const pts = (contenu.points || []).map((p) => String(p ?? '').trim());
    const remplis = pts.filter(Boolean);
    if (remplis.length === 0) liste.push({ gravite: 'avertissement', message: 'Aucun point rempli : rien ne s’affichera.' });
    remplis.forEach((p, i) => {
      if (p.length > CARACTERES_POINT) {
        liste.push({ gravite: 'bloquant', message: `Point ${i + 1} trop long : ${p.length} caractères pour ${CARACTERES_POINT} au maximum.` });
      }
    });
  }
  if (contenu.type === 'hologramme' && !FORMES[contenu.forme]) {
    liste.push({ gravite: 'avertissement', message: 'Forme inconnue : l’axe sera utilisé.' });
  }
  return liste;
}

/** Vrai si le contenu a quelque chose à montrer. */
export function contenuVisible(contenu) {
  if (!contenu || contenu.type === 'aucun') return false;
  if (contenu.type === 'titre') return Boolean(String(contenu.texte ?? '').trim());
  if (contenu.type === 'points') return (contenu.points || []).some((p) => String(p ?? '').trim());
  if (contenu.type === 'hologramme') return true;
  return false;
}

/** Limites publiées, pour l'interface et les tests. */
export const LIMITES_CONTENU = {
  textesMax: TEXTES_MAX,
  caracteresTitre: CARACTERES_TITRE,
  caracteresPoint: CARACTERES_POINT,
};
