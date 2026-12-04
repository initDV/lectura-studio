import { chromium } from 'playwright';
const essais = [
  { nom: 'headless (défaut)', args: ['--no-sandbox'] },
  { nom: 'headless=new', args: ['--no-sandbox'], channel: undefined, extra: ['--headless=new'] },
  { nom: 'headful + xvfb', args: ['--no-sandbox'], headless: false },
  { nom: 'headless + GPU simulé', args: ['--no-sandbox', '--use-gl=swiftshader', '--enable-features=Vulkan'] },
];
for (const e of essais) {
  try {
    const b = await chromium.launch({ headless: e.headless !== false, args: e.args });
    const p = await b.newPage();
    const r = await p.evaluate(async () => {
      const out = { ua: navigator.userAgent.slice(0, 60), videoEncoder: typeof VideoEncoder !== 'undefined', audioEncoder: typeof AudioEncoder !== 'undefined' };
      if (out.videoEncoder) {
        try { out.h264 = (await VideoEncoder.isConfigSupported({ codec: 'avc1.42E01F', width: 1280, height: 720, bitrate: 4e6, framerate: 30 })).supported; } catch (err) { out.err = err.message; }
      }
      return out;
    });
    console.log(e.nom, JSON.stringify(r));
    await b.close();
  } catch (err) { console.log(e.nom, 'ERREUR', err.message.slice(0, 120)); }
}
