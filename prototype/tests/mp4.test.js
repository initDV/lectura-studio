// mp4.test.js — vérifie le vérificateur.
// On construit un MP4 minimal mais réel (ftyp, moov avant mdat) et on vérifie que notre lecteur
// retrouve bien le format, les dimensions, la durée, le nombre d'images et les deux pistes.
// Ce test tourne sans navigateur : c'est lui qui protège les critères C1, C2 et C3 en compilation.
import { test } from 'node:test';
import assert from 'node:assert/strict';
import { verifierMp4 } from '../src/verif-mp4.js';

/** Écrit une boîte MP4 : taille (4) + type (4) + corps. */
function boite(type, corps) {
  const taille = 8 + corps.length;
  const b = new Uint8Array(taille);
  new DataView(b.buffer).setUint32(0, taille);
  for (let i = 0; i < 4; i++) b[4 + i] = type.charCodeAt(i);
  b.set(corps, 8);
  return b;
}
const u32 = (...n) => { const b = new Uint8Array(n.length * 4); const v = new DataView(b.buffer); n.forEach((x, i) => v.setUint32(i * 4, x >>> 0)); return b; };
const u16 = (...n) => { const b = new Uint8Array(n.length * 2); const v = new DataView(b.buffer); n.forEach((x, i) => v.setUint16(i * 2, x)); return b; };
const ascii = (s) => Uint8Array.from([...s].map((c) => c.charCodeAt(0)));
const concat = (...parts) => { const n = parts.reduce((a, p) => a + p.length, 0); const o = new Uint8Array(n); let p = 0; for (const x of parts) { o.set(x, p); p += x.length; } return o; };

/** Construit une piste complète (trak) avec le codec, les dimensions et les durées voulues. */
function trak({ type, codec, largeur = 0, hauteur = 0, frequence = 0, echantillons, delta, echelle }) {
  const hdlr = boite('hdlr', concat(u32(0, 0), ascii(type), new Uint8Array(12)));
  // Entrée d'échantillon (VisualSampleEntry) : offset 0 = taille, 4 = type, 8 = reserved(6)+dref(2),
  // 16 = version(2)+revision(2)+vendor(4), 24 = width(2)+height(2) → d'où 24 octets avant les dimensions.
  const entree = type === 'vide'
    ? concat(u32(0), ascii(codec), new Uint8Array(16), u16(largeur, hauteur), u32(0x00480000, 0x00480000, 0), u16(1))
    : concat(u32(0), ascii(codec), new Uint8Array(16), u16(1, 16, 0, 0), u32(frequence * 65536));
  const stsd = boite('stsd', concat(u32(0, 1), entree));
  const stts = boite('stts', concat(u32(0, 1), u32(echantillons, delta)));
  const stbl = boite('stbl', concat(stsd, stts));
  const minf = boite('minf', stbl);
  const mdhd = boite('mdhd', concat(u32(0, 0, 0), u32(echelle), u32(0), u16(0x55c4, 0)));
  const mdia = boite('mdia', concat(mdhd, hdlr, minf));
  return boite('trak', mdia);
}

function construire({ largeur = 1080, hauteur = 1920, codecVideo = 'avc1', codecAudio = 'mp4a', images = 450, fps = 30, audioSecondes = 15, moovAvantMdat = true } = {}) {
  const ftyp = boite('ftyp', concat(ascii('isom'), u32(512), ascii('isom'), ascii('avc1'), ascii('mp41')));
  const mvhd = boite('mvhd', new Uint8Array(100));
  const video = trak({ type: 'vide', codec: codecVideo, largeur, hauteur, echantillons: images, delta: 90000 / fps, echelle: 90000 });
  const audio = trak({ type: 'soun', codec: codecAudio, frequence: 48000, echantillons: Math.round((audioSecondes * 48000) / 1024), delta: 1024, echelle: 48000 });
  const moov = boite('moov', concat(mvhd, video, audio));
  const mdat = boite('mdat', new Uint8Array(2000));
  const fichier = concat(ftyp, moovAvantMdat ? moov : mdat, moovAvantMdat ? mdat : moov);
  return fichier.buffer;
}

test('un fichier conforme passe tous les critères de format', () => {
  const r = verifierMp4(construire());
  assert.equal(r.ok, true, r.problemes.join(' · '));
  assert.equal(r.details.images, 450);
  assert.ok(Math.abs(r.details.dureeS - 15) < 0.001);
  assert.equal(r.details.moovAvantMdat, true);
  assert.equal(r.details.pistes.length, 2);
});

test('refuse un codec vidéo qui n’est pas H.264', () => {
  const r = verifierMp4(construire({ codecVideo: 'vp09' }));
  assert.equal(r.ok, false);
  assert.ok(r.problemes.some((p) => /H\.264/.test(p)), r.problemes.join(' · '));
});

test('refuse l’absence de piste audio (TikTok exige du son)', () => {
  const ftyp = boite('ftyp', concat(ascii('isom'), u32(512), ascii('isom')));
  const mvhd = boite('mvhd', new Uint8Array(100));
  const video = trak({ type: 'vide', codec: 'avc1', largeur: 1080, hauteur: 1920, echantillons: 450, delta: 3000, echelle: 90000 });
  const fichier = concat(ftyp, boite('moov', concat(mvhd, video)), boite('mdat', new Uint8Array(500)));
  const r = verifierMp4(fichier.buffer);
  assert.ok(r.problemes.some((p) => /audio/i.test(p)), r.problemes.join(' · '));
});

test('refuse des mauvaises dimensions (pas du 9:16)', () => {
  const r = verifierMp4(construire({ largeur: 1920, hauteur: 1080 }));
  assert.equal(r.ok, false);
  assert.ok(r.problemes.some((p) => /1080×1920/.test(p)));
});

test('refuse une durée qui n’est pas 15 s', () => {
  const r = verifierMp4(construire({ audioSecondes: 12 }));
  assert.ok(Math.abs(r.details.dureeAudioS - 12) < 0.05, String(r.details.dureeAudioS));
  assert.ok(r.problemes.some((p) => /Écart de durée/.test(p)), r.problemes.join(' · '));
});

test('signale un moov placé après mdat', () => {
  const r = verifierMp4(construire({ moovAvantMdat: false }));
  assert.equal(r.details.moovAvantMdat, false);
  assert.ok(r.problemes.some((p) => /moov/.test(p)));
});
