"""Letras das falas: converte as fontes livres (OFL e Apache 2.0) para o Minecraft. Uso: python ferramentas/gerar_fontes.py <pasta com os .woff2>
Uma versao por escala da interface (2 a 6), para a letra sair sempre nitida."""
import json, pathlib, subprocess, sys, types

def abre(b):   # o Python daqui nao tem brotli; o Node tem
    r = subprocess.run(["node", "-e", "const z=require('zlib');let c=[];process.stdin.on('data',d=>c.push(d)).on('end',()=>process.stdout.write(z.brotliDecompressSync(Buffer.concat(c))))"], input=b, capture_output=True, check=True)
    return r.stdout
m = types.ModuleType("brotli"); m.decompress = abre; m.error = Exception; m.Decompressor = type("D", (), {"process": lambda s, b, **k: abre(b), "decompress": lambda s, b, *a: abre(b), "is_finished": lambda s: True}); sys.modules["brotli"] = m
from fontTools.ttLib import TTFont
from fontTools.varLib import instancer

RAIZ = pathlib.Path(__file__).resolve().parent.parent
D = RAIZ / "src/main/resources/assets/quemsonha/font"; D.mkdir(parents=True, exist_ok=True)
# nome: arquivo, tamanho, peso
LETRAS = {"fala": ("fraunces-600", 11.5, 600), "titulo": ("fraunces-700", 27, 700), "carta": ("cormorant-garamond-500-italic", 17, 600), "maquina": ("special-elite-400", 11.5, None), "agua": ("cormorant-garamond-600", 16, 600), "festa": ("fredoka-500", 12, 500), "leito": ("barlow-400", 12.5, None)}
textos = json.loads((RAIZ / "src/main/resources/assets/quemsonha/lang/pt_br.json").read_text(encoding="utf8"))
usa = {c for v in textos.values() for c in v if c > " "}
cred = []
for nome, (arq, tam, peso) in LETRAS.items():
    f = TTFont(pathlib.Path(sys.argv[1]) / f"{arq}.woff2"); f.flavor = None
    if "fvar" in f:
        eixos = {a.axisTag: a.defaultValue for a in f["fvar"].axes}
        lim = next((a for a in f["fvar"].axes if a.axisTag == "wght"), None)
        if lim and peso:
            eixos["wght"] = min(max(peso, lim.minValue), lim.maxValue)
        f = instancer.instantiateVariableFont(f, eixos)
    n = f["name"]; dono = n.getDebugName(0); familia = n.getDebugName(1)
    falta = sorted(usa - {chr(c) for c in f.getBestCmap()})
    for i in (1, 3, 4, 6, 16):
        n.removeNames(nameID=i)
    for i in (1, 4, 6):
        n.setName(f"QuemSonha-{nome}", i, 3, 1, 0x409)
    f.save(D / f"{nome}.ttf")
    for e in range(1, 7):
        (D / f"{nome}_{e}.json").write_text(json.dumps({"providers": [{"type": "ttf", "file": f"quemsonha:{nome}.ttf", "size": tam, "oversample": e, "shift": [0, 0]}, {"type": "reference", "id": "minecraft:default"}]}))
    cred.append(f"{nome}.ttf: {familia}. {dono}")
    print(nome, familia, "| falta:", "".join(falta) or "nada", "| linha", f["hhea"].ascent, f["hhea"].descent, f["head"].unitsPerEm)
(D / "creditos.txt").write_text("Letras usadas nas falas, convertidas e renomeadas. Fraunces, Cormorant Garamond, Fredoka e Barlow: SIL Open Font License 1.1 (https://openfontlicense.org). Special Elite: Apache License 2.0 (https://www.apache.org/licenses/LICENSE-2.0).\n" + "\n".join(cred) + "\n", encoding="utf8")
