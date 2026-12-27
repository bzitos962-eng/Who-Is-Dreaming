# transforma as duas descricoes em uma pagina colorida, para colar no editor do CurseForge
import html, pathlib, re
P = pathlib.Path(__file__).resolve().parent
RAW = "https://raw.githubusercontent.com/bzitos962-eng/Who-Is-Dreaming/main/publicacao/"
AZUL, CLARO, ROSA, OURO, CINZA = "#f0b860", "#ffe3a8", "#f2a3c0", "#e8c890", "#a89c8c"


def cor(c, t):
    return f'<span style="color:{c}">{t}</span>'


def linha(t):
    t = html.escape(t, quote=False)
    t = re.sub(r"\*\*\[(.+?)\]\((.+?)\)\*\*", lambda m: f'<strong><a href="{m[2]}">{m[1]}</a></strong>', t)
    t = re.sub(r"`(.+?)`", lambda m: f"<code>{m[1]}</code>", t)
    return re.sub(r"\*\*(.+?)\*\*", lambda m: f"<strong>{cor(CLARO, m[1])}</strong>", t)


def corpo(nome, fotos):
    txt = (P / nome).read_text(encoding="utf-8").split("---", 2)[2].strip().split("\n")
    out, i, primeiro = [], 0, True
    while i < len(txt):
        l = txt[i]
        if l.startswith("# "):
            pass
        elif l.startswith("## "):
            out.append(f'<hr><h2 style="text-align:center">{cor(AZUL, "🐾 " + linha(l[3:]))}</h2>')
        elif l.startswith("### "):
            out.append(f"<h3>{cor(OURO, linha(l[4:]))}</h3>")
        elif l.startswith("!["):
            if fotos:
                src = RAW + re.search(r"\((.+?)\)", l)[1]
                out.append(f'<p style="text-align:center"><img src="{src}" width="800" alt="Who Is Dreaming?"></p>')
        elif l.startswith("> "):
            t = re.sub(r"\*\*(.+?)\*\*", r"\1", l[2:])
            out.append(f'<h3 style="text-align:center">{cor(ROSA, "💛 " + html.escape(t, quote=False))}</h3>')
        elif l.startswith("|"):
            tab = []
            while i < len(txt) and txt[i].startswith("|"):
                tab.append([c.strip() for c in txt[i].strip("|").split("|")])
                i += 1
            r = "<tr>" + "".join(f"<th>{cor(OURO, linha(c))}</th>" for c in tab[0]) + "</tr>"
            r += "".join("<tr>" + "".join(f"<td>{f'<strong>{linha(c)}</strong>' if k == 0 and '`' not in c else linha(c)}</td>" for k, c in enumerate(q)) + "</tr>" for q in tab[2:])
            out.append(f'<table border="1" cellpadding="8"><tbody>{r}</tbody></table>')
            continue
        elif re.match(r"(\d+\.|-) ", l):
            tipo = "ul" if l.startswith("-") else "ol"
            itens = []
            while i < len(txt) and re.match(r"(\d+\.|-) ", txt[i]):
                itens.append(f"<li>{linha(re.sub(r'^(\d+\.|-) ', '', txt[i]))}</li>")
                i += 1
            out.append(f"<{tipo}>{''.join(itens)}</{tipo}>")
            continue
        elif l.strip():
            if primeiro:
                out.append(f'<h3 style="text-align:center">{linha(l)}</h3>')
                primeiro = False
            else:
                out.append(f"<p>{linha(l)}</p>")
        i += 1
    return "\n".join(out)


topo = (f'<p style="text-align:center"><img src="{RAW}prints/00-banner.png" width="1000" alt="Who Is Dreaming?"></p><h1 style="text-align:center">{cor(AZUL, "WHO IS DREAMING?")}</h1>'
        f'<h2 style="text-align:center"><em>{cor(ROSA, "He sniffs out memories that are not yours. Or are they?")}</em></h2>'
        f'<h3 style="text-align:center"><strong>{cor(OURO, "A STORY MOD ABOUT A DOG AND WHAT WE FORGET")}</strong></h3>'
        f'<p style="text-align:center">{cor(CINZA, "English first · Português logo abaixo")}</p>')
meio = (f'<hr><h1 style="text-align:center">{cor(AZUL, "QUEM ESTÁ SONHANDO? (PORTUGUÊS)")}</h1>'
        f'<h2 style="text-align:center"><em>{cor(ROSA, "Ele fareja lembranças que não são suas. Ou são?")}</em></h2>'
        f'<h3 style="text-align:center"><strong>{cor(OURO, "UM MOD DE HISTÓRIA SOBRE UM CACHORRO E O QUE A GENTE ESQUECE")}</strong></h3>')
conteudo = topo + corpo("Quem Está Sonhando - descrição (inglês).md", True) + meio + corpo("Quem Está Sonhando - descrição (português).md", False)
(P / "Descrição para o CurseForge.html").write_text(
    '<!DOCTYPE html><html lang="en"><head><meta charset="utf-8"><title>Descrição para o CurseForge</title><style>body{background:#0d0d0d;color:#e6e6e6;font:16px/1.6 Lato,Arial,sans-serif;'
    'max-width:900px;margin:24px auto;padding:0 16px}img{max-width:100%;height:auto}table{border-collapse:collapse;width:100%}td,th{border:1px solid #333}code{background:#222;padding:2px 6px}hr{border-color:#1d3a4d;margin:32px 0}</style></head><body>'
    + conteudo + "</body></html>", encoding="utf-8")
print(len(conteudo), "letras,", conteudo.count("<img"), "fotos")
