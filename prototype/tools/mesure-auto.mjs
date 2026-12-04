// mesure-auto.mjs — lance l'application dans un vrai Chromium sans écran, clique sur les boutons
// et récupère les rapports. C'est la mesure « laboratoire » : elle donne les premiers chiffres
// avant que tu ne fasses la mesure sur ton HP ProBook et ton téléphone.
//
// Ce que ce script ne peut PAS dire : si la vidéo s'ouvre sur TON téléphone, si TikTok l'accepte,
// et la fluidité perçue. Ces trois points restent à toi (critères C4, C5, C10).
import { chromium } from 'playwright';
import { spawn } from 'node:child_process';
import { mkdirSync, writeFileSync, copyFileSync, existsSync } from 'node:fs';
import { join, dirname } from 'node:path';
import { fileURLToPath } from 'node:url';

const ici = dirname(fileURLToPath(import.meta.url));
const racine = join(ici, '..');
const sortie = join(racine, 'rapports');
mkdirSync(sortie, { recursive: true });

const PORT = 4173;

function demarrerServeur() {
  return new Promise((ok, ko) => {
    const p = spawn('npx', ['vite', 'preview', '--port', String(PORT), '--host', '127.0.0.1'], { cwd: racine, stdio: 'pipe' });
    p.stdout.on('data', (d) => { if (String(d).includes(String(PORT))) ok(p); });
    p.stderr.on('data', (d) => process.stderr.write(d));
    p.on('error', ko);
    setTimeout(() => ok(p), 15000);
  });
}

const serveur = await demarrerServeur();
const navigateur = await chromium.launch({
  args: ['--no-sandbox', '--enable-features=SharedArrayBuffer', '--disable-gpu', '--js-flags=--max-old-space-size=4096'],
});
const contexte = await navigateur.newContext({ acceptDownloads: true, viewport: { width: 1000, height: 1100 } });
const page = await contexte.newPage();

const messages = [];
page.on('console', (m) => messages.push(`[${m.type()}] ${m.text()}`));
page.on('pageerror', (e) => messages.push(`[pageerror] ${e.message}`));

const telechargements = {};
page.on('download', async (d) => {
  const nom = d.suggestedFilename();
  const chemin = join(sortie, nom);
  try { await d.saveAs(chemin); telechargements[nom] = chemin; } catch (e) { messages.push('[download] ' + e.message); }
});

const rapport = { date: new Date().toISOString(), environnement: {}, etapes: {}, telechargements: {}, messages: [] };

try {
  await page.goto(`http://127.0.0.1:${PORT}/`, { waitUntil: 'load', timeout: 60000 });
  rapport.environnement = await page.evaluate(() => ({
    ua: navigator.userAgent,
    coeurs: navigator.hardwareConcurrency,
    webcodecs: typeof VideoEncoder !== 'undefined',
  }));

  // 1 — diagnostic
  const capacitesPage = await page.evaluate(async () => {
    const out = { video: typeof VideoEncoder !== 'undefined', audio: typeof AudioEncoder !== 'undefined' };
    if (out.video) {
      out.h264 = (await VideoEncoder.isConfigSupported({ codec: 'avc1.42E01F', width: 1080, height: 1920, bitrate: 8e6, framerate: 30 })).supported;
    }
    if (out.audio) out.aac = (await AudioEncoder.isConfigSupported({ codec: 'mp4a.40.2', sampleRate: 48000, numberOfChannels: 1, bitrate: 128000 })).supported;
    return out;
  });
  rapport.etapes.capacites = capacitesPage;
  if (!capacitesPage.video) {
    rapport.etape = 'arrete';
    rapport.raison = 'WebCodecs absent dans ce mode de lancement : aucune mesure possible.';
    throw new Error(rapport.raison);
  }

  // 2 — mesure complète
  const t0 = Date.now();
  await page.click('#btn-mesure');
  await page.waitForFunction(() => document.querySelector('#etape')?.textContent?.includes('terminée') || document.querySelector('#etape')?.textContent?.includes('erreur'), { timeout: 240000 }).catch(() => { throw new Error('La mesure n’a pas fini en 4 minutes — voir la capture.'); });
  rapport.etapes.dureeMesureS = Math.round((Date.now() - t0) / 1000);
  rapport.etapes.journal = await page.$eval('#journal', (e) => e.innerText.split('\n').filter(Boolean).slice(0, 25));
  rapport.etapes.bilan = await page.$eval('#bilan', (e) => e.innerText);
  await page.screenshot({ path: join(sortie, 'ecran-mesure.png'), fullPage: false });

  await page.waitForTimeout(3000);
  rapport.telechargements = telechargements;
  rapport.messages = messages.slice(-40);

  if (existsSync(join(sortie, 'rapport-mesure.json'))) {
    const fs = await import('node:fs');
    rapport.mesure = JSON.parse(fs.readFileSync(join(sortie, 'rapport-mesure.json'), 'utf8'));
  }
} catch (e) {
  rapport.erreur = e.message;
  rapport.messages = messages.slice(-40);
  try { await page.screenshot({ path: join(sortie, 'ecran-erreur.png') }); } catch {}
} finally {
  writeFileSync(join(sortie, 'mesure-auto.json'), JSON.stringify(rapport, null, 2));
  console.log(JSON.stringify(rapport, null, 2).slice(0, 4000));
  await navigateur.close();
  serveur.kill('SIGTERM');
}
