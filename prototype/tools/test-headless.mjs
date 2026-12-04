// test-headless.mjs — quel mode de lancement de Chromium donne accès à WebCodecs ?
// Question décisive : sans VideoEncoder, aucune vidéo ne peut être produite côté navigateur.
import { chromium } from 'playwright';

const essais = [
  { nom: 'headless défaut', headless: true, args: ['--no-sandbox'] },
  { nom: 'headless=new', headless: true, args: ['--no-sandbox', '--headless=new'] },
  { nom: 'habituel + swiftshader', headless: true, args: ['--no-sandbox', '--use-gl=swiftshader', '--enable-unsafe-swiftshader'] },
  { nom: 'fenêtré (Xvfb)', headless: false, args: ['--no-sandbox'] },
];

for (const e of essais) {
  try {
    const b = await chromium.launch({ headless: e.headless, args: e.args });
    const p = await b.newPage();
    await p.goto('data:text/html,<h1>test</h1>');
    const r = await p.evaluate(async () => {
      const out = { sec: window.isSecureContext, video: typeof VideoEncoder !== 'undefined', audio: typeof AudioEncoder !== 'undefined' };
      if (out.video) {
        try { out.h264 = (await VideoEncoder.isConfigSupported({ codec: 'avc1.42E01F', width: 1280, height: 720, bitrate: 4e6, framerate: 30 })).supported; } catch (err) { out.err = err.message; }
        try { out.aac = (await AudioEncoder.isConfigSupported({ codec: 'mp4a.40.2', sampleRate: 48000, numberOfChannels: 1 })).supported; } catch (err) { out.err2 = err.message; }
      }
      out.ua = navigator.userAgent.match(/Chrome\/[\d.]+/)?.[0];
      return out;
    });
    console.log(e.nom.padEnd(24), JSON.stringify(r));
    await b.close();
  } catch (err) { console.log(e.nom.padEnd(24), 'ERREUR', String(err.message).slice(0, 100)); }
}
