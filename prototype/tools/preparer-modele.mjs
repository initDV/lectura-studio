// preparer-modele.mjs — copie les fichiers du moteur de voix dans public/modele/.
// Lancé par la compilation, jamais par toi : les fichiers restent hors du dépôt Git
// (le modèle fait ~63 Mo, au-delà de la limite GitHub de 100 Mo par fichier… et inutile en Git).
//
// Usage : node tools/preparer-modele.mjs
import { mkdir, copyFile, existsSync, statSync } from 'node:fs';
import { createWriteStream } from 'node:fs';
import { pipeline } from 'node:stream/promises';
import { join, dirname } from 'node:path';
import { fileURLToPath } from 'node:url';

const ici = dirname(fileURLToPath(import.meta.url));
const racine = join(ici, '..');
const sortie = join(racine, 'public', 'modele');

// Voix : Piper « siwis » (français), jeu de données CC BY 4.0 (Université d'Édimbourg).
// Moteur : sherpa-onnx (Apache-2.0). Voir THIRD_PARTY-LICENCES.md.
const FICHIERS = [
  { url: 'https://huggingface.co/rhasspy/piper-voices/resolve/main/fr/fr_FR/siwis/medium/fr_FR-siwis-medium.onnx', nom: 'siwis.onnx', moMin: 20 },
  { url: 'https://huggingface.co/rhasspy/piper-voices/resolve/main/fr/fr_FR/siwis/medium/fr_FR-siwis-medium.onnx.json', nom: 'siwis.onnx.json', moMin: 0.001 },
];

async function telecharger(url, dest, moMin, essais = 3) {
  if (existsSync(dest) && statSync(dest).size > moMin * 1024 * 1024 * 0.95) {
    console.log(`  ✓ déjà présent : ${dest}`);
    return;
  }
  for (let i = 1; i <= essais; i++) {
    try {
      console.log(`  ↓ ${url} (tentative ${i}/${essais})`);
      const res = await fetch(url, { redirect: 'follow' });
      if (!res.ok) throw new Error(`HTTP ${res.status}`);
      await pipeline(res.body, createWriteStream(dest + '.part'));
      const { renameSync } = await import('node:fs');
      renameSync(dest + '.part', dest);
      console.log(`  ✓ ${dest} (${(statSync(dest).size / 1048576).toFixed(1)} Mo)`);
      return;
    } catch (e) {
      console.warn(`  ⚠ ${e.message}`);
      if (i === essais) throw new Error(`Téléchargement impossible : ${url}`);
      await new Promise((r) => setTimeout(r, 2000 * i));
    }
  }
}

async function main() {
  await mkdir(sortie, { recursive: true });
  for (const f of FICHIERS) await telecharger(f.url, join(sortie, f.nom), f.moMin);

  // Moteur : le paquet sherpa-onnx fournit déjà les fichiers wasm/js/data.
  const paquet = join(racine, 'node_modules', 'sherpa-onnx');
  const candidats = ['sherpa-onnx-wasm-main-tts.wasm', 'sherpa-onnx-wasm-main-tts.js', 'sherpa-onnx-wasm-main-tts.data'];
  for (const c of candidats) {
    const src = join(paquet, c);
    if (!existsSync(src)) { console.warn(`  ⚠ absent du paquet npm : ${c}`); continue; }
    copyFile(src, join(sortie, c));
    console.log(`  ✓ ${c}`);
  }
  const vendor = join(racine, 'src', 'vendor');
  await mkdir(vendor, { recursive: true });
  const srcJs = join(paquet, 'sherpa-onnx-tts.js');
  if (existsSync(srcJs)) { copyFile(srcJs, join(vendor, 'sherpa-onnx-tts.js')); console.log('  ✓ src/vendor/sherpa-onnx-tts.js'); }
  console.log('Modèle prêt dans public/modele/');
}

main().catch((e) => { console.error('ÉCHEC :', e.message); process.exit(1); });
