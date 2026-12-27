package quemsonha.cliente;

import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** botao do menu da historia: entra deslizando e anda um pouquinho quando o mouse passa */
class Botao extends Button {
	private final long nasceu = Util.getMillis();
	private final int ordem;
	private float solto;

	Botao(String o, int ordem, int x, int y, int w, OnPress faz) {
		this(Component.translatable("tela.quemsonha.menu." + o), ordem, x, y, w, faz);
	}

	Botao(Component o, int ordem, int x, int y, int w, OnPress faz) {
		super(x, y, w, 20, Tela.letra(o.getString(), "fala"), faz, DEFAULT_NARRATION);
		this.ordem = ordem;
	}

	@Override
	protected void renderWidget(GuiGraphics g, int mx, int my, float parte) {
		float q = Mth.clamp((Util.getMillis() - nasceu - ordem * 70) / 350F, 0, 1), s = 1 - (1 - q) * (1 - q) * (1 - q);
		solto += ((isHoveredOrFocused() ? 4 : 0) - solto) * Math.min(1, parte * 0.5F);
		setAlpha(Math.max(0.05F, s));
		g.pose().pushPose();
		g.pose().translate((s - 1) * 40 + solto, 0, 0);
		super.renderWidget(g, mx, my, parte);
		g.pose().popPose();
	}
}
