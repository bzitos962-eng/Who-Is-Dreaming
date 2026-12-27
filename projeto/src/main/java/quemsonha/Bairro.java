package quemsonha;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;

/**
 * O bairro inteiro, construido por codigo num mundo plano (a grama fica em y 63; anda-se em y 64).
 * A rua corre de oeste a leste (x), entre z 0 e 6. Norte = z menor. A casa de quem joga vai de x -9 a 9 e z -23 a -11.
 * O cenario do flashback e a MESMA casa, anos antes, construida 400 blocos ao sul.
 */
public class Bairro {
	static final int VERSAO = 8;
	public static final int G = 64, FILME = 400;

	// dentro de casa
	static final BlockPos CAMA = p(-6, G, -22), PLANTA = p(3, G, -12), QUADRO = p(-2, G + 2, -16), GANCHO = p(-1, G + 1, -12), ESTANTE = p(3, G + 1, -20);
	static final BlockPos ARMARIO = p(5, G, -22), PIA = p(6, G, -22), JARRA = p(7, G + 1, -22), POTE_COMIDA = p(5, G, -20), POTE_AGUA = p(5, G, -19), MESA = p(7, G, -14), BOLA = p(-1, G, -22);
	static final BlockPos[] LIVROS = { p(-7, G, -18), p(2, G, -15) }, LOUCAS = { p(6, G + 1, -14), p(7, G + 1, -14) };
	/** cada janela com cortina: o canto de baixo, e se corre em x ou em z; sao 2 por 2 */
	static final BlockPos[] CORTINAS = { p(-8, G + 1, -20), p(2, G + 1, -12), p(8, G + 1, -18) };
	static final Direction[] CORTINA_LADO = { Direction.EAST, Direction.NORTH, Direction.WEST };
	// na rua
	static final BlockPos[] ROUPAS = { p(-21, G, 3), p(-27, G, -2), p(-24, G, 8) };
	static final BlockPos VARAL = p(-15, G + 1, -8), SAPATINHO = p(32, G, -9);
	static final Vec3 ACORDA = v(-4.5, -20), CACHORRO_CAMA = v(-4.5, -17.5), POSTE = v(7.2, -1.4), LURDES = v(-18.5, -5.5), LURDES_PERTO = v(-17.5, -2.6), ANTONIO = v(20.5, 12.4), PADARIA = v(20.5, 8.6),
			GATO = new Vec3(30.5, G + 1, 10.5), GATO_PERTO = v(30.5, 8.5), VOLTA = v(33.5, -6.5);
	static final List<Vec3> FARO = List.of(v(38.5, 7.5), v(50.5, 3.5), v(44.5, -1.5), v(33, -2.5), v(32.6, -7.4));
	static final Vec3 SOTAO = new Vec3(0.5, G + 5, FILME - 16.5);

	private static BlockPos p(int x, int y, int z) {
		return new BlockPos(x, y, z);
	}

	private static Vec3 v(double x, double z) {
		return new Vec3(x, G, z);
	}

	/** varios blocos podem ser a mesma coisa (cama, cortina, varal, mesa): devolve o que vale por todos */
	public static BlockPos principal(BlockPos b) {
		if (b.getZ() > 700)                                                               // a copia do Capitulo 4
			return principal(b.offset(0, -Vazio.DY, -Vazio.DZ)).offset(0, Vazio.DY, Vazio.DZ);
		if (b.equals(Parque.BANCO.west()) || b.equals(Parque.BANCO.west(2)))
			return Parque.BANCO;
		for (int i = 0; i < 3; i++)
			for (BlockPos c : cortina(i))
				if (c.equals(b))
					return CORTINAS[i];
		if (b.equals(CAMA.south()))
			return CAMA;
		if (b.equals(MESA.west()))
			return MESA;
		if (b.equals(ESTANTE.below()) || b.equals(ESTANTE.north()) || b.equals(ESTANTE.north().below()) || b.equals(ESTANTE.south()) || b.equals(ESTANTE.south().below()))
			return ESTANTE;
		if (b.equals(Praca.BANCO.east()))
			return Praca.BANCO;
		if (b.equals(VARAL.west()) || b.equals(VARAL.east()))
			return VARAL;
		return b;
	}

	static List<BlockPos> cortina(int i) {
		BlockPos c = CORTINAS[i];
		BlockPos d = CORTINA_LADO[i].getAxis() == Direction.Axis.X ? c.south() : c.east();
		return List.of(c, d, c.above(), d.above());
	}

	// ---- construcao

	private static final int QUIETO = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
	private static final Block PAREDE = Blocks.SMOOTH_SANDSTONE, BARRA = Blocks.CUT_SANDSTONE;
	final ServerLevel m;
	final Random r = new Random(7);
	private final List<BlockPos> ligar = new ArrayList<>();
	int dz;

	private Bairro(ServerLevel m) {
		this.m = m;
	}

