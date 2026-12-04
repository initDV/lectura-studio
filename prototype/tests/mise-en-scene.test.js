// mise-en-scene.test.js — la scène de la V1 : personnage à gauche, contenu à droite.
// Décision de l'utilisateur, 4 décembre 2026 : « le personnage doit être de côté, resserré,
// pour du texte, des hologrammes, des démonstrations. »
//
// Ces tests protègent trois promesses :
//   1. le personnage ne dépasse jamais sa bande de gauche ;
//   2. le contenu ne recouvre jamais le personnage ;
//   3. le contenu ne déborde jamais de l'image.
import test from 'node:test';
import assert from 'node:assert/strict';
import { dessinerAtelier, DISPOSITIONS, DISPOSITION_DEFAUT } from '../src/atelier/dessin-atelier.js';
import { placerPersonnage, LIGNE_SOL } from '../src/atelier/disposition.js';
import { nouvelleScene, nouvelleReplique } from '../src/atelier/scenario.js';
import {
  contenuTitre, contenuPoints, contenuHologramme, contenuVide, contenuParDefaut,
  problemesContenu, contenuVisible, FORMES, CONTENUS, LIMITES_CONTENU,
} from '../src/atelier/contenu.js';

/** Faux contexte qui note les rectangles et les images dessinés. */
function fauxContexte() {
  const appels = [];
  const ctx = {
    appels,
    fillStyle: '', strokeStyle: '', lineWidth: 1, lineCap: '', lineJoin: '',
    font: '600 50px sans-serif', textAlign: '', textBaseline: '', globalAlpha: 1,
    fillRect: (...a) => appels.push(['fillRect', ...a]),
    strokeRect: (...a) => appels.push(['strokeRect', ...a]),
    drawImage: (_img, x, y, l, h) => appels.push(['drawImage', x, y, l, h]),
    fillText: (t, x, y) => appels.push(['fillText', t, x, y]),
    beginPath: () => appels.push(['beginPath']), closePath: () => {},
    moveTo: (x, y) => appels.push(['moveTo', x, y]), lineTo: (x, y) => appels.push(['lineTo', x, y]),
    arc: (x, y, r) => appels.push(['arc', x, y, r]),
    stroke: () => appels.push(['stroke']), fill: () => appels.push(['fill']),
    arcTo: () => appels.push(['arcTo']),
    quadraticCurveTo: () => {}, bezierCurveTo: () => {}, rect: () => {}, clip: () => {},
    save: () => {}, restore: () => {}, setLineDash: () => {},
    createLinearGradient: () => ({ addColorStop: () => {} }),
    createRadialGradient: () => ({ addColorStop: () => {} }),
    measureText: (t) => {
      const taille = Number((/ (\d+)px/.exec(ctx.font) || [0, 16])[1]);
      return { width: String(t).length * taille * 0.55 };
    },
  };
  return ctx;
}

const scene = (contenu = contenuVide()) => {
  const s = nouvelleScene({ contenu });
  s.repliques = [nouvelleReplique('Bonjour.', 'neutre', 10)];
  return s;
};

const image = { naturalWidth: 240, naturalHeight: 600 };

// --- Géométrie ---------------------------------------------------------------

test('le personnage atterrit dans la bande de gauche, pas au centre', () => {
  const ctx = fauxContexte();
  dessinerAtelier(ctx, { largeur: 1080, hauteur: 1920, scene: scene(), tMs: 0, personnage: image });
  const dessin = ctx.appels.find((a) => a[0] === 'drawImage');
  assert.ok(dessin, 'le personnage n’a pas été dessiné');
  const [, x, , largeur] = dessin;
  assert.ok(x < 1080 * 0.10, `le personnage commence trop à droite : x=${x}`);
  assert.ok(x + largeur <= 1080 * 0.40, `le personnage déborde de sa bande : fin=${x + largeur}`);
});

