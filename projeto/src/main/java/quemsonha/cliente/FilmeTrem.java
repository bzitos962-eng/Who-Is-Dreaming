package quemsonha.cliente;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import quemsonha.Coisas;
import quemsonha.Pessoa;
import quemsonha.Praca;

/** O flashback do Capitulo 2: ela esperava o trem no banco da praca; ele passava com flores roubadas do canteiro. Ela deixou o trem ir. */
class FilmeTrem implements Cena {
	static final int FIM = 1010;
	private static final int B = 180, C = 385, D = 510, E = 640, F = 750, H = 920;
	private static float dela, dele;

	@Override
	public int fim() {
		return FIM;
	}

	@Override
	public net.minecraft.sounds.SoundEvent musica() {
		return Coisas.VALSA;
	}

	@Override
	public boolean pronto(ClientLevel m) {
		return m.getBlockState(BlockPos.containing(Filme.v(84.5, 0, -6.5))).is(Coisas.BANCO_A) && m.getBlockState(BlockPos.containing(Filme.v(93, 0, -23))).is(Blocks.BLACK_CONCRETE);
	}

	@Override
	public void comecou(ClientLevel m) {
		Filme.ela = Filme.pessoa(m, "ela_jovem", Pessoa.SENTADA);
		Filme.ele = Filme.pessoa(m, "ele_jovem", Pessoa.PARADA);
		dela = dele = 0;
		Filme.ele.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Coisas.FLORES));
		Filme.ele.pose(Pessoa.ACENA);
	}

	private static Vec3 v(double x, double y, double z) {
		return Filme.v(x, y, z);
	}

	static Vec3[] entre(double a, double t0, double t1, Vec3 p0, Vec3 p1, Vec3 o0, Vec3 o1) {
		double k = Filme.suave(a, t0, t1);
		return new Vec3[] { p0.lerp(p1, k), o0.lerp(o1, k) };
	}

	@Override
	public Vec3[] quadro(double a) {
		if (a < B)                                                                       // a praca, a estacao e o trem ao fundo
			return entre(a, 0, B, v(82.2, 1.9, 0.6), v(85.4, 1.5, -2.2), v(80.8, 2.0, -11), v(84.3, 1.15, -7));
		if (a < C)                                                                       // ele para na frente dela
			return entre(a, B, C, v(86.00, 1.4, -2.9), v(85.70, 1.38, -3.2), v(83.90, 1.15, -5.9), v(83.90, 1.15, -5.9));
		if (a < D)                                                                       // o rosto dela, e as flores
			return entre(a, C, D, v(85.30, 1.35, -4.2), v(85.15, 1.33, -4.5), v(84.40, 1.15, -6.4), v(84.40, 1.15, -6.4));
		if (a < E)                                                                       // os dois no banco
			return entre(a, D, E, v(85.00, 1.35, -2.6), v(85.00, 1.3, -3.1), v(85.00, 1.05, -6.5), v(85.00, 1.05, -6.5));
		if (a < F)                                                                       // o trem vai embora, atras
			return entre(a, E, F, v(87.30, 1.45, -4.5), v(87.10, 1.42, -4.7), v(85.00, 1.15, -6.5), v(85.00, 1.15, -6.5));
		if (a < H)                                                                       // de costas, olhando a praca
			return entre(a, F, H, v(85.00, 1.75, -9.0), v(85.00, 2.05, -9.75), v(85.00, 1.1, -5), v(85.00, 1.1, -5));
		return entre(a, H, FIM, v(90.1, 0.75, -17.0), v(90.3, 0.6, -17.2), v(90.5, 0.05, -18.8), v(90.6, 0.15, -19.4));   // o bilhete que ficou na plataforma
	}

	@Override
	public void cena(ClientLevel m, int t) {
		Pessoa ela = Filme.ela, ele = Filme.ele;
		switch (t) {
			case 30 -> Tela.aviso("fala:trem1");
			case 60 -> Filme.som(Coisas.APITO, 0.35F, 1);
			case 195 -> Tela.aviso("fala:trem2");
			case 295 -> Tela.aviso("fala:trem3");
			case 396 -> Tela.aviso("fala:trem4");
			case 455 -> {                                                                // as flores mudam de mao
				ele.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
				ela.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Coisas.FLORES));
				Filme.som(net.minecraft.sounds.SoundEvents.AZALEA_LEAVES_PLACE, 0.4F, 1.1F);
			}
			case 470 -> ele.pose(Pessoa.PARADA);
			case 518 -> Tela.aviso("fala:trem5");
			case 578 -> ele.pose(Pessoa.SENTADA);
			case 622 -> Filme.som(Coisas.APITO, 0.45F, 1);
			case E -> {
				partiu(m);
				Filme.som(Coisas.TREM, 0.8F, 1);
			}
			case E + 8 -> Tela.aviso("fala:trem6");
			case F -> Tela.aviso("fala:trem7");
			case F + 88 -> Tela.aviso("fala:trem8");
			case H - 5 -> Filme.trocar(m, BlockPos.containing(v(90.5, 0, -18.5)), Coisas.BILHETE.defaultBlockState());
			default -> {
			}
		}
		if (t < E && t % 3 == 0) {
			Vec3 c = v(93.5, 5, -22.5);
			m.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true, c.x, c.y, c.z, 0.01, 0.06, 0);
			if (t % 6 == 0)
				m.addParticle(ParticleTypes.CLOUD, true, c.x - m.random.nextDouble() * 30, Praca.BANCO.getY() - 0.4, c.z + 1.8, 0, 0.01, 0.03);
		}
		Filme.andar(ela, v(84.45, -0.08, -6.35), false, 0);
		// ele vem pelo lado da praca, para na frente dela, e depois senta
		if (t < D) {
			double k = Mth.clamp((t - 40) / 125.0, 0, 1);
			Filme.andar(ele, v(75 + 8.1 * k, 0, -1.8 - 2.9 * k), k > 0 && k < 1, k < 1 ? -110 : -142);
		} else {
			double k = Mth.clamp((t - D) / 50.0, 0, 1), s = Filme.suave(t, 576, 592);
			Filme.andar(ele, v(83.6 + 2.0 * k, -0.08 * s, -4.9 - 0.35 * k - 1.1 * s), k < 1, k < 1 ? -90 : 0);
		}
		// para onde cada um vira a cabeca
		dela = Mth.approach(dela, t > 120 && t < D ? 38 : t > 585 && t < 640 || t > F + 20 ? -42 : 0, 3);
		dele = Mth.approach(dele, t > 600 && t < E || t > F + 40 ? 42 : t >= E && t < F ? 58 : 0, 3);
		ela.yHeadRot = ela.getYRot() + dela;
		ele.yHeadRot = ele.getYRot() + dele;
		Filme.olhar(ele, t > 140 && t < D ? 18 : 0);
		Filme.olhar(ela, t > 140 && t < D ? -14 : 0);
	}

	/** o trem ja nao esta la */
	private static void partiu(ClientLevel m) {
		for (int x = 60; x <= 96; x++)
			for (int y = -1; y <= 5; y++)
				for (int z = -24; z <= -22; z++) {
					BlockPos p = BlockPos.containing(v(x + 0.5, y, z + 0.5));
					if (!m.getBlockState(p).isAir() && !m.getBlockState(p).is(Coisas.TRILHO))
						Filme.trocar(m, p, Blocks.AIR.defaultBlockState());
				}
	}
}
