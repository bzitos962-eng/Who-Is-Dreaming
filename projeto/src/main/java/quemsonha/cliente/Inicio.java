package quemsonha.cliente;

import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;

/** A tela inicial do mod, no lugar da do Minecraft: so a historia, as opcoes e sair. */
public class Inicio extends TitleScreen {
	/** toda vez que o jogo abre, primeiro a pessoa escolhe o cachorro; depois vem o menu, ja com ele */
	public static Screen abrir() {
		return Canil.escolheu ? new Inicio() : new Canil();
	}

	@Override
	protected void init() {
		int x = width / 2 - 100, y = height / 2 - 26;
		addRenderableWidget(new Botao("historia", 0, x, y, 200, b -> minecraft.setScreen(new Escolha(this))));
		addRenderableWidget(new Botao(Component.translatable("menu.options"), 1, x, y + 26, 200, b -> minecraft.setScreen(new OptionsScreen(this, minecraft.options))));
		addRenderableWidget(new Botao(Component.translatable("menu.quit"), 2, x, y + 52, 200, b -> minecraft.stop()));
	}

	@Override
	public void render(GuiGraphics g, int mx, int my, float parte) {
		Fundo.desenhar(g, mx, my);
		titulo(g, width, height);
		for (var b : Screens.getButtons(this))
			b.render(g, mx, my, parte);
		Tela.texto(g, font, "Minecraft 1.21.1  -  Copyright Mojang AB", width / 2F, height - 9, 0.6F, 0xE0D4BC, 0.6F);
	}

	static void titulo(GuiGraphics g, int w, int h) {
		letreiro(g, Component.translatable("tela.quemsonha.menu.historia").getString(), w, h * 0.2F - 16, 1.25F);
	}

	/** com a letra dos titulos da historia, no meio, sem passar da largura da tela */
	static void letreiro(GuiGraphics g, String t, int w, float y, float e) {
		var f = net.minecraft.client.Minecraft.getInstance().font;
		Component c = Tela.letra(t, "titulo");
		e = Math.min(e, w * 0.9F / f.width(c));
		g.pose().pushPose();
		g.pose().translate(w / 2F, y, 0);
		g.pose().scale(e, e, 1);
		g.drawString(f, c, -f.width(c) / 2, 0, 0xFFF3E3BF);
		g.pose().popPose();
	}

	@Override
	public boolean mouseClicked(double x, double y, int botao) {
		return super.mouseClicked(x, y, botao) || Fundo.carinho(x, y);
	}
}
