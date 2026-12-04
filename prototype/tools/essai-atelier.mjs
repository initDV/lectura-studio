import { readFileSync } from 'node:fs';
const html = readFileSync('dist-atelier/atelier.html', 'utf8');
const code = /<script type="module">([\s\S]*?)<\/script>/.exec(html)[1];
const ids = [...html.matchAll(/id="([a-zA-Z0-9_-]+)"/g)].map((m) => m[1]);

const ctx = () => new Proxy({
  measureText: (t) => ({ width: String(t).length * 20 }),
  createLinearGradient: () => ({ addColorStop() {} }),
  createRadialGradient: () => ({ addColorStop() {} }),
}, { get: (o, k) => (k in o ? o[k] : () => {}), set: (o, k, v) => { o[k] = v; return true; } });

class Elem {
  constructor(t) { this.tagName = (t || 'div').toUpperCase(); this.id = ''; this.className = '';
    this.children = []; this.style = {}; this._texte = ''; this._html = ''; this.value = '';
    this.checked = false; this.disabled = false; this.maxLength = 0; this.title = ''; this.type = '';
    this.listeners = {}; this.classList = cl(); }
  set textContent(v) { this._texte = String(v); this.children = []; }
  get textContent() { return this._texte; }
  set innerHTML(v) { this._html = String(v); this.children = []; }
  get innerHTML() { return this._html; }
  append(...n) { n.forEach((x) => this.children.push(x)); }
  appendChild(n) { this.children.push(n); return n; }
  remove() {}
  setAttribute(k, v) { this[k] = v; if (k === 'id') this.id = v; }
  getAttribute(k) { return this[k] ?? null; }
  addEventListener() {}
  focus() {}
  getBoundingClientRect() { return { width: 720, height: 900, top: 0, left: 0 }; }
  getContext() { return ctx(); }
  get parentElement() { return new Elem('div'); }
  get clientWidth() { return 800; }
}
function cl() { const s = new Set(); return { add: (...c) => c.forEach((x) => s.add(x)), remove: () => {}, contains: (c) => s.has(c), _set: s }; }

const reg = new Map(ids.map((id) => [id, Object.assign(new Elem(id === 'apercu' ? 'canvas' : 'div'), { id })]));
let images = 0;

globalThis.MutationObserver = class { observe() {} };
globalThis.document = {
  createElement: (b) => new Elem(b), createElementNS: (n, b) => new Elem(b),
  querySelector: (s) => reg.get(s.replace('#', '')) || null,
  querySelectorAll: () => [], addEventListener() {}, head: new Elem('head'), readyState: 'complete',
};
globalThis.window = { addEventListener() {}, devicePixelRatio: 1 };
globalThis.requestAnimationFrame = () => 0;
globalThis.cancelAnimationFrame = () => {};
globalThis.confirm = () => true; globalThis.alert = () => {}; globalThis.prompt = () => null;
globalThis.localStorage = { _d: new Map(), getItem(k) { return this._d.get(k) ?? null; }, setItem(k, v) { this._d.set(k, v); }, removeItem(k) { this._d.delete(k); } };
globalThis.URL.createObjectURL = () => 'blob:x'; globalThis.URL.revokeObjectURL = () => {};
globalThis.Image = class { constructor() { this.naturalWidth = 240; this.naturalHeight = 600; }
  set src(v) { images++; setTimeout(() => this.onload?.(), 0); } get src() { return ''; } };

try {
  await import(`data:text/javascript;base64,${Buffer.from(code).toString('base64')}`);
} catch (e) {
  console.log('ECHEC AU CHARGEMENT :', e.message);
  process.exit(1);
}
await new Promise((r) => setTimeout(r, 1200));  // l'enregistrement attend 500 ms de calme


// --- Interaction réelle : on écrit une phrase, on choisit une expression, on ajoute une scène.
const champ = reg.get('champ-texte');
champ.value = 'Bonjour, je m’appelle Lectura.';
champ.oninput?.();
await new Promise((r) => setTimeout(r, 50));
const pastille = reg.get('expressions').children[1];
pastille.onclick?.();
await new Promise((r) => setTimeout(r, 50));
const bloqueeAvantScene = reg.get('btn-exporter').disabled;