	static void construir(ServerLevel m) {
		Bairro b = new Bairro(m);
		b.terreno();
		b.rua();
		b.casa(false);
		b.quintal();
		b.vizinhos();
		b.mata();
		Praca.construir(b, false);
		b.dz = FILME;
		b.casa(true);
		Praca.construir(b, true);
		b.dz = 0;
		novos(b);
		b.terminar();
	}

	/** os lugares dos Capitulos 3 a 6 */
	private static void novos(Bairro b) {
		Lago.construir(b, false);
		Parque.construir(b);
		b.dz = FILME;
		Lago.construir(b, true);
		b.dz = 0;
		Hospital.construir(b);
	}

	/** mundo criado antes de uma mudanca: so ajusta o que mudou, sem mexer no que a pessoa ja fez */
	static void atualizar(ServerLevel m, int era, boolean jarraNaMao) {
		if (era < 2) {                                                                        // os potes ficavam escondidos atras da mesa
			mudar(m, p(5, G, -13), POTE_COMIDA);
			mudar(m, p(5, G, -12), POTE_AGUA);
			Bairro b = new Bairro(m);                                                             // banheiro e fogao antigos, nas duas casas
			for (int dz : new int[] { 0, FILME }) {
				b.dz = dz;
				b.banheiro();
				b.por(8, G, -22, ap(Coisas.FOGAO, Direction.SOUTH, 0));
			}
			b.dz = 0;
			b.letreiro();
		}
		if (era < 3) {                                                                        // a praca do Capitulo 2
			Bairro b = new Bairro(m);
			Praca.construir(b, false);
			b.dz = FILME;
			Praca.construir(b, true);
			b.terminar();
		}
		if (era < 5) {                                                                        // a caminha e o box maior
			m.setBlock(p(-5, G, -18), ap(Coisas.CAMINHA, Direction.EAST, 0), QUIETO);
			Bairro b = new Bairro(m);
			b.banheiro();
			b.dz = FILME;
			b.banheiro();
		}
		if (era == 3) {
			Bairro b = new Bairro(m);
			for (int dz : new int[] { 0, FILME }) {
				b.dz = dz;
				Praca.mudarBanco(b, m);
			}
			b.dz = 0;
			b.terminar();
		}
		if (era < 7) {                                                                        // a jarra ficava em cima da pia (tambem na copia do Dia 4); agora, no balcao ao lado
			for (BlockPos b : new BlockPos[] { PIA.above(), PIA.above().offset(0, Vazio.DY, Vazio.DZ) })
				if (m.getBlockState(b).is(Coisas.JARRA_PIA))
					m.setBlock(b, Blocks.AIR.defaultBlockState(), QUIETO);
			m.setBlock(JARRA, ap(Coisas.JARRA_PIA, Direction.SOUTH, jarraNaMao ? 1 : 0), QUIETO);
		}
		if (era >= 3 && era < 8) {                                                            // o trilho acabava nas moitas da praca
			Bairro b = new Bairro(m);
			Praca.ferrovia(b);
			b.terminar();
			Vazio.secar(m);
		}
		if (era < 6) {
			Bairro b = new Bairro(m);
			novos(b);
			b.placa(-54, G + 1, 3, Direction.EAST, "TRILHA DO LAGO", "alagada", "por causa", "da chuva");
			b.terminar();
		}
		if (m.getBlockState(p(54, G + 1, 3)).is(Blocks.OAK_WALL_SIGN))                         // a praca nao e nova: so fechou por causa da chuva
		{
			Bairro b = new Bairro(m);
			b.avisoPraca();
			b.terminar();
		}
	}

	private static void mudar(ServerLevel m, BlockPos de, BlockPos para) {
		BlockState s = m.getBlockState(de);
		if (s.getBlock() instanceof Aparelho) {
			m.setBlock(para, s.setValue(Aparelho.LADO, Direction.EAST), QUIETO);
			m.setBlock(de, Blocks.AIR.defaultBlockState(), QUIETO);
		}
	}

	void por(int x, int y, int z, BlockState s) {
		BlockPos q = new BlockPos(x, y, z + dz);
		m.setBlock(q, s, QUIETO);
		if (s.hasProperty(BlockStateProperties.NORTH) && s.hasProperty(BlockStateProperties.WATERLOGGED))
			ligar.add(q);
	}

	void por(int x, int y, int z, Block b) {
		por(x, y, z, b.defaultBlockState());
	}

	void por(BlockPos q, BlockState s) {
		por(q.getX(), q.getY(), q.getZ(), s);
	}

	void caixa(int x0, int y0, int z0, int x1, int y1, int z1, Block b) {
		for (int x = x0; x <= x1; x++)
			for (int y = y0; y <= y1; y++)
				for (int z = z0; z <= z1; z++)
					por(x, y, z, b);
	}

	static BlockState ap(Block b, Direction lado, int n) {
		return b.defaultBlockState().setValue(Aparelho.LADO, lado).setValue(Aparelho.N, n);
	}

