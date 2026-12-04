// synthese.js — la voix locale, hors ligne.
// Réutilise le G2P français écrit pour Lectura (MIT) et sa chaîne Piper → ONNX.
// Le moteur est sherpa-onnx en WebAssembly (Apache-2.0) : licence permissive, pas de téléphone à la maison.
//
// Les fichiers du moteur et du modèle ne sont PAS dans le dépôt (GitHub refuse les fichiers > 100 Mo).
// Ils sont copiés dans `public/modele/` par la compilation (voir tools/preparer-modele.mjs).

const CHEMINS = {
  wasm: './modele/sherpa-onnx-wasm-main-tts.wasm',
  js: './modele/sherpa-onnx-wasm-main-tts.js',
  data: './modele/sherpa-onnx-wasm-main-tts.data',
  modele: './modele/siwis.onnx',
  tokens: './modele/siwis.onnx.json',
};

let moteurPret = null;
let erreurChargement = null;

/** Charge le moteur une seule fois. Renvoie le module sherpa-onnx TTS. */
export async function chargerMoteur(onEtat = () => {}) {
  if (erreurChargement) throw erreurChargement;
  if (moteurPret) return moteurPret;
  moteurPret = (async () => {
    onEtat('chargement du moteur de voix…');
    // Chemin construit en variable : le bundler ne doit pas essayer de résoudre ce fichier,
    // qui est copié à la compilation (public/vendor) ou absent en développement.
    const cheminModule = ['./vendor', 'sherpa-onnx-tts.js'].join('/');
    let module;
    try { module = await import(/* @vite-ignore */ new URL(cheminModule, import.meta.url).href); }
    catch (e) { throw new Error('moteur de voix absent (public/vendor/sherpa-onnx-tts.js)'); }
    const sherpa = await module.default({
      locateFile: (f) => {
        if (f.endsWith('.wasm')) return CHEMINS.wasm;
        if (f.endsWith('.data')) return CHEMINS.data;
        return f;
      },
    });
    onEtat('chargement du modèle français…');
    const tts = sherpa.createOfflineTts({
      model: { vits: { model: CHEMINS.modele, tokens: CHEMINS.tokens, noiseScale: 0.667, noiseScaleW: 0.8, lengthScale: 1.0 } },
      ruleFsts: '',
      maxNumSentences: 1,
    });
    return { sherpa, tts };
  })();
  try { return await moteurPret; }
  catch (e) { erreurChargement = new Error('Voix indisponible : ' + (e.message || e) + ' — les fichiers du modèle sont-ils dans public/modele/ ?'); throw erreurChargement; }
}

/**
 * Synthétise un texte français.
 * @returns {Promise<{samples:Float32Array, sampleRate:number, ms:number, phonemes:string}>}
 */
export async function parler(texte, { vitesse = 1, onEtat = () => {} } = {}) {
  const { phonemiser } = await import('./g2p_fr.js');
  const t0 = performance.now();
  const phonemes = phonemiser(texte, true);
  if (!phonemes) throw new Error('Texte vide après conversion en phonèmes.');
  const { tts } = await chargerMoteur(onEtat);
  onEtat('synthèse…');
  const audio = tts.generate(phonemes, 0, 1 / Math.max(0.5, vitesse), () => {});
  const samples = audio.samples instanceof Float32Array ? audio.samples : Float32Array.from(audio.samples);
  const sampleRate = audio.sampleRate || 22050;
  const ms = Math.round(performance.now() - t0);
  return { samples, sampleRate, ms, phonemes };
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
