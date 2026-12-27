package quemsonha.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import quemsonha.QuemSonha;

/** no mundo da historia a agua fica parada: nunca escorre, nem quando a borda do chafariz some */
@Mixin(FlowingFluid.class)
class AguaMixin {
	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void quemsonha$parada(Level m, BlockPos p, FluidState f, CallbackInfo c) {
		if (QuemSonha.aqui(m))
			c.cancel();
	}
}
