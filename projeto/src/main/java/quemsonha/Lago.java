package quemsonha;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** O lago do Capitulo 3, no fim da rua do lado oeste (x menor): trilha, prainha, trapiche e uma ilhota. O cenario do flashback e o mesmo lago, anos antes (Bairro.FILME ao sul). */
class Lago {
	private static final int G = Bairro.G;
	static final BlockPos BARCO = new BlockPos(-80, G, 8), BOIA = new BlockPos(-122, G, -8);
	/** tabua, remos e banquinho, espalhados pela prainha */
	static final BlockPos[] PECAS = { new BlockPos(-69, G, 16), new BlockPos(-76, G, -13), new BlockPos(-66, G, -6) };
	static final Vec3 CHEGADA = v(-73, 3.5), ZECA = v(-77.5, 6.5), FRENTE = v(-75.5, 4.5), VAGA = new Vec3(-85, G, 8.5), ILHA = v(-119.6, -8.5), VOLTA = v(-74.5, 3.5);
	static final List<Vec3> CAMINHO = List.of(v(0.5, -8), v(0.5, -2.5), v(-18, 3.5), v(-36, 3.5), v(-54, 3.5), CHEGADA);
	/** por onde a bolinha foge na agua */
	static final Vec3[] BOLA = { new Vec3(-94, G - 0.12, 12.5), new Vec3(-106, G - 0.12, -10.5), new Vec3(-113.5, G - 0.12, -3.5) };
	/** salinha debaixo da terra, de onde o jogador "assiste" ao filme */
	static final Vec3 SALA = new Vec3(-70.5, 51, Bairro.FILME + 3.5);

	private static Vec3 v(double x, double z) {
		return new Vec3(x, G, z);
	}

	private static double agua(int x, int z) {
		return Math.hypot((x + 113) / 31.0, (z - 3) / 36.0) + 0.02 * Math.sin(x * 0.6) * Math.cos(z * 0.45);
	}

	private static double ilha(int x, int z) {
		return Math.hypot(x + 124, z + 9);
	}

	static int fundo(int x, int z) {
		double d = agua(x, z), i = ilha(x, z);
		return d >= 1 || i < 6.4 ? 0 : d > 0.93 || i < 7.6 ? 1 : d > 0.82 || i < 9 ? 2 : 3;
	}

	/** tira a cerca do fim da rua */
	static void abrir(ServerLevel m) {
		for (int z = -3; z <= 9; z++)
			for (int y = G; y < G + 7; y++)
				for (int x = -56; x <= -54; x++) {
					BlockState s = m.getBlockState(new BlockPos(x, y, z));
					if (s.is(Blocks.BARRIER) || s.is(Blocks.SPRUCE_FENCE) || s.is(Blocks.ORANGE_CONCRETE) || s.is(Blocks.WHITE_CONCRETE) || s.is(Blocks.OAK_WALL_SIGN))
						m.setBlock(new BlockPos(x, y, z), Blocks.AIR.defaultBlockState(), 3);
				}
	}

	private static BlockState folha(Block b) {
		return b.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
	}

