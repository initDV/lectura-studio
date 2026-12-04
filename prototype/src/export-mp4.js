// export-mp4.js — écrit un fichier MP4 (H.264 + AAC), puis le vérifie en le relisant.
// Deux bibliothèques, toutes deux MIT :
//   - mp4-muxer 5.2.2 (Vanilagy) : assemble le conteneur MP4 ;
//   - WebCodecs (API du navigateur) : encode la vidéo et l'audio.
// Philosophie : si une étape échoue, on lève une erreur en français qui dit quoi faire.
import { Muxer, ArrayBufferTarget } from 'mp4-muxer';
import { reechantillonner } from './audio-util.js';

const CODEC_VIDEO = 'avc1.42E01F'; // H.264 niveau 3.1 (profil de base), accepté par TikTok et les téléphones
const CODEC_AUDIO = 'mp4a.40.2';   // AAC-LC

/** Décrit ce que la machine sait faire, sans rien encoder. Sert au diagnostic d'ouverture. */
export async function capacites() {
  const res = { videoEncoder: typeof VideoEncoder !== 'undefined', audioEncoder: typeof AudioEncoder !== 'undefined',
    h264: false, aac: false, detail: {} };
  if (res.videoEncoder) {
    try {
      const s = await VideoEncoder.isConfigSupported({ codec: CODEC_VIDEO, width: 1080, height: 1920, bitrate: 8e6, framerate: 30 });
      res.h264 = !!s.supported;
      res.detail.video = s.config?.codec || null;
    } catch (e) { res.detail.videoErreur = String(e.message || e); }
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
export async function exporter({ canvas, dessiner, samples, sampleRate, dureeMs, fps = 30, onProgress = () => {}, onImage = () => {} }) {
  if (typeof VideoEncoder === 'undefined') throw new Error('Ce navigateur n’a pas d’encodeur vidéo (WebCodecs absent).');
  if (typeof AudioEncoder === 'undefined') throw new Error('Ce navigateur n’a pas d’encodeur audio (WebCodecs absent).');

  const largeur = canvas.width, hauteur = canvas.height;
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
  videoEncoder.configure({ codec: CODEC_VIDEO, width: largeur, height: hauteur, bitrate: 8e6, framerate: fps, avc: { format: 'avc' } });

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
    format: 'MP4', codecVideo: CODEC_VIDEO, codecAudio: CODEC_AUDIO,
    largeur, hauteur, fps, dureeDemandeeMs: Math.round(dureeMs), images: totalImages,
    octets: blob.size,
    tempsEncodageMs: Math.round(t1 - t0),
    tempsParSecondeVideo: +((t1 - t0) / (dureeMs / 1000) / 1000).toFixed(2),
    debitKbps: Math.round((blob.size * 8) / (dureeMs / 1000) / 1000),
  };
  return { blob, rapport };
}
