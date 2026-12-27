package quemsonha;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** O parque do ultimo passeio, do outro lado da rua (sul), quase em frente a casa. O portao fica entre a casa laranja e a padaria. */
class Parque {
	private static final int G = Bairro.G;
	/** o banco velho, de tres lugares, virado para o caminho */
	static final BlockPos BANCO = new BlockPos(-8, G, 88);
	static final Vec3 ASSENTO = new Vec3(-7.6, G + 0.52, 88.4), VELHO = new Vec3(-9.35, G - 0.08, 88.35), DO_LADO = v(-8.6, 86.9), FRENTE = v(-7.5, 84.5);
	private static final double[][] CAMINHO = { { 9.5, 6 }, { 9.5, 31 }, { 23.5, 42 }, { 25.5, 56 }, { 8.5, 66 }, { -5.5, 74 }, { -7.5, 86 } };
	static final List<Vec3> PASSEIO = List.of(v(0.5, -8), v(0.5, -2.5), v(9.5, 6), v(9.5, 31), v(23.5, 42), v(25.5, 56), v(8.5, 66), v(-5.5, 74), v(-7.5, 84));

	private static Vec3 v(double x, double z) {
		return new Vec3(x, G, z);
	}

	static double caminho(double x, double z) {
		double menor = 99;
		for (int i = 1; i < CAMINHO.length; i++) {
			double ax = CAMINHO[i - 1][0], az = CAMINHO[i - 1][1], dx = CAMINHO[i][0] - ax, dz = CAMINHO[i][1] - az;
			double k = Math.clamp(((x - ax) * dx + (z - az) * dz) / (dx * dx + dz * dz), 0, 1);
			menor = Math.min(menor, Math.hypot(x - ax - dx * k, z - az - dz * k));
		}
		return menor;
	}

	private static boolean passagem(int x) {
		return x >= 7 && x <= 12;
	}

	static void abrir(ServerLevel m) {
		for (int x = 7; x <= 12; x++)
			for (int z = 9; z <= 24; z++)
				for (int y = G; y < G + 8; y++) {
					BlockPos p = new BlockPos(x, y, z);
					if (!m.getBlockState(p).isAir() && !(y > G + 3 && z == 10))
						m.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
				}
	}

