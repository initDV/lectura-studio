#!/usr/bin/env bash
# Banc de mesures sur émulateur Android — job `emulateur` de la CI.
# Les journaux du run ne sont pas lisibles depuis l'extérieur : TOUS les
# résultats partent en annotations (::notice / ::error) et en artefacts
# (captures, banc.json, MP4).
#
# Étapes : KVM → installation de l'APK signé → captures écran (ouverture,
# onglet Persos repos, Persos pleine respiration) → tests d'instrumentation
# (BancEmulateurTest : rendu, ancrage des manches, export2 s, contrôle
# MP4) → récupération des résultats → annotations.
set -u
PKG=io.github.initdv.lectura
mkdir -p captures

#1. État de l'accélération matérielle.
if [ -c /dev/kvm ]; then
  echo "::notice title=KVM::/dev/kvm présent — émulateur accéléré"
else
  echo "::warning title=KVM::/dev/kvm absent — émulateur en logiciel, mesures plus lentes"
fi

#2. Installer l'APK de release et photographier l'application.
APK="paquets/Lectura-Studio-Android.apk"
if [ -f "$APK" ]; then
  if adb install -r "$APK" > install.log 2>&1; then
    echo "::notice title=APK installé::$(stat -c%s "$APK") octets"
  else
    echo "::error title=Installation APK::$(tail -2 install.log | tr '\n' ' ')"
  fi
  adb shell am start -n "$PKG/.MainActivity" > /dev/null 2>&1
  sleep 6
  adb exec-out screencap -p > captures/01-ouverture.png

  # Onglet « Persos » : tap sur le nœud de l'arbre d'interface.
  adb shell uiautomator dump /sdcard/ui.xml > /dev/null 2>&1 || true
  adb shell cat /sdcard/ui.xml > ui.xml 2>/dev/null || true
  TAP=""
  if [ -f ui.xml ]; then
    TAP=$(python3 - <<'PY'
import re, sys
try:
    s = open("ui.xml", encoding="utf-8", errors="replace").read()
except OSError:
    sys.exit(0)
m = re.search(r'<node[^>]*text="[^"]*Persos[^"]*"[^>]*>', s)
if m:
    b = re.search(r'bounds="(\[[^"]*\])"', m.group(0))
    if b:
        n = list(map(int, re.findall(r"\d+", b.group(1))))
        if len(n) == 4:
            print((n[0] + n[2]) // 2, (n[1] + n[3]) // 2)
PY
)
  fi
  if [ -n "$TAP" ]; then
    # shellcheck disable=SC2086
    adb shell input tap $TAP
    sleep 3
    adb exec-out screencap -p > captures/02-persos-repos.png
    sleep 2
    adb exec-out screencap -p > captures/03-persos-souffle.png
    echo "::notice title=Captures::ouverture + Persos repos + Persos pleine respiration"
  else
    echo "::warning title=Captures::onglet Persos introuvable — capture d'ouverture seule"
  fi
  adb uninstall "$PKG" > /dev/null 2>&1 || true
else
  echo "::error title=APK absent::$APK introuvable (artefact du job android)"
fi

#3. Tests d'instrumentation : rendu vs références v1.1.6, ancrage des
#   manches, export de2 s, contrôle du MP4.
#   On construit et installe NOUS-MÊMES les APK puis on pilote
#   `am instrument` : la tâche Gradle connected* désinstalle l'app
#   après le test, ce qui rendait impossible la récupération des
#   résultats par run-as.
cd lectura || exit 1
code=0
gradle :androidApp:assembleDebug :androidApp:assembleDebugAndroidTest --no-daemon > ../journal-banc.txt 2>&1 || code=$?
cd .. || exit 1
if [ "$code" -eq 0 ]; then
  adb install -r lectura/androidApp/build/outputs/apk/debug/androidApp-debug.apk >> journal-banc.txt 2>&1 || code=$?
  adb install -r lectura/androidApp/build/outputs/apk/androidTest/debug/androidApp-debug-androidTest.apk >> journal-banc.txt 2>&1 || code=$?
fi
if [ "$code" -eq 0 ]; then
  adb shell am instrument -w -r \
    -e class io.github.initdv.lectura.BancEmulateurTest \
    io.github.initdv.lectura.test/androidx.test.runner.AndroidJUnitRunner \
    >> journal-banc.txt 2>&1 || code=$?
  # `am instrument` renvoie0 même quand un test échoue : le journal tranche.
  if grep -qE "FAILURES!!!|AssertionError|shortMsg=" journal-banc.txt; then
    code=1
  fi
fi

#4. Récupérer les résultats (le test les écrit dans files/ de l'app).
pull() { # $1 fichier distant, $2 local
  adb exec-out run-as "$PKG" cat "files/$1" > "$2" 2>/dev/null || true
  [ -s "$2" ] || rm -f "$2"
}
pull banc.json banc.json
pull encode-etape.txt encode-etape.txt
pull banc-aicha-repos.png captures/10-rendu-repos.png
pull banc-aicha-souffle.png captures/11-rendu-souffle.png
pull banc-export.mp4 banc-export.mp4

#5. Annotations : une par bloc de mesures (limite d'annotations/step).
if [ -f banc.json ]; then
  TAILLE=$(wc -c < banc.json)
  ETAPE_ENC="absent"
  [ -f encode-etape.txt ] && ETAPE_ENC=$(cat encode-etape.txt)
  if ! jq -e . banc.json > /dev/null 2>&1; then
    echo "::error title=banc.json::présent ($TAILLE octets) mais JSON invalide — début : $(head -c200 banc.json | tr '\n' ' ')"
  else
    ETAPE=$(jq -r '.export_etape // "n/d"' banc.json)
    PARTIEL=$(jq -r 'if .rendu_ms_par_image_partiel then " · rendu partiel \(.rendu_ms_par_image_partiel) ms/image sur \(.rendus_effectues) images" else "" end' banc.json)
    echo "::notice title=banc.json::JSON valide ($TAILLE octets) — étape test : $ETAPE · étape encodeur : $ETAPE_ENC$PARTIEL"
    jq -r '"::notice title=Rendu/encodage::\(.rendu_ms_par_image // "n/d") ms/image rendu · \(.encodage_ms_par_image // "n/d") ms/image encodage · total \(.export_total_ms // "n/d") ms pour \(.frames // "?") images (1080×1920@30, personnage seul hors composition)"' banc.json \
      || echo "::error title=jq::analyse des temps échouée"
    jq -r '"::notice title=Liaisons — mains au poignet::\(.main_poignet_px_max // "n/d") px au pire (seuil6 px, main au contour du manche) · \(.main_poignet_par_lectrice // {})"' banc.json || true
    jq -r '"::notice title=Liaisons — pieds à la hanche::os \(.jambe_var_os_px_max // "n/d") px (≤0,05) · portée \(.jambe_portee_ecart_px_max // "n/d") px (≤0) · inatteignables \(.jambe_inatteignables // "n/d") (0) · \(.jambe_par_lectrice // {})"' banc.json || true
    jq -r '"::notice title=MP4::durée \(.mp4_duree_ms // "n/d") ms · \(.mp4_largeur // "?")×\(.mp4_hauteur // "?") · \(.mp4_images // "?") images · \(.mp4_fps // "?") i/s · p95 \(.mp4_p95_ms // "?") ms · max \(.mp4_max_ms // "?") ms · octets \(.mp4_octets // "?") · piste audio \(.mp4_piste_audio // "n/d")"' banc.json || true
    jq -r '"::notice title=Ancrage manches/torse::\(.ancrage_ecart_avant_px // "n/d") px (comportement d’avant) → \(.ancrage_ecart_px // "n/d") px (rig actuel) à t=850 ms"' banc.json || true
    jq -r '[(.comparaison_repos_pct // {})[]] | if length > 0 then "::notice title=Rendu vs v1.1.6 (repos)::\((max * 100 | round) / 100) % de pixels divergents au pire (seuil6 %)" else empty end' banc.json || true
    jq -r '[(.comparaison_souffle_pct // {})[]] | if length > 0 then "::notice title=Rendu vs v1.1.6 (pleine respiration)::\((max * 100 | round) / 100) % de pixels divergents au pire (rapporté, seuil6 %)" else empty end' banc.json || true
    ERREURS=$(jq -r '.erreurs // [] | join(" | ")' banc.json 2>/dev/null || true)
    if [ -n "$ERREURS" ] && [ "$ERREURS" != "[]" ]; then
      echo "::error title=Banc émulateur::échecs partiel(s) : ${ERREURS:0:1200}"
    fi
  fi
else
  echo "::error title=Banc émulateur::banc.json absent — test échoué avant l’écriture, ou run-as en échec"
fi

#6. En cas d'échec Gradle, rejouer la fin du journal en annotation
#   (le journal lui-même n'est pas consultable de l'extérieur).
if [ "$code" -ne 0 ]; then
  # `e:` = erreurs du compilateur Kotlin : sans elles dans le pattern,
  # un échec de compilation est illisible depuis l'extérieur (accord
  # du 7 décembre pour élargir ce grep).
  KO=$(grep -E "^e: |Kotlin compiler|FAILED|AssertionError|Exception|What went wrong|error:" journal-banc.txt | head -8 | tr '\n' '~')
  echo "::error title=Tests d'instrumentation::code $code — ${KO:-(voir artefact journal-banc.txt):0:1200}"
fi
exit "$code"
