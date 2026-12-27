"""Texturas e modelos dos objetos, pele das pessoas e do cachorro. Tudo desenhado aqui, nada baixado. python ferramentas/gerar_modelos.py"""
import json, pathlib, random
from PIL import Image, ImageDraw, ImageFilter, ImageFont
R = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources"
A, D = R / "assets/quemsonha", R / "data"
rnd = random.Random(3)
cor = lambda h: tuple(int(h[i:i + 2], 16) for i in (0, 2, 4)) + (255,)


def salvar(im, onde):
    p = A / "textures" / (onde + ".png"); p.parent.mkdir(parents=True, exist_ok=True); im.save(p)


def escreve(p, o):
    p.parent.mkdir(parents=True, exist_ok=True); p.write_text(json.dumps(o, ensure_ascii=False), encoding="utf8")


def tom(c, k):
    return tuple(max(0, min(255, int(v * k))) for v in c[:3]) + (255,)


def pano(base, var=.06, n=16, trama=None):
    c = cor(base); im = Image.new("RGBA", (n, n)); p = im.load()
    for y in range(n):
        for x in range(n):
            k = 1 + rnd.uniform(-var, var)
            if trama == "madeira": k = 1 + var * (1.2 if (y % 4 == 0) else 0) * -1.6 + rnd.uniform(-var, var) * .5
            if trama == "listra": k *= .86 if x % 4 < 2 else 1.04
            if trama == "xadrez": k *= .84 if (x // 2 + y // 2) % 2 else 1.05
            p[x, y] = tom(c, k)
    return im


T = dict(madeira=("71462a", .10, "madeira"), madeira_escura=("4a2d1b", .10, "madeira"), madeira_clara=("94623a", .10, "madeira"), latao=("b48a3c", .10, None), ferro=("33322f", .10, None), louca_velha=("e6dfcd", .05, None), espelho=("b9cdd0", .04, None), branco=("ece7dc", .03, None), metal=("b9bec4", .05, None), metal_escuro=("5b6168", .06, None),
         lencol=("f1ede2", .03, None), colcha=("b5493f", .05, "xadrez"), colcha_azul=("6f93b8", .05, "xadrez"), cortina=("d9b98a", .04, "listra"), vermelho=("c23b33", .06, None), azul=("4b78b0", .05, None), verde=("4f8a45", .14, None),
         verde_seco=("9a8650", .14, None), barro=("b0643c", .05, None), terra=("4c3524", .12, None), racao=("8a5a33", .22, None), agua=("5fa3dc", .05, None), papel=("efe6cc", .04, "listra"), couro=("7c4b2a", .06, None),
         bola=("d8e04a", .05, None), sofa=("5e7a5c", .05, None), sofa_antigo=("c08a3e", .05, None), pao=("c98b44", .10, None), pele=("e2b08a", .02, None), manta=("f4efe6", .03, None), rosa=("e58fa0", .05, None), amarelo=("ecc35a", .05, None), corda=("d8d0bd", .08, "listra"), borracha=("3a3a3e", .05, None))
for n, (c, v, t) in T.items():
    salvar(pano(c, v, 16, t), f"block/{n}")
vd = Image.new("RGBA", (16, 16), (205, 228, 230, 58)); d = ImageDraw.Draw(vd)                      # vidro do box, com reflexos
for x in (3, 4, 9): d.line((x + 4, 0, x - 4, 15), fill=(240, 250, 250, 105))
salvar(vd, "block/vidro")
# o quadro: uma foto de familia cujos rostos nao da para ver
q = pano("cdb98f", .03); d = ImageDraw.Draw(q); d.rectangle((0, 9, 15, 15), fill=cor("8f9a6a"))
for x, c, h in ((3, "4a5a78", 6), (8, "a65c66", 7), (12, "d9d2c0", 10)):
    d.rectangle((x - 1, h + 2, x + 1, 15), fill=cor(c)); d.rectangle((x - 1, h - 1, x + 1, h + 1), fill=cor("dcc3a6"))
salvar(q.filter(ImageFilter.GaussianBlur(.7)), "block/foto")


q2 = q.filter(ImageFilter.GaussianBlur(.7)).resize((64, 64), Image.NEAREST); d = ImageDraw.Draw(q2)
d.rectangle((25, 22, 40, 47), fill=cor("6b3a22")); d.rectangle((27, 26, 38, 39), fill=cor("e6b592")); d.rectangle((27, 24, 38, 27), fill=cor("6b3a22")); d.rectangle((24, 41, 41, 63), fill=cor("c9707a")); d.rectangle((30, 39, 35, 42), fill=cor("e6b592"))
for x in (29, 35): d.rectangle((x, 31, x + 1, 32), fill=cor("3b2a20"))
d.line((30, 36, 35, 36), fill=cor("a9655a")); d.point([(29, 35), (36, 35)], fill=cor("a9655a"))
salvar(q2, "block/foto_ela")
d.rectangle((10, 34, 23, 47), fill=cor("e6b592")); d.rectangle((9, 31, 24, 36), fill=cor("3b2417")); d.rectangle((8, 48, 25, 63), fill=cor("e8c35a"))      # o menino, do lado dela
for x in (13, 19): d.rectangle((x, 40, x + 1, 41), fill=cor("3b2a20"))
d.line((14, 45, 19, 45), fill=cor("a9655a"))
salvar(q2, "block/foto_filho")


def caixa(a, b, tex, rot=None, faces=None):
    e = dict(**{"from": a, "to": b}, faces={f: dict(texture="#" + tex) for f in (faces or "north south east west up down".split())})
    # uv calculado pelo proprio tamanho, sem passar de 16
    if rot: e["rotation"] = dict(origin=rot[0], axis=rot[1], angle=rot[2])
    for f, v in e["faces"].items():
        u0, u1 = (a[0], b[0]) if f in ("north", "south", "up", "down") else (a[2], b[2])
        v0, v1 = (16 - b[1], 16 - a[1]) if f not in ("up", "down") else (a[2], b[2])
        s = lambda z: max(0, min(16, z))
        v["uv"] = [s(u0), s(v0), max(s(u1), s(u0) + .5), max(s(v1), s(v0) + .5)]
    return e


onde = lambda t: f"minecraft:block/{t[3:]}" if t.startswith("mc_") else f"quemsonha:block/{t}"   # mc_x = textura do proprio Minecraft
def modelo(nome, cx, display=None, item=False):
    tx = sorted({f["texture"][1:] for c in cx for f in c["faces"].values()})
    o = dict(parent="minecraft:block/block", textures={**{t: onde(t) for t in tx}, "particle": onde(tx[0])}, elements=cx, ambientocclusion=not item)
    if display: o["display"] = display
    escreve(A / f"models/{'item' if item else 'block'}/{nome}.json", o)


def bloco(nome, *estados):
    """um modelo por estado (de frente para o sul); o que faltar repete o ultimo"""
    for i, e in enumerate(estados): modelo(f"{nome}_{i}", e)
    v = {}
    for n in range(4):
        for lado, y in (("south", 0), ("west", 90), ("north", 180), ("east", 270)):
            v[f"facing={lado},n={n}"] = dict(model=f"quemsonha:block/{nome}_{min(n, len(estados) - 1)}", y=y)
    escreve(A / f"blockstates/{nome}.json", dict(variants=v))


C = caixa
def pote(c, dentro=None):
    r = [C([3, 0, 3], [13, 1, 13], c), C([3, 1, 3], [13, 5, 4], c), C([3, 1, 12], [13, 5, 13], c), C([3, 1, 4], [4, 5, 12], c), C([12, 1, 4], [13, 5, 12], c)]
    return r + ([C([4, 1, 4], [12, 4, 12], dentro)] if dentro else [])
bloco("pote_comida", pote("vermelho"), pote("vermelho", "racao"))
tapete = [C([1, 0, 1], [15, .5, 15], "sofa"), C([1.8, .4, 1.8], [14.2, .7, 14.2], "corda")]   # o paninho fica: e onde o pote volta
sobe = lambda cx, k: [{**c, "from": [c["from"][0], c["from"][1] + k, c["from"][2]], "to": [c["to"][0], c["to"][1] + k, c["to"][2]]} for c in cx]
bloco("pote_agua", tapete + sobe(pote("azul"), .7), tapete + sobe(pote("azul", "agua"), .7), tapete)
# a cama: a cabeceira fica do lado z menor, o pe do lado z maior; colchao e cobertas sempre por dentro da madeira, em planos diferentes
W, WC = "madeira", "madeira_clara"
estrado = lambda z0, z1: [C([.6, 2.5, z0], [15.4, 4.5, z1], W)]
cab = estrado(1.8, 16) + [C([0, 0, 0], [2, 17, 2], W), C([14, 0, 0], [16, 17, 2], W), C([-.3, 17, -.2], [2.3, 18, 2.3], WC), C([13.7, 17, -.2], [16.3, 18, 2.3], WC), C([2, 4, .4], [14, 14.5, 1.6], WC), C([1.8, 14.5, .2], [14.2, 16, 1.8], W), C([1, 4.5, 1.9], [15, 8, 15.9], "lencol")]
pe = estrado(0, 14.2) + [C([0, 0, 14], [2, 11, 16], W), C([14, 0, 14], [16, 11, 16], W), C([-.3, 11, 13.7], [2.3, 12, 16.2], WC), C([13.7, 11, 13.7], [16.3, 12, 16.2], WC), C([2, 3.5, 14.4], [14, 9, 15.6], WC), C([1.8, 9, 14.2], [14.2, 10.2, 15.8], W), C([1, 4.5, .1], [15, 8, 13.9], "lencol")]
bloco("cama_cabeca", cab + [C([3, 8.1, 3], [12, 10.4, 8], "branco", ([8, 8, 5], "y", 22.5)), C([2, 7.6, 11], [12, 9.8, 15.6], "colcha", ([8, 8, 14], "y", -22.5))],
      cab + [C([1.8, 8, 2.6], [7.8, 10.2, 7.4], "branco"), C([8.2, 8, 2.6], [14.2, 10.2, 7.4], "branco"), C([.5, 4.8, 10.4], [15.5, 8.7, 16], "colcha"), C([.35, 4.6, 8.6], [15.65, 9.1, 10.5], "branco")])
bloco("cama_pe", pe + [C([3, 6.5, 1], [15.6, 10.2, 7], "colcha", ([8, 8, 4], "y", 22.5)), C([5, 5.4, 6], [14.6, 9.3, 12], "colcha", ([8, 8, 9], "y", -22.5))],
      pe + [C([.5, 4.8, 0], [15.5, 8.7, 13.8], "colcha"), C([.35, 5.2, 6], [15.65, 9, 12.4], "colcha_azul")])
bloco("cortina", [C([0, 0, .5], [16, 16, 2], "cortina")], [C([0, 0, .5], [3, 16, 3], "cortina")])
def livro(x, y, z, c, ang=0): return [C([x, y, z], [x + 7, y + 1.6, z + 9], c, ([8, y, 8], "y", ang)), C([x + .5, y + .3, z + .4], [x + 7.1, y + 1.3, z + 8.6], "papel", ([8, y, 8], "y", ang))]
bloco("livro", livro(4, 0, 3, "vermelho") + livro(5, 1.6, 4, "azul", 22.5), livro(4, 0, 4, "couro", 22.5) + livro(3, 1.6, 3, "sofa_antigo", -22.5))
def quadro(a, foto="foto"):
    r = ([8, 14, 0], "z", a) if a else None
    return [C([2, 2, 0], [14, 14, 1.2], "madeira_escura", r), dict(**{"from": [3, 3, 1], "to": [13, 13, 1.4]}, faces=dict(south=dict(texture="#" + foto, uv=[0, 0, 16, 16])), **(dict(rotation=dict(origin=r[0], axis="z", angle=a)) if a else {}))]
bloco("quadro", quadro(22.5), quadro(0), quadro(0, "foto_ela"), quadro(0, "foto_filho"))
vaso = [C([4, 0, 4], [12, 6, 12], "barro"), C([3.5, 5, 3.5], [12.5, 7, 12.5], "barro"), C([4.5, 6, 4.5], [11.5, 7.2, 11.5], "terra")]
bloco("planta", vaso + [C([7.5, 7, 7.5], [8.5, 11, 8.5], "verde_seco"), C([8, 9, 6.5], [13, 10, 9.5], "verde_seco", ([8, 10, 8], "z", -45)), C([3, 9, 6.5], [8, 10, 9.5], "verde_seco", ([8, 10, 8], "z", 45))],
      vaso + [C([7.5, 7, 7.5], [8.5, 14, 8.5], "verde"), C([8, 11, 6], [14, 12, 10], "verde", ([8, 11, 8], "z", 22.5)), C([2, 11, 6], [8, 12, 10], "verde", ([8, 11, 8], "z", -22.5)), C([6, 10, 8], [10, 11, 14], "verde", ([8, 10, 8], "x", -22.5)), C([6, 10, 2], [10, 11, 8], "verde", ([8, 10, 8], "x", 22.5)), C([6, 14, 6], [10, 16, 10], "rosa")])
louca = [C([3, 0, 3], [13, 1, 13], "branco"), C([4, 1, 4], [12, 1.4, 12], "metal"), C([5, 1.2, 6], [8, 2, 8], "racao"), C([9.5, 1.1, 9.5], [13, 6, 13], "azul"), C([10, 5.9, 10], [12.5, 6.1, 12.5], "couro")]
bloco("louca", louca)
# pia de cozinha antiga: cuba de louca, torneira de latao e cortininha embaixo
torneira = lambda y, z: [C([7.2, y, z], [8.8, y + 11, z + 1.6], "latao"), C([7.2, y + 9.6, z + 1.6], [8.8, y + 11, z + 7.4], "latao"), C([7.4, y + 8.6, z + 6], [8.6, y + 9.6, z + 7.2], "latao")]
registro = lambda x, y, z: [C([x, y, z], [x + 1, y + 1.6, z + 1], "latao"), C([x - 1, y + 1.6, z + .1], [x + 2, y + 2.3, z + .9], "louca_velha"), C([x + .1, y + 1.7, z - 1], [x + .9, y + 2.4, z + 2], "louca_velha")]
bloco("pia", [C([.2, 0, 0], [1.8, 9, 14.6], "madeira_escura"), C([14.2, 0, 0], [15.8, 9, 14.6], "madeira_escura"), C([1.8, 0, 0], [14.2, 9, 1], "madeira_escura"), C([1.8, .5, 13], [14.2, 8.6, 13.7], "colcha"), C([1.8, 8.3, 13.7], [14.2, 8.9, 14.3], "latao"), C([0, 9, 0], [16, 15, 15.9], "louca_velha"), C([3, 14.6, 4], [13, 15.1, 13], "metal_escuro")] + torneira(15, 1) + registro(4, 15, 1.4) + registro(11, 15, 1.4))
# banheiro antigo
bloco("pia_banheiro", [C([5.6, 0, 4], [10.4, 1.4, 10], "louca_velha"), C([6.4, 1.4, 4.6], [9.6, 9, 9.2], "louca_velha"), C([3.2, 9, 1.4], [12.8, 10.6, 11.6], "louca_velha"), C([1.6, 10.6, 0], [14.4, 13, 13], "louca_velha"), C([1.8, 13, 0], [14.2, 14, 2.6], "louca_velha"), C([3.6, 12.6, 3.8], [12.4, 13.1, 11.6], "metal_escuro"), C([7.3, 14, .8], [8.7, 17, 2.2], "latao"), C([7.3, 16, 2.2], [8.7, 17, 6], "latao"), C([7.5, 15.2, 4.9], [8.5, 16, 5.9], "latao")] + registro(3.6, 14, 1) + registro(11.4, 14, 1))
bloco("espelho", [C([3, 4, 0], [13, 16, .8], "madeira_escura"), C([4.2, 5.2, .8], [11.8, 14.8, 1], "espelho"), C([5.5, 16, .1], [10.5, 17.2, 1], "latao"), C([2.4, 3.4, .05], [4, 5, 1.2], "latao"), C([12, 3.4, .05], [13.6, 5, 1.2], "latao")])
# privada de caixa alta: embaixo o vaso com assento de madeira; em cima a caixa, com a cordinha de puxar
bloco("privada", [C([5, 0, 3], [11, 1.4, 12], "louca_velha"), C([5.8, 1.4, 3.6], [10.2, 5, 10.8], "louca_velha"), C([4, 5, 2.4], [12, 8, 13], "louca_velha"), C([3.6, 8, 2.8], [12.4, 9, 13.6], "madeira"), C([5.4, 8.7, 5], [10.6, 9.1, 12], "metal_escuro"), C([3.8, 9, 2.6], [12.2, 17.6, 3.5], "madeira"), C([7.3, 6, .4], [8.7, 16, 1.6], "latao")],
      [C([7.3, 0, .4], [8.7, 9, 1.6], "latao"), C([2.6, 9, 0], [13.4, 15.4, 5], "madeira_escura"), C([2.2, 15.4, 0], [13.8, 16.4, 5.6], "madeira"), C([13.4, 12, 2], [15.2, 12.7, 2.7], "latao"), C([14.6, 2, 2.1], [15, 12, 2.6], "latao"), C([14.2, 0, 1.8], [15.4, 2, 3], "louca_velha")])
# box: vidro do lado sul do modelo. 0 embaixo, 1 em cima, 2 em cima com o trilho da entrada
piso_b = [C([0, 0, 0], [16, 1.4, 16], "louca_velha")]
bloco("box", piso_b + [C([0, 1.4, 14.8], [16, 2.2, 15.8], "latao"), C([0, 2.2, 15.1], [16, 16, 15.5], "vidro")],
      [C([0, 0, 15.1], [16, 13, 15.5], "vidro"), C([0, 13, 14.8], [16, 14, 15.8], "latao")],
      [C([0, 0, 15.1], [15, 13, 15.5], "vidro"), C([0, 13, 14.8], [16, 14, 15.8], "latao"), C([14.8, 13.1, 0], [15.8, 13.9, 14.8], "latao"), C([14.9, -2.9, 14.9], [15.7, 13.05, 15.7], "latao")],
      [C([0, 0, 15.1], [16, 16, 15.5], "vidro"), C([14.9, -13.7, 14.9], [15.7, 13, 15.7], "latao")])
bloco("chuveiro", piso_b + [C([6.6, 1.4, 6.6], [9.4, 1.6, 9.4], "metal_escuro"), C([7.4, 11, .3], [8.6, 16, 1.5], "latao"), C([3, 10, .3], [13, 11, 1.4], "latao")] + [q for x in (3.4, 11) for q in (C([x, 9.6, 1.4], [x + 1.6, 11.2, 2.4], "latao"), C([x - 1, 10, 2.4], [x + 2.6, 10.8, 3.1], "louca_velha"), C([x + .4, 8.6, 2.5], [x + 1.2, 12.2, 3.2], "louca_velha"))],
      [C([7.4, 0, .3], [8.6, 14, 1.5], "latao"), C([7.4, 13, 1.5], [8.6, 14.2, 7.4], "latao"), C([7.4, 11.4, 6.4], [8.6, 13, 7.6], "latao"), C([4.8, 10.4, 3.8], [11.2, 11.4, 10.2], "latao"), C([5.4, 10.2, 4.4], [10.6, 10.4, 9.6], "metal_escuro")],
      piso_b, [C([7.4, 0, .3], [8.6, 16, 1.5], "latao")])
bloco("fogao", [C([x, 0, z], [x + 2, 2.6, z + 2], "ferro") for x in (.6, 13.4) for z in (.6, 12.4)] + [C([.2, 2.6, 0], [15.8, 13.6, 14.4], "ferro"), C([0, 13.6, 0], [16, 15, 15.4], "ferro"), C([1.4, 4, 14.4], [9.6, 12.2, 15], "louca_velha"), C([2.4, 10.4, 15], [8.6, 11.1, 15.7], "latao"), C([10.4, 8.4, 14.4], [14.8, 12.2, 15], "louca_velha"), C([10.4, 4, 14.4], [14.8, 7.6, 15], "louca_velha"), C([12.1, 9.8, 15], [13.1, 10.8, 15.6], "latao"), C([12.1, 5.4, 15], [13.1, 6.4, 15.6], "latao")]
      + [C([x, 15, z], [x + 4.6, 15.4, z + 4.6], "metal_escuro") for x in (2, 9.4) for z in (2, 8.6)])
arm = [C([0, 0, 0], [16, 16, 14.5], "madeira")]
def porta_a(x0, x1, z, puxador):   # porta com almofada em relevo e puxador de latao
    return [C([x0, 1.6, z], [x1, 14.2, z + .7], "madeira"), C([x0 + 1.4, 3.2, z + .7], [x1 - 1.4, 12.6, z + 1.1], "madeira_clara"), C([puxador, 7, z + .7], [puxador + .9, 8.6, z + 1.5], "latao")]
bloco("armario", [C([0, 1.2, 0], [16, 14.6, 14.2], "madeira_escura"), C([.1, 0, .1], [15.9, 1.2, 14.8], "madeira"), C([.1, 14.6, 0], [15.9, 16, 15.4], "madeira")] + porta_a(.7, 7.8, 14.2, 6.6) + porta_a(8.2, 15.3, 14.2, 8.5),
      [C([0, 0, 0], [16, 16, 2], "madeira"), C([0, 0, 2], [1.5, 16, 14.5], "madeira"), C([14.5, 0, 2], [16, 16, 14.5], "madeira"), C([1.5, 0, 2], [14.5, 1.5, 14.5], "madeira"), C([1.5, 14.5, 2], [14.5, 16, 14.5], "madeira"), C([0, .7, 14.5], [.8, 15.3, 21], "madeira_clara"), C([15.2, .7, 14.5], [16, 15.3, 21], "madeira_clara"), C([4, 1.5, 5], [12, 11, 11], "vermelho"), C([5, 4, 11], [11, 9, 11.2], "lencol")],
      [C([0, 0, 0], [16, 16, 2], "madeira"), C([0, 0, 2], [1.5, 16, 14.5], "madeira"), C([14.5, 0, 2], [16, 16, 14.5], "madeira"), C([1.5, 0, 2], [14.5, 1.5, 14.5], "madeira"), C([1.5, 14.5, 2], [14.5, 16, 14.5], "madeira"), C([0, .7, 14.5], [.8, 15.3, 21], "madeira_clara"), C([15.2, .7, 14.5], [16, 15.3, 21], "madeira_clara")])
gancho = [C([4, 11, 0], [12, 13.5, 1], "madeira_escura"), C([7.4, 11, 1], [8.6, 12, 3], "metal")]
bloco("gancho", gancho, gancho + [C([6.2, 2, 1.4], [7, 12, 2.2], "vermelho"), C([9, 3, 1.4], [9.8, 12, 2.2], "vermelho"), C([6.2, 1.5, 1.4], [9.8, 2.4, 2.2], "vermelho"), C([6.5, 11.6, 1.2], [9.5, 12.4, 2.4], "vermelho")])
bola = [C([5.6, 0, 5.6], [10.4, 5, 10.4], "bola"), C([5.1, .6, 5.9], [10.9, 4.4, 10.1], "bola"), C([5.9, .6, 5.1], [10.1, 4.4, 10.9], "bola"), C([5.05, 2.2, 5.5], [10.95, 2.8, 10.5], "branco")]
bloco("bolinha", bola)
CR = ["azul", "amarelo", "rosa"]
bloco("roupa", *[[C([2, 0, 3], [13, 1.2, 12], c), C([4, 1, 5], [14, 2.4, 11], c, ([8, 1, 8], "y", 22.5)), C([5, 1.6, 3], [9, 3, 13], c, ([8, 1, 8], "y", -22.5))] for c in CR])
PT = lambda a, b: {"from": a, "to": b, "faces": {f: dict(texture="#corda", uv=[0, 0, *uv]) for f, uv in dict(north=(7, .3), south=(7, .3), up=(7, .4), down=(7, .4)).items()}}   # a ponta passa do bloco e entra no poste; no meio do varal fica escondida dentro da corda vizinha
fio = [C([0, 14, 7.7], [16, 14.5, 8.3], "corda"), PT([-7, 14.1, 7.8], [0, 14.4, 8.2]), PT([16, 14.1, 7.8], [23, 14.4, 8.2])]
preg = [C([4, 13, 7], [5, 15.4, 9], "madeira_clara"), C([11, 13, 7], [12, 15.4, 9], "madeira_clara")]
bloco("varal", fio, fio + preg + [C([3, 2, 7.4], [13, 14, 8.6], "azul"), C([.5, 9, 7.4], [3, 14, 8.6], "azul"), C([13, 9, 7.4], [15.5, 14, 8.6], "azul")], fio + preg + [C([1, 0, 7.4], [15, 14, 8.6], "amarelo"), C([.9, 2, 7.3], [15.1, 3, 8.7], "branco")],
      fio + preg + [C([4.1, 8, 7.4], [11.9, 14, 8.6], "rosa"), C([2, 0, 7.3], [14, 8, 8.7], "rosa"), C([4, 7.6, 7.2], [12, 8.6, 8.8], "branco")])
sap = [C([6, 0, 3.5], [10, 1, 12], "branco"), C([6, 1, 4], [10, 4.5, 8], "azul"), C([6, 1, 8], [10, 3, 11.8], "azul"), C([6.6, 4.4, 4.6], [9.4, 4.7, 7.4], "lencol"), C([5.8, 2.6, 8.2], [10.2, 3.3, 9], "branco"), C([7, 3, 8.6], [9, 4, 9.6], "branco")]
def menor(cx, k):
    """encolhe em volta do meio do chao do bloco"""
    m = lambda v: [round(8 + (v[0] - 8) * k, 3), round(v[1] * k, 3), round(8 + (v[2] - 8) * k, 3)]
    return [{**c, "from": m(c["from"]), "to": m(c["to"])} for c in cx]
bloco("sapatinho", menor(sap, .58))
# mesa com toalhinha de croche e pe torneado; cadeira de encosto entalhado
bloco("mesa", [C([0, 12.4, 0], [16, 14, 16], "madeira"), C([.6, 11, .6], [15.4, 12.4, 15.4], "madeira_escura"), C([3, 13.8, 3], [13, 14.15, 13], "lencol"), C([6.4, 1.8, 6.4], [9.6, 4.4, 9.6], "madeira"), C([5.8, 4.4, 5.8], [10.2, 7.4, 10.2], "madeira_escura"), C([6.8, 7.4, 6.8], [9.2, 11, 9.2], "madeira"), C([2.6, 0, 6.9], [13.4, 1.8, 9.1], "madeira_escura"), C([6.9, .1, 2.6], [9.1, 1.7, 13.4], "madeira_escura")])
bloco("cadeira", [C([2, 7, 2], [14, 8.5, 14], "madeira"), C([2.6, 8.5, 3.6], [13.4, 9.3, 13.4], "colcha")] + [C([x, 0, z], [x + 1.6, 7, z + 1.6], "madeira_escura") for x in (2, 12.4) for z in (2, 12.4)] + [C([2.8, 2.6, 12.9], [13.2, 3.4, 13.5], "madeira_escura"), C([2, 8.5, 2], [3.6, 20, 3.4], "madeira_escura"), C([12.4, 8.5, 2], [14, 20, 3.4], "madeira_escura"), C([1.8, 20, 1.8], [3.8, 21.4, 3.6], "madeira_clara"), C([12.2, 20, 1.8], [14.2, 21.4, 3.6], "madeira_clara"), C([3.6, 17, 2.2], [12.4, 20, 3.2], "madeira"), C([5.6, 20, 2.3], [10.4, 21, 3.1], "madeira"), C([3.6, 10.4, 2.2], [12.4, 11.6, 3.2], "madeira")] + [C([x, 11.6, 2.4], [x + 1, 17, 3], "madeira_escura") for x in (5, 7.5, 10)])
def sofa(c): return [C([.4, 2.4, 1], [15.6, 4.4, 14.4], "madeira_escura"), C([0, 4.4, 0], [16, 7, 14.8], c), C([.4, 7, 4], [15.6, 9.2, 15], c), C([0, 7, 0], [16, 15, 3.6], c), C([0, 15, -.1], [16, 16.4, 3.9], "madeira_escura"), C([5, 16.4, .4], [11, 17.6, 3.2], "madeira")] + [C([x, 0, z], [x + 1.8, 2.4, z + 1.8], "madeira") for x in (2, 12.2) for z in (1.6, 12)] + [C([x, y, 3.6], [x + .8, y + .8, 3.9], "latao") for x, y in ((3.4, 12.6), (11.8, 12.6), (7.6, 10.8))]
bloco("sofa", sofa("sofa"), sofa("sofa_antigo"))
bloco("berco", [C([.3, 3, 1.3], [15.7, 5, 14.7], "madeira_clara"), C([.8, 5, 1.8], [15.2, 7, 14.2], "lencol"), C([5, 7, 2], [15, 7.8, 14], "colcha_azul"), C([0, 0, 1], [1.4, 16, 2.4], "madeira"), C([14.6, 0, 1], [16, 16, 2.4], "madeira"), C([0, 0, 13.6], [1.4, 16, 15], "madeira"), C([14.6, 0, 13.6], [16, 16, 15], "madeira"), C([0, 14, 1], [16, 15.2, 2.2], "madeira"), C([0, 13, 13.8], [16, 14, 15], "madeira")]
      + [C([x, 4.8, 1.2], [x + .9, 14, 2], "madeira_clara") for x in (3, 5.5, 8, 10.5, 13)] + [C([x, 4.8, 14], [x + .9, 13, 14.8], "madeira_clara") for x in (3, 5.5, 8, 10.5, 13)])
bloco("radio", [C([2, 0, 5], [14, 9, 11], "madeira"), C([3, 1.5, 11], [8.5, 7.5, 11.5], "corda"), C([9.5, 5, 11], [13, 7.5, 11.4], "amarelo"), C([10, 1.6, 11], [12.6, 4, 12], "metal"), C([12.6, 9, 7], [13.2, 16, 7.6], "metal", ([13, 9, 7], "z", 22.5))])
bloco("almofada", [C([0, 0, 0], [16, 2, 16], "couro"), C([2, 1.6, 2], [14, 2.6, 14], "lencol"), C([0, 2, 0], [16, 5, 2.5], "couro"), C([0, 2, 2.5], [2.5, 5, 16], "couro"), C([0, 2, 13.5], [16, 5, 16], "couro")])

# padaria: letreiro de 9 x 2 blocos (em tres pedacos) e o cartaz do pao. PRECO: mude aqui
PRECO = "R$ 0,50"
letra = lambda nome, t: ImageFont.truetype(nome, t)
def pao_frances(d, x, y, l, a):   # pao dourado com os cortes em cima; d desenha em tamanho 4x
    d.ellipse((x, y, x + l, y + a), fill=cor("8a4f1f")); d.ellipse((x + l * .02, y, x + l * .98, y + a * .9), fill=cor("cf8a3a")); d.ellipse((x + l * .1, y + a * .06, x + l * .9, y + a * .6), fill=cor("e3a855"))
    for i in range(3):   # cortes inclinados
        cx, w, h = x + l * (.24 + i * .2), l * .05, a * .42
        d.polygon([(cx, y + h + a * .1), (cx + w, y + h + a * .06), (cx + w * 3.2, y + a * .12), (cx + w * 2.2, y + a * .1)], fill=cor("f8e6bd")); d.line([(cx, y + h + a * .1), (cx + w * 2.2, y + a * .1)], fill=cor("8f5220"), width=max(2, int(l * .018)))
def meio(d, t, y, f, c, larg, sombra=None):
    x = (larg - d.textlength(t, font=f)) / 2
    if sombra: d.text((x + 6, y + 6), t, font=f, fill=cor(sombra))
    d.text((x, y), t, font=f, fill=cor(c))
lt = pano("7a2420", .05, 288).resize((288, 288)).crop((0, 0, 288, 64)).resize((1152, 256), Image.NEAREST); d = ImageDraw.Draw(lt)
d.rounded_rectangle((18, 18, 1133, 237), 26, outline=cor("e9c46a"), width=8); d.rounded_rectangle((34, 34, 1117, 221), 18, outline=cor("c08f3a"), width=3)
meio(d, "PADARIA", 26, letra("georgiab.ttf", 100), "fbeecb", 1152, "3d0f0d"); meio(d, "do Seu Antônio", 128, letra("georgiaz.ttf", 78), "f0c55a", 1152, "3d0f0d")
for x in (62, 890): pao_frances(d, x, 92, 200, 84)
lt = lt.resize((288, 64), Image.LANCZOS)
for i in range(3): salvar(lt.crop((96 * i, 0, 96 * i + 96, 64)), f"block/letreiro_{i}")
ct = Image.new("RGBA", (256, 384), cor("f6ecd2")); d = ImageDraw.Draw(ct)
d.rectangle((8, 8, 247, 375), outline=cor("b23a2e"), width=8)
meio(d, "PÃO", 14, letra("georgiab.ttf", 72), "b23a2e", 256); meio(d, "quentinho", 90, letra("georgiaz.ttf", 40), "b23a2e", 256)
for x in (84, 128, 172): d.line([(x + (6 if j % 2 else -6), 176 - j * 9) for j in range(5)], fill=cor("c9b48c"), width=6, joint="curve")
pao_frances(d, 34, 180, 188, 88)
d.rectangle((24, 286, 232, 364), fill=cor("b23a2e")); meio(d, PRECO, 294, letra("timesbd.ttf", 54), "fff4d8", 256)
salvar(ct.resize((64, 96), Image.LANCZOS), "block/cartaz")
def frente(a, b, tex): return dict(**{"from": a, "to": b}, faces=dict(south=dict(texture="#" + tex, uv=[0, 0, 16, 16])))
bloco("letreiro", *[[C([-15.95, .6, .2], [31.95, 27.4, 2], "madeira_escura"), frente([-16, 0, 2.05], [32, 28, 2.1], f"letreiro_{i}"), C([-16, 27, 0], [32, 28.1, 3.4], "madeira_clara"), C([-16, 0, 0], [32, 1, 3.4], "madeira_clara"),
    C([7.5, 28, .6], [8.4, 32, 1.5], "ferro"), C([7.5, 31, 1.5], [8.4, 31.9, 9], "ferro"), C([5.6, 29.4, 7.4], [10.3, 31, 11], "ferro"), C([6.2, 29.2, 8], [9.7, 29.4, 10.4], "amarelo")] for i in range(3)])
bloco("cartaz", [C([0, -3, 0], [16, 21, .3], "papel"), frente([0, -3, .32], [16, 21, .36], "cartaz"), C([.6, 19.6, .36], [1.5, 20.5, .8], "ferro"), C([14.5, 19.6, .36], [15.4, 20.5, .8], "ferro")])

# pao frances de verdade: gordinho, dourado, com os cortes claros; saco de papel e cesta de vime
import math, random
random.seed(7)
pv = Image.new("RGBA", (32, 32))                                                  # comprido na vertical
for y in range(32):
    for x in range(32):
        k = 1 - abs(x - 15.5) / 16; f = min(y, 31 - y) / 6                       # beirada e pontas mais tostadas
        k = min(1, k * 1.5) * min(1, .55 + f * .45); r = random.uniform(-.06, .06)
        a, b = (150, 84, 34), (226, 164, 80)
        pv.putpixel((x, y), tuple(int(max(0, min(255, (p + (q - p) * k) * (1 + r)))) for p, q in zip(a, b)) + (255,))
d = ImageDraw.Draw(pv)
for y in (6, 13, 20):                                                             # cortes inclinados: miolo claro, casca levantada de um lado
    d.line((9, y + 6, 22, y), fill=cor("8f4f1e"), width=1); d.line((9, y + 5, 22, y - 1), fill=cor("f7e3b4"), width=1); d.line((9, y + 4, 22, y - 2), fill=cor("f0cf92"), width=1); d.line((10, y + 3, 21, y - 2), fill=cor("c98236"), width=1)
salvar(pv, "block/pao_v"); salvar(pv.transpose(Image.ROTATE_90), "block/pao_h")
kr = Image.new("RGBA", (32, 32))
for x in range(32):
    for y in range(32):
        k = 1 + random.uniform(-.035, .035) + (-.10 if x in (7, 24) else .06 if x in (8, 25) else 0) + (-.06 if (x + y * 2) % 23 == 0 else 0)
        kr.putpixel((x, y), tuple(int(min(255, v * k)) for v in (201, 160, 108)) + (255,))
for x in range(32):                                                               # boca do saco em zigue-zague
    for y in range(3 - abs(x % 6 - 3)): kr.putpixel((x, y), (0, 0, 0, 0))
salvar(kr, "block/saco"); kf = kr.copy(); d = ImageDraw.Draw(kf)
d.ellipse((9, 14, 22, 21), outline=cor("7a3b22")); [d.line((x, 19, x + 2, 16), fill=cor("7a3b22")) for x in (12, 15, 18)]; d.line((10, 24, 21, 24), fill=cor("7a3b22")); d.line((12, 26, 19, 26), fill=cor("7a3b22"))
salvar(kf, "block/saco_frente")
vm = Image.new("RGBA", (16, 16))
for x in range(16):
    for y in range(16):
        k = (.78 if (x // 2 + y // 2) % 2 else 1.0) * (.86 if (y % 2 if (x // 2 + y // 2) % 2 else x % 2) else 1)
        vm.putpixel((x, y), tuple(int(v * k) for v in (178, 126, 66)) + (255,))
salvar(vm, "block/vime")
def paozinho(c, comp, r, eixo="x", rot=None, desde=0):   # c = centro; roliço: em cada pedaco, duas caixas cruzadas; desde = parte escondida, que nem precisa existir
    r2 = lambda z: round(z, 3); peca = []
    i = "xyz".index(eixo); o1, o2 = [k for k in range(3) if k != i]
    for n, (p0, p1, e) in enumerate(((0, .05, .42), (.05, .14, .74), (.14, .86, 1), (.86, .95, .74), (.95, 1, .42))):
        if p1 <= desde: continue
        p0 = max(p0, desde)
        for m, (q1, q2) in enumerate(((1, .68), (.68, 1))):
            g = .002 * m; a, b = [0] * 3, [0] * 3
            a[i], b[i] = c[i] - comp / 2 + p0 * comp + g, c[i] - comp / 2 + p1 * comp - g
            for o, q in ((o1, q1), (o2, q2)): a[o], b[o] = c[o] - r * e * q, c[o] + r * e * q
            faces = {}
            for f, (ei, sinal) in dict(west=(0, 0), east=(0, 1), down=(1, 0), up=(1, 1), north=(2, 0), south=(2, 1)).items():
                if ei == i: faces[f] = dict(texture="#pao_" + ("v" if eixo == "y" else "h"), uv=[1, 1, 3, 3]); continue
                o = o2 if ei == o1 else o1; w0, w1 = (a[o] - c[o] + r) / (2 * r) * 16, (b[o] - c[o] + r) / (2 * r) * 16
                l0, l1 = (a[i] - c[i] + comp / 2) / comp * 16, (b[i] - c[i] + comp / 2) / comp * 16
                faces[f] = dict(texture="#pao_v", uv=[r2(w0), r2(16 - l1), r2(w1), r2(16 - l0)]) if eixo == "y" else dict(texture="#pao_h", uv=[r2(l0), r2(w0), r2(l1), r2(w1)])
            q = {"from": [r2(v) for v in a], "to": [r2(v) for v in b], "faces": faces}
            if rot: q["rotation"] = dict(origin=rot[0], axis=rot[1], angle=rot[2])
            peca.append(q)
    return peca
def folha_papel(a, b, tex, lados): return {"from": a, "to": b, "faces": {l: dict(texture="#" + tex, uv=[0, 0, 16, 16]) for l in lados}}
saco = [folha_papel([3.6, 0, 5], [12.4, 10.5, 5], "saco_frente", ("north", "south")), folha_papel([3.6, 0, 11], [12.4, 10.5, 11], "saco_frente", ("north", "south")), folha_papel([3.6, 0, 5], [3.6, 10.5, 11], "saco", ("east", "west")), folha_papel([12.4, 0, 5], [12.4, 10.5, 11], "saco", ("east", "west")), C([3.7, .02, 5.1], [12.3, 7, 10.9], "couro")]
paes_saco = paozinho([6, 9.6, 7.3], 10, 1.75, "y", ([6, 6, 7.3], "z", 22.5), .3) + paozinho([10, 9.8, 7.6], 10, 1.75, "y", ([10, 6, 7.6], "z", -22.5), .3) + paozinho([8, 10.6, 9.1], 10, 1.7, "y", None, .3)
# o pao na mesa: cesta de vime com pano (a mesa tem 14 de altura, por isso comeca em -2)
V = "vime"
def CV(a, b, tex):   # como C, mas a textura comeca em 0 (aqui a altura e negativa e sairia da textura)
    x, y, z = [min(16, round(b[i] - a[i], 3)) for i in range(3)]
    return {"from": a, "to": b, "faces": {f: dict(texture="#" + tex, uv=[0, 0, *uv]) for f, uv in dict(north=(x, y), south=(x, y), east=(z, y), west=(z, y), up=(x, z), down=(x, z)).items()}}
bloco("pao_mesa", CESTA := [CV([1.6, -1.8, 2.8], [14.4, -1, 13.2], V), CV([1.6, -1, 2.8], [14.4, 1.8, 3.6], V), CV([1.6, -1, 12.4], [14.4, 1.8, 13.2], V), CV([1.62, -1, 3.6], [2.4, 1.8, 12.4], V), CV([13.6, -1, 3.6], [14.38, 1.8, 12.4], V), CV([2.4, -.9, 3.6], [13.6, .5, 12.4], "lencol"), CV([5, .6, 13.24], [11, 2.1, 13.5], "lencol"), CV([5, 1.85, 12], [11, 2.12, 13.2], "lencol")]
    + paozinho([8, 2.1, 5.9], 9.8, 1.7) + paozinho([8.2, 2.1, 9.9], 9.8, 1.75) + paozinho([7.9, 4.6, 7.9], 9.4, 1.65, "x", ([7.9, 4.6, 7.9], "y", 22.5)), CESTA + paozinho([8, 2.1, 5.9], 9.8, 1.7) + paozinho([8.2, 2.1, 9.9], 9.8, 1.75))
# a caminha do cachorro: cesto de vime com almofada, mais baixo na frente
bloco("caminha", [C([-1, 0, -1], [17, .9, 17], V), C([-2, 0, -2], [18, 5.4, -.4], V), C([-2, 0, -.4], [-.4, 5.4, 16.4], V), C([16.4, 0, -.4], [18, 5.4, 16.4], V), C([-2, 0, 16.4], [18, 2.4, 18], V),
    C([-2.2, 5.4, -2.2], [18.2, 6.2, -.2], "madeira"), C([-2.2, 5.4, -.2], [-.2, 6.2, 18.2], "madeira"), C([16.2, 5.4, -.2], [18.2, 6.2, 18.2], "madeira"), C([-.4, .9, -.4], [16.4, 2.1, 16.4], "colcha_azul"), C([1, 2.1, 1], [15, 2.6, 15], "lencol")])
# itens na mao
def mao(esc=.55, r=(0, 0, 0), t=(0, 3, 1), p=(0, 0, 0), esc1=None, t1=None):   # esc1, t1: so na propria mao
    return dict(thirdperson_righthand=dict(rotation=[0, 0, 0], translation=[0, 3, 1], scale=[esc * .8] * 3), firstperson_righthand=dict(rotation=list(r), translation=list(t1 or t), scale=[esc1 or esc] * 3), ground=dict(rotation=[0, 0, 0], translation=[0, 2, 0], scale=[esc] * 3), gui=dict(rotation=[30, 225, 0], translation=[0, 0, 0], scale=[.7] * 3), head=dict(rotation=[0, 0, 0], translation=[0, 0, 0], scale=[1] * 3), fixed=dict(rotation=[0, 0, 0], translation=[0, 0, 0], scale=[1] * 3))
def jarra(ch):
    r = [C([5, 0, 5], [11, 1, 11], "metal"), C([5, 1, 5], [11, 11, 5.6], "metal"), C([5, 1, 10.4], [11, 11, 11], "metal"), C([5, 1, 5.6], [5.6, 11, 10.4], "metal"), C([10.4, 1, 5.6], [11, 11, 10.4], "metal"), C([11, 3, 7.4], [13.4, 4, 8.6], "metal"), C([12.6, 4, 7.4], [13.6, 9, 8.6], "metal"), C([11, 9, 7.4], [13.4, 10, 8.6], "metal")]
    return r + ([C([5.6, 1, 5.6], [10.4, 9, 10.4], "agua")] if ch else [])
pano_j = [C([3, 0, 3], [13, .3, 13], "lencol")]   # paninho no balcao, ao lado da pia: mostra onde a jarra volta
bloco("jarra_pia", pano_j + sobe(menor(jarra(False), .82), .3), pano_j)   # no lugar; so o paninho
modelo("racao", [C([4, 0, 5], [12, 12, 11], "vermelho"), C([4.6, 3, 11], [11.4, 8.5, 11.2], "lencol"), C([6.5, 4, 11.2], [9.5, 7, 11.4], "racao"), C([4, 12, 7], [12, 14, 9], "vermelho")], mao(.7, (0, 200, 0), (0, 2, 0)), True)
modelo("jarra", jarra(False), mao(.7, (0, 160, 0), (0, 3, 0)), True)
modelo("jarra_cheia", jarra(True), mao(.7, (0, 160, 0), (0, 3, 0)), True)
modelo("pao", saco + paes_saco, mao(.75, (0, 200, 0), (0, 2, 0), esc1=.5, t1=(0, 4.5, 0)), True)
modelo("paozinho", paozinho([8, 7, 8], 11, 2.6), mao(.6, (12, 35, 8), (0, 5, 0), esc1=.5, t1=(0, 5, 0)), True)
modelo("guia", [C([6, 0, 7], [7, 14, 8], "vermelho"), C([9, 0, 7], [10, 14, 8], "vermelho"), C([6, 13, 7], [10, 14, 8], "vermelho")], mao(), True)
modelo("i_livro", livro(4, 0, 3, "vermelho") + livro(5, 1.6, 4, "azul", 22.5), mao(.8, (20, 20, 0), (0, 4, 0)), True)
modelo("i_louca", louca, mao(.8, (10, 0, 0), (-1, 4, 0)), True)
modelo("i_sapatinho", menor(sap, .58), mao(1, (10, 215, 0), (-2, 5, -1)), True)
modelo("i_bola", bola, mao(.9, (0, 0, 0), (0, 5, 0)), True)
for i, c in enumerate(CR): modelo(f"i_roupa_{i}", [C([3, 0, 3], [13, 2, 12], c), C([3.4, 2, 3.4], [12.6, 3.8, 11.6], c), C([4, 3.8, 4], [12, 5, 11], c)], mao(.8, (15, 20, 0), (0, 4, 0)), True)
# ---- Capitulo 2: a praca da estacao
SL, FE = "madeira_clara", "ferro"
def banco(lado, n):   # metade a = lado x menor, b = lado x maior; n: 0 quebrado, 1 com a tabua solta, 2 inteiro
    a = lado == "a"; x = .4 if a else 14
    r = [C([x, 0, 2], [x + 1.6, 7, 3.6], FE), C([x, 0, 12.4], [x + 1.6, 11, 14], FE), C([x, 5.6, 3.6], [x + 1.6, 7, 12.4], FE), C([x, 7, .8], [x + 1.6, 18, 2.4], FE), C([x, 11, 2.4], [x + 1.6, 12.2, 14.6], FE)]
    x0, x1 = (0, 16)
    ass = [C([x0, 7.05, z], [x1, 8.3, z + 3], SL) for z in (3, 6.8, 10.6)]
    enc = [C([x0, y, 2.45], [x1, y + 2.6, 3.4], SL) for y in (10, 14.2)]
    if a and n == 0: return r + ass[:1] + enc[1:] + [C([3, 0, 5], [15, 1.2, 8], SL, ([8, 0, 8], "y", 22.5)), C([10, 7.05, 6.8], [16, 8.3, 9.8], SL)]
    if a and n == 1: return r + ass + enc[1:] + [C([2, 8.6, 7], [15, 9.8, 9.6], SL, ([8, 8, 8], "y", -22.5))]
    return r + ass + enc
bloco("banco_a", *[banco("a", n) for n in range(3)]); bloco("banco_b", banco("b", 2))
# as mesmas flores que se colhem na praca (na ordem de Praca.FLOR), abertas em leque a partir de um ponto so
FLS = [("pink_tulip", "z", 22.5, 13), ("orange_tulip", "z", -22.5, 13), ("blue_orchid", "x", 22.5, 13), ("allium", "x", -22.5, 13), ("lily_of_the_valley", None, 0, 14)]
def ramo(i, y):
    n, eixo, ang, a = FLS[i]; m = a / 2; k = i * .03; r = []
    for p0, p1, lados in (([8 - m, y, 8 + k], [8 + m, y + a, 8 + k], ("north", "south")), ([8 + k, y, 8 - m], [8 + k, y + a, 8 + m], ("west", "east"))):
        e = {"from": p0, "to": p1, "shade": False, "faces": {l: dict(texture="#mc_" + n, uv=[0, 0, 16, 16]) for l in lados}}
        if eixo: e["rotation"] = dict(origin=[8, y + 1, 8], axis=eixo, angle=ang)
        r.append(e)
    return r
def buque(quais, y): return [e for i in quais for e in ramo(i, y)]
vf = [C([3, 0, 3], [13, 1.6, 13], "louca_velha"), C([4, 1.6, 4], [12, 8, 12], "louca_velha"), C([3, 8, 3], [13, 9.6, 13], "louca_velha"), C([4, 9.5, 4], [12, 9.8, 12], "terra")]
bloco("vaso", vf, vf + buque(range(5), 8.6))
cxf = [C([2, 0, 5], [14, 6, 11], "vermelho"), C([1.8, 6, 4.8], [14.2, 7, 11.2], "metal_escuro"), C([4, 7, 7.4], [5, 9.6, 8.6], "metal"), C([11, 7, 7.4], [12, 9.6, 8.6], "metal"), C([4, 9.6, 7.4], [12, 10.6, 8.6], "metal"), C([7, 3.6, 11], [9, 5.6, 11.4], "latao")]
bloco("ferramentas", cxf)
def balde(): return [C([4, 0, 4], [12, 1, 12], "metal"), C([4, 1, 4], [12, 9, 4.8], "metal"), C([4, 1, 11.2], [12, 9, 12], "metal"), C([4, 1, 4.8], [4.8, 9, 11.2], "metal"), C([11.2, 1, 4.8], [12, 9, 11.2], "metal"), C([4.8, 1, 4.8], [11.2, 7.6, 11.2], "agua"), C([3.4, 8, 7.4], [4, 13, 8.6], "metal_escuro"), C([12, 8, 7.4], [12.6, 13, 8.6], "metal_escuro"), C([3.4, 13, 7.4], [12.6, 13.8, 8.6], "metal_escuro")]
bloco("balde", balde())
bloco("mala", [C([1, 0, 5], [15, 10, 11], "couro"), C([3, -.05, 4.8], [4.4, 10.1, 11.2], "madeira_clara"), C([11.6, -.05, 4.8], [13, 10.1, 11.2], "madeira_clara"), C([6, 10, 7.4], [6.8, 11.4, 8.6], "madeira_escura"), C([9.2, 10, 7.4], [10, 11.4, 8.6], "madeira_escura"), C([6, 11.4, 7.4], [10, 12.2, 8.6], "madeira_escura")])
bloco("trilho", [C([x, 0, -14], [x + 4.4, 2, 30], "madeira_escura") for x in (1.8, 9.8)] + [q for z in (-9, 23) for q in (C([0, 2, z], [16, 2.8, z + 3], "metal_escuro"), C([0, 2.8, z + 1], [16, 5, z + 2], "metal"))])
# o bilhete de trem, nunca picotado
bi = Image.new("RGBA", (256, 128), cor("ead7a4")); d = ImageDraw.Draw(bi); d.rectangle((6, 6, 249, 121), outline=cor("9c3b2c"), width=6); d.line((186, 8, 186, 120), fill=cor("9c3b2c"), width=4)
meio(d, "TREM", 14, letra("georgiab.ttf", 44), "7a2c20", 190); meio(d, "17:00", 66, letra("georgiab.ttf", 40), "3b2a20", 190); d.text((199, 34), "1", font=letra("georgiab.ttf", 56), fill=cor("7a2c20"))
salvar(bi.resize((64, 32), Image.LANCZOS), "block/bilhete")
def bilh(y, rot=None):
    e = dict(**{"from": [3, y, 5.5], "to": [13, y + .25, 10.5]}, faces={**{f: dict(texture="#papel", uv=[0, 0, 10, 1]) for f in ("north", "south", "east", "west", "down")}, "up": dict(texture="#bilhete", uv=[0, 0, 16, 16])})
    if rot: e["rotation"] = dict(origin=[8, 0, 8], axis="y", angle=rot)
    return [e]
bloco("bilhete", bilh(.05, 22.5))
es = pano("23465c", .05, 288).crop((0, 0, 288, 96)).resize((1152, 384), Image.NEAREST); d = ImageDraw.Draw(es)
d.rounded_rectangle((20, 20, 1131, 363), 30, outline=cor("efe3c2"), width=10)
meio(d, "ESTAÇÃO", 36, letra("georgiab.ttf", 170), "f6ecd2", 1152, "0f2430"); meio(d, "SAUDADE", 236, letra("georgiab.ttf", 92), "e9c46a", 1152, "0f2430")
salvar(es.resize((144, 48), Image.LANCZOS).crop((0, 0, 144, 48)), "block/placa_estacao")
bloco("placa_estacao", [C([-15.95, .1, .2], [31.95, 15.9, 1.4], "madeira_escura"), frente([-15.9, .2, 1.45], [31.9, 15.8, 1.5], "placa_estacao"), C([-16, 15.4, 0], [32, 16, 2.2], "madeira_clara"), C([-16, 0, 0], [32, .6, 2.2], "madeira_clara")])
# o relogio parou as cinco
rl = Image.new("RGBA", (256, 256), cor("33322f")); d = ImageDraw.Draw(rl); d.rectangle((14, 14, 241, 241), fill=cor("f3ead2"))
import math
for k in range(12):
    a = math.radians(30 * k); d.line([(128 + 104 * math.sin(a), 128 - 104 * math.cos(a)), (128 + (78 if k % 3 == 0 else 90) * math.sin(a), 128 - (78 if k % 3 == 0 else 90) * math.cos(a))], fill=cor("33281f"), width=12)
for ang, L, w in ((150, 58, 18), (0, 84, 12)): a = math.radians(ang); d.line([(128, 128), (128 + L * math.sin(a), 128 - L * math.cos(a))], fill=cor("33281f"), width=w)
salvar(rl.resize((64, 64), Image.LANCZOS), "block/relogio")
bloco("relogio", [C([1, 1, 0], [15, 15, 2], "ferro"), frente([1.6, 1.6, 2.05], [14.4, 14.4, 2.1], "relogio"), C([.4, .4, 0], [15.6, 1, 2.8], "latao"), C([.4, 15, 0], [15.6, 15.6, 2.8], "latao"), C([.4, 1, 0], [1, 15, 2.8], "latao"), C([15, 1, 0], [15.6, 15, 2.8], "latao")])
# o buque na mao: um modelo para cada combinacao de flores colhidas; completo, ganha papel e fita
papel_b = [C([6, 1, 6], [10, 3.4, 10], "papel"), C([5.4, 3.4, 5.4], [10.6, 5.4, 10.6], "papel"), C([5.8, 2.6, 5.8], [10.2, 3.6, 10.2], "vermelho")]
fm = mao(.9, (0, 20, 0), (0, 3, 0))
for n in range(1, 31): modelo(f"flores_{n}", buque([i for i in range(5) if n >> i & 1], 1), fm, True)
modelo("flores", buque(range(5), 1) + papel_b, fm, True)
p = A / "models/item/flores.json"; o = json.loads(p.read_text(encoding="utf8"))
escreve(p, {**o, "overrides": [dict(predicate=dict(custom_model_data=n), model=f"quemsonha:item/flores_{n}" if n < 31 else "quemsonha:item/flores_31") for n in range(1, 32)]})
escreve(A / "models/item/flores_31.json", o)
modelo("balde", balde(), mao(.8, (0, 90, 0), (0, 1, 0)), True)
modelo("martelo", [C([7.2, 0, 7.2], [8.8, 13, 8.8], "madeira_clara"), C([4, 12, 6.6], [11, 15, 9.4], "metal_escuro"), C([11, 12.6, 7.2], [13.6, 14.4, 8.8], "metal")], mao(.9, (0, 100, 0), (0, 3, 0)), True)
modelo("tabua", [C([-6, 1, 6.4], [22, 2.6, 9.6], SL)], mao(.7, (20, 60, 0), (0, 4, 0)), True)
modelo("guia_boca", [C([1, 1.6, 7.2], [15, 2.8, 8.4], "vermelho"), C([1, -7, 7.2], [2.2, 1.6, 8.4], "vermelho"), C([13.8, -5, 7.2], [15, 1.6, 8.4], "vermelho"), C([13.4, -6.4, 6.9], [15.4, -5, 8.7], "metal")], mao(), True)
modelo("i_bilhete", bilh(6), mao(1, (62, 0, 0), (-1, 5, 0)), True)
# o bebe na manta: deitado ao longo de x, a cabeca do lado x maior
modelo("bebe", [C([2, 5, 5.2], [11, 9.4, 10.8], "manta"), C([1, 5.6, 6], [2, 8.6, 10], "manta"), C([10, 5, 5], [15, 7, 11], "manta"), C([10.4, 6, 5], [15.4, 10.4, 6], "manta"), C([10.4, 6, 10], [15.4, 10.4, 11], "manta"), C([14.6, 6, 6], [15.6, 10.4, 10], "manta"), C([11, 6.4, 6], [14.6, 10, 10], "pele"), C([13.8, 6.3, 5.9], [14.7, 10.2, 10.1], "couro"), C([12.4, 9.8, 6.8], [12.8, 10.1, 7.6], "couro"), C([12.4, 9.8, 8.4], [12.8, 10.1, 9.2], "couro"), C([4, 9, 5.1], [5.2, 9.6, 10.9], "colcha_azul")], mao(1), True)
for n in "pote_comida pote_agua cama_cabeca cama_pe cortina livro quadro planta louca pia armario gancho bolinha roupa varal sapatinho mesa cadeira sofa berco radio almofada".split(): pass

# ---- Capitulos 3 a 6
exec((pathlib.Path(__file__).parent / "modelos_novos.py").read_text(encoding="utf8"))

# ---- pele das pessoas (formato 64x64 do jogador)
def pele(nome, pel, cab, blusa, calca, sapato, olhos="3b2a20", idoso=False, comprido=False, avental=None, bigode=False, saia=False):
    im = Image.new("RGBA", (64, 64)); p = im.load()
    def pinta(x, y, w, h, c, var=.035):
        c = cor(c) if isinstance(c, str) else c
        for a in range(x, x + w):
            for b in range(y, y + h): p[a, b] = tom(c, 1 + rnd.uniform(-var, var))
    def caixa_uv(u, v, w, h, d, c): pinta(u + d, v, w * 2, d, c); pinta(u, v + d, 2 * (w + d), h, c)
    caixa_uv(0, 0, 8, 8, 8, pel)
    pinta(8, 0, 8, 8, cab); pinta(0, 8, 8, 5, cab); pinta(16, 8, 8, 5, cab); pinta(24, 8, 8, 7 if not comprido else 8, cab); pinta(8, 8, 8, 2, cab)
    pinta(0, 13, 3, 2, cab); pinta(21, 13, 3, 2, cab)
    if comprido: pinta(0, 8, 4, 8, cab); pinta(20, 8, 4, 8, cab); pinta(8, 10, 1, 4, cab); pinta(15, 10, 1, 4, cab)
    for x in (10, 13): p[x, 12] = cor(olhos); p[x + (-1 if x == 10 else 1), 12] = cor("f4f0ea")
    for x in (9, 10, 13, 14): p[x, 11] = tom(cor(cab), .85)
    p[11, 13] = p[12, 13] = tom(cor(pel), .9)
    for x in (11, 12): p[x, 14] = cor("a9655a")
    if bigode:
        for x in (10, 11, 12, 13): p[x, 13 if x in (11, 12) else 14] = cor(cab)
    if idoso:
        for x in (9, 14): p[x, 13] = tom(cor(pel), .86)
    caixa_uv(16, 16, 8, 12, 4, blusa)
    if avental: pinta(20, 22, 8, 10, avental); pinta(21, 20, 1, 2, avental); pinta(26, 20, 1, 2, avental)
    else:
        for y in range(21, 32, 3): p[23, y] = tom(cor(blusa), .75)
    pinta(22, 20, 4, 1, pel)
    for u, v in ((40, 16), (32, 48)):
        caixa_uv(u, v, 4, 12, 4, pel); pinta(u + 4, v, 4, 4, blusa); pinta(u, v + 4, 16, 6, blusa)
    for u, v in ((0, 16), (16, 48)):
        caixa_uv(u, v, 4, 12, 4, calca); pinta(u, v + 13, 16, 3, sapato); pinta(u + 8, v, 4, 4, sapato)
        if saia: pinta(u, v + 11, 16, 2, pel)
    if comprido:                                              # cabelo solto por cima das costas
        pinta(32 + 24, 8, 8, 8, cab); pinta(16 + 16, 32 + 4, 8, 4, cab)
    salvar(im, f"entity/{nome}")
pele("ele", "d9a47c", "3b2417", "5b7fa8", "4a4238", "33261d")
pele("ela", "e6b592", "6b3a22", "c9707a", "d9c9a8", "6a4432", comprido=True, saia=True)
pele("lurdes", "d3a07e", "c9c4be", "8a6bb0", "6f5a8a", "5a3d33", idoso=True, comprido=False, avental="efe6d2", saia=True)
pele("antonio", "c98f68", "8c867e", "e9e4da", "555a63", "2f2a27", idoso=True, avental="f7f4ee", bigode=True)

pele("ele_jovem", "d9a47c", "3b2417", "efe9dc", "5a4632", "33261d")
pele("ela_jovem", "e6b592", "6b3a22", "e0b94f", "e0b94f", "6a4432", comprido=True, saia=True)
pele("nonato", "8d5b3c", "d6d2cb", "2f4a6b", "263c57", "1f1b19", idoso=True, bigode=True)

pele("ele_praia", "d9a47c", "3b2417", "d9a47c", "3f6f9f", "d9a47c", saia=True)
pele("filho", "e2b08a", "3b2417", "e2b08a", "d8593f", "e2b08a", saia=True)
pele("filho_adulto", "dba884", "3b2417", "4f7a5c", "3d4653", "2c2420", bigode=True)
pele("ele_grisalho", "d3a07e", "a39c93", "8a5a44", "4a4238", "33261d", idoso=True)
pele("ela_grisalha", "e0b090", "b3aaa2", "7c9a86", "cfc0a4", "6a4432", idoso=True, comprido=True, saia=True)
pele("velho", "cf9f80", "e6e2dc", "7d6a55", "4c4a4e", "2f2a27", idoso=True)
pele("ela_velha", "dcae92", "ddd8d2", "8fa3bd", "7c8797", "5a4a44", idoso=True, comprido=True, saia=True)
pele("enfermeira", "8d5b3c", "2b211d", "f2f5f5", "f2f5f5", "dfe6e6")
pele("neta", "e6b592", "5a3322", "f0b93f", "f0b93f", "b34a4a", comprido=True, saia=True)
pele("zeca", "a8704a", "c9c4be", "c9683f", "6a6f58", "4a3526", idoso=True, bigode=True)
im = Image.open(A / "textures/entity/zeca.png"); p = im.load()                             # chapeu de palha, na camada de fora da cabeca
for x in range(32, 64):
    for y in range(12):
        if y < 8 and 40 <= x < 48 or 8 <= y < 11: p[x, y] = tom(cor("9a3b2e" if y == 10 else "dcb96a"), 1 + rnd.uniform(-.09, .09))
salvar(im, "entity/zeca")
im = Image.open(A / "textures/entity/enfermeira.png"); p = im.load()                       # a touca e a cruzinha
for x in range(40, 48):
    for y in (8, 9): p[x, y] = cor("f6f8f8")
    for y in range(5, 8): p[x, y] = cor("f6f8f8")
p[43, 8] = p[44, 8] = cor("4aa39a")
salvar(im, "entity/enfermeira")

# ---- os cachorros, no molde do lobo (64x32): o caramelo e mais quatro para escolher no menu
def cachorro(nome, base, claro, escuro, olho="2a1a10", mancha=None):
    """mancha: funcao (parte, face, x, y) -> cor ou None, por cima do desenho comum"""
    im = Image.new("RGBA", (64, 32)); p = im.load()
    CAR, CLARO, ESC = cor(base), cor(claro), cor(escuro)
    def cx(parte, u, v, w, h, d, lados, var=.05):
        f = dict(up=(u + d, v, w, d), down=(u + d + w, v, w, d), east=(u, v + d, d, h), north=(u + d, v + d, w, h), west=(u + d + w, v + d, d, h), south=(u + 2 * d + w, v + d, w, h))
        for n, (a, b, c, e) in f.items():
            for x in range(c):
                for y in range(e): p[a + x, b + y] = tom((mancha and mancha(parte, n, x, y)) or lados(n, x, y), 1 + rnd.uniform(-var, var))
    def cabeca(f, x, y):
        if f == "north" and y >= 4: return CLARO
        if f in ("east", "west") and y >= 5: return CLARO
        if f == "down": return CLARO
        return CAR
    cx("cabeca", 0, 0, 6, 6, 4, cabeca)
    for x in (5, 8): p[x, 6] = cor(olho)
    for x in (4, 9): p[x, 6] = cor("f3ece0")
    cx("focinho", 0, 10, 3, 3, 4, lambda f, x, y: CAR if f == "up" else CLARO)
    p[5, 14] = cor("1c1412"); p[5, 15] = cor("8a6748"); p[5, 13] = cor("1c1412")   # so a ponta do focinho e preta
    cx("orelha", 16, 14, 2, 2, 1, lambda f, x, y: ESC if f != "north" or y == 0 else cor("d9a58a"))
    cx("corpo", 18, 14, 6, 9, 6, lambda f, x, y: CLARO if f == "north" else CAR)            # o corpo e girado no modelo: o "norte" vira a barriga
    cx("juba", 21, 0, 8, 6, 7, lambda f, x, y: CLARO if f == "north" else tom(CAR, .95))
    cx("pata", 0, 18, 2, 8, 2, lambda f, x, y: CLARO if y > 4 and f not in ("up",) else CAR)
    cx("rabo", 9, 18, 2, 8, 2, lambda f, x, y: CLARO if y > 5 or f == "down" else ESC if f == "north" else CAR)
    salvar(im, f"entity/cachorro_{nome}")
    for n, quanto in ((3, .62), (2, .4), (1, .18)):   # sujo de lama: 3 = muito
        su = im.copy(); q = su.load()
        for x in range(64):
            for y in range(32):
                if q[x, y][3] and (x, y) not in ((5, 6), (8, 6), (4, 6), (9, 6)) and rnd.random() < quanto: q[x, y] = tom(cor("4a3323"), rnd.uniform(.85, 1.15))
        salvar(su, f"entity/cachorro_{nome}_sujo_{n}")
def fogo(parte, f, x, y):            # preto: sobrancelhas cor de canela
    if parte == "cabeca" and f == "north" and y == 1 and x in (1, 4): return cor("a8622c")
    if parte == "cabeca" and f in ("east", "west") and y == 5: return cor("a8622c")
    if parte == "pata" and f != "up" and y in (4, 5): return cor("a8622c")
def malhas(parte, f, x, y):          # malhado: meia cara e manchas grandes
    M, P = cor("7a4a2a"), cor("8f5a34")
    if parte == "cabeca" and (f == "north" and x < 3 and y < 4 or f == "up" and x < 3 or f == "east"): return M
    if parte == "corpo" and f != "north" and ((x - 2) ** 2 + (y - 3) ** 2 < 6 or (x - 5) ** 2 + (y - 7) ** 2 < 4): return P
    if parte == "juba" and f in ("west", "south") and (x - 3) ** 2 + (y - 2) ** 2 < 8: return M
    if parte == "rabo" and y < 4: return M
def mascara(parte, f, x, y):         # cinza: mascara clara, costas escuras
    if parte == "cabeca" and f == "north" and (y >= 3 or y == 1 and x in (1, 4)): return cor("eceae4")
    if parte == "cabeca" and f == "north" and x in (2, 3): return cor("3f454d")
    if parte in ("corpo", "juba") and f == "south": return cor("4a5159")
cachorro("caramelo", "c98a45", "ecd0a0", "9a6229")
cachorro("preto", "2b2624", "e8e0d4", "1c1817", "6b3f1c", fogo)
cachorro("malhado", "efe6d6", "f7f2e8", "7a4a2a", "2a1a10", malhas)
cachorro("cinza", "717982", "eceae4", "4a5159", "4f8fc0", mascara)
cachorro("branco", "f1ebdf", "fbf8f1", "d9c4a0")

# ---- dados do mundo
escreve(D / "quemsonha/dimension_type/bairro.json", dict(ambient_light=.12, bed_works=True, coordinate_scale=1.0, effects="minecraft:overworld", has_ceiling=False, has_raids=False, has_skylight=True, height=256, infiniburn="#minecraft:infiniburn_overworld", logical_height=256, min_y=0, monster_spawn_block_light_limit=0, monster_spawn_light_level=0, natural=True, piglin_safe=False, respawn_anchor_works=False, ultrawarm=False))
escreve(D / "quemsonha/worldgen/biome/bairro.json", dict(has_precipitation=False, temperature=.8, downfall=.4, effects=dict(sky_color=0x86B8F0, fog_color=0xE6DCC4, water_color=0x4C9BD6, water_fog_color=0x1C4E70, grass_color=0x86B34E, foliage_color=0x6FA03E), carvers={}, features=[], spawn_costs={}, spawners={}))
escreve(D / "quemsonha/worldgen/world_preset/bairro.json", dict(dimensions={"minecraft:overworld": dict(type="quemsonha:bairro", generator=dict(type="minecraft:flat", settings=dict(biome="quemsonha:bairro", features=False, lakes=False, structure_overrides=[], layers=[dict(block="minecraft:bedrock", height=1), dict(block="minecraft:stone", height=60), dict(block="minecraft:dirt", height=2), dict(block="minecraft:grass_block", height=1)])))}))
# o filme da lembranca: cores desbotadas, puxando para o amarelo
u = lambda n, *v: dict(name=n, values=list(v))
escreve(A / "shaders/post/lembranca.json", dict(targets=["swap"], passes=[dict(name="color_convolve", intarget="minecraft:main", outtarget="swap", uniforms=[u("RedMatrix", 1.06, .06, .0), u("GreenMatrix", .02, .98, .0), u("BlueMatrix", .0, .06, .78), u("Offset", .03, .02, .0), u("Saturation", .42)]), dict(name="blit", intarget="swap", outtarget="minecraft:main")]))
for n, s in enumerate((.75, .5, .25, .05), 1):                                          # o Capitulo 4: as cores indo embora
    escreve(A / f"shaders/post/cinza{n}.json", dict(targets=["swap"], passes=[dict(name="color_convolve", intarget="minecraft:main", outtarget="swap", uniforms=[u("Saturation", s)]), dict(name="blit", intarget="swap", outtarget="minecraft:main")]))
for n, raio in enumerate((0, 3, 6, 10, 16)):                                            # o hospital: a vista embacando
    pas = [dict(name="color_convolve", intarget="minecraft:main", outtarget="swap", uniforms=[u("RedMatrix", 1.03, .02, .0), u("Offset", .02, .02, .02), u("Saturation", .72)]), dict(name="blit", intarget="swap", outtarget="minecraft:main")]
    for k in ((1, .5) if raio else ()):
        for a, b, v in (("minecraft:main", "swap", (1.0, 0.0)), ("swap", "minecraft:main", (0.0, 1.0))):
            pas.append(dict(name="box_blur", intarget=a, outtarget=b, use_linear_filter=True, uniforms=[u("BlurDir", *v), u("Radius", float(raio)), u("RadiusMultiplier", k)]))
    escreve(A / f"shaders/post/leito{n}.json", dict(targets=["swap"], passes=pas))
escreve(A / "sounds.json", {n: dict(sounds=[dict(name=f"quemsonha:{n}", stream=n in ("ninar", "valsa", "lago", "festa", "adeus"))]) for n in ("ninar", "passaros", "lembranca", "valsa", "apito", "trem", "lago", "festa", "adeus", "bip", "vento")})
print("ok")
