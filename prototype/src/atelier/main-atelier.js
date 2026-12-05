// main-atelier.js — l'écran de travail de Lectura Studio.
//
// Quatre zones, comme la maquette validée :
//   gauche   : le scénario, en lignes numérotées
//   centre   : l'aperçu 9:16 et la lecture
//   droite   : le personnage, la voix, l'état du système
//   bas      : la ligne de temps
//
// Règle tenue partout : ce que l'aperçu montre vient du MÊME dessin que l'export.
// Et une brique cassée s'affiche en rouge — jamais cachée.

import { LARGEUR, HAUTEUR } from '../scene.js';
import { capacites } from '../export-mp4.js';
import { PERSONNAGES, PERSONNAGE_DEFAUT } from './ressources.js';
import { dessinerAtelier } from './dessin-atelier.js';
import {
  FORMATS, DECORS, DUREES, LIMITES, nouveauScenario, dureeTotale, dureeScene,
  planningScene, ajouterScene, supprimerScene, ajouterReplique, supprimerReplique,
  modifierReplique, modifierScene, modifierContenu, renommer, problemes, exportable,
  sauvegarderLocal, chargerLocal,
} from './scenario.js';
import { DISPOSITIONS, DISPOSITION_DEFAUT } from './disposition.js';
import {
  CONTENUS, FORMES, LIMITES_CONTENU,
  contenuVide, contenuTitre, contenuPoints, contenuHologramme,
  problemesContenu, contenuVisible,
} from './contenu.js';

// L'export vidéo et la voix ne sont pas encore branchés. Tant que ce drapeau
// est faux, le bouton reste inerte : il ne promet rien qu'il ne puisse tenir.
// Le jour où le moteur vidéo est relié, passer à true suffit.
const EXPORT_BRANCHE = false;

const $ = (s) => document.querySelector(s);
const el = (balise, classe, texte) => {
  const n = document.createElement(balise);
  if (classe) n.className = classe;
  if (texte != null) n.textContent = texte;
  return n;
};

// ---------------------------------------------------------------------------
// État de l'écran
// ---------------------------------------------------------------------------

let scenario = chargerLocal();
let sceneActive = scenario.scenes[0].id;
let repliqueActive = scenario.scenes[0].repliques[0].id;
let tempsSec = 0;
let lecture = false;
let sousTitres = true;
let reperes = false;
let derniereImage = 0;
let imagePersonnage = null;
let capacitesMachine = null;
let sauvegardeEnAttente = null;

const personnage = PERSONNAGES[scenario.personnage] || PERSONNAGES[PERSONNAGE_DEFAUT];
const sceneCourante = () => scenario.scenes.find((s) => s.id === sceneActive) || scenario.scenes[0];

/** Enregistre sans écrire à chaque frappe : on attend une demi-seconde de calme. */
function sauvegarderBientot() {
  clearTimeout(sauvegardeEnAttente);
  sauvegardeEnAttente = setTimeout(() => {
    const ok = sauvegarderLocal(scenario);
    const temoin = $('#temoin-sauvegarde');
    if (temoin) temoin.textContent = ok ? 'enregistré' : 'non enregistré (stockage refusé)';
  }, 500);
}

function appliquer(nouveau, { garderReplique = false } = {}) {
  scenario = nouveau;
  if (!scenario.scenes.some((s) => s.id === sceneActive)) sceneActive = scenario.scenes[0].id;
  const scene = sceneCourante();
  if (!garderReplique || !scene.repliques.some((r) => r.id === repliqueActive)) {
    repliqueActive = scene.repliques[0]?.id ?? null;
  }
  sauvegarderBientot();
  // Le format peut avoir changé : la forme du canevas doit suivre avant de dessiner.
  redimensionnerApercu();
  dessinerToutSaufApercu();
  dessinerApercu(performance.now());
}

// ---------------------------------------------------------------------------
// Colonne de gauche : le scénario
// ---------------------------------------------------------------------------

