// main.js — l'écran unique de la mesure.
// Trois boutons, dans l'ordre : 1) diagnostic, 2) mesure complète, 3) export seul.
// Tout ce qui est mesuré est écrit dans le rapport, jamais dans la console du développeur.
import { LARGEUR, HAUTEUR, TEXTE, preparerPersonnage, dessinerScene } from './scene.js';
import { capacites, exporter } from './export-mp4.js';
import { verifierMp4 } from './verif-mp4.js';
import { CompteurImages } from './metre.js';
import { parler, versWav, etirerA } from './voix/synthese.js';
import { nouvelEtat, evaluerCriteres, texteRapport, telecharger } from './rapport.js';

const $ = (s) => document.querySelector(s);
const etat = { svgTexte: null, fiche: null, personnage: null, imagePersonnage: null, voix: null, resultat: null };

const journal = (msg, niveau = 'info') => {
  const p = document.createElement('p');
  p.className = 'ligne ' + niveau;
  p.textContent = msg;
  $('#journal').prepend(p);
};

function progresser(fraction, texte) {
  $('#barre').style.width = Math.round(fraction * 100) + '%';
  $('#etape').textContent = texte || '';
}

/** Charge le SVG du personnage et le transforme en image utilisable par le canevas. */
async function chargerPersonnage() {
  if (etat.imagePersonnage) return;
  const [svg, fiche] = await Promise.all([
    fetch('./assets/personnages/robot_lectura.svg').then((r) => { if (!r.ok) throw new Error('SVG du personnage introuvable'); return r.text(); }),
    fetch('./assets/personnages/robot_lectura.json').then((r) => r.json()),
  ]);
  etat.svgTexte = svg; etat.fiche = fiche;
  // Pour l'export, on dessine le SVG dans une image : un rendu, puis N images de canevas.
  const img = new Image();
  const blob = new Blob([svg], { type: 'image/svg+xml' });
  const url = URL.createObjectURL(blob);
  await new Promise((ok, ko) => { img.onload = ok; img.onerror = () => ko(new Error('SVG illisible par le navigateur')); img.src = url; });
  etat.imagePersonnage = img;
  // Le personnage animé (aperçu) est instancié dans un conteneur hors écran.
  const conteneur = $('#scene-svg');
  conteneur.innerHTML = svg;
  const { personnage } = preparerPersonnage(svg, fiche);
  etat.personnage = personnage;
  if (personnage.start) personnage.start();
}

function dessinerEtat(ctx, tMs, dureeMs, paroleDebut, paroleFin, texte, motMixte) {
  const etatScene = { tMs, dureeMs, texte, motMixte, paroleDebut, paroleFin, imagePersonnage: etat.imagePersonnage, taille: 700, ratioSvg: 600 / 240 };
  dessinerScene(ctx, etatScene);
}

/** 1 — Diagnostic : que sait faire cette machine ? Aucun export. */
async function diagnostic() {
  progresser(0.05, 'diagnostic…');
  const c = await capacites();
  journal(`Encodeur vidéo 1080 x 1920 : ${c.h264 ? 'H.264 disponible (' + c.codecVideo + ')' : 'H.264 INDISPONIBLE en 1080 x 1920'}`, c.h264 ? 'ok' : 'ko');
  journal(`Encodeur audio : ${c.aac ? 'AAC disponible' : 'AAC INDISPONIBLE'}`, c.aac ? 'ok' : 'ko');
  journal(`WebCodecs : ${c.videoEncoder && c.audioEncoder ? 'présent' : 'ABSENT'}`, c.videoEncoder && c.audioEncoder ? 'ok' : 'ko');
  if (c.detail.videoEssais) journal('Essais de codecs : ' + Object.entries(c.detail.videoEssais).map(([codec, ok]) => `${codec} ${ok === true ? 'OK' : 'non'}`).join(' · '));
  if (!c.h264) journal('Un repli en 720 x 1280 sera tenté à l’export (même cadrage 9:16).', 'info');

  // La voix est le cœur du produit : on vérifie ici qu'elle se charge vraiment,
  // avec un mot court, plutôt que de le découvrir au milieu de la mesure.
  progresser(0.5, 'chargement du modèle de voix (63 Mo)…');
  try {
    const t = await parler('Bonjour.', { onEtat: (s) => progresser(0.5, s) });
    journal(`Voix chargée et testée : ${t.samples.length} échantillons en ${Math.round(t.ms)} ms`, 'ok');
    c.voixTestee = true;
  } catch (e) {
    journal('Voix INUTILISABLE : ' + (e.message || e), 'ko');
    c.voixTestee = false;
    c.voixErreur = String(e.message || e);
  }
  const r = nouvelEtat();
  r.criteres = evaluerCriteres({ capacites: c, ouverture: r.plateforme });
  r.mesures.diagnostic = c;
  etat.resultat = r;
  telecharger('rapport-diagnostic.txt', texteRapport(r));
  progresser(1, 'diagnostic terminé');
}

