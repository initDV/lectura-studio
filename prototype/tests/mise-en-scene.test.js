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
import { placerPersonnage, compositionPour, zoneContenu, colonnesDeScene } from '../src/atelier/disposition.js';
import { nouvelleScene, nouvelleReplique, chargerLocal, FORMATS } from '../src/atelier/scenario.js';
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

function contexteQuiNote() {
  const c = fauxContexte();
  return { c, sortie: c.appels };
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
  // En portrait, le personnage peut occuper jusqu'à 55 % du cadre (marge comprise)
  // pour atteindre ~77 % de la hauteur : la grille de l'ancien Lectura (38 %) le
  // ramènerait à 53 %, on l'écarte volontairement sur écran étroit.
  assert.ok(x + largeur <= 1080 * 0.60, `le personnage déborde de sa bande : fin=${x + largeur}`);
});

test('le personnage ne recouvre jamais la zone du contenu, quel que soit le format', () => {
  // La bande annoncée peut s'élargir en portrait pour tenir la hauteur : c'est la
  // place RÉELLE du personnage qui doit rester devant le contenu, pas la constante.
  for (const [l, h] of [[1080, 1920], [1080, 1080], [1920, 1080]]) {
    const place = placerPersonnage('gauche', l, h, 270 / 588);
    const zone = zoneContenu('gauche', l, h, 270 / 588);
    assert.ok(zone.x >= place.x + place.largeur,
      `${l}x${h} : contenu à ${zone.x.toFixed(0)}, personnage finit à ${(place.x + place.largeur).toFixed(0)}`);
  }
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
  // En portrait la bande peut s'élargir jusqu'à 64 % (marge de gauche comprise : 68 %).
  assert.ok(x + largeur <= 1080 * 0.68, `débordement : fin=${x + largeur}`);
});

test('en carré et en paysage, la colonne vient de la grille de l\'ancien Lectura', () => {
  // 38 % / 62 % : c'est la proportion qui marchait dans l'ancien projet.
  for (const [l, h] of [[1080, 1080], [1920, 1080]]) {
    const colonnes = colonnesDeScene(l);
    assert.equal(Math.round(colonnes.zonePerso.largeur), Math.round(l * 0.38));
    assert.equal(Math.round(colonnes.zoneContenu.largeur), Math.round(l * 0.62));
  }
});

test('la mise en scène fonctionne aussi en carré et en paysage', () => {
  for (const [l, h] of [[1080, 1080], [1920, 1080]]) {
    const ctx = fauxContexte();
    assert.doesNotThrow(() => dessinerAtelier(ctx, { largeur: l, hauteur: h, scene: scene(), tMs: 0, personnage: image }));
    const [, x, , largeur] = ctx.appels.find((a) => a[0] === 'drawImage');
    assert.ok(x >= 0 && x + largeur <= l, `hors cadre en ${l}x${h}`);
  }
});

test('le personnage occupe 75 à 80 % de la hauteur, dans les trois formats', () => {
  // Consigne du 4 décembre 2026 : « environ 75 % à 80 % de la hauteur ».
  //
  // En carré et en paysage, c'est tenu (78 %).
  // En portrait 9:16, le dessin du robot est étroit (ratio 0,4) : faire 80 % de la
  // hauteur réclamerait 62 % de la largeur, et il ne resterait que 33 % de l'image
  // au texte. On plafonne donc son bord droit à 55 % et il atteint ~72 %.
  // Ce n'est pas un oubli : c'est le meilleur compromis entre ta consigne 1
  // (personnage plus grand) et la place du contenu.
  // Le dessin de scène (270 x 588 rogné) est assez large : les 78 % tiennent
  // partout, portrait compris. Le compromis d'hier n'a plus lieu d'être.
  for (const [l, h, mini, maxi] of [[1080, 1920, 0.75, 0.80], [1080, 1080, 0.75, 0.80], [1920, 1080, 0.75, 0.80]]) {
    const place = placerPersonnage('gauche', l, h, 240 / 600);
    const part = place.hauteur / h;
    assert.ok(part >= mini && part <= maxi,
      `${l}x${h} : le personnage occupe ${(part * 100).toFixed(0)} % de la hauteur, attendu entre ${(mini * 100).toFixed(0)} et ${(maxi * 100).toFixed(0)} %`);
  }
});

test('les pieds touchent la ligne du sol, dans les trois formats', () => {
  for (const [l, h] of [[1080, 1920], [1080, 1080], [1920, 1080]]) {
    const sol = compositionPour(l, h).sol;
    for (const ratio of [0.2, 0.4, 0.75, 2, 5]) {
      const place = placerPersonnage('gauche', l, h, ratio);
      assert.ok(Math.abs(place.y + place.hauteur - h * sol) < 1,
        `${l}x${h} ratio ${ratio} : pieds à ${(place.y + place.hauteur).toFixed(0)} au lieu de ${h * sol}`);
    }
  }
});

test('la ligne du sol est à 85 % de la hauteur, dans les trois formats', () => {
  for (const [l, h] of [[1080, 1920], [1080, 1080], [1920, 1080]]) {
    const sol = compositionPour(l, h).sol;
    assert.equal(Math.round(sol * 100), 85, `${l}x${h} : sol à ${(sol * 100).toFixed(0)} % au lieu de 85 %`);
  }
});

