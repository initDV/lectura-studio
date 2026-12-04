// epreuve-video.mjs — la preuve minimale : Chromium dessine 150 images d'une scène,
// les encode en H.264 + AAC et écrit un MP4. Puis on relit le fichier avec notre vérificateur.
// Ce script ne teste pas l'interface : il teste le TUYAU, ce qui est l'objet de la Phase 1.
import { chromium } from 'playwright';
import { mkdirSync, writeFileSync, readFileSync, existsSync } from 'node:fs';
import { join, dirname } from 'node:path';
import { fileURLToPath } from 'node:url';
import { verifierMp4 } from '../src/verif-mp4.js';

const ici = dirname(fileURLToPath(import.meta.url));
const sortie = join(ici, '..', 'rapports');
mkdirSync(sortie, { recursive: true });

const navigateur = await chromium.launch({ args: ['--no-sandbox', '--disable-gpu'] });
const page = await navigateur.newPage({ acceptDownloads: true });
const rapport = { date: new Date().toISOString(), etapes: {} };

try {
  await page.goto('about:blank');
  rapport.etapes.capacites = await page.evaluate(async () => {
    const r = { webcodecs: typeof VideoEncoder !== 'undefined', h264: false, aac: false };
    if (r.webcodecs) {
      try { r.h264 = (await VideoEncoder.isConfigSupported({ codec: 'avc1.42E01F', width: 1080, height: 1920, bitrate: 8e6, framerate: 30 })).supported; } catch (e) { r.h264Erreur = e.message; }
      try { r.aac = (await AudioEncoder.isConfigSupported({ codec: 'mp4a.40.2', sampleRate: 48000, numberOfChannels: 1, bitrate: 128000 })).supported; } catch (e) { r.aacErreur = e.message; }
    }
    r.ua = navigator.userAgent;
    return r;
  });

  // Encodeur maison dans la page, avec mp4-muxer chargé depuis le build
  await page.addScriptTag({ type: 'module', content: `
    import { Muxer, ArrayBufferTarget } from '/mp4-muxer.js';
    window.__preuve = async () => {
      const canvas = document.createElement('canvas');
      canvas.width = 1080; canvas.height = 1920;
      const ctx = canvas.getContext('2d', { alpha: false });
      const muxer = new Muxer({ target: new ArrayBufferTarget(), video: { codec: 'avc', width: 1080, height: 1920 }, audio: { codec: 'aac', numberOfChannels: 1, sampleRate: 48000 }, fastStart: 'in-memory' });
      const venc = new VideoEncoder({ output: (c, m) => muxer.addVideoChunk(c, m), error: (e) => { window.__err = String(e); } });
      venc.configure({ codec: 'avc1.42E01F', width: 1080, height: 1920, bitrate: 8e6, framerate: 30 });
      const aenc = new AudioEncoder({ output: (c, m) => muxer.addAudioChunk(c, m), error: (e) => { window.__err = String(e); } });
      aenc.configure({ codec: 'mp4a.40.2', sampleRate: 48000, numberOfChannels: 1, bitrate: 128000 });
      const t0 = performance.now();
      const N = 450;
      for (let i = 0; i < N; i++) {
        const t = i / 30;
        const g = ctx.createLinearGradient(0, 0, 0, 1920);
        g.addColorStop(0, '#0d0d12'); g.addColorStop(1, '#2a1b45');
        ctx.fillStyle = g; ctx.fillRect(0, 0, 1080, 1920);
        ctx.fillStyle = '#9b45e0'; ctx.beginPath(); ctx.arc(540 + 200 * Math.sin(t * 2), 900, 180, 0, 7); ctx.fill();
        ctx.fillStyle = '#f4f1ff'; ctx.font = '600 64px sans-serif'; ctx.textAlign = 'center';
        ctx.fillText('Lectura Studio — épreuve', 540, 1500);
        const frame = new VideoFrame(canvas, { timestamp: Math.round(t * 1e6), duration: 33333 });
        venc.encode(frame, { keyFrame: i % 60 === 0 }); frame.close();
        if (i % 20 === 0) while (venc.encodeQueueSize > 8) await new Promise(r => setTimeout(r, 1));
      }
      await venc.flush();
      const sr = 48000, par = 960, n = 15 * sr;
      const signal = new Float32Array(n);
      for (let i = 0; i < n; i++) signal[i] = 0.25 * Math.sin(2 * Math.PI * 220 * i / sr);
      for (let d = 0; d < n; d += par) {
        const morceau = new Float32Array(Math.min(par, n - d)); morceau.set(signal.subarray(d, d + morceau.length));
        const ad = new AudioData({ format: 'f32-planar', sampleRate: sr, numberOfFrames: morceau.length, numberOfChannels: 1, timestamp: Math.round(d / sr * 1e6), data: morceau });
        aenc.encode(ad); ad.close();
      }
      await aenc.flush();
      muxer.finalize();
      const blob = new Blob([muxer.target.buffer], { type: 'video/mp4' });
      const buf = new Uint8Array(await blob.arrayBuffer());
      let s = ''; for (let i = 0; i < buf.length; i += 0x8000) s += String.fromCharCode.apply(null, buf.subarray(i, i + 0x8000));
      return { base64: btoa(s), ms: Math.round(performance.now() - t0), octets: blob.size, erreur: window.__err || null, images: N };
    };
  `});
  // mp4-muxer servi depuis le dossier public
  rapport.etapes.preuve = await page.evaluate(() => window.__preuve());
  const { base64, ...mesures } = rapport.etapes.preuve;
  writeFileSync(join(sortie, 'epreuve-15s.mp4'), Buffer.from(base64, 'base64'));
  const verif = verifierMp4(readFileSync(join(sortie, 'epreuve-15s.mp4')).buffer);
  rapport.etapes.mesures = mesures;
  rapport.etapes.verification = { ok: verif.ok, problemes: verif.problemes, details: verif.details };
} catch (e) {
  rapport.erreur = e.message;
} finally {
  writeFileSync(join(sortie, 'epreuve-video.json'), JSON.stringify(rapport, null, 2));
  console.log(JSON.stringify(rapport, null, 2).slice(0, 3000));
  await navigateur.close();
}
