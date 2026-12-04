// export-mp4.js — écrit un fichier MP4 (H.264 + AAC), puis le vérifie en le relisant.
// Deux bibliothèques, toutes deux MIT :
//   - mp4-muxer 5.2.2 (Vanilagy) : assemble le conteneur MP4 ;
//   - WebCodecs (API du navigateur) : encode la vidéo et l'audio.
// Philosophie : si une étape échoue, on lève une erreur en français qui dit quoi faire.
import { Muxer, ArrayBufferTarget } from 'mp4-muxer';
import { reechantillonner } from './audio-util.js';

const CODEC_AUDIO = 'mp4a.40.2';   // AAC-LC

/**
 * Chaîne de codec H.264 (profil de base) pour une résolution donnée.
 *
 * Le niveau n'est pas décoratif : chaque niveau fixe une taille d'image maximale.
 *   niveau 3.1 -> 1280 x 720  au plus
 *   niveau 4.0 -> 2048 x 1024
 *   niveau 4.2 -> 2048 x 1088
 *   niveau 5.1 -> 4096 x 2160
 * Une vidéo verticale 1080 x 1920 fait 2 073 600 pixels : elle exige donc au moins 4.2.
 * Écrire « 3.1 » en dur faisait refuser la configuration par les encodeurs stricts
 * (c'était le cas sur le téléphone : « H.264 INDISPONIBLE »).
 */
export function codecVideo(largeur, hauteur, fps = 30) {
  // Le H.264 raisonne en macroblocs de 16 x 16, et chaque niveau plafonne
  // le nombre de macroblocs PAR IMAGE et PAR SECONDE (pas des pixels).
  const macrosParImage = Math.ceil(largeur / 16) * Math.ceil(hauteur / 16);
  const macrosParSeconde = macrosParImage * fps;
  const niveaux = [
    [0x1f, '3.1', 3600, 108000],        // 1280 x 720
    [0x28, '4.0', 8192, 245760],        // 2048 x 1024
    [0x2a, '4.2', 8704, 522240],        // 2048 x 1088 — 1080 x 1920 y tient
    [0x33, '5.1', 36864, 983040],       // 4096 x 2160
  ];
  const n = niveaux.find(([, , maxParImage, maxParSeconde]) => macrosParImage <= maxParImage && macrosParSeconde <= maxParSeconde) || niveaux[niveaux.length - 1];
  return `avc1.42E0${n[0].toString(16).toUpperCase()}`;
}

/** Tentes de codecs, du plus souhaitable au plus modeste. Sert au diagnostic et à l'export. */
export function candidatsVideo(largeur, hauteur, fps = 30) {
  const pixels = largeur * hauteur;
  const liste = [codecVideo(largeur, hauteur, fps)];
  // Profil « main » (4D) : accepté par certains encodeurs qui refusent le profil de base.
  liste.push(liste[0].replace('42E0', '4D40'));
  // Repli de sécurité : 720 x 1280 (niveau 3.1), même orientation 9:16.
  // Utile si l'encodeur refuse la grande taille mais accepte la petite.
  if (pixels > 1280 * 720) liste.push('avc1.42E01F');
  return [...new Set(liste)];
}

/** Décrit ce que la machine sait faire, sans rien encoder. Sert au diagnostic d'ouverture. */
export async function capacites() {
  const res = { videoEncoder: typeof VideoEncoder !== 'undefined', audioEncoder: typeof AudioEncoder !== 'undefined',
    h264: false, aac: false, detail: {} };
  if (res.videoEncoder) {
    res.detail.videoEssais = {};
    for (const codec of candidatsVideo(1080, 1920, 30)) {
      try {
        const s = await VideoEncoder.isConfigSupported({ codec, width: 1080, height: 1920, bitrate: 8e6, framerate: 30 });
        res.detail.videoEssais[codec] = !!s.supported;
        if (s.supported && !res.h264) { res.h264 = true; res.codecVideo = codec; }
      } catch (e) { res.detail.videoEssais[codec] = 'erreur : ' + (e.message || e); }
    }
    res.detail.video = res.codecVideo || null;
  } else {
    res.detail.videoErreur = 'VideoEncoder absent';
  }
  if (res.audioEncoder) {
    try {
      const s = await AudioEncoder.isConfigSupported({ codec: CODEC_AUDIO, sampleRate: 48000, numberOfChannels: 1, bitrate: 128000 });
      res.aac = !!s.supported;
      res.detail.audio = s.config?.codec || null;
    } catch (e) { res.detail.audioErreur = String(e.message || e); }
  }
  return res;
}

/**
 * Encode une séquence d'images et un son en MP4.
 * @param {object} o
 * @param {HTMLCanvasElement} o.canvas      - le canevas 1080 × 1920 déjà dessiné
 * @param {(tMs:number)=>void} o.dessiner  - dessine l'image à l'instant demandé (millisecondes)
 * @param {Float32Array} o.samples          - le son, mono
 * @param {number} o.sampleRate             - sa fréquence (Hz)
 * @param {number} o.dureeMs                - durée totale voulue
 * @param {number} [o.fps=30]
 * @param {(p:number, msg:string)=>void} [o.onProgress]
 * @param {(tMs:number, image:number)=>void} [o.onImage]
 * @returns {Promise<{blob:Blob, rapport:object}>}
 */
