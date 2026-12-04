// dessin-atelier.js — dessine une image de la scène de l'atelier.
//
// Une seule fonction pour l'aperçu ET pour l'export. Si l'aperçu montre quelque chose,
// le fichier le contient : c'est la règle que la Phase 1 m'a apprise (l'aperçu et la vidéo
// doivent venir du même dessin, sinon on ment sans le vouloir).
//
// Ce module ne dépend pas du navigateur : il reçoit un contexte de canevas et dessine.

import { DECORS, FORMATS, repliqueA } from './scenario.js';

/** Coupe un texte en lignes qui tiennent dans la largeur. Ne coupe jamais un mot en deux. */
export function couperEnLignes(ctx, texte, largeurMax, maxLignes = 3) {
  const mots = String(texte).split(/\s+/).filter(Boolean);
  const lignes = [];
  let courante = '';
  for (const mot of mots) {
    const essai = courante ? courante + ' ' + mot : mot;
    if (ctx.measureText(essai).width <= largeurMax || !courante) courante = essai;
    else { lignes.push(courante); courante = mot; }
  }
  if (courante) lignes.push(courante);
  if (lignes.length <= maxLignes) return lignes;
  const gardees = lignes.slice(0, maxLignes);
  gardees[maxLignes - 1] = lignes.slice(maxLignes - 1).join(' ');
  return gardees;
}

/**
 * Dessine une image de scène.
 *
 * @param {CanvasRenderingContext2D} ctx
 * @param {object} o
 * @param {number} o.largeur        largeur du canevas
 * @param {number} o.hauteur        hauteur du canevas
 * @param {object} o.scene          la scène (décor, format, répliques)
 * @param {number} o.tMs            instant dans la scène, en millisecondes
 * @param {HTMLImageElement} [o.personnage]  le dessin du personnage, déjà chargé
 * @param {boolean} [o.sousTitres]  afficher le sous-titre (défaut : vrai)
 * @param {boolean} [o.reperes]     afficher les repères de sécurité (défaut : faux)
 * @param {string} [o.expression]   expression demandée, si le personnage sait la jouer
 */
export function dessinerAtelier(ctx, o) {
  const { largeur: W, hauteur: H, scene, tMs } = o;
  const decor = DECORS[scene?.decor] || DECORS.nuit;
  const format = FORMATS[scene?.format] || FORMATS.vertical;

  // --- Fond en dégradé : trois arrêts, du haut vers le bas
  const fond = ctx.createLinearGradient(0, 0, 0, H);
  fond.addColorStop(0, decor.fond[0]);
  fond.addColorStop(0.55, decor.fond[1]);
  fond.addColorStop(1, decor.fond[2]);
  ctx.fillStyle = fond;
  ctx.fillRect(0, 0, W, H);

  // --- Halo derrière le personnage : donne du contraste sur un téléphone
  const halo = ctx.createRadialGradient(W / 2, H * 0.42, W * 0.05, W / 2, H * 0.42, W * 0.48);
  halo.addColorStop(0, teinter(decor.accent, 0.28));
  halo.addColorStop(1, teinter(decor.accent, 0));
  ctx.fillStyle = halo;
  ctx.fillRect(0, 0, W, H);

  // --- Sol
  ctx.fillStyle = decor.sol;
  ctx.fillRect(0, H * 0.72, W, H * 0.28);
  ctx.strokeStyle = teinter(decor.accent, 0.35);
  ctx.lineWidth = Math.max(1, W * 0.002);
  ctx.beginPath();
  ctx.moveTo(0, H * 0.72);
  ctx.lineTo(W, H * 0.72);
  ctx.stroke();

  // --- Le personnage
  if (o.personnage) {
    const hauteurPerso = H * 0.52;
    const ratio = o.personnage.naturalWidth / o.personnage.naturalHeight || 240 / 600;
    const largeurPerso = hauteurPerso * ratio;
    ctx.drawImage(o.personnage, W / 2 - largeurPerso / 2, H * 0.18, largeurPerso, hauteurPerso);
  }

  // --- Sous-titre de la réplique en cours
  const tSec = tMs / 1000;
  const enCours = repliqueA(scene, tSec);
  if (o.sousTitres !== false && enCours?.replique?.texte) {
    dessinerSousTitre(ctx, enCours.replique.texte, W, H, decor);
  }

  // --- Repères de sécurité (zones que TikTok et les interfaces recouvrent)
  if (o.reperes) {
    ctx.save();
    ctx.setLineDash([W * 0.012, W * 0.012]);
    ctx.strokeStyle = 'rgba(255,255,255,0.35)';
    ctx.lineWidth = Math.max(1, W * 0.003);
    // Bas : la barre de description et les boutons
    ctx.strokeRect(0, H * 0.88, W, H * 0.12);
    // Droite : les boutons d'action
    ctx.strokeRect(W * 0.86, H * 0.62, W * 0.14, H * 0.28);
    // Haut : le nom du compte
    ctx.strokeRect(0, 0, W, H * 0.1);
    ctx.restore();
  }

  // Rappel du format (utile quand on songe à exporter en carré ou en paysage)
  if (format.largeur !== W || format.hauteur !== H) {
    ctx.fillStyle = 'rgba(0,0,0,0.55)';
    ctx.fillRect(0, 0, W, H * 0.06);
    ctx.fillStyle = '#f4f1ff';
    ctx.font = `600 ${Math.round(W * 0.026)}px sans-serif`;
    ctx.textAlign = 'center';
    ctx.textBaseline = 'middle';
    ctx.fillText(`aperçu redimensionné — la sortie sera ${format.largeur} × ${format.hauteur}`, W / 2, H * 0.03);
  }
}