// Une scène neuve est vide : l'export DOIT être bloqué, et le dire.
reg.get('btn-nouvelle-scene').onclick?.();
await new Promise((r) => setTimeout(r, 700));
const bloqueeApresScene = reg.get('btn-exporter').disabled;
const messageApresScene = reg.get('problemes')._texte;

// On remplit la seconde scène : l'export doit alors se débloquer.
const champ2 = reg.get('champ-texte');
const scenarioAvant = JSON.parse(globalThis.localStorage.getItem('lectura-studio:scenario'));
// sélectionner la réplique de la scène 2 en cliquant sur son bloc de ligne de temps
reg.get('pistes').children[1].children[0].onclick?.();
await new Promise((r) => setTimeout(r, 50));
champ2.value = 'Et maintenant, la deuxième scène.';
champ2.oninput?.();
await new Promise((r) => setTimeout(r, 700));
const debloqueeApresRemplissage = reg.get('btn-exporter').disabled;
void scenarioAvant;
const enreg = JSON.parse(globalThis.localStorage.getItem('lectura-studio:scenario') || 'null');
console.log('après interaction :');
console.log('  texte enregistré :', JSON.stringify(enreg?.scenes?.[0]?.repliques?.[0]?.texte));
console.log('  expression enregistrée :', enreg?.scenes?.[0]?.repliques?.[0]?.expression);
console.log('  nombre de scènes :', enreg?.scenes?.length);
console.log('  titre par défaut :', enreg?.titre);
console.log('  bouton exporter désactivé (texte valide) :', reg.get('btn-exporter').disabled);
console.log('  message de problème affiché :', JSON.stringify(reg.get('problemes')._texte));
console.log('  scènes/ répliques :', enreg?.scenes?.map((x) => x.repliques.map((r) => `${r.texte.length} car, ${r.duree}s`)));

// --- Contenu de la scène : les trois types doivent s'enregistrer et se dessiner.
const selType = reg.get('select-type-contenu');
if (!selType) { console.log('ECHEC : pas de réglage « type de contenu »'); process.exit(1); }
console.log('types de contenu proposés :', selType.children.map((c) => c.value).join(', '));

// 1. Un titre
selType.value = 'titre';
selType.onchange?.();
await new Promise((r) => setTimeout(r, 60));
const champTitre = reg.get('champ-titre');
champTitre.value = 'La photosynthèse';
champTitre.oninput?.();
await new Promise((r) => setTimeout(r, 60));

// 2. Des points
selType.value = 'points';
selType.onchange?.();
await new Promise((r) => setTimeout(r, 60));
const champPoints = reg.get('champ-points');
champPoints.value = 'La lumière est captée par la chlorophylle\nL’eau est transformée en oxygène\nLe sucre nourrit la plante';
champPoints.oninput?.();
await new Promise((r) => setTimeout(r, 60));
const compteurPoints = reg.get('compteur-points')._texte;

// 3. Un hologramme
selType.value = 'hologramme';
selType.onchange?.();
await new Promise((r) => setTimeout(r, 60));
const selForme = reg.get('select-forme');
const formesProposees = selForme.children.map((c) => c.value);
selForme.value = 'barres';
selForme.onchange?.();
await new Promise((r) => setTimeout(r, 60));
reg.get('champ-legende').value = 'Énergie produite';
reg.get('champ-legende').oninput?.();
await new Promise((r) => setTimeout(r, 60));

// 4. La disposition
const selDisp = reg.get('select-disposition');
if (!selDisp) { console.log('ECHEC : pas de réglage de disposition'); process.exit(1); }
const dispositionsProposees = selDisp.children.map((c) => c.value);

