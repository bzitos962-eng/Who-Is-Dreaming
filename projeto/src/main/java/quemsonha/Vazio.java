package quemsonha;

import java.util.BitSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

import com.mojang.math.Transformation;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Capitulo 4: a copia do bairro que some. Fica no alto, sem chao nenhum: so neblina, um piso invisivel para ninguem cair e
 * pedacos do bairro soltos no ar. Em volta do cachorro (e um pouco de quem joga) o mundo de verdade aparece, copiado coluna
 * por coluna, com falhas, e se desmancha de novo atras deles. O bairro de verdade nunca e mexido.
 */
class Vazio {
	static final int DZ = 800, DY = 80;
	private static final int G = Bairro.G, X0 = -20, X1 = 104, Z0 = -34, Z1 = 32, Y0 = G - 4, Y1 = G + 13, FUNDO = G - 28, TETO = G + 30, L = X1 - X0 + 1;
	private static final int QUIETO = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
	private static final BlockState AR = Blocks.AIR.defaultBlockState(), PISO = Blocks.BARRIER.defaultBlockState();
	private static final Map<Long, BlockState[]> MUNDO = new HashMap<>();
	/** os pedacos soltos: o que ha em cada lugar quando o mundo de verdade nao esta ali */
	private static final Map<BlockPos, BlockState> SOLTOS = new HashMap<>();
	private static final BitSet AGORA = new BitSet();
	/** de que lugar do mundo vem o que aparece: em sonho, o lago pode ficar no meio da rua */
	private static int ox, oz;
	private static boolean casa;
	private static int voando;

	private static int i(int x, int z) {
		return (z - Z0) * L + x - X0;
	}

	private static boolean naCasa(int x, int z) {
		return x >= -10 && x <= 10 && z >= -24 && z <= -10;
	}

	/** um sorteio que da sempre o mesmo resultado no mesmo lugar, de 0 a 1 */
	private static float sorte(int x, int y, int z) {
		long h = x * 73428767L ^ y * 912931L ^ z * 42317861L;
		h = (h ^ h >>> 13) * 1274126177L;
		return ((h ^ h >>> 16) & 0xFFFF) / 65536F;
	}

	/** este bloco ja se perdeu? some em mordidas de 2 blocos e em furinhos */
	private static boolean falta(int x, int y, int z, float quanto) {
		return sorte(x >> 1, y >> 1, z >> 1) < quanto || sorte(x + 500, y, z) < quanto * 0.4F;
	}

	private static void por(ServerLevel m, int x, int y, int z, BlockState s) {
		BlockPos p = new BlockPos(x, y + DY, z + DZ);
		if (m.getBlockState(p) != s)
			m.setBlock(p, s, QUIETO);
	}

	/** apaga tudo; comCasa = a casa de quem joga continua ali, com umas coisas faltando */
	static void preparar(ServerLevel m, boolean comCasa) {
		MUNDO.clear();
		AGORA.clear();
		SOLTOS.clear();
		ox = oz = voando = 0;
		casa = comCasa;
		m.getEntities(EntityType.BLOCK_DISPLAY, e -> true).forEach(Entity::discard);
		if (comCasa)
			soltar(m);
		for (int x = X0; x <= X1; x++)
			for (int z = Z0; z <= Z1; z++) {
				boolean borda = x == X0 || x == X1 || z == Z0 || z == Z1;
				for (int y = FUNDO; y <= TETO; y++)
					por(m, x, y, z, borda && y >= G && y < G + 4 ? PISO : nada(x, y, z));
			}
		if (!comCasa) {                                                                          // sobrou um pedacinho do assoalho do quarto
			for (int x = -9; x <= 0; x++)
				for (int z = -23; z <= -13; z++)
					if (Math.hypot(x + 4.5, z + 18.5) < 2.6 + 1.3 * sorte(x, 0, z))
						por(m, x, G - 1, z, m.getBlockState(new BlockPos(x, G - 1, z)));
			return;
		}
		for (int x = -10; x <= 10; x++)
			for (int z = -24; z <= -10; z++)
				copiar(m, x, z);
		for (BlockPos p : new BlockPos[] { new BlockPos(-2, G, -17), new BlockPos(-2, G, -16), new BlockPos(-2, G, -15), new BlockPos(3, G + 2, -20), new BlockPos(3, G, -14), new BlockPos(7, G, -15), new BlockPos(3, G + 2, -21) })
			tirar(m, p);
		for (int z = -21; z <= -19; z++)
			tirar(m, new BlockPos(3, G + 1, z));
	}

