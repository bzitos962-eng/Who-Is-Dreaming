package quemsonha;

import static quemsonha.Historia.agora;
import static quemsonha.Historia.avancar;
import static quemsonha.Historia.cachorro;
import static quemsonha.Historia.casa;
import static quemsonha.Historia.depois;
import static quemsonha.Historia.dura;
import static quemsonha.Historia.enche;
import static quemsonha.Historia.falar;
import static quemsonha.Historia.feliz;
import static quemsonha.Historia.fez;
import static quemsonha.Historia.mao;
import static quemsonha.Historia.por;
import static quemsonha.Historia.pronta;
import static quemsonha.Historia.quandoCalar;
import static quemsonha.Historia.som;
import static quemsonha.Historia.tirar;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import quemsonha.Historia.Dados;
import quemsonha.Historia.Etapa;
import quemsonha.Rede.Alvo;

/** Os Capitulos 3 a 6: o lago, o mundo que some, o hospital e o ultimo passeio. As ferramentas (falar, avancar, mao...) sao as de Historia. */
class Continua {
	private static final int PECAS = 3, BATIDAS = 4, JOGADAS = 3, SUMICOS = 3, BIPS = 3;
	/** as flores do Capitulo 4 caem em volta do banco da praca */
	private static final BlockPos[] CAIDAS = { la(83, -3), la(86, -4), la(84, -1) };
	private static final BlockPos SAPATINHO = Bairro.SAPATINHO.offset(0, Vazio.DY, Vazio.DZ), BARQUINHO = la(54, 13), ARMARIO = Bairro.ARMARIO.offset(0, Vazio.DY, Vazio.DZ), POTE = Bairro.POTE_COMIDA.offset(0, Vazio.DY, Vazio.DZ),
			BOLO = Bairro.MESA.offset(0, 1 + Vazio.DY, Vazio.DZ), CAMA = Bairro.CAMA.offset(0, Vazio.DY, Vazio.DZ);
	private static final Vec3 ESCONDIDO = new Vec3(64.5, 64 + Vazio.DY, 9.5 + Vazio.DZ);
	/** onde o bip parece estar: radio, torneira, espelho */
	private static final BlockPos[] BIPES = { new BlockPos(3, 66, -20), Bairro.PIA, new BlockPos(-5, 65, -15) };
	private static Boat barco;
	private static Bola bola;
	private static long some;

	private static BlockPos la(int x, int z) {
		return new BlockPos(x, Bairro.G + Vazio.DY, z + Vazio.DZ);
	}

	private static Vec3 no(double x, double z) {
		return new Vec3(x, Bairro.G + Vazio.DY, z + Vazio.DZ);
	}

	// ---- como cada lugar fica

	/** as pessoas que so aparecem agora, e as de sempre no ultimo passeio */
	static void gente(ServerLevel m, Pessoa lurdes, Pessoa antonio, Pessoa nonato) {
		Etapa e = Historia.dados(m.getServer()).etapa;
		Pessoa z = new Pessoa(m, "zeca", Pessoa.MAOS);
		z.moveTo(Lago.ZECA.x, Lago.ZECA.y, Lago.ZECA.z, -90, 0);
		m.addFreshEntity(z);
		m.getEntities(EntityType.BOAT, b -> true).forEach(b -> {
			b.ejectPassengers();
			b.discard();
		});
		m.getEntities(Coisas.BOLA, b -> true).forEach(Entity::discard);
		barco = null;
		bola = null;
		if (e.ordinal() < Etapa.MANHA6.ordinal())
			return;
		lurdes.moveTo(4.5, 64, -1.5, 130, 0);
		antonio.moveTo(14.8, 64, 7.5, 90, 0);
		nonato.moveTo(13.2, 64, 33.5, 90, 0);
		z.moveTo(21, 64, 47, -90, 0);
		Pessoa v = new Pessoa(m, "velho", Pessoa.SENTADA);
		v.moveTo(Parque.VELHO.x, Parque.VELHO.y, Parque.VELHO.z, 180, 0);
		v.setYBodyRot(180);
		v.setYHeadRot(180);
		v.guiada = true;
		v.setNoAi(true);
		v.setNoGravity(true);
		m.addFreshEntity(v);
	}

	/** nevoa branca e cores que se apagam: so o Capitulo 4 tem */
	static void ambiente(ServerPlayer j, Etapa e) {
		int nevoa = switch (e) {
			case MANHA4, JANELA4 -> 30;
			case RACAO4, POTE4 -> 34;
			case SAIR4, VELA -> 42;
			case CHEIRO1, GUARDA1, CHEIRO2, CHEIRO3, CHEIRO4 -> 38;
			case GUARDA2, GUARDA3 -> 32;
			case SUMIU -> 16;
			case VAZIO, DORMIR4, FIM4 -> 24;
			case FLASHBACK6 -> sumindo ? 28 : 0;
			default -> 0;
		}, cor = switch (e) {
			case MANHA4, JANELA4, RACAO4, POTE4, SAIR4, CHEIRO2, CHEIRO4 -> 2;
			case CHEIRO1, GUARDA1, GUARDA2, CHEIRO3, GUARDA3, VAZIO, DORMIR4, FIM4 -> 3;
			case SUMIU -> 4;
			case VELA -> 1;
			case FLASHBACK6 -> sumindo ? 3 : 0;
			default -> 0;
		};
		Rede.avisar(j, "nevoa:" + nevoa);
		Rede.avisar(j, "cor:" + cor);
	}

	/** onde comecar quando se pula para uma etapa */
	static Vec3 lugar(Etapa e) {
		return switch (e) {
			case IR_LAGO, PARQUE -> new Vec3(0.5, 64, -7);
			case JOGAR3 -> Lago.CHEGADA;
			case ZECA, PECAS, BATER, EMPURRAR, EMBARCAR, REMAR, FLASHBACK3, VOLTAR3 -> Lago.FRENTE;
			case ILHA, FARO3, BOIA -> Lago.ILHA;
			case MANHA4, JANELA4, RACAO4, POTE4, SAIR4, VELA, VAZIO, DORMIR4 -> Bairro.ACORDA.add(0, Vazio.DY, Vazio.DZ);
			case CHEIRO1 -> no(0.5, -7);
			case GUARDA1, CHEIRO2 -> no(31.5, -5);
			case GUARDA2 -> no(80.5, -2);
			case SUMIU -> no(85, -1);
			case CHEIRO3 -> no(66, 9.5);
			case GUARDA3, CHEIRO4 -> no(57, 11);
			case BANCO6, VELHO, FLASHBACK6 -> Parque.FRENTE;
			default -> Bairro.ACORDA;
		};
	}

