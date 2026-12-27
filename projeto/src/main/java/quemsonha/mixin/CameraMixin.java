package quemsonha.mixin;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import quemsonha.cliente.Filme;

@Mixin(Camera.class)
class CameraMixin {
	@Inject(method = "setup", at = @At("RETURN"))
	private void quemsonha$filme(BlockGetter m, Entity e, boolean fora, boolean espelho, float parte, CallbackInfo c) {
		Filme.camera((Camera) (Object) this, parte);
	}
}
