package quemsonha.cliente;

import java.util.HashMap;
import java.util.Map;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import quemsonha.Aparelho;
import quemsonha.Bairro;
import quemsonha.Coisas;
import quemsonha.Pessoa;
import quemsonha.QuemSonha;
import quemsonha.Rede;

/** Os flashbacks: o bebe chega em casa (cap. 1, neste arquivo) e o encontro na praca (cap. 2, FilmeTrem). As pessoas so existem nesta tela; o cenario e o mesmo lugar, anos antes (Bairro.FILME). */
public class Filme {
	private static final int CORTE_1 = 138, CORTE_2 = 300, CORTE_3 = 405, FIM_BEBE = 665;
	private static final double Z = Bairro.FILME, Y = Bairro.G;
	/** -2 = parado, -1 = esperando o cenario carregar */
	static int t = -2;
	private static int espera;
	/** as cenas que vieram depois; null = o bebe, neste arquivo */
	private static Cena filme;
	static final java.util.List<Pessoa> ELENCO = new java.util.ArrayList<>();
	static Pessoa ela, ele;
	private static SoundInstance musica;
	private static final Map<BlockPos, BlockState> ERA = new HashMap<>();

	public static boolean passando() {
		return t > -2;
	}

	private static int fim() {
		return filme == null ? FIM_BEBE : filme.fim();
	}

	static void comecar(String qual) {
		parar();
		filme = switch (qual) {
			case "trem" -> new FilmeTrem();
			case "lago" -> new FilmeLago();
			case "festa" -> new FilmeFesta();
			case "hospital" -> new FilmeHospital(false);
			case "adeus" -> new FilmeHospital(true);
			default -> null;
		};
		t = -1;
		espera = 0;
	}

	static void parar() {
		Minecraft mc = Minecraft.getInstance();
		if (t == -2)
			return;
		t = -2;
		ELENCO.forEach(Pessoa::discard);
		ELENCO.clear();
		ela = ele = null;
		if (musica != null)
			mc.getSoundManager().stop(musica);
		musica = null;
		mc.gameRenderer.shutdownEffect();
		if (mc.level != null)
			ERA.forEach((p, s) -> mc.level.setBlock(p, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE));
		ERA.clear();
	}

	static float preto(float parte) {
		if (t == -2)
			return 0;
		float a = t + parte;
		return Mth.clamp(Math.max(Math.max(1 - (a - 8) / 40, filme != null ? 0 : 1 - Math.abs(a - CORTE_3) / 14), (a - fim() + 45) / 40), 0, 1);
	}

	static double suave(double a, double de, double ate) {
		double k = Mth.clamp((a - de) / (ate - de), 0, 1);
		return k * k * (3 - 2 * k);
	}

	static Vec3 v(double x, double y, double z) {
		return new Vec3(x, Y + y, Z + z);
	}

	/** de onde se olha e para onde, em cada plano */
	private static Vec3[] quadro(double a) {
		if (a < CORTE_1) {                                                               // rente ao chao, olhando a porta
			double k = suave(a, 0, CORTE_1);
			return new Vec3[] { v(2.7, 0.42, -16.2).lerp(v(2.2, 0.38, -15.1), k), v(0.5, 1.15, -11.5).lerp(v(0.5, 0.35, -12.4), suave(a, 60, 140)) };
		}
		if (a < CORTE_2) {                                                               // os dois, na sala
			double k = (a - CORTE_1) / (CORTE_2 - CORTE_1);
			return new Vec3[] { v(-1.3, 1.62, -16.9).lerp(v(-1.0, 1.55, -16.3), k), v(0.95, 1.12, -12.9) };
		}
		if (a < CORTE_3) {                                                               // ele com o sapatinho na mao
			double k = (a - CORTE_2) / (CORTE_3 - CORTE_2);
			return new Vec3[] { v(-0.75, 1.42, -14.0).lerp(v(-0.5, 1.42, -13.75), k), v(0.5, 1.27, -12.35) };
		}
		double k = suave(a, CORTE_3, FIM_BEBE);                                                // no berco
		return new Vec3[] { v(-7.6, 1.75, -19.1).lerp(v(-7.7, 1.55, -18.4), k), v(-6.0, 1.12, -16.95) };
	}

