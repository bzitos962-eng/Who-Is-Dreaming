package quemsonha.cliente;

import net.minecraft.client.Minecraft;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.DataLayer;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;

/** A hora de ir (Dia 6): o parque some de longe para perto, so na tela. O mundo de verdade nao muda; no fim o servidor manda tudo de novo. */
class Sumico {
	private static final double X = -7.6, Z = 88.4;
	private static final int ALTO = 112;
	private static final BlockState AR = Blocks.AIR.defaultBlockState();
	private static double antes = 999;

	private static float sorte(int x, int y, int z) {
		long h = x * 73428767L ^ y * 912931L ^ z * 42317861L;
		h = (h ^ h >>> 13) * 1274126177L;
		return ((h ^ h >>> 16) & 0xFFFF) / 65536F;
	}

	/** apaga tudo o que esta a mais de r blocos do banco, com a beirada mordida */
	static void ate(double r) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null)
			return;
		boolean primeira = r > antes || antes > 900;
		double de = r - 5, fim = primeira ? 170 : antes + 9, morde = Math.min(4, r * 0.25);
		antes = r;
		for (int cx = Mth.floor((X - fim) / 16); cx <= Mth.floor((X + fim) / 16); cx++)
			for (int cz = Mth.floor((Z - fim) / 16); cz <= Mth.floor((Z + fim) / 16); cz++) {
				LevelChunk c = mc.level.getChunkSource().getChunk(cx, cz, ChunkStatus.FULL, false);
				if (c == null)
					continue;
				for (int n = 0; n < c.getSectionsCount(); n++) {
					int sy = c.getSectionYFromSectionIndex(n), base = sy << 4;
					if (base >= ALTO)
						break;
					if (primeira && base < 64)                                                  // a terra cortada fica clara, e nao preta
						mc.level.getLightEngine().queueSectionData(LightLayer.SKY, SectionPos.of(cx, sy, cz), new DataLayer(15));
					LevelChunkSection s = c.getSection(n);
					if (s.hasOnlyAir())
						continue;
					boolean mudou = false;
					for (int x = 0; x < 16; x++)
						for (int z = 0; z < 16; z++) {
							int bx = (cx << 4) + x, bz = (cz << 4) + z;
							double d = Math.hypot(bx + 0.5 - X, bz + 0.5 - Z);
							if (d < de || d > fim)
								continue;
							for (int y = 0; y < 16; y++) {
								int by = base + y;
								if (d + (sorte(bx >> 1, by < 58 ? 29 : by >> 1, bz >> 1) * 2 - 1) * morde > r && !s.getBlockState(x, y, z).isAir()) {
									s.setBlockState(x, y, z, AR, false);
									mudou = true;
								}
							}
						}
					if (mudou)
						for (int[] v : new int[][] { { 0, 0, 0 }, { 1, 0, 0 }, { -1, 0, 0 }, { 0, 1, 0 }, { 0, -1, 0 }, { 0, 0, 1 }, { 0, 0, -1 } })
							mc.levelRenderer.setSectionDirty(cx + v[0], sy + v[1], cz + v[2]);
				}
			}
	}
}