/** 2 — Mesure complète : aperçu mesuré + voix + export + vérification. */
async function mesurer() {
  $('#btn-mesure').disabled = true;
  const r = nouvelEtat();
  const erreurs = [];
  try {
    progresser(0.02, 'chargement du personnage…');
    await chargerPersonnage();

    // --- Voix hors ligne
    progresser(0.05, 'synthèse de la voix…');
    // Sans voix, il n'y a pas de produit : on s'arrête ici plutôt que d'exporter
    // une vidéo muette qui ferait croire à une réussite.
    let voix = null;
    try {
      voix = await parler(TEXTE, { onEtat: (s) => progresser(0.05, s) });
    } catch (e) {
      journal('Voix impossible : ' + (e.message || e), 'ko');
      journal('Mesure interrompue : le critère C9 (voix) ne peut pas être mesuré.', 'ko');
      progresser(1, 'voix indisponible');
      $('#btn-mesure').disabled = false;
      return;
    }
    r.mesures.voixMs = voix.ms;
    r.mesures.voixFrequence = voix.sampleRate;
    r.mesures.voixSecondes = +(voix.samples.length / voix.sampleRate).toFixed(2);
    journal(`Voix synthétisée en ${voix.ms} ms (${r.mesures.voixSecondes} s de son)`, 'ok');
    telecharger('voix.wav', versWav(voix.samples, voix.sampleRate));
    etat.voix = voix;

    // --- Aperçu mesuré pendant 10 s (C8)
    progresser(0.3, 'mesure de la fluidité (10 s)…');
    const compteur = new CompteurImages();
    const dureeApercu = 10000;
    const t0 = performance.now();
    let fluidite = null;
    await new Promise((fini) => {
      const boucle = (t) => {
        const passe = t - t0;
        if (passe >= dureeApercu) { fluidite = compteur.arreter(); fini(); return; }
        compteur.image(t);
        etat.personnage?.tick?.(t);
        requestAnimationFrame(boucle);
      };
      compteur.demarrer();
      requestAnimationFrame(boucle);
    });
    r.mesures.fluidite = fluidite;
    journal(`Fluidité : ${fluidite.ips} images/s, ${fluidite.partLongues} % d'images > 40 ms`, fluidite.ips >= 28 ? 'ok' : 'ko');

    // --- Export
    progresser(0.45, 'export de la vidéo…');
    const dureeVideo = 15000;
    const canvas = document.createElement('canvas');
    canvas.width = LARGEUR; canvas.height = HAUTEUR;
    const ctx = canvas.getContext('2d', { alpha: false, willReadFrequently: false });
    const audio = etirerA(voix.samples, voix.sampleRate, dureeVideo);
    const sr = voix.sampleRate;
    // Le texte se révèle au rythme de la parole réellement disponible
    const paroleMs = Math.min(dureeVideo, (voix.samples.length / voix.sampleRate) * 1000);
    let exportRapport = null, blob = null, repli = null;
    try {
      const out = await exporter({
        canvas, dessiner: (tMs) => {
          const motMixte = Math.max(0, Math.min(1, tMs / Math.max(1, paroleMs)));
          dessinerEtat(ctx, tMs, dureeVideo, 0, paroleMs, TEXTE, motMixte);
        },
        samples: audio, sampleRate: sr, dureeMs: dureeVideo, fps: 30,
        onProgress: (p, m) => progresser(0.45 + p * 0.45, 'export : ' + m),
        surRepli: (r) => {
          repli = r;
          journal(`Repli de taille : vidéo exportée en ${r.largeur} x ${r.hauteur} au lieu de 1080 x 1920.`, 'ko');
        },
      });
      blob = out.blob; exportRapport = out.rapport;
      r.mesures.export = exportRapport;
      r.mesures.repliTaille = repli;
      journal(`Vidéo exportée : ${(blob.size / 1048576).toFixed(2)} Mo en ${(exportRapport.tempsEncodageMs / 1000).toFixed(2)} s`, 'ok');
      telecharger('mesure-15s.mp4', blob, 'video/mp4');
    } catch (e) { erreurs.push('Export : ' + e.message); journal('Export impossible : ' + e.message, 'ko'); }

    // --- Vérification du fichier produit (C1, C2, C3)
    progresser(0.93, 'vérification du fichier…');
    let verif = null;
    if (blob) {
      const buf = await blob.arrayBuffer();
      verif = verifierMp4(buf);
      r.mesures.verification = verif.details;
      journal(verif.ok ? 'Vérification MP4 : conforme' : 'Vérification MP4 : ' + verif.problemes.join(' · '), verif.ok ? 'ok' : 'ko');
    }

    r.erreurs = erreurs;
    r.criteres = evaluerCriteres({
      capacites: await capacites(), exportRapport, verif, fluidite,
      voixMs: voix?.ms, ouverture: r.plateforme, repliTaille: repli,
    });
    r.mesures.total = { octets: blob?.size ?? 0, tempsTotalMs: Math.round(performance.now() - t0) };
    etat.resultat = r;
    telecharger('rapport-mesure.txt', texteRapport(r));
    telecharger('rapport-mesure.json', JSON.stringify(r, null, 2), 'application/json');
    afficherBilan(r);
    progresser(1, 'mesure terminée — envoie les fichiers téléchargés');
  } catch (e) {
    journal('Erreur : ' + e.message, 'ko');
    progresser(1, 'erreur');
  } finally {
    $('#btn-mesure').disabled = false;
  }
}

