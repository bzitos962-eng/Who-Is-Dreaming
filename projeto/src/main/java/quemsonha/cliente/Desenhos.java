package quemsonha.cliente;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.WolfModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.WolfRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import quemsonha.Bola;
import quemsonha.Coisas;
import quemsonha.Pessoa;
import quemsonha.QuemSonha;

/** Como o cachorro e as pessoas aparecem. */
class Desenhos {
	private static void item(ItemStack i, PoseStack p, MultiBufferSource b, int luz) {
		Minecraft mc = Minecraft.getInstance();
		mc.getItemRenderer().renderStatic(i, ItemDisplayContext.FIXED, luz, OverlayTexture.NO_OVERLAY, p, b, mc.level, 0);
	}

	/** a bolinha: apoiada no chao e rolando para o lado em que anda */
	static class DaBola extends EntityRenderer<Bola> {
		private static final float TAM = 0.8F, RAIO = 0.15F;

		DaBola(EntityRendererProvider.Context c) {
			super(c);
			shadowRadius = 0.15F;
		}

		@Override
		public void render(Bola e, float giro, float parte, PoseStack p, MultiBufferSource b, int luz) {
			p.pushPose();
			p.translate(0, RAIO, 0);
			p.mulPose(Axis.XP.rotation((float) (Mth.lerp(parte, e.zOld, e.getZ()) / RAIO)));
			p.mulPose(Axis.ZP.rotation((float) (-Mth.lerp(parte, e.xOld, e.getX()) / RAIO)));
			p.scale(TAM, TAM, TAM);
			p.translate(0, 0.5F - 2.5F / 16, 0);                                      // o meio da bola fica 2,5 pontos acima do pe do modelo
			Minecraft.getInstance().getItemRenderer().renderStatic(e.getItem(), ItemDisplayContext.NONE, luz, OverlayTexture.NO_OVERLAY, p, b, e.level(), 0);
			p.popPose();
			super.render(e, giro, parte, p, b, luz);
		}

		@Override
		public ResourceLocation getTextureLocation(Bola e) {
			return net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS;
		}
	}

	/** o vira-lata caramelo, com a bolinha na boca quando ele traz */
	static class DoCachorro extends WolfRenderer {
		DoCachorro(EntityRendererProvider.Context c) {
			super(c);
			addLayer(new RenderLayer<>(this) {
				@Override
				public void render(PoseStack p, MultiBufferSource b, int luz, Wolf w, float a, float q, float parte, float t, float giro, float inclina) {
					if (w.getMainHandItem().isEmpty())
						return;
					p.pushPose();
					WolfModel<Wolf> m = getParentModel();
					m.head.translateAndRotate(p);
					p.translate(1 / 16F, 3.2F / 16, -6.5F / 16);
					p.mulPose(Axis.XP.rotationDegrees(180));
					p.scale(0.62F, 0.62F, 0.62F);
					p.translate(0, 5.5F / 16, 0);
					item(w.getMainHandItem(), p, b, luz);
					p.popPose();
				}
			});
		}

		@Override
		public ResourceLocation getTextureLocation(Wolf w) {
			return w instanceof quemsonha.Cachorro c ? pelo(c.pelo(), c.sujo()) : pelo(0, 0);
		}

		static ResourceLocation pelo(int qual, int sujo) {
			return QuemSonha.id("textures/entity/cachorro_" + quemsonha.Cachorro.PELOS[qual] + (sujo > 0 ? "_sujo_" + sujo : "") + ".png");
		}

		@Override
		protected void scale(Wolf w, PoseStack p, float parte) {
			float t = w instanceof quemsonha.Cachorro c ? quemsonha.Cachorro.TAMANHO[c.pelo()] : 1;
			p.scale(t, t, t);
		}
	}

	static class DaPessoa extends HumanoidMobRenderer<Pessoa, DaPessoa.Corpo> {
		DaPessoa(EntityRendererProvider.Context c) {
			super(c, new Corpo(c.bakeLayer(ModelLayers.PLAYER)), 0.45F);
			addLayer(new RenderLayer<>(this) {
				@Override
				public void render(PoseStack p, MultiBufferSource b, int luz, Pessoa e, float a, float q, float parte, float t, float giro, float inclina) {
					if (e.pose() != Pessoa.COM_BEBE)
						return;
					p.pushPose();
					getParentModel().body.translateAndRotate(p);
					p.translate(0.02F, 0.36F, -0.34F);
					p.mulPose(Axis.XP.rotationDegrees(180));
					p.mulPose(Axis.ZP.rotationDegrees(14));
					p.scale(0.85F, 0.85F, 0.85F);
					item(new ItemStack(Coisas.BEBE), p, b, luz);
					p.popPose();
				}
			});
		}

		@Override
		public ResourceLocation getTextureLocation(Pessoa e) {
			return QuemSonha.id("textures/entity/" + e.quem() + ".png");
		}

		@Override
		protected void scale(Pessoa e, PoseStack p, float parte) {
			float s = e.quem().equals("filho") ? 0.62F : e.quem().equals("neta") ? 0.6F : e.quem().equals("lurdes") ? 0.88F : e.quem().startsWith("ela") ? 0.9F : 0.9375F;
			p.scale(s, s, s);
		}

