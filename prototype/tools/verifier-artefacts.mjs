// verifier-artefacts.mjs — à lancer APRÈS extraction de l'archive téléchargée.
// Il dit exactement ce qui est présent, ce qui manque, et donne les commandes à copier.
// Aucune dépendance : fonctionne sur n'importe quel Linux.
import { readdirSync, statSync, existsSync } from 'node:fs';
import { join, extname } from 'node:path';
import { fileURLToPath } from 'node:url';
import { dirname } from 'node:path';

const racine = dirname(fileURLToPath(import.meta.url));
const dossier = process.argv[2] || process.cwd();

function parcourir(d, prof = 0, acc = []) {
  let entrees = [];
  try { entrees = readdirSync(d, { withFileTypes: true }); } catch { return acc; }
  for (const e of entrees) {
    if (e.name === 'node_modules' || e.name === '.git') continue;
    const p = join(d, e.name);
    if (e.isDirectory()) { acc.push({ p, type: 'dossier', prof }); parcourir(p, prof + 1, acc); }
    else acc.push({ p, type: 'fichier', prof, taille: statSync(p).size });
  }
  return acc;
}

const elements = parcourir(dossier);
const deb = elements.filter((x) => x.type === 'fichier' && x.p.endsWith('.deb'));
const appimage = elements.filter((x) => x.type === 'fichier' && x.p.endsWith('.AppImage'));
const apk = elements.filter((x) => x.type === 'fichier' && x.p.endsWith('.apk'));
const archives = elements.filter((x) => x.type === 'fichier' && /\.(zip|tar\.gz|tgz)$/i.test(x.p));

console.log('Dossier inspecté :', dossier);
console.log('Éléments trouvés :', elements.length);
console.log('');
if (deb.length) {
  console.log('✓ Paquet Debian :');
  for (const d of deb) console.log('   ', d.p, `(${(d.taille / 1048576).toFixed(1)} Mo)`);
  console.log('   Commande :');
  for (const d of deb) console.log(`     sudo apt install "${d.p}"`);
}
if (appimage.length) {
  console.log('✓ AppImage :');
  for (const a of appimage) console.log('   ', a.p, `(${(a.taille / 1048576).toFixed(1)} Mo)`);
  console.log('   Commandes :');
  for (const a of appimage) console.log(`     chmod +x "${a.p}" && "${a.p}"`);
}
if (apk.length) console.log('✓ APK :', apk.map((a) => a.p).join(', '));
if (!deb.length && !appimage.length && !apk.length) {
  console.log('✗ Aucun .deb, .AppImage ni .apk dans ce dossier.');
  if (archives.length) {
    console.log('  Des archives sont présentes, il faut les extraire :');
    for (const a of archives) console.log(`     unzip "${a.p}"`);
  } else {
    console.log('  Le téléchargement n’a probablement pas été enregistré (voir le message :');
    console.log('  GitHub propose une archive « .zip » qui peut être confondue avec la page).');
  }
}
console.log('');
console.log('Arborescence (2 niveaux) :');
for (const e of elements) {
  if (e.prof > 1) continue;
  console.log('  ' + '  '.repeat(e.prof) + (e.type === 'dossier' ? '📁 ' : '📄 ') + e.p.split('/').pop() + (e.taille ? `  ${(e.taille / 1048576).toFixed(1)} Mo` : ''));
}