	/** o mundo como estaria se a pessoa tivesse jogado ate ali */
	static void pular(ServerPlayer j, Etapa e) {
		ServerLevel m = j.serverLevel();
		Historia.dados(j.server).etapa = e;
		Lago.abrir(m);
		if (e.depoisDe(Etapa.PECAS))
			barquinho(j, 7);
		if (e.depoisDe(Etapa.ZECA) && e.ordinal() > Etapa.PECAS.ordinal())
			for (BlockPos p : Lago.PECAS)
				tirar(j, p);
		if (e.depoisDe(Etapa.EMPURRAR))
			tirar(j, Lago.BARCO);
		if (e.depoisDe(Etapa.BOIA))
			tirar(j, Lago.BOIA);
		if (e.depoisDe(Etapa.VOLTAR3))
			pendurar(j);
		if (e.vazio())
			vazio(m, e);
		if (e.ordinal() >= Etapa.MANHA6.ordinal())
			Parque.abrir(m);
		if (e == Etapa.JOGAR3 || e == Etapa.IR_LAGO || e == Etapa.VOLTAR3 || e == Etapa.PARQUE)
			por(j, Bairro.GANCHO, Coisas.GANCHO, 0);
		Historia.gente(m);
	}

	/** o barquinho na areia: cada peca encaixada aparece no lugar dela (1 = tabua, 2 = remos, 4 = banquinho) */
	private static void barquinho(ServerPlayer j, int pecas) {
		j.serverLevel().setBlock(Lago.BARCO, Bairro.ap(Coisas.BARCO, Direction.from2DDataValue(pecas >> 2), pecas & 3), 3);
	}

	private static void pendurar(ServerPlayer j) {
		por(j, Bairro.QUADRO, Coisas.QUADRO, 3);
		j.serverLevel().setBlock(new BlockPos(3, 66, -21), Bairro.ap(Coisas.BOIA, Direction.WEST, 1), 3);
	}

	/** a cortina do quarto, na copia do Dia 4 */
	static final BlockPos JANELA = Bairro.CORTINAS[0].offset(0, Vazio.DY, Vazio.DZ);

	/** Dia 4: amanhece com a casa toda fechada, para a neblina so aparecer quando ele abre a cortina */
	private static void fechar(ServerLevel m) {
		for (int i = 0; i < 3; i++)
			for (BlockPos b : Bairro.cortina(i))
				Vazio.por(m, b, Bairro.ap(Coisas.CORTINA, Bairro.CORTINA_LADO[i], 0));
		int g = Bairro.G;
		int[][] outras = { { 6, g + 1, -11 }, { 7, g + 1, -11 }, { 6, g + 2, -11 }, { 7, g + 2, -11 }, { 2, g + 1, -23 }, { 2, g + 2, -23 }, { 6, g + 2, -23 }, { 7, g + 2, -23 }, { -6, g + 2, -11 } };
		for (int[] v : outras) {
			BlockPos vidro = new BlockPos(v[0], v[1], v[2]), dentro = v[2] == -11 ? vidro.north() : vidro.south();
			if (m.getBlockState(dentro.offset(0, Vazio.DY, Vazio.DZ)).isAir())
				Vazio.por(m, dentro, Bairro.ap(Coisas.CORTINA, v[2] == -11 ? Direction.NORTH : Direction.SOUTH, 0));
			else
				Vazio.por(m, vidro, Blocks.WHITE_WOOL.defaultBlockState());
		}
	}

	private static void abrir(ServerLevel m) {
		for (BlockPos b : Bairro.cortina(0))
			Vazio.por(m, b, Bairro.ap(Coisas.CORTINA, Bairro.CORTINA_LADO[0], 1));
	}

	/** monta a copia que some, do jeito que a etapa pede */
	private static void vazio(ServerLevel m, Etapa e) {
		boolean fim = e.ordinal() >= Etapa.VAZIO.ordinal();
		Vazio.preparar(m, !fim);
		if (!fim && e.ordinal() >= Etapa.SAIR4.ordinal())
			Vazio.roer(m);
		if (fim) {                                                                               // sobrou a cama, a caminha e eles dois
			Vazio.por(m, Bairro.CAMA, Bairro.ap(Coisas.CAMA_CABECA, Direction.SOUTH, 1));
			Vazio.por(m, Bairro.CAMA.south(), Bairro.ap(Coisas.CAMA_PE, Direction.SOUTH, 1));
			Vazio.por(m, new BlockPos(-5, 64, -18), Bairro.ap(Coisas.CAMINHA, Direction.EAST, 0));
			return;
		}
		fechar(m);
		if (e.ordinal() > Etapa.JANELA4.ordinal())
			abrir(m);
		if (e.ordinal() > Etapa.RACAO4.ordinal())
			Vazio.tirar(m, Bairro.ARMARIO);
		Vazio.por(m, Bairro.POTE_COMIDA, Bairro.ap(Coisas.POTE_COMIDA, Direction.EAST, 0));
		if (e.ordinal() >= Etapa.CHEIRO4.ordinal())
			Vazio.por(m, Bairro.MESA.above(), Bairro.ap(Coisas.BOLO, Direction.SOUTH, 0));
		else
			Vazio.tirar(m, Bairro.MESA.above());
		if (e == Etapa.GUARDA3 || e == Etapa.CHEIRO3)
			Vazio.sonhar(132, 7);
	}

	/** o barquinho do Seu Zeca, na agua ou onde ele ja estiver */
	private static Boat barco(ServerPlayer j) {
		if (barco == null || barco.isRemoved()) {
			ServerLevel m = j.serverLevel();
			barco = new Boat(m, Lago.VAGA.x, Lago.VAGA.y, Lago.VAGA.z);
			barco.setVariant(Boat.Type.SPRUCE);
			barco.setYRot(90);
			barco.setInvulnerable(true);
			m.addFreshEntity(barco);
		}
		return barco;
	}

	private static void bolaNaAgua(ServerPlayer j, int onde) {
		if (bola == null || bola.isRemoved()) {
			bola = new Bola(Coisas.BOLA, j.level());
			bola.setNoGravity(true);
			bola.setPos(Lago.BOLA[onde]);
			j.level().addFreshEntity(bola);
		}
	}

	// ---- comeco de cada etapa

