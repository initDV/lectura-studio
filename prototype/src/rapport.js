// rapport.js — assemble le rapport de mesure et l'écrit en texte lisible + JSON.
// Le rapport est le seul livrable qui permet de juger objectivement le go / no-go.

export function nouvelEtat() {
  return {
    version: '1.0',
    date: new Date().toISOString(),
    plateforme: detecterPlateforme(),
    criteres: {},
    mesures: {},
    erreurs: [],
  };
}

export function detecterPlateforme() {
  const ua = navigator.userAgent;
  const android = /Android/i.test(ua);
  const versionAndroid = (ua.match(/Android\s([\d.]+)/) || [])[1] || null;
  const webview = /wv\)/.test(ua) || /Version\/[\d.]+.*Chrome/.test(ua);
  return {
    type: android ? 'android' : 'ordinateur',
    android, versionAndroid, webview,
    ua,
    habitue: { cœurs: navigator.hardwareConcurrency || null, memoireGo: navigator.deviceMemory || null },
    ecran: { largeur: screen.width, hauteur: screen.height, pixelRatio: devicePixelRatio },
    webcodecs: typeof VideoEncoder !== 'undefined',
    modeHorsLigne: navigator.onLine === false,
    langue: navigator.language,
  };
}

/** Compare les valeurs mesurées aux seuils approuvés (PHASE-1-CRITERES.md). */
export function evaluerCriteres({ capacites, exportRapport, verif, fluidite, voixMs, ouverture, repliTaille = null }) {
  const c = {};
  const seuils = {
    exportMaxMs: 45000,        // C6 — Linux : 45 s (modifié le 4 décembre)
    exportConfortMs: 30000,
    exportMaxMsAndroid: 45000, // C7
    exportConfortMsAndroid: 30000,
    ipsMin: 28,                // C8
    partLonguesMax: 5,
    voixMaxMsLinux: 3000,      // C9
    voixMaxMsAndroid: 6000,
  };
  const android = ouverture?.android;
  c.capacites = { ok: !!(capacites?.h264 && capacites?.aac), codecVideo: capacites?.codecVideo || null,
    voixOk: capacites?.voixTestee !== false, voixErreur: capacites?.voixErreur || null,
    essais: capacites?.detail?.videoEssais || null,
    detail: `${capacites?.h264 ? 'H.264' : 'PAS de H.264'} / ${capacites?.aac ? 'AAC' : 'PAS d’AAC'}` };

  // Si la taille a dû être réduite, C2 ne peut pas être « vert » au sens du critère
  // 1080 x 1920 : on le dit explicitement plutôt que de le laisser passer.
  if (repliTaille) {
    c.repli = { largeur: repliTaille.largeur, hauteur: repliTaille.hauteur, codec: repliTaille.codec };
  }
  if (verif) {
    c.C1_format = { ok: verif.ok, problemes: verif.problemes, detail: verif.details };
    c.C2_duree = { ok: !verif.problemes.some((p) => /Durée|images/.test(p)), images: verif.details.images, dureeS: verif.details.dureeS };
    c.C3_sync = { ok: !verif.problemes.some((p) => /Écart/.test(p)), ecartMs: verif.details.ecartAudioVideoMs };
  } else {
    c.C1_format = { ok: false, problemes: ['Aucune vidéo exportée.'] };
  }
  const limite = android ? seuils.exportMaxMsAndroid : seuils.exportMaxMs;
  const confort = android ? seuils.exportConfortMsAndroid : seuils.exportConfortMs;
  const temps = exportRapport?.tempsEncodageMs;
  c.C6_export = { ok: temps != null && temps <= limite, ms: temps, limite, confort, confortOk: temps != null && temps <= confort };
  c.C8_fluidite = { ok: !!fluidite && fluidite.ips >= seuils.ipsMin && fluidite.partLongues <= seuils.partLonguesMax, ...fluidite };
  const limiteVoix = android ? seuils.voixMaxMsAndroid : seuils.voixMaxMsLinux;
  c.C9_voix = { ok: voixMs != null && voixMs <= limiteVoix, ms: voixMs, limite: limiteVoix };
  return c;
}