function dessinerScenario() {
  const zone = $('#liste-scenario');
  zone.innerHTML = '';
  // Saisie directe, sans prompt() : la WebView Android ne l'implémente pas.
  const champTitre = $('#titre-projet');
  if (document.activeElement !== champTitre) champTitre.value = scenario.titre;

  scenario.scenes.forEach((scene, i) => {
    const bloc = el('section', 'scene');
    const entete = el('div', 'scene-entete');
    const nomScene = el('span', 'scene-nom', `Scène ${i + 1}`);
    const duree = el('span', 'scene-duree', `${dureeScene(scene)} s`);
    entete.append(nomScene, duree);

    const ajouter = el('button', 'mini', '+');
    ajouter.type = 'button';
    ajouter.title = 'Ajouter une réplique à cette scène';
    ajouter.setAttribute('aria-label', `Ajouter une réplique à la scène ${i + 1}`);
    ajouter.onclick = () => appliquer(ajouterReplique(scenario, scene.id));
    entete.append(ajouter);

    if (scenario.scenes.length > 1) {
      const retirer = el('button', 'mini danger', '×');
      retirer.type = 'button';
      retirer.title = 'Supprimer cette scène';
      retirer.setAttribute('aria-label', `Supprimer la scène ${i + 1}`);
      retirer.onclick = () => {
        // Confirmation en deux temps : premier clic = armé, second = suppression.
        // Aucune boîte système (la WebView Android ne les affiche pas).
        if (!retirer.classList.contains('arme')) {
          retirer.classList.add('arme');
          retirer.textContent = '?';
          retirer.title = 'Cliquer une deuxième fois pour supprimer';
          setTimeout(() => {
            retirer.classList.remove('arme');
            retirer.textContent = '×';
            retirer.title = 'Supprimer cette scène';
          }, 3000);
          return;
        }
        appliquer(supprimerScene(scenario, scene.id));
      };
      entete.append(retirer);
    }
    bloc.append(entete);

    scene.repliques.forEach((rep, j) => {
      const ligne = el('div', 'replique');
      if (rep.id === repliqueActive) ligne.classList.add('active');

      const numero = el('span', 'numero', String(numeroGlobal(scene.id, rep.id)));
      const texte = el('button', 'texte-replique');
      texte.type = 'button';
      texte.textContent = rep.texte?.trim() || 'Écris ce que dit le personnage…';
      if (!rep.texte?.trim()) texte.classList.add('vide');
      texte.onclick = () => {
        sceneActive = scene.id;
        repliqueActive = rep.id;
        tempsSec = planningScene(scene).find((p) => p.replique.id === rep.id)?.debut ?? 0;
        dessinerToutSaufApercu();
        dessinerApercu(performance.now());
        $('#champ-texte')?.focus();
      };

      const bas = el('div', 'replique-bas');
      const dureeChip = el('span', 'puce', `${rep.duree} s`);
      const emotion = el('span', 'puce emotion', rep.expression || 'neutre');
      bas.append(dureeChip, emotion);
      ligne.append(numero, texte, bas);
      bloc.append(ligne);
    });

    zone.append(bloc);
  });
}

/** Numéro continu de la réplique dans tout le scénario (comme sur la maquette : 1 à 7). */
function numeroGlobal(idScene, idReplique) {
  let n = 0;
  for (const s of scenario.scenes) {
    for (const r of s.repliques) {
      n += 1;
      if (s.id === idScene && r.id === idReplique) return n;
    }
  }
  return n;
}

// ---------------------------------------------------------------------------
// Centre : l'aperçu
// ---------------------------------------------------------------------------

/** Les dimensions réelles de l'image, selon le format de la scène. */
function dimensionsScene() {
  const f = FORMATS[sceneCourante()?.format] || FORMATS.vertical;
  return { largeur: f.largeur, hauteur: f.hauteur };
}