	static void entrar(ServerPlayer j, Dados d, Cachorro c, boolean deNovo) {
		ServerLevel m = j.serverLevel();
		Etapa e = d.etapa;
		if (e.vazio() && (deNovo || e == Etapa.MANHA4 || e == Etapa.VAZIO)) {                       // o que some nao fica salvo: ao voltar, monta de novo
			vazio(m, e);
			if (j.getZ() < 700 || j.getY() < 100 || deNovo) {
				Vec3 v = lugar(e);
				j.teleportTo(v.x, v.y, v.z);
				c.moveTo(v.x + 1, v.y, v.z, 0, 0);
			}
		}
		switch (e) {
			// ---- Capitulo 3
			case MANHA3 -> {
				Rede.avisar(j, "tela:capitulo3");
				Lago.abrir(m);
				tirar(j, Bairro.MESA.above());
				por(j, Bairro.GANCHO, Coisas.GANCHO, 1);
				Historia.acordar(j, c, () -> {
					c.latir(SoundEvents.WOLF_AMBIENT, 0.8F, 1.25F);
					falar(j, "manha3", "manha3b");
				});
				c.naBoca(Coisas.I_BOLA);
			}
			case RACAO3 -> {
				por(j, Bairro.ARMARIO, Coisas.ARMARIO, d.fez(0) ? 1 : 0);
				c.seguir();
				falar(j, "racao3");
			}
			case IR_LAGO -> {
				por(j, Bairro.GANCHO, Coisas.GANCHO, 0);
				c.levar(Lago.CAMINHO, () -> {
					c.ficar();
					avancar(j, Etapa.JOGAR3);
				});
				falar(j, "ir_lago");
			}
			case JOGAR3 -> {
				c.seguir();
				if (d.mao.isEmpty())
					mao(j, "bola");
				if (d.feitos == 0)
					falar(j, "lago", "lago2");
			}
			case ZECA -> {
				bolaNaAgua(j, 0);
				c.ir(Lago.FRENTE, () -> {
					c.ficar();
					c.latir(SoundEvents.WOLF_WHINE, 1, 1.1F);
				});
			}
			case PECAS, BATER, EMPURRAR -> {
				bolaNaAgua(j, 0);
				c.seguir();
				if (e == Etapa.BATER)
					mao(j, "martelo");
				if (e == Etapa.PECAS && d.feitos == 0 && !deNovo)
					falar(j, "pecas");
			}
			case EMBARCAR -> {
				bolaNaAgua(j, 0);
				barco(j);
				c.seguir();
				falar(j, "embarcar");
			}
			case REMAR -> {
				bolaNaAgua(j, Integer.bitCount(d.feitos));
				embarcar(j, c);
				remou = deNovo || d.feitos != 0;
				if (!remou)
					falar(j, "remar2");
			}
			case ILHA -> {
				embarcar(j, c);
				c.naBoca(Coisas.I_BOLA);
				falar(j, "ilha");
			}
			case FARO3 -> {
				c.cheirar(70);
				depois(75, () -> {
					c.latir(SoundEvents.WOLF_AMBIENT, 1, 0.9F);
					som(j, Coisas.LEMBRANCA, 0.5F, 1);
					falar(j, "faro3");
					c.guiar(List.of(new Vec3(-120.8, 64, -7)), () -> {
						c.ficar();
						c.cheirar(60);
						som(j, Coisas.LEMBRANCA, 0.7F, 1);
						avancar(j, Etapa.BOIA);
					});
				});
			}
			case BOIA -> falar(j, "achou3");
			case VOLTAR3 -> {
				Rede.avisar(j, "tela:volta");
				if (!deNovo) {
					j.teleportTo(m, Lago.VOLTA.x, Lago.VOLTA.y, Lago.VOLTA.z, 90, 10);
					m.setDayTime(e.hora);
					depois(20, () -> Historia.gente(m));
				}
				mao(j, "boia");
				c.seguir();
				depois(60, () -> falar(j, "volta_lago", "volta_lago2", "volta_lago3"));
			}
			case BOA_NOITE3 -> {
				por(j, Bairro.GANCHO, Coisas.GANCHO, 1);
				Historia.paraCaminha(j, c);
				if (!deNovo)
					falar(j, "caminha3");
			}
			case DORMIR3, DORMIR4, DORMIR5 -> Historia.paraCaminha(j, c);
			case FIM3 -> outroDia(j, deNovo, Etapa.MANHA4);
			case FIM4 -> outroDia(j, deNovo, Etapa.MANHA5);
			case FIM5 -> outroDia(j, deNovo, Etapa.MANHA6);
			// ---- Capitulo 4
			case MANHA4 -> {
				Rede.avisar(j, "tela:capitulo4");
				Historia.acordar(j, c, () -> {
					c.latir(SoundEvents.WOLF_WHINE, 0.7F, 1.1F);
					falar(j, "manha4", "manha4b");
				});
			}
			case JANELA4 -> {
				c.seguir();
				if (!deNovo)
					falar(j, "janela4");
			}
			case RACAO4 -> {
				c.seguir();
				if (!deNovo)
					falar(j, "racao4");
			}
			case POTE4 -> c.seguir();
			case SAIR4 -> {
				Vazio.roer(m);
				if (!deNovo)
					falar(j, "sair4");
			}
			case CHEIRO1 -> {
				Vazio.por(m, Bairro.SAPATINHO, Bairro.ap(Coisas.SAPATINHO, Direction.SOUTH, 0));
				if (!deNovo)
					falar(j, "sem_rua", "sem_rua2");
				farejar(j, c, List.of(no(0.5, -2.5), no(18, -1), no(31.5, -2.5), no(32.6, -7.2)), Etapa.GUARDA1);
			}
			case GUARDA1 -> {
				c.ficar();
				Vazio.por(m, Bairro.SAPATINHO, Bairro.ap(Coisas.SAPATINHO, Direction.SOUTH, 0));
				falar(j, "guarda1");
			}
			case CHEIRO2 -> farejar(j, c, List.of(no(33, -2), no(45, 3.5), no(60, 3.5), no(72, 1), no(82.5, -2.5)), Etapa.GUARDA2);
			case GUARDA2 -> {
				c.ficar();
				flores(m, d);
				if (d.feitos == 0)
					falar(j, "guarda2");
			}
			case SUMIU -> {
				some = agora;
				esconder(c);
				if (!deNovo)
					falar(j, "sumiu", "sumiu2");
			}
			case CHEIRO3 -> {
				Vazio.sonhar(132, 7);
				m.setBlock(BARQUINHO, Bairro.ap(Coisas.BARQUINHO, Direction.WEST, 0), 3);
				farejar(j, c, List.of(no(60, 10.5), no(56, 11.5)), Etapa.GUARDA3);
			}
			case GUARDA3 -> {
				c.ficar();
				m.setBlock(BARQUINHO, Bairro.ap(Coisas.BARQUINHO, Direction.WEST, 0), 3);
				falar(j, "guarda3");
			}
			case CHEIRO4 -> {
				Vazio.sonhar(0, 0);
				Vazio.por(m, Bairro.MESA.above(), Bairro.ap(Coisas.BOLO, Direction.SOUTH, 0));
				farejar(j, c, List.of(no(42, 4), no(22, 3.5), no(4, 1.5), no(0.5, -2.5), no(0.5, -8.5), no(0.5, -12.5), no(5.6, -16.2)), Etapa.VELA);
			}
			case VELA -> {
				c.ficar();
				falar(j, "vela", "vela2");
			}
			case VAZIO -> {
				m.setDayTime(e.hora);
				Vec3 v = Bairro.ACORDA.add(1.6, Vazio.DY, Vazio.DZ + 1), q = casa(j, Bairro.CACHORRO_CAMA);
				j.teleportTo(m, v.x, v.y, v.z, 40, 20);
				c.moveTo(q.x, q.y, q.z, 180, 0);
				c.ficar();
				c.setInSittingPose(true);
				Rede.avisar(j, "tela:volta");
				depois(60, () -> falar(j, "vazio", "vazio2"));
				Historia.fimFala = agora + 62 + dura("vazio") + dura("vazio2");
			}
			// ---- Capitulo 5
			case MANHA5 -> {
				Rede.avisar(j, "tela:capitulo5");
				por(j, Bairro.POTE_AGUA, Coisas.POTE_AGUA, 0);
				Historia.acordar(j, c, () -> {
					c.latir(SoundEvents.WOLF_AMBIENT, 0.7F, 1.2F);
					falar(j, "manha5", "manha5b");
				});
			}
			case AGUA5 -> {
				c.seguir();
				falar(j, "agua5");
			}
			case ENCHER5 -> c.seguir();
			case POTE_AGUA5 -> c.seguir();
			case BIP -> {
				c.seguir();
				if (d.feitos == 0)
					falar(j, "bip");
			}
			case DEITAR5 -> {
				c.ir(Bairro.CACHORRO_CAMA, c::ficar);
				falar(j, "deitar5", "deitar5b");
			}
			case VOLTAR5 -> {
				if (!deNovo)
					m.setDayTime(e.hora);
				Vec3 v = Bairro.ACORDA, q = Bairro.CACHORRO_CAMA;
				j.teleportTo(m, v.x, v.y, v.z, 0, 25);
				c.moveTo(q.x, q.y, q.z - 1, 180, 0);
				c.ficar();
				c.pedir(true);
				Rede.avisar(j, "tela:volta");
				depois(40, () -> c.latir(SoundEvents.WOLF_WHINE, 0.9F, 1.1F));
				depois(60, () -> falar(j, "acordou5", "acordou5b", "acordou5c"));
				Historia.fimFala = agora + 64 + dura("acordou5") + dura("acordou5b") + dura("acordou5c");
			}
			// ---- Capitulo 6
			case MANHA6 -> {
				Rede.avisar(j, "tela:capitulo6");
				Parque.abrir(m);
				por(j, Bairro.GANCHO, Coisas.GANCHO, 0);
				Historia.gente(m);
				Historia.acordar(j, c, () -> {
					c.latir(SoundEvents.WOLF_PANT, 0.8F, 1.1F);
					falar(j, "parque");
					avancar(j, Etapa.PARQUE);
				});
			}
			case PARQUE -> c.levar(Parque.PASSEIO, () -> {
				c.ir(Parque.DO_LADO, () -> {
					c.ficar();
					c.setInSittingPose(true);
				});
				avancar(j, Etapa.BANCO6);
			});
			case BANCO6 -> c.ir(Parque.DO_LADO, () -> {
				c.ficar();
				c.setInSittingPose(true);
			});
			case VELHO -> conversaDoBanco(j, c);
			case FIM6 -> {
				if (deNovo)                                                                      // terminou a historia e voltou: o ultimo passeio, outra vez
					avancar(j, Etapa.MANHA6);
				else {
					Rede.avisar(j, "tela:final");
					Historia.gente(m);
				}
			}
			default -> {
			}
		}
	}

