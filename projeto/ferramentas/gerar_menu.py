"""Menu: o fundo (a partir da foto da parte 14 do teste) e os botoes com a cara do mod. Uso: python ferramentas/gerar_menu.py [foto.png]"""
import json, pathlib, sys
from PIL import Image, ImageDraw, ImageEnhance

A = pathlib.Path(__file__).resolve().parent.parent / "src/main/resources/assets"
if len(sys.argv) > 1:
    f = ImageEnhance.Color(Image.open(sys.argv[1]).convert("RGB").resize((1920, 1080), Image.LANCZOS)).enhance(1.12)
    quente = Image.new("RGB", f.size, (255, 196, 120))
    f = Image.blend(f, Image.composite(quente, f, Image.new("L", f.size, 255)), 0.10)
    p = A / "quemsonha/textures/gui"; p.mkdir(parents=True, exist_ok=True)
    f.save(p / "fundo.png", optimize=True)
    (p / "fundo.png.mcmeta").write_text(json.dumps({"texture": {"blur": True, "clamp": True}}))

D = A / "minecraft/textures/gui/sprites/widget"; D.mkdir(parents=True, exist_ok=True)
AMBAR, CREME = (240, 184, 96), (255, 240, 208)

def peca(nome, w, h, fundo, borda, barra=None, corte=(3, 3, 3, 3)):
    i = Image.new("RGBA", (w, h)); d = ImageDraw.Draw(i)
    d.rectangle((0, 0, w - 1, h - 1), fundo, borda)
    for c in ((0, 0), (w - 1, 0), (0, h - 1), (w - 1, h - 1)):
        i.putpixel(c, (0, 0, 0, 0))
    if barra:
        d.rectangle((1, 1, 2, h - 2), barra)
    i.save(D / f"{nome}.png")
    (D / f"{nome}.png.mcmeta").write_text(json.dumps({"gui": {"scaling": {"type": "nine_slice", "width": w, "height": h, "border": dict(zip(("left", "top", "right", "bottom"), corte))}}}))

peca("button", 200, 20, (30, 21, 14, 215), AMBAR + (120,), AMBAR + (255,), (4, 3, 3, 3))
peca("button_highlighted", 200, 20, (112, 72, 30, 240), AMBAR + (255,), CREME + (255,), (4, 3, 3, 3))
peca("button_disabled", 200, 20, (24, 20, 18, 150), (120, 108, 96, 90), None, (4, 3, 3, 3))
peca("slider", 200, 20, (30, 21, 14, 215), AMBAR + (120,))
peca("slider_highlighted", 200, 20, (52, 36, 20, 230), AMBAR + (255,))
peca("slider_handle", 8, 20, (168, 118, 54, 255), AMBAR + (255,), None, (2, 2, 2, 2))
peca("slider_handle_highlighted", 8, 20, (240, 184, 96, 255), CREME + (255,), None, (2, 2, 2, 2))