	private static BlockState escada(Block b, Direction sobe) {
		return b.defaultBlockState().setValue(StairBlock.FACING, sobe);
	}

	private void porta(int x, int z, Direction d, Block b) {
		BlockState s = b.defaultBlockState().setValue(DoorBlock.FACING, d);
		por(x, G, z, s);
		por(x, G + 1, z, s.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
	}

	/** cercas e vidros se ligam uns aos outros no fim, quando tudo ja esta no lugar */
	private void terminar() {
		for (BlockPos q : ligar) {
			BlockState s = m.getBlockState(q);
			m.setBlock(q, Block.updateFromNeighbourShapes(s, m, q), QUIETO);
		}
	}

	private void terreno() {
		for (int x = -56; x <= 56; x++)
			for (int y = G; y < G + 7; y++) {
				por(x, y, -46, Blocks.BARRIER);
				por(x, y, 24, Blocks.BARRIER);
			}
		for (int z = -46; z <= 24; z++)
			for (int y = G; y < G + 7; y++) {
				por(-56, y, z, Blocks.BARRIER);
				por(56, y, z, Blocks.BARRIER);
			}
	}

	private void rua() {
		for (int x = -90; x <= 90; x++) {
			for (int z = 0; z <= 6; z++)
				por(x, G - 1, z, z == 3 && Math.floorMod(x, 6) < 3 ? Blocks.WHITE_CONCRETE : r.nextInt(9) == 0 ? Blocks.GRAY_CONCRETE_POWDER : Blocks.GRAY_CONCRETE);
			for (int z : new int[] { -3, -2, -1, 7, 8, 9 })
				por(x, G - 1, z, z == -1 || z == 7 ? Blocks.SMOOTH_STONE : (x + z & 1) == 0 ? Blocks.POLISHED_ANDESITE : Blocks.ANDESITE);
		}
		for (int x = -48; x <= 48; x += 16)                                              // postes, um lado e outro
			for (int z : new int[] { -2, 8 }) {
				int px = x + (z > 0 ? 8 : 0);
				if (Math.abs(px) > 54)
					continue;
				for (int y = 0; y < 4; y++)
					por(px, G + y, z, y == 0 ? Blocks.POLISHED_BLACKSTONE_WALL : Blocks.DARK_OAK_FENCE);
				por(px, G + 4, z, Blocks.LANTERN);
			}
		for (int x : new int[] { -52, -34, 11, 27 })                                     // arvores na calcada
			arvore(x, -2, 5, Blocks.CHERRY_LOG, Blocks.CHERRY_LEAVES);
		for (int x : new int[] { -30, 10, 52 })
			arvore(x, 8, 5, Blocks.OAK_LOG, Blocks.OAK_LEAVES);
		// as pontas: a praca fechada de um lado (choveu demais), rua fechada do outro
		for (int lado : new int[] { -1, 1 })
			for (int z = -3; z <= 9; z++) {
				if (lado > 0)
					continue;
				por(55 * lado, G, z, Blocks.SPRUCE_FENCE);
				por(55 * lado, G + 1, z, z % 2 == 0 ? Blocks.ORANGE_CONCRETE : Blocks.WHITE_CONCRETE);
			}
		avisoPraca();
		placa(-54, G + 1, 3, Direction.EAST, "TRILHA DO LAGO", "alagada", "por causa", "da chuva");
	}

	/** cerca baixa, para a praca aparecer do outro lado, e a placa dizendo por que esta fechada */
	private void avisoPraca() {
		for (int z = -3; z <= 9; z++) {
			boolean poste = z == -3 || z == 3 || z == 9;
			por(55, G, z, poste ? Blocks.WHITE_CONCRETE : Blocks.SPRUCE_FENCE);
			por(55, G + 1, z, poste ? Blocks.ORANGE_CONCRETE : Blocks.AIR);
		}
		placa(54, G + 1, 3, Direction.WEST, "PRAÇA FECHADA", "por causa", "da chuva.", "Volte amanhã!");
	}

	void placa(int x, int y, int z, Direction d, String... t) {
		por(x, y, z, Blocks.OAK_WALL_SIGN.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, d));
		if (m.getBlockEntity(new BlockPos(x, y, z + dz)) instanceof SignBlockEntity s) {
			for (int i = 0; i < t.length; i++) {
				int k = i;
				s.updateText(a -> a.setMessage(k, Component.literal(t[k])), true);
			}
			s.setWaxed(true);
		}
	}

	void arvore(int x, int z, int alto, Block tronco, Block folha) {
		BlockState f = folha.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
		int raio = alto > 6 ? 3 : 2;
		for (int a = -raio; a <= raio; a++)
			for (int b = -2; b <= raio; b++)
				for (int c = -raio; c <= raio; c++) {
					double d = Math.sqrt(a * a + b * b * 1.4 + c * c);
					if (d < raio + 0.35 && (d < raio - 0.3 || r.nextInt(3) > 0) && m.getBlockState(new BlockPos(x + a, G + alto + b, z + c + dz)).isAir())
						por(x + a, G + alto + b, z + c, f);
				}
		for (int y = 0; y <= alto; y++)
			por(x, G + y, z, tronco);
	}

