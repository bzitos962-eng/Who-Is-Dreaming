package quemsonha.cliente;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.GenericMessageScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

/** O fim de tudo: tela preta, silencio, quatro frases (uma de cada vez) e, bem baixinho, um latido. Ai o cachorro aparece, com o obrigado e quem fez. Depois, o menu. */
class Final {
	/** quando cada frase aparece e some */
	private static final int[][] FRASES = { { 90, 230 }, { 260, 460 }, { 490, 680 }, { 710, 930 } };
	private static final int LATIDO = 1060, OBRIGADO = 1095, SOME = 1440, FIM = 1480;
	private static int t = -1;

	static void comecar() {
		t = 0;
	}

	static void zerar() {
		t = -1;
	}

	static void tique(Minecraft mc) {
		if (t < 0)
			return;
		t++;
		mc.getMusicManager().stopPlaying();
		if (t == LATIDO)
			mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.WOLF_AMBIENT, 1.1F, 0.07F));
		if (t == FIM)
			mc.execute(() -> {
				mc.level.disconnect();
				mc.disconnect(new GenericMessageScreen(Component.empty()));
				mc.setScreen(new TitleScreen());
			});
	}

	static void desenhar(GuiGraphics g, Font f, int w, int h, float parte) {
		if (t < 0)
			return;
		for (int i = 0; i < FRASES.length; i++) {
			float a = t + parte, q = Mth.clamp(Math.min((a - FRASES[i][0]) / 30, (FRASES[i][1] - a) / 30), 0, 1);
			if (q <= 0)
				continue;
			boolean grande = i % 2 == 0;
			var l = f.split(Tela.letra(I18n.get("tela.quemsonha.final" + (i + 1)), grande ? "titulo" : "fala"), Math.min(grande ? 380 : 300, w - 40));
			float alto = grande ? 32 : 16, y = h / 2F - l.size() * alto / 2;
			for (var linha : l) {
				Tela.texto(g, f, linha, w / 2F, y, grande ? 0xF3E3BF : 0xD8CFBE, q);
				y += alto;
			}
		}
		float a = t + parte - OBRIGADO, fim = Mth.clamp((SOME - t - parte) / 35, 0, 1);
		if (a <= 0 || fim <= 0)
			return;
		// o cachorro sai do escuro primeiro; depois as letras, uma linha de cada vez
		float s = h * 0.3F * quemsonha.Cachorro.TAMANHO[Tela.cao], pe = h * 0.7F, preto = 1 - Math.min(Mth.clamp(a / 45, 0, 1), fim);
		g.flush();
		Fundo.sentado(g, Tela.cao, w / 2F, pe, s, w / 2, (int) (pe - s * 0.65F), 0, Tela.cao);
		Fundo.coracoes(g, w / 2F, pe - s * 1.1F, Mth.clamp((a - 110) / 45, 0, 1) == 0 ? 1 : (a - 110) / 45);
		g.fill(0, 0, w, h, (int) (255 * preto) << 24);
		linha(g, f, "final_obrigado", "titulo", w, h * 0.17F, 0xF3E3BF, Math.min((a - 30) / 35, fim));
		linha(g, f, "menu.historia", "fala", w, h * 0.17F + 36, 0xB9AE98, Math.min((a - 60) / 35, fim));
		linha(g, f, "final_feito", "carta", w, h * 0.78F, 0xF0B860, Math.min((a - 95) / 35, fim));
	}

	private static void linha(GuiGraphics g, Font f, String chave, String letra, int w, float y, int cor, float forca) {
		Tela.texto(g, f, Tela.letra(I18n.get("tela.quemsonha." + chave), letra).getVisualOrderText(), w / 2F, y, cor, forca);
	}
}
