package quemsonha.cliente;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;

import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import quemsonha.Cachorro;
import quemsonha.QuemSonha;

/** O fundo do menu: a rua dele no fim da tarde, petalas caindo e o parceiro, que passeia, senta de um lado, olha para o mouse e vai para o outro. */
public class Fundo {
	private static final ResourceLocation RUA = QuemSonha.id("textures/gui/fundo.png"), CORACAO = ResourceLocation.withDefaultNamespace("hud/heart/full");
	private static final ResourceLocation COLEIRA = ResourceLocation.withDefaultNamespace("textures/entity/wolf/wolf_collar.png"), SOMBRA = ResourceLocation.withDefaultNamespace("textures/misc/shadow.png");
	/** o passeio, em segundos: quando, onde (parte da largura da tela) */
	private static final float[][] PASSEIO = { { 0, -0.12F }, { 2.6F, 0.15F }, { 17, 0.15F }, { 22.5F, 0.85F }, { 37, 0.85F }, { 39.6F, 1.12F }, { 42, 1.12F } };
	private static final long COMECO = Util.getMillis();
	private static ModelPart lobo;
	/** onde o cachorro do passeio esta na tela (para o carinho) e quando foi o ultimo carinho */
	private static float ondeX, ondeY, altura;
	private static long carinho = -10000;
	/** 1 = acabou de ganhar carinho, 0 = passou */
	private static float afeto;

	private static float agora() {
		return (Util.getMillis() - COMECO) / 1000F;
	}

	/** so a rua, para todas as telas fora do mundo */
	public static void rua(GuiGraphics g, float dx, float dy) {
		int w = g.guiWidth(), h = g.guiHeight();
		float e = Math.max(w / 1920F, h / 1080F) * 1.04F;
		int lw = Math.round(1920 * e), lh = Math.round(1080 * e);
		g.pose().pushPose();
		g.pose().translate((w - lw) / 2F + dx, (h - lh) / 2F + dy, 0);
		RenderSystem.enableBlend();
		g.blit(RUA, 0, 0, lw, lh, 0, 0, 1920, 1080, 1920, 1080);
		g.pose().popPose();
		g.fillGradient(0, 0, w, h / 2, 0x90100A08, 0x00100A08);
		g.fillGradient(0, h * 3 / 4, w, h, 0x00100A08, 0x80100A08);
		g.flush();
	}

	/** clicou nele? ganha carinho */
	static boolean carinho(double x, double y) {
		if (!nele(x, y))
			return false;
		carinho = Util.getMillis();
		latido(Canil.meu());
		return true;
	}

	private static boolean nele(double x, double y) {
		return altura > 0 && Math.abs(x - ondeX) < altura * 0.45F && y < ondeY + 2 && y > ondeY - altura;
	}