	public static void camera(Camera c, float parte) {
		if (t < 0)
			return;
		Vec3[] q = filme == null ? quadro(t + parte) : filme.quadro(t + parte);
		double b = (t + parte) * 0.05;                                                    // a mao de quem segura a camera
		Vec3 de = q[0].add(Math.sin(b) * 0.012, Math.sin(b * 1.7) * 0.01, 0), d = q[1].subtract(de);
		c.setPosition(de);
		c.setRotation((float) Math.toDegrees(Math.atan2(d.z, d.x)) - 90, (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())));
		c.detached = true;
	}

	static void trocar(ClientLevel m, BlockPos p, BlockState s) {
		ERA.putIfAbsent(p, m.getBlockState(p));
		m.setBlock(p, s, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
	}

	private static void porta(ClientLevel m, boolean aberta) {
		for (int y = 0; y < 2; y++) {
			BlockPos p = BlockPos.containing(v(0.5, y, -10.5));
			if (m.getBlockState(p).getBlock() instanceof DoorBlock)
				trocar(m, p, m.getBlockState(p).setValue(DoorBlock.OPEN, aberta));
		}
	}

	static void som(SoundEvent s, float volume, float tom) {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(s, tom, volume));
	}

	static void tique(Minecraft mc) {
		if (t == -2 || mc.isPaused())
			return;
		ClientLevel m = mc.level;
		if (m == null || mc.player == null) {
			parar();
			return;
		}
		if (t == -1) {
			boolean pronto = filme != null ? filme.pronto(m) : mc.player.getZ() > 200 && m.getBlockState(BlockPos.containing(v(0.5, 0, -10.5))).getBlock() instanceof DoorBlock && m.getBlockState(BlockPos.containing(v(-8, 0, -17))).is(Coisas.BERCO);
			if (++espera < (filme != null ? 60 : 25) || !pronto && espera < 300)
				return;
			if (filme == null) {
				ela = pessoa(m, "ela", Pessoa.COM_BEBE);
				ele = pessoa(m, "ele", Pessoa.PARADA);
			} else
				filme.comecou(m);
			mc.getMusicManager().stopPlaying();
			mc.getSoundManager().play(musica = cancao());
			Nevoa.efeito(filme == null ? "lembranca" : filme.efeito());
			Tela.soltar();
		}
		t++;
		if (t % 5 == 0 && t < fim() - 20 && !mc.getSoundManager().isActive(musica))          // trocou a saida de som do computador: o jogo reinicia o som, e a cancao volta de onde estava
			mc.getSoundManager().play(musica = cancao());
		if (filme != null)
			filme.cena(m, t);
		else
			cena(m);
		if (t >= fim()) {
			Tela.escurecer();
			parar();
			ClientPlayNetworking.send(new Rede.Pedido("viu"));
		}
	}

	/** quantos tiques faltam para a cena acabar */
	static int falta() {
		return fim() - t;
	}

	private static Cancao cancao() {
		return new Cancao(filme == null ? Coisas.NINAR : filme.musica(), filme == null ? 0.75F : filme.volume(), Math.max(0, t) / 20F);
	}

	/** so os filmes na cama do hospital: o quanto os olhos estao fechados */
	static float palpebra(float parte) {
		return t < 0 || filme == null ? 0 : filme.palpebra(t + parte);
	}

	/** a camera e o olho de quem esta na cama */
	public static boolean olho() {
		return t > -2 && filme instanceof FilmeHospital;
	}

	static Pessoa pessoa(ClientLevel m, String quem, int pose) {
		Pessoa p = new Pessoa(m, quem, pose);
		p.guiada = true;
		p.setId(-7001 - ELENCO.size());
		ELENCO.add(p);
		p.setNoGravity(true);
		p.noPhysics = true;
		Vec3 o = v(0.5, 0, -4);
		p.moveTo(o.x, o.y, o.z, 180, 0);
		m.addEntity(p);
		return p;
	}

	private static void cena(ClientLevel m) {
		BlockPos chao = BlockPos.containing(v(0.5, 0, -12.5));
		switch (t) {
			case 12 -> Tela.aviso("fala:filme1");
			case 52 -> {
				porta(m, true);
				som(SoundEvents.WOODEN_DOOR_OPEN, 0.5F, 0.85F);
			}
			case 116 -> {                                                                 // o sapatinho cai do pe do bebe
				trocar(m, chao, Coisas.SAPATINHO.defaultBlockState().setValue(Aparelho.LADO, Direction.WEST));
				som(SoundEvents.WOOL_FALL, 0.7F, 1.4F);
			}
			case 172 -> Tela.aviso("fala:filme2");
			case 178 -> {
				porta(m, false);
				som(SoundEvents.WOODEN_DOOR_CLOSE, 0.3F, 0.85F);
			}
			case 236 -> Tela.aviso("fala:filme3");
			case 240 -> ele.pose(Pessoa.ABAIXADA);
			case 262 -> {
				trocar(m, chao, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState());
				ele.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Coisas.I_SAPATINHO));
			}
			case 280 -> ele.pose(Pessoa.PARADA);
			case CORTE_2 -> ele.pose(Pessoa.ACENA);
			case CORTE_2 + 12 -> Tela.aviso("fala:filme4");
			case CORTE_3 + 30 -> Tela.aviso("fala:filme5");
			case CORTE_3 + 125 -> Tela.aviso("fala:filme6");
			default -> {
			}
		}
		if (t < CORTE_3) {
			// ela entra e para do lado, virada para ele; ele vem logo atras
			double a = Mth.clamp((t - 58) * 0.068, 0, 7.4), b = Mth.clamp((t - 84) * 0.068, 0, 4.9);
			andar(ela, a < 5 ? v(0.5, 0, -7 - a) : v(0.5 + (a - 5) * 0.62, 0, -12 - (a - 5) * 0.72), a > 0 && a < 7.4, a >= 7.4 ? 68 : a > 5 ? 220 : 180);
			andar(ele, v(0.5, 0, -6.6 - b), b > 0 && b < 4.9, t > CORTE_2 - 10 ? 170 : 180);
			olhar(ele, t > 160 && t < 285 ? 34 : t >= CORTE_2 ? 20 : 0);
		} else {
			andar(ela, v(-5.9, 0, -16.55), false, 86);
			andar(ele, v(-5.5, 0, -17.5), false, 66);
			olhar(ele, 16);
			if (ele.pose() != Pessoa.PARADA)
				ele.pose(Pessoa.PARADA);
		}
	}

	/** baixa ou levanta a cabeca aos poucos */
	static void olhar(Pessoa p, float angulo) {
		p.xRotO = p.getXRot();
		p.setXRot(Mth.approach(p.getXRot(), angulo, 2.5F));
	}

	static void andar(Pessoa p, Vec3 onde, boolean anda, float giro) {
		if (p.position().distanceTo(onde) > 2)
			p.setOldPosAndRot();
		p.setPos(onde);
		if (p.position().distanceTo(new Vec3(p.xo, p.yo, p.zo)) > 2) {
			p.xo = p.xOld = onde.x;
			p.yo = p.yOld = onde.y;
			p.zo = p.zOld = onde.z;
		}
		p.walkAnimation.update(anda ? 0.42F : 0, 0.4F);
		float g = Mth.approachDegrees(p.getYRot(), giro, 9);
		p.setYRot(g);
		p.yBodyRotO = p.yBodyRot;
		p.yHeadRotO = p.yHeadRot;
		p.yBodyRot = p.yHeadRot = g;
	}
}