export function texteRapport(r) {
  const L = [];
  const L1 = (s = '') => L.push(s);
  L1('════════════════════════════════════════════════════');
  L1(' LECTURA STUDIO — RAPPORT DE MESURE DE LA PHASE 1');
  L1(` ${r.date}`);
  L1('════════════════════════════════════════════════════');
  L1('');
  L1('1. APPAREIL');
  L1(`   Type ............ ${r.plateforme.type}${r.plateforme.versionAndroid ? ' (Android ' + r.plateforme.versionAndroid + ')' : ''}`);
  L1(`   WebView ......... ${r.plateforme.webview ? 'oui' : 'non'}`);
  L1(`   Cœurs / mémoire . ${r.plateforme.habitue.cœurs ?? '?'} / ${r.plateforme.habitue.memoireGo ?? '?'} Go`);
  L1(`   Écran ........... ${r.plateforme.ecran.largeur}×${r.plateforme.ecran.hauteur} @${r.plateforme.ecran.pixelRatio}`);
  L1(`   Hors ligne ...... ${r.plateforme.modeHorsLigne ? 'oui' : 'NON — il faudra refaire le test en mode avion'}`);
  L1(`   Navigateur ...... ${r.plateforme.ua}`);
  L1('');
  L1('2. CAPACITÉS');
  L1(`   WebCodecs ....... ${r.plateforme.webcodecs ? 'présent' : 'ABSENT'}`);
  L1(`   Encodeurs ....... ${r.criteres.capacites?.detail || '?'}`);
  L1('   (raison du délai le plus long de l’appareil : voir mesures)');
  L1('');
  L1('3. RÉSULTAT PAR CRITÈRE');
  const ligne = (nom, ok, txt) => L1(`   ${ok ? '[ OK ]' : '[ ÉCHEC ]'} ${nom.padEnd(16)} ${txt}`);
  const c = r.criteres;
  if (c.C1_format) ligne('C1 format', c.C1_format.ok, c.C1_format.ok ? 'MP4 H.264 + AAC, moov avant mdat' : c.C1_format.problemes.join(' · '));
  if (c.C2_duree) ligne('C2 durée', c.C2_duree.ok, `${c.C2_duree.images} images, ${c.C2_duree.dureeS} s`);
  if (c.C3_sync) ligne('C3 sync', c.C3_sync.ok, `écart son/image ${c.C3_sync.ecartMs} ms (max 100)`);
  if (c.C6_export) ligne('C6 export', c.C6_export.ok, `${(c.C6_export.ms / 1000).toFixed(2)} s (limite ${c.C6_export.limite / 1000} s, confort ${c.C6_export.confort / 1000} s${c.C6_export.confortOk ? ' — atteint' : ' — NON atteint'})`);
  if (c.C8_fluidite) ligne('C8 fluidité', c.C8_fluidite.ok, `${c.C8_fluidite.ips} i/s, ${c.C8_fluidite.partLongues} % d’images > 40 ms (médiane ${c.C8_fluidite.ecartMedianMs} ms, p95 ${c.C8_fluidite.p95} ms)`);
  if (c.C9_voix) ligne('C9 voix', c.C9_voix.ok, `${c.C9_voix.ms} ms pour 15 s de parole (limite ${c.C9_voix.limite} ms)`);
  L1('   C4 lecture / C5 TikTok / C10 à l’œil : à remplir par toi (voir le message).');
  L1('');
  L1('4. MESURES DÉTAILLÉES');
  for (const [k, v] of Object.entries(r.mesures)) L1(`   ${k.padEnd(28)} ${typeof v === 'object' ? JSON.stringify(v) : v}`);
  L1('');
  if (r.erreurs?.length) { L1('5. ERREURS'); for (const e of r.erreurs) L1('   ' + e); L1(''); }
  L1('— Fin du rapport. Envoie ce fichier tel quel.');
  return L.join('\n');
}

export function telecharger(nom, contenu, type = 'text/plain') {
  const blob = contenu instanceof Blob ? contenu : new Blob([contenu], { type });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url; a.download = nom;
  document.body.appendChild(a); a.click(); a.remove();
  setTimeout(() => URL.revokeObjectURL(url), 5000);
}
