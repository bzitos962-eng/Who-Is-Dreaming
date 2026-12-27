package quemsonha;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/**
 * A praca do Capitulo 2, no fim da rua (leste, x maior), nos fundos da estacao de trem.
 * De sul para norte: praca com chafariz, o banco (ao lado do portao da estacao), a estacao (com uma passagem no meio), a plataforma e os trilhos.
 * O cenario do flashback e a mesma praca, anos antes, com o trem parado (Bairro.FILME ao sul).
 */
public class Praca {
	private static final int G = Bairro.G;
	public static final BlockPos BANCO = new BlockPos(84, G, -7), VASO = new BlockPos(86, G, -7), FONTE = new BlockPos(80, G, 3), BILHETE = new BlockPos(90, G, -19);
	static final BlockPos FERRAMENTAS = new BlockPos(86, G, -10), BALDE = new BlockPos(84, G, 3);
	static final BlockPos[] FLORES = { new BlockPos(63, G, -5), new BlockPos(98, G, -6), new BlockPos(97, G, 17), new BlockPos(74, G, 16), new BlockPos(62, G, 16) };
	private static final Block[] FLOR = { Blocks.PINK_TULIP, Blocks.ORANGE_TULIP, Blocks.BLUE_ORCHID, Blocks.ALLIUM, Blocks.LILY_OF_THE_VALLEY };
	static final Vec3 CHEGADA = v(66.5, 3.5), NONATO = v(75.5, -9), NONATO_PERTO = v(75.5, -5.6), LAMA = v(67.5, 12.5), LAVAR = v(86, 5), FRENTE = v(80.5, -3), ASSENTO = new Vec3(84.6, G + 0.52, -6.4), DO_LADO = v(83, -5.4), PLATAFORMA = v(86.5, -18.5);
	static final Vec3 SALA = new Vec3(72.5, G, Bairro.FILME - 13.5);
	static final List<Vec3> CAMINHO = List.of(v(0.5, -8), v(0.5, -2.5), v(18, 3.5), v(36, 3.5), v(53, 3.5), CHEGADA), FARO = List.of(v(78.5, -8.5), v(79.5, -13.5), v(80.5, -18.5), v(88.4, -18.6));
	/** por onde ele foge com a tabua */
	static final List<Vec3> FUGA = List.of(v(74.5, -1.5), v(88.5, 8.5), v(74.5, 9.5), v(88.5, -2.5));

	private static Vec3 v(double x, double z) {
		return new Vec3(x, G, z);
	}

	/** mundo antigo: o banco e o vaso ficavam bem na frente do portao da estacao; vao para o lado, do jeito que estiverem */
	static void mudarBanco(Bairro b, ServerLevel m) {
		for (int x = 86; x <= 92; x++)                                                        // a arvore e o poste que estavam no lugar novo
			for (int z = -8; z <= -2; z++)
				for (int y = G; y < G + 10; y++)
					if (m.getBlockState(new BlockPos(x, y, z + b.dz)).is(Blocks.OAK_LOG) || m.getBlockState(new BlockPos(x, y, z + b.dz)).is(Blocks.OAK_LEAVES))
						b.por(x, y, z, Blocks.AIR);
		b.caixa(85, G, -4, 85, G + 3, -4, Blocks.AIR);
		poste(b, 89, -4);
		b.arvore(94, -3, 5, Blocks.OAK_LOG, Blocks.OAK_LEAVES);
		for (int x = 82; x >= 80; x--) {
			BlockState s = m.getBlockState(new BlockPos(x, G, -7 + b.dz));
			if (!(s.getBlock() instanceof Aparelho))
				continue;
			b.por(x + 4, G, -7, s);
			b.por(x, G, -7, Blocks.AIR);
		}
	}

	private static void poste(Bairro b, int x, int z) {
		for (int y = 0; y < 3; y++)
			b.por(x, G + y, z, y == 0 ? Blocks.POLISHED_BLACKSTONE_WALL : Blocks.DARK_OAK_FENCE);
		b.por(x, G + 3, z, Blocks.LANTERN);
	}

	/** tira a cerca do fim da rua: secou, e a praca abriu */
	static void abrir(ServerLevel m) {
		for (int z = -3; z <= 9; z++)
			for (int y = G; y < G + 7; y++)
				for (int x = 54; x <= 56; x++) {
					BlockPos p = new BlockPos(x, y, z);
					BlockState s = m.getBlockState(p);
					if (s.is(Blocks.BARRIER) || s.is(Blocks.SPRUCE_FENCE) || s.is(Blocks.ORANGE_CONCRETE) || s.is(Blocks.WHITE_CONCRETE) || s.is(Blocks.OAK_WALL_SIGN))
						m.setBlock(p, Blocks.AIR.defaultBlockState(), 3);
				}
	}