	/** sorteia pedacos do bairro (telhado, muro, arvore, poste) e espalha pelo ar: embaixo, dos lados e em cima do caminho */
	private static void soltar(ServerLevel m) {
		Random r = new Random(11);
		for (int vez = 0, tem = 0; vez < 900 && tem < 64; vez++) {
			int a = -14 + r.nextInt(112), b = G + 1 + r.nextInt(7), c = -28 + r.nextInt(56), raio = 2 + r.nextInt(3), alto = raio + r.nextInt(2);
			boolean baixo = r.nextInt(5) < 2, vira = r.nextInt(6) == 0;
			int x = -15 + r.nextInt(114), z = -27 + r.nextInt(53), y = baixo ? G - 9 - r.nextInt(15) : G + 2 + r.nextInt(15);
			if (!baixo && z > -8 - raio && z < 14 + raio)                                            // nada no meio do caminho: so bem acima da cabeca
				y = G + 8 + raio + r.nextInt(8);
			if (!baixo && x > -13 - raio && x < 13 + raio && z < -7 + raio)                          // nem por cima da casa
				continue;
			Map<BlockPos, BlockState> p = new HashMap<>();
			int bons = 0;
			for (int i = -raio; i <= raio; i++)
				for (int k = -raio; k <= raio; k++)
					for (int h = -alto; h <= alto; h++) {
						if (b + h < G - 1 || (i * i + k * k) / (raio + 0.4) / (raio + 0.4) + h * h / (alto + 0.4) / (alto + 0.4) > 1 || falta(a + i, b + h, c + k, 0.16F))
							continue;
						BlockState s = m.getBlockState(new BlockPos(a + i, b + h, c + k));
						if (s.isAir() || s.is(Blocks.BARRIER) || !s.getFluidState().isEmpty())
							continue;
						if (b + h >= G && s.isSolid())
							bons++;
						p.put(new BlockPos(x + i, y + (vira ? -h : h), z + k), s);
					}
			if (bons < 16)
				continue;
			SOLTOS.putAll(p);
			tem++;
		}
	}

	/** a agua do chafariz escorria pela borda que sumia: seca o que ja caiu, ate o chao la embaixo */
	static void secar(ServerLevel m) {
		for (int x = X0 - 8; x <= X1 + 8; x++)
			for (int z = Z0 - 8; z <= Z1 + 8; z++)
				for (int y = G - 1; y <= TETO + DY; y++) {
					BlockPos p = new BlockPos(x, y, z + DZ);
					if (m.getBlockState(p).is(Blocks.WATER))
						m.setBlock(p, AR, QUIETO);
				}
	}

	private static BlockState nada(int x, int y, int z) {
		return y == G - 1 ? PISO : SOLTOS.getOrDefault(new BlockPos(x, y, z), AR);
	}

	/** o teto e as paredes da casa tambem comecam a faltar */
	static void roer(ServerLevel m) {
		for (int x = -10; x <= 10; x++)
			for (int z = -24; z <= -10; z++)
				for (int y = G + 2; y <= Y1; y++)
					if (falta(x, y, z, y < G + 4 ? 0.05F : 0.2F))
						tirar(m, new BlockPos(x, y, z));
	}

	static void tirar(ServerLevel m, BlockPos p) {
		por(m, p.getX(), p.getY(), p.getZ(), AR);
	}

	static void por(ServerLevel m, BlockPos p, BlockState s) {
		por(m, p.getX(), p.getY(), p.getZ(), s);
	}

	private static void vazia(ServerLevel m, int x, int z) {
		if (sorte(x, 7, z) < 0.3F)
			desmanchar(m, x, z);
		for (int y = Y0; y <= Y1; y++)
			por(m, x, y, z, nada(x, y, z));
	}

	/** um bloco da coluna que sumiu sobe girando e encolhe ate acabar */
	private static void desmanchar(ServerLevel m, int x, int z) {
		int y = G + 5;
		while (y > G - 2 && (m.getBlockState(new BlockPos(x, y + DY, z + DZ)).isAir() || m.getBlockState(new BlockPos(x, y + DY, z + DZ)).is(Blocks.BARRIER)))
			y--;
		if (y > G - 2)
			voar(m, new BlockPos(x, y + DY, z + DZ));
	}

