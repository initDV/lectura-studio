// GÉNÉRÉ par lectura/tools/characters.py — ne pas éditer à la main.
// Source : lectura/characters/, copie du catalogue initDV/Lectura v1.1.6
// (licence MIT). Régénérer après tout changement de ces fichiers.
package io.github.initdv.lectura


object CataloguePersonnages {
    /** Ordre du menu, tel que characters/index.json. */
    val ordre: List<String> = listOf("aicha", "charlotte", "doriane", "monique", "prisca", "robot_lectura", "robot_rouge")

    /** Dessins SVG, une entrée par personnage. */
    val svg: Map<String, String> = mapOf(
        "aicha" to """
<svg xmlns="http://www.w3.org/2000/svg" id="lectura-char" viewBox="-101 -32 202 288" role="img" aria-labelledby="aicha-title aicha-desc">
  <title id="aicha-title">Aïcha</title>
  <desc id="aicha-desc">Aïcha, avec ses tresses cuivrées, ses lunettes et son casque turquoise. Personnage articulé de Lectura (PWA).</desc>
  <defs>
    <g id="handL">
      <path d="M-3.1 -3.2 L3.1 -3.2 L3.2 0.4 L-3.2 0.4 Z" fill="#57408a" />
      <path d="M-2.4 0 Q-3.1 4 -2.9 7.8 L2.7 7.6 Q3 4 2.2 0 Z" fill="#8a5a3c" />
      <path d="M0.6 0 Q1.2 4 0.9 7.7 L2.7 7.6 Q3 4 2.2 0 Z" fill="#000" opacity="0.12" />
      <g fill="none" stroke-linecap="round">
        <path d="M0.1 7.8 Q-0.1 10.4 1.3 11.8" stroke="#5f3b26" stroke-width="2.9" />
        <path d="M0.1 7.8 Q-0.1 10.4 1.3 11.8" stroke="#7a4d32" stroke-width="2.4" />
        <path d="M-0.5 7.8 Q-0.6 11.4 1.5 13" stroke="#5f3b26" stroke-width="3.1" />
        <path d="M-0.5 7.8 Q-0.6 11.4 1.5 13" stroke="#80513a" stroke-width="2.6" />
        <path d="M-1 7.8 Q-1.1 12.2 1.4 14.4" stroke="#5f3b26" stroke-width="3.2" />
        <path d="M-1 7.8 Q-1.1 12.2 1.4 14.4" stroke="#8a5a3c" stroke-width="2.7" />
        <path d="M-1.5 7.6 Q-1.7 11.4 0.5 13.2" stroke="#5f3b26" stroke-width="3.3" />
        <path d="M-1.5 7.6 Q-1.7 11.4 0.5 13.2" stroke="#8f5f40" stroke-width="2.8" />
        <path d="M-2.8 9.6 L-0.7 9.7 M-2.5 11.5 L-0.6 11.8" stroke="#5f3b26" stroke-width="0.3" opacity="0.8" />
        <path d="M-2.3 8.6 L-2.1 9.2 M-2.9 10.5 L-2.6 11" stroke="#fff" stroke-width="0.3" opacity="0.3" />
        <path d="M0.5 2 Q0.9 5.4 1 8.2" stroke="#5f3b26" stroke-width="3" />
        <path d="M0.5 2 Q0.9 5.4 1 8.2" stroke="#9a6648" stroke-width="2.5" />
      </g>
      <ellipse cx="1" cy="8.5" rx="0.9" ry="0.7" fill="#d2a584" opacity="0.85" />
      <ellipse cx="1.3" cy="3.4" rx="1.5" ry="3" fill="#b07650" opacity="0.4" />
    </g>
    <clipPath id="cadre-iris-l">
      <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-4.6 2.2 -7 2.2 Q-9.6 1.6 -10.6 -1.6 Z" fill="#fff" id="limite-l" />
    </clipPath>
    <clipPath id="cadre-iris-r">
      <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-4.6 2.2 -7 2.2 Q-9.6 1.6 -10.6 -1.6 Z" fill="#fff" id="limite-r" />
    </clipPath>
    <clipPath id="clip-bouche">
      <path id="bord-bouche" />
    </clipPath>
  </defs>
  <g id="aicha-sol" fill="#090718" display="none" aria-hidden="true">
    <ellipse id="ombre-appui" cy="232" rx="35" ry="3.1" opacity="0.53" />
    <ellipse id="ombre-chaussure-l" ry="1.35" />
    <ellipse id="ombre-chaussure-r" ry="1.35" />
  </g>
  <g id="pantalon">
    <path d="M-17 72 Q-26 82 -28 100 Q-27 120 -21 139 Q-18.5 152 -19.5 162 Q-22 180 -19 200 Q-16.5 212 -15 220 L-5 220 Q-4 204 -4.6 188 Q-5 168 -3.6 148 Q-3 136 -3 130 Q-1.5 118 0 108 Q1.5 118 3 130 Q3 136 3.6 148 Q5 168 4.6 188 Q4 204 5 220 L15 220 Q16.5 212 19 200 Q22 180 19.5 162 Q18.5 152 21 139 Q27 120 28 100 Q26 82 17 72 Z" fill="#3a3f4b" />
    <path d="M0 108 Q1.5 118 3 130 Q3 136 3.6 148 Q5 168 4.6 188 Q4 204 5 220 L15 220 Q16.5 212 19 200 Q22 180 19.5 162 Q18.5 152 21 139 Q27 120 28 100 Q26 82 17 72 L0 72 Z" fill="#000" opacity="0.1" />
    <path d="M-25 92 Q-26.5 102 -24.5 114 M25 92 Q26.5 102 24.5 114" fill="none" stroke="#5a6272" stroke-width="1.4" stroke-linecap="round" opacity="0.7" />
    <path d="M-17.5 170 Q-19.5 184 -17.5 198 M17.5 170 Q19.5 184 17.5 198" fill="none" stroke="#5a6272" stroke-width="1.2" stroke-linecap="round" opacity="0.45" />
    <path d="M0 108 L0 120" stroke="#2a2e38" stroke-width="0.8" />
    <path d="M-17 70 L17 70 L17 74 L-17 74 Z" fill="#57408a" />
    <path d="M-17 72 L17 72 L21.4 78 L-21.4 78 Z" fill="#5b6475" />
    <path d="M-21.4 78 L21.4 78" stroke="#4fd8e8" stroke-width="1.2" stroke-linecap="round" />
    <path d="M-21.4 78 L21.4 78 L22.7 80.5 L-22.7 80.5 Z" fill="#000" opacity="0.2" />
    <path d="M-1.5 78 Q-3 83 -3.5 88 M1.5 78 Q3 83 3.5 88" fill="none" stroke="#e8e4da" stroke-width="0.8" stroke-linecap="round" />
    <path d="M-27.5 104 Q-27 120 -20.8 139 Q-18 152 -19 162 Q-21.5 180 -18.5 200 Q-16 212 -14.5 216" fill="none" stroke="#4fd8e8" stroke-width="1.2" stroke-linecap="round" />
    <path d="M-18.5 159 Q-12 163 -6.5 159" fill="none" stroke="#2a2e38" stroke-width="1" stroke-linecap="round" />
    <g id="liseres-r" transform="scale(-1 1)">
      <path d="M-27.5 104 Q-27 120 -20.8 139 Q-18 152 -19 162 Q-21.5 180 -18.5 200 Q-16 212 -14.5 216" fill="none" stroke="#4fd8e8" stroke-width="1.2" stroke-linecap="round" />
      <path d="M-18.5 159 Q-12 163 -6.5 159" fill="none" stroke="#2a2e38" stroke-width="1" stroke-linecap="round" />
    </g>
  </g>
  <g id="chaussure-l">
    <rect x="-16.5" y="212" width="12.5" height="8" rx="2" fill="#2a2e38" />
    <rect x="-19" y="220" width="17" height="11" rx="5" fill="#dfe3ea" />
    <rect x="-19" y="228" width="17" height="3" rx="1.5" fill="#4fd8e8" />
    <path d="M-12 223 L-7 223 M-12 226 L-7 226" stroke="#9aa3b2" stroke-width="0.8" />
  </g>
  <g id="chaussure-r">
    <g id="sneaker-r" transform="scale(-1 1)">
      <rect x="-16.5" y="212" width="12.5" height="8" rx="2" fill="#2a2e38" />
      <rect x="-19" y="220" width="17" height="11" rx="5" fill="#dfe3ea" />
      <rect x="-19" y="228" width="17" height="3" rx="1.5" fill="#4fd8e8" />
      <path d="M-12 223 L-7 223 M-12 226 L-7 226" stroke="#9aa3b2" stroke-width="0.8" />
    </g>
  </g>
  <g id="bassin">
    <g id="buste">
      <path d="M-5.6 9 L5.6 9 Q5.4 17 6.4 22 Q8 26 12 29 L-12 29 Q-8 26 -6.4 22 Q-5.4 17 -5.6 9 Z" fill="#8a5a3c" id="cou" />
      <path id="cou-ombre" fill="#4f2e21" opacity="0.22" d="M-5.6 10 L5.6 10 Q5.4 17 6 20.7 Q1.1 19.1 -6.2 24 Q-5.6 18 -5.6 10Z" />
      <g id="bras-l" transform="">
        <path d="M-17.9 36.31 Q-18.25 54.28 -24.45 71.14 Q-25.9 86.4 -29.6 102.03 L-36.6 101.37 Q-38.4 86.4 -35.35 69.89 Q-35.25 51.65 -28.5 33.5 Q-22.8 29 -17.9 36.31 Z" fill="#6b4fa0" />
        <path d="M-17.9 36.31 Q-18.25 54.28 -24.45 71.14 Q-25.9 86.4 -29.6 102.03 L-27.2 102.22 Q-23.8 86.4 -22.1 70.67 Q-16.25 53.41 -15.5 36.75 Z" fill="#000" opacity="0.14" />
        <ellipse cx="-25" cy="40" rx="2.65" ry="5.5" fill="#fff" opacity="0.08" transform="rotate(20 -25 40)" />
        <path d="M-34.1 67.87 Q-30.8 69.45 -26.6 68.92 M-33.7 70.93 Q-30.65 72.22 -26.5 71.27" fill="none" stroke="#57408a" stroke-width="0.6" stroke-linecap="round" opacity="0.9" />
        <g id="poignet-l" transform="translate(-33.1 101.7) rotate(7.1)">
          <use id="profil-l" href="#handL" />
          <g id="paume-l" opacity="0">
          <ellipse id="ombre-main-l" cx="0.28" cy="9.65" rx="4.25" ry="3.75" fill="#130d18" opacity="0" />
            <path id="pouce-l" fill="none" stroke="#8a5a3c" stroke-width="2.7" stroke-linecap="round" />
            <path id="doigt-l-0" fill="none" stroke="#936145" stroke-linecap="round" stroke-width="1.75" />
            <path id="doigt-l-1" fill="none" stroke="#936145" stroke-linecap="round" stroke-width="1.95" />
            <path id="doigt-l-2" fill="none" stroke="#936145" stroke-linecap="round" stroke-width="1.95" />
            <path id="doigt-l-3" fill="none" stroke="#936145" stroke-linecap="round" stroke-width="1.65" />
            <path id="main-l" d="M-2.8 -1 Q-3.65 1 -4 5.8 Q-3.9 8.4 -.6 9.3 Q3.4 8.9 4.05 6.3 Q4.9 4 3.3 2 L2.15 -.65 Z" fill="#8a5a3c" />
            <path id="lignes-l" d="M-2.8 4.3 Q0 3.2 2.2 4.1 M.1 7.1 Q1.7 5.5 2.95 4.8" fill="none" stroke="#663f2c" stroke-width="0.3" stroke-linecap="round" opacity="0.75" />
            <path id="manche-l" d="M-3.1 -3.1 L3.1 -3.1 L3.3 .35 L-3.3 .35 Z" fill="#57408a" />
          </g>
        </g>
      </g>
      <g id="bras-r" transform="scale(-1 1)">
        <path d="M-17.9 36.31 Q-18.25 54.28 -24.45 71.14 Q-25.9 86.4 -29.6 102.03 L-36.6 101.37 Q-38.4 86.4 -35.35 69.89 Q-35.25 51.65 -28.5 33.5 Q-22.8 29 -17.9 36.31 Z" fill="#6b4fa0" />
        <path d="M-17.9 36.31 Q-18.25 54.28 -24.45 71.14 Q-25.9 86.4 -29.6 102.03 L-27.2 102.22 Q-23.8 86.4 -22.1 70.67 Q-16.25 53.41 -15.5 36.75 Z" fill="#000" opacity="0.14" />
        <ellipse cx="-25" cy="40" rx="2.65" ry="5.5" fill="#fff" opacity="0.08" transform="rotate(20 -25 40)" />
        <path d="M-34.1 67.87 Q-30.8 69.45 -26.6 68.92 M-33.7 70.93 Q-30.65 72.22 -26.5 71.27" fill="none" stroke="#57408a" stroke-width="0.6" stroke-linecap="round" opacity="0.9" />
        <g id="poignet-r" transform="translate(-33.1 101.7) rotate(7.1)">
          <use id="profil-r" href="#handL" />
          <g id="paume-r" opacity="0">
          <ellipse id="ombre-main-r" cx="0.28" cy="9.65" rx="4.25" ry="3.75" fill="#130d18" opacity="0" />
            <path id="pouce-r" fill="none" stroke="#8a5a3c" stroke-width="2.7" stroke-linecap="round" />
            <path id="doigt-r-0" fill="none" stroke="#936145" stroke-linecap="round" stroke-width="1.75" />
            <path id="doigt-r-1" fill="none" stroke="#936145" stroke-linecap="round" stroke-width="1.95" />
            <path id="doigt-r-2" fill="none" stroke="#936145" stroke-linecap="round" stroke-width="1.95" />
            <path id="doigt-r-3" fill="none" stroke="#936145" stroke-linecap="round" stroke-width="1.65" />
            <path id="main-r" d="M-2.8 -1 Q-3.65 1 -4 5.8 Q-3.9 8.4 -.6 9.3 Q3.4 8.9 4.05 6.3 Q4.9 4 3.3 2 L2.15 -.65 Z" fill="#8a5a3c" />
            <path id="lignes-r" d="M-2.8 4.3 Q0 3.2 2.2 4.1 M.1 7.1 Q1.7 5.5 2.95 4.8" fill="none" stroke="#663f2c" stroke-width="0.3" stroke-linecap="round" opacity="0.75" />
            <path id="manche-r" d="M-3.1 -3.1 L3.1 -3.1 L3.3 .35 L-3.3 .35 Z" fill="#57408a" />
          </g>
        </g>
      </g>
      <g id="sweat">
        <path d="M-11 28 Q-22 29 -23 35 Q-22 41 -20.6 44 Q-21.8 50 -17.8 57 Q-15.5 63 -15 66 Q-15.5 69 -17 72 L17 72 Q15.5 69 15 66 Q15.5 63 17.8 57 Q21.8 50 20.6 44 Q22 41 23 35 Q22 29 11 28 L7 27 Q0 31 -7 27 Z" fill="#6b4fa0" />
        <path d="M2 28 Q22 29 23 35 Q22 41 20.6 44 Q21.8 50 17.8 57 Q15.5 63 15 66 Q15.5 69 17 72 L2 72 Z" fill="#000" opacity="0.1" />
        <path d="M-8 31.5 Q-15 31 -21.5 34.5 M8 31.5 Q15 31 21.5 34.5" fill="none" stroke="#fff" stroke-width="1" stroke-linecap="round" opacity="0.08" />
        <g>
          <ellipse cx="-11" cy="40" rx="8.5" ry="5.5" fill="#fff" opacity="0.08" />
          <ellipse cx="-11.5" cy="41.5" rx="4.8" ry="2.8" fill="#fff" opacity="0.1" />
          <path d="M-4 47 Q-5 56 -11 57.5 Q-18 56.5 -19.8 49 Q-12 53.5 -4 47 Z" fill="#1a0f33" opacity="0.12" />
          <path d="M-4.4 50 Q-6 56.2 -11 57.4 Q-16 56.4 -18.6 51.5 Q-11 55 -4.4 50 Z" fill="#1a0f33" opacity="0.12" />
          <path d="M-3.5 53 Q-10 59 -19 54.5" fill="none" stroke="#1a0f33" stroke-width="2.2" stroke-linecap="round" opacity="0.2" />
          <ellipse cx="-3.4" cy="46" rx="1.6" ry="8" fill="#000" opacity="0.12" />
          <ellipse cx="-19.8" cy="47" rx="1.8" ry="6" fill="#000" opacity="0.1" />
          <path d="M-20 47 Q-16 46.5 -13.5 46 M-20 51 Q-16 50 -13 48 M-17 38 Q-15 41 -13.5 44" fill="none" stroke="#57408a" stroke-width="0.6" stroke-linecap="round" opacity="0.7" />
        </g>
        <g transform="scale(-1,1)">
          <ellipse cx="-11" cy="40" rx="8.5" ry="5.5" fill="#fff" opacity="0.08" />
          <ellipse cx="-11.5" cy="41.5" rx="4.8" ry="2.8" fill="#fff" opacity="0.1" />
          <path d="M-4 47 Q-5 56 -11 57.5 Q-18 56.5 -19.8 49 Q-12 53.5 -4 47 Z" fill="#1a0f33" opacity="0.12" />
          <path d="M-4.4 50 Q-6 56.2 -11 57.4 Q-16 56.4 -18.6 51.5 Q-11 55 -4.4 50 Z" fill="#1a0f33" opacity="0.12" />
          <path d="M-3.5 53 Q-10 59 -19 54.5" fill="none" stroke="#1a0f33" stroke-width="2.2" stroke-linecap="round" opacity="0.2" />
          <ellipse cx="-3.4" cy="46" rx="1.6" ry="8" fill="#000" opacity="0.12" />
          <ellipse cx="-19.8" cy="47" rx="1.8" ry="6" fill="#000" opacity="0.1" />
          <path d="M-20 47 Q-16 46.5 -13.5 46 M-20 51 Q-16 50 -13 48 M-17 38 Q-15 41 -13.5 44" fill="none" stroke="#57408a" stroke-width="0.6" stroke-linecap="round" opacity="0.7" />
        </g>
        <path d="M-8.5 27.5 Q0 37 8.5 27.5 Q0 32 -8.5 27.5 Z" fill="#57408a" stroke="#57408a" stroke-width="2.5" stroke-linejoin="round" />
        <path d="M-2.6 33 L-3 49 M2.6 33 L3 49" stroke="#e8e4da" stroke-width="0.8" stroke-linecap="round" id="cordons" />
        <circle cx="-3" cy="49.5" r="0.9" fill="#e8e4da" id="embout-l" />
        <circle cx="3" cy="49.5" r="0.9" fill="#e8e4da" id="embout-r" />
        <path d="M-9 61 L9 61 L11 67 L-11 67 Z" fill="#57408a" />
        <path d="M-16.8 68 L16.8 68 L17 72 L-17 72 Z" fill="#57408a" />
        <path d="M-19 58 Q-16.5 60 -15.8 64 M19 58 Q16.5 60 15.8 64" fill="none" stroke="#57408a" stroke-width="1" stroke-linecap="round" />
      </g>
      <g id="tete">
        <path d="M-15 -4 Q-18 -19 0 -19.5 Q18 -19 15 -4 Q16.9 7 16.9 16.1 Q16.4 20.8 12.2 21.6 Q10.4 17.9 8.7 16.35 Q4.1 14.65 0 14.5 Q-4.1 14.75 -8.7 16.35 Q-10.8 18.25 -12.1 21.25 Q-16.4 20.45 -16.8 16.0 Q-16.9 7 -15 -4Z" fill="#6e2610" />
        <g id="tresses-l" transform="">
          <g id="tresse-l-0" fill="none" stroke-dasharray="2.4 .7">
            <g stroke="#6e2610" stroke-width="3.8">
              <path d="M-10 -12 Q-16 4 -15 22 Q-15 32 -14 42" />
            </g>
            <g stroke="#a63f19" stroke-width="3">
              <path d="M-10 -12 Q-16 4 -15 22 Q-15 32 -14 42" />
            </g>
            <g stroke="#e07a3a" stroke-width="0.9" stroke-dashoffset="1.2">
              <path d="M-10.6 -12 Q-16.6 4 -15.6 22 Q-15.6 32 -14.6 42" />
            </g>
            <circle cx="-14" cy="43.5" r="1.2" fill="#4fd8e8" />
          </g>
          <g id="tresse-l-1" fill="none" stroke-dasharray="2.4 .7">
            <g stroke="#6e2610" stroke-width="3.8">
              <path d="M-12 -8 Q-18 6 -18 22 Q-19 32 -18 40" />
            </g>
            <g stroke="#a63f19" stroke-width="3">
              <path d="M-12 -8 Q-18 6 -18 22 Q-19 32 -18 40" />
            </g>
            <g stroke="#e07a3a" stroke-width="0.9" stroke-dashoffset="1.2">
              <path d="M-12.6 -8 Q-18.6 6 -18.6 22 Q-19.6 32 -18.6 40" />
            </g>
            <circle cx="-18" cy="41.5" r="1.2" fill="#4fd8e8" />
          </g>
          <g id="tresse-l-2" fill="none" stroke-dasharray="2.4 .7">
            <g stroke="#6e2610" stroke-width="3.8">
              <path d="M-13.5 -3 Q-20 8 -21 22 Q-22 30 -22 37" />
            </g>
            <g stroke="#a63f19" stroke-width="3">
              <path d="M-13.5 -3 Q-20 8 -21 22 Q-22 30 -22 37" />
            </g>
            <g stroke="#e07a3a" stroke-width="0.9" stroke-dashoffset="1.2">
              <path d="M-14.1 -3 Q-20.6 8 -21.6 22 Q-22.6 30 -22.6 37" />
            </g>
            <circle cx="-22" cy="38.5" r="1.2" fill="#4fd8e8" />
          </g>
        </g>
        <g id="tresses-r" transform="scale(-1 1)">
          <g id="tresse-r-0" fill="none" stroke-dasharray="2.4 .7">
            <g stroke="#6e2610" stroke-width="3.8">
              <path d="M-10 -12 Q-16 4 -15 22 Q-15 32 -14 42" />
            </g>
            <g stroke="#a63f19" stroke-width="3">
              <path d="M-10 -12 Q-16 4 -15 22 Q-15 32 -14 42" />
            </g>
            <g stroke="#e07a3a" stroke-width="0.9" stroke-dashoffset="1.2">
              <path d="M-10.6 -12 Q-16.6 4 -15.6 22 Q-15.6 32 -14.6 42" />
            </g>
            <circle cx="-14" cy="43.5" r="1.2" fill="#4fd8e8" />
          </g>
          <g id="tresse-r-1" fill="none" stroke-dasharray="2.4 .7">
            <g stroke="#6e2610" stroke-width="3.8">
              <path d="M-12 -8 Q-18 6 -18 22 Q-19 32 -18 40" />
            </g>
            <g stroke="#a63f19" stroke-width="3">
              <path d="M-12 -8 Q-18 6 -18 22 Q-19 32 -18 40" />
            </g>
            <g stroke="#e07a3a" stroke-width="0.9" stroke-dashoffset="1.2">
              <path d="M-12.6 -8 Q-18.6 6 -18.6 22 Q-19.6 32 -18.6 40" />
            </g>
            <circle cx="-18" cy="41.5" r="1.2" fill="#4fd8e8" />
          </g>
          <g id="tresse-r-2" fill="none" stroke-dasharray="2.4 .7">
            <g stroke="#6e2610" stroke-width="3.8">
              <path d="M-13.5 -3 Q-20 8 -21 22 Q-22 30 -22 37" />
            </g>
            <g stroke="#a63f19" stroke-width="3">
              <path d="M-13.5 -3 Q-20 8 -21 22 Q-22 30 -22 37" />
            </g>
            <g stroke="#e07a3a" stroke-width="0.9" stroke-dashoffset="1.2">
              <path d="M-14.1 -3 Q-20.6 8 -21.6 22 Q-22.6 30 -22.6 37" />
            </g>
            <circle cx="-22" cy="38.5" r="1.2" fill="#4fd8e8" />
          </g>
        </g>
        <ellipse cx="-12.6" cy="2" rx="1.8" ry="3" fill="#8a5a3c" />
        <ellipse cx="12.6" cy="2" rx="1.8" ry="3" fill="#8a5a3c" />
        <path d="M-12.5 -4 Q-12.7 3 -10.5 8.5 Q-8.3 13.5 -4.2 16 Q-2 17.2 0 17.2 Q2 17.2 4.2 16 Q8.3 13.5 10.5 8.5 Q12.7 3 12.5 -4 Q12.3 -16.5 0 -17 Q-12.3 -16.5 -12.5 -4 Z" fill="#8a5a3c" id="visage-peau" />
        <path d="M3 -16.5 Q12.3 -16 12.5 -4 Q12.7 3 10.5 8.5 Q8.3 13.5 4.2 16 Q2 17.2 0 17.2 Q6 8 4 -2 Z" fill="#000" opacity="0.07" id="visage-ombre" />
        <g id="plan-visage">
          <g id="joues">
            <path d="M-10 4 Q-8.3 9 -4.6 12.8 M10 4 Q8.3 9 4.6 12.8" fill="none" stroke="#5f3b26" stroke-width="1.2" stroke-linecap="round" opacity="0.18" />
            <ellipse cx="-7.2" cy="5.8" rx="2.4" ry="1.3" fill="#d0606a" opacity="0.16" />
            <ellipse cx="7.2" cy="5.8" rx="2.4" ry="1.3" fill="#d0606a" opacity="0.16" />
          </g>
          <g id="front" opacity="0" fill="none" stroke="#613d2a" stroke-width="0.33" stroke-linecap="round">
            <path id="pli-front-haut" d="M-3.8 -10.7 Q-.5 -11.64 3.94 -11.12" />
            <path id="pli-front-bas" d="M-3.3 -9.87 Q-.5 -10.61 3.55 -10.19" />
          </g>
          <path id="pli-concentration" d="M-.6 -9.4 Q-1.55 -8.3 -1.15 -7.4 M.58 -9.35 Q1.32 -8.82 1.13 -7.85" fill="none" stroke="#613d2a" stroke-width="0.31" stroke-linecap="round" opacity="0" />
          <g id="oeil-l" transform="">
            <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-4.6 2.2 -7 2.2 Q-9.6 1.6 -10.6 -1.6 Z" fill="#fff" id="blanc-l" />
            <g id="masque-iris-l" clip-path="url(#cadre-iris-l)">
              <g id="iris-l">
                <circle cx="-6.2" cy="-1.4" r="2.3" fill="#6b4226" />
                <ellipse cx="-6.2" cy="-0.2" rx="1.6" ry="1.1" fill="#a8733c" opacity="0.65" />
                <circle cx="-6.2" cy="-1.4" r="2.3" fill="none" stroke="#3a2012" stroke-width="0.5" />
                <circle cx="-6.2" cy="-1.4" r="0.9" fill="#000" />
                <circle cx="-5.4" cy="-2.4" r="0.8" fill="#fff" />
                <circle cx="-7.1" cy="-0.5" r="0.4" fill="#fff" opacity="0.75" />
              </g>
            </g>
            <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-5 -3.4 -6.4 -3.6 Q-9 -3.6 -10.6 -1.6 Z" fill="#000" opacity="0.14" id="ombre-paupiere-l" />
            <path d="M-10.9 -1.8 Q-8.6 -5.8 -5.8 -5.5 Q-3.2 -5.2 -2.2 -0.4" fill="none" stroke="#1f1410" stroke-width="1.4" stroke-linecap="round" id="paupiere-haute-l" />
            <path d="M-10.9 -1.8 L-11.9 -2.5" stroke="#1f1410" stroke-width="0.9" stroke-linecap="round" id="cil-l" />
            <path d="M-9.8 -0.4 Q-7 2.6 -3.4 0.6" fill="none" stroke="#6f4630" stroke-width="0.45" id="paupiere-basse-l" />
          </g>
          <g id="arcade-l" transform="">
            <path id="sourcil-l" d="M-12 -9 Q-7.2 -12 -2.2 -9.4" fill="none" stroke="#8a3216" stroke-width="1.1" stroke-linecap="round" />
          </g>
          <g id="oeil-r" transform="scale(-1 1)">
            <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-4.6 2.2 -7 2.2 Q-9.6 1.6 -10.6 -1.6 Z" fill="#fff" id="blanc-r" />
            <g id="masque-iris-r" clip-path="url(#cadre-iris-r)">
              <g id="iris-r">
                <circle cx="-6.2" cy="-1.4" r="2.3" fill="#6b4226" />
                <ellipse cx="-6.2" cy="-0.2" rx="1.6" ry="1.1" fill="#a8733c" opacity="0.65" />
                <circle cx="-6.2" cy="-1.4" r="2.3" fill="none" stroke="#3a2012" stroke-width="0.5" />
                <circle cx="-6.2" cy="-1.4" r="0.9" fill="#000" />
                <circle cx="-5.4" cy="-2.4" r="0.8" fill="#fff" />
                <circle cx="-7.1" cy="-0.5" r="0.4" fill="#fff" opacity="0.75" />
              </g>
            </g>
            <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-5 -3.4 -6.4 -3.6 Q-9 -3.6 -10.6 -1.6 Z" fill="#000" opacity="0.14" id="ombre-paupiere-r" />
            <path d="M-10.9 -1.8 Q-8.6 -5.8 -5.8 -5.5 Q-3.2 -5.2 -2.2 -0.4" fill="none" stroke="#1f1410" stroke-width="1.4" stroke-linecap="round" id="paupiere-haute-r" />
            <path d="M-10.9 -1.8 L-11.9 -2.5" stroke="#1f1410" stroke-width="0.9" stroke-linecap="round" id="cil-r" />
            <path d="M-9.8 -0.4 Q-7 2.6 -3.4 0.6" fill="none" stroke="#6f4630" stroke-width="0.45" id="paupiere-basse-r" />
          </g>
          <g id="arcade-r" transform="scale(-1 1)">
            <path id="sourcil-r" d="M-12 -9 Q-7.2 -12 -2.2 -9.4" fill="none" stroke="#8a3216" stroke-width="1.1" stroke-linecap="round" />
          </g>
          <g id="lunettes">
            <rect x="-12.4" y="-6.8" width="10.8" height="10.8" rx="4.4" fill="#4fd8e8" fill-opacity="0.1" stroke="#3a2a5c" stroke-width="1.1" />
            <rect x="1.6" y="-6.8" width="10.8" height="10.8" rx="4.4" fill="#4fd8e8" fill-opacity="0.1" stroke="#3a2a5c" stroke-width="1.1" />
            <path d="M-10.4 -4.6 L-8.6 -5.8 M3.4 -4.6 L5.2 -5.8" fill="none" stroke="#fff" stroke-width="0.6" stroke-linecap="round" opacity="0.7" />
            <path d="M-1.6 -2.4 Q0 -3.8 1.6 -2.4 M-12.4 -2 L-13.8 -1.6 M12.4 -2 L13.8 -1.6" fill="none" stroke="#3a2a5c" stroke-width="1.1" stroke-linecap="round" />
          </g>
          <g id="nez">
            <path d="M-1.2 1.4 Q-1.6 3.4 -1.9 5" fill="none" stroke="#5f3b26" stroke-width="0.45" stroke-linecap="round" opacity="0.55" />
            <ellipse cx="0" cy="5.6" rx="1.5" ry="1.1" fill="#fff" opacity="0.14" />
            <path d="M-1.3 6 Q-2.6 6 -2.5 7 Q-2.2 7.5 -1.6 7.3 M1.3 6 Q2.6 6 2.5 7 Q2.2 7.5 1.6 7.3" fill="none" stroke="#5f3b26" stroke-width="0.5" stroke-linecap="round" />
            <ellipse cx="-0.95" cy="7" rx="0.55" ry="0.35" fill="#3a2214" />
            <ellipse cx="0.95" cy="7" rx="0.55" ry="0.35" fill="#3a2214" />
          </g>
          <g id="levres-repos">
            <path d="M-4.8 10.9 Q-3 10 -1.3 10.2 Q0 9.8 1.3 10.2 Q3 10 4.8 10.9 Q2.5 11.3 0 11.2 Q-2.5 11.3 -4.8 10.9 Z" fill="#a8405a" />
            <path d="M-4.6 11 Q0 11.6 4.6 11 Q3.6 13.3 0 13.4 Q-3.6 13.3 -4.6 11 Z" fill="#c85d70" />
            <ellipse cx="0" cy="12.2" rx="1.6" ry="0.4" fill="#fff" opacity="0.3" />
            <path d="M-5 10.9 Q0 11.8 5 10.9" fill="none" stroke="#6a2434" stroke-width="0.4" stroke-linecap="round" />
            <path d="M-5.2 10.6 Q-5.7 10.2 -5.9 9.8 M5.2 10.6 Q5.7 10.2 5.9 9.8" fill="none" stroke="#7a4a3a" stroke-width="0.35" stroke-linecap="round" opacity="0.6" />
            <ellipse cx="0" cy="14.4" rx="2.4" ry="0.45" fill="#5f3b26" opacity="0.18" />
          </g>
          <g id="bouche" opacity="0">
            <path id="levre-haute" fill="#a8405a" />
            <path id="levre-basse" fill="#c85d70" />
            <path id="cavite" fill="#421d2e" stroke="#6a2434" stroke-width="0.26" />
            <g id="interieur" clip-path="url(#clip-bouche)">
              <path id="dents" fill="#fbede6" />
              <path id="langue" fill="#ba566f" />
            </g>
            <path id="reflet-levre" stroke="#fae5db" stroke-width="0.29" opacity="0.34" fill="none" stroke-linecap="round" />
          </g>
        </g>
        <g id="cheveux-et-casque">
          <path d="M-12.8 -4 Q-12.3 -16.5 0 -17.5 Q12.3 -16.5 12.8 -4 Q10.5 -11 4 -13 Q0 -9 -3 -13 Q-10.5 -11 -12.8 -4 Z" fill="#a63f19" />
          <path d="M-12.8 -4 Q-10.5 -11 -3 -13 Q0 -9 4 -13 Q10.5 -11 12.8 -4 Q10 -9 4 -10.5 Q0 -7 -3 -10.5 Q-9.5 -9 -12.8 -4 Z" fill="#6e2610" opacity="0.5" />
          <path d="M-3 -13 Q0 -16 3 -13 M-8 -14 Q-5 -16.5 -2 -15.5 M2 -15.5 Q5 -16.5 8 -14" fill="none" stroke="#e07a3a" stroke-width="0.55" stroke-linecap="round" />
          <path d="M-14.6 -1 A14.6 17.5 0 0 1 14.6 -1" fill="none" stroke="#4fd8e8" stroke-width="1.8" stroke-linecap="round" />
          <ellipse cx="-14.2" cy="1" rx="3.2" ry="5.2" fill="#2fa9bd" />
          <ellipse cx="14.2" cy="1" rx="3.2" ry="5.2" fill="#2fa9bd" />
          <ellipse cx="-14.6" cy="1" rx="1.8" ry="3.2" fill="#4fd8e8" />
          <ellipse cx="14.6" cy="1" rx="1.8" ry="3.2" fill="#4fd8e8" />
        </g>
      </g>
    </g>
  </g>
</svg>

""",
        "charlotte" to """
<svg xmlns="http://www.w3.org/2000/svg" id="lectura-char" viewBox="-101 -32 202 288" role="img" aria-label="Charlotte">
  <title>Charlotte</title>
  <desc>Charlotte dans Lectura. Un style rétro : carré cuivré, béret, marinière, veste terracotta et pantalon évasé.</desc>
  <defs>
    <g id="handL">
      <path d="M-3.1 -3.2 L3.1 -3.2 L3.2 0.4 L-3.2 0.4 Z" fill="#a5533d" />
      <path d="M-2.4 0 Q-3.1 4 -2.9 7.8 L2.7 7.6 Q3 4 2.2 0 Z" fill="#d8a383" />
      <path d="M0.6 0 Q1.2 4 0.9 7.7 L2.7 7.6 Q3 4 2.2 0 Z" fill="#000" opacity="0.12" />
      <g fill="none" stroke-linecap="round">
        <path d="M0.1 7.8 Q-0.1 10.4 1.3 11.8" stroke="#9e624f" stroke-width="2.9" />
        <path d="M0.1 7.8 Q-0.1 10.4 1.3 11.8" stroke="#d8a383" stroke-width="2.4" />
        <path d="M-0.5 7.8 Q-0.6 11.4 1.5 13" stroke="#9e624f" stroke-width="3.1" />
        <path d="M-0.5 7.8 Q-0.6 11.4 1.5 13" stroke="#d8a383" stroke-width="2.6" />
        <path d="M-1 7.8 Q-1.1 12.2 1.4 14.4" stroke="#9e624f" stroke-width="3.2" />
        <path d="M-1 7.8 Q-1.1 12.2 1.4 14.4" stroke="#d8a383" stroke-width="2.7" />
        <path d="M-1.5 7.6 Q-1.7 11.4 0.5 13.2" stroke="#9e624f" stroke-width="3.3" />
        <path d="M-1.5 7.6 Q-1.7 11.4 0.5 13.2" stroke="#d8a383" stroke-width="2.8" />
        <path d="M-2.8 9.6 L-0.7 9.7 M-2.5 11.5 L-0.6 11.8" stroke="#9e624f" stroke-width="0.3" opacity="0.8" />
        <path d="M-2.3 8.6 L-2.1 9.2 M-2.9 10.5 L-2.6 11" stroke="#fff" stroke-width="0.3" opacity="0.3" />
        <path d="M0.5 2 Q0.9 5.4 1 8.2" stroke="#9e624f" stroke-width="3" />
        <path d="M0.5 2 Q0.9 5.4 1 8.2" stroke="#ebbda0" stroke-width="2.5" />
      </g>
      <ellipse cx="1" cy="8.5" rx="0.9" ry="0.7" fill="#ebbda0" opacity="0.85" />
      <ellipse cx="1.3" cy="3.4" rx="1.5" ry="3" fill="#ebbda0" opacity="0.4" />
    </g>
    <clipPath id="cadre-iris-l">
      <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-4.6 2.2 -7 2.2 Q-9.6 1.6 -10.6 -1.6 Z" fill="#fff" id="limite-l" />
    </clipPath>
    <clipPath id="cadre-iris-r">
      <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-4.6 2.2 -7 2.2 Q-9.6 1.6 -10.6 -1.6 Z" fill="#fff" id="limite-r" />
    </clipPath>
    <clipPath id="clip-bouche">
      <path id="bord-bouche" />
    </clipPath>
  </defs>
  <g id="aicha-sol" fill="#090718" display="none" aria-hidden="true">
    <ellipse id="ombre-appui" cy="232" rx="35" ry="3.1" opacity="0.53" />
    <ellipse id="ombre-chaussure-l" ry="1.35" />
    <ellipse id="ombre-chaussure-r" ry="1.35" />
  </g>
  <g id="pantalon">
    <path d="M-17.8 71 Q-25.2 81 -27.4 100 Q-27 120 -21.4 148 Q-19.1 165 -19.3 176 Q-20.4 198 -23 220 L-4.1 220 Q-2.6 200 -4.3 176 Q-4.8 161 -4.1 147 Q-3.9 124 0 108 Q3.9 124 4.1 147 Q4.8 161 4.3 176 Q2.6 200 4.1 220 L23 220 Q20.4 198 19.3 176 Q19.1 165 21.4 148 Q27 120 27.4 100 Q25.2 81 17.8 71Z" fill="#637454" />
    <path d="M0 73 L18 73 Q25 84 27 101 Q26 123 21.3 148 Q19 166 19.4 182 L23 220 L13.5 220 Q13.1 193 12.2 178 Q13.1 155 11.3 145 Q9.7 124 0 108Z" fill="#485643" />
    <path d="M-18.7 73 L18.7 73 L21.1 78.5 L-21.1 78.5Z" fill="#844d3b" />
    <path d="M-3.4 72.3 L3.4 72.3 L3.4 79.2 L-3.4 79.2Z M-2.5 75.5 L1.8 75.5" fill="none" stroke="#e1b47c" stroke-width=".95" />
    <path d="M-22.8 87 Q-19.9 88.4 -17.8 99 M22.8 87 Q19.9 88.4 17.8 99 M-12 98 Q-15.8 132 -11.9 164 Q-11.1 193 -13.3 213 M12 98 Q15.8 132 11.9 164 Q11.1 193 13.3 213" fill="none" stroke="#8d9b70" stroke-width=".9" stroke-linecap="round" />
    <path d="M-22.8 216.1 L-4 216.1 M22.8 216.1 L4 216.1" stroke="#404b38" stroke-width="1.15" />
    <g id="liseres-r" transform="scale(-1 1)" />
  </g>
  <g id="chaussure-l">
    <path d="M-16.6 215 L-5.4 215 L-5.2 220.7 Q-2.7 222.3 -2.4 226.8 L-2.7 230 L-18.8 230 L-19 226 Q-18.8 223.2 -16.7 220Z" fill="#895138" />
    <path d="M-17.8 224.1 Q-14 222 -10.9 222 Q-6.1 222 -3.7 225.1 L-4.1 228 L-18.3 228Z" fill="#b5764b" />
    <path d="M-18.8 228 L-2.5 228 L-3 231 L-18.6 231Z" fill="#58372c" />
    <path d="M-15.4 222 L-6.2 222" stroke="#d3a16e" stroke-width=".9" />
    <rect x="-11.9" y="221.2" width="2.8" height="1.6" rx=".45" fill="#f1c987" />
  </g>
  <g id="chaussure-r">
    <g transform="scale(-1 1)">
      <path d="M-16.6 215 L-5.4 215 L-5.2 220.7 Q-2.7 222.3 -2.4 226.8 L-2.7 230 L-18.8 230 L-19 226 Q-18.8 223.2 -16.7 220Z" fill="#895138" />
      <path d="M-17.8 224.1 Q-14 222 -10.9 222 Q-6.1 222 -3.7 225.1 L-4.1 228 L-18.3 228Z" fill="#b5764b" />
      <path d="M-18.8 228 L-2.5 228 L-3 231 L-18.6 231Z" fill="#58372c" />
      <path d="M-15.4 222 L-6.2 222" stroke="#d3a16e" stroke-width=".9" />
      <rect x="-11.9" y="221.2" width="2.8" height="1.6" rx=".45" fill="#f1c987" />
    </g>
  </g>
  <g id="bassin">
    <g id="buste">
      <path d="M-5.6 9 L5.6 9 Q5.4 17 6.4 22 Q8 26 12 29 L-12 29 Q-8 26 -6.4 22 Q-5.4 17 -5.6 9 Z" fill="#d8a383" id="cou" />
      <path id="cou-ombre" fill="#9e624f" opacity="0.22" d="M-5.6 10 L5.6 10 Q5.4 17 6 20.7 Q1.1 19.1 -6.2 24 Q-5.6 18 -5.6 10Z" />
      <g id="bras-l">
        <path d="M-17 35.1 Q-18.9 56.6 -24.4 71.7 Q-26.2 87.4 -29.1 103 L-36.7 101.9 Q-37.8 86.2 -34.9 70 Q-33.9 52.1 -28.9 34.6 Q-23 28.7 -17 35.1Z" fill="#d9744e" />
        <path d="M-17.2 35.6 Q-17.8 54.1 -23.7 70.9 Q-25 86.4 -29 101.9 L-31.3 101.8 Q-29.6 87.9 -27.8 71 Q-24 54.1 -22.1 34.6Z" fill="#ae5138" opacity=".58" />
        <ellipse cx="-25" cy="40" rx="2.65" ry="5.5" fill="#fff" opacity=".1" transform="rotate(20 -25 40)" />
        <path d="M-27.8 36 Q-30.7 46.5 -31.9 55" fill="none" stroke="#d9ae97" stroke-width=".8" stroke-linecap="round" opacity=".82" />
        <path d="M-34.3 68.2 Q-30.6 69.8 -26.7 69 M-33.7 71.1 Q-30.3 72.7 -26.4 71.7" fill="none" stroke="#ae5138" stroke-width=".68" stroke-linecap="round" opacity=".8" />
        <path d="M-36.8 96.6 L-28.9 97.4 L-29.4 101.9 L-36.7 101.5Z" fill="#a5533d" stroke="#a5533d" stroke-width=".62" stroke-linecap="round" />
        <g id="poignet-l" transform="translate(-33.1 101.7) rotate(7.1)">
          <use id="profil-l" href="#handL" />
          <g id="paume-l" opacity="0">
          <ellipse id="ombre-main-l" cx="0.28" cy="9.65" rx="4.25" ry="3.75" fill="#130d18" opacity="0" />
            <path id="pouce-l" fill="none" stroke="#d8a383" stroke-width="2.7" stroke-linecap="round" />
            <path id="doigt-l-0" fill="none" stroke="#d8a383" stroke-linecap="round" stroke-width="1.75" />
            <path id="doigt-l-1" fill="none" stroke="#d8a383" stroke-linecap="round" stroke-width="1.95" />
            <path id="doigt-l-2" fill="none" stroke="#d8a383" stroke-linecap="round" stroke-width="1.95" />
            <path id="doigt-l-3" fill="none" stroke="#d8a383" stroke-linecap="round" stroke-width="1.65" />
            <path id="main-l" d="M-2.8 -1 Q-3.65 1 -4 5.8 Q-3.9 8.4 -.6 9.3 Q3.4 8.9 4.05 6.3 Q4.9 4 3.3 2 L2.15 -.65 Z" fill="#d8a383" />
            <path id="lignes-l" d="M-2.8 4.3 Q0 3.2 2.2 4.1 M.1 7.1 Q1.7 5.5 2.95 4.8" fill="none" stroke="#9e624f" stroke-width="0.3" stroke-linecap="round" opacity="0.75" />
            <path id="manche-l" d="M-3.1 -3.1 L3.1 -3.1 L3.3 .35 L-3.3 .35 Z" fill="#a5533d" />
          </g>
        </g>
      </g>
      <g id="bras-r" transform="scale(-1 1)">
        <path d="M-17 35.1 Q-18.9 56.6 -24.4 71.7 Q-26.2 87.4 -29.1 103 L-36.7 101.9 Q-37.8 86.2 -34.9 70 Q-33.9 52.1 -28.9 34.6 Q-23 28.7 -17 35.1Z" fill="#d9744e" />
        <path d="M-17.2 35.6 Q-17.8 54.1 -23.7 70.9 Q-25 86.4 -29 101.9 L-31.3 101.8 Q-29.6 87.9 -27.8 71 Q-24 54.1 -22.1 34.6Z" fill="#ae5138" opacity=".58" />
        <ellipse cx="-25" cy="40" rx="2.65" ry="5.5" fill="#fff" opacity=".1" transform="rotate(20 -25 40)" />
        <path d="M-27.8 36 Q-30.7 46.5 -31.9 55" fill="none" stroke="#d9ae97" stroke-width=".8" stroke-linecap="round" opacity=".82" />
        <path d="M-34.3 68.2 Q-30.6 69.8 -26.7 69 M-33.7 71.1 Q-30.3 72.7 -26.4 71.7" fill="none" stroke="#ae5138" stroke-width=".68" stroke-linecap="round" opacity=".8" />
        <path d="M-36.8 96.6 L-28.9 97.4 L-29.4 101.9 L-36.7 101.5Z" fill="#a5533d" stroke="#a5533d" stroke-width=".62" stroke-linecap="round" />
        <g id="poignet-r" transform="translate(-33.1 101.7) rotate(7.1)">
          <use id="profil-r" href="#handL" />
          <g id="paume-r" opacity="0">
          <ellipse id="ombre-main-r" cx="0.28" cy="9.65" rx="4.25" ry="3.75" fill="#130d18" opacity="0" />
            <path id="pouce-r" fill="none" stroke="#d8a383" stroke-width="2.7" stroke-linecap="round" />
            <path id="doigt-r-0" fill="none" stroke="#d8a383" stroke-linecap="round" stroke-width="1.75" />
            <path id="doigt-r-1" fill="none" stroke="#d8a383" stroke-linecap="round" stroke-width="1.95" />
            <path id="doigt-r-2" fill="none" stroke="#d8a383" stroke-linecap="round" stroke-width="1.95" />
            <path id="doigt-r-3" fill="none" stroke="#d8a383" stroke-linecap="round" stroke-width="1.65" />
            <path id="main-r" d="M-2.8 -1 Q-3.65 1 -4 5.8 Q-3.9 8.4 -.6 9.3 Q3.4 8.9 4.05 6.3 Q4.9 4 3.3 2 L2.15 -.65 Z" fill="#d8a383" />
            <path id="lignes-r" d="M-2.8 4.3 Q0 3.2 2.2 4.1 M.1 7.1 Q1.7 5.5 2.95 4.8" fill="none" stroke="#9e624f" stroke-width="0.3" stroke-linecap="round" opacity="0.75" />
            <path id="manche-r" d="M-3.1 -3.1 L3.1 -3.1 L3.3 .35 L-3.3 .35 Z" fill="#a5533d" />
          </g>
        </g>
      </g>
      <g id="sweat">
        <path d="M-10.2 27 Q-18 27 -23.3 32.8 Q-21.9 42 -20.6 46 Q-20.8 56 -16.8 65 L-18 72 L18 72 L16.8 65 Q20.8 56 20.6 46 Q21.9 42 23.3 32.8 Q18 27 10.2 27 Q0 31 -10.2 27Z" fill="#dc7651" />
        <path d="M3 30 L10.2 27 Q18 27 23.3 32.8 Q21.9 42 20.6 46 Q20.8 56 16.8 65 L18 72 L3 72Z" fill="#bd563b" />
        <path d="M-8.1 27.6 Q0 31 8.1 27.6 L7 40 L8.6 69 L-8.6 69 L-7 40Z" fill="#f5dfb3" />
        <path d="M-7.7 37 L7.7 37 M-7.5 43 L7.5 43 M-7.8 49 L7.8 49 M-8 55 L8 55 M-8.3 61 L8.3 61 M-8.5 67 L8.5 67" fill="none" stroke="#5e7663" stroke-width="1.5" />
        <path d="M-10.4 26.7 L-6.7 28.9 L-8.9 37 L-15.6 33 L-14.4 28.6Z" fill="#f7a573" />
        <path d="M10.4 26.7 L6.7 28.9 L8.9 37 L15.6 33 L14.4 28.6Z" fill="#ec895d" />
        <path d="M-17.4 44 L-10.2 43.5 L-10 51 L-13.4 53.2 L-17 51Z" fill="#b7573b" stroke="#f29665" stroke-width=".5" />
        <path d="M10.1 43.5 L17.4 44 L17 51 L13.4 53.2 L10 51Z" fill="#a54a35" stroke="#e68a60" stroke-width=".5" />
        <path d="M-16.7 45 L-10.8 44.6 M10.8 44.6 L16.7 45 M-17.8 69.7 L-8.8 69.7 M17.8 69.7 L8.8 69.7" fill="none" stroke="#f1ae7b" stroke-width=".7" />
        <circle cx="-9.1" cy="57.1" r=".8" fill="#f4cb83" />
        <circle cx="-9" cy="63.4" r=".8" fill="#f4cb83" />
        <path d="M-2.6 33 L-3 49 M2.6 33 L3 49" stroke="#e8e4da" stroke-width="0.8" stroke-linecap="round" id="cordons" display="none" />
        <circle cx="-3" cy="49.5" r="0.9" fill="#e8e4da" id="embout-l" display="none" />
        <circle cx="3" cy="49.5" r="0.9" fill="#e8e4da" id="embout-r" display="none" />
      </g>
      <g id="tete">
        <path d="M-14 -10 Q-11 -18.9 1 -19 Q14 -18.6 15.1 -7 Q15.8 1 18 10 Q19.2 15.9 17.7 19 Q13 21 7.2 18 Q0 14.8 -8.2 18.6 Q-15.3 22 -19.1 17.9 Q-16.5 11.3 -16 3 Q-17 -5 -14 -10Z" fill="#61352e" />
        <g id="tresses-l">
          <g id="tresse-l-0" fill="none" stroke-dasharray="2.4 .7">
            <path d="M-13.6 -11.9 Q-19 -4 -18.4 7.9 Q-18.7 14.8 -21 17 Q-17.6 20.3 -12.7 19.3 Q-8.2 17.5 -7.9 14.9 Q-12.5 14.9 -13 8.7 Q-14 1.6 -11 -6.7Z" fill="#884939" />
            <path d="M-15.5 -6 Q-17.4 2.2 -16.8 10.3 Q-17.1 14.7 -18.3 16.9" fill="none" stroke="#c07a56" stroke-width=".7" stroke-linecap="round" />
          </g>
          <g id="tresse-l-1" fill="none" stroke-dasharray="2.4 .7">
            </g>
          <g id="tresse-l-2" fill="none" stroke-dasharray="2.4 .7">
            </g>
        </g>
        <g id="tresses-r" transform="scale(-1 1)">
          <g id="tresse-r-0" fill="none" stroke-dasharray="2.4 .7">
            <path d="M-12.8 -11 Q-17.1 -7.6 -16.2 1.5 Q-16.5 14.1 -19.5 16.7 Q-16.8 20.2 -11.4 18.7 Q-8.5 17.3 -7.2 15.9 Q-10.4 14.1 -11.8 8.2 Q-12.7 2.7 -10.7 -4.4Z" fill="#794034" />
            <path d="M-14.5 -7 Q-15 .3 -14.9 7.2 Q-15 13 -17.2 15.7" fill="none" stroke="#b5664b" stroke-width=".75" stroke-linecap="round" />
          </g>
          <g id="tresse-r-1" fill="none" stroke-dasharray="2.4 .7">
            </g>
          <g id="tresse-r-2" fill="none" stroke-dasharray="2.4 .7">
            </g>
        </g>
        <ellipse cx="-12.6" cy="2" rx="1.8" ry="3" fill="#d8a383" />
        <ellipse cx="12.6" cy="2" rx="1.8" ry="3" fill="#d8a383" />
        <path d="M-12.5 -4 Q-12.7 3 -10.5 8.5 Q-8.3 13.5 -4.2 16 Q-2 17.2 0 17.2 Q2 17.2 4.2 16 Q8.3 13.5 10.5 8.5 Q12.7 3 12.5 -4 Q12.3 -16.5 0 -17 Q-12.3 -16.5 -12.5 -4 Z" fill="#d8a383" id="visage-peau" />
        <path d="M3 -16.5 Q12.3 -16 12.5 -4 Q12.7 3 10.5 8.5 Q8.3 13.5 4.2 16 Q2 17.2 0 17.2 Q6 8 4 -2 Z" fill="#000" opacity="0.07" id="visage-ombre" />
        <g id="plan-visage">
          <g id="joues">
            <path d="M-10 4 Q-8.3 9 -4.6 12.8 M10 4 Q8.3 9 4.6 12.8" fill="none" stroke="#9e624f" stroke-width="1.2" stroke-linecap="round" opacity="0.18" />
            <ellipse cx="-7.2" cy="5.8" rx="2.4" ry="1.3" fill="#d0606a" opacity="0.16" />
            <ellipse cx="7.2" cy="5.8" rx="2.4" ry="1.3" fill="#d0606a" opacity="0.16" />
            <path d="M-9 4.2 L-8.95 4.2 M-7.4 4.7 L-7.35 4.7 M-5.8 4 L-5.75 4 M-4.7 5.1 L-4.65 5.1 M9.1 4.1 L9.15 4.1 M7.6 4.8 L7.65 4.8 M6 4.1 L6.05 4.1 M4.7 5 L4.75 5" stroke="#a2624e" stroke-width=".82" stroke-linecap="round" />
          </g>
          <g id="front" opacity="0" fill="none" stroke="#9e624f" stroke-width="0.33" stroke-linecap="round">
            <path id="pli-front-haut" d="M-3.8 -10.7 Q-.5 -11.64 3.94 -11.12" />
            <path id="pli-front-bas" d="M-3.3 -9.87 Q-.5 -10.61 3.55 -10.19" />
          </g>
          <path id="pli-concentration" d="M-.6 -9.4 Q-1.55 -8.3 -1.15 -7.4 M.58 -9.35 Q1.32 -8.82 1.13 -7.85" fill="none" stroke="#9e624f" stroke-width="0.31" stroke-linecap="round" opacity="0" />
          <g id="oeil-l">
            <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-4.6 2.2 -7 2.2 Q-9.6 1.6 -10.6 -1.6 Z" fill="#fff" id="blanc-l" />
            <g id="masque-iris-l" clip-path="url(#cadre-iris-l)">
              <g id="iris-l">
                <circle cx="-6.2" cy="-1.4" r="2.3" fill="#586541" />
                <ellipse cx="-6.2" cy="-0.2" rx="1.6" ry="1.1" fill="#a0ab63" opacity="0.65" />
                <circle cx="-6.2" cy="-1.4" r="2.3" fill="none" stroke="#342837" stroke-width="0.5" />
                <circle cx="-6.2" cy="-1.4" r="0.9" fill="#000" />
                <circle cx="-5.4" cy="-2.4" r="0.8" fill="#fff" />
                <circle cx="-7.1" cy="-0.5" r="0.4" fill="#fff" opacity="0.75" />
              </g>
            </g>
            <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-5 -3.4 -6.4 -3.6 Q-9 -3.6 -10.6 -1.6 Z" fill="#000" opacity="0.14" id="ombre-paupiere-l" />
            <path d="M-10.9 -1.8 Q-8.6 -5.8 -5.8 -5.5 Q-3.2 -5.2 -2.2 -0.4" fill="none" stroke="#1f1410" stroke-width="1.4" stroke-linecap="round" id="paupiere-haute-l" />
            <path d="M-10.9 -1.8 L-11.9 -2.5" stroke="#1f1410" stroke-width="0.9" stroke-linecap="round" id="cil-l" />
            <path d="M-9.8 -0.4 Q-7 2.6 -3.4 0.6" fill="none" stroke="#9e624f" stroke-width="0.45" id="paupiere-basse-l" />
          </g>
          <g id="arcade-l">
            <path id="sourcil-l" d="M-12 -9 Q-7.2 -12 -2.2 -9.4" fill="none" stroke="#9e624f" stroke-width="1.1" stroke-linecap="round" />
          </g>
          <g id="oeil-r" transform="scale(-1 1)">
            <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-4.6 2.2 -7 2.2 Q-9.6 1.6 -10.6 -1.6 Z" fill="#fff" id="blanc-r" />
            <g id="masque-iris-r" clip-path="url(#cadre-iris-r)">
              <g id="iris-r">
                <circle cx="-6.2" cy="-1.4" r="2.3" fill="#586541" />
                <ellipse cx="-6.2" cy="-0.2" rx="1.6" ry="1.1" fill="#a0ab63" opacity="0.65" />
                <circle cx="-6.2" cy="-1.4" r="2.3" fill="none" stroke="#342837" stroke-width="0.5" />
                <circle cx="-6.2" cy="-1.4" r="0.9" fill="#000" />
                <circle cx="-5.4" cy="-2.4" r="0.8" fill="#fff" />
                <circle cx="-7.1" cy="-0.5" r="0.4" fill="#fff" opacity="0.75" />
              </g>
            </g>
            <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-5 -3.4 -6.4 -3.6 Q-9 -3.6 -10.6 -1.6 Z" fill="#000" opacity="0.14" id="ombre-paupiere-r" />
            <path d="M-10.9 -1.8 Q-8.6 -5.8 -5.8 -5.5 Q-3.2 -5.2 -2.2 -0.4" fill="none" stroke="#1f1410" stroke-width="1.4" stroke-linecap="round" id="paupiere-haute-r" />
            <path d="M-10.9 -1.8 L-11.9 -2.5" stroke="#1f1410" stroke-width="0.9" stroke-linecap="round" id="cil-r" />
            <path d="M-9.8 -0.4 Q-7 2.6 -3.4 0.6" fill="none" stroke="#9e624f" stroke-width="0.45" id="paupiere-basse-r" />
          </g>
          <g id="arcade-r" transform="scale(-1 1)">
            <path id="sourcil-r" d="M-12 -9 Q-7.2 -12 -2.2 -9.4" fill="none" stroke="#9e624f" stroke-width="1.1" stroke-linecap="round" />
          </g>
          <g id="lunettes">
            </g>
          <g id="nez">
            <path d="M-1.2 1.4 Q-1.6 3.4 -1.9 5" fill="none" stroke="#9e624f" stroke-width="0.45" stroke-linecap="round" opacity="0.55" />
            <ellipse cx="0" cy="5.6" rx="1.5" ry="1.1" fill="#fff" opacity="0.14" />
            <path d="M-1.3 6 Q-2.6 6 -2.5 7 Q-2.2 7.5 -1.6 7.3 M1.3 6 Q2.6 6 2.5 7 Q2.2 7.5 1.6 7.3" fill="none" stroke="#9e624f" stroke-width="0.5" stroke-linecap="round" />
            <ellipse cx="-0.95" cy="7" rx="0.55" ry="0.35" fill="#9e624f" />
            <ellipse cx="0.95" cy="7" rx="0.55" ry="0.35" fill="#9e624f" />
          </g>
          <g id="levres-repos">
            <path d="M-4.8 10.9 Q-3 10 -1.3 10.2 Q0 9.8 1.3 10.2 Q3 10 4.8 10.9 Q2.5 11.3 0 11.2 Q-2.5 11.3 -4.8 10.9 Z" fill="#ad5959" />
            <path d="M-4.6 11 Q0 11.6 4.6 11 Q3.6 13.3 0 13.4 Q-3.6 13.3 -4.6 11 Z" fill="#d58177" />
            <ellipse cx="0" cy="12.2" rx="1.6" ry="0.4" fill="#fff" opacity="0.3" />
            <path d="M-5 10.9 Q0 11.8 5 10.9" fill="none" stroke="#9e624f" stroke-width="0.4" stroke-linecap="round" />
            <path d="M-5.2 10.6 Q-5.7 10.2 -5.9 9.8 M5.2 10.6 Q5.7 10.2 5.9 9.8" fill="none" stroke="#9e624f" stroke-width="0.35" stroke-linecap="round" opacity="0.6" />
            <ellipse cx="0" cy="14.4" rx="2.4" ry="0.45" fill="#9e624f" opacity="0.18" />
          </g>
          <g id="bouche" opacity="0">
            <path id="levre-haute" fill="#ad5959" />
            <path id="levre-basse" fill="#d58177" />
            <path id="cavite" fill="#421d2e" stroke="#9e624f" stroke-width="0.26" />
            <g id="interieur" clip-path="url(#clip-bouche)">
              <path id="dents" fill="#fbede6" />
              <path id="langue" fill="#ba566f" />
            </g>
            <path id="reflet-levre" stroke="#fae5db" stroke-width="0.29" opacity="0.34" fill="none" stroke-linecap="round" />
          </g>
        </g>
        <g id="coiffure">
          <path d="M-13.7 1.7 Q-17.3 -7.7 -12.1 -15.5 Q-6.4 -20.5 .8 -19.1 Q14.7 -19.1 14.2 -5.9 L12 0 Q11.9 -5.5 7.3 -8.2 Q1.1 -8.6 -.3 -13 Q-4.1 -9.6 -9.3 -8.7 Q-13 -6.9 -13.7 1.7Z" fill="#8f4b37" />
          <path d="M-11.8 -8.5 Q-8.7 -11.7 -4.8 -12.8 M2 -12.8 Q6.5 -11 10.5 -10.4" fill="none" stroke="#dc9670" stroke-width=".7" stroke-linecap="round" />
          <path d="M-15.2 -12.2 Q-21.8 -14.8 -17.8 -20 Q-13.5 -25.7 -.9 -26.6 Q13.5 -27.6 16.4 -21.5 Q17.6 -17.3 10.4 -14.2Z" fill="#aa4939" />
          <path d="M-15.8 -17.5 Q-7.8 -25.8 5 -24.8 Q12.5 -24.2 14.3 -21.2 Q8.8 -18.9 -1.5 -20 Q-9.4 -19.3 -15.8 -17.5Z" fill="#ca674e" />
          <path d="M-16.6 -14.8 Q-5 -20.1 13.6 -17.4 L11.4 -14.6 Q-3.7 -15.6 -14.6 -11.7Z" fill="#7d3d38" />
          <path d="M-2.2 -26.2 L-2.9 -28" stroke="#ca674e" stroke-width="1.2" stroke-linecap="round" />
          <circle cx="-13.4" cy="4.5" r="1.25" fill="#ffd891" />
          <circle cx="13.4" cy="4.5" r="1.25" fill="#ffd891" />
        </g>
      </g>
    </g>
  </g>
</svg>

""",
        "doriane" to """
<svg xmlns="http://www.w3.org/2000/svg" id="lectura-char" viewBox="-101 -32 202 288" role="img" aria-label="Doriane">
  <title>Doriane</title>
  <desc>Doriane dans Lectura. Un style sportif : queue de cheval haute, coupe-vent citron vert, legging et chaussures de course.</desc>
  <defs>
    <g id="handL">
      <path d="M-3.1 -3.2 L3.1 -3.2 L3.2 0.4 L-3.2 0.4 Z" fill="#42435c" />
      <path d="M-2.4 0 Q-3.1 4 -2.9 7.8 L2.7 7.6 Q3 4 2.2 0 Z" fill="#b78055" />
      <path d="M0.6 0 Q1.2 4 0.9 7.7 L2.7 7.6 Q3 4 2.2 0 Z" fill="#000" opacity="0.12" />
      <g fill="none" stroke-linecap="round">
        <path d="M0.1 7.8 Q-0.1 10.4 1.3 11.8" stroke="#754737" stroke-width="2.9" />
        <path d="M0.1 7.8 Q-0.1 10.4 1.3 11.8" stroke="#b78055" stroke-width="2.4" />
        <path d="M-0.5 7.8 Q-0.6 11.4 1.5 13" stroke="#754737" stroke-width="3.1" />
        <path d="M-0.5 7.8 Q-0.6 11.4 1.5 13" stroke="#b78055" stroke-width="2.6" />
        <path d="M-1 7.8 Q-1.1 12.2 1.4 14.4" stroke="#754737" stroke-width="3.2" />
        <path d="M-1 7.8 Q-1.1 12.2 1.4 14.4" stroke="#b78055" stroke-width="2.7" />
        <path d="M-1.5 7.6 Q-1.7 11.4 0.5 13.2" stroke="#754737" stroke-width="3.3" />
        <path d="M-1.5 7.6 Q-1.7 11.4 0.5 13.2" stroke="#b78055" stroke-width="2.8" />
        <path d="M-2.8 9.6 L-0.7 9.7 M-2.5 11.5 L-0.6 11.8" stroke="#754737" stroke-width="0.3" opacity="0.8" />
        <path d="M-2.3 8.6 L-2.1 9.2 M-2.9 10.5 L-2.6 11" stroke="#fff" stroke-width="0.3" opacity="0.3" />
        <path d="M0.5 2 Q0.9 5.4 1 8.2" stroke="#754737" stroke-width="3" />
        <path d="M0.5 2 Q0.9 5.4 1 8.2" stroke="#d7a373" stroke-width="2.5" />
      </g>
      <ellipse cx="1" cy="8.5" rx="0.9" ry="0.7" fill="#d7a373" opacity="0.85" />
      <ellipse cx="1.3" cy="3.4" rx="1.5" ry="3" fill="#d7a373" opacity="0.4" />
    </g>
    <clipPath id="cadre-iris-l">
      <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-4.6 2.2 -7 2.2 Q-9.6 1.6 -10.6 -1.6 Z" fill="#fff" id="limite-l" />
    </clipPath>
    <clipPath id="cadre-iris-r">
      <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-4.6 2.2 -7 2.2 Q-9.6 1.6 -10.6 -1.6 Z" fill="#fff" id="limite-r" />
    </clipPath>
    <clipPath id="clip-bouche">
      <path id="bord-bouche" />
    </clipPath>
  </defs>
  <g id="aicha-sol" fill="#090718" display="none" aria-hidden="true">
    <ellipse id="ombre-appui" cy="232" rx="35" ry="3.1" opacity="0.53" />
    <ellipse id="ombre-chaussure-l" ry="1.35" />
    <ellipse id="ombre-chaussure-r" ry="1.35" />
  </g>
  <g id="pantalon">
    <path d="M-17 69 Q-25.6 83 -26.7 98 Q-26.3 120 -20.2 141 Q-17.4 151 -18.5 164 Q-19.5 186 -13.6 218 L-5.9 218 Q-3.8 200 -5 186 Q-5.1 165 -4.4 147 Q-3.1 123 0 108 Q3.1 123 4.4 147 Q5.1 165 5 186 Q3.8 200 5.9 218 L13.6 218 Q19.5 186 18.5 164 Q17.4 151 20.2 141 Q26.3 120 26.7 98 Q25.6 83 17 69Z" fill="#34334b" />
    <path d="M0 72 L19.3 73.8 Q26 88 26.7 98 Q26.3 120 20.2 141 Q17.4 151 18.5 164 Q19.5 186 13.6 218 L10.2 218 Q12.3 190 11.8 166 Q12.2 151 10.1 141 Q8.2 122 0 108Z" fill="#2a2941" />
    <path d="M-17.4 68.9 L17.4 68.9 L20.6 75 L-20.6 75Z" fill="#4f4c68" />
    <path d="M-4.6 71.9 L4.6 71.9" fill="none" stroke="#c5db63" stroke-width="1" stroke-linecap="round" />
    <path d="M-25.8 103 Q-25.7 120 -19.5 141 L-17.4 147 Q-17.8 134 -22.1 119 L-21.7 107Z" fill="#b4cd57" />
    <path d="M24.8 96.3 Q25.7 117 19.2 139 M-17.7 168 Q-17.7 184 -15.2 203 M17.7 168 Q17.7 184 15.2 203" fill="none" stroke="#666782" stroke-width=".95" stroke-linecap="round" />
    <path d="M11.2 158 L17.8 152 M11.5 162 L17.8 156" fill="none" stroke="#f4887f" stroke-width="1.3" stroke-linecap="round" />
    <g id="liseres-r" transform="scale(-1 1)" />
  </g>
  <g id="chaussure-l">
    <path d="M-14.4 214 L-5 214 L-5 220 L-14.7 220Z" fill="#cdd9d8" />
    <path d="M-14.7 217.2 L-5 217.2" stroke="#f4887f" stroke-width="1.2" />
    <path d="M-16.4 220.3 Q-12.4 218 -7.2 219.5 Q-2.8 221 -2.4 224.9 L-2.5 228.6 L-19 228.6 Q-20 223.6 -16.4 220.3Z" fill="#ecedd9" />
    <path d="M-17.9 223.2 L-13.1 221.1 L-10.5 222.7 L-14.2 225.7 L-18.7 226Z" fill="#a1bc54" />
    <path d="M-12.8 223.4 L-7.5 222.3 M-12.2 225 L-7 224.2" stroke="#5d606f" stroke-width=".85" stroke-linecap="round" />
    <rect x="-19" y="227.7" width="17" height="3.3" rx="1" fill="#cfdb70" />
    <path d="M-18.4 229.8 L-13.2 229.8" stroke="#41475a" stroke-width=".65" stroke-linecap="round" />
  </g>
  <g id="chaussure-r">
    <g transform="scale(-1 1)">
      <path d="M-14.4 214 L-5 214 L-5 220 L-14.7 220Z" fill="#cdd9d8" />
      <path d="M-14.7 217.2 L-5 217.2" stroke="#f4887f" stroke-width="1.2" />
      <path d="M-16.4 220.3 Q-12.4 218 -7.2 219.5 Q-2.8 221 -2.4 224.9 L-2.5 228.6 L-19 228.6 Q-20 223.6 -16.4 220.3Z" fill="#ecedd9" />
      <path d="M-17.9 223.2 L-13.1 221.1 L-10.5 222.7 L-14.2 225.7 L-18.7 226Z" fill="#a1bc54" />
      <path d="M-12.8 223.4 L-7.5 222.3 M-12.2 225 L-7 224.2" stroke="#5d606f" stroke-width=".85" stroke-linecap="round" />
      <rect x="-19" y="227.7" width="17" height="3.3" rx="1" fill="#cfdb70" />
      <path d="M-18.4 229.8 L-13.2 229.8" stroke="#41475a" stroke-width=".65" stroke-linecap="round" />
    </g>
  </g>
  <g id="bassin">
    <g id="buste">
      <path d="M-5.6 9 L5.6 9 Q5.4 17 6.4 22 Q8 26 12 29 L-12 29 Q-8 26 -6.4 22 Q-5.4 17 -5.6 9 Z" fill="#b78055" id="cou" />
      <path id="cou-ombre" fill="#754737" opacity="0.22" d="M-5.6 10 L5.6 10 Q5.4 17 6 20.7 Q1.1 19.1 -6.2 24 Q-5.6 18 -5.6 10Z" />
      <g id="bras-l">
        <path d="M-17.9 34.5 Q-18.1 51.7 -23.9 71.1 Q-25.5 86.6 -29.4 102 L-36.2 101.3 Q-37 83.6 -33.9 70.8 Q-33.8 53.1 -28.3 34.4 Q-22.1 29 -17.9 34.5Z" fill="#aeca55" />
        <path d="M-17.2 35.6 Q-17.8 54.1 -23.7 70.9 Q-25 86.4 -29 101.9 L-31.3 101.8 Q-29.6 87.9 -27.8 71 Q-24 54.1 -22.1 34.6Z" fill="#697f39" opacity=".58" />
        <ellipse cx="-25" cy="40" rx="2.65" ry="5.5" fill="#fff" opacity=".1" transform="rotate(20 -25 40)" />
        <path d="M-28.7 37.2 Q-31.7 48.9 -32.3 62.5 L-29.1 62.7 Q-28.3 50.5 -25.3 38.4Z" fill="#dce98f" stroke="none" stroke-width=".8" stroke-linecap="round" opacity=".82" />
        <path d="M-34.3 68.2 Q-30.6 69.8 -26.7 69 M-33.7 71.1 Q-30.3 72.7 -26.4 71.7" fill="none" stroke="#697f39" stroke-width=".68" stroke-linecap="round" opacity=".8" />
        <path d="M-36.3 97.1 L-29 97.8 L-29.5 101.7 L-36.2 101.3Z" fill="#42435c" stroke="#42435c" stroke-width=".62" stroke-linecap="round" />
        <g id="poignet-l" transform="translate(-33.1 101.7) rotate(7.1)">
          <use id="profil-l" href="#handL" />
          <g id="paume-l" opacity="0">
          <ellipse id="ombre-main-l" cx="0.28" cy="9.65" rx="4.25" ry="3.75" fill="#130d18" opacity="0" />
            <path id="pouce-l" fill="none" stroke="#b78055" stroke-width="2.7" stroke-linecap="round" />
            <path id="doigt-l-0" fill="none" stroke="#b78055" stroke-linecap="round" stroke-width="1.75" />
            <path id="doigt-l-1" fill="none" stroke="#b78055" stroke-linecap="round" stroke-width="1.95" />
            <path id="doigt-l-2" fill="none" stroke="#b78055" stroke-linecap="round" stroke-width="1.95" />
            <path id="doigt-l-3" fill="none" stroke="#b78055" stroke-linecap="round" stroke-width="1.65" />
            <path id="main-l" d="M-2.8 -1 Q-3.65 1 -4 5.8 Q-3.9 8.4 -.6 9.3 Q3.4 8.9 4.05 6.3 Q4.9 4 3.3 2 L2.15 -.65 Z" fill="#b78055" />
            <path id="lignes-l" d="M-2.8 4.3 Q0 3.2 2.2 4.1 M.1 7.1 Q1.7 5.5 2.95 4.8" fill="none" stroke="#754737" stroke-width="0.3" stroke-linecap="round" opacity="0.75" />
            <path id="manche-l" d="M-3.1 -3.1 L3.1 -3.1 L3.3 .35 L-3.3 .35 Z" fill="#42435c" />
          </g>
        </g>
      </g>
      <g id="bras-r" transform="scale(-1 1)">
        <path d="M-17.9 34.5 Q-18.1 51.7 -23.9 71.1 Q-25.5 86.6 -29.4 102 L-36.2 101.3 Q-37 83.6 -33.9 70.8 Q-33.8 53.1 -28.3 34.4 Q-22.1 29 -17.9 34.5Z" fill="#aeca55" />
        <path d="M-17.2 35.6 Q-17.8 54.1 -23.7 70.9 Q-25 86.4 -29 101.9 L-31.3 101.8 Q-29.6 87.9 -27.8 71 Q-24 54.1 -22.1 34.6Z" fill="#697f39" opacity=".58" />
        <ellipse cx="-25" cy="40" rx="2.65" ry="5.5" fill="#fff" opacity=".1" transform="rotate(20 -25 40)" />
        <path d="M-28.7 37.2 Q-31.7 48.9 -32.3 62.5 L-29.1 62.7 Q-28.3 50.5 -25.3 38.4Z" fill="#dce98f" stroke="none" stroke-width=".8" stroke-linecap="round" opacity=".82" />
        <path d="M-34.3 68.2 Q-30.6 69.8 -26.7 69 M-33.7 71.1 Q-30.3 72.7 -26.4 71.7" fill="none" stroke="#697f39" stroke-width=".68" stroke-linecap="round" opacity=".8" />
        <path d="M-36.3 97.1 L-29 97.8 L-29.5 101.7 L-36.2 101.3Z" fill="#42435c" stroke="#42435c" stroke-width=".62" stroke-linecap="round" />
        <g id="poignet-r" transform="translate(-33.1 101.7) rotate(7.1)">
          <use id="profil-r" href="#handL" />
          <g id="paume-r" opacity="0">
          <ellipse id="ombre-main-r" cx="0.28" cy="9.65" rx="4.25" ry="3.75" fill="#130d18" opacity="0" />
            <path id="pouce-r" fill="none" stroke="#b78055" stroke-width="2.7" stroke-linecap="round" />
            <path id="doigt-r-0" fill="none" stroke="#b78055" stroke-linecap="round" stroke-width="1.75" />
            <path id="doigt-r-1" fill="none" stroke="#b78055" stroke-linecap="round" stroke-width="1.95" />
            <path id="doigt-r-2" fill="none" stroke="#b78055" stroke-linecap="round" stroke-width="1.95" />
            <path id="doigt-r-3" fill="none" stroke="#b78055" stroke-linecap="round" stroke-width="1.65" />
            <path id="main-r" d="M-2.8 -1 Q-3.65 1 -4 5.8 Q-3.9 8.4 -.6 9.3 Q3.4 8.9 4.05 6.3 Q4.9 4 3.3 2 L2.15 -.65 Z" fill="#b78055" />
            <path id="lignes-r" d="M-2.8 4.3 Q0 3.2 2.2 4.1 M.1 7.1 Q1.7 5.5 2.95 4.8" fill="none" stroke="#754737" stroke-width="0.3" stroke-linecap="round" opacity="0.75" />
            <path id="manche-r" d="M-3.1 -3.1 L3.1 -3.1 L3.3 .35 L-3.3 .35 Z" fill="#42435c" />
          </g>
        </g>
      </g>
      <g id="sweat">
        <path d="M-9.6 25.1 Q-19.2 27.4 -23.4 32.2 L-21.2 44 Q-20.7 53 -17.8 56 L-16.3 66 L16.3 66 L17.8 56 Q20.7 53 21.2 44 L23.4 32.2 Q19.2 27.4 9.6 25.1 L5.1 24 Q0 29 -5.1 24Z" fill="#bdd65a" />
        <path d="M.7 26.3 L9.6 25.1 Q19.2 27.4 23.4 32.2 L21.2 44 Q20.7 53 17.8 56 L16.3 66 L.7 66Z" fill="#9eb743" />
        <path d="M-10.1 25.4 L-5.4 24.2 L0 28.1 L5.4 24.2 L10.1 25.4 L7.8 30 L0 29.3 L-7.8 30Z" fill="#30314c" />
        <path d="M-23 33 L-17 31.1 L-6.5 40.8 L0 42.1 L6.5 40.8 L17 31.1 L23 33 L21.3 39 L11 42.5 L0 50 L-11 42.5 L-21.3 39Z" fill="#e5ee94" />
        <path d="M-18.4 55 L-14.6 53.5 L-8.7 56.5 L-8.7 66 L-16.3 66Z M18.4 55 L14.6 53.5 L8.7 56.5 L8.7 66 L16.3 66Z" fill="#608043" />
        <path d="M-16.6 66 L16.6 66 L16.7 70 L-16.7 70Z" fill="#31314b" />
        <path d="M0 28.1 L0 68.9 M-14.2 56.1 L-10.2 58.6 M14.2 56.1 L10.2 58.6" stroke="#36453a" stroke-width=".95" fill="none" stroke-linecap="round" />
        <rect x="-.55" y="32" width="1.55" height="4" rx=".7" fill="#f4887f" />
        <path d="M9.6 48.7 L14 47 L12.2 50 L9.6 50.6Z" fill="#31314b" />
        <path d="M-2.6 33 L-3 49 M2.6 33 L3 49" stroke="#e8e4da" stroke-width="0.8" stroke-linecap="round" id="cordons" display="none" />
        <circle cx="-3" cy="49.5" r="0.9" fill="#e8e4da" id="embout-l" display="none" />
        <circle cx="3" cy="49.5" r="0.9" fill="#e8e4da" id="embout-r" display="none" />
      </g>
      <g id="tete">
        <path d="M-14 3 Q-16.9 -10.6 -11.4 -16.4 Q-4 -23.1 7.8 -18.2 Q17 -15 15.2 -4.6 L13.5 7 L-13 7Z" fill="#282e43" />
        <g id="tresses-l">
          <g id="tresse-l-0" fill="none" stroke-dasharray="2.4 .7">
            </g>
          <g id="tresse-l-1" fill="none" stroke-dasharray="2.4 .7">
            </g>
          <g id="tresse-l-2" fill="none" stroke-dasharray="2.4 .7">
            </g>
        </g>
        <g id="tresses-r" transform="scale(-1 1)">
          <g id="tresse-r-0" fill="none" stroke-dasharray="2.4 .7">
            <path d="M-8.9 -15.7 Q-12.5 -27.3 -22.5 -25.2 Q-29.9 -22.7 -29.5 -13 Q-29.7 -4 -24.4 5.2 Q-21.7 11 -26.6 15.4 Q-18.4 15.4 -16.9 7.8 Q-16.3 2.5 -20 -4 Q-23.8 -10.6 -22.1 -15.9 Q-20 -20.2 -14.4 -12.4Z" fill="#30374f" />
            <path d="M-17.3 -20.5 Q-24.1 -23.3 -25.6 -16.9 Q-27 -11.8 -23.5 -4.2 Q-19.4 4.7 -21.7 9.7" fill="none" stroke="#596179" stroke-width="1" stroke-linecap="round" />
            <path d="M-13 -21.1 Q-10.9 -20.3 -9.7 -18.6 L-12.6 -13.4 L-15.5 -15.3Z" fill="#f4887f" />
          </g>
          <g id="tresse-r-1" fill="none" stroke-dasharray="2.4 .7">
            </g>
          <g id="tresse-r-2" fill="none" stroke-dasharray="2.4 .7">
            </g>
        </g>
        <ellipse cx="-12.6" cy="2" rx="1.8" ry="3" fill="#b78055" />
        <ellipse cx="12.6" cy="2" rx="1.8" ry="3" fill="#b78055" />
        <path d="M-12.5 -4 Q-12.7 3 -10.5 8.5 Q-8.3 13.5 -4.2 16 Q-2 17.2 0 17.2 Q2 17.2 4.2 16 Q8.3 13.5 10.5 8.5 Q12.7 3 12.5 -4 Q12.3 -16.5 0 -17 Q-12.3 -16.5 -12.5 -4 Z" fill="#b78055" id="visage-peau" />
        <path d="M3 -16.5 Q12.3 -16 12.5 -4 Q12.7 3 10.5 8.5 Q8.3 13.5 4.2 16 Q2 17.2 0 17.2 Q6 8 4 -2 Z" fill="#000" opacity="0.07" id="visage-ombre" />
        <g id="plan-visage">
          <g id="joues">
            <path d="M-10 4 Q-8.3 9 -4.6 12.8 M10 4 Q8.3 9 4.6 12.8" fill="none" stroke="#754737" stroke-width="1.2" stroke-linecap="round" opacity="0.18" />
            <ellipse cx="-7.2" cy="5.8" rx="2.4" ry="1.3" fill="#d0606a" opacity="0.16" />
            <ellipse cx="7.2" cy="5.8" rx="2.4" ry="1.3" fill="#d0606a" opacity="0.16" />
            <circle cx="8.9" cy="7.1" r=".5" fill="#674532" />
          </g>
          <g id="front" opacity="0" fill="none" stroke="#754737" stroke-width="0.33" stroke-linecap="round">
            <path id="pli-front-haut" d="M-3.8 -10.7 Q-.5 -11.64 3.94 -11.12" />
            <path id="pli-front-bas" d="M-3.3 -9.87 Q-.5 -10.61 3.55 -10.19" />
          </g>
          <path id="pli-concentration" d="M-.6 -9.4 Q-1.55 -8.3 -1.15 -7.4 M.58 -9.35 Q1.32 -8.82 1.13 -7.85" fill="none" stroke="#754737" stroke-width="0.31" stroke-linecap="round" opacity="0" />
          <g id="oeil-l">
            <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-4.6 2.2 -7 2.2 Q-9.6 1.6 -10.6 -1.6 Z" fill="#fff" id="blanc-l" />
            <g id="masque-iris-l" clip-path="url(#cadre-iris-l)">
              <g id="iris-l">
                <circle cx="-6.2" cy="-1.4" r="2.3" fill="#416971" />
                <ellipse cx="-6.2" cy="-0.2" rx="1.6" ry="1.1" fill="#7eb4a9" opacity="0.65" />
                <circle cx="-6.2" cy="-1.4" r="2.3" fill="none" stroke="#342837" stroke-width="0.5" />
                <circle cx="-6.2" cy="-1.4" r="0.9" fill="#000" />
                <circle cx="-5.4" cy="-2.4" r="0.8" fill="#fff" />
                <circle cx="-7.1" cy="-0.5" r="0.4" fill="#fff" opacity="0.75" />
              </g>
            </g>
            <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-5 -3.4 -6.4 -3.6 Q-9 -3.6 -10.6 -1.6 Z" fill="#000" opacity="0.14" id="ombre-paupiere-l" />
            <path d="M-10.9 -1.8 Q-8.6 -5.8 -5.8 -5.5 Q-3.2 -5.2 -2.2 -0.4" fill="none" stroke="#1f1410" stroke-width="1.4" stroke-linecap="round" id="paupiere-haute-l" />
            <path d="M-10.9 -1.8 L-11.9 -2.5" stroke="#1f1410" stroke-width="0.9" stroke-linecap="round" id="cil-l" />
            <path d="M-9.8 -0.4 Q-7 2.6 -3.4 0.6" fill="none" stroke="#754737" stroke-width="0.45" id="paupiere-basse-l" />
          </g>
          <g id="arcade-l">
            <path id="sourcil-l" d="M-12 -9 Q-7.2 -12 -2.2 -9.4" fill="none" stroke="#754737" stroke-width="1.1" stroke-linecap="round" />
          </g>
          <g id="oeil-r" transform="scale(-1 1)">
            <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-4.6 2.2 -7 2.2 Q-9.6 1.6 -10.6 -1.6 Z" fill="#fff" id="blanc-r" />
            <g id="masque-iris-r" clip-path="url(#cadre-iris-r)">
              <g id="iris-r">
                <circle cx="-6.2" cy="-1.4" r="2.3" fill="#416971" />
                <ellipse cx="-6.2" cy="-0.2" rx="1.6" ry="1.1" fill="#7eb4a9" opacity="0.65" />
                <circle cx="-6.2" cy="-1.4" r="2.3" fill="none" stroke="#342837" stroke-width="0.5" />
                <circle cx="-6.2" cy="-1.4" r="0.9" fill="#000" />
                <circle cx="-5.4" cy="-2.4" r="0.8" fill="#fff" />
                <circle cx="-7.1" cy="-0.5" r="0.4" fill="#fff" opacity="0.75" />
              </g>
            </g>
            <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-5 -3.4 -6.4 -3.6 Q-9 -3.6 -10.6 -1.6 Z" fill="#000" opacity="0.14" id="ombre-paupiere-r" />
            <path d="M-10.9 -1.8 Q-8.6 -5.8 -5.8 -5.5 Q-3.2 -5.2 -2.2 -0.4" fill="none" stroke="#1f1410" stroke-width="1.4" stroke-linecap="round" id="paupiere-haute-r" />
            <path d="M-10.9 -1.8 L-11.9 -2.5" stroke="#1f1410" stroke-width="0.9" stroke-linecap="round" id="cil-r" />
            <path d="M-9.8 -0.4 Q-7 2.6 -3.4 0.6" fill="none" stroke="#754737" stroke-width="0.45" id="paupiere-basse-r" />
          </g>
          <g id="arcade-r" transform="scale(-1 1)">
            <path id="sourcil-r" d="M-12 -9 Q-7.2 -12 -2.2 -9.4" fill="none" stroke="#754737" stroke-width="1.1" stroke-linecap="round" />
          </g>
          <g id="lunettes">
            </g>
          <g id="nez">
            <path d="M-1.2 1.4 Q-1.6 3.4 -1.9 5" fill="none" stroke="#754737" stroke-width="0.45" stroke-linecap="round" opacity="0.55" />
            <ellipse cx="0" cy="5.6" rx="1.5" ry="1.1" fill="#fff" opacity="0.14" />
            <path d="M-1.3 6 Q-2.6 6 -2.5 7 Q-2.2 7.5 -1.6 7.3 M1.3 6 Q2.6 6 2.5 7 Q2.2 7.5 1.6 7.3" fill="none" stroke="#754737" stroke-width="0.5" stroke-linecap="round" />
            <ellipse cx="-0.95" cy="7" rx="0.55" ry="0.35" fill="#754737" />
            <ellipse cx="0.95" cy="7" rx="0.55" ry="0.35" fill="#754737" />
          </g>
          <g id="levres-repos">
            <path d="M-4.8 10.9 Q-3 10 -1.3 10.2 Q0 9.8 1.3 10.2 Q3 10 4.8 10.9 Q2.5 11.3 0 11.2 Q-2.5 11.3 -4.8 10.9 Z" fill="#a55651" />
            <path d="M-4.6 11 Q0 11.6 4.6 11 Q3.6 13.3 0 13.4 Q-3.6 13.3 -4.6 11 Z" fill="#c87c6d" />
            <ellipse cx="0" cy="12.2" rx="1.6" ry="0.4" fill="#fff" opacity="0.3" />
            <path d="M-5 10.9 Q0 11.8 5 10.9" fill="none" stroke="#754737" stroke-width="0.4" stroke-linecap="round" />
            <path d="M-5.2 10.6 Q-5.7 10.2 -5.9 9.8 M5.2 10.6 Q5.7 10.2 5.9 9.8" fill="none" stroke="#754737" stroke-width="0.35" stroke-linecap="round" opacity="0.6" />
            <ellipse cx="0" cy="14.4" rx="2.4" ry="0.45" fill="#754737" opacity="0.18" />
          </g>
          <g id="bouche" opacity="0">
            <path id="levre-haute" fill="#a55651" />
            <path id="levre-basse" fill="#c87c6d" />
            <path id="cavite" fill="#421d2e" stroke="#754737" stroke-width="0.26" />
            <g id="interieur" clip-path="url(#clip-bouche)">
              <path id="dents" fill="#fbede6" />
              <path id="langue" fill="#ba566f" />
            </g>
            <path id="reflet-levre" stroke="#fae5db" stroke-width="0.29" opacity="0.34" fill="none" stroke-linecap="round" />
          </g>
        </g>
        <g id="coiffure">
          <path d="M-12.9 1.6 Q-17.8 -10.4 -11.3 -16.3 Q-6.2 -21.2 .3 -20.5 Q11.6 -20.9 15.3 -9.6 L13.3 2.3 L11.5 -8.5 Q6.2 -10.9 4.6 -14.5 Q-1.4 -10.1 -9.9 -8.7 L-12.9 1.6Z" fill="#30384f" />
          <path d="M-12.7 -12.8 Q-4.5 -18.6 5.5 -17.7 M-8.9 -15.8 Q-4.3 -19.9 1.2 -19.2" fill="none" stroke="#56637a" stroke-width=".77" stroke-linecap="round" />
          <path d="M-14.4 -8.9 Q-4 -14.2 13.7 -13 L14.6 -10.2 Q-1 -11.5 -14.1 -5.7Z" fill="#c5db63" />
          <path d="M-13.6 4 L-12.9 4.5 M13.6 4 L12.9 4.5" stroke="#f7c4b0" stroke-width="1.55" stroke-linecap="round" />
        </g>
      </g>
    </g>
  </g>
</svg>

""",
        "monique" to """
<svg xmlns="http://www.w3.org/2000/svg" id="lectura-char" viewBox="-101 -32 202 288" role="img" aria-label="Monique">
  <title>Monique</title>
  <desc>Monique dans Lectura. Un style classique : chignon, lunettes fines, blazer prune et pantalon à plis.</desc>
  <defs>
    <g id="handL">
      <path d="M-3.1 -3.2 L3.1 -3.2 L3.2 0.4 L-3.2 0.4 Z" fill="#70334b" />
      <path d="M-2.4 0 Q-3.1 4 -2.9 7.8 L2.7 7.6 Q3 4 2.2 0 Z" fill="#9d634b" />
      <path d="M0.6 0 Q1.2 4 0.9 7.7 L2.7 7.6 Q3 4 2.2 0 Z" fill="#000" opacity="0.12" />
      <g fill="none" stroke-linecap="round">
        <path d="M0.1 7.8 Q-0.1 10.4 1.3 11.8" stroke="#54332e" stroke-width="2.9" />
        <path d="M0.1 7.8 Q-0.1 10.4 1.3 11.8" stroke="#9d634b" stroke-width="2.4" />
        <path d="M-0.5 7.8 Q-0.6 11.4 1.5 13" stroke="#54332e" stroke-width="3.1" />
        <path d="M-0.5 7.8 Q-0.6 11.4 1.5 13" stroke="#9d634b" stroke-width="2.6" />
        <path d="M-1 7.8 Q-1.1 12.2 1.4 14.4" stroke="#54332e" stroke-width="3.2" />
        <path d="M-1 7.8 Q-1.1 12.2 1.4 14.4" stroke="#9d634b" stroke-width="2.7" />
        <path d="M-1.5 7.6 Q-1.7 11.4 0.5 13.2" stroke="#54332e" stroke-width="3.3" />
        <path d="M-1.5 7.6 Q-1.7 11.4 0.5 13.2" stroke="#9d634b" stroke-width="2.8" />
        <path d="M-2.8 9.6 L-0.7 9.7 M-2.5 11.5 L-0.6 11.8" stroke="#54332e" stroke-width="0.3" opacity="0.8" />
        <path d="M-2.3 8.6 L-2.1 9.2 M-2.9 10.5 L-2.6 11" stroke="#fff" stroke-width="0.3" opacity="0.3" />
        <path d="M0.5 2 Q0.9 5.4 1 8.2" stroke="#54332e" stroke-width="3" />
        <path d="M0.5 2 Q0.9 5.4 1 8.2" stroke="#bc8063" stroke-width="2.5" />
      </g>
      <ellipse cx="1" cy="8.5" rx="0.9" ry="0.7" fill="#bc8063" opacity="0.85" />
      <ellipse cx="1.3" cy="3.4" rx="1.5" ry="3" fill="#bc8063" opacity="0.4" />
    </g>
    <clipPath id="cadre-iris-l">
      <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-4.6 2.2 -7 2.2 Q-9.6 1.6 -10.6 -1.6 Z" fill="#fff" id="limite-l" />
    </clipPath>
    <clipPath id="cadre-iris-r">
      <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-4.6 2.2 -7 2.2 Q-9.6 1.6 -10.6 -1.6 Z" fill="#fff" id="limite-r" />
    </clipPath>
    <clipPath id="clip-bouche">
      <path id="bord-bouche" />
    </clipPath>
  </defs>
  <g id="aicha-sol" fill="#090718" display="none" aria-hidden="true">
    <ellipse id="ombre-appui" cy="232" rx="35" ry="3.1" opacity="0.53" />
    <ellipse id="ombre-chaussure-l" ry="1.35" />
    <ellipse id="ombre-chaussure-r" ry="1.35" />
  </g>
  <g id="pantalon">
    <path d="M-18 73 Q-25 80 -26 99 Q-25 124 -20.5 149 Q-18.5 166 -18.5 180 L-16.1 220 L-4.5 220 Q-3.4 201 -3.4 180 Q-2.8 160 -3.4 145 Q-2.6 125 0 107 Q2.6 125 3.4 145 Q2.8 160 3.4 180 Q3.4 201 4.5 220 L16.1 220 L18.5 180 Q18.5 166 20.5 149 Q25 124 26 99 Q25 80 18 73Z" fill="#3b2d47" />
    <path d="M-17.7 82 L17.7 82 L19.8 86 L-19.8 86Z" fill="#6c4d65" />
    <path d="M-11.7 89 Q-15 112 -13.3 135 Q-12 157 -12.6 181 L-11.5 216 M11.7 89 Q15 112 13.3 135 Q12 157 12.6 181 L11.5 216" stroke="#7a637d" fill="none" stroke-width=".9" stroke-linecap="round" />
    <path d="M-15.6 218 L-4.3 218 M15.6 218 L4.3 218" stroke="#59425c" stroke-width="1.2" />
    <g id="liseres-r" transform="scale(-1 1)" />
  </g>
  <g id="chaussure-l">
    <path d="M-16 214 L-5.5 214 L-5 221 Q-2 223 -2.7 228 L-3.6 230.1 L-18.7 230.1 L-19 226.8 Q-19.5 222.1 -16.1 220Z" fill="#542d42" />
    <path d="M-18.8 226.5 Q-15.8 224.2 -10.6 224.2 Q-4.5 224.1 -2.8 227.2 L-3.2 229.5 L-18.8 229.5Z" fill="#7a465a" />
    <path d="M-18.9 229 L-2.9 229 L-3.3 231 L-18.4 231Z" fill="#301e32" />
    <path d="M-14.2 222.5 L-7.6 222.5" stroke="#dfb184" stroke-width=".95" stroke-linecap="round" />
  </g>
  <g id="chaussure-r">
    <g transform="scale(-1 1)">
      <path d="M-16 214 L-5.5 214 L-5 221 Q-2 223 -2.7 228 L-3.6 230.1 L-18.7 230.1 L-19 226.8 Q-19.5 222.1 -16.1 220Z" fill="#542d42" />
      <path d="M-18.8 226.5 Q-15.8 224.2 -10.6 224.2 Q-4.5 224.1 -2.8 227.2 L-3.2 229.5 L-18.8 229.5Z" fill="#7a465a" />
      <path d="M-18.9 229 L-2.9 229 L-3.3 231 L-18.4 231Z" fill="#301e32" />
      <path d="M-14.2 222.5 L-7.6 222.5" stroke="#dfb184" stroke-width=".95" stroke-linecap="round" />
    </g>
  </g>
  <g id="bassin">
    <g id="buste">
      <path d="M-5.6 9 L5.6 9 Q5.4 17 6.4 22 Q8 26 12 29 L-12 29 Q-8 26 -6.4 22 Q-5.4 17 -5.6 9 Z" fill="#9d634b" id="cou" />
      <path id="cou-ombre" fill="#54332e" opacity="0.22" d="M-5.6 10 L5.6 10 Q5.4 17 6 20.7 Q1.1 19.1 -6.2 24 Q-5.6 18 -5.6 10Z" />
      <g id="bras-l">
        <path d="M-16.5 34.2 Q-17.3 51.6 -23.3 71 Q-24.8 85.9 -28.6 102 L-37 101.5 Q-37.4 86 -34.7 70 Q-34.9 54 -29.8 34.9 Q-24.5 26.5 -16.5 34.2Z" fill="#a4546a" />
        <path d="M-17.2 35.6 Q-17.8 54.1 -23.7 70.9 Q-25 86.4 -29 101.9 L-31.3 101.8 Q-29.6 87.9 -27.8 71 Q-24 54.1 -22.1 34.6Z" fill="#71364d" opacity=".58" />
        <ellipse cx="-25" cy="40" rx="2.65" ry="5.5" fill="#fff" opacity=".1" transform="rotate(20 -25 40)" />
        <path d="M-29.2 37 Q-32.4 48.5 -33.4 59" fill="none" stroke="#d9ae97" stroke-width=".8" stroke-linecap="round" opacity=".82" />
        <path d="M-34.3 68.2 Q-30.6 69.8 -26.7 69 M-33.7 71.1 Q-30.3 72.7 -26.4 71.7" fill="none" stroke="#71364d" stroke-width=".68" stroke-linecap="round" opacity=".8" />
        <path d="M-35.6 97.2 L-29.2 97.7 M-35.5 99.3 L-29.6 99.7" fill="none" stroke="#d68a94" stroke-width=".62" stroke-linecap="round" />
        <g id="poignet-l" transform="translate(-33.1 101.7) rotate(7.1)">
          <use id="profil-l" href="#handL" />
          <g id="paume-l" opacity="0">
          <ellipse id="ombre-main-l" cx="0.28" cy="9.65" rx="4.25" ry="3.75" fill="#130d18" opacity="0" />
            <path id="pouce-l" fill="none" stroke="#9d634b" stroke-width="2.7" stroke-linecap="round" />
            <path id="doigt-l-0" fill="none" stroke="#9d634b" stroke-linecap="round" stroke-width="1.75" />
            <path id="doigt-l-1" fill="none" stroke="#9d634b" stroke-linecap="round" stroke-width="1.95" />
            <path id="doigt-l-2" fill="none" stroke="#9d634b" stroke-linecap="round" stroke-width="1.95" />
            <path id="doigt-l-3" fill="none" stroke="#9d634b" stroke-linecap="round" stroke-width="1.65" />
            <path id="main-l" d="M-2.8 -1 Q-3.65 1 -4 5.8 Q-3.9 8.4 -.6 9.3 Q3.4 8.9 4.05 6.3 Q4.9 4 3.3 2 L2.15 -.65 Z" fill="#9d634b" />
            <path id="lignes-l" d="M-2.8 4.3 Q0 3.2 2.2 4.1 M.1 7.1 Q1.7 5.5 2.95 4.8" fill="none" stroke="#54332e" stroke-width="0.3" stroke-linecap="round" opacity="0.75" />
            <path id="manche-l" d="M-3.1 -3.1 L3.1 -3.1 L3.3 .35 L-3.3 .35 Z" fill="#70334b" />
          </g>
        </g>
      </g>
      <g id="bras-r" transform="scale(-1 1)">
        <path d="M-16.5 34.2 Q-17.3 51.6 -23.3 71 Q-24.8 85.9 -28.6 102 L-37 101.5 Q-37.4 86 -34.7 70 Q-34.9 54 -29.8 34.9 Q-24.5 26.5 -16.5 34.2Z" fill="#a4546a" />
        <path d="M-17.2 35.6 Q-17.8 54.1 -23.7 70.9 Q-25 86.4 -29 101.9 L-31.3 101.8 Q-29.6 87.9 -27.8 71 Q-24 54.1 -22.1 34.6Z" fill="#71364d" opacity=".58" />
        <ellipse cx="-25" cy="40" rx="2.65" ry="5.5" fill="#fff" opacity=".1" transform="rotate(20 -25 40)" />
        <path d="M-29.2 37 Q-32.4 48.5 -33.4 59" fill="none" stroke="#d9ae97" stroke-width=".8" stroke-linecap="round" opacity=".82" />
        <path d="M-34.3 68.2 Q-30.6 69.8 -26.7 69 M-33.7 71.1 Q-30.3 72.7 -26.4 71.7" fill="none" stroke="#71364d" stroke-width=".68" stroke-linecap="round" opacity=".8" />
        <path d="M-35.6 97.2 L-29.2 97.7 M-35.5 99.3 L-29.6 99.7" fill="none" stroke="#d68a94" stroke-width=".62" stroke-linecap="round" />
        <g id="poignet-r" transform="translate(-33.1 101.7) rotate(7.1)">
          <use id="profil-r" href="#handL" />
          <g id="paume-r" opacity="0">
          <ellipse id="ombre-main-r" cx="0.28" cy="9.65" rx="4.25" ry="3.75" fill="#130d18" opacity="0" />
            <path id="pouce-r" fill="none" stroke="#9d634b" stroke-width="2.7" stroke-linecap="round" />
            <path id="doigt-r-0" fill="none" stroke="#9d634b" stroke-linecap="round" stroke-width="1.75" />
            <path id="doigt-r-1" fill="none" stroke="#9d634b" stroke-linecap="round" stroke-width="1.95" />
            <path id="doigt-r-2" fill="none" stroke="#9d634b" stroke-linecap="round" stroke-width="1.95" />
            <path id="doigt-r-3" fill="none" stroke="#9d634b" stroke-linecap="round" stroke-width="1.65" />
            <path id="main-r" d="M-2.8 -1 Q-3.65 1 -4 5.8 Q-3.9 8.4 -.6 9.3 Q3.4 8.9 4.05 6.3 Q4.9 4 3.3 2 L2.15 -.65 Z" fill="#9d634b" />
            <path id="lignes-r" d="M-2.8 4.3 Q0 3.2 2.2 4.1 M.1 7.1 Q1.7 5.5 2.95 4.8" fill="none" stroke="#54332e" stroke-width="0.3" stroke-linecap="round" opacity="0.75" />
            <path id="manche-r" d="M-3.1 -3.1 L3.1 -3.1 L3.3 .35 L-3.3 .35 Z" fill="#70334b" />
          </g>
        </g>
      </g>
      <g id="sweat">
        <path d="M-10.2 26 Q-18 27 -23.8 32 L-21 43 Q-18 49 -18.7 59 L-21.3 82 Q-9 85 0 81 Q9 85 21.3 82 L18.7 59 Q18 49 21 43 L23.8 32 Q18 27 10.2 26 L7 26 Q0 29 -7 26Z" fill="#91475e" />
        <path d="M0 28 L10 26 Q19 28 23 33 Q20 43 18.7 54 Q18 63 21.3 82 Q9 85 0 81Z" fill="#78384f" />
        <path d="M-7.4 26.5 Q0 31 7.4 26.5 L11 51 L7.4 68 L-7.4 68 L-10.8 51Z" fill="#f2ded0" />
        <path d="M-9.2 30 Q0 33.4 9.2 30 M-9.3 33 Q0 36 9.3 33" stroke="#c3a4a0" stroke-width=".65" fill="none" />
        <path d="M-12.3 26.4 L-7 27 L-5 39 L1 61 L-14 43 L-10 39 L-15.5 36Z" fill="#ba6474" />
        <path d="M12.3 26.4 L7 27 L5 39 L0 61 L14 43 L10 39 L15.5 36Z" fill="#a65b70" />
        <path d="M0 61 L-.7 81 M-18 65 L-9.2 66 M17 65 L9.2 66" fill="none" stroke="#5c2d45" stroke-width="1.35" stroke-linecap="round" />
        <path d="M-17.7 63.8 L-9.3 65.2 M16.8 63.8 L9.3 65.2 M-20.5 80.1 Q-11 81.9 -6 80.2" fill="none" stroke="#d68a94" stroke-width=".65" stroke-linecap="round" />
        <circle cx="2.5" cy="64.2" r="1.3" fill="#e1b478" />
        <circle cx="2.2" cy="73" r="1.3" fill="#e1b478" />
        <path d="M13 41 L16 44 L13 47 L10 44Z" fill="#efd29b" />
        <circle cx="13" cy="44" r="1" fill="#ba6474" />
        <path d="M-2.6 33 L-3 49 M2.6 33 L3 49" stroke="#e8e4da" stroke-width="0.8" stroke-linecap="round" id="cordons" display="none" />
        <circle cx="-3" cy="49.5" r="0.9" fill="#e8e4da" id="embout-l" display="none" />
        <circle cx="3" cy="49.5" r="0.9" fill="#e8e4da" id="embout-r" display="none" />
      </g>
      <g id="tete">
        <path d="M1 -13 Q5 -26 14 -25 Q24 -24 23 -14 Q21 -6 13 -6Z" fill="#35232e" />
        <path d="M6 -20 Q14 -25 19 -20 M9 -17 Q16 -21 20 -16" fill="none" stroke="#73505a" stroke-width=".8" stroke-linecap="round" />
        <path d="M-13.5 2 Q-17 -15 -6 -20 Q0 -23 9 -19 Q16 -14 14 2 L12.8 7 L-12.8 7Z" fill="#3e2936" />
        <g id="tresses-l">
          <g id="tresse-l-0" fill="none" stroke-dasharray="2.4 .7">
            </g>
          <g id="tresse-l-1" fill="none" stroke-dasharray="2.4 .7">
            </g>
          <g id="tresse-l-2" fill="none" stroke-dasharray="2.4 .7">
            </g>
        </g>
        <g id="tresses-r" transform="scale(-1 1)">
          <g id="tresse-r-0" fill="none" stroke-dasharray="2.4 .7">
            </g>
          <g id="tresse-r-1" fill="none" stroke-dasharray="2.4 .7">
            </g>
          <g id="tresse-r-2" fill="none" stroke-dasharray="2.4 .7">
            </g>
        </g>
        <ellipse cx="-12.6" cy="2" rx="1.8" ry="3" fill="#9d634b" />
        <ellipse cx="12.6" cy="2" rx="1.8" ry="3" fill="#9d634b" />
        <path d="M-12.5 -4 Q-12.7 3 -10.5 8.5 Q-8.3 13.5 -4.2 16 Q-2 17.2 0 17.2 Q2 17.2 4.2 16 Q8.3 13.5 10.5 8.5 Q12.7 3 12.5 -4 Q12.3 -16.5 0 -17 Q-12.3 -16.5 -12.5 -4 Z" fill="#9d634b" id="visage-peau" />
        <path d="M3 -16.5 Q12.3 -16 12.5 -4 Q12.7 3 10.5 8.5 Q8.3 13.5 4.2 16 Q2 17.2 0 17.2 Q6 8 4 -2 Z" fill="#000" opacity="0.07" id="visage-ombre" />
        <g id="plan-visage">
          <g id="joues">
            <path d="M-10 4 Q-8.3 9 -4.6 12.8 M10 4 Q8.3 9 4.6 12.8" fill="none" stroke="#54332e" stroke-width="1.2" stroke-linecap="round" opacity="0.18" />
            <ellipse cx="-7.2" cy="5.8" rx="2.4" ry="1.3" fill="#d0606a" opacity="0.16" />
            <ellipse cx="7.2" cy="5.8" rx="2.4" ry="1.3" fill="#d0606a" opacity="0.16" />
          </g>
          <g id="front" opacity="0" fill="none" stroke="#54332e" stroke-width="0.33" stroke-linecap="round">
            <path id="pli-front-haut" d="M-3.8 -10.7 Q-.5 -11.64 3.94 -11.12" />
            <path id="pli-front-bas" d="M-3.3 -9.87 Q-.5 -10.61 3.55 -10.19" />
          </g>
          <path id="pli-concentration" d="M-.6 -9.4 Q-1.55 -8.3 -1.15 -7.4 M.58 -9.35 Q1.32 -8.82 1.13 -7.85" fill="none" stroke="#54332e" stroke-width="0.31" stroke-linecap="round" opacity="0" />
          <g id="oeil-l">
            <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-4.6 2.2 -7 2.2 Q-9.6 1.6 -10.6 -1.6 Z" fill="#fff" id="blanc-l" />
            <g id="masque-iris-l" clip-path="url(#cadre-iris-l)">
              <g id="iris-l">
                <circle cx="-6.2" cy="-1.4" r="2.3" fill="#745039" />
                <ellipse cx="-6.2" cy="-0.2" rx="1.6" ry="1.1" fill="#b78648" opacity="0.65" />
                <circle cx="-6.2" cy="-1.4" r="2.3" fill="none" stroke="#342837" stroke-width="0.5" />
                <circle cx="-6.2" cy="-1.4" r="0.9" fill="#000" />
                <circle cx="-5.4" cy="-2.4" r="0.8" fill="#fff" />
                <circle cx="-7.1" cy="-0.5" r="0.4" fill="#fff" opacity="0.75" />
              </g>
            </g>
            <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-5 -3.4 -6.4 -3.6 Q-9 -3.6 -10.6 -1.6 Z" fill="#000" opacity="0.14" id="ombre-paupiere-l" />
            <path d="M-10.9 -1.8 Q-8.6 -5.8 -5.8 -5.5 Q-3.2 -5.2 -2.2 -0.4" fill="none" stroke="#1f1410" stroke-width="1.4" stroke-linecap="round" id="paupiere-haute-l" />
            <path d="M-10.9 -1.8 L-11.9 -2.5" stroke="#1f1410" stroke-width="0.9" stroke-linecap="round" id="cil-l" />
            <path d="M-9.8 -0.4 Q-7 2.6 -3.4 0.6" fill="none" stroke="#54332e" stroke-width="0.45" id="paupiere-basse-l" />
          </g>
          <g id="arcade-l">
            <path id="sourcil-l" d="M-12 -9 Q-7.2 -12 -2.2 -9.4" fill="none" stroke="#54332e" stroke-width="1.1" stroke-linecap="round" />
          </g>
          <g id="oeil-r" transform="scale(-1 1)">
            <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-4.6 2.2 -7 2.2 Q-9.6 1.6 -10.6 -1.6 Z" fill="#fff" id="blanc-r" />
            <g id="masque-iris-r" clip-path="url(#cadre-iris-r)">
              <g id="iris-r">
                <circle cx="-6.2" cy="-1.4" r="2.3" fill="#745039" />
                <ellipse cx="-6.2" cy="-0.2" rx="1.6" ry="1.1" fill="#b78648" opacity="0.65" />
                <circle cx="-6.2" cy="-1.4" r="2.3" fill="none" stroke="#342837" stroke-width="0.5" />
                <circle cx="-6.2" cy="-1.4" r="0.9" fill="#000" />
                <circle cx="-5.4" cy="-2.4" r="0.8" fill="#fff" />
                <circle cx="-7.1" cy="-0.5" r="0.4" fill="#fff" opacity="0.75" />
              </g>
            </g>
            <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-5 -3.4 -6.4 -3.6 Q-9 -3.6 -10.6 -1.6 Z" fill="#000" opacity="0.14" id="ombre-paupiere-r" />
            <path d="M-10.9 -1.8 Q-8.6 -5.8 -5.8 -5.5 Q-3.2 -5.2 -2.2 -0.4" fill="none" stroke="#1f1410" stroke-width="1.4" stroke-linecap="round" id="paupiere-haute-r" />
            <path d="M-10.9 -1.8 L-11.9 -2.5" stroke="#1f1410" stroke-width="0.9" stroke-linecap="round" id="cil-r" />
            <path d="M-9.8 -0.4 Q-7 2.6 -3.4 0.6" fill="none" stroke="#54332e" stroke-width="0.45" id="paupiere-basse-r" />
          </g>
          <g id="arcade-r" transform="scale(-1 1)">
            <path id="sourcil-r" d="M-12 -9 Q-7.2 -12 -2.2 -9.4" fill="none" stroke="#54332e" stroke-width="1.1" stroke-linecap="round" />
          </g>
          <g id="lunettes">
            <path d="M-10.5 -6.12 Q-6.5 -7.3 -2.4 -5.3 L-1.6 -1.9 Q-1.2 3.4 -6 4.5 Q-11.7 5.1 -12.3 -.7 L-11.7 -4.6Z M10.5 -6.12 Q6.5 -7.3 2.4 -5.3 L1.6 -1.9 Q1.2 3.4 6 4.5 Q11.7 5.1 12.3 -.7 L11.7 -4.6Z" fill="#f7d4a9" fill-opacity=".09" stroke="#e2bc83" stroke-width=".75" />
            <path d="M-1.6 -2 Q0 -3.3 1.6 -2 M-12.3 -2.4 L-13.6 -2.5 M12.3 -2.4 L13.6 -2.5" fill="none" stroke="#f2d59f" stroke-width=".65" stroke-linecap="round" />
          </g>
          <g id="nez">
            <path d="M-1.2 1.4 Q-1.6 3.4 -1.9 5" fill="none" stroke="#54332e" stroke-width="0.45" stroke-linecap="round" opacity="0.55" />
            <ellipse cx="0" cy="5.6" rx="1.5" ry="1.1" fill="#fff" opacity="0.14" />
            <path d="M-1.3 6 Q-2.6 6 -2.5 7 Q-2.2 7.5 -1.6 7.3 M1.3 6 Q2.6 6 2.5 7 Q2.2 7.5 1.6 7.3" fill="none" stroke="#54332e" stroke-width="0.5" stroke-linecap="round" />
            <ellipse cx="-0.95" cy="7" rx="0.55" ry="0.35" fill="#54332e" />
            <ellipse cx="0.95" cy="7" rx="0.55" ry="0.35" fill="#54332e" />
          </g>
          <g id="levres-repos">
            <path d="M-4.8 10.9 Q-3 10 -1.3 10.2 Q0 9.8 1.3 10.2 Q3 10 4.8 10.9 Q2.5 11.3 0 11.2 Q-2.5 11.3 -4.8 10.9 Z" fill="#8f414e" />
            <path d="M-4.6 11 Q0 11.6 4.6 11 Q3.6 13.3 0 13.4 Q-3.6 13.3 -4.6 11 Z" fill="#b46a6d" />
            <ellipse cx="0" cy="12.2" rx="1.6" ry="0.4" fill="#fff" opacity="0.3" />
            <path d="M-5 10.9 Q0 11.8 5 10.9" fill="none" stroke="#54332e" stroke-width="0.4" stroke-linecap="round" />
            <path d="M-5.2 10.6 Q-5.7 10.2 -5.9 9.8 M5.2 10.6 Q5.7 10.2 5.9 9.8" fill="none" stroke="#54332e" stroke-width="0.35" stroke-linecap="round" opacity="0.6" />
            <ellipse cx="0" cy="14.4" rx="2.4" ry="0.45" fill="#54332e" opacity="0.18" />
          </g>
          <g id="bouche" opacity="0">
            <path id="levre-haute" fill="#8f414e" />
            <path id="levre-basse" fill="#b46a6d" />
            <path id="cavite" fill="#421d2e" stroke="#54332e" stroke-width="0.26" />
            <g id="interieur" clip-path="url(#clip-bouche)">
              <path id="dents" fill="#fbede6" />
              <path id="langue" fill="#ba566f" />
            </g>
            <path id="reflet-levre" stroke="#fae5db" stroke-width="0.29" opacity="0.34" fill="none" stroke-linecap="round" />
          </g>
        </g>
        <g id="coiffure">
          <path d="M-13 1 Q-16.9 -8 -12.8 -14.3 Q-10 -20.5 -1 -20.1 Q10 -20.7 13 -13.7 Q16.3 -7 12.6 .8 Q12.4 -8.3 7.8 -12.3 Q3.2 -8.7 -5.3 -10.9 Q-10 -9.4 -13 1Z" fill="#402a36" />
          <path d="M-12.8 -7.4 Q-9 -16.1 .9 -16.3 Q4.2 -16.2 7.8 -13.3 M-11.7 -10.1 Q-7.1 -18.5 .4 -18.1" fill="none" stroke="#81545d" stroke-width=".6" stroke-linecap="round" />
          <path d="M-13.1 4 Q-16.7 6.7 -14.7 10.1 Q-13.2 11.8 -12 8.6 M13.1 4 Q16.7 6.7 14.7 10.1 Q13.2 11.8 12 8.6" fill="none" stroke="#e3b778" stroke-width="1.1" stroke-linecap="round" />
          <circle cx="-13.5" cy="4.2" r=".7" fill="#ffe2ab" />
          <circle cx="13.5" cy="4.2" r=".7" fill="#ffe2ab" />
        </g>
      </g>
    </g>
  </g>
</svg>

""",
        "prisca" to """
<svg xmlns="http://www.w3.org/2000/svg" id="lectura-char" viewBox="-101 -32 202 288" role="img" aria-label="Prisca">
  <title>Prisca</title>
  <desc>Prisca dans Lectura. Un style afrofuturiste : deux houppettes bouclées, bomber cobalt, pantalon cargo et baskets montantes.</desc>
  <defs>
    <g id="handL">
      <path d="M-3.1 -3.2 L3.1 -3.2 L3.2 0.4 L-3.2 0.4 Z" fill="#293555" />
      <path d="M-2.4 0 Q-3.1 4 -2.9 7.8 L2.7 7.6 Q3 4 2.2 0 Z" fill="#6e4439" />
      <path d="M0.6 0 Q1.2 4 0.9 7.7 L2.7 7.6 Q3 4 2.2 0 Z" fill="#000" opacity="0.12" />
      <g fill="none" stroke-linecap="round">
        <path d="M0.1 7.8 Q-0.1 10.4 1.3 11.8" stroke="#442d2a" stroke-width="2.9" />
        <path d="M0.1 7.8 Q-0.1 10.4 1.3 11.8" stroke="#6e4439" stroke-width="2.4" />
        <path d="M-0.5 7.8 Q-0.6 11.4 1.5 13" stroke="#442d2a" stroke-width="3.1" />
        <path d="M-0.5 7.8 Q-0.6 11.4 1.5 13" stroke="#6e4439" stroke-width="2.6" />
        <path d="M-1 7.8 Q-1.1 12.2 1.4 14.4" stroke="#442d2a" stroke-width="3.2" />
        <path d="M-1 7.8 Q-1.1 12.2 1.4 14.4" stroke="#6e4439" stroke-width="2.7" />
        <path d="M-1.5 7.6 Q-1.7 11.4 0.5 13.2" stroke="#442d2a" stroke-width="3.3" />
        <path d="M-1.5 7.6 Q-1.7 11.4 0.5 13.2" stroke="#6e4439" stroke-width="2.8" />
        <path d="M-2.8 9.6 L-0.7 9.7 M-2.5 11.5 L-0.6 11.8" stroke="#442d2a" stroke-width="0.3" opacity="0.8" />
        <path d="M-2.3 8.6 L-2.1 9.2 M-2.9 10.5 L-2.6 11" stroke="#fff" stroke-width="0.3" opacity="0.3" />
        <path d="M0.5 2 Q0.9 5.4 1 8.2" stroke="#442d2a" stroke-width="3" />
        <path d="M0.5 2 Q0.9 5.4 1 8.2" stroke="#a06754" stroke-width="2.5" />
      </g>
      <ellipse cx="1" cy="8.5" rx="0.9" ry="0.7" fill="#a06754" opacity="0.85" />
      <ellipse cx="1.3" cy="3.4" rx="1.5" ry="3" fill="#a06754" opacity="0.4" />
    </g>
    <clipPath id="cadre-iris-l">
      <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-4.6 2.2 -7 2.2 Q-9.6 1.6 -10.6 -1.6 Z" fill="#fff" id="limite-l" />
    </clipPath>
    <clipPath id="cadre-iris-r">
      <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-4.6 2.2 -7 2.2 Q-9.6 1.6 -10.6 -1.6 Z" fill="#fff" id="limite-r" />
    </clipPath>
    <clipPath id="clip-bouche">
      <path id="bord-bouche" />
    </clipPath>
  </defs>
  <g id="aicha-sol" fill="#090718" display="none" aria-hidden="true">
    <ellipse id="ombre-appui" cy="232" rx="35" ry="3.1" opacity="0.53" />
    <ellipse id="ombre-chaussure-l" ry="1.35" />
    <ellipse id="ombre-chaussure-r" ry="1.35" />
  </g>
  <g id="pantalon">
    <path d="M-18.9 72 Q-27.5 81 -29.3 102 Q-29.3 125 -23.8 145 Q-20.4 157 -21.5 173 Q-23 192 -19 210 L-16.5 219 L-5 219 Q-2.9 203 -4.1 185 Q-2.5 160 -3.3 145 Q-2.5 124 0 107 Q2.5 124 3.3 145 Q2.5 160 4.1 185 Q2.9 203 5 219 L16.5 219 L19 210 Q23 192 21.5 173 Q20.4 157 23.8 145 Q29.3 125 29.3 102 Q27.5 81 18.9 72Z" fill="#34384f" />
    <path d="M0 76 L20 76 Q28 89 28.4 105 Q27.7 129 22.3 144 Q20.4 156 21.2 174 Q22.8 193 18.4 212 L16.2 219 L10.3 219 Q10 197 11.9 187 Q12.1 165 9 146 Q8 120 0 106Z" fill="#2b3044" />
    <path d="M-27.6 108 L-16.6 106 L-15 128 L-19.6 132.2 L-26.8 131.5Z M27.6 108 L16.6 106 L15 128 L19.6 132.2 L26.8 131.5Z" fill="#505772" />
    <path d="M-28.6 106 L-16.3 104.2 L-15.8 110.9 L-28.2 112.4Z M28.6 106 L16.3 104.2 L15.8 110.9 L28.2 112.4Z" fill="#63728b" />
    <path d="M-25.4 112 L-25.1 117 M25.4 112 L25.1 117 M-17.5 155 L-9.1 155 M17.5 155 L9.1 155" fill="none" stroke="#78daca" stroke-width="1.15" stroke-linecap="round" />
    <path d="M-16.8 214 L-4.7 214 L-5 219 L-16.5 219Z M16.8 214 L4.7 214 L5 219 L16.5 219Z" fill="#28293f" />
    <g id="liseres-r" transform="scale(-1 1)" />
  </g>
  <g id="chaussure-l">
    <path d="M-16.7 213 L-4.9 213 L-4.2 219 Q-1.7 222 -2 228 L-19 228 Q-19.7 222.6 -17.2 219.7Z" fill="#414967" />
    <path d="M-17.7 221 L-14.3 218.9 L-8.3 218.9 L-4.1 221 L-5.3 224 L-16.5 224Z" fill="#6f88b1" />
    <path d="M-17.8 225 Q-10.2 222.2 -3 225.2 L-2.5 228.4 L-18.7 228.4Z" fill="#8adacc" />
    <rect x="-19" y="227.8" width="17" height="3.2" rx="1.1" fill="#dde7ef" />
    <path d="M-13.8 217.5 L-8.2 217.5 M-13.2 220.9 L-8.2 220.9" stroke="#d3eee4" stroke-width=".85" stroke-linecap="round" />
  </g>
  <g id="chaussure-r">
    <g transform="scale(-1 1)">
      <path d="M-16.7 213 L-4.9 213 L-4.2 219 Q-1.7 222 -2 228 L-19 228 Q-19.7 222.6 -17.2 219.7Z" fill="#414967" />
      <path d="M-17.7 221 L-14.3 218.9 L-8.3 218.9 L-4.1 221 L-5.3 224 L-16.5 224Z" fill="#6f88b1" />
      <path d="M-17.8 225 Q-10.2 222.2 -3 225.2 L-2.5 228.4 L-18.7 228.4Z" fill="#8adacc" />
      <rect x="-19" y="227.8" width="17" height="3.2" rx="1.1" fill="#dde7ef" />
      <path d="M-13.8 217.5 L-8.2 217.5 M-13.2 220.9 L-8.2 220.9" stroke="#d3eee4" stroke-width=".85" stroke-linecap="round" />
    </g>
  </g>
  <g id="bassin">
    <g id="buste">
      <path d="M-5.6 9 L5.6 9 Q5.4 17 6.4 22 Q8 26 12 29 L-12 29 Q-8 26 -6.4 22 Q-5.4 17 -5.6 9 Z" fill="#6e4439" id="cou" />
      <path id="cou-ombre" fill="#442d2a" opacity="0.22" d="M-5.6 10 L5.6 10 Q5.4 17 6 20.7 Q1.1 19.1 -6.2 24 Q-5.6 18 -5.6 10Z" />
      <g id="bras-l">
        <path d="M-16.6 36 Q-16.1 53 -22 70 L-28.6 100.9 L-37.7 100.3 Q-39.2 85.1 -36.4 70.8 Q-37 51.6 -30.3 34 Q-23.6 25.9 -16.6 36Z" fill="#4b60bc" />
        <path d="M-17.2 35.6 Q-17.8 54.1 -23.7 70.9 Q-25 86.4 -29 101.9 L-31.3 101.8 Q-29.6 87.9 -27.8 71 Q-24 54.1 -22.1 34.6Z" fill="#293b81" opacity=".58" />
        <ellipse cx="-25" cy="40" rx="2.65" ry="5.5" fill="#fff" opacity=".1" transform="rotate(20 -25 40)" />
        <path d="M-28.4 36 Q-31.3 43.4 -32.6 52 L-36.4 51 Q-35.9 43.9 -32.4 36Z" fill="#81eed5" stroke="none" stroke-width=".8" stroke-linecap="round" opacity=".82" />
        <path d="M-34.3 68.2 Q-30.6 69.8 -26.7 69 M-33.7 71.1 Q-30.3 72.7 -26.4 71.7" fill="none" stroke="#293b81" stroke-width=".68" stroke-linecap="round" opacity=".8" />
        <path d="M-37.5 97 L-29 97.6 L-28.6 101.2 L-37.7 100.9Z" fill="#293555" stroke="#293555" stroke-width=".62" stroke-linecap="round" />
        <g id="poignet-l" transform="translate(-33.1 101.7) rotate(7.1)">
          <use id="profil-l" href="#handL" />
          <g id="paume-l" opacity="0">
          <ellipse id="ombre-main-l" cx="0.28" cy="9.65" rx="4.25" ry="3.75" fill="#130d18" opacity="0" />
            <path id="pouce-l" fill="none" stroke="#6e4439" stroke-width="2.7" stroke-linecap="round" />
            <path id="doigt-l-0" fill="none" stroke="#6e4439" stroke-linecap="round" stroke-width="1.75" />
            <path id="doigt-l-1" fill="none" stroke="#6e4439" stroke-linecap="round" stroke-width="1.95" />
            <path id="doigt-l-2" fill="none" stroke="#6e4439" stroke-linecap="round" stroke-width="1.95" />
            <path id="doigt-l-3" fill="none" stroke="#6e4439" stroke-linecap="round" stroke-width="1.65" />
            <path id="main-l" d="M-2.8 -1 Q-3.65 1 -4 5.8 Q-3.9 8.4 -.6 9.3 Q3.4 8.9 4.05 6.3 Q4.9 4 3.3 2 L2.15 -.65 Z" fill="#6e4439" />
            <path id="lignes-l" d="M-2.8 4.3 Q0 3.2 2.2 4.1 M.1 7.1 Q1.7 5.5 2.95 4.8" fill="none" stroke="#442d2a" stroke-width="0.3" stroke-linecap="round" opacity="0.75" />
            <path id="manche-l" d="M-3.1 -3.1 L3.1 -3.1 L3.3 .35 L-3.3 .35 Z" fill="#293555" />
          </g>
        </g>
      </g>
      <g id="bras-r" transform="scale(-1 1)">
        <path d="M-16.6 36 Q-16.1 53 -22 70 L-28.6 100.9 L-37.7 100.3 Q-39.2 85.1 -36.4 70.8 Q-37 51.6 -30.3 34 Q-23.6 25.9 -16.6 36Z" fill="#4b60bc" />
        <path d="M-17.2 35.6 Q-17.8 54.1 -23.7 70.9 Q-25 86.4 -29 101.9 L-31.3 101.8 Q-29.6 87.9 -27.8 71 Q-24 54.1 -22.1 34.6Z" fill="#293b81" opacity=".58" />
        <ellipse cx="-25" cy="40" rx="2.65" ry="5.5" fill="#fff" opacity=".1" transform="rotate(20 -25 40)" />
        <path d="M-28.4 36 Q-31.3 43.4 -32.6 52 L-36.4 51 Q-35.9 43.9 -32.4 36Z" fill="#81eed5" stroke="none" stroke-width=".8" stroke-linecap="round" opacity=".82" />
        <path d="M-34.3 68.2 Q-30.6 69.8 -26.7 69 M-33.7 71.1 Q-30.3 72.7 -26.4 71.7" fill="none" stroke="#293b81" stroke-width=".68" stroke-linecap="round" opacity=".8" />
        <path d="M-37.5 97 L-29 97.6 L-28.6 101.2 L-37.7 100.9Z" fill="#293555" stroke="#293555" stroke-width=".62" stroke-linecap="round" />
        <g id="poignet-r" transform="translate(-33.1 101.7) rotate(7.1)">
          <use id="profil-r" href="#handL" />
          <g id="paume-r" opacity="0">
          <ellipse id="ombre-main-r" cx="0.28" cy="9.65" rx="4.25" ry="3.75" fill="#130d18" opacity="0" />
            <path id="pouce-r" fill="none" stroke="#6e4439" stroke-width="2.7" stroke-linecap="round" />
            <path id="doigt-r-0" fill="none" stroke="#6e4439" stroke-linecap="round" stroke-width="1.75" />
            <path id="doigt-r-1" fill="none" stroke="#6e4439" stroke-linecap="round" stroke-width="1.95" />
            <path id="doigt-r-2" fill="none" stroke="#6e4439" stroke-linecap="round" stroke-width="1.95" />
            <path id="doigt-r-3" fill="none" stroke="#6e4439" stroke-linecap="round" stroke-width="1.65" />
            <path id="main-r" d="M-2.8 -1 Q-3.65 1 -4 5.8 Q-3.9 8.4 -.6 9.3 Q3.4 8.9 4.05 6.3 Q4.9 4 3.3 2 L2.15 -.65 Z" fill="#6e4439" />
            <path id="lignes-r" d="M-2.8 4.3 Q0 3.2 2.2 4.1 M.1 7.1 Q1.7 5.5 2.95 4.8" fill="none" stroke="#442d2a" stroke-width="0.3" stroke-linecap="round" opacity="0.75" />
            <path id="manche-r" d="M-3.1 -3.1 L3.1 -3.1 L3.3 .35 L-3.3 .35 Z" fill="#293555" />
          </g>
        </g>
      </g>
      <g id="sweat">
        <path d="M-10.8 26.5 Q-20.5 26.5 -25 33.3 Q-25 42 -21.7 51.5 Q-21.5 60 -18.5 70 L18.5 70 Q21.5 60 21.7 51.5 Q25 42 25 33.3 Q20.5 26.5 10.8 26.5 Q0 32 -10.8 26.5Z" fill="#505ac2" />
        <path d="M0 30 L10.8 26.5 Q20.5 26.5 25 33.3 Q25 42 21.7 51.5 L18.5 70 L0 70Z" fill="#35449d" />
        <path d="M-10.7 27 Q-21 28 -24 34 L-21.4 38 L-9 32 L-6.4 29Z" fill="#7e90ee" />
        <path d="M10.7 27 Q21 28 24 34 L21.4 38 L9 32 L6.4 29Z" fill="#687be0" />
        <path d="M-9.7 26.5 L-5.4 25 Q0 29 5.4 25 L9.7 26.5 L7.1 32 L0 30.5 L-7.1 32Z" fill="#252849" />
        <path d="M-8.5 28.6 L-6.7 30.4 M8.5 28.6 L6.7 30.4 M-16.5 57.5 L-9 62 M16.5 57.5 L9 62" fill="none" stroke="#81eed5" stroke-width="1.25" stroke-linecap="round" />
        <path d="M-17.6 70 L17.6 70 L16.6 75 L-16.6 75Z" fill="#252849" />
        <path d="M-16.6 71.8 L17.2 71.8 M.3 31 L.3 72" stroke="#b5c1f8" stroke-width=".8" fill="none" />
        <rect x=".7" y="33.3" width="1.5" height="3.2" rx=".55" fill="#83f2dd" />
        <path d="M-15.6 40.5 L-11.5 43 L-12.4 47.6 L-18.8 47.6 L-19.6 43Z" fill="#243266" />
        <path d="M-16.7 42 L-14 42 L-15 44 L-13.6 44 L-17.5 47 L-16.6 44.5 L-18 44.5Z" fill="#d9f5a7" />
        <path d="M9 41.5 L16.5 41.5 M9 43.7 L13.4 43.7" stroke="#92e1eb" stroke-width=".75" stroke-linecap="round" />
        <path d="M-2.6 33 L-3 49 M2.6 33 L3 49" stroke="#e8e4da" stroke-width="0.8" stroke-linecap="round" id="cordons" display="none" />
        <circle cx="-3" cy="49.5" r="0.9" fill="#e8e4da" id="embout-l" display="none" />
        <circle cx="3" cy="49.5" r="0.9" fill="#e8e4da" id="embout-r" display="none" />
      </g>
      <g id="tete">
        <path d="M-16.2 -5 Q-21 -9 -23 -13 Q-25.4 -17.2 -22.8 -19.2 Q-24 -23.4 -19.6 -24.7 Q-16.6 -28.7 -12.7 -26.5 Q-9.3 -29.7 -5.9 -25.3 Q-1.9 -25.5 -.6 -20.7 Q.4 -14 -4.4 -10 L4.6 -10 Q1.6 -15 3.4 -19 Q2.8 -24 6.7 -24.6 Q8.9 -28.5 13.4 -26.8 Q17.6 -29.1 20.5 -25.2 Q25.6 -24.6 25 -19.8 Q27.2 -15.9 23.4 -12.6 Q21.5 -7.7 16 -7 L14 7 L-14 7Z" fill="#2d243f" />
        <path d="M-22 -18.7 Q-22 -22 -18.5 -22.6 Q-17.2 -25.5 -14.2 -24.7 M-13 -23 Q-10.8 -25.4 -8.3 -22.8 M-20.6 -15.2 Q-17.7 -18.6 -15.8 -15.8 M5.7 -21.4 Q7.5 -24.2 10.6 -23.7 M12.8 -24 Q17.6 -26.1 18.5 -22 M19.7 -18.7 Q22.4 -20.1 23.2 -17.1" fill="none" stroke="#696078" stroke-width="1" stroke-linecap="round" />
        <g id="tresses-l">
          <g id="tresse-l-0" fill="none" stroke-dasharray="2.4 .7">
            <path id="meche-l-0" d="M-13.4 -11.9 Q-19 -8.3 -15.6 -3.1 Q-15 -1.8 -13.8 -3.7 Q-15 -5.4 -13.4 -7Z" fill="#332943" />
          </g>
          <g id="tresse-l-1" fill="none" stroke-dasharray="2.4 .7">
            </g>
          <g id="tresse-l-2" fill="none" stroke-dasharray="2.4 .7">
            </g>
        </g>
        <g id="tresses-r" transform="scale(-1 1)">
          <g id="tresse-r-0" fill="none" stroke-dasharray="2.4 .7">
            <path d="M-14.1 -10.5 Q-18.9 -6.2 -15.1 -2.3 Q-13.1 -1.5 -13.4 -4.4 Q-15 -6.4 -13.6 -8Z" fill="#392f49" />
          </g>
          <g id="tresse-r-1" fill="none" stroke-dasharray="2.4 .7">
            </g>
          <g id="tresse-r-2" fill="none" stroke-dasharray="2.4 .7">
            </g>
        </g>
        <ellipse cx="-12.6" cy="2" rx="1.8" ry="3" fill="#6e4439" />
        <ellipse cx="12.6" cy="2" rx="1.8" ry="3" fill="#6e4439" />
        <path d="M-12.5 -4 Q-12.7 3 -10.5 8.5 Q-8.3 13.5 -4.2 16 Q-2 17.2 0 17.2 Q2 17.2 4.2 16 Q8.3 13.5 10.5 8.5 Q12.7 3 12.5 -4 Q12.3 -16.5 0 -17 Q-12.3 -16.5 -12.5 -4 Z" fill="#6e4439" id="visage-peau" />
        <path d="M3 -16.5 Q12.3 -16 12.5 -4 Q12.7 3 10.5 8.5 Q8.3 13.5 4.2 16 Q2 17.2 0 17.2 Q6 8 4 -2 Z" fill="#000" opacity="0.07" id="visage-ombre" />
        <g id="plan-visage">
          <g id="joues">
            <path d="M-10 4 Q-8.3 9 -4.6 12.8 M10 4 Q8.3 9 4.6 12.8" fill="none" stroke="#442d2a" stroke-width="1.2" stroke-linecap="round" opacity="0.18" />
            <ellipse cx="-7.2" cy="5.8" rx="2.4" ry="1.3" fill="#d0606a" opacity="0.16" />
            <ellipse cx="7.2" cy="5.8" rx="2.4" ry="1.3" fill="#d0606a" opacity="0.16" />
            <path d="M-10.1 4.6 Q-8.8 4.1 -7.7 4.9 M10.1 4.6 Q8.8 4.1 7.7 4.9" stroke="#c37d69" stroke-width=".6" fill="none" stroke-linecap="round" />
          </g>
          <g id="front" opacity="0" fill="none" stroke="#442d2a" stroke-width="0.33" stroke-linecap="round">
            <path id="pli-front-haut" d="M-3.8 -10.7 Q-.5 -11.64 3.94 -11.12" />
            <path id="pli-front-bas" d="M-3.3 -9.87 Q-.5 -10.61 3.55 -10.19" />
          </g>
          <path id="pli-concentration" d="M-.6 -9.4 Q-1.55 -8.3 -1.15 -7.4 M.58 -9.35 Q1.32 -8.82 1.13 -7.85" fill="none" stroke="#442d2a" stroke-width="0.31" stroke-linecap="round" opacity="0" />
          <g id="oeil-l">
            <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-4.6 2.2 -7 2.2 Q-9.6 1.6 -10.6 -1.6 Z" fill="#fff" id="blanc-l" />
            <g id="masque-iris-l" clip-path="url(#cadre-iris-l)">
              <g id="iris-l">
                <circle cx="-6.2" cy="-1.4" r="2.3" fill="#614035" />
                <ellipse cx="-6.2" cy="-0.2" rx="1.6" ry="1.1" fill="#b98448" opacity="0.65" />
                <circle cx="-6.2" cy="-1.4" r="2.3" fill="none" stroke="#342837" stroke-width="0.5" />
                <circle cx="-6.2" cy="-1.4" r="0.9" fill="#000" />
                <circle cx="-5.4" cy="-2.4" r="0.8" fill="#fff" />
                <circle cx="-7.1" cy="-0.5" r="0.4" fill="#fff" opacity="0.75" />
              </g>
            </g>
            <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-5 -3.4 -6.4 -3.6 Q-9 -3.6 -10.6 -1.6 Z" fill="#000" opacity="0.14" id="ombre-paupiere-l" />
            <path d="M-10.9 -1.8 Q-8.6 -5.8 -5.8 -5.5 Q-3.2 -5.2 -2.2 -0.4" fill="none" stroke="#1f1410" stroke-width="1.4" stroke-linecap="round" id="paupiere-haute-l" />
            <path d="M-10.9 -1.8 L-11.9 -2.5" stroke="#1f1410" stroke-width="0.9" stroke-linecap="round" id="cil-l" />
            <path d="M-9.8 -0.4 Q-7 2.6 -3.4 0.6" fill="none" stroke="#442d2a" stroke-width="0.45" id="paupiere-basse-l" />
          </g>
          <g id="arcade-l">
            <path id="sourcil-l" d="M-12 -9 Q-7.2 -12 -2.2 -9.4" fill="none" stroke="#442d2a" stroke-width="1.1" stroke-linecap="round" />
          </g>
          <g id="oeil-r" transform="scale(-1 1)">
            <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-4.6 2.2 -7 2.2 Q-9.6 1.6 -10.6 -1.6 Z" fill="#fff" id="blanc-r" />
            <g id="masque-iris-r" clip-path="url(#cadre-iris-r)">
              <g id="iris-r">
                <circle cx="-6.2" cy="-1.4" r="2.3" fill="#614035" />
                <ellipse cx="-6.2" cy="-0.2" rx="1.6" ry="1.1" fill="#b98448" opacity="0.65" />
                <circle cx="-6.2" cy="-1.4" r="2.3" fill="none" stroke="#342837" stroke-width="0.5" />
                <circle cx="-6.2" cy="-1.4" r="0.9" fill="#000" />
                <circle cx="-5.4" cy="-2.4" r="0.8" fill="#fff" />
                <circle cx="-7.1" cy="-0.5" r="0.4" fill="#fff" opacity="0.75" />
              </g>
            </g>
            <path d="M-10.6 -1.6 Q-8.6 -5.2 -5.8 -5 Q-3.4 -4.8 -2.4 -0.4 Q-5 -3.4 -6.4 -3.6 Q-9 -3.6 -10.6 -1.6 Z" fill="#000" opacity="0.14" id="ombre-paupiere-r" />
            <path d="M-10.9 -1.8 Q-8.6 -5.8 -5.8 -5.5 Q-3.2 -5.2 -2.2 -0.4" fill="none" stroke="#1f1410" stroke-width="1.4" stroke-linecap="round" id="paupiere-haute-r" />
            <path d="M-10.9 -1.8 L-11.9 -2.5" stroke="#1f1410" stroke-width="0.9" stroke-linecap="round" id="cil-r" />
            <path d="M-9.8 -0.4 Q-7 2.6 -3.4 0.6" fill="none" stroke="#442d2a" stroke-width="0.45" id="paupiere-basse-r" />
          </g>
          <g id="arcade-r" transform="scale(-1 1)">
            <path id="sourcil-r" d="M-12 -9 Q-7.2 -12 -2.2 -9.4" fill="none" stroke="#442d2a" stroke-width="1.1" stroke-linecap="round" />
          </g>
          <g id="lunettes">
            </g>
          <g id="nez">
            <path d="M-1.2 1.4 Q-1.6 3.4 -1.9 5" fill="none" stroke="#442d2a" stroke-width="0.45" stroke-linecap="round" opacity="0.55" />
            <ellipse cx="0" cy="5.6" rx="1.5" ry="1.1" fill="#fff" opacity="0.14" />
            <path d="M-1.3 6 Q-2.6 6 -2.5 7 Q-2.2 7.5 -1.6 7.3 M1.3 6 Q2.6 6 2.5 7 Q2.2 7.5 1.6 7.3" fill="none" stroke="#442d2a" stroke-width="0.5" stroke-linecap="round" />
            <ellipse cx="-0.95" cy="7" rx="0.55" ry="0.35" fill="#442d2a" />
            <ellipse cx="0.95" cy="7" rx="0.55" ry="0.35" fill="#442d2a" />
          </g>
          <g id="levres-repos">
            <path d="M-4.8 10.9 Q-3 10 -1.3 10.2 Q0 9.8 1.3 10.2 Q3 10 4.8 10.9 Q2.5 11.3 0 11.2 Q-2.5 11.3 -4.8 10.9 Z" fill="#884057" />
            <path d="M-4.6 11 Q0 11.6 4.6 11 Q3.6 13.3 0 13.4 Q-3.6 13.3 -4.6 11 Z" fill="#ae6071" />
            <ellipse cx="0" cy="12.2" rx="1.6" ry="0.4" fill="#fff" opacity="0.3" />
            <path d="M-5 10.9 Q0 11.8 5 10.9" fill="none" stroke="#442d2a" stroke-width="0.4" stroke-linecap="round" />
            <path d="M-5.2 10.6 Q-5.7 10.2 -5.9 9.8 M5.2 10.6 Q5.7 10.2 5.9 9.8" fill="none" stroke="#442d2a" stroke-width="0.35" stroke-linecap="round" opacity="0.6" />
            <ellipse cx="0" cy="14.4" rx="2.4" ry="0.45" fill="#442d2a" opacity="0.18" />
          </g>
          <g id="bouche" opacity="0">
            <path id="levre-haute" fill="#884057" />
            <path id="levre-basse" fill="#ae6071" />
            <path id="cavite" fill="#421d2e" stroke="#442d2a" stroke-width="0.26" />
            <g id="interieur" clip-path="url(#clip-bouche)">
              <path id="dents" fill="#fbede6" />
              <path id="langue" fill="#ba566f" />
            </g>
            <path id="reflet-levre" stroke="#fae5db" stroke-width="0.29" opacity="0.34" fill="none" stroke-linecap="round" />
          </g>
        </g>
        <g id="coiffure">
          <path d="M-13.4 -1 Q-17.8 -6.5 -15.2 -13 Q-13.1 -17.7 -7.8 -17.8 Q-5 -19.5 -1.7 -18.4 Q2.3 -20.2 5.1 -18.4 Q9.8 -19.2 12.8 -15.1 Q17 -11.4 13.2 -2 Q12.7 -6.7 9.9 -8 Q8.3 -11.1 6.3 -11.4 Q3.6 -13.4 -.6 -11.8 Q-5.9 -11.3 -7.7 -13 Q-12.8 -9.1 -13.4 -1Z" fill="#3a2d49" />
          <path d="M-11.1 -13.2 Q-9.8 -16.3 -6.6 -15.7 M-4.7 -15.7 Q-2.3 -18.2 1 -16.1 M4 -16.7 Q7.7 -17.2 9.1 -14.7 M11 -11.3 Q13.4 -11.9 13.5 -9.1" stroke="#645275" stroke-width=".8" fill="none" stroke-linecap="round" />
          <path d="M-17 -10.8 L-14.1 -9.2 M17 -10.8 L14.1 -9.2" stroke="#82ebd7" stroke-width="1.35" stroke-linecap="round" />
          <path d="M-14.4 4 L-12.6 6.5 L-14.4 9 L-16.2 6.5Z M14.4 4 L16.2 6.5 L14.4 9 L12.6 6.5Z" fill="#d4e9a4" />
        </g>
      </g>
    </g>
  </g>
</svg>

""",
        "robot_lectura" to """
<svg id="lectura-char" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 240 600" role="img" aria-label="Robot Lectura">
<ellipse cx="120" cy="566" rx="102" ry="14" fill="#16141f"/>
<g id="legs" fill="#1c1830" stroke="#9b45e0" stroke-width="3">
<rect x="70" y="354" width="33" height="72" rx="16"/><rect x="136" y="354" width="33" height="72" rx="16"/>
<rect x="65" y="431" width="42" height="117" rx="20"/><rect x="131" y="431" width="42" height="117" rx="20"/>
<circle cx="86" cy="424" r="9"/><circle cx="152" cy="424" r="9"/>
</g>
<g id="arm-l" fill="#1c1830" stroke="#9b45e0" stroke-width="3">
<rect x="20" y="222" width="28" height="43" rx="14"/><rect x="20" y="267" width="28" height="58" rx="14"/></g>
<g id="arm-r" fill="#1c1830" stroke="#9b45e0" stroke-width="3">
<rect x="194" y="222" width="28" height="43" rx="14"/><rect x="194" y="267" width="28" height="58" rx="14"/></g>
<g id="body">
<rect x="62" y="222" width="117" height="132" rx="30" fill="#1c1830" stroke="#9b45e0" stroke-width="3"/>
<rect x="85" y="259" width="72" height="12" rx="6" fill="#8b3fc9"/>
<line x1="120" y1="27" x2="120" y2="58" stroke="#9b45e0" stroke-width="3"/>
<circle cx="120" cy="20" r="7" fill="#9b45e0"/>
<circle cx="120" cy="136" r="66" fill="#1c1830" stroke="#9b45e0" stroke-width="3"/>
<line x1="64" y1="122" x2="80" y2="128" stroke="#9b45e0" stroke-width="3"/>
<line x1="176" y1="128" x2="192" y2="122" stroke="#9b45e0" stroke-width="3"/>
<rect x="74" y="115" width="36" height="28" rx="12" fill="none" stroke="#9b45e0" stroke-width="3"/>
<rect x="130" y="115" width="36" height="28" rx="12" fill="none" stroke="#9b45e0" stroke-width="3"/>
<line x1="110" y1="129" x2="130" y2="129" stroke="#9b45e0" stroke-width="3"/>
<path id="brow-l" d="M82 108 Q92 100 102 108" fill="none" stroke="#9b45e0" stroke-width="3" stroke-linecap="round"/>
<path id="brow-r" d="M138 108 Q148 100 158 108" fill="none" stroke="#9b45e0" stroke-width="3" stroke-linecap="round"/>
<circle id="eye-l" cx="92" cy="129" r="11" fill="#3ddc84"/>
<circle id="eye-r" cx="148" cy="129" r="11" fill="#3ddc84"/>
<circle cx="88" cy="125" r="3" fill="#d9ffe9"/><circle cx="144" cy="125" r="3" fill="#d9ffe9"/>
<rect id="mouth" x="96" y="163" width="48" height="5" rx="2.5" fill="#38bdf8"/>
</g>
</svg>

""",
        "robot_rouge" to """
<svg id="lectura-char" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 240 600" role="img" aria-label="Robot rouge">
<ellipse cx="120" cy="566" rx="102" ry="14" fill="#16141f"/>
<g id="legs" fill="#1c1830" stroke="#ff4d4d" stroke-width="3">
<rect x="70" y="354" width="33" height="72" rx="16"/><rect x="136" y="354" width="33" height="72" rx="16"/>
<rect x="65" y="431" width="42" height="117" rx="20"/><rect x="131" y="431" width="42" height="117" rx="20"/>
<circle cx="86" cy="424" r="9"/><circle cx="152" cy="424" r="9"/>
</g>
<g id="arm-l" fill="#1c1830" stroke="#ff4d4d" stroke-width="3">
<rect x="20" y="222" width="28" height="43" rx="14"/><rect x="20" y="267" width="28" height="58" rx="14"/></g>
<g id="arm-r" fill="#1c1830" stroke="#ff4d4d" stroke-width="3">
<rect x="194" y="222" width="28" height="43" rx="14"/><rect x="194" y="267" width="28" height="58" rx="14"/></g>
<g id="body">
<rect x="62" y="222" width="117" height="132" rx="30" fill="#1c1830" stroke="#ff4d4d" stroke-width="3"/>
<rect x="85" y="259" width="72" height="12" rx="6" fill="#db4242"/>
<line x1="104" y1="34" x2="104" y2="60" stroke="#ff4d4d" stroke-width="3"/>
<circle cx="104" cy="27" r="6" fill="#ff4d4d"/>
<line x1="136" y1="34" x2="136" y2="60" stroke="#ff4d4d" stroke-width="3"/>
<circle cx="136" cy="27" r="6" fill="#ff4d4d"/>
<circle cx="120" cy="136" r="66" fill="#1c1830" stroke="#ff4d4d" stroke-width="3"/>
<line x1="64" y1="122" x2="80" y2="128" stroke="#ff4d4d" stroke-width="3"/>
<line x1="176" y1="128" x2="192" y2="122" stroke="#ff4d4d" stroke-width="3"/>
<rect x="74" y="115" width="36" height="28" rx="12" fill="none" stroke="#ff4d4d" stroke-width="3"/>
<rect x="130" y="115" width="36" height="28" rx="12" fill="none" stroke="#ff4d4d" stroke-width="3"/>
<line x1="110" y1="129" x2="130" y2="129" stroke="#ff4d4d" stroke-width="3"/>
<path id="brow-l" d="M82 108 Q92 100 102 108" fill="none" stroke="#ff4d4d" stroke-width="3" stroke-linecap="round"/>
<path id="brow-r" d="M138 108 Q148 100 158 108" fill="none" stroke="#ff4d4d" stroke-width="3" stroke-linecap="round"/>
<circle id="eye-l" cx="92" cy="129" r="11" fill="#ffd23f"/>
<circle id="eye-r" cx="148" cy="129" r="11" fill="#ffd23f"/>
<circle cx="88" cy="125" r="3" fill="#fff6dc"/><circle cx="144" cy="125" r="3" fill="#fff6dc"/>
<rect id="mouth" x="96" y="163" width="48" height="5" rx="2.5" fill="#38bdf8"/>
</g>
</svg>

""",
    )

