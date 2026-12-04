// scenario.test.js — le document de travail de l'atelier.
// Ces tests protègent trois promesses faites à l'utilisateur :
//   1. on ne l'autorise pas à exporter un scénario vide ou incohérent ;
//   2. la ligne de temps rendue correspond exactement à ce qui sera prononcé ;
//   3. une sauvegarde abîmée ne bloque jamais l'application.
import test from 'node:test';
import assert from 'node:assert/strict';
import {
  FORMATS, DECORS, LIMITES, nouveauScenario, nouvelleScene, nouvelleReplique,
  dureeScene, dureeTotale, planningScene, repliqueA, texteValide,
  problemes, exportable, ajouterScene, supprimerScene, ajouterReplique,
  supprimerReplique, modifierReplique, renommer, sauvegarderLocal, chargerLocal, effacerLocal,
} from '../src/atelier/scenario.js';

test('un scénario neuf contient une scène et une réplique', () => {
  const s = nouveauScenario();
  assert.equal(s.scenes.length, 1);
  assert.equal(s.scenes[0].repliques.length, 1);
  assert.equal(s.version, 1);
});

test('le format vertical est bien 1080 x 1920 (celui de la Phase 1)', () => {
  assert.equal(FORMATS.vertical.largeur, 1080);
  assert.equal(FORMATS.vertical.hauteur, 1920);
});

test('trois décors et trois formats sont proposés', () => {
  assert.equal(Object.keys(DECORS).length, 3);
  assert.equal(Object.keys(FORMATS).length, 3);
});

test('la durée d’une scène additionne les répliques', () => {
  const s = nouveauScenario();
  s.scenes[0].repliques = [nouvelleReplique('a', 'neutre', 3), nouvelleReplique('b', 'neutre', 4)];
  assert.equal(dureeScene(s.scenes[0]), 7);
});

test('la durée totale additionne les scènes', () => {
  let s = nouveauScenario();
  s.scenes[0].repliques = [nouvelleReplique('a', 'neutre', 5)];
  s = ajouterScene(s);
  s.scenes[1].repliques = [nouvelleReplique('b', 'neutre', 2)];
  assert.equal(dureeTotale(s), 7);
});

test('la ligne de temps enchaîne les répliques sans trou', () => {
  const scene = nouvelleScene();
  scene.repliques = [nouvelleReplique('un', 'neutre', 2), nouvelleReplique('deux', 'neutre', 3)];
  const plan = planningScene(scene);
  assert.deepEqual(plan.map((p) => [p.debut, p.fin]), [[0, 2], [2, 5]]);
});

test('on retrouve la bonne réplique à un instant donné', () => {
  const scene = nouvelleScene();
  scene.repliques = [nouvelleReplique('un', 'neutre', 2), nouvelleReplique('deux', 'neutre', 3)];
  assert.equal(repliqueA(scene, 0.5).replique.texte, 'un');
  assert.equal(repliqueA(scene, 2.5).replique.texte, 'deux');
  assert.equal(repliqueA(scene, 99), null);
});

test('un texte vide est refusé, un texte trop long aussi', () => {
  assert.equal(texteValide(''), false);
  assert.equal(texteValide('   '), false);
  assert.equal(texteValide('Bonjour'), true);
  assert.equal(texteValide('a'.repeat(LIMITES.caracteresMax + 1)), false);
});

test('un scénario neuf est signalé comme incomplet (texte vide), pas comme exportable', () => {
  const p = problemes(nouveauScenario());
  assert.ok(p.some((x) => x.gravite === 'bloquant'));
  assert.equal(exportable(nouveauScenario()), false);
});