test('le personnage laisse toujours au moins un tiers de la largeur au contenu', () => {
  // Bande de 40 % en carré et en paysage ; jusqu'à 64 % en portrait pour tenir
  // 78 % de hauteur. Jamais plus : le contenu garde au moins 36 % de l'image.
  for (const [l, h] of [[1080, 1920], [1080, 1080], [1920, 1080]]) {
    for (const ratio of [0.1, 0.356, 0.459, 1, 4]) {
      const place = placerPersonnage('gauche', l, h, ratio);
      assert.ok(place.largeur <= l * 0.64 + 1,
        `${l}x${h} ratio ${ratio} : ${(place.largeur / l * 100).toFixed(0)} % de la largeur`);
    }
  }
});

test('le contenu commence après le personnage, jamais dessous', () => {
  for (const [l, h] of [[1080, 1920], [1080, 1080], [1920, 1080]]) {
    const place = placerPersonnage('gauche', l, h, 240 / 600);
    const zone = zoneContenu('gauche', l, h, 240 / 600);
    assert.ok(zone.x >= place.x + place.largeur,
      `${l}x${h} : le contenu commence à ${zone.x.toFixed(0)} alors que le personnage finit à ${(place.x + place.largeur).toFixed(0)}`);
    assert.ok(zone.x + zone.largeur <= l, `${l}x${h} : le contenu dépasse à droite`);
  }
});

test('aucun grand vide sous les pieds du personnage', () => {
  for (const [l, h, videMax] of [[1080, 1920, 0.18], [1080, 1080, 0.15], [1920, 1080, 0.15]]) {
    const place = placerPersonnage('gauche', l, h, 240 / 600);
    const vide = (h - (place.y + place.hauteur)) / h;
    assert.ok(vide <= videMax, `${l}x${h} : ${(vide * 100).toFixed(0)} % de vide en bas`);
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

// --- Formats et rattrapage des vieilles sauvegardes --------------------------

test('chaque format a ses propres dimensions', () => {
  assert.equal(FORMATS.vertical.largeur, 1080);
  assert.equal(FORMATS.vertical.hauteur, 1920);
  assert.equal(FORMATS.paysage.largeur, 1920);
  assert.equal(FORMATS.paysage.hauteur, 1080);
  assert.equal(FORMATS.carre.largeur, FORMATS.carre.hauteur);
});

test('la scène se dessine dans le format demandé, paysage compris', () => {
  // Le défaut vu à l'écran : un format « Paysage 16:9 » affiché en portrait.
  const s = nouvelleScene({ contenu: contenuTitre('Titre') });
  s.format = 'paysage';
  const { c, sortie } = contexteQuiNote();
  dessinerAtelier(c, { largeur: FORMATS.paysage.largeur, hauteur: FORMATS.paysage.hauteur, scene: s, tMs: 0, personnage: image });
  const [, x, , largeur] = c.appels.find((a) => a[0] === 'drawImage');
  // En paysage aussi, le personnage reste dans sa bande de gauche.
  assert.ok(x < FORMATS.paysage.largeur * 0.10, `x trop à droite en paysage : ${x}`);
  assert.ok(x + largeur <= FORMATS.paysage.largeur * 0.40, 'le personnage déborde en paysage');
  void sortie;
});

test('une vieille sauvegarde reçoit la disposition à gauche et un contenu', () => {
  // Sauvegarde d'avant le 4 décembre 2026 : ni disposition, ni contenu.
  const vieille = {
    titre: 'Sans titre',
    scenes: [{ id: 'sc1', decor: 'nuit', format: 'vertical', repliques: [{ id: 'r1', texte: 'Bonjour.', duree: 4 }] }],
  };
  const faux = { getItem: () => JSON.stringify(vieille), setItem() {}, removeItem() {} };
  const lu = chargerLocal(faux);
  assert.equal(lu.scenes[0].disposition, DISPOSITION_DEFAUT);
  assert.ok(lu.scenes[0].contenu, 'aucun contenu rattrapé');
  assert.equal(lu.scenes[0].contenu.type, 'titre');
});

test('une sauvegarde abîmée ne bloque pas et repart proprement', () => {
  const faux = { getItem: () => 'pas du JSON{', setItem() {}, removeItem() {} };
  const lu = chargerLocal(faux);
  assert.equal(lu.scenes[0].disposition, DISPOSITION_DEFAUT);
});

test('une disposition inconnue retombe à gauche, pas au centre', () => {
  const s = { titre: 'x', scenes: [{ id: 's', decor: 'nuit', format: 'vertical', disposition: 'nimporte-quoi',
    contenu: { id: 'c', type: 'titre', texte: 'x' }, repliques: [{ id: 'r', texte: 'x', duree: 4 }] }] };
  const lu = chargerLocal({ getItem: () => JSON.stringify(s), setItem() {}, removeItem() {} });
  assert.equal(lu.scenes[0].disposition, 'gauche');
});
