package quemsonha.cliente;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.world.level.block.Blocks;

/** Uma lagrima: uma gotinha lisa que escorre devagar pelo rosto e deixa um rastro molhado. */
class Lagrima extends TextureSheetParticle {
	private final boolean gota;

	private Lagrima(ClientLevel m, double x, double y, double z, boolean gota) {
		super(m, x, y, z);
		this.gota = gota;
		setSprite(Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getParticleIcon(Blocks.SNOW_BLOCK.defaultBlockState()));
		setColor(0.72F, 0.88F, 1);
		alpha = gota ? 0.95F : 0.4F;
		quadSize = gota ? 0.015F : 0.009F;
		lifetime = gota ? 30 : 16;
		hasPhysics = false;
		gravity = 0;
		friction = 1;
		yd = gota ? -0.0068 : 0;
	}

	static void cair(ClientLevel m, double x, double y, double z) {
		Minecraft.getInstance().particleEngine.add(new Lagrima(m, x, y, z, true));
	}

	@Override
	public void tick() {
		super.tick();
		if (gota) {
			yd = -0.0035 - 0.0065 * Math.min(1, age / 16.0);                                        // comeca devagar e vai soltando
			if (age % 2 == 0)
				Minecraft.getInstance().particleEngine.add(new Lagrima(level, x, y, z, false));
		} else
			alpha = 0.4F * (1 - (float) age / lifetime);
	}

	@Override
	public ParticleRenderType getRenderType() {
		return ParticleRenderType.TERRAIN_SHEET;
	}
}
