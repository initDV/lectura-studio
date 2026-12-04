// dessin-atelier.js — dessine une image de la scène de l'atelier.
//
// Une seule fonction pour l'aperçu ET pour l'export. Si l'aperçu montre quelque chose,
// le fichier le contient : c'est la règle que la Phase 1 m'a apprise (l'aperçu et la vidéo
// doivent venir du même dessin, sinon on ment sans le vouloir).
//
// Ce module ne dépend pas du navigateur : il reçoit un contexte de canevas et dessine.

import { DECORS, repliqueA } from './scenario.js';
import { contenuVisible } from './contenu.js';
import { DISPOSITIONS, DISPOSITION_DEFAUT, LIGNE_SOL, compositionPour, lireDisposition, placerPersonnage, zoneContenu } from './disposition.js';

// On réexporte : les tests et l'interface importent d'ici depuis le début.
export { DISPOSITIONS, DISPOSITION_DEFAUT };

/**
 * Mise en scène : où se tient le personnage et où vit le contenu.
 *
 * Décision du 4 décembre 2026 : le personnage est RANGÉ À GAUCHE et resserré,
 * pour libérer le centre et la droite au texte, aux hologrammes et aux démonstrations.
 * Tout est exprimé en fraction de la largeur et de la hauteur : la même mise en scène
 * fonctionne en 9:16, en 1:1 et en 16:9.
 */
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
  const d = lireDisposition(o.disposition);
  const comp = compositionPour(W, H);

  // --- Fond en dégradé : trois arrêts, du haut vers le bas
  const fond = ctx.createLinearGradient(0, 0, 0, H);
  fond.addColorStop(0, decor.fond[0]);
  fond.addColorStop(0.55, decor.fond[1]);
  fond.addColorStop(1, decor.fond[2]);
  ctx.fillStyle = fond;
  ctx.fillRect(0, 0, W, H);

  // --- Halo derrière le personnage (il suit sa position depuis qu'il est à gauche)
  const ratioPerso = o.personnage
    ? (o.personnage.naturalWidth / o.personnage.naturalHeight || 240 / 600)
    : 240 / 600;
  const placePerso = placerPersonnage(o.disposition, W, H, ratioPerso);
  const haloX = placePerso.x + placePerso.largeur / 2;
  const haloY = placePerso.y + placePerso.hauteur * 0.45;
  // Le halo se mesure à la plus petite dimension : sinon il déborde en paysage.
  const haloR = Math.min(W, H) * (d.persoX === null ? 0.72 : 0.46);
  const halo = ctx.createRadialGradient(haloX, haloY, W * 0.04, haloX, haloY, haloR);
  halo.addColorStop(0, teinter(decor.accent, 0.28));
  halo.addColorStop(1, teinter(decor.accent, 0));
  ctx.fillStyle = halo;
  ctx.fillRect(0, 0, W, H);

  // --- Sol
  ctx.fillStyle = decor.sol;
  ctx.fillRect(0, H * comp.sol, W, H * (1 - comp.sol));
  ctx.strokeStyle = teinter(decor.accent, 0.35);
  ctx.lineWidth = Math.max(1, W * 0.002);
  ctx.beginPath();
  ctx.moveTo(0, H * comp.sol);
  ctx.lineTo(W, H * comp.sol);
  ctx.stroke();

  // --- Le personnage, rangé à gauche (ou au centre si on le demande)
  if (o.personnage) {
    ctx.drawImage(o.personnage, placePerso.x, placePerso.y, placePerso.largeur, placePerso.hauteur);
    o._zonePerso = placePerso;
  }

  const enPaysage = W / H > 1.15;

  // --- Le contenu pédagogique : titre, points ou hologramme
  // Il vient de la scène ; o.contenu ne sert qu'à le remplacer (aperçu d'un brouillon).
  const contenu = o.contenu !== undefined ? o.contenu : scene?.contenu;
  const tSecContenu = tMs / 1000;
  if (contenuVisible(contenu)) {
    // En paysage le cadre est bas : on resserre le contenu au-dessus du sol.
    const hautContenu = H * (enPaysage ? 0.06 : 0.10);
    const basContenu = H * (enPaysage ? comp.sol - 0.04 : 0.74);
    // Le personnage occupe la gauche : on lui réserve franchement sa bande.
    // La bande de gauche s'élargit avec le personnage : le contenu ne peut pas passer dessous.
    const zone = zoneContenu(o.disposition, W, H, ratioPerso, enPaysage ? 0.02 : 0.03);
    const xContenu = zone.x;
    const largeurContenu = zone.largeur;
    dessinerContenu(ctx, contenu, {
      W, H, decor,
      x: xContenu,
      largeur: largeurContenu,
      haut: hautContenu,
      bas: basContenu,
      tSec: tSecContenu,
    });
  }

  // --- Sous-titre de la réplique en cours
  const tSec = tMs / 1000;
  const enCours = repliqueA(scene, tSec);
  if (o.sousTitres !== false && enCours?.replique?.texte) {
    dessinerSousTitre(ctx, enCours.replique.texte, W, H, decor, enPaysage);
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

  // Plus de bandeau « aperçu redimensionné » : le canevas prend maintenant la forme
  // exacte du format choisi (corrigé le 4 décembre 2026). Ce bandeau ne servait qu'à
  // signaler un désaccord qui n'existe plus, et il encombrait l'aperçu.
}