	/** telhado de telha, com a cumeeira ao longo de x, e as paredes das pontas ate ele */
	void telhado(int x0, int x1, int z0, int z1, int y, Block telha, Block meia, Block parede) {
		int a = z0 - 1, b = z1 + 1;
		for (int k = 0; a + k <= b - k; k++) {
			for (int x = x0 - 1; x <= x1 + 1; x++) {
				if (a + k == b - k)
					por(x, y + k, a + k, meia);
				else {
					por(x, y + k, a + k, escada(telha, Direction.SOUTH));
					por(x, y + k, b - k, escada(telha, Direction.NORTH));
				}
			}
			for (int z = a + k + 1; z < b - k; z++) {
				por(x0, y + k, z, parede);
				por(x1, y + k, z, parede);
			}
		}
	}

	/** a casa de quem joga; antiga = a mesma casa, anos antes, para o flashback */
	private void casa(boolean antiga) {
		caixa(-9, G - 1, -23, 9, G - 1, -11, antiga ? Blocks.OAK_PLANKS : Blocks.SPRUCE_PLANKS);
		for (int x = 5; x <= 8; x++)
			for (int z = -22; z <= -12; z++)
				por(x, G - 1, z, (x + z & 1) == 0 ? Blocks.SMOOTH_QUARTZ : antiga ? Blocks.LIGHT_BLUE_TERRACOTTA : Blocks.LIGHT_GRAY_CONCRETE);
		for (int x = -8; x <= -4; x++)
			for (int z = -15; z <= -12; z++)
				por(x, G - 1, z, Blocks.SMOOTH_QUARTZ);
		for (int y = G; y < G + 4; y++) {
			Block b = y == G ? BARRA : PAREDE;
			caixa(-9, y, -23, 9, y, -23, b);
			caixa(-9, y, -11, 9, y, -11, b);
			caixa(-9, y, -22, -9, y, -12, b);
			caixa(9, y, -22, 9, y, -12, b);
			caixa(-3, y, -22, -3, y, -12, b);
			caixa(-8, y, -16, -4, y, -16, b);
			caixa(4, y, -22, 4, y, -12, b);
		}
		for (int x : new int[] { -9, 9 })
			for (int z : new int[] { -23, -11 })
				caixa(x, G, z, x, G + 3, z, Blocks.STRIPPED_SPRUCE_LOG);
		caixa(4, G, -18, 4, G + 2, -15, Blocks.AIR);
		caixa(-3, G, -19, -3, G + 1, -19, Blocks.AIR);
		caixa(-3, G, -14, -3, G + 1, -14, Blocks.AIR);
		caixa(-9, G + 4, -23, 9, G + 4, -11, Blocks.SPRUCE_PLANKS);
		telhado(-9, 9, -23, -11, G + 4, Blocks.BRICK_STAIRS, Blocks.BRICK_SLAB, PAREDE);
		// janelas
		Block vidro = Blocks.GLASS_PANE;
		caixa(-9, G + 1, -20, -9, G + 2, -19, vidro);
		caixa(2, G + 1, -11, 3, G + 2, -11, vidro);
		caixa(9, G + 1, -18, 9, G + 2, -17, vidro);
		caixa(6, G + 1, -11, 7, G + 2, -11, vidro);
		caixa(2, G + 1, -23, 2, G + 2, -23, vidro);
		caixa(6, G + 2, -23, 7, G + 2, -23, vidro);
		por(-6, G + 2, -11, vidro);
		for (int i = 0; i < 3; i++)
			for (BlockPos q : cortina(i))
				por(q, ap(Coisas.CORTINA, CORTINA_LADO[i], antiga ? 1 : 0));
		porta(0, -11, Direction.NORTH, Blocks.SPRUCE_DOOR);
		porta(0, -23, Direction.NORTH, Blocks.OAK_DOOR);
		// luzes no teto
		for (int[] l : new int[][] { { -6, -19 }, { -6, -14 }, { 0, -17 }, { 6, -17 } })
			por(l[0], G + 3, l[1], Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));