		@Override
		protected void setupRotations(Pessoa e, PoseStack p, float t, float giro, float parte, float tam) {
			super.setupRotations(e, p, t, giro, parte, tam);
			float k = Corpo.suave(e, Pessoa.NADANDO, parte);
			if (k > 0) {                                                                    // deitado na agua, de barriga para baixo
				p.mulPose(Axis.XP.rotationDegrees(-86 * k));
				p.translate(0, -0.6F * k, 0.1F * k);
			}
		}

		static class Corpo extends PlayerModel<Pessoa> {
			Corpo(ModelPart r) {
				super(r, false);
			}

			@Override
			public void setupAnim(Pessoa e, float passo, float forca, float t, float giro, float inclina) {
				float parte = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false), k;
				crouching = false;
				// todas as pessoas usam este mesmo corpo: o que uma pose tira do lugar tem de voltar antes de desenhar a proxima
				head.z = body.z = head.zRot = 0;
				super.setupAnim(e, passo, forca, t, giro, inclina);
				if ((k = suave(e, Pessoa.COM_BEBE, parte)) > 0) {                         // um braco embaixo, outro por cima, balancando de leve
					float b = Mth.sin(t * 0.07F) * 0.04F;
					braco(rightArm, k, -1.02F + b, -0.52F, 0.05F);
					braco(leftArm, k, -1.2F + b, 0.62F, -0.05F);
					head.xRot = Mth.lerp(k, head.xRot, 0.42F);
					head.zRot = 0.08F * k;
				}
				if ((k = suave(e, Pessoa.MAOS, parte)) > 0) {
					braco(rightArm, k, -0.72F, -0.55F, 0);
					braco(leftArm, k, -0.72F, 0.55F, 0);
				}
				if ((k = suave(e, Pessoa.ACENA, parte)) > 0)                              // olha o que tem na mao
					braco(rightArm, k, e.quem().equals("ele_jovem") ? -0.85F : -1.35F, -0.25F, 0);
				if ((k = suave(e, Pessoa.NADANDO, parte)) > 0) {
					float n = t * 0.42F;
					braco(rightArm, k, -2.5F + Mth.sin(n * 0.6F) * 0.5F, -0.25F, 0);
					braco(leftArm, k, -2.5F - Mth.sin(n * 0.6F) * 0.5F, 0.25F, 0);
					rightLeg.xRot = Mth.lerp(k, rightLeg.xRot, Mth.sin(n * 1.5F) * 0.35F);
					leftLeg.xRot = Mth.lerp(k, leftLeg.xRot, -Mth.sin(n * 1.5F) * 0.35F);
					head.xRot = Mth.lerp(k, head.xRot, -0.95F);
				}
				if ((k = suave(e, Pessoa.SEGURA, parte)) > 0) {                             // os dois bracos segurando o menino
					float b = Mth.sin(t * 0.09F) * 0.05F;
					braco(rightArm, k, -1.12F + b, -0.12F, 0);
					braco(leftArm, k, -1.12F + b, 0.12F, 0);
				}
				if ((k = suave(e, Pessoa.CARINHO, parte)) > 0) {                             // sentada, com a mao estendida
					pernas(k);
					braco(rightArm, k, -0.98F + Mth.sin(t * 0.16F) * 0.07F, -0.2F, 0);
					braco(leftArm, k, -0.62F, 0.12F, 0);
				}
				if ((k = suave(e, Pessoa.SENTADA, parte)) > 0) {
					pernas(k);
					boolean leva = !e.getMainHandItem().isEmpty();
					braco(rightArm, k, leva ? -1.05F : -0.62F, leva ? -0.35F : -0.12F, 0);
					braco(leftArm, k, -0.62F, 0.12F, 0);
				}
				if ((k = suave(e, Pessoa.ABAIXADA, parte)) > 0) {
					body.xRot = 0.75F * k;
					body.z = -4 * k;
					body.y = 3.4F * k;
					head.y = 4.6F * k;
					head.z = -4 * k;
					head.xRot = Mth.lerp(k, head.xRot, 0.9F);
					rightArm.y = leftArm.y = 2 + 4.4F * k;
					rightArm.z = leftArm.z = -3.4F * k;
					braco(rightArm, k, -0.95F, 0, 0);
					braco(leftArm, k, -0.35F, 0, 0);
					rightLeg.z = leftLeg.z = 4 * k;
				}
				hat.copyFrom(head);
				jacket.copyFrom(body);
				rightSleeve.copyFrom(rightArm);
				leftSleeve.copyFrom(leftArm);
				rightPants.copyFrom(rightLeg);
				leftPants.copyFrom(leftLeg);
			}

			private void pernas(float k) {
				rightLeg.xRot = Mth.lerp(k, rightLeg.xRot, -1.42F);
				leftLeg.xRot = Mth.lerp(k, leftLeg.xRot, -1.42F);
				rightLeg.yRot = 0.07F * k;
				leftLeg.yRot = -0.07F * k;
			}

			private static float suave(Pessoa e, int pose, float parte) {
				float k = e.jeito(pose, parte);
				return k * k * (3 - 2 * k);
			}

			private static void braco(ModelPart b, float k, float x, float y, float z) {
				b.xRot = Mth.lerp(k, b.xRot, x);
				b.yRot = Mth.lerp(k, b.yRot, y);
				b.zRot = Mth.lerp(k, b.zRot, z);
			}
		}
	}
}