	private static double longe(int x, int z, double a, double b) {
		return Math.hypot(x - a, z - b);
	}

	private static BlockState folha(Block b) {
		return b.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
	}

	static void construir(Bairro b, boolean antiga) {
		b.caixa(57, G, -40, 108, G + 14, 30, Blocks.AIR);
		b.caixa(57, G - 1, -40, 108, G - 1, 30, Blocks.GRASS_BLOCK);
		mata(b);
		chao(b, antiga);
		chafariz(b);
		estacao(b, antiga);
		trilhos(b);
		if (antiga)
			trem(b);
		coreto(b);
		// arvores, postes e outros bancos
		int[][] arv = { { 65, -7 }, { 72, -5 }, { 94, -3 }, { 95, -8 }, { 101, 1 }, { 65, 17 }, { 70, 18 }, { 86, 17 }, { 101, 12 }, { 62, 9 } };
		for (int i = 0; i < arv.length; i++)
			b.arvore(arv[i][0], arv[i][1], i % 3 == 0 ? 7 : 5, i % 2 == 0 ? Blocks.OAK_LOG : Blocks.CHERRY_LOG, i % 2 == 0 ? Blocks.OAK_LEAVES : Blocks.CHERRY_LEAVES);
		for (int[] p : new int[][] { { 76, -4 }, { 89, -4 }, { 71, 8 }, { 90, 0 }, { 64, 0 }, { 76, 14 }, { 85, 14 }, { 98, 7 } })
			poste(b, p[0], p[1]);
		b.por(73, G, 14, Bairro.ap(Coisas.BANCO_B, Direction.NORTH, 0));
		b.por(74, G, 14, Bairro.ap(Coisas.BANCO_A, Direction.NORTH, 2));
		b.por(87, G, 13, Bairro.ap(Coisas.BANCO_B, Direction.NORTH, 0));
		b.por(88, G, 13, Bairro.ap(Coisas.BANCO_A, Direction.NORTH, 2));
		// o banco dela, e o vaso
		b.por(BANCO, Bairro.ap(Coisas.BANCO_A, Direction.SOUTH, antiga ? 2 : 0));
		b.por(BANCO.east(), Bairro.ap(Coisas.BANCO_B, Direction.SOUTH, 0));
		b.por(VASO, Bairro.ap(antiga ? Coisas.MALA : Coisas.VASO, Direction.SOUTH, 0));
		canteiros(b, antiga);
		if (!antiga) {
			b.por(FERRAMENTAS, Bairro.ap(Coisas.FERRAMENTAS, Direction.SOUTH, 0));
			b.por(BALDE, Bairro.ap(Coisas.BALDE, Direction.SOUTH, 0));
			b.por(BILHETE, Bairro.ap(Coisas.BILHETE, Direction.SOUTH, 0));
			for (int x = 64; x <= 71; x++)                                                 // a poca de lama
				for (int z = 9; z <= 16; z++)
					if (longe(x, z, 67.3, 12.2) < 2.6) {
						b.por(x, G - 1, z, Blocks.MUD);
						b.por(x, G, z, Blocks.AIR);
					}
			for (int i = 0; i < FLORES.length; i++) {
				b.caixa(FLORES[i].getX() - 1, G, FLORES[i].getZ() - 1, FLORES[i].getX() + 1, G, FLORES[i].getZ() + 1, Blocks.AIR);
				b.por(FLORES[i], FLOR[i].defaultBlockState());
			}
		}
		cerca(b);
		if (!antiga)
			ferrovia(b);
	}

	private static boolean calcada(int x, int z) {
		return Math.abs(z - 3) <= 3 && x <= 99 || Math.abs(x - 80) <= 3 && z >= -10 && z <= 18 || longe(x, z, 80, 3) < 8.4 || z >= -10 && z <= -6 && x >= 67 && x <= 93 || longe(x, z, 93, 11) < 5.5;
	}

	/** calcada portuguesa, em ondas */
	private static void chao(Bairro b, boolean antiga) {
		for (int x = 57; x <= 103; x++)
			for (int z = -10; z <= 21; z++)
				if (calcada(x, z)) {
					boolean onda = Math.floorMod(z + (int) Math.round(1.4 * Math.sin(x * 0.7)), 4) < 2;
					b.por(x, G - 1, z, onda ? Blocks.CALCITE : !antiga && b.r.nextInt(12) == 0 ? Blocks.MOSSY_COBBLESTONE : Blocks.POLISHED_ANDESITE);
				}
	}