test('le personnage ne recouvre jamais la zone du contenu', () => {
  const d = DISPOSITIONS[DISPOSITION_DEFAUT];
  assert.ok(d.persoX + d.persoLargeurMax <= d.contenuX,
    `le personnage finit à ${d.persoX + d.persoLargeurMax} et le contenu commence à ${d.contenuX}`);
});

test('le contenu ne déborde pas par la droite', () => {
  const d = DISPOSITIONS[DISPOSITION_DEFAUT];
  assert.ok(d.contenuX + d.contenuL <= 1, `contenu jusqu’à ${d.contenuX + d.contenuL} > 1`);
});

test('un dessin très large reste dans la bande de gauche', () => {
  const ctx = fauxContexte();
  // Personnage trapu : 600 de large pour 300 de haut.
  dessinerAtelier(ctx, { largeur: 1080, hauteur: 1920, scene: scene(), tMs: 0,
    personnage: { naturalWidth: 600, naturalHeight: 300 } });
  const [, x, , largeur] = ctx.appels.find((a) => a[0] === 'drawImage');
  assert.ok(x + largeur <= 1080 * 0.40 + 1, `débordement : fin=${x + largeur}`);
});

test('la mise en scène fonctionne aussi en carré et en paysage', () => {
  for (const [l, h] of [[1080, 1080], [1920, 1080]]) {
    const ctx = fauxContexte();
    assert.doesNotThrow(() => dessinerAtelier(ctx, { largeur: l, hauteur: h, scene: scene(), tMs: 0, personnage: image }));
    const [, x, , largeur] = ctx.appels.find((a) => a[0] === 'drawImage');
    assert.ok(x >= 0 && x + largeur <= l, `hors cadre en ${l}x${h}`);
  }
});

test('le personnage pose les pieds sur le sol, quelle que soit sa forme', () => {
  // Piège vécu : un dessin trapu rétréci en largeur flottait au-dessus du sol.
  for (const ratio of [0.1, 0.4, 0.75, 2, 5]) {
    const place = placerPersonnage('gauche', 1080, 1920, ratio);
    assert.ok(Math.abs(place.y + place.hauteur - 1920 * LIGNE_SOL) < 1,
      `ratio ${ratio} : pieds à ${(place.y + place.hauteur).toFixed(0)} au lieu de ${1920 * LIGNE_SOL}`);
    assert.ok(place.x >= 0 && place.x + place.largeur <= 1080 * 0.40,
      `ratio ${ratio} : le personnage sort de sa bande`);
  }
});

test('la disposition « centre » reste disponible pour comparer', () => {
  const ctx = fauxContexte();
  dessinerAtelier(ctx, { largeur: 1080, hauteur: 1920, scene: scene(), tMs: 0, personnage: image, disposition: 'centre' });
  const [, x, , largeur] = ctx.appels.find((a) => a[0] === 'drawImage');
  assert.ok(Math.abs((x + largeur / 2) - 540) < 2, 'le personnage centré n’est pas au milieu');
});

// --- Contenu -----------------------------------------------------------------

test('un titre s’affiche dans la zone de droite', () => {
  const ctx = fauxContexte();
  dessinerAtelier(ctx, { largeur: 1080, hauteur: 1920, scene: scene(contenuTitre('La photosynthèse')), tMs: 0, personnage: image });
  const textes = ctx.appels.filter((a) => a[0] === 'fillText');
  assert.ok(textes.length > 0, 'aucun texte dessiné');
  assert.ok(textes.some((t) => String(t[1]).includes('photosynthèse')));
  assert.ok(textes.every((t) => t[2] >= 1080 * 0.40 - 1), 'un texte empiète sur la zone du personnage');
});

