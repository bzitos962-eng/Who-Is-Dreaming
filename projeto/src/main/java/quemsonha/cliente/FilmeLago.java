package quemsonha.cliente;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import quemsonha.Coisas;
import quemsonha.Pessoa;

/** O flashback do Capitulo 3: ele ensina o filho a nadar, do lado do trapiche. Ela olha, sentada na ponta. */
class FilmeLago implements Cena {
	private static final int B = 170, C = 400, D = 560, E = 790, F = 930, FIM = 1060;
	private Pessoa ele, ela, filho;

	@Override
	public int fim() {
		return FIM;
	}

	@Override
	public SoundEvent musica() {
		return Coisas.LAGO;
	}

	@Override
	public boolean pronto(ClientLevel m) {
		return m.getBlockState(BlockPos.containing(Filme.v(-85.5, 0, 3.5))).is(Blocks.SPRUCE_SLAB) && m.getBlockState(BlockPos.containing(Filme.v(-110, -1, 10))).is(Blocks.WATER);
	}

	@Override
	public void comecou(ClientLevel m) {
		ele = Filme.ele = Filme.pessoa(m, "ele_praia", Pessoa.SEGURA);
		ela = Filme.ela = Filme.pessoa(m, "ela", Pessoa.SENTADA);
		filho = Filme.pessoa(m, "filho", Pessoa.NADANDO);
	}

	private static Vec3 v(double x, double y, double z) {
		return Filme.v(x, y, z);
	}

	/** o menino: nos bracos dele ate D; dali em diante, sozinho */
	private static double nada(double a) {
		return a < D ? 0 : Filme.suave(a, D, F) * 5.2;
	}

	@Override
	public Vec3[] quadro(double a) {
		if (a < B)                                                                       // o lago, o trapiche, os dois na agua
			return FilmeTrem.entre(a, 0, B, v(-79.5, 3.4, 13.5), v(-82.5, 2.0, 13.6), v(-90, 0.4, 7.5), v(-89.5, 0.2, 8.6));
		if (a < C)                                                                       // rente a agua, o menino e as maos dele
			return FilmeTrem.entre(a, B, C, v(-91.6, 0.75, 11.6), v(-91.0, 0.65, 11.0), v(-88.9, 0.15, 9), v(-88.9, 0.15, 9));
		if (a < D)                                                                       // o rosto dele
			return FilmeTrem.entre(a, C, D, v(-90.4, 0.75, 9.9), v(-90.1, 0.7, 9.7), v(-87.6, 0.42, 9), v(-87.6, 0.42, 9));
		if (a < E) {                                                                     // o menino vai embora nadando
			Vec3 n = v(-89.0 - nada(a), 0.1, 9);
			return new Vec3[] { v(-92.0 - nada(a) * 0.55, 0.85, 12.2), n };
		}
		if (a < F)                                                                       // ela, na ponta do trapiche
			return FilmeTrem.entre(a, E, F, v(-94.2, 1.0, 6.6), v(-93.9, 1.0, 6.3), v(-91.4, 1.0, 4.2), v(-91.4, 1.0, 4.2));
		return FilmeTrem.entre(a, F, FIM, v(-86.4, 1.4, 9.6), v(-86.2, 1.7, 9.7), v(-94, 0.1, 9), v(-95, 0.2, 9));      // por cima do ombro dele, o menino la longe
	}

	@Override
	public void cena(ClientLevel m, int t) {
		switch (t) {
			case 25 -> Tela.aviso("fala:nadar1");
			case 100 -> Tela.aviso("fala:nadar2");
			case B + 15 -> Tela.aviso("fala:nadar3");
			case B + 120 -> Tela.aviso("fala:nadar4");
			case C + 20 -> Tela.aviso("fala:nadar5");
			case D -> {
				ele.pose(Pessoa.PARADA);
				Filme.som(SoundEvents.PLAYER_SWIM, 0.25F, 1.2F);
			}
			case D + 70 -> Tela.aviso("fala:nadar6");
			case D + 140 -> Tela.aviso("fala:nadar7");
			case E + 20 -> Tela.aviso("fala:nadar8");
			case F + 10 -> Tela.aviso("fala:nadar9");
			default -> {
			}
		}
		double boia = Math.sin(t * 0.09) * 0.03;
		Filme.andar(ele, v(-87.3 - (t < D ? 0 : 0.5 * Filme.suave(t, D, E)), -1.05 + boia * 0.4, 9), false, 90);
		Filme.olhar(ele, t < D ? 26 : 6);
		Filme.andar(filho, v(-88.35 - nada(t), -0.22 + boia, 9), true, 90);
		filho.xRotO = filho.getXRot();
		Filme.andar(ela, v(-91.55, 0.02, 4.15), false, 0);
		ela.yHeadRot = ela.getYRot() + (t < E ? 38 : 20);
		if (t % (t < D ? 9 : 5) == 0 && t > 20) {                                            // os pezinhos batendo
			Vec3 p = v(-87.75 - nada(t), 0.05, 9);
			for (int i = 0; i < 5; i++)
				m.addParticle(ParticleTypes.SPLASH, true, p.x + m.random.nextGaussian() * 0.15, p.y, p.z + m.random.nextGaussian() * 0.15, 0, 0.12, 0);
		}
		if (t % 26 == 0 && t < FIM - 40)
			Filme.som(SoundEvents.PLAYER_SWIM, Mth.clamp(0.12F + m.random.nextFloat() * 0.05F, 0, 1), 1.3F);
	}
}