function redimensionnerApercu() {
  const canevas = $('#apercu');
  const dispo = canevas.parentElement.getBoundingClientRect();
  const { largeur: lImg, hauteur: hImg } = dimensionsScene();
  // Le canevas suit le format choisi, sinon on ment : un 16:9 montré en portrait.
  canevas.width = lImg;
  canevas.height = hImg;
  const ratio = lImg / hImg;
  const hauteurMax = Math.max(240, dispo.height - 4);
  const largeurMax = Math.max(140, dispo.width - 4);
  let h = hauteurMax;
  let l = h * ratio;
  if (l > largeurMax) { l = largeurMax; h = l / ratio; }
  canevas.style.width = `${Math.round(l)}px`;
  canevas.style.height = `${Math.round(h)}px`;
}

function dessinerApercu(t) {
  const canevas = $('#apercu');
  const ctx = canevas?.getContext('2d');
  if (!ctx) return;
  const { largeur, hauteur } = dimensionsScene();
  dessinerAtelier(ctx, {
    largeur,
    hauteur,
    scene: sceneCourante(),
    tMs: tempsSec * 1000,
    personnage: imagePersonnage,
    contenu: sceneCourante().contenu,
    disposition: sceneCourante().disposition || DISPOSITION_DEFAUT,
    sousTitres,
    reperes,
  });
  majHeure();
}

/** Boucle de lecture : 30 images par seconde, assez pour juger le mouvement. */
function boucle(t) {
  if (!lecture) return;
  const ecart = (t - derniereImage) / 1000;
  derniereImage = t;
  tempsSec += ecart;
  const duree = dureeScene(sceneCourante());
  if (tempsSec >= duree) {
    tempsSec = Math.max(0, duree - 0.001);
    arreterLecture();
  }
  dessinerApercu(t);
  if (lecture) requestAnimationFrame(boucle);
}

function jouer() {
  lecture = true;
  $('#btn-lecture').textContent = 'II';
  derniereImage = performance.now();
  requestAnimationFrame(boucle);
}

function arreterLecture() {
  lecture = false;
  const b = $('#btn-lecture');
  if (b) b.textContent = '▶';
}

$('#btn-lecture').onclick = () => {
  if (lecture) { arreterLecture(); dessinerApercu(performance.now()); } else jouer();
};

function majHeure() {
  const total = dureeTotale(scenario);
  const h = $('#heure');
  if (h) h.textContent = `${mmss(tempsSec)} / ${mmss(total)}`;
}

function mmss(sec) {
  const s = Math.max(0, Math.floor(sec));
  return `${String(Math.floor(s / 60)).padStart(2, '0')}:${String(s % 60).padStart(2, '0')}`;
}

// ---------------------------------------------------------------------------
// Ligne de temps
// ---------------------------------------------------------------------------

/** Une couleur stable par scène : la même scène garde la même teinte. */

// ---------------------------------------------------------------------------
// Colonne de droite : réglages
// ---------------------------------------------------------------------------

const EXPRESSIONS_VISIBLES = [
  ['neutre', 'neutre'],
  ['content', 'content'],
  ['surpris', 'surpris'],
  ['concentre', 'concentré'],
];