await new Promise((r) => setTimeout(r, 700));  // laisse l'enregistrement se faire
const enreg2 = JSON.parse(globalThis.localStorage.getItem('lectura-studio:scenario') || 'null');
// À ce stade la scène active est la 2 (on a cliqué dessus pour la remplir) : le contenu
// s'applique donc à elle. On lit celle qui a réellement reçu un contenu.
const scenesEnreg = enreg2?.scenes || [];
const iSceneContenu = scenesEnreg.findIndex((x) => x.contenu && x.contenu.type !== 'titre') !== -1
  ? scenesEnreg.findIndex((x) => x.contenu && x.contenu.type !== 'titre')
  : scenesEnreg.findIndex((x) => x.contenu && x.contenu.texte);
const sceneContenu = scenesEnreg[iSceneContenu] || {};
const contenuEnreg = sceneContenu.contenu;

const pb = [];
if (!enreg) pb.push('rien enregistré');
if (enreg?.scenes?.[0]?.repliques?.[0]?.texte !== 'Bonjour, je m’appelle Lectura.') pb.push('le texte saisi n’est pas enregistré');
if (enreg?.scenes?.[0]?.repliques?.[0]?.expression !== 'content') pb.push('l’expression choisie n’est pas enregistrée');
if (enreg?.scenes?.length !== 2) pb.push('la nouvelle scène n’est pas enregistrée');
if (bloqueeAvantScene) pb.push('exporter est bloqué alors que le texte est valide');
if (!bloqueeApresScene) pb.push('exporter n’est pas bloqué alors qu’une scène est vide');
if (!/texte vide/.test(messageApresScene || '')) pb.push('le message ne dit pas pourquoi l’export est bloqué');
if (debloqueeApresRemplissage) pb.push('exporter reste bloqué après avoir rempli les deux scènes');
// --- Contrôles du contenu et de la mise en scène
if (!/3 \/ 3 points/.test(compteurPoints || '')) pb.push(`le compteur de points est faux : ${JSON.stringify(compteurPoints)}`);
if (formesProposees.length !== 6) pb.push(`six formes attendues, ${formesProposees.length} proposées`);
if (dispositionsProposees.length !== 3) pb.push(`trois dispositions attendues, ${dispositionsProposees.length} proposées`);
if (contenuEnreg?.type !== 'hologramme') pb.push(`le contenu enregistré n’est pas un hologramme : ${JSON.stringify(contenuEnreg)}`);
if (contenuEnreg?.forme !== 'barres') pb.push(`la forme choisie n’est pas enregistrée : ${JSON.stringify(contenuEnreg?.forme)}`);
if (contenuEnreg?.legende !== 'Énergie produite') pb.push('la légende n’est pas enregistrée');
if (sceneContenu.disposition !== 'gauche') pb.push(`la disposition par défaut n’est pas « gauche » : ${JSON.stringify(sceneContenu.disposition)}`);
for (const [id, quoi] of [['liste-scenario', 'scénario'], ['etat-systeme', 'état système'], ['expressions', 'pastilles'], ['pistes', 'ligne de temps']]) {
  if (!reg.get(id).children.length) pb.push(`${quoi} vide`);
}
console.log('image chargée :', images > 0 ? 'oui' : 'NON');
console.log('lignes scénario :', reg.get('liste-scenario').children.length);
console.log('état système :', reg.get('etat-systeme').children.length);
console.log('pastilles :', reg.get('expressions').children.map((c) => c._texte).join(' | '));
console.log('pistes :', reg.get('pistes').children.length);
console.log('heure :', reg.get('heure')._texte, '| format :', reg.get('info-format')._texte);
console.log('contenu enregistré :', JSON.stringify(contenuEnreg));
console.log('disposition enregistrée :', sceneContenu.disposition, '(scène', iSceneContenu + 1 + ')');
console.log('autres scènes — contenu :', scenesEnreg.map((x, i) => `${i + 1}:${x.contenu?.type}`).join(', '));
console.log('dispositions proposées :', dispositionsProposees.join(', '));
console.log('formes proposées :', formesProposees.join(', '));
console.log(pb.length ? 'PROBLEMES : ' + pb.join(', ') : 'OK — l’atelier se construit.');
process.exit(pb.length ? 1 : 0);
