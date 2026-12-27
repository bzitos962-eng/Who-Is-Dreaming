package quemsonha.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import quemsonha.Cachorro;

/** a guia do parceiro e vermelha, da mesma cor da que fica no gancho (textura "vermelho", c23b33) */
@Mixin(EntityRenderer.class)
class GuiaMixin {
	@Unique
	private static boolean quemsonha$vermelha;

	@Inject(method = "renderLeash", at = @At("HEAD"))
	private void quemsonha$antes(Entity e, float parte, PoseStack p, MultiBufferSource b, Entity dono, CallbackInfo c) {
		quemsonha$vermelha = e instanceof Cachorro;
	}

	@Redirect(method = "addVertexPair", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/vertex/VertexConsumer;setColor(FFFF)Lcom/mojang/blaze3d/vertex/VertexConsumer;"))
	private static VertexConsumer quemsonha$cor(VertexConsumer v, float r, float g, float b, float a) {
		float k = r / 0.5F;                                                         // o jogo alterna claro e escuro para parecer uma corda
		return quemsonha$vermelha ? v.setColor(0.761F * k, 0.231F * k, 0.2F * k, a) : v.setColor(r, g, b, a);
	}
}
