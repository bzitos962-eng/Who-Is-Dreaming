package quemsonha.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import quemsonha.cliente.Fundo;

/** opcoes, carregando e as outras telas fora do mundo: a rua da historia no fundo */
@Mixin(Screen.class)
class FundoMixin {
	@Inject(method = "renderPanorama", at = @At("HEAD"), cancellable = true)
	private void quemsonha$rua(GuiGraphics g, float parte, CallbackInfo c) {
		Fundo.rua(g, 0, 0);
		c.cancel();
	}
}
