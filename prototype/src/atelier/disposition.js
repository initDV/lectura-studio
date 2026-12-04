// disposition.js — la géométrie de la scène, séparée du dessin.
//
// Décision de l'utilisateur (4 décembre 2026) : « le personnage doit être de côté,
// resserré, pour du texte, des hologrammes, des démonstrations. »
// Le personnage tient donc toujours dans une bande à gauche ; le contenu a le reste.
//
// Module volontairement sans import : le scénario et le dessin peuvent tous deux
// le lire sans se dépendre l'un de l'autre.

/** Fractions de la largeur et de la hauteur de l'image. */
export const DISPOSITIONS = {
  // Le personnage occupe la bande gauche ; le contenu, la droite.
  gauche: { nom: 'Personnage à gauche', persoX: 0.04, persoY: 0.30, persoH: 0.42, persoLargeurMax: 0.34, contenuX: 0.40, contenuL: 0.55 },
  // Variante basse : le personnage est plus petit, en bas à gauche, le contenu monte.
  gaucheBas: { nom: 'Personnage en bas à gauche', persoX: 0.03, persoY: 0.52, persoH: 0.30, persoLargeurMax: 0.26, contenuX: 0.34, contenuL: 0.62 },
  // Personnage seul, au centre (l'ancienne mise en scène, gardée pour comparer).
  centre: { nom: 'Personnage au centre', persoX: null, persoY: 0.18, persoH: 0.52, persoLargeurMax: 1, contenuX: 0.5, contenuL: 0.9 },
};

export const DISPOSITION_DEFAUT = 'gauche';

/** Les clés valides, pour rattraper une vieille sauvegarde. */
export const DISPOSITIONS_CONNUES = Object.keys(DISPOSITIONS);

/**
 * La composition s'adapte à la FORME du cadre.
 *
 * Le défaut vu à l'écran le 4 décembre 2026 : en 16:9, le sol restait tracé à 72 %
 * de la hauteur comme en portrait. Résultat, un cadre presque carré en bas qui ne
 * servait à rien, et un personnage minuscule. Une image large doit poser son sol
 * plus bas et donner au personnage une plus grande part du cadre.
 *
 * @returns {{sol:number, persoH:number, persoY:number}}
 */
export function compositionPour(largeur, hauteur) {
  const r = largeur / hauteur;
  if (r <= 0.75) return { sol: 0.78, persoH: 0.58, persoY: 0.20 };  // portrait 9:16
  if (r <= 1.15) return { sol: 0.84, persoH: 0.66, persoY: 0.18 };  // carré
  return { sol: 0.88, persoH: 0.80, persoY: 0.08 };                 // paysage 16:9
}

/** La ligne du sol, en fraction de la hauteur. Le personnage doit poser les pieds dessus. */
export const LIGNE_SOL = 0.72;

/** Renvoie la disposition demandée, ou celle par défaut. */
export function lireDisposition(nom) {
  return DISPOSITIONS[nom] || DISPOSITIONS[DISPOSITION_DEFAUT];
}

/**
 * Où dessiner le personnage : il tient dans sa bande ET pose les pieds sur le sol.
 *
 * Le piège que ça évite : un dessin trapu (large pour sa hauteur) qu'on rétrécit en
 * largeur sans rétrécir en hauteur se retrouve à flotter au-dessus du sol.
 *
 * @returns {{x:number, y:number, largeur:number, hauteur:number}}
 */
export function placerPersonnage(disposition, largeurImage, hauteurImage, ratio) {
  const d = lireDisposition(disposition);
  const comp = compositionPour(largeurImage, hauteurImage);
  const largeurMax = largeurImage * d.persoLargeurMax;
  const hauteurMax = hauteurImage * comp.persoH;
  // La contrainte la plus serrée gagne, pour que les deux tiennent ensemble.
  const largeur = Math.min(hauteurMax * ratio, largeurMax);
  const hauteur = largeur / ratio;
  // Les pieds reposent sur le sol, qui dépend lui aussi de la forme du cadre.
  const y = hauteurImage * comp.sol - hauteur;
  const x = d.persoX === null ? (largeurImage - largeur) / 2 : d.persoX * largeurImage;
  return { x, y, largeur, hauteur };
}