function dessinerReglages() {
  const scene = sceneCourante();
  const rep = scene.repliques.find((r) => r.id === repliqueActive);

  // --- Personnage : pastilles d'expression
  const zoneExpr = $('#expressions');
  zoneExpr.innerHTML = '';
  EXPRESSIONS_VISIBLES.forEach(([cle, nom]) => {
    const b = el('button', 'pastille');
    b.type = 'button';
    b.textContent = nom;
    if ((rep?.expression || 'neutre') === cle) b.classList.add('active');
    b.onclick = () => {
      if (!rep) return;
      appliquer(modifierReplique(scenario, scene.id, rep.id, { expression: cle }), { garderReplique: true });
    };
    zoneExpr.append(b);
  });

  // --- Scène : décor et format
  const selDecor = $('#select-decor');
  selDecor.innerHTML = '';
  Object.entries(DECORS).forEach(([cle, d]) => {
    const o = el('option', null, d.nom);
    o.value = cle;
    if (scene.decor === cle) o.selected = true;
    selDecor.append(o);
  });
  selDecor.onchange = () => appliquer(modifierScene(scenario, scene.id, { decor: selDecor.value }));

  const selFormat = $('#select-format');
  selFormat.innerHTML = '';
  Object.entries(FORMATS).forEach(([cle, f]) => {
    const o = el('option', null, `${f.nom} — ${f.usage}`);
    o.value = cle;
    if (scene.format === cle) o.selected = true;
    selFormat.append(o);
  });
  selFormat.onchange = () => appliquer(modifierScene(scenario, scene.id, { format: selFormat.value }));

  // --- Réplique : texte et durée
  const champ = $('#champ-texte');
  champ.value = rep?.texte || '';
  champ.maxLength = LIMITES.caracteresMax;
  champ.oninput = () => {
    if (!rep) return;
    const nouveau = modifierReplique(scenario, scene.id, rep.id, { texte: champ.value });
    appliquer(nouveau, { garderReplique: true });
    $('#compteur').textContent = `${champ.value.length} / ${LIMITES.caracteresMax}`;
  };

  const selDuree = $('#select-duree');
  selDuree.innerHTML = '';
  DUREES.forEach((d) => {
    const o = el('option', null, `${d} s`);
    o.value = String(d);
    if (Number(rep?.duree) === d) o.selected = true;
    selDuree.append(o);
  });
  selDuree.onchange = () => {
    if (!rep) return;
    appliquer(modifierReplique(scenario, scene.id, rep.id, { duree: Number(selDuree.value) }), { garderReplique: true });
  };

  $('#compteur').textContent = `${(rep?.texte || '').length} / ${LIMITES.caracteresMax}`;

  dessinerReglagesContenu(scene);
}

/** Les réglages du contenu de la scène : titre, points ou hologramme. */
function dessinerReglagesContenu(scene) {
  const contenu = scene.contenu || contenuVide();
  const type = contenu.type || 'aucun';

  // --- Type de contenu
  const selType = $('#select-type-contenu');
  if (!selType) return;
  selType.innerHTML = '';
  Object.entries(CONTENUS).forEach(([cle, c]) => {
    const o = el('option', null, c.nom);
    o.value = cle;
    o.title = c.description;
    if (type === cle) o.selected = true;
    selType.append(o);
  });
  selType.onchange = () => {
    const suivant = selType.value;
    let nouveau;
    if (suivant === 'aucun') nouveau = contenuVide();
    else if (suivant === 'titre') nouveau = contenuTitre(type === 'titre' ? contenu.texte : '');
    else if (suivant === 'points') nouveau = contenuPoints(type === 'points' ? contenu.points : ['', '', '']);
    else nouveau = contenuHologramme(type === 'hologramme' ? contenu.forme : 'axe', type === 'hologramme' ? contenu.legende : '');
    appliquer(modifierContenu(scenario, scene.id, nouveau));
  };

  // --- Champs, un seul groupe visible à la fois
  const champTitre = $('#champ-titre-contenu');
  const champPoints = $('#champ-points-contenu');
  const champHolo = $('#champ-hologramme-contenu');
  champTitre.style.display = type === 'titre' ? '' : 'none';
  champPoints.style.display = type === 'points' ? '' : 'none';
  champHolo.style.display = type === 'hologramme' ? '' : 'none';

  if (type === 'titre') {
    const zone = $('#champ-titre');
    if (document.activeElement !== zone) zone.value = contenu.texte || '';
    zone.maxLength = LIMITES_CONTENU.caracteresTitre;
    zone.oninput = () => {
      appliquer(modifierContenu(scenario, scene.id, { ...contenu, texte: zone.value }));
      majRemarquesContenu();
    };
    $('#compteur-titre').textContent = `${(zone.value || '').length} / ${LIMITES_CONTENU.caracteresTitre}`;
  }

  if (type === 'points') {
    const zone = $('#champ-points');
    const texte = (contenu.points || []).join('\n');
    if (document.activeElement !== zone) zone.value = texte;
    zone.oninput = () => {
      const lignes = zone.value.split('\n').slice(0, LIMITES_CONTENU.textesMax);
      appliquer(modifierContenu(scenario, scene.id, { ...contenu, points: lignes }));
      majRemarquesContenu();
    };
    const remplis = (zone.value || '').split('\n').filter((l) => l.trim()).length;
    $('#compteur-points').textContent = `${remplis} / ${LIMITES_CONTENU.textesMax} points`;
  }

  if (type === 'hologramme') {
    const selForme = $('#select-forme');
    selForme.innerHTML = '';
    Object.entries(FORMES).forEach(([cle, f]) => {
      const o = el('option', null, f.nom);
      o.value = cle;
      o.title = f.description;
      if (contenu.forme === cle) o.selected = true;
      selForme.append(o);
    });
    selForme.onchange = () => appliquer(modifierContenu(scenario, scene.id, { ...contenu, forme: selForme.value }));
    const legende = $('#champ-legende');
    if (document.activeElement !== legende) legende.value = contenu.legende || '';
    legende.oninput = () => appliquer(modifierContenu(scenario, scene.id, { ...contenu, legende: legende.value }));
  }

  majRemarquesContenu();

  // --- Disposition du personnage
  const selDisp = $('#select-disposition');
  if (selDisp) {
    selDisp.innerHTML = '';
    Object.entries(DISPOSITIONS).forEach(([cle, d]) => {
      const o = el('option', null, d.nom);
      o.value = cle;
      if ((scene.disposition || DISPOSITION_DEFAUT) === cle) o.selected = true;
      selDisp.append(o);
    });
    selDisp.onchange = () => appliquer(modifierScene(scenario, scene.id, { disposition: selDisp.value }));
  }
}