	private static void outroDia(ServerPlayer j, boolean deNovo, Etapa manha) {
		if (!deNovo)
			Rede.avisar(j, "tela:fim1");
		depois(deNovo ? 5 : 90, () -> {
			if (j.getZ() > 200)                                                                    // do branco de volta para a casa de verdade
				j.teleportTo(Bairro.ACORDA.x, Bairro.ACORDA.y, Bairro.ACORDA.z);
			avancar(j, manha);
		});
	}

	/** segue o cheiro: o mundo aparece onde ele passa */
	private static void farejar(ServerPlayer j, Cachorro c, List<Vec3> caminho, Etapa chegou) {
		c.cheirar(60);
		depois(64, () -> {
			if (Historia.dados(j.server).etapa.ordinal() >= chegou.ordinal())
				return;
			c.latir(SoundEvents.WOLF_AMBIENT, 1, 1);
			som(j, Coisas.LEMBRANCA, 0.35F, 1);
			c.guiar(caminho, () -> {
				c.ficar();
				c.cheirar(50);
				som(j, Coisas.LEMBRANCA, 0.6F, 1);
				avancar(j, chegou);
			});
		});
	}

	private static void esconder(Cachorro c) {
		c.moveTo(ESCONDIDO.x, ESCONDIDO.y, ESCONDIDO.z, 0, 0);
		c.ficar();
		c.setInSittingPose(true);
	}

