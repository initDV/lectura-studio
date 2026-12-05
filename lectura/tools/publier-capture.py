"""Découpe une image en annotations GitHub, chacune sous la limite de l'API.

L'API tronque les messages à 4096 caractères. On découpe donc le base64 en
tranches de 3500, une annotation par tranche, titrée IMG00, IMG01, etc.
"""
import base64
import sys

TRANCHES = 3500


def main(chemin: str) -> None:
    donnees = base64.b64encode(open(chemin, "rb").read()).decode()
    nombre = 0
    for debut in range(0, len(donnees), TRANCHES):
        bout = donnees[debut:debut + TRANCHES]
        print(f"::warning title=IMG{nombre:02d}::{bout}")
        nombre += 1
    print(f"::notice title=NbTranches::{nombre}")


if __name__ == "__main__":
    if len(sys.argv) != 2:
        raise SystemExit("usage : publier-capture.py <image.png>")
    main(sys.argv[1])