function dessinerSousTitre(ctx, texte, W, H, decor) {
  const marge = W * 0.07;
  const largeurMax = W - marge * 2;
  const taille = Math.round(W * 0.055);
  ctx.font = `600 ${taille}px sans-serif`;
  ctx.textAlign = 'center';
  ctx.textBaseline = 'top';

  const lignes = couperEnLignes(ctx, texte, largeurMax, 3);
  const interligne = Math.round(taille * 1.28);
  const hauteurBloc = lignes.length * interligne;
  const haut = H * 0.82 - hauteurBloc;

  const largeurTexte = Math.max(...lignes.map((l) => ctx.measureText(l).width)) + marge * 0.7;
  ctx.fillStyle = 'rgba(13,13,18,0.72)';
  arrondi(ctx, W / 2 - largeurTexte / 2, haut - taille * 0.35, largeurTexte, hauteurBloc + taille * 0.5, taille * 0.3);
  ctx.fill();

  ctx.fillStyle = decor.nom === 'Studio clair' ? '#1b1030' : '#f4f1ff';
  // Sur fond clair, le texte blanc serait illisible : on inverse.
  if (decor.nom === 'Studio clair') {
    ctx.fillStyle = 'rgba(255,255,255,0.82)';
    arrondi(ctx, W / 2 - largeurTexte / 2, haut - taille * 0.35, largeurTexte, hauteurBloc + taille * 0.5, taille * 0.3);
    ctx.fill();
    ctx.fillStyle = '#1b1030';
  }
  lignes.forEach((l, i) => ctx.fillText(l, W / 2, haut + i * interligne));
}

function arrondi(ctx, x, y, w, h, r) {
  const rr = Math.min(r, w / 2, h / 2);
  ctx.beginPath();
  ctx.moveTo(x + rr, y);
  ctx.arcTo(x + w, y, x + w, y + h, rr);
  ctx.arcTo(x + w, y + h, x, y + h, rr);
  ctx.arcTo(x, y + h, x, y, rr);
  ctx.arcTo(x, y, x + w, y, rr);
  ctx.closePath();
}

/** Transforme une couleur hexadécimale en rgba avec transparence. */
export function teinter(hex, alpha) {
  const m = /^#?([0-9a-f]{6})$/i.exec(hex || '');
  if (!m) return `rgba(0,0,0,${alpha})`;
  const n = parseInt(m[1], 16);
  return `rgba(${(n >> 16) & 255},${(n >> 8) & 255},${n & 255},${alpha})`;
}
