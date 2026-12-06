#!/usr/bin/env python3
"""Génère lectura/shared/.../CataloguePersonnages.kt depuis lectura/characters/.

Les quinze fichiers du catalogue sont la copie à l'octet des dessins de
l'ancien dépôt initDV/Lectura v1.1.6 (licence MIT). Kotlin n'a pas de
chargement de ressources commun aux trois plateformes : ce script met les
mêmes octets dans le code, une seule fois, et le test du catalogue prouve
que rien n'a été perdu en route.

Usage :  python3 lectura/tools/characters.py
"""

import json
import re
import sys
from pathlib import Path

RACINE = Path(__file__).resolve().parents[1]
DOSSIERS = RACINE / "characters"
SORTIE = (
    RACINE
    / "shared/src/commonMain/kotlin/io/github/initdv/lectura/CataloguePersonnages.kt"
)

ENTETE = """\
// GÉNÉRÉ par lectura/tools/characters.py — ne pas éditer à la main.
// Source : lectura/characters/, copie du catalogue initDV/Lectura v1.1.6
// (licence MIT). Régénérer après tout changement de ces fichiers.
package io.github.initdv.lectura
"""


def echapper_raw(texte: str, nom: str) -> str:
    """Vérifie que le texte passe tel quel dans une raw string Kotlin."""
    if '"""' in texte:
        sys.exit(f"{nom} : le fichier contient trois guillemets, illisible en raw string")
    if "$" in texte:
        sys.exit(f"{nom} : le fichier contient un dollar, interpolation Kotlin forcée")
    return texte


def main() -> None:
    index = json.loads((DOSSIERS / "index.json").read_text(encoding="utf-8"))
    ordre = index["personnages"]

    svg: dict[str, str] = {}
    scene: dict[str, str] = {}
    fiches: dict[str, dict] = {}

    for identifiant in ordre:
        chemin_svg = DOSSIERS / f"{identifiant}.svg"
        chemin_json = DOSSIERS / f"{identifiant}.json"
        if not chemin_svg.is_file() or not chemin_json.is_file():
            sys.exit(f"{identifiant} : svg ou json absent")

        source = chemin_svg.read_text(encoding="utf-8")
        if 'viewBox="' not in source:
            sys.exit(f"{identifiant} : viewBox absent")
        ids = re.findall(r'\sid="([^"]*)"', source)
        if len(ids) != len(set(ids)):
            sys.exit(f"{identifiant} : id dupliqué dans le svg")
        svg[identifiant] = echapper_raw(source, f"{identifiant}.svg")

        fiche = json.loads(chemin_json.read_text(encoding="utf-8"))
        if fiche.get("id") != identifiant:
            sys.exit(f"{identifiant} : id de la fiche incohérent ({fiche.get('id')})")
        fiches[identifiant] = fiche

        chemin_scene = DOSSIERS / f"{identifiant}_scene.svg"
        if chemin_scene.is_file():
            scene_source = chemin_scene.read_text(encoding="utf-8")
            if 'viewBox="' not in scene_source:
                sys.exit(f"{identifiant}_scene : viewBox absent")
            scene[identifiant] = echapper_raw(scene_source, chemin_scene.name)

    # Tous les svg du dossier doivent être dans l'index ( sinon un
    # dessin existerait sans fiche, et personne ne l'afficherait).
    connus = {f"{i}.svg" for i in ordre} | {f"{i}_scene.svg" for i in ordre}
    for fichier in sorted(DOSSIERS.glob("*.svg")):
        if fichier.name not in connus:
            sys.exit(f"{fichier.name} : svg présent mais absent de l'index")

    lignes = [ENTETE, ""]
    lignes.append("object CataloguePersonnages {")
    lignes.append("    /** Ordre du menu, tel que characters/index.json. */")
    lignes.append(
        "    val ordre: List<String> = listOf("
        + ", ".join(f'"{i}"' for i in ordre)
        + ")"
    )
    lignes.append("")
    lignes.append("    /** Dessins SVG, une entrée par personnage. */")
    lignes.append("    val svg: Map<String, String> = mapOf(")
    for identifiant in ordre:
        lignes.append(f'        "{identifiant}" to """')
        lignes.append(svg[identifiant])
        lignes.append('""",')
    lignes.append("    )")
    lignes.append("")
    if scene:
        lignes.append("    /** Dessin de scène articulé (Robot Lectura, lecture seule). */")
        lignes.append("    val svgScene: Map<String, String> = mapOf(")
        for identifiant, source in scene.items():
            lignes.append(f'        "{identifiant}" to """')
            lignes.append(source)
            lignes.append('""",')
        lignes.append("    )")
        lignes.append("")
    lignes.append("    /** Fiches du catalogue. */")
    lignes.append("    val fiches: Map<String, FichePersonnage> = mapOf(")
    for identifiant in ordre:
        lignes.append(f'        "{identifiant}" to {fiche_kotlin(fiches[identifiant])},')
    lignes.append("    )")
    lignes.append("}")
    lignes.append("")

    SORTIE.write_text("\n".join(lignes), encoding="utf-8")
    print(f"écrit : {SORTIE.relative_to(RACINE)} ({SORTIE.stat().st_size} octets)")
    print(f"  {len(ordre)} personnages, {len(scene)} scène(s)")


def fiche_kotlin(fiche: dict) -> str:
    def s(cle: str, defaut: str = "null") -> str:
        valeur = fiche.get(cle)
        return defaut if valeur is None else f'"{valeur}"'

    def n_dict(d: dict, cle: str) -> str:
        if cle not in d:
            return "1f"
        return f"{float(d[cle])}f"

    appui = fiche.get("appuiHanche")
    appui_x = "null" if appui is None else f"{float(appui[0])}f"
    appui_y = "null" if appui is None else f"{float(appui[1])}f"

    pivots = fiche.get("pivots") or {}
    pivots_kt = "emptyMap()"
    if pivots:
        elements = ", ".join(
            f'"{k}" to ({float(v[0])}f to {float(v[1])}f)' for k, v in pivots.items()
        )
        pivots_kt = f"mapOf({elements})"

    mouvements = fiche.get("mouvements") or {}
    voix = fiche.get("voixSuggeree") or {}
    accessoires = fiche.get("accessoires") or []
    accessoires_kt = (
        "emptyList()" if not accessoires
        else "listOf(" + ", ".join(f'"{a}"' for a in accessoires) + ")"
    )

    champs = [
        f'id = "{fiche["id"]}"',
        f'nom = "{fiche["nom"]}"',
        f"rig = {s('rig')}",
        f"role = {s('role')}",
        f"appuiHancheX = {appui_x}",
        f"appuiHancheY = {appui_y}",
        f"svgScene = {s('svgScene')}",
        f"couleurContour = {s('couleurContour')}",
        f"couleurRemplissage = {s('couleurRemplissage')}",
        f"couleurYeux = {s('couleurYeux')}",
        f"couleurBouche = {s('couleurBouche')}",
        f"pivots = {pivots_kt}",
        f"styleMouvement = \"{mouvements.get('style', 'fluide')}\"",
        f"vitesseIdle = {n_dict(mouvements, 'vitesseIdle')}",
        f"amplitudeBras = {n_dict(mouvements, 'amplitudeBras')}",
        f"voixHauteur = {n_dict(voix, 'hauteur')}",
        f"voixVitesse = {n_dict(voix, 'vitesse')}",
        f"accessoires = {accessoires_kt}",
    ]
    return "FichePersonnage(\n            " + ",\n            ".join(champs) + ",\n        )"


if __name__ == "__main__":
    main()
