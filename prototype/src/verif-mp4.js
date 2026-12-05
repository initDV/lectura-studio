// verif-mp4.js — relit le fichier produit et vérifie ce qu'il contient réellement.
// Aucune bibliothèque : on lit la structure MP4 (ISO BMFF) directement, octet par octet.
// C'est le juge de paix du critère C1 : si ce module dit « H.264 + AAC + moov avant mdat », c'est vrai.

const lireUint32 = (v, p) => (v.getUint32 ? v.getUint32(p) : ((v[p] << 24) >>> 0) + (v[p + 1] << 16) + (v[p + 2] << 8) + v[p + 3]);
const lireUint64 = (v, p) => lireUint32(v, p) * 4294967296 + lireUint32(v, p + 4);
const texte = (v, p, n) => String.fromCharCode(...new Uint8Array(v.buffer || v, p, n));

/** Parcourt les « boîtes » MP4 d'un niveau et renvoie leurs en-têtes. */
function boites(v, debut, fin) {
  const liste = [];
  let p = debut;
  while (p + 8 <= fin) {
    let taille = lireUint32(v, p);
    const type = texte(v, p + 4, 4);
    let entete = 8;
    if (taille === 1) { taille = lireUint64(v, p + 8); entete = 16; }
    else if (taille === 0) { taille = fin - p; }
    if (taille < entete) break;
    liste.push({ type, debut: p, corps: p + entete, fin: p + taille });
    p += taille;
  }
  return liste;
}

const enfant = (v, boite, type) => boites(v, boite.corps, boite.fin).find((b) => b.type === type);

/**
 * Analyse un fichier MP4.
 * @param {ArrayBuffer} buffer
 * @returns {{ok:boolean, problemes:string[], details:object}}
 */