	private static void flores(ServerLevel m, Dados d) {
		Block[] f = { Blocks.ORANGE_TULIP, Blocks.PINK_TULIP, Blocks.BLUE_ORCHID };
		for (int i = 0; i < SUMICOS; i++)
			m.setBlock(CAIDAS[i], (d.fez(i) ? Blocks.AIR : f[i]).defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
	}

	/** o que se procura fica no lugar, mesmo quando o mundo aparece ou some em volta */
	private static void manter(ServerLevel m, Dados d) {
		switch (d.etapa) {
			case CHEIRO1, GUARDA1 -> Vazio.por(m, Bairro.SAPATINHO, Bairro.ap(Coisas.SAPATINHO, Direction.SOUTH, 0));
			case CHEIRO2, GUARDA2 -> flores(m, d.etapa == Etapa.CHEIRO2 ? new Dados() : d);
			case CHEIRO3, GUARDA3 -> Vazio.por(m, BARQUINHO.offset(0, -Vazio.DY, -Vazio.DZ), Bairro.ap(Coisas.BARQUINHO, Direction.WEST, 0));
			default -> {
			}
		}
	}

	private static void embarcar(ServerPlayer j, Cachorro c) {
		Boat b = barco(j);
		c.ficar();
		if (j.getVehicle() != b)
			j.startRiding(b, true);
		if (c.getVehicle() != b)
			c.startRiding(b, true);
		c.setInSittingPose(true);
	}

	/** ele no banco: as falas vem com calma, uma de cada vez */
	private static void conversaDoBanco(ServerPlayer j, Cachorro c) {
		if (!(j.getVehicle() instanceof net.minecraft.world.entity.decoration.ArmorStand))
			Historia.assento(j, Parque.ASSENTO, 180);
		c.ir(Parque.DO_LADO, () -> {
			c.ficar();
			c.setInSittingPose(true);
		});
		List<Pessoa> l = j.serverLevel().getEntities(Coisas.PESSOA, p -> p.quem().equals("velho")).stream().map(Pessoa.class::cast).toList();
		int t = 60;
		if (!l.isEmpty()) {
			Pessoa v = l.get(0);
			depois(t, () -> v.pose(Pessoa.CARINHO));
			for (int i = 1; i < 5; i++)
				depois(t + i * 28, () -> {
					c.particulas(ParticleTypes.HEART, 1);
					c.latir(SoundEvents.WOLF_PANT, 0.5F, 1);
				});
			depois(t + 130, () -> v.pose(Pessoa.SENTADA));
			depois(t + 140, () -> v.setYHeadRot(180 + 62));                                       // olha para quem sentou do lado
		}
		t += 150;
		for (String f : new String[] { "velho1", "velho2", "velho3", "velho4" }) {
			depois(t, () -> falar(j, f));
			t += dura(f) + 45;
		}
		if (!l.isEmpty())
			depois(t, () -> l.get(0).setYHeadRot(180));                                          // o silencio, olhando o parque
		t += 110;
		depois(t, () -> falar(j, "velho5"));
		depois(t + 40, () -> sumir(j, 0));
	}

	private static boolean sumindo;

	/** a hora de ir: o parque some de longe para perto, ate chegar no banco. So some na tela de quem joga; o parque de verdade fica inteiro */
	private static void sumir(ServerPlayer j, int n) {
		if (Historia.dados(j.server).etapa != Etapa.VELHO)
			return;
		sumindo = true;
		if (n == 0) {
			Rede.avisar(j, "nevoa:55");
			som(j, Coisas.LEMBRANCA, 0.5F, 0.7F);
		}
		if (n == 40)
			Rede.avisar(j, "cor:1");
		if (n == 120)
			Rede.avisar(j, "nevoa:42");
		if (n == 160)
			Rede.avisar(j, "cor:2");
		if (n == 240) {
			Rede.avisar(j, "nevoa:28");
			Rede.avisar(j, "cor:3");
		}
		double r = n < 72 ? 100 - n * 42 / 72.0 : n < 300 ? 58 - (n - 72) * 53 / 228.0 : 5 - (n - 300) * 2.4 / 40;
		Rede.avisar(j, "sumir:" + r);
		ServerLevel m = j.serverLevel();
		for (int i = 0; i < 3 && n > 40; i++) {                                                 // uns pedacos sobem pelo ar bem onde o mundo esta acabando
			double g = Math.PI + j.getRandom().nextDouble() * Math.PI, d = Math.min(r, 34) + 1;
			BlockPos p = m.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, BlockPos.containing(Parque.ASSENTO.x + Math.cos(g) * d, 0, Parque.ASSENTO.z + Math.sin(g) * d)).below();
			if (!m.getBlockState(p).is(Blocks.BARRIER))
				Vazio.voar(m, p);
		}
		if (n < 340)
			depois(4, () -> sumir(j, n + 4));
		else
			avancar(j, Etapa.FLASHBACK6);
	}

	/** com a tela ja escura, manda o parque inteiro de novo */
	static void devolver(ServerPlayer j) {
		if (!sumindo)
			return;
		sumindo = false;
		Rede.avisar(j, "nevoa:0");
		Rede.avisar(j, "cor:0");
		ServerLevel m = j.serverLevel();
		for (int x = -8; x <= 7; x++)
			for (int z = -2; z <= 12; z++)
				if (m.getChunkSource().chunkMap.getPlayers(new net.minecraft.world.level.ChunkPos(x, z), false).contains(j))
					j.connection.send(new net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket(m.getChunk(x, z), m.getLightEngine(), null, null));
	}

	// ---- o tempo passando

	private static void soar(ServerPlayer j, Vec3 de, SoundEvent s, float volume, float tom) {
		j.serverLevel().playSound(null, de.x, de.y, de.z, s, SoundSource.NEUTRAL, volume, tom);
	}

	static void tique(ServerPlayer j, Dados d) {
		ServerLevel m = j.serverLevel();
		Etapa e = d.etapa;
		Cachorro c = e.filme() ? null : cachorro(j);
		if (e.vazio() && e.ordinal() > Etapa.SAIR4.ordinal() && e.ordinal() < Etapa.VAZIO.ordinal() && agora % 3 == 0) {
			if (e == Etapa.SUMIU)
				Vazio.aparecer(m, Vazio.ponto(j.position(), 3.5), Vazio.ponto(c.position(), 2));
			else
				Vazio.aparecer(m, Vazio.ponto(c.position(), 7), Vazio.ponto(j.position(), 5));
			manter(m, d);
		}
		if (e.vazio() && e.ordinal() >= Etapa.SAIR4.ordinal() && agora % 4 == 0)                        // poeirinha do que ja sumiu
			m.sendParticles(j, ParticleTypes.ASH, false, j.getX(), j.getY() + 2, j.getZ(), 10, 9, 5, 9, 0);
		switch (e) {
			case SAIR4 -> {
				if (pronta && j.getZ() - Vazio.DZ > -9.6)
					avancar(j, Etapa.CHEIRO1);
			}
			case SUMIU -> {
				if (!c.parado())
					esconder(c);
				if (agora % 45 == 0)
					soar(j, c.position(), agora % 90 == 0 ? SoundEvents.WOLF_WHINE : SoundEvents.WOLF_AMBIENT, 2.4F, 1.1F);
				if (agora - some > 900 && agora % 20 == 0) {                                         // demorou: umas luzinhas apontam o caminho
					Vec3 v = c.position().subtract(j.position()).normalize();
					for (int i = 2; i < 6; i++)
						m.sendParticles(ParticleTypes.END_ROD, j.getX() + v.x * i, j.getY() + 1, j.getZ() + v.z * i, 1, 0.1, 0.1, 0.1, 0);
				}
			}
			case BIP -> {
				if (agora % 34 == 0)
					soar(j, new Vec3(-5.5, 65, -20), Coisas.BIP, 0.8F, 1);
			}
			case EMBARCAR -> {
				if (j.getVehicle() instanceof Boat)
					avancar(j, Etapa.REMAR);
			}
			case REMAR, ILHA -> remando(j, d, c);
			case PARQUE -> passeando(j, d, c);
			default -> {
			}
		}
		if (bola != null && !bola.isRemoved() && agora % 14 == 0) {
			m.sendParticles(j, ParticleTypes.END_ROD, true, bola.getX(), bola.getY() + 0.5, bola.getZ(), 1, 0.05, 0.2, 0.05, 0.01);
			m.sendParticles(ParticleTypes.SPLASH, bola.getX(), bola.getY() + 0.1, bola.getZ(), 3, 0.2, 0, 0.2, 0);
		}
	}