	static void construir(Bairro b) {
		for (int x = 6; x <= 13; x++)                                                          // a arvore da calcada ficava bem no portao
			for (int z = 5; z <= 11; z++)
				for (int y = G; y < G + 10; y++) {
					BlockState s = b.m.getBlockState(new BlockPos(x, y, z));
					if (s.is(Blocks.OAK_LOG) || s.is(Blocks.OAK_LEAVES))
						b.por(x, y, z, Blocks.AIR);
				}
		b.caixa(-38, G, 25, 58, G + 15, 102, Blocks.AIR);
		b.caixa(-38, G - 1, 25, 58, G - 1, 102, Blocks.GRASS_BLOCK);
		b.caixa(7, G, 11, 12, G + 6, 22, Blocks.AIR);
		// o portao, fechado ate o ultimo capitulo
		for (int x : new int[] { 6, 13 }) {
			b.caixa(x, G, 10, x, G + 3, 10, Blocks.STONE_BRICKS);
			b.por(x, G + 4, 10, Blocks.LANTERN);
		}
		b.caixa(7, G, 10, 12, G + 1, 10, Blocks.DARK_OAK_FENCE);
		b.placa(9, G + 1, 9, Direction.NORTH, "parque");
		for (int x = -38; x <= 58; x++)
			for (int z = 7; z <= 102; z++) {
				if (z < 25 && !passagem(x))
					continue;
				double d = caminho(x + 0.5, z + 0.5), lagoa = Math.hypot((x + 14) / 10.0, (z - 50) / 8.0);
				if (d < 1.9 && z > 10)
					b.por(x, G - 1, z, b.r.nextInt(4) == 0 ? Blocks.COARSE_DIRT : b.r.nextInt(3) == 0 ? Blocks.GRAVEL : Blocks.PACKED_MUD);
				else if (z < 25)
					continue;
				else if (lagoa < 1) {
					b.caixa(x, G - 2, z, x, G - 1, z, Blocks.WATER);
					if (b.r.nextInt(9) == 0)
						b.por(x, G, z, Blocks.LILY_PAD);
				} else if (lagoa < 1.13)
					b.por(x, G - 1, z, Blocks.SAND);
				else if (z > 58 && x > 12 && x < 46 && d > 2.4 && b.r.nextInt(3) > 0)                       // o campo de flores
					b.por(x, G, z, new Block[] { Blocks.POPPY, Blocks.DANDELION, Blocks.CORNFLOWER, Blocks.OXEYE_DAISY, Blocks.ORANGE_TULIP }[Math.floorMod((x + z / 2) / 4, 5)]);
				else if (b.r.nextInt(7) == 0)
					b.por(x, G, z, b.r.nextInt(4) > 0 ? Blocks.SHORT_GRASS : Blocks.OXEYE_DAISY);
			}
		b.por(-6, G, 51, Bairro.ap(Coisas.BARQUINHO, Direction.EAST, 1));                       // um barquinho de papel na lagoa
		int[][] arv = { { 3, 30 }, { 17, 30 }, { -6, 34 }, { 33, 33 }, { 45, 30 }, { 18, 50 }, { 48, 45 }, { 4, 56 }, { 50, 62 }, { -26, 34 }, { -30, 48 }, { -28, 64 }, { -18, 72 }, { 4, 78 }, { 16, 92 }, { 30, 90 }, { 44, 84 }, { -24, 88 }, { 40, 72 } };
		for (int i = 0; i < arv.length; i++)
			b.arvore(arv[i][0], arv[i][1], i % 3 == 0 ? 7 : 5, i % 2 == 0 ? Blocks.OAK_LOG : Blocks.CHERRY_LOG, i % 2 == 0 ? Blocks.OAK_LEAVES : Blocks.CHERRY_LEAVES);
		b.arvore(-9, 94, 9, Blocks.DARK_OAK_LOG, Blocks.OAK_LEAVES);                              // a arvore grande atras do banco
		balanco(b);
		for (int[] p : new int[][] { { 6, 27 }, { 20, 36 }, { 29, 50 }, { 15, 66 }, { -2, 76 }, { -12, 86 } }) {
			b.por(p[0], G, p[1], Blocks.POLISHED_BLACKSTONE_WALL);
			b.caixa(p[0], G + 1, p[1], p[0], G + 2, p[1], Blocks.DARK_OAK_FENCE);
			b.por(p[0], G + 3, p[1], Blocks.LANTERN);
		}
		b.por(BANCO, Bairro.ap(Coisas.BANCO_A, Direction.NORTH, 2));
		b.por(BANCO.west(), Bairro.ap(Coisas.BANCO_M, Direction.NORTH, 0));
		b.por(BANCO.west(2), Bairro.ap(Coisas.BANCO_B, Direction.NORTH, 0));
		for (int x = -58; x <= 78; x += 5)                                                      // a mata em volta
			for (int z = 27; z <= 124; z += 5) {
				int a = x + b.r.nextInt(4) - 2, c = z + b.r.nextInt(4) - 2;
				if (a > -41 && a < 61 && c < 105)
					continue;
				b.arvore(a, Math.max(c, 28), 5 + b.r.nextInt(3), b.r.nextInt(4) == 0 ? Blocks.BIRCH_LOG : Blocks.OAK_LOG, b.r.nextInt(4) == 0 ? Blocks.BIRCH_LEAVES : Blocks.OAK_LEAVES);
			}
		for (int x = -38; x <= 58; x++)
			for (int z = 25; z <= 102; z++)
				if (x == -38 || x == 58 || z == 102 || z == 25 && !passagem(x))
					for (int y = 0; y < 8; y++)
						b.por(x, G + y, z, y < 3 ? (((x + z) % 5 == 0) ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.OAK_LEAVES).defaultBlockState().setValue(LeavesBlock.PERSISTENT, true) : Blocks.BARRIER.defaultBlockState());
		for (int z = 11; z <= 24; z++)                                                          // os lados da passagem: ninguem sai pelos quintais
			for (int x : new int[] { 6, 13 })
				for (int y = 0; y < 7; y++)
					if (b.m.getBlockState(new BlockPos(x, G + y, z)).isAir())
						b.por(x, G + y, z, y < 2 ? Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true) : Blocks.BARRIER.defaultBlockState());
	}

	private static void balanco(Bairro b) {
		for (int x : new int[] { 32, 38 })
			b.caixa(x, G, 45, x, G + 3, 45, Blocks.STRIPPED_SPRUCE_LOG);
		b.caixa(32, G + 4, 45, 38, G + 4, 45, Blocks.SPRUCE_SLAB);
		for (int x : new int[] { 34, 36 }) {
			b.caixa(x, G + 1, 45, x, G + 3, 45, Blocks.CHAIN);
			b.por(x, G, 45, Blocks.SPRUCE_SLAB.defaultBlockState().setValue(net.minecraft.world.level.block.SlabBlock.TYPE, net.minecraft.world.level.block.state.properties.SlabType.TOP));
		}
		b.caixa(31, G - 1, 43, 39, G - 1, 47, Blocks.SAND);
		b.por(34, G + 4, 44, Blocks.AIR);
		b.por(41, G, 49, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, false));
	}
}