test('un scénario rempli correctement est exportable', () => {
  let s = nouveauScenario();
  s = modifierReplique(s, s.scenes[0].id, s.scenes[0].repliques[0].id, { texte: 'Bonjour à tous.', duree: 4 });
  // Le contenu de la scène est vide par défaut : c'est un avertissement, pas un blocage.
  const avertis = problemes(s).filter((x) => x.gravite !== 'bloquant');
  assert.ok(avertis.every((x) => /titre est vide/.test(x.message)), `avertissements inattendus : ${JSON.stringify(avertis)}`);
  assert.equal(problemes(s).filter((x) => x.gravite === 'bloquant').length, 0);
  assert.equal(exportable(s), true);
});

test('une durée nulle bloque l’export', () => {
  let s = nouveauScenario();
  s = modifierReplique(s, s.scenes[0].id, s.scenes[0].repliques[0].id, { texte: 'Bonjour.', duree: 0 });
  assert.ok(problemes(s).some((x) => /durée nulle/.test(x.message)));
});

test('un texte trop long bloque l’export avec le nombre exact', () => {
  let s = nouveauScenario();
  s = modifierReplique(s, s.scenes[0].id, s.scenes[0].repliques[0].id, { texte: 'a'.repeat(300) });
  const p = problemes(s).find((x) => /caractères/.test(x.message));
  assert.ok(p);
  assert.match(p.message, /300 caractères/);
});

test('on ne peut jamais supprimer la dernière scène ni la dernière réplique', () => {
  let s = nouveauScenario();
  s = supprimerScene(s, s.scenes[0].id);
  assert.equal(s.scenes.length, 1);
  s = supprimerReplique(s, s.scenes[0].id, s.scenes[0].repliques[0].id);
  assert.equal(s.scenes[0].repliques.length, 1);
});

test('les modifications ne touchent jamais l’objet d’origine', () => {
  const s = nouveauScenario();
  const avant = JSON.stringify(s);
  modifierReplique(s, s.scenes[0].id, s.scenes[0].repliques[0].id, { texte: 'changé' });
  ajouterScene(s);
  renommer(s, 'autre titre');
  assert.equal(JSON.stringify(s), avant);
});

test('une nouvelle scène hérite du décor et du format de la précédente', () => {
  let s = nouveauScenario();
  s.scenes[0].decor = 'ardoise';
  s.scenes[0].format = 'carre';
  s = ajouterScene(s);
  assert.equal(s.scenes[1].decor, 'ardoise');
  assert.equal(s.scenes[1].format, 'carre');
});

test('la sauvegarde et la relecture redonnent le même scénario', () => {
  const memoire = new Map();
  const fauxStockage = { getItem: (k) => memoire.get(k) ?? null, setItem: (k, v) => memoire.set(k, v), removeItem: (k) => memoire.delete(k) };
  let s = nouveauScenario({ titre: 'Leçon 1' });
  s = modifierReplique(s, s.scenes[0].id, s.scenes[0].repliques[0].id, { texte: 'Bienvenue.' });
  assert.equal(sauvegarderLocal(s, fauxStockage), true);
  const relu = chargerLocal(fauxStockage);
  assert.equal(relu.titre, 'Leçon 1');
  assert.equal(relu.scenes[0].repliques[0].texte, 'Bienvenue.');
  effacerLocal(fauxStockage);
  assert.equal(chargerLocal(fauxStockage).titre, 'Sans titre');
});

test('une sauvegarde abîmée ne bloque pas : on repart d’un scénario neuf', () => {
  const fauxStockage = { getItem: () => '{ ceci n’est pas du JSON', setItem: () => {}, removeItem: () => {} };
  const s = chargerLocal(fauxStockage);
  assert.equal(s.scenes.length, 1);
});

test('un stockage absent (navigateur qui refuse) ne bloque pas non plus', () => {
  const s = chargerLocal(null);
  assert.equal(s.scenes.length, 1);
  assert.equal(sauvegarderLocal(nouveauScenario(), null), false);
});

test('les identifiants sont uniques', () => {
  const ids = new Set();
  for (let i = 0; i < 200; i++) ids.add(nouvelleReplique().id);
  assert.equal(ids.size, 200);
});