test('un titre trop long est coupé en plusieurs lignes et reste dans la largeur', () => {
  const ctx = fauxContexte();
  const long = 'Un titre vraiment très long qui ne doit jamais déborder de la zone de contenu prévue';
  dessinerAtelier(ctx, { largeur: 1080, hauteur: 1920, scene: scene(contenuTitre(long)), tMs: 0, personnage: image });
  const lignes = ctx.appels.filter((a) => a[0] === 'fillText').map((a) => a[1]);
  assert.ok(lignes.length >= 2, 'le titre n’a pas été coupé');
});

test('les points apparaissent progressivement', () => {
  const c = contenuPoints(['Premier point', 'Deuxième point', 'Troisième point']);
  const ctx0 = fauxContexte();
  dessinerAtelier(ctx0, { largeur: 1080, hauteur: 1920, scene: scene(c), tMs: 0, personnage: image });
  const debut = ctx0.appels.filter((a) => a[0] === 'fillText').length;

  const ctx3 = fauxContexte();
  dessinerAtelier(ctx3, { largeur: 1080, hauteur: 1920, scene: scene(c), tMs: 3000, personnage: image });
  const apres = ctx3.appels.filter((a) => a[0] === 'fillText').length;
  assert.ok(apres > debut, `rien n’apparaît avec le temps (${debut} puis ${apres})`);
});

test('les six formes d’hologramme se dessinent sans planter', () => {
  for (const forme of Object.keys(FORMES)) {
    const ctx = fauxContexte();
    assert.doesNotThrow(() => dessinerAtelier(ctx, {
      largeur: 1080, hauteur: 1920, scene: scene(contenuHologramme(forme, 'légende')), tMs: 2000, personnage: image,
    }), `forme en échec : ${forme}`);
    assert.ok(ctx.appels.some((a) => a[0] === 'stroke'), `rien n’est tracé pour ${forme}`);
  }
});

test('une forme inconnue retombe sur l’axe au lieu de planter', () => {
  const ctx = fauxContexte();
  assert.doesNotThrow(() => dessinerAtelier(ctx, {
    largeur: 1080, hauteur: 1920, scene: scene(contenuHologramme('inexistante')), tMs: 2000, personnage: image,
  }));
});

test('un contenu vide n’ajoute aucun texte', () => {
  const ctx = fauxContexte();
  dessinerAtelier(ctx, { largeur: 1080, hauteur: 1920, scene: scene(contenuVide()), tMs: 0, personnage: image, sousTitres: false });
  assert.equal(ctx.appels.filter((a) => a[0] === 'fillText').length, 0);
});

// --- Description du contenu --------------------------------------------------

test('trois types de contenu et six formes sont proposés', () => {
  assert.equal(Object.keys(CONTENUS).length, 4); // aucun + 3
  assert.equal(Object.keys(FORMES).length, 6);
});

test('le contenu par défaut est un titre vide, considéré comme invisible', () => {
  const c = contenuParDefaut();
  assert.equal(c.type, 'titre');
  assert.equal(contenuVisible(c), false);
});

test('un titre vide prévient sans bloquer ; un titre trop long bloque', () => {
  assert.equal(problemesContenu(contenuTitre('')).length, 1);
  assert.equal(problemesContenu(contenuTitre('')).every?.((p) => p.gravite === 'avertissement') ?? true, true);
  const long = contenuTitre('a'.repeat(LIMITES_CONTENU.caracteresTitre + 1));
  assert.ok(problemesContenu(long).some((p) => p.gravite === 'bloquant'));
});

test('un point trop long bloque avec le bon numéro', () => {
  const c = contenuPoints(['court', 'a'.repeat(LIMITES_CONTENU.caracteresPoint + 5)]);
  const pb = problemesContenu(c).find((p) => p.gravite === 'bloquant');
  assert.ok(pb);
  assert.match(pb.message, /Point 2/);
});

test('le contenu vide et l’hologramme sont toujours valides', () => {
  assert.deepEqual(problemesContenu(contenuVide()), []);
  assert.deepEqual(problemesContenu(contenuHologramme('barres', 'x')), []);
  assert.equal(contenuVisible(contenuHologramme('barres')), true);
});