	private static boolean remou;

	private static void remando(ServerPlayer j, Dados d, Cachorro c) {
		Boat b = barco(j);
		if (j.getVehicle() != b || c.getVehicle() != b)                                            // ninguem cai na agua
			embarcar(j, c);
		if (!pronta)
			return;
		if (d.etapa == Etapa.ILHA) {
			if (Math.hypot(b.getX() + 123.5, b.getZ() + 8.5) < 9.6) {
				j.stopRiding();
				c.stopRiding();
				j.teleportTo(Lago.ILHA.x, Lago.ILHA.y, Lago.ILHA.z);
				c.moveTo(Lago.ILHA.x - 1, Lago.ILHA.y, Lago.ILHA.z + 1, 90, 0);
				som(j, SoundEvents.SAND_STEP, 1, 0.8F);
				avancar(j, Etapa.FARO3);
			}
			return;
		}
		int n = Integer.bitCount(d.feitos);
		bolaNaAgua(j, n);
		if (!remou && b.position().distanceTo(Lago.VAGA) > 7) {                                       // so depois de umas remadas
			remou = true;
			falar(j, "remar");
		}
		if (agora < enche || b.distanceTo(bola) > 4.6)
			return;
		if (n + 1 < Lago.BOLA.length) {                                                            // a onda do barquinho leva a bolinha mais para longe
			enche = agora + 60;
			bola.setDeltaMovement(Lago.BOLA[n + 1].subtract(bola.position()).scale(0.03));               // com o atrito, para bem no lugar novo
			soar(j, bola.position(), SoundEvents.BOAT_PADDLE_WATER, 1, 0.8F);
			j.serverLevel().sendParticles(ParticleTypes.SPLASH, bola.getX(), bola.getY() + 0.1, bola.getZ(), 14, 0.7, 0.02, 0.7, 0.02);
			c.latir(SoundEvents.WOLF_AMBIENT, 1, 1.3F);
			Historia.comentar(j, n == 0 ? "remar3" : "remar4");
			fez(j, d, n, Lago.BOLA.length, Etapa.ILHA);
		} else {
			bola.discard();
			bola = null;
			c.naBoca(Coisas.I_BOLA);
			som(j, SoundEvents.GENERIC_SPLASH, 0.6F, 1.2F);
			c.particulas(ParticleTypes.SPLASH, 50);
			c.particulas(ParticleTypes.HEART, 4);
			c.latir(SoundEvents.WOLF_AMBIENT, 1, 1.35F);
			fez(j, d, n, Lago.BOLA.length, Etapa.ILHA, "remar_fim", "remar_fim2");
		}
	}

	/** no ultimo passeio, cada um que esta pelo caminho se despede sem saber */
	private static void passeando(ServerPlayer j, Dados d, Cachorro c) {
		if (agora % 10 != 0 || Historia.fimFala > agora)
			return;
		double[][] onde = { { 4.5, -1.5, 5 }, { 14.8, 7.5, 6.5 }, { 13.2, 33.5, 6 }, { 35, 45, 12 }, { 21, 47, 5.5 }, { 18, 64, 7 }, { -5, 74, 4 } };
		String[] fala = { "tchau_lurdes", "tchau_antonio", "tchau_nonato", "balanco", "tchau_zeca", "campo", "banco6" };
		for (int i = 0; i < onde.length; i++)
			if (!d.fez(i) && Math.hypot(j.getX() - onde[i][0], j.getZ() - onde[i][1]) < onde[i][2]) {
				d.feitos |= 1 << i;
				d.setDirty();
				falar(j, fala[i]);
				return;
			}
	}

	// ---- o que da para fazer

	static int total(Etapa e) {
		return switch (e) {
			case JOGAR3 -> JOGADAS;
			case PECAS -> PECAS;
			case BATER -> BATIDAS;
			case REMAR -> Lago.BOLA.length;
			case GUARDA2 -> SUMICOS;
			case BIP -> BIPS;
			default -> 0;
		};
	}

	static String quem(Etapa e) {
		return switch (e) {
			case MANHA3, BOA_NOITE3, MANHA4, SUMIU, VAZIO, MANHA5, VOLTAR5 -> "cachorro";
			case ZECA -> "zeca";
			case EMBARCAR -> "barco";
			default -> "";
		};
	}

	static void alvos(Dados d, List<Alvo> l) {
		switch (d.etapa) {
			case RACAO3 -> l.add(new Alvo(Bairro.ARMARIO, d.fez(0) ? "racao" : "armario"));
			case POTE3 -> l.add(new Alvo(Bairro.POTE_COMIDA, "pote"));
			case PECAS -> {
				if (d.mao.startsWith("peca"))
					l.add(new Alvo(Lago.BARCO, "encaixar"));
				else
					for (int i = 0; i < PECAS; i++)
						if (!d.fez(i))
							l.add(new Alvo(Lago.PECAS[i], "peca" + i));
			}
			case BATER -> l.add(new Alvo(Lago.BARCO, "martelar"));
			case EMPURRAR -> l.add(new Alvo(Lago.BARCO, "empurrar"));
			case BOIA -> l.add(new Alvo(Lago.BOIA, "boia"));
			case VOLTAR3 -> l.add(new Alvo(Bairro.QUADRO, "ver_quadro"));
			case DORMIR3, DORMIR5 -> l.add(new Alvo(Bairro.CAMA, "deitar"));
			case DEITAR5 -> l.add(new Alvo(Bairro.CAMA, "deitar"));
			case JANELA4 -> l.add(new Alvo(JANELA, "cortina"));
			case RACAO4 -> l.add(new Alvo(ARMARIO, d.fez(0) ? "racao" : "armario"));
			case POTE4 -> l.add(new Alvo(POTE, "pote"));
			case GUARDA1 -> l.add(new Alvo(SAPATINHO, "guardar_sapatinho"));
			case GUARDA2 -> {
				for (int i = 0; i < SUMICOS; i++)
					if (!d.fez(i))
						l.add(new Alvo(CAIDAS[i], "flor"));
			}
			case GUARDA3 -> l.add(new Alvo(BARQUINHO, "barquinho"));
			case VELA -> l.add(new Alvo(BOLO, "vela"));
			case DORMIR4 -> l.add(new Alvo(CAMA, "deitar"));
			case AGUA5 -> l.add(new Alvo(Bairro.POTE_AGUA, "pegar_pote"));
			case ENCHER5 -> l.add(new Alvo(Bairro.PIA, "encher_pote"));
			case POTE_AGUA5 -> l.add(new Alvo(Bairro.POTE_AGUA, "pote_agua"));
			case BIP -> {
				for (int i = 0; i < BIPS; i++)
					if (!d.fez(i))
						l.add(new Alvo(BIPES[i], "escutar"));
			}
			case BANCO6 -> l.add(new Alvo(Parque.BANCO, "sentar"));
			default -> {
			}
		}
	}

