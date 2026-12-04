// vite.config.js — deux sorties :
//   index   : l'application de mesure de la Phase 1 (inchangée)
//   atelier : l'écran de travail de la Phase 2
// La sortie de l'atelier est un fichier UNIQUE (tout le code est cousu dedans),
// pour qu'il s'ouvre d'un double-clic, sans serveur et sans rien installer.
import { defineConfig } from 'vite';
import { resolve } from 'node:path';

export default defineConfig(({ mode }) => {
  const atelier = mode === 'atelier';
  return {
    base: './',
    publicDir: atelier ? false : 'public',
    build: {
      outDir: atelier ? 'dist-atelier' : 'dist',
      emptyOutDir: true,
      target: 'es2022',
      // Un seul fichier : pas d'importations séparées, pas de chemins à retrouver.
      rollupOptions: atelier
        ? { input: resolve(__dirname, 'atelier.html'), output: { inlineDynamicImports: true } }
        : { input: resolve(__dirname, 'index.html') },
      assetsInlineLimit: atelier ? 100 * 1024 * 1024 : 4096,
      cssCodeSplit: false,
    },
    plugins: atelier ? [fichierUnique()] : [],
  };
});

/** Place le programme dans le fichier HTML et retire la balise de script externe. */
function fichierUnique() {
  return {
    name: 'fichier-unique',
    enforce: 'post',
    generateBundle(_options, bundle) {
      const html = Object.values(bundle).find((f) => f.fileName.endsWith('.html'));
      if (!html) return;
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
  };
}

const escapeRe = (s) => s.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');