	/** um pedaco solto sobe girando e encolhe ate acabar */
	static void voar(ServerLevel m, BlockPos p) {
		int x = p.getX(), y = p.getY(), z = p.getZ();
		if (voando > 40 || !(EntityType.BLOCK_DISPLAY.create(m) instanceof Display.BlockDisplay e))
			return;
		CompoundTag t = new CompoundTag();
		t.put("block_state", NbtUtils.writeBlockState(m.getBlockState(p)));
		e.load(t);
		e.moveTo(x, y, z, 0, 0);
		m.addFreshEntity(e);
		voando++;
		float g = sorte(z, y, x) * 5 - 2.5F;
		Historia.depois(2, () -> {
			CompoundTag n = e.saveWithoutId(new CompoundTag());
			n.put("transformation", Transformation.EXTENDED_CODEC.encodeStart(NbtOps.INSTANCE, new Transformation(new Vector3f(0.5F + g * 0.3F, 3.5F + g * 0.5F, 0.5F), new Quaternionf().rotationXYZ(g, g * 0.7F, -g), new Vector3f(0.01F), null)).getOrThrow());
			n.putInt("interpolation_duration", 60);
			n.putInt("start_interpolation", 0);
			e.load(n);
		});
		Historia.depois(64, () -> {
			e.discard();
			voando = Math.max(0, voando - 1);
		});
	}

	private static void copiar(ServerLevel m, int x, int z) {
		int a = x - ox, b = z - oz;
		BlockState[] c = MUNDO.computeIfAbsent(BlockPos.asLong(a, 0, b), k -> {
			BlockState[] s = new BlockState[Y1 - Y0 + 1];
			for (int y = Y0; y <= Y1; y++)
				s[y - Y0] = m.getBlockState(new BlockPos(a, y, b));
			return s;
		});
		boolean dentro = casa && naCasa(x, z) || a >= 76 && a <= 84 && b >= -1 && b <= 7;             // a casa e o chafariz nao se desmancham
		int fundo = G - 2 - (int) (sorte(x >> 1, 3, z >> 1) * 3.4F);                               // por baixo, a terra acaba de qualquer jeito
		for (int y = Y0; y <= Y1; y++) {
			BlockState s = c[y - Y0];
			if (y < G - 1)
				s = y < fundo ? nada(x, y, z) : s;
			else if (!dentro && (y == G - 1 ? sorte(x, 1, z) < 0.09F : y > G && falta(x, y, z, y > G + 4 ? 0.2F : 0.1F)))
				s = nada(x, y, z);
			else if (y == G - 1 && s.isAir())
				s = PISO;
			else if (y > G + 4 && s.isAir())
				s = nada(x, y, z);
			por(m, x, y, z, s);
		}
	}

	/** o que aparece passa a vir de outro lugar do mundo (x e z do lugar de verdade = x e z daqui menos isto) */
	static void sonhar(int x, int z) {
		ox = x;
		oz = z;
	}

	/** mostra o mundo em volta de cada ponto {x, z, raio} e apaga o resto; poucas colunas por vez, as mais perto primeiro */
	static void aparecer(ServerLevel m, double[]... pontos) {
		int mexeu = 0;
		for (int x = X0 + 1; x < X1; x++)
			for (int z = Z0 + 1; z < Z1; z++) {
				if (casa && naCasa(x, z))
					continue;
				double falta = 99;
				for (double[] p : pontos)
					falta = Math.min(falta, Math.hypot(x + 0.5 - p[0], z + 0.5 - p[1]) - p[2]);
				boolean tem = AGORA.get(i(x, z)), quer = falta < (tem ? 2.5 : 0) + 0.8 * Math.sin(x * 2.3 + z * 1.7);
				if (tem == quer || ++mexeu > 60)
					continue;
				AGORA.set(i(x, z), quer);
				if (quer)
					copiar(m, x, z);
				else
					vazia(m, x, z);
			}
	}

	static double[] ponto(Vec3 v, double raio) {
		return new double[] { v.x, v.z - DZ, raio };
	}
}
