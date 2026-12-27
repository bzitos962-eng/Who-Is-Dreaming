"""Os sons que o Minecraft nao tem, feitos por sintese (nada gravado nem baixado; a melodia e original). python ferramentas/gerar_sons.py"""
import pathlib
import numpy as np, soundfile as sf
S = 44100; r = np.random.default_rng(5)
O = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets/quemsonha/sounds"; O.mkdir(parents=True, exist_ok=True)
nota = lambda n: 440 * 2 ** ((n - 69) / 12)


def caixinha(f, d=2.6):
    """uma lamina de caixinha de musica"""
    t = np.arange(int(S * d)) / S
    x = sum(a * np.sin(2 * np.pi * f * m * t) * np.exp(-t * q) for m, a, q in ((1, 1, 1.9), (2.0, .28, 3.2), (5.4, .16, 11), (9.1, .05, 26)))
    return x * np.minimum(1, t / .002)


def eco(x, seg=2.4, molhado=.33):
    n = int(S * seg); h = r.normal(0, 1, n) * np.exp(-np.arange(n) / S * 3.2); h /= np.sqrt((h ** 2).sum())
    m = len(x) + n; y = np.fft.irfft(np.fft.rfft(x, m) * np.fft.rfft(h, m), m)
    return np.pad(x, (0, n)) + molhado * y


