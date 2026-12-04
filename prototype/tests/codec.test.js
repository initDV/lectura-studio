// codec.test.js — le niveau H.264 doit correspondre à la taille de l'image.
// Défaut réel trouvé sur le téléphone de l'utilisateur (4 décembre 2026) :
// « H.264 INDISPONIBLE » alors que l'encodeur existait, parce que le niveau 3.1
// était écrit en dur alors qu'il plafonne à 1280 x 720.
import test from 'node:test';
import assert from 'node:assert/strict';
import { codecVideo, candidatsVideo } from '../src/export-mp4.js';

const niveau = (c) => parseInt(c.slice(-2), 16);

test('1080 x 1920 à 30 i/s exige au moins le niveau 4.0', () => {
  const c = codecVideo(1080, 1920, 30);
  assert.match(c, /^avc1\.42E0/);
  assert.ok(niveau(c) >= 0x28, `${c} : niveau trop bas pour 1080 x 1920`);
});

test('1080 x 1920 ne réclame jamais le niveau 3.1', () => {
  assert.notEqual(niveau(codecVideo(1080, 1920, 30)), 0x1f);
});

test('720 x 1280 tient dans le niveau 3.1', () => {
  assert.equal(codecVideo(720, 1280, 30), 'avc1.42E01F');
});

test('les candidats sont classés et sans doublon', () => {
  const l = candidatsVideo(1080, 1920, 30);
  assert.ok(l.length >= 2);
  assert.equal(new Set(l).size, l.length);
  assert.ok(l.every((c) => /^avc1\.[0-9A-F]{6}$/.test(c)));
});

test('le repli 720 x 1280 est présent pour une vidéo 1080 x 1920', () => {
  assert.ok(candidatsVideo(1080, 1920, 30).includes('avc1.42E01F'));
});
