"""Procura faces de cores diferentes no mesmo plano (no jogo, ficam piscando). python ferramentas/conferir_modelos.py"""
import json, pathlib
M = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets/quemsonha/models"
E = dict(west=(0, "from"), east=(0, "to"), down=(1, "from"), up=(1, "to"), north=(2, "from"), south=(2, "to"))
n = 0
for f in sorted(M.rglob("*.json")):
    e = json.loads(f.read_text(encoding="utf8")).get("elements", [])
    for a in e:   # o jogo recusa o modelo inteiro se algo passar de -16 a 32
        if min(a["from"]) < -16 or max(a["to"]) > 32: n += 1; print(f.stem, "GRANDE DEMAIS", a["from"], a["to"])
    for i, a in enumerate(e):
        for b in e[i + 1:]:
            if a.get("rotation") != b.get("rotation"): continue
            for d, (k, p) in E.items():
                if d not in a["faces"] or d not in b["faces"] or abs(a[p][k] - b[p][k]) > .02 or a["faces"][d]["texture"] == b["faces"][d]["texture"]: continue
                if all(min(a["to"][q], b["to"][q]) - max(a["from"][q], b["from"][q]) > .02 for q in range(3) if q != k):
                    n += 1; print(f.stem, d, a["faces"][d]["texture"], b["faces"][d]["texture"], a["from"], a["to"], b["from"], b["to"])
print("problemas:", n)