def grava(n, x, pico=.8):
    x = x / np.abs(x).max() * pico
    with sf.SoundFile(O / f"{n}.ogg", "w", S, 1, format="OGG", subtype="VORBIS") as f:
        for i in range(0, len(x), 8192): f.write(x[i:i + 8192])
    print(n, round(len(x) / S, 1), "s", (O / f"{n}.ogg").stat().st_size // 1024, "KB")


# cancao de ninar, 3/4, em re maior, devagar; a corda vai acabando no fim
P = .665   # a musica vai ate o fim do filme (33 s)
mel = [(78, 2), (76, 1), (74, 2), (69, 1), (71, 1), (74, 1), (76, 1), (74, 3), (78, 2), (81, 1), (79, 2), (78, 1), (76, 1), (74, 1), (71, 1), (69, 3), (71, 2), (74, 1), (76, 2), (79, 1), (78, 1), (76, 1), (74, 1), (76, 3), (78, 2), (76, 1), (74, 2), (71, 1), (69, 1), (73, 1), (76, 1), (74, 3)]
bx = [50, 55, 55, 50, 50, 52, 57, 57, 55, 52, 57, 57, 50, 55, 57, 50]
x = np.zeros(int(S * 44)); t = .3; fim = sum(d for _, d in mel)
def soma(t, s, v): i = int(t * S); s = s[:len(x) - i]; x[i:i + len(s)] += v * s
ini = []; b = 0
lento = lambda b: P * (1 + .9 * max(0, (b - fim + 9) / 9) ** 2)
tempo = [0.3]
for k in range(fim): tempo.append(tempo[-1] + lento(k))
for n, d in mel: soma(tempo[b] + r.uniform(0, .012), caixinha(nota(n)), .9); b += d
for i, n in enumerate(bx):
    soma(tempo[i * 3], caixinha(nota(n + 12), 3), .42)
    for k, a in ((1, 19), (2, 24)): soma(tempo[i * 3 + k], caixinha(nota(n + a), 2), .2)
x = x[:int((tempo[-1] + 2.5) * S)]
grava("ninar", eco(x))
# achou uma lembranca: tres notas que sobem, com sopro
x = np.zeros(int(S * 5))
for volta, v in ((0, 1), (1.25, .38), (2.5, .14)):   # volta duas vezes, mais longe: nao corta
    for k, n in enumerate((69, 74, 81)): soma(volta + k * .17, caixinha(nota(n), 2.4), v * (.8 - .15 * k))
grava("lembranca", eco(x, 3, .6))
# passaros: assobios curtos, de tres bichos diferentes
x = np.zeros(int(S * 9))
def pio(f0, f1, d, v):
    t = np.arange(int(S * d)) / S; k = t / d; f = f0 + (f1 - f0) * k + 60 * np.sin(2 * np.pi * 28 * t)
    return v * np.sin(2 * np.pi * np.cumsum(f) / S) * np.sin(np.pi * k) ** 1.4
t = .2
while t < 7.6:
    b = r.integers(3); v = r.uniform(.25, .9)
    for k in range(r.integers(2, 6)):
        f = (3100, 4300, 2300)[b] * r.uniform(.96, 1.04)
        soma(t, pio(f, f * (1.22, .82, 1.1)[b], (.09, .06, .16)[b], v), 1); t += (.13, .085, .24)[b]
    t += r.uniform(.3, 1.3)
grava("passaros", eco(x, 1.2, .5), .5)

# ---- Capitulo 2
def corda(f, d=1.6):
    """violao de nailon: harmonicos que somem, os agudos primeiro"""
    t = np.arange(int(S * d)) / S
    return sum(np.sin(2 * np.pi * f * m * t) / m ** 1.35 * np.exp(-t * (1.6 + .9 * m)) for m in range(1, 9)) * np.minimum(1, t / .004)
def sopro(f, d):
    """flauta doce, com vibrato"""
    t = np.arange(int(S * d)) / S; v = 1 + .004 * np.sin(2 * np.pi * 5 * t) * np.minimum(1, t / .4)
    fa = 2 * np.pi * np.cumsum(f * v) / S
    return (np.sin(fa) + .22 * np.sin(2 * fa) + .06 * np.sin(3 * fa)) * np.minimum(1, t / .06) * np.minimum(1, (d - t) / .12)
# (mais comprida que o filme, de 50 s: quem apaga a musica e o fim da cena)
# valsa do encontro, em sol maior; melodia original
x = np.zeros(int(S * 75)); P = .43
ac = [(43, 59, 62), (40, 59, 64), (48, 60, 64), (50, 60, 66), (43, 59, 62), (47, 62, 66), (48, 60, 67), (50, 60, 66)]
mv = [(74, 2), (71, 1), (76, 2), (74, 1), (72, 1), (76, 1), (79, 1), (78, 3), (79, 2), (74, 1), (78, 1), (76, 1), (74, 1), (76, 2), (72, 1), (74, 3), (83, 2), (79, 1), (79, 2), (76, 1), (76, 1), (79, 1), (84, 1), (81, 3), (83, 2), (79, 1), (78, 1), (74, 1), (71, 1), (72, 1), (76, 1), (78, 1), (79, 3)]
for volta in range(7):
    for i, (b0, a1, a2) in enumerate(ac):
        t0 = .3 + (volta * 8 + i) * 3 * P
        if t0 > 69: break
        soma(t0, corda(nota(b0), 2), .5)
        for k in (1, 2):
            for a in (a1, a2): soma(t0 + k * P, corda(nota(a), 1), .22)
b = 0
for n, d in mv * 3:
    t0 = .3 + (b + 12) * P; b += d
    if t0 < 68: soma(t0, sopro(nota(n), d * P * .96), .3)
x = x[:int(72 * S)]; x[int(66 * S):] *= np.linspace(1, 0, len(x) - int(66 * S))
grava("valsa", eco(x))
# apito de trem a vapor: um acorde soprado
def apito(d):
    t = np.arange(int(S * d)) / S; e = np.minimum(1, t / .12) * np.minimum(1, (d - t) / .35); q = 1 - .03 * np.exp(-t * 9)
    return e * (sum(np.sin(2 * np.pi * np.cumsum(f * q) / S) for f in (311, 370, 466, 554)) + r.normal(0, .5, len(t)))
x = np.zeros(int(S * 4)); soma(0, apito(.7), 1); soma(1.0, apito(1.9), 1); grava("apito", eco(x, 3, .7), .6)
# o trem indo embora: bufadas cada vez mais rapidas e mais longe
x = np.zeros(int(S * 13)); t = .2; k = 0
while t < 11.5:
    d = .34; n = r.normal(0, 1, int(S * d)); n = np.convolve(n, np.ones(9) / 9, "same") * np.exp(-np.arange(len(n)) / S * 11)
    soma(t, n, max(0, 1 - t / 12) * (1 if k % 4 == 0 else .7)); t += max(.17, .85 * .9 ** k); k += 1
grava("trem", eco(x, 2, .5), .6)

# ---- Capitulos 3 a 6. Tudo original; as musicas duram mais que os filmes (53, 55 e 67 s), quem apaga e o fim da cena
def musica(nome, dur, P, tempos, acordes, melodia, toca, baixo, v_mel=.32, v_ac=.2, entra=2):
    """acompanhamento dedilhado que da voltas nos acordes e a melodia por cima, repetida ate o fim"""
    global x
    x = np.zeros(int(S * (dur + 6))); comp = tempos * P
    n = int((dur - 6) / comp)
    for i in range(n):
        b0, *ac = acordes[i % len(acordes)]; t0 = .3 + i * comp
        soma(t0, baixo(nota(b0), comp * 1.3), .42)
        for k in range(1, tempos * 2): soma(t0 + k * P / 2 + r.uniform(0, .01), baixo(nota(ac[(k - 1) % len(ac)]), 1.2), v_ac * (1 if k % 2 else .75))
    b = entra * tempos; i = 0
    while .3 + b * P < dur - 9:
        m, d = melodia[i % len(melodia)]; i += 1
        if m: soma(.3 + b * P, toca(nota(m), d * P * .97), v_mel)
        b += d
    x = x[:int(dur * S)]; f = int(6 * S); x[-f:] *= np.linspace(1, 0, f)
    grava(nome, eco(x))
def piano(f, d=2):
    """piano macio, com o abafador"""
    t = np.arange(int(S * max(d, .4) * 1.5)) / S
    return sum(np.sin(2 * np.pi * f * m * (1 + .0004 * m * m) * t) / m ** 1.7 * np.exp(-t * (.9 + .55 * m)) for m in range(1, 8)) * np.minimum(1, t / .008) * np.minimum(1, (t[-1] - t) / .15)
musica("lago", 66, .5, 4, [(50, 62, 66, 69), (47, 62, 66, 71), (43, 59, 62, 67), (45, 61, 64, 69)],
       [(78, 2), (76, 1), (74, 1), (71, 3), (74, 1), (74, 2), (71, 1), (69, 1), (73, 3), (0, 1), (78, 1), (81, 2), (78, 1), (76, 2), (74, 2), (71, 1), (74, 1), (76, 2), (74, 4)], sopro, corda)
musica("festa", 68, .4, 3, [(48, 64, 67), (53, 65, 69), (43, 62, 65), (48, 64, 67), (45, 64, 69), (53, 65, 69), (43, 62, 67), (48, 64, 67)],
       [(76, 2), (79, 1), (77, 2), (74, 1), (74, 1), (76, 1), (77, 1), (76, 3), (72, 1), (76, 1), (81, 1), (79, 2), (77, 1), (74, 1), (71, 1), (74, 1), (72, 3)], caixinha, corda, .5, .16)
musica("adeus", 84, .78, 3, [(50, 62, 66), (45, 61, 64), (47, 62, 66), (43, 59, 62), (50, 62, 66), (43, 59, 64), (45, 61, 64), (50, 62, 66)],
       [(78, 2), (76, 1), (76, 2), (73, 1), (74, 3), (71, 2), (74, 1), (78, 1), (81, 2), (79, 2), (76, 1), (76, 1), (74, 1), (73, 1), (74, 3)], piano, piano, .55, .2)
# o monitor do coracao, sem agredir o ouvido
t = np.arange(int(S * .22)) / S; x = (np.sin(2 * np.pi * 940 * t) + .15 * np.sin(2 * np.pi * 1880 * t)) * np.minimum(1, t / .006) * np.minimum(1, (.22 - t) / .09)
grava("bip", np.pad(x, (0, int(S * .1))), .5)
# vento no branco: chiado grave que vai e volta, comeca e acaba em silencio
n = int(S * 12); q = np.fft.rfft(r.normal(0, 1, n)); fr = np.fft.rfftfreq(n, 1 / S); q *= 1 / (1 + (fr / 320) ** 2) * (fr > 60)
x = np.fft.irfft(q, n); t = np.arange(n) / S; x *= np.sin(np.pi * t / 12) ** .8 * (.65 + .35 * np.sin(2 * np.pi * t / 5.3 + 1)); grava("vento", x, .6)