	private static void canteiros(Bairro b, boolean antiga) {
		Block[] f = { Blocks.DANDELION, Blocks.POPPY, Blocks.OXEYE_DAISY, Blocks.CORNFLOWER };
		for (int x = 59; x <= 102; x++)
			for (int z = -9; z <= 20; z++) {
				BlockPos p = new BlockPos(x, G, z + b.dz);
				if (!b.m.getBlockState(p).isAir() || !b.m.getBlockState(p.below()).is(Blocks.GRASS_BLOCK))
					continue;
				boolean borda = calcada(x + 1, z) || calcada(x - 1, z) || calcada(x, z + 1) || calcada(x, z - 1);
				if (borda && b.r.nextInt(antiga ? 2 : 3) == 0)
					b.por(x, G, z, f[(x / 5 + z / 5 & 3)]);
				else if (b.r.nextInt(5) == 0)
					b.por(x, G, z, Blocks.SHORT_GRASS);
			}
	}

	private static void chafariz(Bairro b) {
		for (int x = 76; x <= 84; x++)
			for (int z = -1; z <= 7; z++) {
				double d = longe(x, z, 80, 3);
				if (d < 2.6) {
					b.por(x, G - 1, z, Blocks.PRISMARINE_BRICKS);
					b.por(x, G, z, Blocks.WATER);
				} else if (d < 3.7)
					b.por(x, G, z, Blocks.SMOOTH_STONE);
			}
		b.por(80, G, 3, Blocks.CHISELED_STONE_BRICKS);
		b.por(80, G + 1, 3, Blocks.STONE_BRICK_WALL);
		b.por(80, G + 2, 3, Blocks.SMOOTH_STONE_SLAB);
	}

