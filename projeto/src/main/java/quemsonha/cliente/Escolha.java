package quemsonha.cliente;

import java.io.IOException;

import com.mojang.logging.LogUtils;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Depois do botao da historia: continuar de onde parou, ou comecar um jogo novo (que apaga o progresso, por isso pergunta antes). */
class Escolha extends Screen {
	private final Screen antes;
	/** perguntando se quer mesmo recomecar */
	boolean certeza;

	Escolha(Screen antes) {
		super(Component.translatable("tela.quemsonha.menu.historia"));
		this.antes = antes;
	}

	@Override
	protected void init() {
		int x = width / 2 - 100, y = height / 2 - 26, i = 0;
		if (certeza) {
			addRenderableWidget(new Botao("nao", 0, x, y + 36, 200, b -> onClose()));
			addRenderableWidget(new Botao("sim", 1, x, y + 62, 200, b -> recomecar()));
			return;
		}
		if (Entrada.tem(minecraft))
			addRenderableWidget(new Botao("continuar", i, x, y + 26 * i++, 200, b -> Entrada.abrir(minecraft)));
		addRenderableWidget(new Botao("novo", i, x, y + 26 * i++, 200, b -> {
			if (Entrada.tem(minecraft))
				perguntar(true);
			else
				Entrada.abrir(minecraft);
		}));
		addRenderableWidget(new Botao("voltar", i, x, y + 26 * i, 200, b -> onClose()));
	}

	private void perguntar(boolean sim) {
		certeza = sim;
		rebuildWidgets();
	}

	private void recomecar() {
		try (var a = minecraft.getLevelSource().createAccess(Entrada.PASTA)) {
			a.deleteLevel();
		} catch (IOException e) {                                                          // nao deu para apagar: avisa e nao comeca
			LogUtils.getLogger().error("Nao foi possivel recomecar a historia", e);
			SystemToast.onWorldDeleteFailure(minecraft, Entrada.PASTA);
			minecraft.setScreen(new Escolha(antes));
			return;
		}
		Entrada.abrir(minecraft);
	}

	@Override
	public void renderBackground(GuiGraphics g, int mx, int my, float parte) {
		Fundo.desenhar(g, mx, my);
		if (certeza)
			g.fill(width / 2 - 116, height / 2 - 48, width / 2 + 116, height / 2 + 64, 0xB8100C08);
	}

	@Override
	public void render(GuiGraphics g, int mx, int my, float parte) {
		super.render(g, mx, my, parte);
		Inicio.titulo(g, width, height);
		if (!certeza)
			return;
		float y = height / 2F - 38;
		var q = Tela.letra(Component.translatable("tela.quemsonha.menu.certeza").getString(), "fala");
		g.drawString(font, q, width / 2 - font.width(q) / 2, (int) y, 0xFFF0B860);
		y += 18;
		for (var l : font.split(Tela.letra(Component.translatable("tela.quemsonha.menu.certeza2").getString(), "fala"), Math.min(216, width - 40))) {
			g.drawString(font, l, width / 2 - font.width(l) / 2, (int) y, 0xFFFFFFFF);
			y += 13;
		}
	}

	@Override
	public boolean mouseClicked(double x, double y, int botao) {
		return super.mouseClicked(x, y, botao) || Fundo.carinho(x, y);
	}

	@Override
	public void onClose() {
		if (certeza)
			perguntar(false);
		else
			minecraft.setScreen(antes);
	}
}
