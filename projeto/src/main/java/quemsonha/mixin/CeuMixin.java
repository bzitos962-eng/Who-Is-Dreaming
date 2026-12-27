package quemsonha.mixin;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.LevelRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import quemsonha.cliente.Nevoa;

/** Capitulo 4: o ceu e as nuvens tambem somem. */
@Mixin(LevelRenderer.class)
class CeuMixin {
	@Inject(method = "renderSky", at = @At("HEAD"), cancellable = true)
	private void quemsonha$semCeu(Matrix4f a, Matrix4f b, float parte, Camera c, boolean nevoa, Runnable r, CallbackInfo i) {
		if (Nevoa.forca(parte) > 0.6F) {
			r.run();
			i.cancel();
		}
	}

	@Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true)
	private void quemsonha$semNuvens(PoseStack p, Matrix4f a, Matrix4f b, float parte, double x, double y, double z, CallbackInfo i) {
		if (Nevoa.forca(parte) > 0.3F)
			i.cancel();
	}
}
