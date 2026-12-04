// metre.js — chronomètre ce qui se passe pendant la lecture et calcule la fluidité.
// Aucune dépendance. Utilisé par scene.js et par le rapport.

export class CompteurImages {
  constructor() { this.images = []; this.debut = 0; this.actif = false; }
  demarrer(t = performance.now()) { this.images = []; this.debut = t; this.actif = true; }
  arreter() { this.actif = false; return this.bilan(); }
  /** À appeler à chaque image, avec l'horodatage de la boucle (requestAnimationFrame). */
  image(t = performance.now()) {
    if (!this.actif) return;
    if (!this.images.length) { this.debut = t; this.images.push(t); return; }
    const ecart = t - this.images[this.images.length - 1];
    // On ignore les trous de plus de 250 ms (onglet en arrière-plan, fenêtre masquée) : ce n'est pas la scène.
    if (ecart > 250) return;
    this.images.push(t);
  }
  bilan() {
    const n = this.images.length;
    if (n < 2) return { images: n, ips: 0, imagesLongues: 0, partLongues: 0, p95: null, dureeS: 0 };
    const ecarts = [];
    for (let i = 1; i < n; i++) ecarts.push(this.images[i] - this.images[i - 1]);
    const duree = (this.images[n - 1] - this.images[0]) / 1000;
    ecarts.sort((a, b) => a - b);
    const p95 = ecarts[Math.min(ecarts.length - 1, Math.floor(ecarts.length * 0.95))];
    const longues = ecarts.filter((e) => e > 40).length;
    return {
      images: n,
      dureeS: +duree.toFixed(2),
      ips: +(duree > 0 ? (n - 1) / duree : 0).toFixed(1),
      imagesLongues: longues,
      partLongues: +((longues / ecarts.length) * 100).toFixed(1),
      ecartMedianMs: +ecarts[Math.floor(ecarts.length / 2)].toFixed(1),
      p95: +p95.toFixed(1),
      ecartMaxMs: +ecarts[ecarts.length - 1].toFixed(1),
    };
  }
}

/** Chronomètre simple. */
export class Chrono {
  constructor() { this.t = []; }
  debut(nom) { this.t.push({ nom, debut: performance.now() }); }
  fin(nom) {
    const e = this.t.find((x) => x.nom === nom);
    if (!e) return null;
    return Math.round(performance.now() - e.debut);
  }
  mesurer(nom, fn) {
    const t0 = performance.now();
    const r = fn();
    return { resultat: r, ms: Math.round(performance.now() - t0) };
  }
  async mesurerAsync(nom, fn) {
    const t0 = performance.now();
    const r = await fn();
    return { resultat: r, ms: Math.round(performance.now() - t0) };
  }
}

export const maintenant = () => performance.now();