		// quarto
		por(CAMA, ap(Coisas.CAMA_CABECA, Direction.SOUTH, antiga ? 1 : 0));
		por(CAMA.south(), ap(Coisas.CAMA_PE, Direction.SOUTH, antiga ? 1 : 0));
		por(-7, G, -22, ap(Coisas.ARMARIO, Direction.SOUTH, 0));
		por(-7, G + 1, -22, Blocks.LANTERN);
		por(-4, G, -22, ap(Coisas.ARMARIO, Direction.SOUTH, 0));
		por(-4, G + 1, -22, ap(Coisas.ARMARIO, Direction.SOUTH, 0));
		for (int x = -6; x <= -5; x++)
			for (int z = -19; z <= -18; z++)
				por(x, G, z, antiga ? Blocks.LIGHT_BLUE_CARPET : Blocks.RED_CARPET);
		if (antiga)
			por(-8, G, -17, ap(Coisas.BERCO, Direction.EAST, 0));
		else {
			por(LIVROS[0], ap(Coisas.LIVRO, Direction.EAST, 0));
			por(-5, G, -18, ap(Coisas.CAMINHA, Direction.EAST, 0));
			por(-4, G, -17, ap(Coisas.CADEIRA, Direction.WEST, 0));
		}
		banheiro();
		// sala
		for (int z = -17; z <= -15; z++)
			por(-2, G, z, ap(Coisas.SOFA, Direction.EAST, antiga ? 1 : 0));
		for (int x = -1; x <= 1; x++)
			for (int z = -18; z <= -14; z++)
				por(x, G, z, antiga ? Blocks.ORANGE_CARPET : (x == 0 && z > -18 && z < -14) ? Blocks.LIGHT_GRAY_CARPET : Blocks.GRAY_CARPET);
		por(QUADRO, ap(Coisas.QUADRO, Direction.EAST, antiga ? 1 : 0));
		for (int z = -21; z <= -19; z++)
			for (int y = G; y <= G + 1; y++)
				por(3, y, z, Blocks.CHISELED_BOOKSHELF.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.WEST).setValue(BlockStateProperties.CHISELED_BOOKSHELF_SLOT_0_OCCUPIED, z != -20)
						.setValue(BlockStateProperties.CHISELED_BOOKSHELF_SLOT_1_OCCUPIED, z != -20 || y == G).setValue(BlockStateProperties.CHISELED_BOOKSHELF_SLOT_3_OCCUPIED, y == G).setValue(BlockStateProperties.CHISELED_BOOKSHELF_SLOT_4_OCCUPIED, z != -19).setValue(BlockStateProperties.CHISELED_BOOKSHELF_SLOT_5_OCCUPIED, z != -20));
		por(3, G + 2, -20, ap(Coisas.RADIO, Direction.WEST, 0));
		por(PLANTA, ap(Coisas.PLANTA, Direction.NORTH, antiga ? 1 : 0));
		if (!antiga) {
			por(LIVROS[1], ap(Coisas.LIVRO, Direction.NORTH, 1));
			por(GANCHO, ap(Coisas.GANCHO, Direction.NORTH, 1));
			por(3, G, -14, ap(Coisas.ALMOFADA, Direction.WEST, 0));
			por(BOLA, ap(Coisas.BOLINHA, Direction.SOUTH, 0));
		}
		// cozinha
		por(ARMARIO, ap(Coisas.ARMARIO, Direction.SOUTH, 0));
		por(PIA, ap(Coisas.PIA, Direction.SOUTH, 0));
		por(7, G, -22, ap(Coisas.ARMARIO, Direction.SOUTH, 0));
		por(8, G, -22, ap(Coisas.FOGAO, Direction.SOUTH, 0));
		por(8, G, -21, ap(Coisas.ARMARIO, Direction.WEST, 0));
		por(8, G + 1, -21, Blocks.POTTED_FERN);
		por(5, G + 2, -22, ap(Coisas.ARMARIO, Direction.SOUTH, 0));
		por(8, G + 2, -22, ap(Coisas.ARMARIO, Direction.SOUTH, 0));
		por(MESA, ap(Coisas.MESA, Direction.SOUTH, 0));
		por(MESA.west(), ap(Coisas.MESA, Direction.SOUTH, 0));
		por(7, G, -13, ap(Coisas.CADEIRA, Direction.NORTH, 0));
		por(7, G, -15, ap(Coisas.CADEIRA, Direction.SOUTH, 0));
		if (!antiga) {
			por(LOUCAS[0], ap(Coisas.LOUCA, Direction.SOUTH, 0));
			por(LOUCAS[1], ap(Coisas.LOUCA, Direction.WEST, 0));
			por(JARRA, ap(Coisas.JARRA_PIA, Direction.SOUTH, 0));
			por(POTE_COMIDA, ap(Coisas.POTE_COMIDA, Direction.EAST, 0));
			por(POTE_AGUA, ap(Coisas.POTE_AGUA, Direction.EAST, 0));
		}
		// frente: caminho, varanda e floreiras
		caixa(-1, G - 1, -10, 1, G - 1, -4, Blocks.STONE_BRICKS);
		for (int x = -8; x <= 8; x++)
			if (Math.abs(x) > 2)
				por(x, G, -10, x % 2 == 0 ? Blocks.AZALEA : r.nextBoolean() ? Blocks.OXEYE_DAISY : Blocks.POPPY);
		for (int x : new int[] { -2, 2 })
			por(x, G + 2, -10, Blocks.WALL_TORCH.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, Direction.SOUTH));
		for (int x = -10; x <= 10; x++)
			if (Math.abs(x) > 1)
				por(x, G, -4, Blocks.BIRCH_FENCE);
	}

	/** box no canto (entra-se pelo lado leste), privada de caixa alta, pia de coluna e espelho */
	private void banheiro() {
		// o box: 3 de comprido, 2 de fundo e 3 de altura; entra-se pela ponta, do lado da pia
		int[] n = { 0, 3, 1 };
		for (int y = 0; y < 3; y++) {
			por(-8, G + y, -15, ap(Coisas.CHUVEIRO, Direction.EAST, n[y]));
			por(-6, G + y, -15, ap(Coisas.BOX, Direction.EAST, n[y]));
			por(-8, G + y, -14, ap(Coisas.BOX, Direction.SOUTH, n[y]));
			por(-7, G + y, -14, ap(Coisas.BOX, Direction.SOUTH, n[y]));
			por(-6, G + y, -14, ap(Coisas.BOX, Direction.SOUTH, y == 2 ? 2 : n[y]));
		}
		por(-7, G, -15, ap(Coisas.CHUVEIRO, Direction.EAST, 2));
		por(-8, G, -12, ap(Coisas.PRIVADA, Direction.EAST, 0));
		por(-8, G + 1, -12, ap(Coisas.PRIVADA, Direction.EAST, 1));
		por(-5, G, -15, ap(Coisas.PIA_BANHEIRO, Direction.SOUTH, 0));
		por(-5, G + 1, -15, ap(Coisas.ESPELHO, Direction.SOUTH, 0));
	}

	private void flores(int x0, int z0, int x1, int z1, int umaEm) {
		Block[] f = { Blocks.DANDELION, Blocks.POPPY, Blocks.OXEYE_DAISY, Blocks.CORNFLOWER, Blocks.SHORT_GRASS, Blocks.SHORT_GRASS, Blocks.SHORT_GRASS };
		for (int x = x0; x <= x1; x++)
			for (int z = z0; z <= z1; z++)
				if (r.nextInt(umaEm) == 0 && m.getBlockState(new BlockPos(x, G, z)).isAir() && m.getBlockState(new BlockPos(x, G - 1, z)).is(Blocks.GRASS_BLOCK))
					por(x, G, z, f[r.nextInt(f.length)]);
	}

	private void quintal() {
		for (int z = -44; z <= -4; z++)
			for (int x : new int[] { -10, 10 })
				if (z < -23 || z > -11)
					por(x, G, z, z < -23 ? Blocks.OAK_FENCE : Blocks.BIRCH_FENCE);
				else
					por(x, G, z, Blocks.OAK_FENCE);
		for (int x = -10; x <= 10; x++)
			por(x, G, -44, Blocks.OAK_FENCE);
		caixa(-1, G - 1, -26, 1, G - 1, -24, Blocks.STONE_BRICKS);
		arvore(-6, -38, 7, Blocks.OAK_LOG, Blocks.OAK_LEAVES);
		caixa(5, G - 1, -30, 8, G - 1, -27, Blocks.COARSE_DIRT);                           // uma hortinha
		for (int x = 5; x <= 8; x++)
			for (int z = -30; z <= -27; z += 3)
				por(x, G, z, Blocks.FERN);
		por(7, G, -36, escada(Blocks.SPRUCE_STAIRS, Direction.EAST));                      // um banco velho no fundo
		por(7, G, -35, escada(Blocks.SPRUCE_STAIRS, Direction.EAST));
		flores(-9, -43, 9, -24, 14);
		flores(-9, -9, 9, -5, 8);
	}

	private void casinha(int x0, int x1, int z0, int z1, boolean paraSul, Block parede, Block telha, Block meia, Block porta) {
		int f = paraSul ? z1 : z0, fora = paraSul ? 1 : -1, px = (x0 + x1) / 2;
		caixa(x0, G - 1, z0, x1, G - 1, z1, Blocks.SPRUCE_PLANKS);
		for (int y = G; y < G + 4; y++)
			for (int x = x0; x <= x1; x++)
				for (int z = z0; z <= z1; z++)
					if (x == x0 || x == x1 || z == z0 || z == z1)
						por(x, y, z, parede);
		for (int x : new int[] { x0, x1 })
			for (int z : new int[] { z0, z1 })
				caixa(x, G, z, x, G + 3, z, Blocks.STRIPPED_OAK_LOG);
		telhado(x0, x1, z0, z1, G + 4, telha, meia, parede);
		for (int c : new int[] { x0 + 2, x1 - 3 }) {                                       // janelas com cortina branca por dentro, venezianas e floreira
			caixa(c, G + 1, f, c + 1, G + 2, f, Blocks.GLASS_PANE);
			caixa(c, G + 1, f - fora, c + 1, G + 2, f - fora, Blocks.WHITE_WOOL);
			for (int x = c - 1; x <= c + 2; x += 3)
				for (int y = G + 1; y <= G + 2; y++)
					por(x, y, f + fora, Blocks.SPRUCE_TRAPDOOR.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, paraSul ? Direction.SOUTH : Direction.NORTH).setValue(TrapDoorBlock.OPEN, true));
			for (int x = c; x <= c + 1; x++)
				por(x, G, f + fora, Blocks.FLOWERING_AZALEA);
		}
		por(px, G, f, parede);
		porta(px, f, paraSul ? Direction.NORTH : Direction.SOUTH, porta);
		caixa(px - 1, G, f - fora, px + 1, G + 2, f - fora, Blocks.WHITE_WOOL);             // fechada: nao ha nada la dentro
		por(px, G + 2, f + fora, Blocks.WALL_TORCH.defaultBlockState().setValue(HorizontalDirectionalBlock.FACING, paraSul ? Direction.SOUTH : Direction.NORTH));
		int c0 = paraSul ? z1 + 1 : 10, c1 = paraSul ? -4 : z0 - 1;
		if (c0 <= c1)
			caixa(px, G - 1, c0, px, G - 1, c1, Blocks.STONE_BRICKS);
	}

	private void vizinhos() {
		// norte, a oeste: uma casa e a da Dona Lurdes, com o varal do lado
		casinha(-52, -41, -21, -11, true, Blocks.LIGHT_BLUE_TERRACOTTA, Blocks.DEEPSLATE_TILE_STAIRS, Blocks.DEEPSLATE_TILE_SLAB, Blocks.OAK_DOOR);
		casinha(-33, -21, -21, -11, true, Blocks.PINK_TERRACOTTA, Blocks.BRICK_STAIRS, Blocks.BRICK_SLAB, Blocks.BIRCH_DOOR);
		for (int y = 0; y < 2; y++)
			for (int x : new int[] { -17, -13 })
				por(x, G + y, -8, Blocks.SPRUCE_FENCE);
		for (int i = -1; i <= 1; i++)
			por(VARAL.offset(i, 0, 0), ap(Coisas.VARAL, Direction.SOUTH, 0));
		for (int i = 0; i < 3; i++)
			por(ROUPAS[i], ap(Coisas.ROUPA, Direction.from2DDataValue(i), i));
		// norte, a leste: uma casa amarela e a casa velha da porta azul, com a arvore grande
		casinha(13, 25, -21, -11, true, Blocks.YELLOW_TERRACOTTA, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB, Blocks.DARK_OAK_DOOR);
		casinha(38, 50, -21, -11, true, Blocks.WHITE_TERRACOTTA, Blocks.STONE_BRICK_STAIRS, Blocks.STONE_BRICK_SLAB, Blocks.WARPED_DOOR);
		arvore(31, -13, 8, Blocks.DARK_OAK_LOG, Blocks.OAK_LEAVES);
		por(SAPATINHO, ap(Coisas.SAPATINHO, Direction.SOUTH, 0));
		// sul
		casinha(-50, -38, 11, 21, false, Blocks.GREEN_TERRACOTTA, Blocks.BRICK_STAIRS, Blocks.BRICK_SLAB, Blocks.OAK_DOOR);
		casinha(-26, -14, 11, 21, false, Blocks.CALCITE, Blocks.SPRUCE_STAIRS, Blocks.SPRUCE_SLAB, Blocks.ACACIA_DOOR);
		casinha(-7, 5, 11, 21, false, Blocks.ORANGE_TERRACOTTA, Blocks.BRICK_STAIRS, Blocks.BRICK_SLAB, Blocks.BIRCH_DOOR);
		casinha(37, 49, 11, 21, false, Blocks.LIGHT_GRAY_TERRACOTTA, Blocks.DEEPSLATE_TILE_STAIRS, Blocks.DEEPSLATE_TILE_SLAB, Blocks.OAK_DOOR);
		padaria();
		caixa(29, G, 10, 33, G, 10, Blocks.BRICKS);                                          // o muro do gato
		// cercas da frente e sebes entre os terrenos
		for (int x = -54; x <= 54; x++) {
			boolean vao = Math.abs(x) <= 10 || x >= -19 && x <= -16 || Math.abs(x + 47) < 2 || Math.abs(x + 27) < 2 || Math.abs(x - 19) < 2 || Math.abs(x - 44) < 2 || x >= 31 && x <= 34;
			if (!vao)
				por(x, G, -4, x < 0 ? Blocks.OAK_FENCE : x > 27 ? Blocks.COBBLESTONE_WALL : Blocks.BIRCH_FENCE);
			if (Math.abs(x) > 10)
				for (int y = 0; y < 3; y++)
					por(x, G + y, -23, Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
			for (int y = 0; y < 3; y++)
				por(x, G + y, 23, Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
		}
		for (int x : new int[] { -37, 27 })
			for (int z = -22; z <= -5; z++)
				por(x, G, z, Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
		flores(-54, -22, 54, -5, 11);
		flores(-54, 10, 54, 22, 11);
	}

	private void padaria() {
		casinha(14, 26, 11, 21, false, Blocks.WHITE_CONCRETE, Blocks.BRICK_STAIRS, Blocks.BRICK_SLAB, Blocks.OAK_DOOR);
		caixa(15, G, 11, 25, G + 3, 20, Blocks.AIR);                                          // abre a frente e refaz como loja
		caixa(14, G + 3, 11, 26, G + 3, 11, Blocks.WHITE_CONCRETE);
		for (int x : new int[] { 14, 15, 16, 24, 25, 26 })
			caixa(x, G, 11, x, G + 2, 11, x == 14 || x == 26 ? Blocks.STRIPPED_OAK_LOG : Blocks.WHITE_CONCRETE);
		caixa(14, G, 10, 26, G + 2, 10, Blocks.AIR);
		caixa(17, G, 11, 23, G, 11, Blocks.STRIPPED_OAK_WOOD);
		for (int x = 17; x <= 23; x++)
			if (x != 20 && x != 21)
				por(x, G + 1, 11, x % 3 == 0 ? Blocks.CAKE : Blocks.OAK_TRAPDOOR);
		for (int x = 13; x <= 27; x++)                                                        // toldo listrado
			for (int k = 0; k < 2; k++)
				por(x, G + 3, 10 - k, (x & 1) == 0 ? (k == 0 ? Blocks.RED_WOOL : Blocks.RED_CARPET) : k == 0 ? Blocks.WHITE_WOOL : Blocks.WHITE_CARPET);
		for (int x = 13; x <= 27; x++)
			por(x, G + 3, 9, Blocks.AIR);
		caixa(15, G + 4, 11, 25, G + 4, 21, Blocks.SPRUCE_PLANKS);
		for (int x = 15; x <= 25; x++)
			for (int y = 0; y < 3; y++)
				por(x, G + y, 15, y == 1 ? Blocks.BARREL.defaultBlockState().setValue(BlockStateProperties.FACING, Direction.NORTH) : y == 0 && x % 4 == 0 ? Blocks.SMOKER.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState());
		for (int x = 17; x <= 23; x += 3)
			por(x, G + 3, 13, Blocks.LANTERN.defaultBlockState().setValue(LanternBlock.HANGING, true));
		letreiro();
	}

	/** letreiro grande em cima do toldo (visto da rua, a parte esquerda e a do x maior) e o cartaz do pao na parede */
	private void letreiro() {
		for (int i = 0; i < 3; i++)
			por(23 - i * 3, G + 4, 9, ap(Coisas.LETREIRO, Direction.NORTH, i));
		por(16, G + 2, 10, Blocks.AIR);
		por(24, G + 2, 10, Blocks.AIR);
		por(24, G + 1, 10, ap(Coisas.CARTAZ, Direction.NORTH, 0));
	}

	/** fora do bairro so ha arvores e morros: ninguem chega la */
	private void mata() {
		for (int x = -96; x <= 96; x += 5)
			for (int z = -88; z <= 66; z += 5) {
				int a = x + r.nextInt(4) - 2, b = z + r.nextInt(4) - 2;
				if (a > -60 && a < 60 && b > -49 && b < 28 || b > -5 && b < 11)
					continue;
				int d = Math.max(Math.abs(a) - 60, Math.max(-49 - b, b - 28));
				if (d > 14 && r.nextInt(3) == 0)
					continue;
				arvore(a, b, 5 + r.nextInt(3), r.nextInt(4) == 0 ? Blocks.BIRCH_LOG : Blocks.OAK_LOG, r.nextInt(4) == 0 ? Blocks.BIRCH_LEAVES : Blocks.OAK_LEAVES);
			}
		for (int x = -100; x <= 100; x++)                                                     // moitas: fecham a vista por baixo das copas
			for (int z = -92; z <= 70; z++) {
				int d = Math.max(Math.abs(x) - 60, Math.max(-49 - z, z - 28));
				boolean rua = z > -4 && z < 10;
				int alto = d < 1 || rua && d < 34 ? 0 : d > 15 && d < 18 || rua && d < 37 ? 4 + r.nextInt(2) : d < 15 && r.nextInt(7) == 0 ? 1 + r.nextInt(2) : 0;
				for (int y = 0; y < alto; y++)
					if (m.getBlockState(new BlockPos(x, G + y, z)).isAir())
						por(x, G + y, z, Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true));
			}
		for (int lado : new int[] { -1, 1 })                                                  // no fim da rua, a mata fecha a vista
			for (int z = -6; z <= 12; z += 4)
				arvore(lado * (92 + r.nextInt(3)), z, 7, Blocks.OAK_LOG, Blocks.OAK_LEAVES);
	}
}
