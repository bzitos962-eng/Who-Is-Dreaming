package quemsonha.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import quemsonha.cliente.Filme;

@Mixin(GameRenderer.class)
class GameRendererMixin {
	@Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
	private void quemsonha$semMao(Camera a, float b, Matrix4f m, CallbackInfo c) {
		if (Filme.passando())
			c.cancel();
	}

	@Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
	private void quemsonha$lente(Camera a, float b, boolean x, CallbackInfoReturnable<Double> c) {
		if (Filme.passando())
			c.setReturnValue(Filme.olho() ? 72.0 : 52.0);
	}
}