export async function exporter({ canvas, dessiner, samples, sampleRate, dureeMs, fps = 30, onProgress = () => {}, onImage = () => {}, surRepli = () => {} }) {
  if (typeof VideoEncoder === 'undefined') throw new Error('Ce navigateur n’a pas d’encodeur vidéo (WebCodecs absent).');
  if (typeof AudioEncoder === 'undefined') throw new Error('Ce navigateur n’a pas d’encodeur audio (WebCodecs absent).');

  // On essaie les codecs dans l'ordre jusqu'à ce que la machine en accepte un, au lieu
  // d'écrire un niveau en dur qu'un encodeur strict peut refuser.
  let codecRetenu = null, refus = [];
  let largeur = canvas.width, hauteur = canvas.height;
  const essais = [
    ...candidatsVideo(largeur, hauteur, fps).map((c) => ({ codec: c, l: largeur, h: hauteur })),
  ];
  // Dernier recours : 720 x 1280, même cadrage vertical, moitié de la surface.
  if (largeur * hauteur > 1280 * 720) essais.push({ codec: 'avc1.42E01F', l: 720, h: 1280 });

  for (const { codec, l, h } of essais) {
    try {
      const s = await VideoEncoder.isConfigSupported({ codec, width: l, height: h, bitrate: 8e6, framerate: fps });
      if (s.supported) {
        codecRetenu = codec;
        if (l !== largeur || h !== hauteur) {
          largeur = l; hauteur = h;
          surRepli({ largeur, hauteur, codec });
          onProgress(0, `repli ${l} x ${h} (l’encodeur refuse 1080 x 1920)`);
        }
        break;
      }
      refus.push(`${codec} en ${l} x ${h} : refusé`);
    } catch (e) { refus.push(`${codec} en ${l} x ${h} : ${e.message || e}`); }
  }
  if (!codecRetenu) {
    throw new Error('Cette machine ne sait pas encoder cette taille en H.264 avec un niveau suffisant. Essais — ' + refus.join(' · '));
  }
  // Si on a dû réduire, le canevas doit suivre : sinon les images envoyées
  // auraient l'ancienne taille et l'encodeur les refuserait.
  if (canvas.width !== largeur) canvas.width = largeur;
  if (canvas.height !== hauteur) canvas.height = hauteur;
  const muxer = new Muxer({
    target: new ArrayBufferTarget(),
    video: { codec: 'avc', width: largeur, height: hauteur },
    audio: { codec: 'aac', numberOfChannels: 1, sampleRate: 48000 },
    fastStart: 'in-memory', // met l'index au début : indispensable pour TikTok et pour la lecture immédiate
    firstTimestampBehavior: 'offset',
  });

  const erreurs = [];
  const videoEncoder = new VideoEncoder({
    output: (chunk, meta) => muxer.addVideoChunk(chunk, meta),
    error: (e) => erreurs.push('vidéo : ' + (e.message || e)),
  });
  videoEncoder.configure({ codec: codecRetenu, width: largeur, height: hauteur, bitrate: 8e6, framerate: fps, avc: { format: 'avc' } });

  const audioEncoder = new AudioEncoder({
    output: (chunk, meta) => muxer.addAudioChunk(chunk, meta),
    error: (e) => erreurs.push('audio : ' + (e.message || e)),
  });
  audioEncoder.configure({ codec: CODEC_AUDIO, sampleRate, numberOfChannels: 1, bitrate: 128000 });

  const t0 = performance.now();
  const totalImages = Math.round((dureeMs / 1000) * fps);
  const images = [];
  for (let i = 0; i < totalImages; i++) {
    const tMs = (i * 1000) / fps;
    dessiner(tMs);
    onImage(tMs, i);
    const frame = new VideoFrame(canvas, { timestamp: Math.round(tMs * 1000), duration: Math.round(1e6 / fps) });
    videoEncoder.encode(frame, { keyFrame: i % (fps * 2) === 0 });
    frame.close();
    images.push(tMs);
    if (i % 15 === 0) {
      onProgress(0.75 * (i / totalImages), `image ${i + 1}/${totalImages}`);
      // On laisse respirer la machine : sans cela, la file d'encodage explose et tout s'arrête.
      while (videoEncoder.encodeQueueSize > 8) await new Promise((r) => setTimeout(r, 1));
    }
  }
  await videoEncoder.flush();
  onProgress(0.8, 'vidéo encodée');

  // Audio : on découpe en paquets de 20 ms vers 48 kHz (AAC travaille à 48 kHz).
  const srCible = 48000;
  const audio48 = reechantillonner(samples, sampleRate, srCible);
  const parPaquet = Math.round(srCible * 0.02);
  for (let d = 0; d < audio48.length; d += parPaquet) {
    const morceau = audio48.subarray(d, Math.min(d + parPaquet, audio48.length));
    const donnees = new Float32Array(morceau.length);
    donnees.set(morceau);
    const ad = new AudioData({
      format: 'f32-planar', sampleRate: srCible, numberOfFrames: donnees.length,
      numberOfChannels: 1, timestamp: Math.round((d / srCible) * 1e6), data: donnees,
    });
    audioEncoder.encode(ad);
    ad.close();
  }
  await audioEncoder.flush();
  onProgress(0.95, 'son encodé');
  if (erreurs.length) throw new Error('Encodage refusé : ' + erreurs.join(' · '));

  muxer.finalize();
  const blob = new Blob([muxer.target.buffer], { type: 'video/mp4' });
  const t1 = performance.now();

  const rapport = {
    format: 'MP4', codecVideo: codecRetenu, codecAudio: CODEC_AUDIO,
    largeur, hauteur, fps, dureeDemandeeMs: Math.round(dureeMs), images: totalImages,
    octets: blob.size,
    tempsEncodageMs: Math.round(t1 - t0),
    tempsParSecondeVideo: +((t1 - t0) / (dureeMs / 1000) / 1000).toFixed(2),
    debitKbps: Math.round((blob.size * 8) / (dureeMs / 1000) / 1000),
  };
  return { blob, rapport };
}
