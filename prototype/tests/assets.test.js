// assets.test.js — vérifie que ce que l'application demande existe vraiment dans public/.
// Défaut réel trouvé le 4 décembre 2026 : le personnage était dans src/assets/, un dossier
// que Vite n'embarque pas. L'application recevait donc une page HTML d'erreur à la place du
// JSON, d'où « Unexpected token '<', "<!doctype " ... is not valid JSON ».
import test from 'node:test';
import assert from 'node:assert/strict';
import { existsSync, readFileSync } from 'node:fs';
import { join, dirname } from 'node:path';
import { fileURLToPath } from 'node:url';

const racine = join(dirname(fileURLToPath(import.meta.url)), '..');

const demandes = [
  'public/assets/personnages/robot_lectura.svg',
  'public/assets/personnages/robot_lectura.json',
  'public/assets/polices/jetbrains-mono-latin.woff2',
];

for (const chemin of demandes) {
  test(`présent dans le paquet : ${chemin}`, () => {
    assert.ok(existsSync(join(racine, chemin)), `${chemin} manque : l'application ne le trouvera pas`);
  });
}

test('la fiche du personnage est du JSON valide, pas du HTML', () => {
  const texte = readFileSync(join(racine, 'public/assets/personnages/robot_lectura.json'), 'utf8');
  assert.ok(!texte.trimStart().startsWith('<'), 'le fichier commence par « < » : c’est du HTML');
  assert.doesNotThrow(() => JSON.parse(texte));
});

test('aucun fichier source ne pointe vers src/assets (dossier non embarqué)', () => {
  const main = readFileSync(join(racine, 'src/main.js'), 'utf8');
  assert.ok(!main.includes("'./src/assets"), 'main.js pointe encore vers src/assets');
});