    /** Dessin de scène articulé (Robot Lectura, lecture seule). */
    val svgScene: Map<String, String> = mapOf(
        "robot_lectura" to """
<svg id="lectura-char" xmlns="http://www.w3.org/2000/svg" viewBox="-24 -6 409 588" role="img" aria-label="Robot Lectura">
<ellipse id="robot-shadow" cx="120" cy="551" rx="102" ry="10" fill="#16141f"/>
<g id="legs" fill="#1c1830" stroke="#9b45e0" stroke-width="3">
<rect id="robot-thigh-l" x="70" y="354" width="33" height="72" rx="16"/><rect id="robot-thigh-r" x="136" y="354" width="33" height="72" rx="16"/>
<rect id="robot-shin-l" x="65" y="431" width="42" height="106" rx="20"/><rect id="robot-shin-r" x="131" y="431" width="42" height="106" rx="20"/>
<circle id="robot-knee-l" cx="86" cy="424" r="9"/><circle id="robot-knee-r" cx="152" cy="424" r="9"/>
<rect id="robot-foot-l" x="63" y="524" width="46" height="24" rx="10"/>
<rect id="robot-foot-r" x="129" y="524" width="46" height="24" rx="10"/>
</g>
<g id="robot-trunk">
<path d="M34 224 73 245 M169 245 208 224 M120 194v41" fill="none" stroke="#57356f" stroke-width="13" stroke-linecap="round"/>
<g id="body">
<rect x="62" y="222" width="117" height="132" rx="30" fill="#1c1830" stroke="#9b45e0" stroke-width="3"/>
<rect x="85" y="259" width="72" height="12" rx="6" fill="#8b3fc9"/>
<g id="head">
<g id="robot-antenna">
<line x1="120" y1="27" x2="120" y2="58" stroke="#9b45e0" stroke-width="3"/>
<circle cx="120" cy="20" r="7" fill="#9b45e0"/>
</g>
<circle cx="120" cy="136" r="66" fill="#1c1830" stroke="#9b45e0" stroke-width="3"/>
<line x1="64" y1="122" x2="80" y2="128" stroke="#9b45e0" stroke-width="3"/>
<line x1="176" y1="128" x2="192" y2="122" stroke="#9b45e0" stroke-width="3"/>
<rect x="74" y="115" width="36" height="28" rx="12" fill="none" stroke="#9b45e0" stroke-width="3"/>
<rect x="130" y="115" width="36" height="28" rx="12" fill="none" stroke="#9b45e0" stroke-width="3"/>
<line x1="110" y1="129" x2="130" y2="129" stroke="#9b45e0" stroke-width="3"/>
<path id="brow-l" d="M82 108 Q92 100 102 108" fill="none" stroke="#9b45e0" stroke-width="3" stroke-linecap="round"/>
<path id="brow-r" d="M138 108 Q148 100 158 108" fill="none" stroke="#9b45e0" stroke-width="3" stroke-linecap="round"/>
<circle id="eye-l" cx="92" cy="129" r="11" fill="#3ddc84"/>
<circle id="eye-r" cx="148" cy="129" r="11" fill="#3ddc84"/>
<circle cx="88" cy="125" r="3" fill="#d9ffe9"/><circle cx="144" cy="125" r="3" fill="#d9ffe9"/>
<rect id="mouth" x="96" y="163" width="48" height="5" rx="2.5" fill="#38bdf8"/>
</g>
</g>
<g id="arm-l" fill="#1c1830" stroke="#9b45e0" stroke-width="3">
<rect x="20" y="222" width="28" height="43" rx="14"/><g id="forearm-l"><rect x="20" y="267" width="28" height="58" rx="14"/></g><circle cx="34" cy="266" r="6" fill="#39214d" stroke-width="2"/></g>
<g id="arm-r" fill="#1c1830" stroke="#9b45e0" stroke-width="3">
<rect x="194" y="222" width="28" height="43" rx="14"/><g id="forearm-r"><rect x="194" y="267" width="28" height="58" rx="14"/></g><circle cx="208" cy="266" r="6" fill="#39214d" stroke-width="2"/></g>
</g>
<g id="robot-clock" display="none">
<rect x="245" y="131" width="128" height="59" rx="12" fill="#21162f" stroke="#8061a0" stroke-width="2"/>
<circle cx="308" cy="154" r="2.8" fill="#83edbd"/><circle cx="308" cy="166" r="2.8" fill="#83edbd"/>
<g id="robot-clock-digits" fill="none" stroke="#83edbd" stroke-width="4.2" stroke-linecap="round"/>
</g>
</svg>

""",
    )

