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
  gauche: { nom: 'Personnage à gauche', persoX: 0.04, persoY: 0.30, persoH: 0.42, persoLargeurMax: 0.40, contenuX: 0.44, contenuL: 0.52 },
  // Variante basse : le personnage est plus petit, en bas à gauche, le contenu monte.
  gaucheBas: { nom: 'Personnage en bas à gauche', persoX: 0.03, persoY: 0.52, persoH: 0.30, persoLargeurMax: 0.30, contenuX: 0.36, contenuL: 0.60 },
  // Personnage seul, au centre (l'ancienne mise en scène, gardée pour comparer).
  centre: { nom: 'Personnage au centre', persoX: null, persoY: 0.18, persoH: 0.52, persoLargeurMax: 1, contenuX: 0.5, contenuL: 0.9 },
};

export const DISPOSITION_DEFAUT = 'gauche';

/** Les clés valides, pour rattraper une vieille sauvegarde. */
export const DISPOSITIONS_CONNUES = Object.keys(DISPOSITIONS);

/** La ligne du sol en portrait (repère historique ; le sol réel dépend du format). */
export const LIGNE_SOL = 0.85;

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
  // Le sol est demandé à 85 % de la hauteur. On l'ajuste de quelques points selon la
  // forme du cadre : en portrait la marge sous les pieds porte les sous-titres, en
  // paysage le cadre est bas et doit être rempli.
  if (r <= 0.75) return { sol: 0.85, persoCible: 0.80 };  // portrait 9:16
  if (r <= 1.15) return { sol: 0.88, persoCible: 0.82 };  // carré 1:1
  // Paysage : un cadre large avale un personnage étroit. On le pousse plus haut et
  // on descend le sol, sinon il paraît perdu au milieu (vu le 4 décembre 2026).
  return { sol: 0.94, persoCible: 0.88 };                 // paysage 16:9
}

export function placerPersonnage(disposition, largeurImage, hauteurImage, ratio) {
  const d = lireDisposition(disposition);
  const comp = compositionPour(largeurImage, hauteurImage);

  // 1. La HAUTEUR d'abord : c'est elle qui fait qu'un personnage paraît grand.
  //    Il vise 78-80 % du cadre, quelle que soit la forme de l'image.
  let hauteur = hauteurImage * comp.persoCible;
  let largeur = hauteur * ratio;

  // 2. Le personnage ne peut pas manger tout le cadre. En paysage et en carré, la
  //    limite est la colonne de la grille reprise de l'ancien Lectura (38 %).
  //    En PORTRAIT, on ne l'applique pas : la colonne de 38 % ramènerait le
  //    personnage à 53 % de la hauteur, alors qu'on veut le voir grand (77 %).
  //    C'est un écart assumé : sur un écran étroit, le personnage passe devant.
  const estPortrait = largeurImage / hauteurImage <= 0.75;
  const largeurMax = estPortrait
    ? largeurImage * 0.55
    : colonnesDeScene(largeurImage, 'scene').zonePerso.largeur;
  if (largeur > largeurMax) {
    largeur = largeurMax;
    hauteur = largeur / ratio;
  }

  // 3. Les pieds reposent sur la ligne du sol, jamais en l'air ni sous terre.
  const y = hauteurImage * comp.sol - hauteur;

  // 4. Position horizontale : à gauche si demandé, centré sinon.
  const x = d.persoX === null
    ? (largeurImage - largeur) / 2
    : d.persoX * largeurImage;

  return { x, y, largeur, hauteur };
}

/**
 * Où commence le contenu, et quelle largeur il lui reste.
 *
 * La bande du personnage n'est plus une valeur fixe : elle se déduit de la place
 * que le personnage occupe réellement. Sinon, un personnage agrandi passerait
 * sous le texte.
 *
 * @returns {{x:number, largeur:number}}
 */
export function zoneContenu(disposition, largeurImage, hauteurImage, ratio, marge = 0.03) {
  const d = lireDisposition(disposition);
  const place = placerPersonnage(disposition, largeurImage, hauteurImage, ratio);
  // On réserve la bande annoncée ET la place réelle du personnage, la plus large des deux.
  const bordPerso = Math.max(d.contenuX, (place.x + place.largeur) / largeurImage + marge);
  const x = bordPerso * largeurImage;
  return { x, largeur: largeurImage * 0.95 - x };
}

/** Renvoie la disposition demandée, ou celle par défaut. */
export function lireDisposition(nom) {
  return DISPOSITIONS[nom] || DISPOSITIONS[DISPOSITION_DEFAUT];
}

/**
 * La grille de scène de l'ancien Lectura (src/ui/styles/scene.css).
 *
 * C'étaient les deux proportions qui marchaient à l'écran :
 *   .stage        → grid-template-columns: 38fr 62fr
 *   .stage-atlas  → grid-template-columns: 34fr 66fr
 *
 * On les reprend telles quelles. Elles valent mieux que mes pourcentages
 * bricolés : le personnage a une vraie bande, et le contenu une vraie moitié.
 */
export const GRILLE_SCENE = {
  personnage: 38,   // % de la largeur
  contenu: 62,
};

/** En mode Atlas (hologramme), l'ancien projet donnait plus de place au dessin. */
export const GRILLE_ATLAS = {
  personnage: 34,
  contenu: 66,
};

/**
 * Applique la grille de scène : le personnage remplit sa colonne, le contenu la sienne.
 * @returns {{zonePerso:{x:number,largeur:number}, zoneContenu:{x:number,largeur:number}}}
 */
export function colonnesDeScene(largeurImage, mode = 'scene') {
  const g = mode === 'atlas' ? GRILLE_ATLAS : GRILLE_SCENE;
  const lPerso = largeurImage * (g.personnage / 100);
  return {
    zonePerso: { x: 0, largeur: lPerso },
    zoneContenu: { x: lPerso, largeur: largeurImage - lPerso },
  };
}
