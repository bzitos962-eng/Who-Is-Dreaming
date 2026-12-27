package quemsonha.cliente;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import com.mojang.logging.LogUtils;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import quemsonha.Cachorro;
import quemsonha.Historia;

/** A primeira tela quando o jogo abre: a pessoa escolhe o cachorro dela. O escolhido passeia no menu e e o da historia. */
class Canil extends Screen {
	private static final Path ARQUIVO = FabricLoader.getInstance().getConfigDir().resolve("quemsonha_cachorro.txt");
	private static int meu = -1;
	/** ja escolheu desde que o jogo abriu? */
	static boolean escolheu;
	private int escolhido = meu();

	Canil() {
		super(Component.translatable("tela.quemsonha.menu.canil"));
	}

	/** o ultimo cachorro escolhido; o caramelo, se ninguem escolheu ainda */
	static int meu() {
		if (meu < 0)
			try {
				meu = Files.exists(ARQUIVO) ? Math.max(0, Arrays.asList(Cachorro.PELOS).indexOf(Files.readString(ARQUIVO).trim())) : 0;
			} catch (IOException e) {
				meu = 0;
			}
		return meu;
	}

	private static void guardar(int n) {
		meu = Historia.peloNovo = n;
		Historia.escolheuPelo = escolheu = true;
		try {
			Files.writeString(ARQUIVO, Cachorro.PELOS[n]);
		} catch (IOException e) {                                                          // so o menu esquece; o jogo ja sabe
			LogUtils.getLogger().warn("Nao guardei o cachorro escolhido", e);
		}
	}

	@Override
	protected void init() {
		int n = Cachorro.PELOS.length, w = Math.min(92, (width - 16) / n), h = Math.min(120, height / 2), x = (width - w * n) / 2, y = height / 2 - h / 2 + 4;
		for (int i = 0; i < n; i++)
			addRenderableWidget(new Cao(i, x + i * w + 2, y, w - 4, h));
		int bw = Math.min(150, width / 2 - 12), by = Math.min(height - 26, y + h + 12);
		addRenderableWidget(new Botao("comecar", 0, width / 2 - bw / 2, by, bw, b -> {
			guardar(escolhido);
			minecraft.setScreen(new Inicio());
		}));
	}

	@Override
	public void renderBackground(GuiGraphics g, int mx, int my, float parte) {
		Fundo.desenhar(g, mx, my, false);
	}

	@Override
	public void render(GuiGraphics g, int mx, int my, float parte) {
		super.render(g, mx, my, parte);
		Inicio.letreiro(g, title.getString(), width, Math.max(6, height / 2F - Math.min(120, height / 2) / 2F - 38), 0.9F);
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return false;
	}

	/** um cachorro sentado, que olha para o mouse; clicar escolhe e faz carinho */
	private class Cao extends Button {
		private final int qual;
		private float afeto;
		private long vez = Util.getMillis();

		Cao(int qual, int x, int y, int w, int h) {
			super(x, y, w, h, Component.translatable("tela.quemsonha.cao." + Cachorro.PELOS[qual]), b -> {
			}, DEFAULT_NARRATION);
			this.qual = qual;
		}

		@Override
		public void onPress() {
			escolhido = qual;
			afeto = 1;
		}

		@Override
		public void playDownSound(net.minecraft.client.sounds.SoundManager s) {
			Fundo.latido(qual);
		}

		@Override
		protected void renderWidget(GuiGraphics g, int mx, int my, float parte) {
			long agora = Util.getMillis();
			afeto = Math.max(0, afeto - (agora - vez) / 1600F);
			vez = agora;
			boolean este = escolhido == qual;
			int x = getX(), y = getY(), w = width, h = height;
			g.fill(x, y, x + w, y + h, este ? 0xB0301F10 : isHoveredOrFocused() ? 0x90201810 : 0x68100C08);
			if (este || isFocused())
				g.renderOutline(x, y, w, h, este ? 0xFFF0B860 : 0x90F3E3BF);
			float cx = x + w / 2F, cy = y + h - 26, s = Math.min(w * 0.8F, h * 0.56F) * Cachorro.TAMANHO[qual];
			g.flush();
			Fundo.sentado(g, qual, cx, cy, s, mx, my, afeto, qual);
			Component nome = Tela.letra(getMessage().getString(), "fala");
			g.drawString(font, nome, Math.round(cx - font.width(nome) / 2F), y + h - 17, este ? 0xFFF0B860 : 0xFFF3E3BF);
			Fundo.coracoes(g, cx, cy - s * 1.1F, 1 - Mth.clamp(afeto, 0, 1));
		}
	}
}
