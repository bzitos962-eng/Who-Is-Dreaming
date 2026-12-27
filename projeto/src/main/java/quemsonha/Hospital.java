package quemsonha;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** O quarto do hospital (Capitulos 5 e 6), visto por quem esta na cama. So existe para os filmes. */
class Hospital {
	private static final int G = Bairro.G;
	static final int Z = 600;
	static final Vec3 SALA = new Vec3(4.5, G + 8, Z + 4.5);

	static void construir(Bairro b) {
		b.dz = Z;
		b.caixa(-1, G - 1, -1, 10, G + 5, 9, Blocks.WHITE_CONCRETE);
		b.caixa(0, G, 0, 9, G + 3, 8, Blocks.AIR);
		for (int x = 0; x <= 9; x++)
			for (int z = 0; z <= 8; z++)
				b.por(x, G - 1, z, (x + z & 1) == 0 ? Blocks.SMOOTH_QUARTZ : Blocks.LIGHT_GRAY_CONCRETE);
		for (int x = -1; x <= 10; x++)                                                         // faixa verde-agua na parede
			for (int z = -1; z <= 9; z++)
				if (x == -1 || x == 10 || z == -1 || z == 9)
					b.por(x, G, z, Blocks.PRISMARINE_BRICKS);
		b.caixa(10, G + 1, 4, 10, G + 2, 6, Blocks.WHITE_STAINED_GLASS);                        // a janela, clara demais
		b.caixa(11, G + 1, 4, 11, G + 2, 6, Blocks.SEA_LANTERN);
		for (int[] l : new int[][] { { 2, 2 }, { 7, 2 }, { 2, 6 }, { 7, 6 } })
			b.por(l[0], G + 4, l[1], Blocks.SEA_LANTERN);
		b.caixa(2, G, 9, 2, G + 1, 9, Blocks.BIRCH_PLANKS);                                      // porta
		b.por(2, G + 2, 9, Blocks.WHITE_STAINED_GLASS);
		b.por(4, G, 1, Bairro.ap(Coisas.LEITO, Direction.SOUTH, 0));
		b.por(4, G, 2, Bairro.ap(Coisas.LEITO, Direction.SOUTH, 1));
		b.por(2, G, 2, Bairro.ap(Coisas.MONITOR, Direction.EAST, 0));
		b.por(2, G, 1, Bairro.ap(Coisas.SORO, Direction.EAST, 0));
		b.por(6, G, 2, Bairro.ap(Coisas.CADEIRA, Direction.WEST, 0));
		b.por(7, G, 8, Bairro.ap(Coisas.CADEIRA, Direction.NORTH, 0));
		b.por(9, G, 1, Bairro.ap(Coisas.ARMARIO, Direction.WEST, 0));
		b.por(9, G + 1, 1, Bairro.ap(Coisas.VASO, Direction.WEST, 1));
		b.por(5, G + 2, 9, Bairro.ap(Coisas.RELOGIO, Direction.NORTH, 0));
		b.caixa(2, G + 7, 2, 7, G + 11, 7, Blocks.STONE);                                         // quem joga espera aqui em cima, fechado
		b.caixa(3, G + 8, 3, 6, G + 10, 6, Blocks.AIR);
		b.dz = 0;
	}
}