export function verifierMp4(buffer) {
  const v = new DataView(buffer);
  const problemes = [];
  const details = { octets: buffer.byteLength };
  if (buffer.byteLength < 32) return { ok: false, problemes: ['Fichier trop petit pour être un MP4.'], details };

  const racine = boites(v, 0, buffer.byteLength);
  details.boites = racine.map((b) => b.type);

  // C1a — signature et conteneur
  if (racine[0]?.type !== 'ftyp') problemes.push('Pas de boîte ftyp : ce n’est pas un MP4.');
  else {
    const marque = texte(v, racine[0].corps, 4);
    details.marque = marque;
    if (!/isom|mp42|avc1|iso[2-6]|M4V|mp41/.test(marque)) problemes.push(`Marque MP4 inhabituelle : ${marque}`);
  }

  // C1b — moov avant mdat : la vidéo se lit sans télécharger tout le fichier (exigence TikTok et lecture immédiate)
  const iMoov = racine.findIndex((b) => b.type === 'moov');
  const iMdat = racine.findIndex((b) => b.type === 'mdat');
  details.moovAvantMdat = iMoov >= 0 && iMdat >= 0 && iMoov < iMdat;
  if (iMoov < 0) problemes.push('Pas de boîte moov : fichier inexploitable.');
  else if (!details.moovAvantMdat) problemes.push('moov placé après mdat : lecture tardive, TikTok refuse souvent.');

  if (iMoov < 0) return { ok: false, problemes, details };
  const moov = racine[iMoov];

  // C1c — pistes vidéo et audio
  const pistes = [];
  for (const b of boites(v, moov.corps, moov.fin)) {
    if (b.type !== 'trak') continue;
    const mdia = enfant(v, b, 'mdia');
    if (!mdia) continue;
    const hdlr = enfant(v, mdia, 'hdlr');
    const mini = enfant(v, mdia, 'minf');
    const stbl = mini && enfant(v, mini, 'stbl');
    const stsd = stbl && enfant(v, stbl, 'stsd');
    const type = hdlr ? texte(v, hdlr.corps + 8, 4) : '?';
    let codec = null, largeur = null, hauteur = null, frequence = null;
    if (stsd) {
      // stsd : version+flags (4) + nombre d'entrées (4), puis la première entrée de format
      const p = stsd.corps + 8;
      codec = texte(v, p + 4, 4);
      // VisualSampleEntry : 24 octets avant le couple largeur/hauteur.
      // AudioSampleEntry : 16 octets (version, revision, vendor), puis 2 canaux + 2 octets + 2+2, puis la fréquence en 16.16.
      if (type === 'vide') {
        largeur = v.getUint16(p + 24);
        hauteur = v.getUint16(p + 26);
      } else if (type === 'soun') {
        details.canaux = v.getUint16(p + 16);
        frequence = v.getUint32(p + 24) / 65536;
      }
    }
    pistes.push({ type, codec, largeur, hauteur, frequence });
  }
  details.pistes = pistes;

  const video = pistes.find((p) => p.type === 'vide');
  const audio = pistes.find((p) => p.type === 'soun');
  if (!video) problemes.push('Aucune piste vidéo.');
  if (!audio) problemes.push('Aucune piste audio.');
  if (video && !/^avc[13]$/.test(video.codec || '')) problemes.push(`Vidéo en ${video.codec} au lieu de H.264 (avc1).`);
  if (audio && !/^mp4a$/.test(audio.codec || '')) problemes.push(`Son en ${audio.codec} au lieu d’AAC (mp4a).`);
  if (video && (video.largeur !== 1080 || video.hauteur !== 1920)) problemes.push(`Dimensions ${video.largeur}×${video.hauteur} au lieu de 1080×1920.`);
  if (audio && audio.frequence && Math.abs(audio.frequence - 48000) > 1) details.remarqueAudio = `fréquence ${audio.frequence} Hz`;

  // C2 — durée et nombre d'images, lues dans les tableaux d'échantillons
  const infos = {};
  for (const b of boites(v, moov.corps, moov.fin)) {
    if (b.type !== 'trak') continue;
    const mdia = enfant(v, b, 'mdia');
    const hdlr = mdia && enfant(v, mdia, 'hdlr');
    const t = hdlr ? texte(v, hdlr.corps + 8, 4) : '';
    const mini = mdia && enfant(v, mdia, 'minf');
    const stbl = mini && enfant(v, mini, 'stbl');
    const stts = stbl && enfant(v, stbl, 'stts');
    if (!stts) continue;
    const n = v.getUint32(stts.corps + 4);
    let images = 0, total = 0;
    for (let k = 0; k < n; k++) {
      const c = v.getUint32(stts.corps + 8 + k * 8);
      const delta = v.getUint32(stts.corps + 12 + k * 8);
      images += c; total += c * delta;
    }
    const mdhd = enfant(v, mdia, 'mdhd');
    const echelle = mdhd ? v.getUint32(mdhd.corps + 12) : 0;
    infos[t] = { echantillons: images, dureeS: echelle ? +(total / echelle).toFixed(3) : null };
  }
  details.pistesDuree = infos;
  const dv = infos.vide;
  if (dv) {
    details.images = dv.echantillons;
    details.dureeS = dv.dureeS;
    if (Math.abs((dv.dureeS ?? 0) - 15) > 0.2) problemes.push(`Durée vidéo ${dv.dureeS} s au lieu de 15 s ± 0,2 s.`);
    if (Math.abs(dv.echantillons - 450) > 2) problemes.push(`${dv.echantillons} images au lieu de 450 ± 2.`);
  }
  const da = infos.soun;
  if (da) {
    details.dureeAudioS = da.dureeS;
    if (dv && da.dureeS != null && dv.dureeS != null) {
      details.ecartAudioVideoMs = Math.round(Math.abs(da.dureeS - dv.dureeS) * 1000);
      // C3 — le décalage de durée entre les deux pistes doit rester sous 100 ms
      if (details.ecartAudioVideoMs > 100) problemes.push(`Écart de durée son/image de ${details.ecartAudioVideoMs} ms (max 100).`);
    }
  }

  return { ok: problemes.length === 0, problemes, details };
}