function afficherBilan(r) {
  const lignes = [];
  for (const [nom, c] of Object.entries(r.criteres)) {
    if (typeof c !== 'object') continue;
    const ok = c.ok;
    lignes.push(`<li class="${ok ? 'ok' : 'ko'}">${ok ? '✅' : '❌'} ${nom} — ${nom === 'C6_export' ? (c.ms ?? '?') + ' ms' : nom === 'C8_fluidite' ? c.ips + ' i/s, ' + c.partLongues + ' %' : nom === 'C9_voix' ? (c.ms ?? '?') + ' ms' : ''}</li>`);
  }
  $('#bilan').innerHTML = `<ul>${lignes.join('')}</ul>`;
}

/** 3 — Export seul (utile après un premier passage : la voix est déjà en mémoire). */
async function exporterSeul() {
  $('#btn-export').disabled = true;
  try {
    progresser(0.05, 'export…');
    await chargerPersonnage();
    const canvas = document.createElement('canvas');
    canvas.width = LARGEUR; canvas.height = HAUTEUR;
    const ctx = canvas.getContext('2d', { alpha: false });
    if (!etat.voix) {
      journal('Export seul impossible : la voix n’est pas encore en mémoire. Lance d’abord la mesure complète.', 'ko');
      progresser(0, 'voix absente');
      return;
    }
    const audio = etirerA(etat.voix.samples, etat.voix.sampleRate, 15000);
    const out = await exporter({
      canvas, dessiner: (tMs) => dessinerEtat(ctx, tMs, 15000, 0, 15000, TEXTE, tMs / 15000),
      samples: audio, sampleRate: etat.voix.sampleRate, dureeMs: 15000,
      onProgress: (p, m) => progresser(0.05 + p * 0.9, 'export : ' + m),
    });
    journal(`Export seul : ${(out.blob.size / 1048576).toFixed(2)} Mo en ${(out.rapport.tempsEncodageMs / 1000).toFixed(2)} s`, 'ok');
    telecharger('mesure-15s.mp4', out.blob, 'video/mp4');
    progresser(1, 'export terminé');
  } catch (e) { journal('Export impossible : ' + e.message, 'ko'); progresser(1, 'erreur'); }
  finally { $('#btn-export').disabled = false; }
}

$('#btn-diag').addEventListener('click', diagnostic);
$('#btn-mesure').addEventListener('click', mesurer);
$('#btn-export').addEventListener('click', exporterSeul);
chargerPersonnage().then(() => journal('Personnage chargé.', 'ok')).catch((e) => journal('Personnage : ' + e.message, 'ko'));
