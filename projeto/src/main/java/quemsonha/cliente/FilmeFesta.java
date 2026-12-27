package quemsonha.cliente;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import quemsonha.Aparelho;
import quemsonha.Coisas;
import quemsonha.Pessoa;

/** O flashback do Capitulo 4: o aniversario dele, na sala de casa. O primeiro pedaco e do filho, e o nome sai errado. */
class FilmeFesta implements Cena {
	private static final int B = 230, C = 440, D = 610, E = 740, F = 930, FIM = 1090;
	private Pessoa ele, ela, filho;

	@Override
	public int fim() {
		return FIM;
	}

	@Override
	public SoundEvent musica() {
		return Coisas.FESTA;
	}

	@Override
	public boolean pronto(ClientLevel m) {
		return m.getBlockState(BlockPos.containing(Filme.v(-8, 0, -17))).is(Coisas.BERCO);
	}

	private static Vec3 v(double x, double y, double z) {
		return Filme.v(x, y, z);
	}

	private static void poe(ClientLevel m, double x, double y, double z, Block b, Direction d, int n) {
		Filme.trocar(m, BlockPos.containing(v(x + 0.5, y, z + 0.5)), b.defaultBlockState().setValue(Aparelho.LADO, d).setValue(Aparelho.N, n));
	}

	@Override
	public void comecou(ClientLevel m) {
		ele = Filme.ele = Filme.pessoa(m, "ele_grisalho", Pessoa.MAOS);
		ela = Filme.ela = Filme.pessoa(m, "ela_grisalha", Pessoa.MAOS);
		filho = Filme.pessoa(m, "filho_adulto", Pessoa.PARADA);
		Pessoa l = Filme.pessoa(m, "lurdes", Pessoa.MAOS), a = Filme.pessoa(m, "antonio", Pessoa.PARADA);
		Filme.andar(l, v(-1.0, 0, -19.4), false, -38);
		Filme.andar(a, v(-1.75, 0, -18.2), false, -72);
		poe(m, 0, 0, -18, Coisas.MESA, Direction.SOUTH, 0);
		poe(m, 1, 0, -18, Coisas.MESA, Direction.SOUTH, 0);
		poe(m, 0, 1, -18, Coisas.BOLO, Direction.SOUTH, 0);
		int[][] b = { { -2, 0, -13 }, { 2, 1, -13 }, { -2, 1, -20 }, { 2, 2, -17 }, { -1, 2, -21 }, { 1, 2, -21 } };
		for (int i = 0; i < b.length; i++)
			if (m.getBlockState(BlockPos.containing(v(b[i][0] + 0.5, b[i][1], b[i][2] + 0.5))).isAir())
				poe(m, b[i][0], b[i][1], b[i][2], Coisas.BALAO, Direction.from2DDataValue(i % 4), i % 4);
	}

	@Override
	public Vec3[] quadro(double a) {
		if (a < B)                                                                       // a sala cheia, o bolo no meio
			return FilmeTrem.entre(a, 0, B, v(0.9, 1.75, -12.8), v(0.8, 1.6, -14.2), v(0.7, 1.05, -18.6), v(0.6, 1.2, -18.8));
		if (a < C)                                                                       // ele corta o bolo
			return FilmeTrem.entre(a, B, C, v(1.5, 1.45, -16.6), v(1.35, 1.45, -16.8), v(0.6, 1.25, -19.2), v(0.6, 1.3, -19.2));
		if (a < D)                                                                       // o filho
			return FilmeTrem.entre(a, C, D, v(0.5, 1.5, -17.6), v(0.65, 1.5, -17.65), v(2.3, 1.5, -18.35), v(2.3, 1.5, -18.35));
		if (a < E)                                                                       // o rosto dele, tentando lembrar
			return FilmeTrem.entre(a, D, E, v(1.0, 1.5, -17.5), v(0.85, 1.5, -17.9), v(0.55, 1.42, -19.3), v(0.55, 1.42, -19.3));
		if (a < F)                                                                       // todo mundo quieto
			return FilmeTrem.entre(a, E, F, v(0.6, 1.7, -14.9), v(0.6, 1.8, -13.4), v(0.6, 1.15, -18.9), v(0.6, 1.1, -18.9));
		return FilmeTrem.entre(a, F, FIM, v(0.5, 1.75, -16.5), v(0.5, 1.6, -16.9), v(0.5, 1.05, -17.6), v(0.5, 1.05, -17.6));       // a vela apagada
	}

	@Override
	public void cena(ClientLevel m, int t) {
		switch (t) {
			case 20 -> Tela.aviso("fala:festa1");
			case 105 -> Tela.aviso("fala:festa2");
			case 175 -> {
				poe(m, 0, 1, -18, Coisas.BOLO, Direction.SOUTH, 1);
				Filme.som(SoundEvents.CANDLE_EXTINGUISH, 0.8F, 1);
			}
			case B + 10 -> Tela.aviso("fala:festa3");
			case B + 60 -> {
				poe(m, 0, 1, -18, Coisas.BOLO, Direction.SOUTH, 2);
				ele.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Coisas.FATIA));
				ele.pose(Pessoa.ACENA);
				Filme.som(SoundEvents.WOOL_PLACE, 0.4F, 1.4F);
			}
			case B + 85 -> Tela.aviso("fala:festa4");
			case C + 20 -> Tela.aviso("fala:festa5");
			case C + 95 -> Tela.aviso("fala:festa6");
			case D + 45 -> Tela.aviso("fala:festa7");
			case E + 45 -> Tela.aviso("fala:festa8");
			case F + 15 -> Tela.aviso("fala:festa9");
			default -> {
			}
		}
		if (t > 175 && t < 260 && t % 4 == 0 || t > F && t % 9 == 0) {
			Vec3 p = v(0.5, 1.72, -17.5);
			m.addParticle(ParticleTypes.SMOKE, true, p.x, p.y, p.z, 0, 0.015, 0);
		}
		Filme.andar(ele, v(0.55, 0, -19.3), false, 0);
		Filme.olhar(ele, t < 180 ? 28 : t > D && t < E ? 34 : t > F ? 30 : 8);
		ele.yHeadRot = ele.getYRot() - 48 * (float) (Filme.suave(t, B + 70, B + 95) * (1 - Filme.suave(t, D, D + 25)));
		Filme.andar(ela, v(1.55 - 0.35 * Filme.suave(t, E, E + 40), 0, -19.35), false, t > D ? 50 : 14);
		Filme.olhar(ela, 10);
		Filme.andar(filho, v(2.35, 0, -18.35), false, 72);
		Filme.olhar(filho, t > C + 90 && t < D + 40 ? 6 : t > D + 40 ? 24 : 4);
		if (t > E)
			for (int i = 3; i < 5; i++)
				Filme.olhar(Filme.ELENCO.get(i), 24);
	}
}
