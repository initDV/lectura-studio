// synthese.js — la voix locale, hors ligne.
// Chaîne : texte français → phonèmes (G2P maison, MIT, copié de l'ancien Lectura)
//          → Piper « siwis » (VITS, modèle MIT, corpus CC BY 4.0) exécuté par onnxruntime-web (MIT).
//
// Pourquoi pas sherpa-onnx : en décembre 2026, les paquets WebAssembly de sherpa-onnx existent,
// mais aucun n'embarque de voix française (seulement anglais, allemand, chinois). Voir ETAT.md.
// Pourquoi pas espeak-ng : GPL-3.0, exclu par la règle de licences permissives (D4).
//
// Les poids du modèle (~63 Mo) ne sont PAS dans le dépôt Git : ils sont téléchargés à la
// compilation par tools/preparer-modele.mjs, servi depuis notre propre origine (pas de CORS).

const MODELE = './modele/siwis.onnx';
const CONFIG = './modele/siwis.onnx.json';
const ORT = './modele/ort/';

let moteur = null;
let erreurChargement = null;

/** Charge onnxruntime-web et la session du modèle, une seule fois. */
export async function chargerMoteur(onEtat = () => {}) {
  if (erreurChargement) throw erreurChargement;
  if (moteur) return moteur;
  moteur = (async () => {
    onEtat('chargement du moteur de voix…');
    let ort;
    try { ort = await import(/* @vite-ignore */ new URL('./modele/ort/ort.min.mjs', import.meta.url).href); }
    catch { ort = await import('onnxruntime-web'); }
    ort.env.wasm.wasmPaths = ORT;
    ort.env.wasm.numThreads = 1;   // pas de SharedArrayBuffer (pas d'en-têtes COOP/COEP sur GitHub Pages ni en WebView)
    onEtat('chargement du modèle français (63 Mo la première fois)…');
    const [modele, cfg] = await Promise.all([
      fetch(MODELE).then((r) => { if (!r.ok) throw new Error(`modèle introuvable (${r.status})`); return r.arrayBuffer(); }),
      fetch(CONFIG).then((r) => { if (!r.ok) throw new Error(`configuration du modèle introuvable (${r.status})`); return r.json(); }),
    ]);
    const session = await ort.InferenceSession.create(new Uint8Array(modele), { executionProviders: ['wasm'], graphOptimizationLevel: 'all' });
    return { ort, session, cfg, sampleRate: cfg.audio?.sample_rate || 22050 };
  })();
  try { return await moteur; }
  catch (e) {
    erreurChargement = new Error('Voix indisponible : ' + (e.message || e) + ' — le modèle est-il dans public/modele/ ?');
    throw erreurChargement;
  }
}

/**
 * Synthétise un texte français, hors ligne.
 * @returns {Promise<{samples:Float32Array, sampleRate:number, ms:number, phonemes:string}>}
 */
export async function parler(texte, { vitesse = 1, onEtat = () => {} } = {}) {
  const { phonemiser, phonemesEnIds } = await import('./g2p_fr.js');
  const t0 = performance.now();
  const phonemes = phonemiser(texte, true);
  if (!phonemes) throw new Error('Texte vide après conversion en phonèmes.');
  const { ort, session, cfg, sampleRate } = await chargerMoteur(onEtat);
  onEtat('synthèse…');

  const ids = phonemesEnIds(phonemes, cfg.phoneme_id_map);
  if (!ids.length) throw new Error('Aucun phonème reconnu par le modèle.');
  const inf = cfg.inference || {};
  const entrees = {
    input: new ort.Tensor('int64', BigInt64Array.from(ids, (x) => BigInt(x)), [1, ids.length]),
    input_lengths: new ort.Tensor('int64', BigInt64Array.from([BigInt(ids.length)]), [1]),
    scales: new ort.Tensor('float32', Float32Array.from([
      inf.noise_scale ?? 0.667,
      (inf.length_scale ?? 1) / Math.max(0.5, vitesse),
      inf.noise_w ?? 0.8,
    ]), [3]),
  };
  if ((cfg.num_speakers || 1) > 1) entrees.sid = new ort.Tensor('int64', BigInt64Array.from([BigInt(cfg.default_speaker_id ?? 0)]), [1]);

  const sortie = await session.run(entrees);
  const cle = sortie.output ? 'output' : Object.keys(sortie)[0];
  const samples = Float32Array.from(sortie[cle].data);

  // Normalisation douce : évite la saturation dans l'AAC et garde un niveau constant.
  let crete = 0;
  for (const x of samples) crete = Math.max(crete, Math.abs(x));
  if (!Number.isFinite(crete) || crete < 1e-6) throw new Error('Le modèle n’a produit aucun son.');
  const gain = Math.min(4, 0.9 / crete);
  if (gain !== 1) for (let i = 0; i < samples.length; i++) samples[i] *= gain;

  return { samples, sampleRate, ms: Math.round(performance.now() - t0), phonemes };
}

/** Écrit un WAV 16 bits mono à partir d'un signal flottant. */
export function versWav(samples, sampleRate) {
  const n = samples.length;
  const buf = new ArrayBuffer(44 + n * 2);
  const v = new DataView(buf);
  const ecrire = (p, s) => { for (let i = 0; i < s.length; i++) v.setUint8(p + i, s.charCodeAt(i)); };
  ecrire(0, 'RIFF'); v.setUint32(4, 36 + n * 2, true); ecrire(8, 'WAVE');
  ecrire(12, 'fmt '); v.setUint32(16, 16, true); v.setUint16(20, 1, true); v.setUint16(22, 1, true);
  v.setUint32(24, sampleRate, true); v.setUint32(28, sampleRate * 2, true); v.setUint16(32, 2, true); v.setUint16(34, 16, true);
  ecrire(36, 'data'); v.setUint32(40, n * 2, true);
  let p = 44;
  for (let i = 0; i < n; i++, p += 2) {
    const x = Math.max(-1, Math.min(1, samples[i]));
    v.setInt16(p, x < 0 ? x * 0x8000 : x * 0x7fff, true);
  }
  return new Blob([buf], { type: 'audio/wav' });
}

/** Ajoute des silences pour atteindre exactement une durée, sans couper la parole. */
export function etirerA(samples, sampleRate, dureeMs) {
  const n = Math.round((dureeMs / 1000) * sampleRate);
  if (samples.length >= n) return samples.slice(0, n);
  const out = new Float32Array(n);
  out.set(samples);
  return out;
}