    /** Fiches du catalogue. */
    val fiches: Map<String, FichePersonnage> = mapOf(
        "aicha" to FichePersonnage(
            id = "aicha",
            nom = "Aïcha",
            rig = "aicha",
            role = null,
            appuiHancheX = 19.3f,
            appuiHancheY = 79.0f,
            svgScene = null,
            couleurContour = null,
            couleurRemplissage = null,
            couleurYeux = null,
            couleurBouche = null,
            pivots = emptyMap(),
            styleMouvement = "fluide",
            vitesseIdle = 1f,
            amplitudeBras = 1f,
            voixHauteur = 1.0f,
            voixVitesse = 1.0f,
            accessoires = emptyList(),
        ),
        "charlotte" to FichePersonnage(
            id = "charlotte",
            nom = "Charlotte",
            rig = "aicha",
            role = null,
            appuiHancheX = 19.1f,
            appuiHancheY = 77.15f,
            svgScene = null,
            couleurContour = null,
            couleurRemplissage = null,
            couleurYeux = null,
            couleurBouche = null,
            pivots = emptyMap(),
            styleMouvement = "fluide",
            vitesseIdle = 1f,
            amplitudeBras = 1f,
            voixHauteur = 1.0f,
            voixVitesse = 1.0f,
            accessoires = emptyList(),
        ),
        "doriane" to FichePersonnage(
            id = "doriane",
            nom = "Doriane",
            rig = "aicha",
            role = null,
            appuiHancheX = 19.45f,
            appuiHancheY = 76.8f,
            svgScene = null,
            couleurContour = null,
            couleurRemplissage = null,
            couleurYeux = null,
            couleurBouche = null,
            pivots = emptyMap(),
            styleMouvement = "fluide",
            vitesseIdle = 1f,
            amplitudeBras = 1f,
            voixHauteur = 1.0f,
            voixVitesse = 1.0f,
            accessoires = emptyList(),
        ),
        "monique" to FichePersonnage(
            id = "monique",
            nom = "Monique",
            rig = "aicha",
            role = null,
            appuiHancheX = 16.6f,
            appuiHancheY = 74.8f,
            svgScene = null,
            couleurContour = null,
            couleurRemplissage = null,
            couleurYeux = null,
            couleurBouche = null,
            pivots = emptyMap(),
            styleMouvement = "fluide",
            vitesseIdle = 1f,
            amplitudeBras = 1f,
            voixHauteur = 1.0f,
            voixVitesse = 1.0f,
            accessoires = emptyList(),
        ),
        "prisca" to FichePersonnage(
            id = "prisca",
            nom = "Prisca",
            rig = "aicha",
            role = null,
            appuiHancheX = 20.6f,
            appuiHancheY = 78.3f,
            svgScene = null,
            couleurContour = null,
            couleurRemplissage = null,
            couleurYeux = null,
            couleurBouche = null,
            pivots = emptyMap(),
            styleMouvement = "fluide",
            vitesseIdle = 1f,
            amplitudeBras = 1f,
            voixHauteur = 1.0f,
            voixVitesse = 1.0f,
            accessoires = emptyList(),
        ),
        "robot_lectura" to FichePersonnage(
            id = "robot_lectura",
            nom = "Robot Lectura",
            rig = null,
            role = "base",
            appuiHancheX = null,
            appuiHancheY = null,
            svgScene = "robot_lectura_scene.svg",
            couleurContour = "#9b45e0",
            couleurRemplissage = "#1c1830",
            couleurYeux = "#3ddc84",
            couleurBouche = "#38bdf8",
            pivots = mapOf("epaule_g" to (34.0f to 224.0f), "epaule_d" to (208.0f to 224.0f)),
            styleMouvement = "fluide",
            vitesseIdle = 1.0f,
            amplitudeBras = 1.0f,
            voixHauteur = 1.0f,
            voixVitesse = 1.0f,
            accessoires = emptyList(),
        ),
        "robot_rouge" to FichePersonnage(
            id = "robot_rouge",
            nom = "Robot rouge",
            rig = null,
            role = "base",
            appuiHancheX = null,
            appuiHancheY = null,
            svgScene = null,
            couleurContour = "#ff4d4d",
            couleurRemplissage = "#1c1830",
            couleurYeux = "#ffd23f",
            couleurBouche = "#38bdf8",
            pivots = mapOf("epaule_g" to (34.0f to 224.0f), "epaule_d" to (208.0f to 224.0f)),
            styleMouvement = "saccade",
            vitesseIdle = 1.0f,
            amplitudeBras = 1.0f,
            voixHauteur = 0.8f,
            voixVitesse = 0.95f,
            accessoires = listOf("antenne_double"),
        ),
    )
}