	static void latido(int qual) {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.WOLF_AMBIENT, 1.35F / Cachorro.TAMANHO[qual], 0.7F));
	}

	/** tres coracoes que sobem; q vai de 0 (agora) a 1 (sumiu) */
	static void coracoes(GuiGraphics g, float x, float y, float q) {
		if (q >= 1)
			return;
		RenderSystem.enableBlend();
		for (int i = 0; i < 3; i++) {
			float p = q * 1.5F - i * 0.2F;
			if (p <= 0 || p >= 1)
				continue;
			g.setColor(1, 1, 1, Math.min(1, (1 - p) * 2.5F));
			g.pose().pushPose();
			g.pose().translate(x + (i - 1) * 13 + Mth.sin(p * 7 + i * 2) * 3 - 4.5F, y - p * 24, 200);
			g.blitSprite(CORACAO, 0, 0, 9, 9);
			g.pose().popPose();
			g.flush();
		}
		g.setColor(1, 1, 1, 1);
	}

	static void desenhar(GuiGraphics g, int mx, int my) {
		desenhar(g, mx, my, true);
	}

	static void desenhar(GuiGraphics g, int mx, int my, boolean passeia) {
		int w = g.guiWidth(), h = g.guiHeight();
		float t = agora(), dx = (0.5F - (float) mx / w) * w * 0.012F, dy = (0.5F - (float) my / h) * h * 0.012F;
		rua(g, dx, dy);
		for (int i = 0; i < 16; i++) {
			float s = Mth.frac(Mth.sin(i * 12.9898F) * 43758.547F), v = 0.035F + 0.03F * s, q = Mth.frac(t * v + i / 16F);
			float x = Mth.frac(s * 7 - t * 0.012F * (1 + s)) * (w + 20) - 10 + Mth.sin(t * 1.3F + i * 2) * 6, y = q * (h + 10) - 5;
			g.pose().pushPose();
			g.pose().translate(x + dx * 2, y, 0);
			g.pose().mulPose(Axis.ZP.rotation(t * (0.6F + s) + i));
			int l = s > 0.5F ? 2 : 1;
			g.fill(-l, -1, l, 1, i % 3 == 0 ? 0xD0F9CFE0 : 0xC0EE9CBF);
			g.pose().popPose();
		}
		g.flush();
		altura = 0;
		if (passeia) {
			float q = (Util.getMillis() - carinho) / 1700F;
			afeto = q < 1 ? Math.min(1, (1 - q) * 3) : 0;
			cachorro(g, t, mx, my, dx, dy);
			afeto = 0;
			if (altura > 0)
				coracoes(g, ondeX, ondeY - altura * 1.05F, q);
		}
		if (t < 1.2F)
			g.fill(0, 0, w, h, (int) (255 * (1 - t / 1.2F)) << 24 | 0x060508);
	}

	private static void cachorro(GuiGraphics g, float t, int mx, int my, float dx, float dy) {
		int w = g.guiWidth(), h = g.guiHeight();
		float c = (t + 0.8F) % PASSEIO[PASSEIO.length - 1][0], onde = 0, chegou = 0, sai = 0;
		boolean anda = false;
		for (int i = 0; i + 1 < PASSEIO.length; i++) {
			float[] a = PASSEIO[i], b = PASSEIO[i + 1];
			if (c >= a[0] && c < b[0]) {
				anda = a[1] != b[1];
				onde = Mth.lerp((c - a[0]) / (b[0] - a[0]), a[1], b[1]);
				chegou = c - a[0];
				sai = b[0] - c;
			}
		}
		if (onde < -0.1F || onde > 1.1F)
			return;
		float s = h * 0.3F * Cachorro.TAMANHO[Canil.meu()], x = onde * w + dx * 2, y = h * 0.93F + dy * 2;
		float senta = anda ? 0 : suave(Math.min(chegou / 0.5F, sai / 0.5F)), vira = anda ? 1 - suave(Math.min(chegou, sai) / 0.35F) : 1;
		float lado = onde < 0.5F ? -22 : 22, giro = Mth.lerp(vira, -78, lado);

		ondeX = x;
		ondeY = y;
		altura = s;
		modelo(g, Canil.meu(), t, x, y, s, senta, anda ? suave(Math.min(chegou, sai) / 0.25F) : 0, onde * w / s, chegou, mx, my, vira, giro);
	}

	/** parado, sentado, olhando para o mouse: os da tela de escolher */
	static void sentado(GuiGraphics g, int qual, float x, float y, float s, int mx, int my, float carinho, float ritmo) {
		afeto = Math.min(1, carinho * 3);
		modelo(g, qual, agora() + ritmo * 1.7F, x, y, s, 1, 0, 0, (agora() + ritmo * 2.3F) % 14, mx, my, 1, -18);
		afeto = 0;
	}

	private static void modelo(GuiGraphics g, int qual, float t, float x, float y, float s, float senta, float passo, float andou, float ha, int mx, int my, float vira, float giro) {
		int w = g.guiWidth(), h = g.guiHeight();
		if (lobo == null)
			lobo = Minecraft.getInstance().getEntityModels().bakeLayer(ModelLayers.WOLF);
		RenderSystem.enableBlend();
		g.setColor(1, 1, 1, 0.55F);
		int sl = Math.round(s * Mth.lerp(vira, 1.15F, 0.85F)), sa = Math.round(s * 0.3F);
		g.blit(SOMBRA, Math.round(x) - sl / 2, Math.round(y) - sa / 2 - 1, sl, sa, 0, 0, 64, 64, 64, 64);
		g.setColor(1, 1, 1, 1);

		posar(t, senta, passo, andou, ha, mx - x, my - (y - s * 0.65F), giro, w, h);
		g.pose().pushPose();
		g.pose().translate(x, y - Math.abs(Mth.sin(t * 9)) * afeto * s * 0.03F, 150);
		g.pose().scale(s, s, -s);
		g.pose().mulPose(Axis.XP.rotationDegrees(8));
		g.pose().mulPose(Axis.YP.rotationDegrees(giro));
		g.pose().translate(1 / 16F, -1.501F, 0);
		Lighting.setupForEntityInInventory();
		lobo.render(g.pose(), g.bufferSource().getBuffer(RenderType.entityCutoutNoCull(Desenhos.DoCachorro.pelo(qual, 0))), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY);
		lobo.render(g.pose(), g.bufferSource().getBuffer(RenderType.entityCutoutNoCull(COLEIRA)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, DyeColor.RED.getTextureDiffuseColor());
		g.flush();
		Lighting.setupFor3DItems();
		g.pose().popPose();
		RenderSystem.clear(256, Minecraft.ON_OSX);                                               // so a profundidade: os botoes ficam na frente dele
	}

	/** as mesmas poses do lobo do jogo, misturadas: k = 0 de pe, 1 sentado */
	private static void posar(float t, float k, float passo, float andou, float ha, float olhaX, float olhaY, float giro, int w, int h) {
		float f = andou * 4 * 0.6662F, um = Mth.cos(f) * 0.9F * passo;
		parte("body", k, 0, 14, 2, Mth.HALF_PI, 0, 18, 0, Mth.PI / 4);
		parte("upper_body", k, -1, 14, -3, Mth.HALF_PI, -1, 16, -3, 1.2566371F);
		parte("right_hind_leg", k, -2.5F, 16, 7, um, -2.5F, 22.7F, 2, -Mth.HALF_PI);
		parte("left_hind_leg", k, 0.5F, 16, 7, -um, 0.5F, 22.7F, 2, -Mth.HALF_PI);
		parte("right_front_leg", k, -2.5F, 16, -4, -um, -2.49F, 17, -4, -0.4712389F);
		parte("left_front_leg", k, 0.5F, 16, -4, um, 0.51F, 17, -4, -0.4712389F);
		parte("tail", k, -1, 12, 8, 1.5F, -1, 21, 6, 1.75F);
		boolean feliz = Mth.sin(t * 0.7F) > -0.2F;                                             // abana, descansa um pouco, abana de novo
		lobo.getChild("tail").yRot = Mth.lerp(afeto, Mth.sin(t * 13) * (feliz ? 0.5F : 0.08F), Mth.sin(t * 26) * 0.75F);
		ModelPart cabeca = lobo.getChild("head");
		float vai = -Mth.clamp(olhaX / w * 1.6F, -0.8F, 0.8F) - giro * Mth.DEG_TO_RAD;           // os olhos seguem o mouse
		cabeca.yRot = Mth.lerp(k, 0, Mth.clamp(vai, -1.1F, 1.1F));
		cabeca.xRot = Mth.lerp(k, Mth.sin(f * 2) * 0.05F * passo, Mth.clamp(olhaY / h * 0.8F, -0.45F, 0.35F)) + Mth.sin(t * 2.2F) * 0.015F;
		cabeca.xRot -= 0.3F * afeto;                                                             // levanta o focinho no carinho
		cabeca.zRot = Mth.sin(t * 5) * 0.22F * afeto + k * 0.32F * suave(Math.min(ha - 4, 7 - ha) / 0.3F) - k * 0.32F * suave(Math.min(ha - 9, 11.5F - ha) / 0.3F);   // inclina a cabeca, curioso
	}

	private static void parte(String n, float k, float x, float y, float z, float r, float x2, float y2, float z2, float r2) {
		ModelPart p = lobo.getChild(n);
		p.setPos(Mth.lerp(k, x, x2), Mth.lerp(k, y, y2), Mth.lerp(k, z, z2));
		p.xRot = Mth.lerp(k, r, r2);
	}

	private static float suave(float q) {
		q = Mth.clamp(q, 0, 1);
		return q * q * (3 - 2 * q);
	}
}