/** Affiche, en clair, ce qui cloche dans le contenu (sans jamais mentir). */
function majRemarquesContenu() {
  const zone = $('#remarques-contenu');
  if (!zone) return;
  const scene = sceneCourante();
  const pb = problemesContenu(scene.contenu);
  zone.innerHTML = '';
  if (!pb.length) {
    if (!contenuVisible(scene.contenu)) {
      zone.textContent = 'Rien à afficher : le personnage occupe seul la scène.';
      zone.style.color = 'var(--sourdine)';
    }
    return;
  }
  pb.forEach((p) => {
    const ligne = el('div', null, (p.gravite === 'bloquant' ? 'Bloquant : ' : 'Remarque : ') + p.message);
    ligne.style.color = p.gravite === 'bloquant' ? 'var(--rouge, #ff6b6b)' : 'var(--sourdine)';
    zone.append(ligne);
  });
}

// ---------------------------------------------------------------------------
// État du système — la partie honnête
// ---------------------------------------------------------------------------

async function lireCapacites() {
  try { capacitesMachine = await capacites(); }
  catch { capacitesMachine = null; }
  dessinerEtatSysteme();
}

function dessinerEtatSysteme() {
  const zone = $('#etat-systeme');
  if (!zone) return;
  zone.innerHTML = '';
  const lignes = [];

  const video = capacitesMachine?.h264;
  lignes.push({
    nom: 'Vidéo H.264',
    ok: video === true,
    texte: video === true ? `OK (${capacitesMachine.codecVideo || 'avc'})` : video === false ? 'non pris en charge' : 'vérification…',
  });

  const audio = capacitesMachine?.aac;
  lignes.push({
    nom: 'Son AAC',
    ok: audio === true,
    texte: audio === true ? 'OK' : audio === false ? 'non pris en charge' : 'vérification…',
  });

  // La voix : on ne la teste pas ici (elle coûte 61 Mo et une quinzaine de secondes).
  // On dit donc la vérité : « non vérifiée dans cette version ».
  lignes.push({ nom: 'Voix', etat: 'inconnu', texte: 'à réparer — non testée ici' });

  const pbs = problemes(scenario);
  const bloquants = pbs.filter((p) => p.gravite === 'bloquant').length;
  lignes.push({
    nom: 'Scénario',
    ok: bloquants === 0,
    texte: bloquants === 0 ? 'prêt' : `${bloquants} point(s) à corriger`,
  });

  for (const l of lignes) {
    const ligne = el('div', 'etat-ligne');
    const point = el('span', 'point');
    point.classList.add(l.etat === 'inconnu' ? 'inconnu' : l.ok ? 'ok' : 'ko');
    const nom = el('span', 'etat-nom', l.nom);
    const val = el('span', 'etat-valeur', l.texte);
    ligne.append(point, nom, val);
    zone.append(ligne);
  }
}

