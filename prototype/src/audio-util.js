// audio-util.js — opérations simples sur le son, sans dépendance.
// Séparé de l'export pour être testable sans navigateur.

/** Rééchantillonne un signal mono par interpolation linéaire. Suffisant pour la voix. */
export function reechantillonner(src, srSrc, srDst) {
  if (srSrc === srDst) return src;
  const n = Math.round((src.length * srDst) / srSrc);
  const out = new Float32Array(n);
  const r = srSrc / srDst;
  for (let i = 0; i < n; i++) {
    const x = i * r, i0 = Math.floor(x), i1 = Math.min(i0 + 1, src.length - 1), f = x - i0;
    out[i] = src[i0] * (1 - f) + src[i1] * f;
  }
  return out;
}
