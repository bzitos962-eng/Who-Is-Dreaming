"""junta fotos numa folha: python folha.py saida.jpg colunas foto1 foto2 ..."""
import sys, pathlib
from PIL import Image, ImageDraw
s, n, *f = sys.argv[1:]; f = [p for p in f if pathlib.Path(p).exists() or print("falta", p)]; n = int(n); w = 1500 // n; h = w * 9 // 16
o = Image.new("RGB", (w * n, h * -(-len(f) // n)))
for i, p in enumerate(f):
    im = Image.open(p).convert("RGB").resize((w, h), Image.LANCZOS); ImageDraw.Draw(im).text((5, h - 14), pathlib.Path(p).stem, fill="yellow"); o.paste(im, (i % n * w, i // n * h))
o.save(s, quality=88)
