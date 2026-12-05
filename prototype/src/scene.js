// scene.js — le dessin de la scène, sans navigateur obligatoire.
// La même fonction dessine l'aperçu (canvas visible) et la vidéo exportée : c'est ce qui garantit
// que ce qu'on voit est exactement ce qu'on exporte.
import { Character } from './personnage/character.js';

export const LARGEUR = 1080, HAUTEUR = 1920;

export const TEXTE = "Bonjour. Je suis la voix de Lectura Studio. Ceci est la mesure de la phase une : quinze secondes de parole, un personnage, une scène, et une vidéo verticale prête à publier.";

/** Ouvre une image dans sa seconde pour l'animation (bouche, respiration, clignements). */
export function preparerPersonnage(svgTexte, fiche) {
  const doc = new DOMParser().parseFromString(svgTexte, 'image/svg+xml');
  const svg = doc.documentElement;
  return { svg, personnage: new Character(svg, fiche) };
}

/**
 * Dessine une image de la scène (canevas 2D).
 * @param {CanvasRenderingContext2D} ctx
 * @param {object} etat
 * @param {number} etat.tMs          temps dans la vidéo (ms)
 * @param {number} etat.dureeMs      durée totale
 * @param {string} etat.texte        texte à révéler
 * @param {number[]} etat.bornes     bornes des phrases (ms) pour la révélation
 * @param {number} etat.paroleDebut  début de la parole dans la vidéo
 * @param {number} etat.paroleFin    fin de la parole
 */
export function dessinerScene(ctx, etat) {
  const { tMs, texte, motMixte } = etat;
  const W = LARGEUR, H = HAUTEUR;

  // Fond : ciel en dégradé + sol
  const fond = ctx.createLinearGradient(0, 0, 0, H);
  fond.addColorStop(0, '#0d0d12');
  fond.addColorStop(0.55, '#171327');
  fond.addColorStop(1, '#0d0d12');
  ctx.fillStyle = fond;
  ctx.fillRect(0, 0, W, H);

  // Halo derrière le personnage (donne du contraste sur téléphone)
  const halo = ctx.createRadialGradient(W / 2, H * 0.42, 60, W / 2, H * 0.42, 520);
  halo.addColorStop(0, 'rgba(155,69,224,0.28)');
  halo.addColorStop(1, 'rgba(155,69,224,0)');
  ctx.fillStyle = halo;
  ctx.fillRect(0, 0, W, H);

  // Sol
  ctx.fillStyle = '#141020';
  ctx.fillRect(0, H * 0.72, W, H * 0.28);
  ctx.strokeStyle = 'rgba(155,69,224,0.35)';
  ctx.lineWidth = 2;
  ctx.beginPath();
  ctx.moveTo(0, H * 0.72);
  ctx.lineTo(W, H * 0.72);
  ctx.stroke();

  // Le personnage (SVG déjà rendu par le navigateur dans une image)
  ctx.drawImage(etat.imagePersonnage, W / 2 - etat.taille / 2, H * 0.16, etat.taille, etat.taille * (etat.ratioSvg || 2.5));

  // Sous-titre : deux lignes max, texte révélé au rythme de la parole
  const visible = motMixte ? revelationMot(texte, motMixte, etat) : texte;
  dessinerSousTitre(ctx, visible, H);

  // Bandeau de mesure
  ctx.fillStyle = 'rgba(13,13,18,0.82)';
  ctx.fillRect(0, 0, W, 96);
  ctx.fillStyle = '#c08cf5';
  ctx.font = '600 34px sans-serif';
  ctx.textAlign = 'left';
  ctx.textBaseline = 'middle';
  ctx.fillText('LECTURA STUDIO — MESURE PHASE 1', 40, 48);
  ctx.textAlign = 'right';
  ctx.fillStyle = '#8a8a98';
  ctx.fillText(`${(tMs / 1000).toFixed(1)} s`, W - 40, 48);

  // Indicateur d'activité (petit point qui respire)
  const phase = (tMs % 1000) / 1000;
  ctx.beginPath();
  ctx.arc(W - 40, H - 40, 8 + 4 * Math.sin(phase * Math.PI * 2), 0, Math.PI * 2);
  ctx.fillStyle = 'rgba(61,220,132,0.8)';
  ctx.fill();
}

function revelationMot(texte, motMixte, etat) {
  const n = Math.round(texte.length * motMixte);
  return texte.slice(0, n);
}

function dessinerSousTitre(ctx, texte, H) {
  const W = LARGEUR;
  const marge = 70;
  const largeurMax = W - marge * 2;
  ctx.font = '600 58px sans-serif';
  ctx.textAlign = 'center';
  ctx.textBaseline = 'top';
  const lignes = couperEnLignes(ctx, texte, largeurMax, 2);
  const hLigne = 74;
  const haut = H - 150 - lignes.length * hLigne;
  // Fond derrière le texte pour la lisibilité sur téléphone
  ctx.fillStyle = 'rgba(13,13,18,0.7)';
  const largeurTexte = Math.max(...lignes.map((l) => ctx.measureText(l).width)) + 48;
  ctx.fillRect(W / 2 - largeurTexte / 2, haut - 24, largeurTexte, lignes.length * hLigne + 24);
  ctx.fillStyle = '#f4f1ff';
  lignes.forEach((l, i) => ctx.fillText(l, W / 2, haut + i * hLigne));
}

/** Coupe un texte en au plus `maxLignes` lignes, sans couper les mots. */
export function couperEnLignes(ctx, texte, largeurMax, maxLignes) {
  const mots = texte.split(/\s+/).filter(Boolean);
  const lignes = [];
  let courante = '';
  for (const mot of mots) {
    const essai = courante ? courante + ' ' + mot : mot;
    if (ctx.measureText(essai).width <= largeurMax) courante = essai;
    else { if (courante) lignes.push(courante); courante = mot; }
  }
  if (courante) lignes.push(courante);
  if (lignes.length > maxLignes) {
    const gardees = lignes.slice(0, maxLignes);
    gardees[maxLignes - 1] = lignes.slice(maxLignes - 1).join(' ');
    return gardees;
  }
  return lignes;
}