	private static void estacao(Bairro b, boolean antiga) {
		b.caixa(62, G - 1, -21, 98, G - 1, -17, Blocks.SMOOTH_STONE);                         // plataforma
		b.caixa(62, G - 1, -21, 98, G - 1, -21, Blocks.CUT_SANDSTONE);
		b.caixa(68, G - 1, -16, 92, G - 1, -11, Blocks.POLISHED_ANDESITE);
		for (int y = G; y < G + 5; y++)
			for (int x = 68; x <= 92; x++)
				for (int z = -16; z <= -11; z++)
					if (x == 68 || x == 92 || z == -16 || z == -11 || x == 77 || x == 83)
						b.por(x, y, z, y == G ? Blocks.STONE_BRICKS : !antiga && b.r.nextInt(7) == 0 ? Blocks.GRANITE : Blocks.BRICKS);
		for (int x : new int[] { 68, 77, 83, 92 })
			for (int z : new int[] { -16, -11 })
				b.caixa(x, G, z, x, G + 4, z, Blocks.CALCITE);
		b.caixa(78, G, -16, 82, G + 3, -11, Blocks.AIR);                                      // a passagem
		b.caixa(68, G + 5, -16, 92, G + 5, -11, Blocks.SPRUCE_PLANKS);
		b.telhado(68, 92, -16, -11, G + 5, Blocks.DEEPSLATE_TILE_STAIRS, Blocks.DEEPSLATE_TILE_SLAB, Blocks.BRICKS);
		for (int x : new int[] { 70, 74, 85, 89 })
			for (int z : new int[] { -16, -11 }) {
				b.caixa(x, G + 1, z, x + 1, G + 2, z, Blocks.GLASS_PANE);
				int dentro = z == -16 ? -15 : -12;
				b.caixa(x, G + 1, dentro, x + 1, G + 2, dentro, Blocks.WHITE_WOOL);
			}
		b.por(80, G + 3, -13, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
		b.caixa(78, G + 4, -15, 82, G + 4, -12, Blocks.SPRUCE_PLANKS);
		b.por(80, G + 4, -10, Bairro.ap(Coisas.PLACA_ESTACAO, Direction.SOUTH, 0));
		b.por(84, G + 2, -10, Bairro.ap(Coisas.RELOGIO, Direction.SOUTH, 0));
		b.caixa(64, G + 3, -21, 96, G + 3, -17, Blocks.DARK_OAK_SLAB);                        // cobertura da plataforma
		for (int x = 66; x <= 94; x += 7)
			b.caixa(x, G, -20, x, G + 2, -20, Blocks.DARK_OAK_FENCE);
	}

	private static void trilhos(Bairro b) {
		b.caixa(57, G - 2, -24, 108, G - 2, -22, Blocks.GRAVEL);
		b.caixa(57, G - 1, -24, 108, G - 1, -22, Blocks.AIR);
		for (int x = 57; x <= 108; x++)
			b.por(x, G - 1, -23, Bairro.ap(Coisas.TRILHO, Direction.SOUTH, 0));
	}

	private static final int TUNEL_OESTE = 28, TUNEL_LESTE = 114;

	/** o trilho atravessa o mapa: sai de um tunel atras das casas, passa na plataforma e some em outro, na mata */
	static void ferrovia(Bairro b) {
		for (int x = TUNEL_OESTE; x <= TUNEL_LESTE; x++) {
			for (int z = -25; z <= -21; z++)
				for (int y = G; y < G + 7; y++)
					if ((x < 58 || x > 103) && mato(b, x, y, z))
						b.por(x, y, z, Blocks.AIR);
			if (x < 57 || x > 104)                                                           // moitas dos dois lados: dali ninguem sai
				for (int z : new int[] { -26, -21 })
					for (int y = G; y < G + 3; y++)
						if (mato(b, x, y, z))
							b.por(x, y, z, folha(Blocks.OAK_LEAVES));
		}
		b.caixa(TUNEL_OESTE - 6, G - 2, -24, TUNEL_LESTE + 6, G - 2, -22, Blocks.GRAVEL);
		b.caixa(TUNEL_OESTE - 6, G - 1, -24, TUNEL_LESTE + 6, G - 1, -22, Blocks.AIR);
		for (int x : new int[] { 57, 104 })                                                  // onde a moita cortava o trilho, so uma parede invisivel
			for (int z = -24; z <= -22; z++)
				b.caixa(x, z == -23 ? G : G - 1, z, x, G + 7, z, Blocks.BARRIER);
		tunel(b, TUNEL_OESTE, -1);
		tunel(b, TUNEL_LESTE, 1);
		for (int x = TUNEL_OESTE - 6; x <= TUNEL_LESTE + 6; x++)
			b.por(x, G - 1, -23, Bairro.ap(Coisas.TRILHO, Direction.SOUTH, 0));
	}

	private static boolean mato(Bairro b, int x, int y, int z) {
		BlockState s = b.m.getBlockState(new BlockPos(x, y, z + b.dz));
		return s.isAir() || s.canBeReplaced() || s.getBlock() instanceof LeavesBlock || s.is(BlockTags.LOGS) || s.is(BlockTags.FLOWERS);
	}

	/** um morro de grama com a boca de pedra virada para a praca */
	private static void tunel(Bairro b, int boca, int lado) {
		for (int i = 1; i <= 13; i++)
			for (int z = -32; z <= (lado < 0 ? -21 : -14); z++) {                              // do lado das casas o morro para na moita
				int x = boca + i * lado;
				double alto = 7.4 - Math.pow((z + 23) / 3.6, 2) - Math.pow(Math.max(0, i - 7) / 2.6, 2);
				for (int y = 0; y < alto; y++)
					if (mato(b, x, G + y, z))
						b.por(x, G + y, z, y + 1 >= alto ? Blocks.GRASS_BLOCK : Blocks.DIRT);
			}
		if (lado < 0)
			for (int x = boca - 2; x <= boca; x++)
				for (int y = 0; y < 7; y++)
					if (mato(b, x, G + y, -20))
						b.por(x, G + y, -20, folha((x + y) % 5 == 0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.OAK_LEAVES));
		for (int i = 0; i <= 7; i++)
			for (int z = -25; z <= -21; z++)
				for (int y = -1; y <= 4; y++) {
					int x = boca + i * lado;
					boolean oco = z > -25 && z < -21 && y < 4 && !(y == 3 && z != -23);
					if (!oco && !mato(b, x, G + y, z) && y >= 0 && !b.m.getBlockState(new BlockPos(x, G + y, z)).is(BlockTags.DIRT))
						continue;                                                                      // nao mexe nas casas
					b.por(x, G + y, z, !oco ? b.r.nextInt(3) == 0 ? Blocks.MOSSY_STONE_BRICKS : Blocks.STONE_BRICKS : i == 7 ? Blocks.BLACK_CONCRETE : Blocks.AIR);
				}
	}

	/** so no flashback: dois vagoes e a maquina, parados na plataforma */
	private static void trem(Bairro b) {
		for (int x0 : new int[] { 61, 73 })
			for (int x = x0; x <= x0 + 10; x++)
				for (int z = -24; z <= -22; z++) {
					int k = x - x0;
					if (z != -23 && k % 4 == 1)
						b.por(x, G - 1, z, Blocks.POLISHED_BLACKSTONE);
					b.por(x, G, z, Blocks.RED_TERRACOTTA);
					b.por(x, G + 1, z, z == -23 ? Blocks.AIR : k % 3 == 0 || k == 10 ? Blocks.STRIPPED_MANGROVE_WOOD : Blocks.YELLOW_STAINED_GLASS);
					b.por(x, G + 2, z, Blocks.STRIPPED_MANGROVE_WOOD);
					b.por(x, G + 3, z, Blocks.DARK_OAK_SLAB);
					if (k == 0 || k == 10)
						b.por(x, G + 1, z, Blocks.STRIPPED_MANGROVE_WOOD);
				}
		b.por(72, G, -23, Blocks.POLISHED_BLACKSTONE);
		b.por(84, G, -23, Blocks.POLISHED_BLACKSTONE);
		b.caixa(85, G, -24, 87, G + 3, -22, Blocks.BLACK_TERRACOTTA);                         // cabine
		b.caixa(86, G + 2, -24, 86, G + 2, -22, Blocks.YELLOW_STAINED_GLASS);
		b.caixa(88, G, -24, 94, G + 1, -22, Blocks.BLACK_CONCRETE);
		b.caixa(88, G + 2, -23, 94, G + 2, -23, Blocks.BLACK_CONCRETE);
		b.caixa(90, G, -24, 90, G + 1, -22, Blocks.GOLD_BLOCK);
		b.caixa(93, G + 3, -23, 93, G + 4, -23, Blocks.POLISHED_BLACKSTONE_WALL);
		for (int x : new int[] { 86, 89, 91, 93 })
			for (int z : new int[] { -24, -22 })
				b.por(x, G - 1, z, Blocks.POLISHED_BLACKSTONE);
	}

	private static void coreto(Bairro b) {
		for (int x = 88; x <= 98; x++)
			for (int z = 6; z <= 16; z++) {
				double d = longe(x, z, 93, 11);
				if (d < 3.6)
					b.por(x, G, z, Blocks.STONE_BRICK_SLAB);
				if (d < 4.4)
					b.por(x, G + 4, z, Blocks.WAXED_OXIDIZED_CUT_COPPER);
				if (d < 3)
					b.por(x, G + 5, z, Blocks.WAXED_OXIDIZED_CUT_COPPER);
				if (d < 1.5)
					b.por(x, G + 6, z, Blocks.WAXED_OXIDIZED_CUT_COPPER_SLAB);
			}
		for (int[] p : new int[][] { { -3, -1 }, { -3, 1 }, { 3, -1 }, { 3, 1 }, { -1, -3 }, { 1, -3 }, { -1, 3 }, { 1, 3 } })
			b.caixa(93 + p[0], G, 11 + p[1], 93 + p[0], G + 3, 11 + p[1], Blocks.BIRCH_FENCE);
		b.por(93, G + 3, 11, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
	}

	/** sebe em volta e parede invisivel por cima: ninguem sai */
	private static void cerca(Bairro b) {
		for (int x = 57; x <= 104; x++)
			for (int z = -27; z <= 22; z++) {
				boolean oeste = x == 57 && (z < -4 || z > 10);
				if (!oeste && x != 104 && z != -27 && z != 22)
					continue;
				for (int y = 0; y < 8; y++)
					b.por(x, G + y, z, y < 3 ? folha((x + z) % 5 == 0 ? Blocks.FLOWERING_AZALEA_LEAVES : Blocks.OAK_LEAVES) : Blocks.BARRIER.defaultBlockState());
				for (int y = 1; y <= 1; y++)
					if (z >= -24 && z <= -22)
						b.por(x, G - y, z, folha(Blocks.OAK_LEAVES));
			}
	}

	/** a mata em volta da praca, para nao se ver o fim do mundo */
	private static void mata(Bairro b) {
		for (int x = 58; x <= 124; x += 5)
			for (int z = -56; z <= 46; z += 5) {
				int a = x + b.r.nextInt(4) - 2, c = z + b.r.nextInt(4) - 2;
				if (a < 108 && c > -31 && c < 26)
					continue;
				b.arvore(Math.max(a, 60), c, 5 + b.r.nextInt(3), b.r.nextInt(4) == 0 ? Blocks.BIRCH_LOG : Blocks.OAK_LOG, b.r.nextInt(4) == 0 ? Blocks.BIRCH_LEAVES : Blocks.OAK_LEAVES);
			}
		for (int x = 58; x <= 126; x++)
			for (int z = -58; z <= 48; z++)
				if (x > 123 || z < -55 || z > 45 || (x > 118 || z < -50 || z > 40) && b.r.nextInt(4) == 0)
					for (int y = 0; y < 5; y++)
						b.por(x, G + y, z, folha(Blocks.OAK_LEAVES));
	}
}