/** Dessine le sous-titre. `zoneLibre` = hauteur (en fraction) que le personnage occupe à gauche. */
function dessinerSousTitre(ctx, texte, W, H, decor, enPaysage = false) {
  const marge = W * 0.07;
  // En paysage, le sous-titre commence APRÈS le personnage : sinon la boîte noire
  // lui mange les jambes (défaut vu le 4 décembre 2026).
  const decalageGauche = enPaysage ? W * 0.30 : marge;
  const largeurMax = W - marge - decalageGauche;
  // Une police relative à la largeur est énorme sur une image large : on la borne
  // par la hauteur, sinon le sous-titre occupe la moitié de l'écran.
  const taille = Math.round(Math.min(W * (enPaysage ? 0.030 : 0.055), H * 0.070));
  ctx.font = `600 ${taille}px sans-serif`;
  ctx.textAlign = 'center';
  ctx.textBaseline = 'top';

  const lignes = couperEnLignes(ctx, texte, largeurMax, 3);
  const interligne = Math.round(taille * 1.28);
  const hauteurBloc = lignes.length * interligne;
  const basBloc = H * (enPaysage ? 0.96 : 0.90);
  const haut = basBloc - hauteurBloc;

  const largeurTexte = Math.max(...lignes.map((l) => ctx.measureText(l).width)) + marge * 0.7;
  const centreX = decalageGauche + largeurMax / 2;
  ctx.fillStyle = 'rgba(13,13,18,0.72)';
  arrondi(ctx, centreX - largeurTexte / 2, haut - taille * 0.35, largeurTexte, hauteurBloc + taille * 0.5, taille * 0.3);
  ctx.fill();

  ctx.fillStyle = decor.nom === 'Studio clair' ? '#1b1030' : '#f4f1ff';
  // Sur fond clair, le texte blanc serait illisible : on inverse.
  if (decor.nom === 'Studio clair') {
    ctx.fillStyle = 'rgba(255,255,255,0.82)';
    arrondi(ctx, centreX - largeurTexte / 2, haut - taille * 0.35, largeurTexte, hauteurBloc + taille * 0.5, taille * 0.3);
    ctx.fill();
    ctx.fillStyle = '#1b1030';
  }
  lignes.forEach((l, i) => ctx.fillText(l, centreX, haut + i * interligne));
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

// ---------------------------------------------------------------------------
// Le contenu pédagogique : titre, points, hologrammes
// ---------------------------------------------------------------------------

/**
 * Dessine le contenu dans une zone donnée (x, largeur) entre deux hauteurs.
 * @param {object} zone {W, H, decor, x, largeur, haut, bas, tSec}
 */
function dessinerContenu(ctx, contenu, zone) {
  if (contenu.type === 'titre') dessinerTitre(ctx, contenu.texte, zone);
  else if (contenu.type === 'points') dessinerPoints(ctx, contenu.points, zone);
  else if (contenu.type === 'hologramme') dessinerHologramme(ctx, contenu, zone);
}

/** Titre : une grande phrase, calée en haut de la zone de contenu. */
function dessinerTitre(ctx, texte, zone) {
  const { x, largeur, haut, H } = zone;
  const t = String(texte ?? '').trim();
  if (!t) return;
  const taille = Math.round(largeur * 0.115);
  const interligne = Math.round(taille * 1.18);
  ctx.font = `700 ${taille}px sans-serif`;
  ctx.textAlign = 'left';
  ctx.textBaseline = 'top';
  const lignes = couperEnLignes(ctx, t, largeur, 3);
  lignes.forEach((l, i) => {
    ctx.fillStyle = '#f7f4ff';
    ctx.fillText(l, x, haut + i * interligne);
  });
  // Filet lumineux sous le titre
  const bas = haut + lignes.length * interligne + taille * 0.42;
  const degrade = ctx.createLinearGradient(x, 0, x + largeur * 0.6, 0);
  degrade.addColorStop(0, teinter(zone.decor.accent, 0.95));
  degrade.addColorStop(1, teinter(zone.decor.accent, 0));
  ctx.fillStyle = degrade;
  ctx.fillRect(x, bas, largeur * 0.6, Math.max(2, H * 0.004));
}

/** Points : une liste à puces lumineuses, révélée une par une. */
function dessinerPoints(ctx, points, zone) {
  const { x, largeur, haut, H, tSec } = zone;
  const propres = (points || []).map((p) => String(p ?? '').trim()).filter(Boolean);
  if (!propres.length) return;
  const taille = Math.round(largeur * 0.072);
  const interligne = Math.round(taille * 1.5);
  const rayon = taille * 0.28;
  ctx.textAlign = 'left';
  ctx.textBaseline = 'top';
  ctx.font = `600 ${taille}px sans-serif`;
  let y = haut;
  propres.forEach((p, i) => {
    // Chaque point apparaît l'un après l'autre, puis reste.
    const seuil = 0.15 + i * 0.5;
    const visible = tSec >= seuil;
    if (!visible) { y += interligne; return; }
    const halo = ctx.createRadialGradient(x + rayon, y + taille * 0.5, 0, x + rayon, y + taille * 0.5, rayon * 3);
    halo.addColorStop(0, teinter(zone.decor.accent, 0.55));
    halo.addColorStop(1, teinter(zone.decor.accent, 0));
    ctx.fillStyle = halo;
    ctx.fillRect(x - rayon * 2, y - rayon * 2, rayon * 6, rayon * 6);
    ctx.fillStyle = teinter(zone.decor.accent, 0.95);
    ctx.beginPath();
    ctx.arc(x + rayon, y + taille * 0.5, rayon, 0, Math.PI * 2);
    ctx.fill();
    ctx.fillStyle = '#f7f4ff';
    const lignes = couperEnLignes(ctx, p, largeur - rayon * 4, 2);
    lignes.forEach((l, j) => ctx.fillText(l, x + rayon * 4, y + j * interligne * 0.92));
    y += interligne * (lignes.length > 1 ? 1.7 : 1);
    void H;
  });
}

/** Hologramme : un schéma lumineux qui se dessine progressivement. */
function dessinerHologramme(ctx, contenu, zone) {
  const { x, largeur, haut, bas, decor, W } = zone;
  const forme = FORMES_CONNUES[contenu.forme] ? contenu.forme : 'axe';
  const cx = x + largeur / 2;
  // Le schéma occupe le haut de la zone : la légende garde sa place au-dessus des sous-titres.
  const cy = haut + (bas - haut) * 0.40;
  const r = Math.min(largeur * 0.42, (bas - haut) * 0.36);
  // 0 au début de la réplique, 1 après 2,5 s : le schéma se construit sous les yeux.
  const p = Math.max(0, Math.min(1, zone.tSec / 2.5));
  const couleur = decor.nom === 'Studio clair' ? '#6d28d9' : '#8ff0ff';

  ctx.save();
  // Grille de fond très discrète, comme un hologramme projeté
  ctx.globalAlpha = 0.12 + 0.05 * Math.sin(zone.tSec * 2);
  ctx.strokeStyle = couleur;
  ctx.lineWidth = Math.max(1, W * 0.0012);
  for (let i = 1; i < 6; i++) {
    const yy = haut + ((bas - haut) / 6) * i;
    ctx.beginPath(); ctx.moveTo(x, yy); ctx.lineTo(x + largeur, yy); ctx.stroke();
  }
  ctx.globalAlpha = 1;

  // Lueur derrière le schéma
  const lueur = ctx.createRadialGradient(cx, cy, 0, cx, cy, r * 1.5);
  lueur.addColorStop(0, teinter(couleur, 0.20));
  lueur.addColorStop(1, teinter(couleur, 0));
  ctx.fillStyle = lueur;
  ctx.fillRect(x, haut, largeur, bas - haut);

  ctx.strokeStyle = couleur;
  ctx.fillStyle = couleur;
  ctx.lineWidth = Math.max(2, r * 0.028);
  ctx.lineCap = 'round';
  ctx.lineJoin = 'round';

  if (forme === 'axe') {
    const axeY = cy + r * 0.55;
    const axeX = cx - r * 0.85;
    // axes
    ctx.globalAlpha = Math.min(1, p * 3);
    ctx.beginPath();
    ctx.moveTo(axeX, cy - r * 0.75); ctx.lineTo(axeX, axeY);
    ctx.lineTo(cx + r * 0.9, axeY);
    ctx.stroke();
    // courbe
    ctx.globalAlpha = 1;
    ctx.beginPath();
    const n = 40;
    for (let i = 0; i <= n * p; i++) {
      const t = i / n;
      const px = axeX + t * r * 1.7;
      const py = axeY - Math.pow(t, 1.7) * r * 1.15;
      i === 0 ? ctx.moveTo(px, py) : ctx.lineTo(px, py);
    }
    ctx.stroke();
    // point au bout
    if (p >= 1) {
      const px = axeX + r * 1.7, py = axeY - r * 1.15;
      ctx.beginPath(); ctx.arc(px, py, r * 0.05, 0, Math.PI * 2); ctx.fill();
    }
  }

  if (forme === 'barres') {
    const largeurBarre = r * 0.34;
    const base = cy + r * 0.85;
    const hauteurs = [0.45, 0.85, 1.25];
    hauteurs.forEach((h, i) => {
      const apparait = Math.max(0, Math.min(1, (p - i * 0.22) / 0.34));
      if (apparait <= 0) return;
      const hh = r * h * apparait;
      const bx = cx - r * 0.85 + i * (largeurBarre * 1.5);
      ctx.globalAlpha = 0.28;
      ctx.fillRect(bx, base - hh, largeurBarre, hh);
      ctx.globalAlpha = 1;
      ctx.strokeRect(bx, base - hh, largeurBarre, hh);
    });
    ctx.beginPath();
    ctx.moveTo(cx - r * 0.95, base); ctx.lineTo(cx + r * 0.95, base);
    ctx.stroke();
  }

  if (forme === 'cercle') {
    ctx.beginPath();
    ctx.arc(cx, cy, r * 0.8, -Math.PI / 2, -Math.PI / 2 + Math.PI * 2 * p);
    ctx.stroke();
    // petit repère qui tourne
    const a = -Math.PI / 2 + Math.PI * 2 * p;
    ctx.beginPath();
    ctx.arc(cx + Math.cos(a) * r * 0.8, cy + Math.sin(a) * r * 0.8, r * 0.05, 0, Math.PI * 2);
    ctx.fill();
    ctx.globalAlpha = 0.35;
    ctx.beginPath(); ctx.arc(cx, cy, r * 0.5, 0, Math.PI * 2); ctx.stroke();
  }

  if (forme === 'etapes') {
    const n = 3;
    const esp = (r * 1.7) / (n - 1);
    const y0 = cy;
    ctx.globalAlpha = 0.5;
    ctx.beginPath();
    ctx.moveTo(cx - r * 0.85, y0); ctx.lineTo(cx - r * 0.85 + esp * (n - 1) * p, y0);
    ctx.stroke();
    for (let i = 0; i < n; i++) {
      const apparait = p * n > i;
      if (!apparait) break;
      ctx.globalAlpha = 1;
      ctx.beginPath();
      ctx.arc(cx - r * 0.85 + esp * i, y0, r * 0.13, 0, Math.PI * 2);
      ctx.stroke();
      ctx.beginPath();
      ctx.arc(cx - r * 0.85 + esp * i, y0, r * 0.05, 0, Math.PI * 2);
      ctx.fill();
    }
  }

  if (forme === 'triangle') {
    const rayon = r * 0.85;
    const sommets = [-Math.PI / 2, -Math.PI / 2 + (2 * Math.PI) / 3, -Math.PI / 2 + (4 * Math.PI) / 3]
      .map((a) => [cx + Math.cos(a) * rayon, cy + Math.sin(a) * rayon]);
    const perimetre = [[sommets[0], sommets[1]], [sommets[1], sommets[2]], [sommets[2], sommets[0]]];
    const total = 3;
    perimetre.forEach(([a, b], i) => {
      const avance = Math.max(0, Math.min(1, p * total - i));
      if (avance <= 0) return;
      ctx.beginPath();
      ctx.moveTo(a[0], a[1]);
      ctx.lineTo(a[0] + (b[0] - a[0]) * avance, a[1] + (b[1] - a[1]) * avance);
      ctx.stroke();
    });
  }

  if (forme === 'onde') {
    ctx.beginPath();
    const n = 80;
    const jusqua = Math.floor(n * p);
    for (let i = 0; i <= jusqua; i++) {
      const t = i / n;
      const px = cx - r * 0.9 + t * r * 1.8;
      const py = cy - Math.sin(t * Math.PI * 4) * r * 0.45;
      i === 0 ? ctx.moveTo(px, py) : ctx.lineTo(px, py);
    }
    ctx.stroke();
    // axe médian
    ctx.globalAlpha = 0.25;
    ctx.beginPath();
    ctx.moveTo(cx - r * 0.9, cy); ctx.lineTo(cx + r * 0.9, cy);
    ctx.stroke();
  }

  // Légende sous le schéma
  const legende = String(contenu.legende ?? '').trim();
  if (legende) {
    ctx.globalAlpha = 1;
    const taille = Math.round(largeur * 0.062);
    ctx.font = `600 ${taille}px sans-serif`;
    ctx.textAlign = 'center';
    ctx.textBaseline = 'top';
    ctx.fillStyle = decor.nom === 'Studio clair' ? '#3b1a6b' : '#d9f7ff';
    // Jamais plus bas que la zone : sinon la légende se perd sous le sous-titre.
    const yLegende = Math.min(bas - taille * 1.6, cy + r * 1.35);
    ctx.globalAlpha = 1;
    ctx.fillText(legende, cx, yLegende);
  }
  ctx.restore();
}

const FORMES_CONNUES = { axe: 1, barres: 1, cercle: 1, etapes: 1, triangle: 1, onde: 1 };
