// vite.config.js — deux sorties :
//   index   : l'application de mesure de la Phase 1 (inchangée)
//   atelier : l'écran de travail de la Phase 2
// La sortie de l'atelier est un fichier UNIQUE (tout le code est cousu dedans),
// pour qu'il s'ouvre d'un double-clic, sans serveur et sans rien installer.
import { defineConfig } from 'vite';
import { resolve } from 'node:path';
import { readFileSync, rmSync, readdirSync, statSync } from 'node:fs';
import { join } from 'node:path';

export default defineConfig(({ mode }) => {
  const atelier = mode === 'atelier';
  // « app » : l'atelier emballé pour Tauri (Android, Linux, Windows).
  // La page d'accueil du paquet doit être l'atelier, pas l'écran de mesure.
  const app = mode === 'app';
  const fichierUniqueSortie = atelier || app;

  return {
    base: './',
    publicDir: atelier ? false : 'public',
    build: {
      outDir: app ? 'dist-app' : atelier ? 'dist-atelier' : 'dist',
      emptyOutDir: true,
      target: 'es2022',
      // Un seul fichier : pas d'importations séparées, pas de chemins à retrouver.
      rollupOptions: fichierUniqueSortie
        ? { input: resolve(__dirname, 'atelier.html'), output: { inlineDynamicImports: true } }
        : { input: resolve(__dirname, 'index.html') },
      assetsInlineLimit: fichierUniqueSortie ? 100 * 1024 * 1024 : 4096,
      cssCodeSplit: false,
    },
    plugins: fichierUniqueSortie ? [fichierUnique(app)] : [],
  };
});

/**
 * Place le programme dans le fichier HTML et retire la balise de script externe.
 * @param {boolean} renommerEnIndex  en mode application, la page doit s'appeler index.html
 */
function fichierUnique(renommerEnIndex = false) {
  return {
    name: 'fichier-unique',
    enforce: 'post',
    generateBundle(_options, bundle) {
      const html = Object.values(bundle).find((f) => f.fileName.endsWith('.html'));
      if (!html) return;
      // Tauri cherche index.html à la racine du paquet.
      if (renommerEnIndex && html.fileName !== 'index.html') {
        html.fileName = 'index.html';
      }
      const js = Object.values(bundle).filter((f) => f.type === 'chunk');
      const css = Object.values(bundle).filter((f) => f.fileName.endsWith('.css'));

      let contenu = String(html.source);
      for (const c of css) {
        contenu = contenu.replace(
          new RegExp(`<link[^>]*href="[^"]*${escapeRe(c.fileName)}"[^>]*>`),
          `<style>\n${c.source}\n</style>`
        );
      }
      for (const j of js) {
        contenu = contenu.replace(
          new RegExp(`<script[^>]*src="[^"]*${escapeRe(j.fileName)}"[^>]*></script>`),
          `<script type="module">\n${j.code}\n</script>`
        );
      }
      html.source = contenu;
      // Les fichiers séparés ne servent plus : on les retire du paquet.
      for (const f of [...css, ...js]) delete bundle[f.fileName];
    },

    /**
     * En mode application, tout ce qui n'est pas cité par la page est superflu.
     * Sans ce nettoyage, `public/` recopie le modèle de voix (63 Mo) dans l'APK.
     */
    closeBundle() {
      if (!renommerEnIndex) return;
      const dossier = resolve(__dirname, 'dist-app');
      const page = join(dossier, 'index.html');
      let contenu;
      try {
        contenu = readFileSync(page, 'utf8');
      } catch {
        return;
      }
      // Le programme est cousu dans la page : seule compte une référence
      // explicite (src=, href=, url(...)). Une simple chaîne de caractères
      // dans le code n'est pas un fichier chargé.
      const cite = (nom) => new RegExp(`(src|href)="[^"]*${nom.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')}"|url\\([^)]*${nom.replace(/[.*+?^${}()|[\]\\]/g, '\\$&')}[^)]*\\)`).test(contenu);
      const parcourir = (d) => {
        for (const e of readdirSync(d)) {
          const p = join(d, e);
          if (statSync(p).isDirectory()) {
            parcourir(p);
            continue;
          }
          if (p === page || cite(e)) continue;
          rmSync(p);
        }
      };
      parcourir(dossier);
    },
  };
}

const escapeRe = (s) => s.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