	static void construir(Bairro b, boolean antigo) {
		b.caixa(-150, G, -44, -57, G + 15, 50, Blocks.AIR);
		b.caixa(-150, G - 1, -44, -57, G - 1, 50, Blocks.GRASS_BLOCK);
		for (int x = -150; x <= -57; x++)
			for (int z = -44; z <= 50; z++) {
				int f = fundo(x, z);
				double d = agua(x, z), i = ilha(x, z);
				if (f > 0) {
					for (int y = 1; y <= f; y++)
						b.por(x, G - y, z, Blocks.WATER);
					b.por(x, G - f - 1, z, b.r.nextInt(4) == 0 ? Blocks.CLAY : Blocks.SAND);
					if (f > 1 && b.r.nextInt(26) == 0)
						b.por(x, G - f, z, Blocks.SEAGRASS);
					if (f > 1 && d > 0.7 && b.r.nextInt(22) == 0 && Math.abs(z - 6) > 7)
						b.por(x, G, z, Blocks.LILY_PAD);
				} else if (d < 1.1 || i < 6.4 && i > 5)
					b.por(x, G - 1, z, Blocks.SAND);
				else if (Math.abs(z - 3.4 - 1.2 * Math.sin(x * 0.25)) < 1.8 && x > -80)                  // a trilha
					b.por(x, G - 1, z, b.r.nextInt(3) == 0 ? Blocks.PACKED_MUD : Blocks.COARSE_DIRT);
				else if (b.r.nextInt(7) == 0)
					b.por(x, G, z, b.r.nextInt(5) > 0 ? Blocks.SHORT_GRASS : b.r.nextBoolean() ? Blocks.OXEYE_DAISY : Blocks.AZURE_BLUET);
			}
		for (int x = -149; x <= -58; x++)                                                      // taboas na beira
			for (int z = -43; z <= 49; z++)
				if (fundo(x, z) == 0 && agua(x, z) < 1.1 && (x < -84 || Math.abs(z - 4) > 9) && fundo(x + 1, z) + fundo(x - 1, z) + fundo(x, z + 1) + fundo(x, z - 1) > 0 && b.r.nextInt(3) == 0)
					b.caixa(x, G, z, x, G + 1 + b.r.nextInt(2), z, Blocks.SUGAR_CANE);
		trapiche(b);
		int[][] arv = { { -62, -11 }, { -63, 10 }, { -70, -20 }, { -71, 27 }, { -61, 20 }, { -66, -27 }, { -75, 35 }, { -79, -30 }, { -63, 32 }, { -88, 41 }, { -92, -37 }, { -126, -11 } };
		for (int i = 0; i < arv.length; i++)
			b.arvore(arv[i][0], arv[i][1], i == 11 ? 4 : i % 3 == 0 ? 7 : 5, i % 4 == 1 ? Blocks.BIRCH_LOG : Blocks.OAK_LOG, i % 4 == 1 ? Blocks.BIRCH_LEAVES : Blocks.OAK_LEAVES);
		b.por(-77, G, 13, Bairro.ap(Coisas.BANCO_A, Direction.WEST, 2));
		b.por(-77, G, 14, Bairro.ap(Coisas.BANCO_B, Direction.WEST, 0));
		if (!antigo) {
			b.por(BARCO, Bairro.ap(Coisas.BARCO, Direction.SOUTH, 0));
			b.por(BOIA, Bairro.ap(Coisas.BOIA, Direction.SOUTH, 0));
			for (int i = 0; i < 3; i++)
				b.por(PECAS[i], Bairro.ap(Coisas.PECA, Direction.from2DDataValue(i), i));
		} else {
			b.caixa(-72, 49, 2, -69, 54, 5, Blocks.STONE);
			b.caixa(-71, 51, 3, -70, 53, 4, Blocks.AIR);
		}
		for (int x = -176; x <= -57; x += 5)                                                    // a mata em volta
			for (int z = -64; z <= 72; z += 5) {
				int a = x + b.r.nextInt(4) - 2, c = z + b.r.nextInt(4) - 2;
				if (a > -153 && c > -47 && c < 53 || c > -5 && c < 11 && a > -66 || a > -60)
					continue;
				b.arvore(a, c, 5 + b.r.nextInt(3), b.r.nextInt(4) == 0 ? Blocks.BIRCH_LOG : Blocks.OAK_LOG, b.r.nextInt(4) == 0 ? Blocks.BIRCH_LEAVES : Blocks.OAK_LEAVES);
			}
		for (int x = -150; x <= -57; x++)
			for (int z = -44; z <= 50; z++) {
				if (!(x == -150 || z == -44 || z == 50 || x == -57 && (z < -3 || z > 9)))
					continue;
				for (int y = 0; y < 8; y++)
					b.por(x, G + y, z, y < 3 ? folha((x + z) % 5 == 0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.OAK_LEAVES) : Blocks.BARRIER.defaultBlockState());
			}
	}

	private static void trapiche(Bairro b) {
		b.caixa(-92, G, 2, -81, G, 4, Blocks.SPRUCE_SLAB);
		for (int x = -92; x <= -81; x += 4)
			for (int z : new int[] { 1, 5 })
				b.caixa(x, G - 4, z, x, G, z, Blocks.STRIPPED_SPRUCE_LOG);
		b.por(-92, G + 1, 1, Blocks.LANTERN);
		b.por(-92, G + 1, 5, Blocks.LANTERN);
	}
}
