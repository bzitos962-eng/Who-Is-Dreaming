"""Capa, logo e icone do mod, a partir das fotos da parte 48. Uso: python ferramentas/gerar_capa.py <pasta Publicacao>"""
import pathlib, sys
from PIL import Image, ImageDraw, ImageFilter, ImageFont
R = pathlib.Path(__file__).resolve().parent.parent; P = pathlib.Path(sys.argv[1]); A = R / "src/main/resources/assets/quemsonha"
F = A / "font/titulo.ttf"; foto = lambda n: Image.open(R / f"run_fotos/48/fotos/{n}.png").convert("RGB")

def letreiro(im, linhas, y):
    for t, tam, cor in linhas:
        f = ImageFont.truetype(str(F), tam); s = Image.new("RGBA", im.size); d = ImageDraw.Draw(s); x = (im.width - d.textlength(t, font=f)) / 2
        d.text((x, y + tam * .05), t, font=f, fill=(20, 12, 8, 255)); s = s.filter(ImageFilter.GaussianBlur(tam / 14))
        d = ImageDraw.Draw(s); d.text((x, y + tam * .04), t, font=f, fill=(40, 26, 16, 255)); d.text((x, y), t, font=f, fill=cor)
        im.paste(s, (0, 0), s); y += tam * 1.15
    return im

b = foto("c090"); letreiro(b, [("Who Is Dreaming?", 190, (243, 227, 191))], 70); b.save(P / "prints/00-banner.png", optimize=True)
q = foto("c090").crop((70, 0, 1150, 1080)); icone = q.crop((50, 690, 410, 1050)).resize((128, 128), Image.LANCZOS); icone.save(A / "icon.png", optimize=True)
letreiro(q, [("Who Is", 172, (243, 227, 191)), ("Dreaming?", 172, (243, 227, 191))], 40); q.resize((512, 512), Image.LANCZOS).save(P / "logo/logo.png", optimize=True)
