// dessin-atelier.test.js — le dessin de l'atelier, testé sans navigateur.
// On fournit un faux contexte de canevas qui note tout ce qu'on lui demande.
// Ainsi on peut vérifier que le sous-titre est bien dessiné, qu'il ne déborde pas,
// et que les repères n'apparaissent que si on les demande.
import test from 'node:test';
import assert from 'node:assert/strict';
import { dessinerAtelier, couperEnLignes, teinter } from '../src/atelier/dessin-atelier.js';
import { nouvelleScene, nouvelleReplique } from '../src/atelier/scenario.js';

/** Faux contexte 2D : enregistre les appels, mesure le texte naïvement. */
function fauxContexte() {
  const appels = [];
  const ctx = {
    appels,
    fillStyle: '', strokeStyle: '', lineWidth: 1, font: '', textAlign: '', textBaseline: '',
    fillRect: (...a) => appels.push(['fillRect', ...a]),
    strokeRect: (...a) => appels.push(['strokeRect', ...a]),
    beginPath: () => appels.push(['beginPath']),
    moveTo: () => {}, lineTo: () => {}, stroke: () => appels.push(['stroke']),
    arc: () => {}, arcTo: () => {}, closePath: () => {}, drawImage: (...a) => appels.push(['drawImage', ...a]),
    fill: () => appels.push(['fill']),
    save: () => {}, restore: () => {}, setLineDash: () => {},
    createLinearGradient: () => ({ addColorStop: () => {} }),
    createRadialGradient: () => ({ addColorStop: () => {} }),
    // Mesure : 0,5 * taille de police par caractère. Suffit pour tester la découpe.
    measureText: (t) => {
      const taille = Number((/ (\d+)px/.exec(ctx.font) || [0, 16])[1]);
      return { width: String(t).length * taille * 0.5 };
    },
    fillText: (t, x, y) => appels.push(['fillText', t, x, y]),
  };
  return ctx;
}

const textes = (ctx) => ctx.appels.filter((a) => a[0] === 'fillText').map((a) => a[1]);

function sceneAvec(texte, duree = 10, decor = 'nuit', format = 'vertical') {
  const scene = nouvelleScene({ decor, format });
  scene.repliques = [nouvelleReplique(texte, 'neutre', duree)];
  return scene;
}

test('le sous-titre de la réplique en cours est dessiné', () => {
  const ctx = fauxContexte();
  dessinerAtelier(ctx, { largeur: 1080, hauteur: 1920, scene: sceneAvec('Bonjour tout le monde'), tMs: 1000 });
  assert.ok(textes(ctx).join(' ').includes('Bonjour'));
});

test('au-delà de la dernière réplique, plus aucun sous-titre', () => {
  const ctx = fauxContexte();
  dessinerAtelier(ctx, { largeur: 1080, hauteur: 1920, scene: sceneAvec('Court', 2), tMs: 9000 });
  assert.equal(textes(ctx).length, 0);
});

test('les sous-titres peuvent être masqués', () => {
  const ctx = fauxContexte();
  dessinerAtelier(ctx, { largeur: 1080, hauteur: 1920, scene: sceneAvec('Visible'), tMs: 500, sousTitres: false });
  assert.equal(textes(ctx).length, 0);
});

test('le personnage est dessiné s’il est fourni, et pas sinon', () => {
  const avec = fauxContexte();
  dessinerAtelier(avec, { largeur: 1080, hauteur: 1920, scene: sceneAvec('x'), tMs: 0, personnage: { naturalWidth: 240, naturalHeight: 600 } });
  assert.ok(avec.appels.some((a) => a[0] === 'drawImage'));

  const sans = fauxContexte();
  dessinerAtelier(sans, { largeur: 1080, hauteur: 1920, scene: sceneAvec('x'), tMs: 0 });
  assert.ok(!sans.appels.some((a) => a[0] === 'drawImage'));
});

test('les repères n’apparaissent que si on les demande', () => {
  const sans = fauxContexte();
  dessinerAtelier(sans, { largeur: 1080, hauteur: 1920, scene: sceneAvec('x'), tMs: 0 });
  assert.equal(sans.appels.filter((a) => a[0] === 'strokeRect').length, 0);

  const avec = fauxContexte();
  dessinerAtelier(avec, { largeur: 1080, hauteur: 1920, scene: sceneAvec('x'), tMs: 0, reperes: true });
  assert.equal(avec.appels.filter((a) => a[0] === 'strokeRect').length, 3);
});

test('un décor inconnu retombe sur la nuit violette au lieu de planter', () => {
  const ctx = fauxContexte();
  assert.doesNotThrow(() => dessinerAtelier(ctx, { largeur: 1080, hauteur: 1920, scene: sceneAvec('x', 5, 'inexistant'), tMs: 0 }));
});

test('une scène vide ne fait pas planter le dessin', () => {
  const ctx = fauxContexte();
  assert.doesNotThrow(() => dessinerAtelier(ctx, { largeur: 1080, hauteur: 1920, scene: { repliques: [] }, tMs: 0 }));
});

test('la découpe respecte le nombre de lignes maximum et ne perd aucun mot', () => {
  const ctx = fauxContexte();
  ctx.font = '600 58px sans-serif';
  const texte = 'un deux trois quatre cinq six sept huit neuf dix onze douze';
  const lignes = couperEnLignes(ctx, texte, 200, 2);
  assert.equal(lignes.length, 2);
  const retrouves = lignes.join(' ').split(/\s+/);
  for (const mot of texte.split(' ').slice(0, 5)) assert.ok(retrouves.includes(mot), `mot perdu : ${mot}`);
});

test('un seul mot très long ne disparaît pas', () => {
  const ctx = fauxContexte();
  ctx.font = '600 58px sans-serif';
  const lignes = couperEnLignes(ctx, 'Anticonstitutionnellement', 10, 2);
  assert.equal(lignes.length, 1);
  assert.equal(lignes[0], 'Anticonstitutionnellement');
});

test('teinter transforme une couleur en transparence', () => {
  assert.equal(teinter('#9b45e0', 0.5), 'rgba(155,69,224,0.5)');
  assert.equal(teinter('pas une couleur', 0.2), 'rgba(0,0,0,0.2)');
});
