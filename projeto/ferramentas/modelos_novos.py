# Objetos dos Capitulos 3 a 6. Roda dentro de gerar_modelos.py (usa C, bloco, modelo, mao, menor... de la)
M, MC, ME = "madeira", "madeira_clara", "madeira_escura"
# o barquinho do Seu Zeca: tres blocos de comprido. O estado diz quais pecas ja tem (1 = tabua, 2 = remos, 4 = banquinho)
def barco(q):
    r = [C([-12, 0, 2], [28, 1.6, 14], ME), C([-14, 1.6, .4], [30, 5, 2], M), C([-14, 5, -.2], [30, 8, 1.4], MC), C([-14, 5, 14.6], [30, 8, 16.2], MC), C([-14, 1.6, 2], [-12, 8, 14], M), C([28, 1.6, 2], [30, 8, 14], M), C([-15.4, 3, 5], [-14, 9.6, 11], ME), C([20, 5.4, 1.4], [25, 6.6, 14.6], MC)]
    r += [C([-14, 1.6, 14], [2, 5, 15.6], M), C([14, 1.6, 14], [30, 5, 15.6], M)]                         # deste lado falta uma tabua
    if q & 1: r += [C([1.4, 1.4, 14.2], [14.6, 5.2, 15.9], "pao")]
    if q & 2: r += [C([3, 8, -3], [4.2, 9.2, 19], MC), C([2.2, 7.8, 19], [5, 9.4, 25], MC), C([2.2, 7.8, -9], [5, 9.4, -3], MC)]
    if q & 4: r += [C([-3, 5.4, 1.4], [3, 6.8, 14.6], "sofa_antigo")]
    return r
for q in range(8): modelo(f"barco_{q}", barco(q))
escreve(A / "blockstates/barco.json", dict(variants={f"facing={l},n={n}": dict(model=f"quemsonha:block/barco_{n + 4 * (k % 2)}") for k, l in enumerate(("south", "west", "north", "east")) for n in range(4)}))
remos = [C([-4, .2, 6], [18, 1.4, 7.2], MC), C([18, 0, 5], [25, 1.5, 8.2], MC), C([-6, 1.5, 9], [16, 2.7, 10.2], MC, ([8, 1, 8], "y", 22.5)), C([16, 1.3, 8], [23, 2.8, 11.2], MC, ([8, 1, 8], "y", 22.5))]
banquinho = [C([1, 3.4, 5], [15, 4.8, 11], "sofa_antigo"), C([2, 0, 5.6], [3.6, 3.4, 10.4], ME), C([12.4, 0, 5.6], [14, 3.4, 10.4], ME)]
bloco("peca", [C([0, 0, 5], [16, 1.4, 10], "pao", ([8, 0, 8], "y", 22.5)), C([2, .9, 6.6], [2.8, 1.6, 7.4], "ferro", ([8, 0, 8], "y", 22.5)), C([13, .9, 6.6], [13.8, 1.6, 7.4], "ferro", ([8, 0, 8], "y", 22.5))], remos, banquinho)
# a boia de crianca, vermelha e branca
def anel(k=0):   # deitada; oito gomos
    r = []
    for i, (a, b) in enumerate((([5, 0, 1], [11, 4, 4.4]), ([5, 0, 11.6], [11, 4, 15]), ([1, 0, 5], [4.4, 4, 11]), ([11.6, 0, 5], [15, 4, 11]))): r.append(C(a, b, "vermelho"))
    for a, b in (([2.2, .15, 2.2], [5, 3.85, 5]), ([11, .15, 2.2], [13.8, 3.85, 5]), ([2.2, .15, 11], [5, 3.85, 13.8]), ([11, .15, 11], [13.8, 3.85, 13.8])): r.append(C(a, b, "branco"))
    return r
em_pe = lambda cx: [C([c["from"][0], c["from"][2], c["from"][1]], [c["to"][0], c["to"][2], c["to"][1]], c["faces"]["up"]["texture"][1:]) for c in cx]
bloco("boia", menor(anel(), .95), em_pe(anel()))
bloco("banco_m", [q for q in banco("b", 2)[5:]])
# barquinho de papel
def barquinho(y): return [C([5, y, 6], [11, y + 2.2, 10], "manta"), C([3, y + 1.2, 6.6], [5, y + 3.2, 9.4], "manta"), C([11, y + 1.2, 6.6], [13, y + 3.2, 9.4], "manta"), C([6.4, y + 2.2, 7.6], [9.6, y + 4.6, 8.4], "papel"), C([7.4, y + 4.6, 7.65], [8.6, y + 6.2, 8.35], "papel")]
bloco("barquinho", barquinho(0), barquinho(-2))
saco_racao = [C([4, 0, 5], [12, 12, 11], "vermelho"), C([4.6, 3, 11], [11.4, 8.5, 11.2], "lencol"), C([6.5, 4, 11.2], [9.5, 7, 11.4], "racao"), C([4, 12, 7], [12, 14, 9], "vermelho")]
bloco("racao_chao", saco_racao)
# o bolo (a mesa tem 14 de altura: comeca em -2); 0 vela acesa, 1 apagada, 2 sem um pedaco
def bolo(n):
    r = [CV([2, -1.8, 2], [14, -1.2, 14], "louca_velha")]
    if n == 2: r += [CV([3, -1.2, 3], [13, 2, 8], "couro"), CV([3, 2, 3], [13, 3.4, 8], "manta"), CV([3, -1.2, 8], [8, 2, 13], "couro"), CV([3, 2, 8], [8, 3.4, 13], "manta")]
    else: r += [CV([3, -1.2, 3], [13, 2, 13], "couro"), CV([2.9, .2, 2.9], [13.1, .9, 13.1], "rosa"), CV([2.8, 2, 2.8], [13.2, 3.4, 13.2], "manta")]
    r += [CV([x, 3.4, z], [x + 1, 4.2, z + 1], "vermelho") for x, z in ((3.6, 3.6), (11.4, 3.6), (3.6, 11.4), (7.5, 3.6))]
    r += [CV([7, 3.4, 6.6], [7.9, 7.6, 7.5], "azul")]
    return r + ([CV([7.1, 7.6, 6.7], [7.8, 9.4, 7.4], "amarelo")] if n == 0 else [])