	/** o que toda lembranca faz antes do filme: som, falas e o branco */
	private static void lembrar(ServerPlayer j, Dados d, Etapa filme, String... falas) {
		som(j, Coisas.LEMBRANCA, 1, 0.9F);
		falar(j, falas);
		d.etapa = filme;
		d.setDirty();
		Historia.esperar(j);
		quandoCalar(() -> Historia.entrar(j, false));
	}

	static void usar(ServerPlayer j, Dados d, Cachorro c, BlockPos p) {
		ServerLevel m = j.serverLevel();
		switch (d.etapa) {
			case RACAO3 -> {
				if (!d.fez(0)) {
					d.feitos = 1;
					d.setDirty();
					por(j, p, Coisas.ARMARIO, 1);
					som(j, SoundEvents.BARREL_OPEN, 0.6F, 1.2F);
					enche = agora + 10;
					Historia.contar(j);
					return;
				}
				por(j, p, Coisas.ARMARIO, 2);
				som(j, SoundEvents.ITEM_PICKUP, 0.5F, 0.8F);
				depois(25, () -> {
					por(j, p, Coisas.ARMARIO, 0);
					som(j, SoundEvents.BARREL_CLOSE, 0.5F, 1.2F);
				});
				mao(j, "racao");
				avancar(j, Etapa.POTE3);
			}
			case POTE3, POTE4 -> {
				boolean lago = d.etapa == Etapa.POTE3;
				por(j, p, Coisas.POTE_COMIDA, 1);
				som(j, SoundEvents.GRAVEL_PLACE, 0.7F, 1.6F);
				mao(j, "");
				feliz(j);
				c.ir(casa(j, new Vec3(6.6, 64, -19.5)), () -> {
					c.ficar();
					Historia.virar(c, p);
					c.comer(80);
					if (lago)
						Historia.comentar(j, "come3");                                                // so com a comida no pote e ele comendo
					depois(80, () -> {
						por(j, p, Coisas.POTE_COMIDA, 0);
						c.particulas(ParticleTypes.HEART, 3);
						c.latir(SoundEvents.WOLF_AMBIENT, 0.8F, 1.3F);
						c.seguir();
						avancar(j, lago ? Etapa.IR_LAGO : Etapa.SAIR4);
					});
				});
				Historia.esperar(j);
			}
			case PECAS -> {
				if (d.mao.startsWith("peca")) {
					int i = d.mao.charAt(4) - '0';
					barquinho(j, d.feitos | 1 << i);
					som(j, SoundEvents.WOOD_PLACE, 1, 0.9F);
					mao(j, "");
					fez(j, d, i, PECAS, Etapa.BATER, "bater");
				} else
					for (int i = 0; i < PECAS; i++)
						if (p.equals(Lago.PECAS[i])) {
							tirar(j, p);
							som(j, SoundEvents.ITEM_PICKUP, 0.5F, 0.8F);
							mao(j, "peca" + i);
							if (i == 1)
								Historia.comentar(j, "remo");
							Historia.contar(j);
						}
			}
			case BATER -> {
				int n = Integer.bitCount(d.feitos);
				enche = agora + 9;
				som(j, SoundEvents.WOOD_HIT, 1, 0.8F + n * 0.08F);
				som(j, SoundEvents.ANVIL_PLACE, 0.12F, 1.8F);
				m.sendParticles(ParticleTypes.CRIT, p.getX() + 0.5, p.getY() + 0.7, p.getZ() + 0.5, 6, 0.3, 0.1, 0.3, 0.1);
				if (n + 1 == BATIDAS)
					mao(j, "");
				fez(j, d, n, BATIDAS, Etapa.EMPURRAR, "bater_fim");
			}
			case EMPURRAR -> {
				tirar(j, p);
				som(j, SoundEvents.SAND_BREAK, 1, 0.7F);
				soar(j, Lago.VAGA, SoundEvents.PLAYER_SPLASH, 0.8F, 0.9F);
				barco(j);
				m.sendParticles(ParticleTypes.SPLASH, Lago.VAGA.x, Lago.VAGA.y, Lago.VAGA.z, 60, 0.8, 0.1, 0.8, 0.1);
				feliz(j);
				avancar(j, Etapa.EMBARCAR);
			}
			case BOIA -> {
				tirar(j, p);
				mao(j, "boia");
				lembrar(j, d, Etapa.FLASHBACK3, "boia", "boia2");
			}
			case VOLTAR3 -> {
				pendurar(j);
				som(j, Coisas.LEMBRANCA, 0.8F, 1);
				mao(j, "");
				c.latir(SoundEvents.WOLF_WHINE, 0.7F, 1.1F);
				falar(j, "ver_quadro3", "ver_quadro3b");
				avancar(j, Etapa.BOA_NOITE3);
			}
			case DORMIR3, DORMIR4, DORMIR5 -> {
				som(j, SoundEvents.WOOL_PLACE, 0.8F, 0.7F);
				avancar(j, d.etapa == Etapa.DORMIR3 ? Etapa.FIM3 : d.etapa == Etapa.DORMIR4 ? Etapa.FIM4 : Etapa.FIM5);
			}
			case JANELA4 -> {
				abrir(m);
				som(j, SoundEvents.WOOL_BREAK, 1, 1.4F);
				falar(j, "janela4b");
				avancar(j, Etapa.RACAO4);
			}
			case RACAO4 -> {
				if (!d.fez(0)) {                                                                     // o armario some na mao dele
					d.feitos = 1;
					d.setDirty();
					m.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.WHITE_CONCRETE.defaultBlockState()), p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 60, 0.4, 0.4, 0.4, 0.02);
					m.sendParticles(ParticleTypes.CLOUD, p.getX() + 0.5, p.getY() + 0.6, p.getZ() + 0.5, 20, 0.3, 0.3, 0.3, 0.02);
					m.setBlock(p, Bairro.ap(Coisas.RACAO_CHAO, Direction.SOUTH, 0), 3);
					som(j, SoundEvents.ILLUSIONER_MIRROR_MOVE, 0.8F, 0.8F);
					falar(j, "sem_armario", "sem_armario2");
					Historia.esperar(j);
					quandoCalar(() -> Historia.contar(j));
					return;
				}
				tirar(j, p);
				som(j, SoundEvents.ITEM_PICKUP, 0.5F, 0.8F);
				mao(j, "racao");
				avancar(j, Etapa.POTE4);
			}
			case GUARDA1 -> {
				tirar(j, p);
				guardou(j, "guardou1", Etapa.CHEIRO2);
			}
			case GUARDA2 -> {
				for (int i = 0; i < SUMICOS; i++)
					if (p.equals(CAIDAS[i])) {
						tirar(j, p);
						som(j, SoundEvents.GRASS_BREAK, 0.8F, 1.2F);
						int n = Integer.bitCount(d.feitos);
						if (n + 1 == SUMICOS)
							som(j, Coisas.LEMBRANCA, 0.8F, 1.1F);
						fez(j, d, i, SUMICOS, Etapa.SUMIU, "guardou2");
						return;
					}
			}
			case GUARDA3 -> {
				tirar(j, p);
				guardou(j, "guardou3", Etapa.CHEIRO4);
			}
			case VELA -> {
				por(j, p, Coisas.BOLO, 1);
				som(j, SoundEvents.CANDLE_EXTINGUISH, 1, 0.9F);
				m.sendParticles(ParticleTypes.SMOKE, p.getX() + 0.5, p.getY() + 0.75, p.getZ() + 0.5, 12, 0.15, 0.05, 0.15, 0.01);
				lembrar(j, d, Etapa.FLASHBACK4, "vela3");
			}
			case AGUA5 -> Historia.pegarPote(j, p, Etapa.ENCHER5);
			case ENCHER5 -> Historia.encherPote(j, Etapa.POTE_AGUA5);
			case POTE_AGUA5 -> {
				Historia.porPote(j, p, Etapa.BIP);
				c.ir(new Vec3(6.6, 64, -18.5), () -> {
					c.ficar();
					Historia.virar(c, p);
					c.beber(60);
					depois(64, () -> {
						if (c.parado())
							c.seguir();
					});
				});
			}
			case BIP -> {
				for (int i = 0; i < BIPS; i++)
					if (p.equals(BIPES[i])) {
						som(j, i == 2 ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.LEVER_CLICK, 0.6F, 0.8F);
						Historia.comentar(j, "bip" + i);
						fez(j, d, i, BIPS, Etapa.DEITAR5);
						return;
					}
			}
			case DEITAR5 -> {
				som(j, SoundEvents.WOOL_PLACE, 0.8F, 0.7F);
				d.etapa = Etapa.FLASHBACK5;
				d.setDirty();
				Historia.entrar(j, false);
			}
			case BANCO6 -> {
				Historia.assento(j, Parque.ASSENTO, 180);
				d.etapa = Etapa.VELHO;
				d.setDirty();
				Historia.esperar(j);
				Historia.entrar(j, false);
			}
			default -> {
			}
		}
	}

	private static void guardou(ServerPlayer j, String fala, Etapa proxima) {
		som(j, Coisas.LEMBRANCA, 0.8F, 1.1F);
		feliz(j);
		falar(j, fala);
		avancar(j, proxima);
	}

	/** a bolinha na prainha: na ultima vez, vai parar no meio do lago */
	static boolean jogar(ServerPlayer j, Dados d) {
		if (j.getX() > -60) {
			Historia.comentar(j, "aqui_nao3");
			return false;
		}
		int n = Integer.bitCount(d.feitos);
		if (n + 1 < JOGADAS) {
			Cachorro c = Historia.lancar(j, j.getLookAngle().scale(0.8).add(0, 0.18, 0));
			c.buscar(Historia.bola, () -> {
				c.particulas(ParticleTypes.HEART, 4);
				c.latir(SoundEvents.WOLF_PANT, 1, 1.1F);
				mao(j, "bola");
				if (n == 1)
					falar(j, "jogar3");
				fez(j, d, n, JOGADAS, Etapa.ZECA);
			});
			return true;
		}
		Vec3 v = Lago.BOLA[0].subtract(j.position());
		Cachorro c = Historia.lancar(j, new Vec3(v.x / 26, 0.62, v.z / 26));
		Bola voando = Historia.bola;
		Historia.esperar(j);
		depois(32, () -> {
			voando.discard();
			bolaNaAgua(j, 0);
			soar(j, j.position().add(-6, 0, 0), SoundEvents.PLAYER_SPLASH, 0.9F, 1.2F);
			j.serverLevel().sendParticles(j, ParticleTypes.SPLASH, true, Lago.BOLA[0].x, 64, Lago.BOLA[0].z, 60, 0.3, 0.1, 0.3, 0.1);
			c.latir(SoundEvents.WOLF_WHINE, 1, 1.1F);
			fez(j, d, n, JOGADAS, Etapa.ZECA, "na_agua", "na_agua2");
		});
		return true;
	}

	static void carinho(ServerPlayer j, Dados d, Cachorro c) {
		switch (d.etapa) {
			case MANHA3 -> {
				c.pedir(false);
				feliz(j);
				avancar(j, Etapa.RACAO3);
			}
			case BOA_NOITE3 -> {
				if (!c.parado())
					return;
				feliz(j);
				falar(j, "noite3");
				avancar(j, Etapa.DORMIR3);
			}
			case MANHA4 -> {
				c.pedir(false);
				feliz(j);
				avancar(j, Etapa.JANELA4);
			}
			case SUMIU -> {
				feliz(j);
				c.particulas(ParticleTypes.HEART, 6);
				c.latir(SoundEvents.WOLF_AMBIENT, 1, 1.35F);
				falar(j, "achei", "achei2");
				avancar(j, Etapa.CHEIRO3);
			}
			case VAZIO -> {
				c.particulas(ParticleTypes.HEART, 5);
				som(j, Coisas.LEMBRANCA, 0.5F, 0.9F);
				falar(j, "nao_some", "nao_some2");
				avancar(j, Etapa.DORMIR4);
			}
			case MANHA5 -> {
				c.pedir(false);
				feliz(j);
				avancar(j, Etapa.AGUA5);
			}
			case VOLTAR5 -> {
				c.pedir(false);
				feliz(j);
				falar(j, "noite5");
				avancar(j, Etapa.DORMIR5);
			}
			default -> {
			}
		}
	}

	static void conversar(ServerPlayer j, Dados d, String quem) {
		if (d.etapa == Etapa.ZECA && quem.equals("zeca")) {
			som(j, SoundEvents.VILLAGER_AMBIENT, 0.4F, 0.75F);
			falar(j, "zeca1", "zeca2", "zeca3", "zeca4");
			avancar(j, Etapa.PECAS);
		} else if (Historia.fimFala <= agora && !d.etapa.vazio() && d.etapa.ordinal() < Etapa.MANHA6.ordinal())
			falar(j, quem + (quem.equals("zeca") ? d.etapa.depoisDe(Etapa.FLASHBACK3) ? "_oi4" : d.etapa.depoisDe(Etapa.JOGAR3) ? "_oi" : "_oi0"
					: d.etapa.depoisDe(Etapa.FLASHBACK3) ? "_oi" : "_oi3"));
	}
}
