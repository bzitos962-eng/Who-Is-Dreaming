package quemsonha.mixin;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.util.Mth;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import quemsonha.cliente.Nevoa;

/** Capitulo 4: a nevoa e branca e vem ate perto. */
@Mixin(FogRenderer.class)
class NevoaMixin {
	@Shadow
	private static float fogRed;
	@Shadow
	private static float fogGreen;
	@Shadow
	private static float fogBlue;

	@Inject(method = "setupColor", at = @At("RETURN"))
	private static void quemsonha$cor(Camera c, float parte, ClientLevel m, int longe, float escuro, CallbackInfo i) {
		float f = Nevoa.forca(parte);
		if (f <= 0)
			return;
		fogRed = Mth.lerp(f, fogRed, 0.95F);
		fogGreen = Mth.lerp(f, fogGreen, 0.955F);
		fogBlue = Mth.lerp(f, fogBlue, 0.965F);
		RenderSystem.clearColor(fogRed, fogGreen, fogBlue, 0);
	}

	@Inject(method = "setupFog", at = @At("RETURN"))
	private static void quemsonha$perto(Camera c, FogRenderer.FogMode q, float longe, boolean grossa, float parte, CallbackInfo i) {
		if (Nevoa.forca(parte) <= 0)
			return;
		float d = Nevoa.longe(parte);
		RenderSystem.setShaderFogStart(Math.min(RenderSystem.getShaderFogStart(), d * 0.3F));
		RenderSystem.setShaderFogEnd(Math.min(RenderSystem.getShaderFogEnd(), d));
	}
}