bloco("bolo", *[bolo(n) for n in range(3)])
def balao(c): return [C([4.4, 7, 4.4], [11.6, 15, 11.6], c), C([5.4, 6, 5.4], [10.6, 16, 10.6], c), C([3.6, 8.4, 5.4], [12.4, 13.6, 10.6], c), C([5.4, 8.4, 3.6], [10.6, 13.6, 12.4], c), C([7.8, -2, 7.8], [8.2, 6, 8.2], "corda")]
bloco("balao", *[balao(c) for c in ("vermelho", "amarelo", "azul", "rosa")])
# o hospital
lt0 = [C([0, 5, 1.5], [16, 6.4, 16], "metal"), C([.4, 6.4, 1.6], [15.6, 9, 15.9], "branco"), C([0, 0, 0], [1.4, 12, 1.4], "metal"), C([14.6, 0, 0], [16, 12, 1.4], "metal"), C([1.4, 7, .2], [14.6, 11.4, 1.2], "louca_velha"), C([2.4, 9, 2], [13.6, 11, 7], "manta"), C([1.2, 8.8, 9], [14.8, 11.4, 16], "colcha_azul"), C([1, 8.9, 8], [15, 11.8, 10], "lencol")]
lt1 = [C([0, 5, 0], [16, 6.4, 15], "metal"), C([.4, 6.4, .1], [15.6, 9, 15], "branco"), C([0, 0, 14.6], [1.4, 12, 16], "metal"), C([14.6, 0, 14.6], [16, 12, 16], "metal"), C([1.4, 6, 14.8], [14.6, 11.4, 15.8], "louca_velha"), C([1.2, 8.8, 0], [14.8, 10.6, 14.4], "colcha_azul"), C([3.2, 10.6, 0], [7.4, 11.6, 13], "colcha_azul"), C([8.6, 10.6, 0], [12.8, 11.6, 13], "colcha_azul"),
       C([12.9, 10.6, -2], [14.9, 12, 4.6], "lencol"), C([13, 10.6, 4.6], [14.8, 11.8, 7.6], "pele")]                                          # o braco dele, por cima da coberta
bloco("leito", lt0, lt1)
mt = Image.new("RGBA", (64, 64), cor("0d1f1c")); d = ImageDraw.Draw(mt)
lin = [(0, 26), (10, 26), (13, 22), (16, 26), (20, 26), (23, 6), (27, 40), (30, 26), (36, 26), (40, 20), (45, 26), (63, 26)]
d.line(lin, fill=cor("5dff9b"), width=2); d.line([(0, 50), (12, 50), (16, 44), (22, 52), (34, 50), (38, 44), (44, 52), (63, 50)], fill=cor("5cc8ff"), width=2); d.rectangle((50, 4, 60, 12), fill=cor("5dff9b"))
salvar(mt, "block/monitor_tela")
bloco("monitor", [C([3, 0, 3], [13, 1.2, 13], "metal_escuro"), C([7.2, 1.2, 7.2], [8.8, 13, 8.8], "metal"), C([.6, 13, 3.4], [15.4, 25, 12], "louca_velha"), frente([1.8, 14.4, 12.05], [14.2, 24, 12.1], "monitor_tela"), C([1.8, 13.3, 12], [3.4, 14, 12.4], "vermelho"), C([4.4, 13.3, 12], [6, 14, 12.4], "verde")])
bloco("soro", [C([4, 0, 4], [12, 1, 12], "metal_escuro"), C([7.4, 1, 7.4], [8.6, 30, 8.6], "metal"), C([4, 29, 7.6], [12, 30, 8.4], "metal"), C([4.2, 21, 6.6], [7, 28.6, 9.4], "vidro"), C([4.5, 21.3, 6.9], [6.7, 25, 9.1], "agua"), C([5.4, 8, 7.8], [5.8, 21, 8.2], "corda")])
# itens
modelo("i_boia", em_pe(anel()), mao(.8, (0, 20, 0), (0, 3, 0), esc1=.42, t1=(0, 4, 0)), True)
modelo("remo", [C([-8, 7, 7.4], [20, 8.2, 8.6], MC), C([20, 6, 7.2], [30, 9.4, 8.8], MC)], mao(.6, (0, 70, 20), (0, 4, 0)), True)
modelo("banquinho", banquinho, mao(.7, (10, 30, 0), (0, 5, 0)), True)
modelo("pote_vazio", pote("azul"), mao(.8, (15, 0, 0), (0, 4, 0)), True)
modelo("pote_cheio", pote("azul", "agua"), mao(.8, (15, 0, 0), (0, 4, 0)), True)
modelo("fatia", [C([3, 0, 3], [13, 1, 13], "louca_velha"), C([5, 1, 5], [10, 4.4, 11], "couro"), C([4.9, 4.4, 4.9], [10.1, 5.8, 11.1], "manta"), C([7, 5.8, 9], [8.2, 6.8, 10.2], "vermelho")], mao(.7, (10, 0, 0), (0, 5, 0)), True)
modelo("i_barquinho", barquinho(4), mao(1, (10, 30, 0), (0, 4, 0)), True)
