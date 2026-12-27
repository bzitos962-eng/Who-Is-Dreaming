package quemsonha.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import quemsonha.cliente.Tela;

/** sem coracoes, fome, experiencia nem barra de itens: so o mundo e a historia */
@Mixin(Gui.class)
class GuiMixin {
	@Inject(method = { "renderHotbarAndDecorations", "renderExperienceLevel" }, at = @At("HEAD"), cancellable = true)
	private void quemsonha$limpa(GuiGraphics g, DeltaTracker d, CallbackInfo c) {
		if (Tela.limpa())
			c.cancel();
	}

	/** "aperte shift para descer": aqui quem manda descer e a historia */
	@Inject(method = "setOverlayMessage", at = @At("HEAD"), cancellable = true)
	private void quemsonha$semAviso(net.minecraft.network.chat.Component t, boolean cor, CallbackInfo c) {
		if (Tela.limpa())
			c.cancel();
	}

	@Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
	private void quemsonha$mira(GuiGraphics g, DeltaTracker d, CallbackInfo c) {
		if (Tela.escura())
			c.cancel();
	}
}