// ---------------------------------------------------------------------------
// Bandeau du haut
// ---------------------------------------------------------------------------

function dessinerEntete() {
  const f = FORMATS[sceneCourante().format] || FORMATS.vertical;
  $('#info-format').textContent = `${f.largeur} × ${f.hauteur} · 30 i/s`;
  const pbs = problemes(scenario);
  const bloquants = pbs.filter((p) => p.gravite === 'bloquant');
  const bouton = $('#btn-exporter');
  bouton.disabled = !EXPORT_BRANCHE || bloquants.length > 0;
  bouton.title = !EXPORT_BRANCHE
    ? 'Export pas encore branché'
    : bloquants.length
      ? `À corriger : ${bloquants[0].message}`
      : 'Exporter la vidéo';
  const zonePb = $('#problemes');
  zonePb.innerHTML = '';
  if (bloquants.length) {
    zonePb.textContent = bloquants[0].message + (bloquants.length > 1 ? ` (+${bloquants.length - 1} autre(s))` : '');
  }
}

$('#btn-exporter').onclick = () => {
  // Inerte tant que le moteur vidéo n'est pas relié (voir EXPORT_BRANCHE).
  if (!EXPORT_BRANCHE) return;
  const pbs = problemes(scenario).filter((p) => p.gravite === 'bloquant');
  if (pbs.length) { alert('Impossible d’exporter :\n\n' + pbs.map((p) => '• ' + p.message).join('\n')); return; }
};

// Le titre se renomme sur place : on tape dans le champ, on valide avec Entrée
// ou en sortant du champ. Aucune boîte de dialogue système.
const champTitre = $('#titre-projet');
const validerTitre = () => {
  const t = champTitre.value.trim();
  if (!t) { champTitre.value = scenario.titre; return; }
  if (t !== scenario.titre) appliquer(renommer(scenario, t));
};
champTitre.addEventListener('change', validerTitre);
champTitre.addEventListener('keydown', (e) => {
  if (e.key === 'Enter') { e.preventDefault(); champTitre.blur(); }
  if (e.key === 'Escape') { champTitre.value = scenario.titre; champTitre.blur(); }
});

$('#btn-nouvelle-scene').onclick = () => appliquer(ajouterScene(scenario));

$('#basculer-soustitres').onchange = (e) => { sousTitres = e.target.checked; dessinerApercu(performance.now()); };
$('#basculer-reperes').onchange = (e) => { reperes = e.target.checked; dessinerApercu(performance.now()); };

// ---------------------------------------------------------------------------
// Assemblage
// ---------------------------------------------------------------------------

function dessinerToutSaufApercu() {
  dessinerScenario();
  dessinerReglages();
  dessinerEntete();
  dessinerEtatSysteme();
}

function chargerPersonnage() {
  return new Promise((ok) => {
    const img = new Image();
    const blob = new Blob([personnage.svg], { type: 'image/svg+xml' });
    const url = URL.createObjectURL(blob);
    img.onload = () => { imagePersonnage = img; ok(true); };
    img.onerror = () => ok(false);
    img.src = url;
  });
}

async function demarrer() {
  await chargerPersonnage();
  redimensionnerApercu();
  dessinerToutSaufApercu();
  dessinerApercu(performance.now());
  lireCapacites();
  // On enregistre dès l'ouverture : sinon un premier scénario ne serait jamais conservé,
  // puisque la sauvegarde n'était déclenchée que par une modification.
  sauvegarderBientot();
  window.addEventListener('resize', () => { redimensionnerApercu(); dessinerApercu(performance.now()); });
}

demarrer();
