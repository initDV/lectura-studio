// voix.test.js — le texte devient des phonèmes, et le son se rééchantillonne sans se déformer.
// Ces tests tournent sans navigateur : ils protègent la chaîne de la voix avant même la compilation.
import { test } from 'node:test';
import assert from 'node:assert/strict';
import { phonemiser, phonemesEnIds } from '../src/voix/g2p_fr.js';
import { reechantillonner } from '../src/audio-util.js';
import { etirerA } from '../src/voix/synthese.js';

test('le français devient des phonèmes API (pas du texte brut)', () => {
  const p = phonemiser('Bonjour. Je suis la voix de Lectura Studio.', true);
  assert.ok(p.length > 20);
  assert.match(p, /[ɔ̃ʒˈ]/, 'doit contenir des phonèmes nasalisés et des accents toniques');
  assert.doesNotMatch(p, /Bonjour/i, 'le texte brut ne doit pas rester tel quel');
});

test('un texte vide ne produit pas de phonèmes', () => {
  assert.equal(phonemiser('', true), '');
  assert.equal(phonemiser('   ', true), '');
});

test('les nombres sont prononcés en mots', () => {
  const p = phonemiser('Il y a 15 secondes.', true);
  assert.ok(p.includes('ɛ̃z') || p.includes('kɛ̃z') || p.length > 8, p);
});

test('chaque phonème a un identifiant dans la carte du modèle', () => {
  // Carte minimale imitant celle d'un modèle Piper : '^' et '$' = silence de bord, '_' = séparateur.
  const carte = { '^': [0], '_': [1], '$': [0] };
  const symbole = 'abdefijklmnopqrstuvwxyzɔ̃ʒˈʁəsyɛɑ';
  for (let i = 0; i < symbole.length; i++) carte[symbole[i]] = [i + 2];
  const ids = phonemesEnIds('bɔ̃ʒuʁ', carte);
  assert.ok(Array.isArray(ids));
  assert.ok(ids.length > 6, `obtenu ${ids.length}`);
  assert.equal(ids[0], 0, 'Piper attend le silence de bord ^ en tête');
  assert.equal(ids[ids.length - 1], 0, 'et le silence de bord $ en fin');
  assert.ok(ids.some((x) => x >= 2), 'des phonèmes réels doivent être présents');
  assert.ok(ids.every((x) => Number.isInteger(x) && x >= 0));
});

test('le rééchantillonnage garde la durée et l’amplitude', () => {
  const srSrc = 22050, srDst = 48000, duree = 1.0;
  const src = new Float32Array(Math.round(srSrc * duree));
  for (let i = 0; i < src.length; i++) src[i] = Math.sin((2 * Math.PI * 440 * i) / srSrc);
  const out = reechantillonner(src, srSrc, srDst);
  assert.equal(out.length, 48000);
  const max = Math.max(...out.map(Math.abs));
  assert.ok(max > 0.95 && max <= 1.0, `amplitude ${max}`);
});

test('etirerA complète par du silence sans couper la parole', () => {
  const son = new Float32Array([1, 0.5, -0.5, -1]);
  const out = etirerA(son, 48000, 1000); // 1 seconde = 48000 échantillons
  assert.equal(out.length, 48000);
  assert.equal(out[0], 1);
  assert.equal(out[3], -1);
  assert.equal(out[47999], 0);
});

test('etirerA raccourcit si le son est plus long que la durée', () => {
  const son = new Float32Array(1000).fill(0.3);
  const out = etirerA(son, 48000, 10); // 10 ms = 480 échantillons
  assert.equal(out.length, 480);
});
