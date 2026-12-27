package quemsonha.cliente;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import quemsonha.QuemSonha;

/** O mundo que some (Capitulo 4): nevoa branca que chega perto, ceu que apaga e cores que vao embora. Tambem guarda qual efeito de tela esta ligado. */
public class Nevoa {
	private static final float LONGE = 300;
	private static float atual = LONGE, antes = LONGE;
	private static int quer, cor;
	private static String efeito = "";

	static void zerar() {
		atual = antes = LONGE;
		quer = cor = 0;
	}

	static void pedir(int distancia) {
		quer = distancia;
	}

	static void colorir(int n) {
		cor = n;
	}

	public static float longe(float parte) {
		return Mth.lerp(parte, antes, atual);
	}

	/** 0 = mundo normal, 1 = tudo branco ate o ceu */
	public static float forca(float parte) {
		return Filme.passando() ? 0 : Mth.clamp(1 - (longe(parte) - 65) / 120, 0, 1);
	}

	/** troca o efeito de tela ("" = nenhum) */
	static void efeito(String qual) {
		Minecraft mc = Minecraft.getInstance();
		if (qual.isEmpty())
			mc.gameRenderer.shutdownEffect();
		else
			mc.gameRenderer.loadEffect(QuemSonha.id("shaders/post/" + qual + ".json"));
		efeito = qual;
	}

	static void tique(Minecraft mc) {
		antes = atual;
		float alvo = quer == 0 ? LONGE : quer;
		atual = Tela.escura() ? alvo : atual + (alvo - atual) * 0.04F;
		if (Filme.passando() || mc.level == null)
			return;
		String certo = cor == 0 ? "" : "cinza" + cor;
		if (!efeito.equals(certo) || !certo.isEmpty() && mc.gameRenderer.currentEffect() == null)       // o jogo desliga o efeito quando a camera troca
			efeito(certo);
	}
}
