package quemsonha;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

import com.mojang.brigadier.arguments.StringArgumentType;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.locale.Language;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import quemsonha.Rede.Alvo;

/** A historia: em que etapa esta, o que da para fazer agora e o que acontece quando se faz. Tudo o que importa fica salvo em Dados. */
public class Historia {
	/** as etapas, na ordem, com a hora do dia de cada uma; o Capitulo 2 comeca em MANHA */
	enum Etapa {
		ACORDAR(1000), RACAO(1300), POTE(1400), AGUA(1500), ENCHER(1550), POTE_AGUA(1600), CASA(2000), BOLINHA(3000), JOGAR(3500), GUIA(4200), POSTE(4800), VIZINHA(5400), ROUPAS(6200), PADARIA(7200), GATO(8200), FARO(9200), SAPATINHO(9800), FLASHBACK(6000), VOLTAR(11900), BOA_NOITE(12700), DORMIR(13200), FIM(1000),
		MANHA(1000), CAFE(1300), DIVIDIR(1500), IR_PRACA(2600), NONATO(3600), FLORES(4600), VASO(5200), LAMA(5400), BALDE(5600), BANHO(5900), FERRAMENTAS(6800), PEGA(7300), TABUA(7700), CONSERTAR(8300), SENTAR(9200), FARO2(10000), BILHETE(10300), FLASHBACK2(11300), VOLTAR2(12200), BOA_NOITE2(12700), DORMIR2(13200), FIM2(1000),
		// Capitulo 3: o lago (daqui para baixo, quem cuida das etapas e Continua)
		MANHA3(1000), RACAO3(1200), POTE3(1300), IR_LAGO(2200), JOGAR3(3200), ZECA(4000), PECAS(4800), BATER(5400), EMPURRAR(5700), EMBARCAR(5900), REMAR(6800), ILHA(8200), FARO3(8800), BOIA(9200), FLASHBACK3(9600), VOLTAR3(12000), BOA_NOITE3(12700), DORMIR3(13200), FIM3(1000),
		// Capitulo 4: o mundo some
		MANHA4(1000), JANELA4(1100), RACAO4(1200), POTE4(1400), SAIR4(1800), CHEIRO1(2400), GUARDA1(3000), CHEIRO2(3600), GUARDA2(4200), SUMIU(4800), CHEIRO3(5200), GUARDA3(5600), CHEIRO4(6000), VELA(6400), FLASHBACK4(6000), VAZIO(6000), DORMIR4(6000), FIM4(1000),
		// Capitulo 5: o hospital
		MANHA5(1000), AGUA5(1200), ENCHER5(1300), POTE_AGUA5(1400), BIP(2400), DEITAR5(3000), FLASHBACK5(6000), VOLTAR5(13000), DORMIR5(13400), FIM5(1000),
		// Capitulo 6: o ultimo passeio
		MANHA6(1000), PARQUE(10800), BANCO6(11300), VELHO(11500), FLASHBACK6(6000), FIM6(1000);

		final int hora;

		Etapa(int hora) {
			this.hora = hora;
		}

		String nome() {
			return name().toLowerCase(Locale.ROOT);
		}

		/** o cachorro vai na guia durante o passeio */
		boolean naGuia() {
			return ordinal() >= POSTE.ordinal() && ordinal() <= SAPATINHO.ordinal() || this == VOLTAR || this == IR_PRACA || this == VOLTAR2 || this == IR_LAGO || this == VOLTAR3 || this == PARQUE;
		}

		boolean filme() {
			return name().startsWith("FLASHBACK");
		}

		/** no Capitulo 4 tudo se passa na copia que some (Vazio), 800 blocos ao sul */
		boolean vazio() {
			return ordinal() >= MANHA4.ordinal() && ordinal() <= FIM4.ordinal() && !filme();
		}

		boolean continua() {
			return ordinal() > FIM2.ordinal();
		}

		boolean depoisDe(Etapa e) {
			return ordinal() > e.ordinal();
		}
	}

	/** as tarefas da casa, um bit para cada: cama, tres cortinas, dois livros, quadro, planta, duas loucas */
	static final int CAMA = 0, CORTINA = 1, LIVRO = 4, QUADRO = 6, PLANTA = 7, LOUCA = 8, TAREFAS = 10, JOGADAS = 4, JATOS = 3, PEGAS = 4, BATIDAS = 5;

	static class Dados extends SavedData {
		int versao, feitos, pelo;
		Etapa etapa = Etapa.ACORDAR;
		/** o que quem joga leva na mao ("" = nada) */
		String mao = "";

		static Dados ler(CompoundTag t, HolderLookup.Provider p) {
			Dados d = new Dados();
			d.versao = t.getInt("versao");
			d.feitos = t.getInt("feitos");
			d.pelo = t.getInt("pelo");
			d.mao = t.getString("mao");
			for (Etapa e : Etapa.values())
				if (e.nome().equals(t.getString("etapa")))
					d.etapa = e;
			return d;
		}

		@Override
		public CompoundTag save(CompoundTag t, HolderLookup.Provider p) {
			t.putInt("versao", versao);
			t.putInt("feitos", feitos);
			t.putInt("pelo", pelo);
			t.putString("mao", mao);
			t.putString("etapa", etapa.nome());
			return t;
		}

		boolean fez(int i) {
			return (feitos >> i & 1) != 0;
		}
	}

	private record Tarefa(long quando, Runnable faz) {
	}

	/** quem esta na tela diz se aquele bloco e um alvo (so para o braco nao balancar a toa) */
	public static Predicate<BlockPos> alvoNaTela = p -> false;
	/** o cachorro escolhido no menu, para o proximo jogo novo */
	public static int peloNovo;
	/** escolheu um cachorro desde que o jogo abriu: vale tambem para a historia ja comecada */
	public static boolean escolheuPelo;
	private static final List<Tarefa> DEPOIS = new ArrayList<>();
	static long agora, enche;
	/** ate quando a conversa que ja comecou vai durar */
	static long fimFala;
	/** o objetivo ja esta na tela; enquanto se conversa, ele espera e nada da historia responde */
	static boolean pronta;
	static Cachorro cachorro;
	static Bola bola;

	static Dados dados(MinecraftServer s) {
		return s.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Dados::new, Dados::ler, null), "quemsonha");
	}

	static void registrar() {
		ServerLifecycleEvents.SERVER_STARTED.register(Historia::comecou);
		ServerPlayConnectionEvents.JOIN.register((c, r, s) -> {
			if (QuemSonha.aqui(c.player.level()))
				depois(5, () -> chegou(c.player));
		});
		ServerTickEvents.END_SERVER_TICK.register(Historia::tique);
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((e, d, q) -> !QuemSonha.aqui(e.level()));
		AttackBlockCallback.EVENT.register((j, m, h, p, d) -> QuemSonha.aqui(m) && !j.isCreative() ? InteractionResult.FAIL : InteractionResult.PASS);
		AttackEntityCallback.EVENT.register((j, m, h, e, r) -> QuemSonha.aqui(m) && !j.isCreative() ? InteractionResult.FAIL : InteractionResult.PASS);
		UseEntityCallback.EVENT.register((j, m, h, e, r) -> QuemSonha.aqui(m) && e.getType() == Coisas.GATO ? carinhoGato(j, e, h) : InteractionResult.PASS);
		UseEntityCallback.EVENT.register((j, m, h, e, r) -> QuemSonha.aqui(m) && e instanceof Boat && !(h == InteractionHand.MAIN_HAND && (m.isClientSide || dados(m.getServer()).etapa == Etapa.EMBARCAR && pronta)) ? InteractionResult.FAIL : InteractionResult.PASS);
		UseBlockCallback.EVENT.register((j, m, h, r) -> {
			if (!QuemSonha.aqui(m) || j.isSpectator() || j.isCreative() && j.isShiftKeyDown())
				return InteractionResult.PASS;
			BlockPos p = r.getBlockPos();
			if (h != InteractionHand.MAIN_HAND)
				return m.getBlockState(p).getBlock() instanceof DoorBlock ? InteractionResult.PASS : InteractionResult.FAIL;
			if (m.isClientSide ? alvoNaTela.test(p) : j instanceof ServerPlayer s && usar(s, Bairro.principal(p)))
				return InteractionResult.SUCCESS;
			return m.getBlockState(p).getBlock() instanceof DoorBlock || j.getMainHandItem().is(Coisas.I_BOLA) || j.isCreative() ? InteractionResult.PASS : InteractionResult.FAIL;
		});
		CommandRegistrationCallback.EVENT.register((d, r, a) -> d.register(Commands.literal("sonho").then(Commands.literal("etapa").then(Commands.argument("nome", StringArgumentType.word())
				.suggests((c, b) -> SharedSuggestionProvider.suggest(java.util.Arrays.stream(Etapa.values()).map(Etapa::nome), b)).executes(c -> {
					ServerPlayer j = c.getSource().getPlayerOrException();
					for (Etapa e : Etapa.values())
						if (QuemSonha.aqui(j.level()) && e.nome().equals(StringArgumentType.getString(c, "nome"))) {
							pular(j, e);
							return 1;
						}
					return 0;
				})))));
		// para testar: /dia 1 ate /dia 6 comeca aquele dia; /dia final vai para o fim da historia
		CommandRegistrationCallback.EVENT.register((d, r, a) -> d.register(Commands.literal("dia").then(Commands.argument("qual", StringArgumentType.word())
				.suggests((c, b) -> SharedSuggestionProvider.suggest(new String[] { "1", "2", "3", "4", "5", "6", "final" }, b)).executes(c -> {
					ServerPlayer j = c.getSource().getPlayerOrException();
					Etapa e = switch (StringArgumentType.getString(c, "qual")) {
						case "1" -> Etapa.ACORDAR;
						case "2" -> Etapa.MANHA;
						case "3" -> Etapa.MANHA3;
						case "4" -> Etapa.MANHA4;
						case "5" -> Etapa.MANHA5;
						case "6" -> Etapa.MANHA6;
						case "final" -> Etapa.FLASHBACK6;
						default -> null;
					};
					if (e == null || !QuemSonha.aqui(j.level()))
						return 0;
					if (j.gameMode.getGameModeForPlayer() != GameType.CREATIVE)
						j.setGameMode(GameType.ADVENTURE);
					Rede.avisar(j, "tela:some");
					pular(j, e);
					return 1;
				}))));
	}

	static void comecou(MinecraftServer s) {
		DEPOIS.clear();
		enche = fimFala = 0;
		pronta = false;
		cachorro = null;
		bola = null;
		ServerLevel m = s.overworld();
		if (!QuemSonha.aqui(m))
			return;
		GameRules g = m.getGameRules();
		for (var r : List.of(GameRules.RULE_DAYLIGHT, GameRules.RULE_WEATHER_CYCLE, GameRules.RULE_DOMOBSPAWNING, GameRules.RULE_DOINSOMNIA, GameRules.RULE_DO_PATROL_SPAWNING, GameRules.RULE_DO_TRADER_SPAWNING, GameRules.RULE_ANNOUNCE_ADVANCEMENTS))
			g.getRule(r).set(false, s);
		g.getRule(GameRules.RULE_RANDOMTICKING).set(0, s);
		g.getRule(GameRules.RULE_KEEPINVENTORY).set(true, s);
		m.setDefaultSpawnPos(BlockPos.containing(Bairro.ACORDA), 180);
		Dados d = dados(s);
		if (escolheuPelo && d.pelo != peloNovo) {
			d.pelo = peloNovo;
			d.setDirty();
		}
		if (d.versao < Bairro.VERSAO) {
			int era = d.versao;
			d.versao = Bairro.VERSAO;
			d.setDirty();
			if (era == 0) {
				d.pelo = peloNovo;
				Bairro.construir(m);
			}
			else
				Bairro.atualizar(m, era, d.mao.equals("jarra_cheia"));
		}
	}

	// ---- ferramentas

	static void depois(int tiques, Runnable r) {
		DEPOIS.add(new Tarefa(agora + tiques, r));
	}

	private static String ultima = "";

	/** comentario sobre o que acabou de acontecer: sai na hora, no lugar da fala que estava na tela (senao chega atrasado) */
	static void comentar(ServerPlayer j, String chave) {
		if (fimFala > agora) {
			if (chave.equals(ultima))
				return;
			Rede.avisar(j, "cala:falas");
			fimFala = agora;
		}
		falar(j, chave);
	}

	static void falar(ServerPlayer j, String... chaves) {
		for (String c : chaves) {
			ultima = c;
			Rede.avisar(j, "fala:" + c);
			fimFala = Math.max(agora, fimFala) + dura(c) + 1;
		}
	}

	/** faz quando ninguem mais estiver falando (se ja esta calado, faz na hora) */
	static void quandoCalar(Runnable r) {
		if (fimFala <= agora)
			r.run();
		else
			depois((int) (fimFala - agora) + 6, () -> quandoCalar(r));
	}

	/** faz quando a pessoa chegar perto do cachorro */
	static void quandoPerto(ServerPlayer j, Cachorro c, Runnable r) {
		if (c.distanceTo(j) < 7)
			r.run();
		else
			depois(5, () -> quandoPerto(j, c, r));
	}

	/** tira o objetivo da tela ate a conversa acabar */
	static void esperar(ServerPlayer j) {
		pronta = false;
		Rede.mandar(j, new Rede.Estado(dados(j.server).etapa.nome(), 0, -1, List.of(), ""));
	}

	/** quantos tiques uma fala fica na tela: as compridas ficam mais */
	public static int dura(String chave) {
		return 45 + (int) (Language.getInstance().getOrDefault("fala.quemsonha." + chave).length() * 1.35);
	}

	static void som(ServerPlayer j, SoundEvent s, float volume, float tom) {
		j.serverLevel().playSound(null, j.getX(), j.getY(), j.getZ(), s, SoundSource.PLAYERS, volume, tom);
	}

	/** o barulhinho bom de tarefa feita */
	static void feliz(ServerPlayer j) {
		som(j, SoundEvents.AMETHYST_BLOCK_CHIME, 0.9F, 1.2F);
		som(j, SoundEvents.NOTE_BLOCK_BELL.value(), 0.35F, 1.5F);
	}

	static void por(ServerPlayer j, BlockPos p, Block b, int n) {
		BlockState s = j.serverLevel().getBlockState(p);
		if (s.is(b))
			j.serverLevel().setBlock(p, s.setValue(Aparelho.N, n), 3);
	}

	static void tirar(ServerPlayer j, BlockPos p) {
		j.serverLevel().setBlock(p, Blocks.AIR.defaultBlockState(), 3);
	}

	static void mao(ServerPlayer j, String o) {
		Dados d = dados(j.server);
		d.mao = o;
		d.setDirty();
		segurar(j, d);
	}

	/** o item da historia esta sempre na mao; se sumir, volta */
	static void segurar(ServerPlayer j, Dados d) {
		ItemStack p = Coisas.pilha(d.mao);
		var inv = j.getInventory();
		if (p.isEmpty() ? inv.isEmpty() : ItemStack.isSameItemSameComponents(inv.getItem(0), p))
			return;
		inv.clearContent();
		inv.setItem(0, p);
	}

	static Cachorro cachorro(ServerPlayer j) {
		if (cachorro == null || cachorro.isRemoved() || cachorro.level() != j.level()) {
			ServerLevel m = j.serverLevel();
			m.getEntities(Coisas.CACHORRO, c -> true).forEach(Entity::discard);
			cachorro = new Cachorro(Coisas.CACHORRO, m);
			cachorro.vestir(dados(j.server).pelo);
			Vec3 v = dados(j.server).etapa == Etapa.ACORDAR || dados(j.server).etapa.name().startsWith("MANHA") ? casa(j, Bairro.CACHORRO_CAMA) : j.position();
			cachorro.moveTo(v.x, v.y, v.z, 180, 0);
			m.addFreshEntity(cachorro);
		}
		return cachorro;
	}

	/** o mesmo lugar da casa, na copia em que a historia estiver */
	static Vec3 casa(ServerPlayer j, Vec3 v) {
		return dados(j.server).etapa.vazio() ? v.add(0, Vazio.DY, Vazio.DZ) : v;
	}

	/** os vizinhos e o gato nao sao salvos: voltam sempre que alguem entra */
	static void gente(ServerLevel m) {
		m.getEntities(Coisas.PESSOA, p -> true).forEach(Entity::discard);
		Pessoa l = new Pessoa(m, "lurdes", Pessoa.MAOS), a = new Pessoa(m, "antonio", Pessoa.PARADA), n = new Pessoa(m, "nonato", Pessoa.MAOS);
		n.moveTo(Praca.NONATO.x, Praca.NONATO.y, Praca.NONATO.z, 0, 0);
		m.addFreshEntity(n);
		l.moveTo(Bairro.LURDES.x, Bairro.LURDES.y, Bairro.LURDES.z, 0, 0);
		a.moveTo(Bairro.ANTONIO.x, Bairro.ANTONIO.y, Bairro.ANTONIO.z, 180, 0);
		m.addFreshEntity(l);
		m.addFreshEntity(a);
		Continua.gente(m, l, a, n);
		m.getEntities(Coisas.GATO, c -> true).forEach(Entity::discard);
		Cat c = new Cat(Coisas.GATO, m);
		c.moveTo(Bairro.GATO.x, Bairro.GATO.y, Bairro.GATO.z, 180, 0);
		c.setYBodyRot(180);                                                                  // sem isso o corpo e a cabeca ficam para as folhas
		c.setYHeadRot(180);
		c.setNoAi(true);
		c.setInvulnerable(true);
		c.setInSittingPose(true);
		m.addFreshEntity(c);
	}

	// ---- o tempo passando

	static void tique(MinecraftServer s) {
		agora++;
		ServerLevel m = s.overworld();
		if (!QuemSonha.aqui(m))
			return;
		for (Tarefa t : List.copyOf(DEPOIS))
			if (t.quando <= agora && DEPOIS.remove(t))
				t.faz.run();
		if (s.getPlayerList().getPlayers().isEmpty())
			return;
		ServerPlayer j = s.getPlayerList().getPlayers().get(0);
		Dados d = dados(s);
		long hora = m.getDayTime(), quer = d.etapa.hora;                                    // o sol anda aos poucos ate a hora da etapa
		if (hora < quer)
			m.setDayTime(Math.min(quer, hora + (d.etapa == Etapa.PARQUE ? 6 : 2)));
		if (d.etapa == Etapa.PEGA && pronta && agora % 4 == 0)
			pega(j, d);
		if (d.etapa.continua())
			Continua.tique(j, d);
		if (agora % 20 != 0)
			return;
		j.getFoodData().setFoodLevel(20);
		segurar(j, d);
		m.getEntities(EntityType.ITEM, i -> true).forEach(ItemEntity::discard);
		if (d.etapa.filme())
			return;
		procurar(j, d);
		Cachorro c = cachorro(j);
		if (d.etapa.naGuia() && !c.isLeashed() && c.distanceTo(j) < 6)
			c.setLeashedTo(j, true);
		else if (!d.etapa.naGuia() && c.isLeashed())
			c.dropLeash(true, false);
	}

	/** o cachorro esta mesmo no mundo? se o jogo o perdeu (o pedaco onde ele estava descarregou), ele volta; de manha, volta para a caminha */
	private static void procurar(ServerPlayer j, Dados d) {
		ServerLevel m = j.serverLevel();
		Cachorro c = cachorro;
		if (c == null || c.level() != m || !m.isPositionEntityTicking(j.blockPosition()))
			return;
		boolean manha = d.etapa == Etapa.ACORDAR || d.etapa.name().startsWith("MANHA"), ali = !c.isRemoved() && m.isPositionEntityTicking(c.blockPosition());
		Vec3 cama = casa(j, Bairro.CACHORRO_CAMA);
		if (c.isRemoved() || m.getEntity(c.getUUID()) != c || manha && pronta && c.position().distanceTo(cama) > 1.5) {
			org.slf4j.LoggerFactory.getLogger("quemsonha").info("O cachorro tinha se perdido em {}: {}", d.etapa, c.position());
			c.renascer(m, manha ? cama : ali ? c.position() : j.position());
			if (!manha && !ali && pronta)
				entrar(j, true);
		}
	}

	static void chegou(ServerPlayer j) {
		if (j.hasDisconnected())
			return;
		if (j.gameMode.getGameModeForPlayer() == GameType.SURVIVAL || j.gameMode.getGameModeForPlayer() == GameType.SPECTATOR)
			j.setGameMode(GameType.ADVENTURE);
		Rede.avisar(j, "cao:" + dados(j.server).pelo);
		gente(j.serverLevel());
		j.serverLevel().getEntities(EntityType.ARMOR_STAND, a -> true).forEach(Entity::discard);
		entrar(j, true);
	}

	static void avancar(ServerPlayer j, Etapa e) {
		Dados d = dados(j.server);
		d.etapa = e;
		d.feitos = 0;
		d.setDirty();
		esperar(j);
		quandoCalar(() -> {
			if (dados(j.server).etapa == e)
				entrar(j, false);
		});
	}

	/** para testar: poe tudo no lugar como se a pessoa tivesse chegado ate ali */
	static void pular(ServerPlayer j, Etapa e) {
		DEPOIS.clear();
		fimFala = 0;
		Rede.avisar(j, "calar");
		Continua.devolver(j);
		Dados d = dados(j.server);
		d.mao = switch (e) {
			case POTE -> "racao";
			case POTE_AGUA, POTE_AGUA5 -> "pote_cheio";
			case JOGAR -> "bola";
			case GATO, FARO, SAPATINHO, VOLTAR -> "pao";
			case FLASHBACK -> "sapatinho";
			case DIVIDIR -> "paozinho";
			case VASO -> "flores";
			case BANHO -> "balde";
			case PEGA, TABUA -> "martelo";
			case CONSERTAR -> "tabua";
			case FLASHBACK2, VOLTAR2 -> "bilhete";
			case ENCHER, ENCHER5 -> "pote_vazio";
			case POTE3, POTE4 -> "racao";
			case JOGAR3 -> "bola";
			case BATER -> "martelo";
			case FLASHBACK3, VOLTAR3 -> "boia";
			default -> "";
		};
		ServerLevel m = j.serverLevel();
		boolean depois = e.ordinal() > Etapa.CASA.ordinal();
		Bairro.construir(m);
		enche = 0;
		if (d.mao.startsWith("pote_"))
			por(j, Bairro.POTE_AGUA, Coisas.POTE_AGUA, 2);
		if (depois)
			for (int i = 0; i < TAREFAS; i++)
				pronta(j, i);
		if (e.ordinal() > Etapa.BOLINHA.ordinal())
			tirar(j, Bairro.BOLA);
		if (e.depoisDe(Etapa.GUIA) && !e.depoisDe(Etapa.VOLTAR) || e.depoisDe(Etapa.FIM) && !e.depoisDe(Etapa.VOLTAR2))
			por(j, Bairro.GANCHO, Coisas.GANCHO, 0);
		if (e.depoisDe(Etapa.VOLTAR) && !e.depoisDe(Etapa.DIVIDIR))
			m.setBlock(Bairro.MESA.above(), Coisas.PAO_MESA.defaultBlockState(), 3);
		if (e.ordinal() > Etapa.ROUPAS.ordinal())
			for (int i = 0; i < 3; i++) {
				tirar(j, Bairro.ROUPAS[i]);
				por(j, Bairro.VARAL.offset(i - 1, 0, 0), Coisas.VARAL, i + 1);
			}
		if (e.ordinal() > Etapa.SAPATINHO.ordinal())
			tirar(j, Bairro.SAPATINHO);
		if (e.depoisDe(Etapa.FIM))
			Praca.abrir(m);
		if (e.depoisDe(Etapa.FLORES))
			for (BlockPos p : Praca.FLORES)
				tirar(j, p);
		if (e.depoisDe(Etapa.VASO))
			por(j, Praca.VASO, Coisas.VASO, 1);
		if (e == Etapa.BANHO)
			tirar(j, Praca.BALDE);
		if (e.depoisDe(Etapa.FERRAMENTAS))
			tirar(j, Praca.FERRAMENTAS);
		if (e.depoisDe(Etapa.CONSERTAR))
			por(j, Praca.BANCO, Coisas.BANCO_A, 2);
		if (e.depoisDe(Etapa.BILHETE))
			tirar(j, Praca.BILHETE);
		if (e.depoisDe(Etapa.VOLTAR2))
			por(j, Bairro.QUADRO, Coisas.QUADRO, 2);
		if (e.continua())
			Continua.pular(j, e);
		levantar(j);
		Vec3 v = switch (e) {
			case IR_PRACA -> new Vec3(0.5, 64, -7);
			case NONATO -> Praca.CHEGADA;
			case FLORES, VASO, LAMA, BALDE, BANHO, FERRAMENTAS, PEGA, TABUA, CONSERTAR, SENTAR, FARO2, FLASHBACK2, VOLTAR2 -> Praca.FRENTE;
			case BILHETE -> Praca.PLATAFORMA;
			case POSTE -> new Vec3(0.5, 64, -7);
			case VIZINHA -> new Vec3(5, 64, -2);
			case ROUPAS -> Bairro.LURDES_PERTO;
			case PADARIA -> new Vec3(-10, 64, 3);
			case GATO -> Bairro.PADARIA;
			case FARO -> Bairro.GATO_PERTO.add(2, 0, 0);
			case SAPATINHO, VOLTAR -> Bairro.VOLTA;
			default -> e.continua() ? Continua.lugar(e) : Bairro.ACORDA;
		};
		j.teleportTo(v.x, v.y, v.z);
		if (cachorro != null)
			cachorro.discard();
		cachorro = null;
		m.setDayTime(e.hora);
		avancar(j, e);
	}

	/** comeca uma etapa; de novo = a pessoa saiu do jogo no meio dela e voltou */
	static void entrar(ServerPlayer j, boolean deNovo) {
		Dados d = dados(j.server);
		ServerLevel m = j.serverLevel();
		segurar(j, d);
		if (d.etapa == Etapa.SENTAR)                                                         // quem saiu do jogo sentado senta de novo
			d.feitos = 0;
		Etapa e = d.etapa;
		if (e.filme())
			contar(j);
		else
			esperar(j);
		Continua.ambiente(j, e);
		if (!e.filme() && !e.vazio() && j.getZ() > 200) {
			Vec3 v = e.continua() ? Continua.lugar(e) : d.etapa.depoisDe(Etapa.FIM) ? Praca.FRENTE : Bairro.VOLTA;
			j.teleportTo(v.x, v.y, v.z);
		}
		if (d.etapa.filme()) {
			String qual = switch (e) {
				case FLASHBACK2 -> "trem";
				case FLASHBACK3 -> "lago";
				case FLASHBACK4 -> "festa";
				case FLASHBACK5 -> "hospital";
				case FLASHBACK6 -> "adeus";
				default -> "bebe";
			};
			Vec3 v = switch (e) {
				case FLASHBACK2 -> Praca.SALA;
				case FLASHBACK3 -> Lago.SALA;
				case FLASHBACK5, FLASHBACK6 -> Hospital.SALA;
				default -> Bairro.SOTAO;
			};
			Rede.avisar(j, "tela:some");
			depois(deNovo ? 5 : 35, () -> {
				Continua.devolver(j);
				levantar(j);
				j.teleportTo(m, v.x, v.y, v.z, 0, 0);
				m.setDayTime(e.hora);
				Rede.avisar(j, "filme:" + qual);
			});
			depois(3400, () -> pediu(j, "viu"));                                              // se a tela nunca responder, a historia segue
			return;
		}
		Cachorro c = cachorro(j);
		if (e.continua()) {
			Continua.entrar(j, d, c, deNovo);
			if (d.etapa == e && !e.name().startsWith("MANHA") && e != Etapa.VELHO)
				objetivo(j, e);
			return;
		}
		switch (d.etapa) {
			case ACORDAR -> {
				Rede.avisar(j, "tela:capitulo1");
				acordar(j, c, () -> {
					c.latir(SoundEvents.WOLF_AMBIENT, 0.9F, 1.15F);
					falar(j, "bomdia");
				});
			}
			case RACAO -> {
				por(j, Bairro.ARMARIO, Coisas.ARMARIO, d.fez(0) ? 1 : 0);
				falar(j, "racao");
			}
			case CASA -> {
				if (!deNovo)
					falar(j, "bagunca");
			}
			case BOLINHA -> {
				c.ir(Vec3.atBottomCenterOf(Bairro.BOLA.offset(1, 0, 1)), () -> {
					c.ficar();
					c.pedir(true);
					c.latir(SoundEvents.WOLF_AMBIENT, 1, 1.2F);
				});
				falar(j, "bolinha");
			}
			case JOGAR -> {
				c.seguir();
				if (d.mao.isEmpty())
					mao(j, "bola");
			}
			case GUIA -> falar(j, "guia");
			case POSTE -> c.guiar(List.of(new Vec3(0.5, 64, -8), new Vec3(0.5, 64, -2.5), Bairro.POSTE), () -> {
				c.cheirar(70);
				falar(j, "poste");
				avancar(j, Etapa.VIZINHA);
			});
			case VIZINHA -> c.guiar(List.of(new Vec3(-8, 64, -1.5), Bairro.LURDES_PERTO), c::ficar);
			case ROUPAS -> c.seguir();
			case PADARIA -> {
				if (!d.mao.isEmpty())                                                       // saiu do jogo no meio da conversa: ela recomeca
					mao(j, "");
				c.guiar(List.of(new Vec3(-6, 64, 3.5), new Vec3(10, 64, 4.5), Bairro.PADARIA), c::ficar);
			}
			case GATO -> c.guiar(List.of(Bairro.GATO_PERTO), () -> {
				c.ficar();
				for (int i = 0; i < 3; i++)
					depois(10 + i * 14, () -> c.latir(SoundEvents.WOLF_AMBIENT, 1, 1.05F));
				depois(56, () -> som(j, SoundEvents.CAT_HISS, 0.9F, 1));
				depois(75, () -> {
					falar(j, "gato", "gato2");
					depois(dura("gato") - 10, () -> c.cheirar(dura("gato2")));                // ele ja esta farejando quando a pessoa pergunta
					avancar(j, Etapa.FARO);
				});
			});
			case FARO -> {
				c.cheirar(70);
				depois(75, () -> {
					c.latir(SoundEvents.WOLF_GROWL, 0.5F, 1.5F);
					c.latir(SoundEvents.WOLF_AMBIENT, 1, 0.9F);
					som(j, Coisas.LEMBRANCA, 0.5F, 1);
					falar(j, "faro");
					c.guiar(Bairro.FARO, () -> {
						c.ficar();
						c.cheirar(60);
						som(j, Coisas.LEMBRANCA, 0.7F, 1);
						avancar(j, Etapa.SAPATINHO);
					});
				});
			}
			case SAPATINHO -> falar(j, "achou");
			case VOLTAR -> {
				Rede.avisar(j, "tela:volta");
				if (!deNovo) {
					j.teleportTo(m, Bairro.VOLTA.x, Bairro.VOLTA.y, Bairro.VOLTA.z, 180, 20);
					m.setDayTime(d.etapa.hora);
					depois(20, () -> gente(m));
				}
				mao(j, "pao");
				c.seguir();                                                                 // ele tinha ficado parado onde achou o sapatinho
				depois(50, () -> c.latir(SoundEvents.WOLF_WHINE, 0.8F, 1));
				depois(70, () -> falar(j, "volta", "volta2"));
			}
			case BOA_NOITE, BOA_NOITE2 -> {
				por(j, Bairro.GANCHO, Coisas.GANCHO, 1);                                     // em casa: a guia volta para o gancho
				paraCaminha(j, c);
				if (!deNovo)
					falar(j, d.etapa == Etapa.BOA_NOITE ? "caminha" : "caminha2");
			}
			case DORMIR, DORMIR2 -> {
				paraCaminha(j, c);
				if (d.etapa == Etapa.DORMIR)
					falar(j, "dormir");
			}
			case FIM -> {
				if (!deNovo) {
					Rede.avisar(j, "tela:fim1");
					depois(60, () -> {
						m.setDayTime(1000);
						j.teleportTo(m, Bairro.ACORDA.x, Bairro.ACORDA.y, Bairro.ACORDA.z, 0, 15);
					});
				}
				depois(deNovo ? 5 : 130, () -> avancar(j, Etapa.MANHA));                       // outro dia
			}
			case MANHA -> {
				Rede.avisar(j, "tela:capitulo2");
				Praca.abrir(m);
				por(j, Bairro.GANCHO, Coisas.GANCHO, 0);
				acordar(j, c, () -> {
					c.latir(SoundEvents.WOLF_WHINE, 0.7F, 1.3F);
					falar(j, "manha", "manha2");
				});
				c.naBoca(Coisas.GUIA_BOCA);
			}
			case CAFE -> {
				if (!m.getBlockState(Bairro.MESA.above()).is(Coisas.PAO_MESA))                 // o alvo e o proprio pao: ele tem que estar la
					m.setBlock(Bairro.MESA.above(), Coisas.PAO_MESA.defaultBlockState(), 3);
				c.seguir();
				falar(j, "cafe");
			}
			case DIVIDIR -> {
				por(j, Bairro.MESA.above(), Coisas.PAO_MESA, 1);
				if (d.mao.isEmpty())                                                         // saiu do jogo logo depois de dar o pao
					mao(j, "paozinho");
				c.pedir(true);
				c.seguir();
			}
			case IR_PRACA -> {
				tirar(j, Bairro.MESA.above());                                                // comeram: a cesta foi embora da mesa
				c.levar(Praca.CAMINHO, () -> {
					c.ficar();
					avancar(j, Etapa.NONATO);
				});
				falar(j, "ir_praca");
			}
			case NONATO -> {
				if (!deNovo)
					falar(j, "praca", "praca2");
				c.guiar(List.of(new Vec3(73, 64, 0), Praca.NONATO_PERTO), c::ficar);
			}
			case FLORES, VASO, FERRAMENTAS -> c.seguir();
			case LAMA -> c.ir(Praca.LAMA, () -> {
				c.ficar();
				c.setInSittingPose(true);
				for (int i = 0; i < 6; i++) {
					int k = i;
					depois(1 + i * 9, () -> {
						c.sujar(Math.min(3, 1 + k / 2));
						som(j, SoundEvents.MUD_PLACE, 0.4F, 1);
						c.latir(SoundEvents.MUD_FALL, 1, 1.1F);
						c.particulas(new BlockParticleOption(ParticleTypes.BLOCK, Blocks.MUD.defaultBlockState()), 14);
					});
				}
				depois(60, () -> quandoPerto(j, c, () -> {
					c.latir(SoundEvents.WOLF_AMBIENT, 1, 1.3F);
					falar(j, "lama", "lama2");
					avancar(j, Etapa.BALDE);
				}));
			});
			case BALDE, BANHO -> {
				if (d.etapa == Etapa.BANHO)
					mao(j, "balde");
				c.sujar(3 - Math.min(3, d.feitos == 0 ? 0 : Integer.bitCount(d.feitos)));
				c.ir(Praca.LAVAR, () -> {
					c.ficar();
					c.setInSittingPose(true);
				});
			}
			case PEGA -> {
				c.ir(Praca.FUGA.get(Integer.bitCount(d.feitos) % PEGAS), c::provocar);
				c.naBoca(Coisas.TABUA);
				if (d.feitos == 0)                                                           // so quando ele sai correndo
					depois(12, () -> comentar(j, "pega2"));
			}
			case TABUA -> {
				c.ficar();
				c.setInSittingPose(true);
				c.naBoca(Coisas.TABUA);
				c.pedir(true);
			}
			case CONSERTAR -> c.seguir();
			case SENTAR -> {
				c.seguir();
				falar(j, "banco_pronto");
			}
			case FARO2 -> {
				c.cheirar(70);
				depois(75, () -> {
					c.latir(SoundEvents.WOLF_GROWL, 0.5F, 1.5F);
					c.latir(SoundEvents.WOLF_AMBIENT, 1, 0.9F);
					som(j, Coisas.LEMBRANCA, 0.5F, 1);
					levantar(j);
					falar(j, "faro2");
					c.guiar(Praca.FARO, () -> {
						c.ficar();
						c.cheirar(60);
						som(j, Coisas.LEMBRANCA, 0.7F, 1);
						avancar(j, Etapa.BILHETE);
					});
				});
			}
			case BILHETE -> falar(j, "achou2");
			case VOLTAR2 -> {
				Rede.avisar(j, "tela:volta");
				if (!deNovo) {
					j.teleportTo(m, Praca.FRENTE.x, Praca.FRENTE.y, Praca.FRENTE.z, 180, 12);
					m.setDayTime(d.etapa.hora);
					depois(20, () -> gente(m));
				}
				mao(j, "bilhete");
				c.seguir();
				depois(60, () -> falar(j, "volta_praca", "volta_praca2", "volta_praca3"));
			}
			case FIM2 -> {
				if (!deNovo) {
					Rede.avisar(j, "tela:fim2");
					depois(60, () -> {
						m.setDayTime(1000);
						j.teleportTo(m, Bairro.ACORDA.x, Bairro.ACORDA.y, Bairro.ACORDA.z, 0, 15);
					});
				}
				depois(deNovo ? 5 : 130, () -> avancar(j, Etapa.MANHA3));
			}
			default -> {
			}
		}
		if (d.etapa == e && e != Etapa.ACORDAR && e != Etapa.MANHA)                           // nessas duas, so depois da primeira fala do dia
			objetivo(j, e);
	}

	/** hora de dormir: ele vai sozinho para a caminha e espera o carinho */
	static void paraCaminha(ServerPlayer j, Cachorro c) {
		c.ir(casa(j, Bairro.CACHORRO_CAMA), () -> {
			Vec3 v = casa(j, Bairro.CACHORRO_CAMA);                                                      // bem no meio dela, olhando para a cama de quem joga
			c.moveTo(v.x, v.y + 0.17, v.z, 180, 0);
			c.setYBodyRot(180);
			c.setYHeadRot(180);
			c.ficar();
			c.setInSittingPose(true);
		});
	}

	static void objetivo(ServerPlayer j, Etapa e) {
		quandoCalar(() -> {
			if (dados(j.server).etapa == e)
				contar(j);
		});
	}

	/** os dois acordam juntos: ele deitado ao pe da cama, a pessoa ja olhando para ele; quando a tela clareia, ele se levanta e vem a primeira fala */
	static void acordar(ServerPlayer j, Cachorro c, Runnable fala) {
		ServerLevel m = j.serverLevel();
		m.setDayTime(1000);
		Vec3 cama = casa(j, Bairro.CACHORRO_CAMA), eu = casa(j, Bairro.ACORDA);
		c.moveTo(cama.x, cama.y, cama.z, 180, 0);                                               // o dia pode ter acabado longe de casa, e ele junto
		c.ficar();
		c.pedir(true);
		c.setInSittingPose(true);
		Vec3 d = c.position().add(0, 0.6, 0).subtract(eu.add(0, 1.62, 0));
		float giro = (float) Math.toDegrees(Math.atan2(d.z, d.x)) - 90, inclina = (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance()));
		Runnable olhar = () -> j.teleportTo(m, eu.x, eu.y, eu.z, giro, inclina);
		olhar.run();
		depois(80, olhar);                                                                  // ainda no escuro: quem mexeu o mouse volta a olhar para ele
		depois(60, () -> c.renascer(m, cama));                                              // ainda no escuro: garante que ele aparece na tela
		depois(118, () -> c.setInSittingPose(false));
		depois(124, () -> {
			Etapa e = dados(j.server).etapa;
			fala.run();
			if (dados(j.server).etapa == e)                                                 // ao acordar a tarefa vem na hora, junto com a fala: o carinho ja vale
				contar(j);
		});
	}

	/** conta para a tela o objetivo e onde mexer */
	static void contar(ServerPlayer j) {
		pronta = true;
		Dados d = dados(j.server);
		int total = switch (d.etapa) {
			case CASA -> TAREFAS;
			case JOGAR -> JOGADAS;
			case ROUPAS -> 3;
			case FLORES -> Praca.FLORES.length;
			case BANHO -> JATOS;
			case PEGA -> PEGAS;
			case CONSERTAR -> BATIDAS;
			default -> d.etapa.continua() ? Continua.total(d.etapa) : 0;
		};
		String quem = switch (d.etapa) {
			case ACORDAR, BOA_NOITE, BOA_NOITE2, MANHA, DIVIDIR, BANHO, TABUA -> "cachorro";
			case NONATO -> "nonato";
			case VIZINHA -> "lurdes";
			case PADARIA -> "antonio";
			default -> d.etapa.continua() ? Continua.quem(d.etapa) : "";
		};
		Rede.mandar(j, new Rede.Estado(d.etapa.nome(), Integer.bitCount(d.feitos), total, alvos(d), quem));
	}

	static List<Alvo> alvos(Dados d) {
		List<Alvo> l = new ArrayList<>();
		switch (d.etapa) {
			case RACAO -> l.add(new Alvo(Bairro.ARMARIO, d.fez(0) ? "racao" : "armario"));
			case POTE -> l.add(new Alvo(Bairro.POTE_COMIDA, "pote"));
			case AGUA -> l.add(new Alvo(Bairro.POTE_AGUA, "pegar_pote"));
			case ENCHER -> l.add(new Alvo(Bairro.PIA, "encher_pote"));
			case POTE_AGUA -> l.add(new Alvo(Bairro.POTE_AGUA, "pote_agua"));
			case CASA -> {
				switch (d.mao) {
					case "livro" -> l.add(new Alvo(Bairro.ESTANTE, "guardar_livro"));
					case "louca" -> l.add(new Alvo(Bairro.PIA, "lavar"));
					case "jarra" -> l.add(new Alvo(Bairro.PIA, "jarra"));
					case "jarra_cheia" -> l.add(new Alvo(Bairro.PLANTA, "regar"));
					case "jarra_vazia" -> l.add(new Alvo(Bairro.JARRA, "guardar_jarra"));
					default -> {
						if (!d.fez(CAMA))
							l.add(new Alvo(Bairro.CAMA, "cama"));
						for (int i = 0; i < 3; i++)
							if (!d.fez(CORTINA + i))
								l.add(new Alvo(Bairro.CORTINAS[i], "cortina"));
						for (int i = 0; i < 2; i++) {
							if (!d.fez(LIVRO + i))
								l.add(new Alvo(Bairro.LIVROS[i], "livro"));
							if (!d.fez(LOUCA + i))
								l.add(new Alvo(Bairro.LOUCAS[i], "louca"));
						}
						if (!d.fez(QUADRO))
							l.add(new Alvo(Bairro.QUADRO, "quadro"));
						if (!d.fez(PLANTA))
							l.add(new Alvo(Bairro.JARRA, "jarra_planta"));
					}
				}
			}
			case BOLINHA -> l.add(new Alvo(Bairro.BOLA, "bolinha"));
			case GUIA -> l.add(new Alvo(Bairro.GANCHO, "guia"));
			case ROUPAS -> {
				if (d.mao.startsWith("roupa"))
					l.add(new Alvo(Bairro.VARAL, "varal"));
				else
					for (int i = 0; i < 3; i++)
						if (!d.fez(i))
							l.add(new Alvo(Bairro.ROUPAS[i], "roupa"));
			}
			case SAPATINHO -> l.add(new Alvo(Bairro.SAPATINHO, "sapatinho"));
			case VOLTAR -> l.add(new Alvo(Bairro.MESA, "pao"));
			case DORMIR, DORMIR2 -> l.add(new Alvo(Bairro.CAMA, "deitar"));
			case CAFE -> l.add(new Alvo(Bairro.MESA.above(), "cafe"));
			case FLORES -> {
				for (int i = 0; i < Praca.FLORES.length; i++)
					if (!d.fez(i))
						l.add(new Alvo(Praca.FLORES[i], "flor"));
			}
			case VASO -> l.add(new Alvo(Praca.VASO, "vaso"));
			case BALDE -> l.add(new Alvo(Praca.BALDE, "balde"));
			case FERRAMENTAS -> l.add(new Alvo(Praca.FERRAMENTAS, "ferramentas"));
			case CONSERTAR -> l.add(new Alvo(Praca.BANCO, d.feitos == 0 ? "tabua" : "martelar"));
			case SENTAR -> {
				if (d.feitos == 0)
					l.add(new Alvo(Praca.BANCO, "sentar"));
			}
			case BILHETE -> l.add(new Alvo(Praca.BILHETE, "bilhete"));
			case VOLTAR2 -> l.add(new Alvo(Bairro.QUADRO, "ver_quadro"));
			default -> {
				if (d.etapa.continua())
					Continua.alvos(d, l);
			}
		}
		return l;
	}

	// ---- o que a pessoa faz

	/** botao direito num bloco; devolve se era para mexer nele agora */
	static boolean usar(ServerPlayer j, BlockPos p) {
		Dados d = dados(j.server);
		if (!pronta || agora < enche || alvos(d).stream().noneMatch(a -> a.onde().equals(p)))
			return false;
		Cachorro c = cachorro(j);
		switch (d.etapa) {
			case RACAO -> {
				if (!d.fez(0)) {                                                              // primeiro so abre a porta; a racao fica la dentro
					d.feitos = 1;
					d.setDirty();
					por(j, p, Coisas.ARMARIO, 1);
					som(j, SoundEvents.BARREL_OPEN, 0.6F, 1.2F);
					enche = agora + 10;
					contar(j);
					return true;
				}
				por(j, p, Coisas.ARMARIO, 2);
				som(j, SoundEvents.ITEM_PICKUP, 0.5F, 0.8F);
				depois(25, () -> {
					por(j, p, Coisas.ARMARIO, 0);
					som(j, SoundEvents.BARREL_CLOSE, 0.5F, 1.2F);
				});
				mao(j, "racao");
				avancar(j, Etapa.POTE);
			}
			case POTE -> {
				por(j, p, Coisas.POTE_COMIDA, 1);
				som(j, SoundEvents.GRAVEL_PLACE, 0.7F, 1.6F);
				mao(j, "");
				feliz(j);
				c.ir(new Vec3(6.6, 64, -19.5), () -> {
					c.ficar();
					virar(c, Bairro.POTE_COMIDA);
					c.comer(90);
					depois(90, () -> {
						por(j, Bairro.POTE_COMIDA, Coisas.POTE_COMIDA, 0);
						c.particulas(ParticleTypes.HEART, 3);
						c.latir(SoundEvents.WOLF_AMBIENT, 0.8F, 1.3F);
						c.seguir();
					});
				});
				avancar(j, Etapa.AGUA);
			}
			case AGUA -> pegarPote(j, p, Etapa.ENCHER);
			case ENCHER -> encherPote(j, Etapa.POTE_AGUA);
			case POTE_AGUA -> porPote(j, p, Etapa.CASA);
			case CASA -> arrumar(j, d, p);
			case BOLINHA -> {
				tirar(j, p);
				som(j, SoundEvents.ITEM_PICKUP, 0.5F, 1);
				mao(j, "bola");
				c.pedir(false);
				falar(j, "jogar");
				avancar(j, Etapa.JOGAR);
			}
			case GUIA -> {
				por(j, p, Coisas.GANCHO, 0);
				som(j, SoundEvents.LEASH_KNOT_PLACE, 0.8F, 1.2F);
				c.latir(SoundEvents.WOLF_AMBIENT, 1, 1.3F);
				c.particulas(ParticleTypes.HEART, 3);
				feliz(j);
				avancar(j, Etapa.POSTE);
			}
			case ROUPAS -> {
				if (d.mao.startsWith("roupa")) {
					int i = d.mao.charAt(5) - '0';
					por(j, Bairro.VARAL.offset(i - 1, 0, 0), Coisas.VARAL, i + 1);
					som(j, SoundEvents.WOOL_PLACE, 0.8F, 1.1F);
					mao(j, "");
					fez(j, d, i, 3, Etapa.PADARIA, "roupa_fim", "roupa_fim2");
				} else
					for (int i = 0; i < 3; i++)
						if (p.equals(Bairro.ROUPAS[i])) {
							tirar(j, p);
							som(j, SoundEvents.WOOL_BREAK, 0.7F, 1.2F);
							mao(j, "roupa" + i);
							contar(j);
						}
			}
			case SAPATINHO -> {
				tirar(j, p);
				mao(j, "sapatinho");
				som(j, Coisas.LEMBRANCA, 1, 0.9F);
				falar(j, "sapatinho");
				d.etapa = Etapa.FLASHBACK;                                                  // ja fica salvo; o filme espera a fala
				d.setDirty();
				esperar(j);
				quandoCalar(() -> entrar(j, false));
			}
			case VOLTAR -> {
				som(j, SoundEvents.WOOL_PLACE, 0.7F, 0.9F);
				j.serverLevel().setBlock(Bairro.MESA.above(), Coisas.PAO_MESA.defaultBlockState(), 3);
				mao(j, "");
				feliz(j);
				avancar(j, Etapa.BOA_NOITE);
			}
			case DORMIR -> {
				som(j, SoundEvents.WOOL_PLACE, 0.8F, 0.7F);
				avancar(j, Etapa.FIM);
			}
			case DORMIR2 -> {
				som(j, SoundEvents.WOOL_PLACE, 0.8F, 0.7F);
				avancar(j, Etapa.FIM2);
			}
			case CAFE -> {
				som(j, SoundEvents.WOOL_BREAK, 0.7F, 1.2F);
				mao(j, "paozinho");
				avancar(j, Etapa.DIVIDIR);
			}
			case FLORES -> {
				for (int i = 0; i < Praca.FLORES.length; i++)
					if (p.equals(Praca.FLORES[i])) {
						tirar(j, p);
						som(j, SoundEvents.GRASS_BREAK, 0.8F, 1.2F);
						mao(j, "flores" + (d.feitos | 1 << i));                                     // o buque cresce com a flor que a pessoa colheu
						if (i == 1)                                                                 // a tulipa laranja
							comentar(j, "flor3");
						else if (d.feitos == 0)
							comentar(j, "flor1");
						fez(j, d, i, Praca.FLORES.length, Etapa.VASO, "flor_fim");
						break;
					}
			}
			case VASO -> {
				por(j, p, Coisas.VASO, 1);
				som(j, SoundEvents.AZALEA_LEAVES_PLACE, 1, 1);
				mao(j, "");
				feliz(j);
				falar(j, "vaso", "vaso2");
				c.ir(Praca.LAMA, c::ficar);                                                  // escapa de fininho: quando a pessoa chama, ele ja nao esta do lado
				avancar(j, Etapa.LAMA);
			}
			case BALDE -> {
				tirar(j, p);
				som(j, SoundEvents.BUCKET_FILL, 0.8F, 1);
				mao(j, "balde");
				avancar(j, Etapa.BANHO);
			}
			case FERRAMENTAS -> {
				tirar(j, p);
				som(j, SoundEvents.CHAIN_PLACE, 0.8F, 0.9F);
				mao(j, "martelo");
				depois(50, () -> {                                                           // no meio da conta, ele pega a tabua
					c.latir(SoundEvents.WOLF_AMBIENT, 1, 1.3F);
					som(j, SoundEvents.ITEM_PICKUP, 0.5F, 0.8F);
					c.naBoca(Coisas.TABUA);
				});
				falar(j, "pega");
				avancar(j, Etapa.PEGA);
			}
			case CONSERTAR -> {
				int n = Integer.bitCount(d.feitos);
				enche = agora + 9;
				if (n == 0) {
					por(j, p, Coisas.BANCO_A, 1);
					som(j, SoundEvents.WOOD_PLACE, 1, 0.9F);
					mao(j, "martelo");
				} else {
					som(j, SoundEvents.WOOD_HIT, 1, 0.8F + n * 0.08F);
					som(j, SoundEvents.ANVIL_PLACE, 0.12F, 1.8F);
					j.serverLevel().sendParticles(ParticleTypes.CRIT, p.getX() + 0.6, p.getY() + 0.7, p.getZ() + 0.6, 6, 0.2, 0.1, 0.2, 0.1);
				}
				if (n + 1 == BATIDAS) {
					por(j, p, Coisas.BANCO_A, 2);
					mao(j, "");
				}
				fez(j, d, n, BATIDAS, Etapa.SENTAR, "martelo_fim");
			}
			case SENTAR -> {
				d.feitos = 1;
				d.setDirty();
				contar(j);
				sentar(j, c);
			}
			case BILHETE -> {
				tirar(j, p);
				mao(j, "bilhete");
				som(j, Coisas.LEMBRANCA, 1, 0.9F);
				falar(j, "bilhete", "bilhete2");
				d.etapa = Etapa.FLASHBACK2;
				d.setDirty();
				esperar(j);
				quandoCalar(() -> entrar(j, false));
			}
			case VOLTAR2 -> {
				por(j, p, Coisas.QUADRO, 2);
				som(j, Coisas.LEMBRANCA, 0.8F, 1);
				mao(j, "");
				c.latir(SoundEvents.WOLF_WHINE, 0.7F, 1.1F);
				falar(j, "ver_quadro", "ver_quadro2");
				avancar(j, Etapa.BOA_NOITE2);
			}
			default -> {
				if (d.etapa.continua())
					Continua.usar(j, d, c, p);
			}
		}
		return true;
	}

	/** a tigela sai do tapetinho, enche na torneira e volta para o lugar dela */
	static void pegarPote(ServerPlayer j, BlockPos p, Etapa proxima) {
		por(j, p, Coisas.POTE_AGUA, 2);
		som(j, SoundEvents.DECORATED_POT_PLACE, 0.7F, 1.3F);
		mao(j, "pote_vazio");
		avancar(j, proxima);
	}

	static void encherPote(ServerPlayer j, Etapa proxima) {
		torneira(j, () -> {
			mao(j, "pote_cheio");
			avancar(j, proxima);
		});
	}

	/** a torneira corre um instante, e so depois o que esta na mao fica cheio */
	private static void torneira(ServerPlayer j, Runnable cheio) {
		enche = agora + 30;
		som(j, SoundEvents.BOTTLE_FILL, 0.9F, 0.8F);
		for (int i = 0; i < 5; i++)
			depois(i * 5, () -> j.serverLevel().sendParticles(ParticleTypes.SPLASH, Bairro.PIA.getX() + 0.5, 65.1, Bairro.PIA.getZ() + 0.6, 8, 0.12, 0.05, 0.12, 0.02));
		depois(26, () -> {
			enche = 0;
			cheio.run();
		});
	}

	static void porPote(ServerPlayer j, BlockPos p, Etapa proxima) {
		por(j, p, Coisas.POTE_AGUA, 1);
		som(j, SoundEvents.DECORATED_POT_PLACE, 0.8F, 1);
		som(j, SoundEvents.GENERIC_SPLASH, 0.15F, 1.6F);
		mao(j, "");
		feliz(j);
		avancar(j, proxima);
	}

	/** senta no banco da praca, com o cachorro do lado, e fica um pouco ali */
	static void sentar(ServerPlayer j, Cachorro c) {
		assento(j, Praca.ASSENTO, 0);
		c.ir(Praca.DO_LADO, () -> {
			c.ficar();
			c.setInSittingPose(true);
		});
		depois(70, () -> {
			falar(j, "saudade", "saudade2");
			depois(dura("saudade") + dura("saudade2") + 50, () -> avancar(j, Etapa.FARO2));
		});
	}

	static void assento(ServerPlayer j, Vec3 v, float giro) {
		ServerLevel m = j.serverLevel();
		levantar(j);
		ArmorStand a = new ArmorStand(EntityType.ARMOR_STAND, m);
		CompoundTag t = new CompoundTag();
		a.addAdditionalSaveData(t);
		t.putBoolean("Marker", true);
		t.putBoolean("Invisible", true);
		a.readAdditionalSaveData(t);
		a.setNoGravity(true);
		a.moveTo(v.x, v.y, v.z, giro, 0);
		m.addFreshEntity(a);
		j.connection.teleport(v.x, 64, v.z, giro, 8);
		j.startRiding(a, true);
		som(j, SoundEvents.WOOD_STEP, 0.7F, 0.7F);
	}

	static void levantar(ServerPlayer j) {
		if (j.getVehicle() instanceof Boat)
			j.stopRiding();
		if (j.getVehicle() instanceof ArmorStand a) {
			j.stopRiding();
			a.discard();
			j.teleportTo(j.getX(), 64, j.getZ() > 20 ? j.getZ() - 1.4 : Praca.ASSENTO.z + 1.4);
		}
	}

	/** ele espera com a tabua na boca; quando a pessoa chega perto, foge para outro canto. Na ultima, cansa */
	static void pega(ServerPlayer j, Dados d) {
		Cachorro c = cachorro(j);
		if (!c.parado() || c.distanceTo(j) > 3.6)
			return;
		int n = Integer.bitCount(d.feitos);
		c.latir(SoundEvents.WOLF_PANT, 1, 1.3F);
		if (n + 1 < PEGAS) {
			c.ir(Praca.FUGA.get(n + 1), c::provocar);
			c.naBoca(Coisas.TABUA);
			if (n == 1)
				comentar(j, "pega3");
		}
		fez(j, d, n, PEGAS, Etapa.TABUA, "pega_fim");
	}

	static void virar(Cachorro c, BlockPos p) {
		Vec3 v = Vec3.atCenterOf(p).subtract(c.position());
		float g = (float) Math.toDegrees(Math.atan2(v.z, v.x)) - 90;
		c.setYRot(g);
		c.yBodyRot = c.yHeadRot = g;
	}

	/** risca uma parte da etapa; se era a ultima, segue em frente */
	static void fez(ServerPlayer j, Dados d, int i, int total, Etapa proxima, String... falas) {
		d.feitos |= 1 << i;
		d.setDirty();
		feliz(j);
		if (Integer.bitCount(d.feitos) >= total) {
			falar(j, falas);
			avancar(j, proxima);
		} else
			contar(j);
	}

	/** como fica cada coisa da casa depois de arrumada */
	static void pronta(ServerPlayer j, int i) {
		switch (i) {
			case CAMA -> {
				por(j, Bairro.CAMA, Coisas.CAMA_CABECA, 1);
				por(j, Bairro.CAMA.south(), Coisas.CAMA_PE, 1);
			}
			case CORTINA, CORTINA + 1, CORTINA + 2 -> Bairro.cortina(i - CORTINA).forEach(b -> por(j, b, Coisas.CORTINA, 1));
			case LIVRO, LIVRO + 1 -> {
				tirar(j, Bairro.LIVROS[i - LIVRO]);
				BlockState s = j.serverLevel().getBlockState(Bairro.ESTANTE);
				if (s.is(Blocks.CHISELED_BOOKSHELF))
					j.serverLevel().setBlock(Bairro.ESTANTE, s.setValue(i == LIVRO ? BlockStateProperties.CHISELED_BOOKSHELF_SLOT_0_OCCUPIED : BlockStateProperties.CHISELED_BOOKSHELF_SLOT_1_OCCUPIED, true), 3);
			}
			case QUADRO -> por(j, Bairro.QUADRO, Coisas.QUADRO, 1);
			case PLANTA -> por(j, Bairro.PLANTA, Coisas.PLANTA, 1);
			default -> tirar(j, Bairro.LOUCAS[i - LOUCA]);
		}
	}

	static void arrumar(ServerPlayer j, Dados d, BlockPos p) {
		int i = -1;
		switch (d.mao) {
			case "livro", "louca" -> {                                                       // o que ja saiu do lugar e ainda nao foi guardado
				boolean livro = d.mao.equals("livro");
				BlockPos[] onde = livro ? Bairro.LIVROS : Bairro.LOUCAS;
				for (int k = 0; k < 2; k++)
					if (!d.fez((livro ? LIVRO : LOUCA) + k) && j.serverLevel().getBlockState(onde[k]).isAir())
						i = (livro ? LIVRO : LOUCA) + k;
				som(j, livro ? SoundEvents.CHISELED_BOOKSHELF_INSERT : SoundEvents.GENERIC_SPLASH, livro ? 1 : 0.3F, 1.3F);
				mao(j, "");
			}
			case "jarra" -> {
				torneira(j, () -> {
					mao(j, "jarra_cheia");
					contar(j);
				});
				return;
			}
			case "jarra_cheia" -> {
				pronta(j, PLANTA);                                                           // ela ja fica bonita; a tarefa so conta com a jarra no lugar
				som(j, SoundEvents.BOTTLE_EMPTY, 0.8F, 1.1F);
				j.serverLevel().sendParticles(ParticleTypes.SPLASH, p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5, 14, 0.2, 0.1, 0.2, 0);
				j.serverLevel().sendParticles(ParticleTypes.HAPPY_VILLAGER, p.getX() + 0.5, p.getY() + 0.8, p.getZ() + 0.5, 8, 0.3, 0.3, 0.3, 0);
				mao(j, "jarra_vazia");
				comentar(j, "planta");
			}
			case "jarra_vazia" -> {
				i = PLANTA;
				por(j, p, Coisas.JARRA_PIA, 0);
				som(j, SoundEvents.DECORATED_POT_PLACE, 0.8F, 1);
				mao(j, "");
			}
			default -> {
				if (p.equals(Bairro.CAMA)) {
					i = CAMA;
					som(j, SoundEvents.WOOL_PLACE, 1, 0.9F);
				} else if (p.equals(Bairro.QUADRO)) {
					i = QUADRO;
					som(j, SoundEvents.ITEM_FRAME_ROTATE_ITEM, 1, 0.9F);
					comentar(j, "quadro");
				} else if (p.equals(Bairro.JARRA)) {                                          // sai do paninho, ao lado da pia
					por(j, p, Coisas.JARRA_PIA, 1);
					som(j, SoundEvents.DECORATED_POT_PLACE, 0.7F, 1.3F);
					mao(j, "jarra");
				}
				for (int k = 0; k < 3; k++)
					if (p.equals(Bairro.CORTINAS[k])) {
						i = CORTINA + k;
						som(j, SoundEvents.WOOL_BREAK, 1, 1.4F);
						if (k == 0)
							comentar(j, "cortina");
					}
				for (int k = 0; k < 2; k++)
					if (p.equals(Bairro.LIVROS[k]) || p.equals(Bairro.LOUCAS[k])) {
						boolean livro = p.equals(Bairro.LIVROS[k]);
						tirar(j, p);
						som(j, livro ? SoundEvents.BOOK_PAGE_TURN : SoundEvents.DECORATED_POT_PLACE, 0.8F, 1.2F);
						mao(j, livro ? "livro" : "louca");
					}
			}
		}
		if (i >= 0) {
			pronta(j, i);
			fez(j, d, i, TAREFAS, Etapa.BOLINHA, "casa_fim");
		} else
			contar(j);
	}

	/** botao direito com a bolinha na mao */
	static boolean jogar(ServerPlayer j) {
		if (!pronta)
			return false;
		Dados d = dados(j.server);
		if (d.etapa == Etapa.JOGAR3 && d.mao.equals("bola"))
			return Continua.jogar(j, d);
		if (d.etapa != Etapa.JOGAR || !d.mao.equals("bola"))
			return false;
		if (j.getZ() > -23) {                                                                // so no quintal
			comentar(j, "aqui_nao");
			return false;
		}
		Cachorro c = lancar(j, j.getLookAngle().scale(0.85).add(0, 0.18, 0));
		if (Integer.bitCount(d.feitos) == 1)                                                 // enquanto ele corre atras dela
			comentar(j, "jogar2");
		c.buscar(bola, () -> {
			c.particulas(ParticleTypes.HEART, 4);
			c.latir(SoundEvents.WOLF_PANT, 1, 1.1F);
			int n = Integer.bitCount(d.feitos);
			if (n + 1 < JOGADAS)
				mao(j, "bola");
			fez(j, d, n, JOGADAS, Etapa.GUIA, "jogar_fim");
		});
		return true;
	}

	static Cachorro lancar(ServerPlayer j, Vec3 forca) {
		Vec3 v = j.getLookAngle();
		bola = new Bola(Coisas.BOLA, j.level());
		bola.setPos(j.getX() + v.x * 0.5, j.getEyeY() - 0.2, j.getZ() + v.z * 0.5);
		bola.setDeltaMovement(forca);
		j.level().addFreshEntity(bola);
		som(j, SoundEvents.SNOWBALL_THROW, 0.6F, 0.8F);
		mao(j, "");
		Cachorro c = cachorro(j);
		c.latir(SoundEvents.WOLF_AMBIENT, 1, 1.3F);
		return c;
	}

	/** o gato do muro tambem gosta, so nao quer dizer que gosta */
	private static InteractionResult carinhoGato(Player j, Entity g, InteractionHand h) {
		if (h != InteractionHand.MAIN_HAND)
			return InteractionResult.FAIL;
		if (j instanceof ServerPlayer s) {
			s.serverLevel().sendParticles(ParticleTypes.HEART, g.getX(), g.getY() + 0.7, g.getZ(), 2, 0.25, 0.15, 0.25, 0);
			g.playSound(j.getRandom().nextInt(3) == 0 ? SoundEvents.CAT_AMBIENT : SoundEvents.CAT_PURR, 0.9F, 1);
		}
		return InteractionResult.sidedSuccess(j.level().isClientSide);
	}

	static void carinho(ServerPlayer j, Cachorro c) {
		Dados d = dados(j.server);
		if (d.etapa.filme())
			return;
		c.particulas(ParticleTypes.HEART, 2);
		c.latir(j.getRandom().nextInt(3) == 0 ? SoundEvents.WOLF_AMBIENT : SoundEvents.WOLF_PANT, 0.7F, 1.25F);
		j.swing(InteractionHand.MAIN_HAND, true);
		if (!pronta)
			return;
		if (d.etapa.continua())
			Continua.carinho(j, d, c);
		else if (d.etapa == Etapa.ACORDAR) {
			c.pedir(false);
			c.seguir();
			feliz(j);
			avancar(j, Etapa.RACAO);
		} else if ((d.etapa == Etapa.BOA_NOITE || d.etapa == Etapa.BOA_NOITE2) && c.parado()) {   // so quando ele ja esta na caminha
			boolean um = d.etapa == Etapa.BOA_NOITE;
			c.pedir(false);
			feliz(j);
			falar(j, um ? "noite" : "dormir2");
			avancar(j, um ? Etapa.DORMIR : Etapa.DORMIR2);
		} else if (d.etapa == Etapa.MANHA) {
			c.pedir(false);
			c.seguir();
			som(j, SoundEvents.LEASH_KNOT_PLACE, 0.8F, 1.2F);
			feliz(j);
			avancar(j, Etapa.CAFE);
		} else if (d.etapa == Etapa.DIVIDIR && !d.mao.isEmpty()) {
			c.pedir(false);
			mao(j, "");
			c.comer(60);
			falar(j, "dividir");
			feliz(j);
			avancar(j, Etapa.IR_PRACA);
		} else if (d.etapa == Etapa.BANHO && agora >= enche && c.parado()) {
			int n = Integer.bitCount(d.feitos);
			enche = agora + 20;
			som(j, SoundEvents.BUCKET_EMPTY, 0.9F, 1.1F);
			som(j, SoundEvents.GENERIC_SPLASH, 0.5F, 1.2F);
			c.particulas(ParticleTypes.SPLASH, 60);
			c.particulas(ParticleTypes.FALLING_WATER, 20);
			c.sujar(2 - n);
			if (n == 0)
				falar(j, "banho1");
			if (n + 1 < JATOS)
				fez(j, d, n, JATOS, Etapa.FERRAMENTAS);
			else {                                                                          // limpo: ele se sacode todo em cima de quem deu o banho
				mao(j, "");
				enche = agora + 90;
				j.serverLevel().setBlock(Praca.BALDE, Coisas.BALDE.defaultBlockState(), 3);
				Rede.mandar(j, new Rede.Estado("banho", JATOS, JATOS, List.of(), ""));
				depois(22, () -> {
					c.setInSittingPose(false);
					j.serverLevel().broadcastEntityEvent(c, (byte) 8);
				});
				for (int i = 0; i < 6; i++)
					depois(30 + i * 5, () -> c.particulas(ParticleTypes.SPLASH, 40));
				depois(75, () -> {
					c.particulas(ParticleTypes.HEART, 4);
					enche = 0;
					if (dados(j.server).etapa == Etapa.BANHO)
						fez(j, d, n, JATOS, Etapa.FERRAMENTAS, "banho_fim", "banho_fim2");
				});
			}
		} else if (d.etapa == Etapa.TABUA) {
			c.pedir(false);
			c.seguir();
			som(j, SoundEvents.ITEM_PICKUP, 0.5F, 0.9F);
			mao(j, "tabua");
			feliz(j);
			avancar(j, Etapa.CONSERTAR);
		}
	}

	static void naPadaria(ServerPlayer j, int tiques, Runnable r) {
		depois(tiques, () -> {
			if (dados(j.server).etapa == Etapa.PADARIA)
				r.run();
		});
	}

	static void conversar(ServerPlayer j, String quem) {
		Dados d = dados(j.server);
		if (!pronta)
			return;
		if (d.etapa.continua())
			Continua.conversar(j, d, quem);
		else if (d.etapa == Etapa.VIZINHA && quem.equals("lurdes")) {
			som(j, SoundEvents.VILLAGER_AMBIENT, 0.4F, 1.3F);
			falar(j, "lurdes1", "lurdes2", "lurdes3", "lurdes4");
			avancar(j, Etapa.ROUPAS);
		} else if (d.etapa == Etapa.PADARIA && quem.equals("antonio")) {
			som(j, SoundEvents.VILLAGER_YES, 0.4F, 0.9F);
			falar(j, "antonio1", "antonio2");
			Pessoa a = j.serverLevel().getEntities(Coisas.PESSOA, p -> p.quem().equals("antonio")).get(0);
			int t = dura("antonio1") + dura("antonio2") + 2;                               // o pao so aparece quando ele fala do pao
			naPadaria(j, t - 24, () -> {
				a.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Coisas.PAO));
				a.pose(Pessoa.ACENA);
				som(j, SoundEvents.BOOK_PAGE_TURN, 0.8F, 0.8F);
			});
			naPadaria(j, t, () -> falar(j, "antonio3", "antonio4"));
			naPadaria(j, t + 50, () -> {                                                    // e ai passa para a mao da pessoa
				a.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
				mao(j, "pao");
				som(j, SoundEvents.ITEM_PICKUP, 0.5F, 0.9F);
				feliz(j);
			});
			naPadaria(j, t + 66, () -> a.pose(Pessoa.PARADA));
			naPadaria(j, t + 95, () -> {                                                    // "e esse pedacinho aqui..."
				Cachorro c = cachorro(j);
				c.comer(50);
				c.particulas(ParticleTypes.HEART, 3);
			});
			naPadaria(j, t + 150, () -> avancar(j, Etapa.GATO));
			esperar(j);
		} else if (d.etapa == Etapa.NONATO && quem.equals("nonato")) {
			som(j, SoundEvents.VILLAGER_AMBIENT, 0.4F, 0.8F);
			falar(j, "nonato1", "nonato2", "nonato3", "nonato4");
			feliz(j);
			avancar(j, Etapa.FLORES);
		} else if (DEPOIS.isEmpty() && fimFala <= agora)
			falar(j, quem + (quem.equals("nonato") ? d.etapa.depoisDe(Etapa.BILHETE) ? "_oi2" : "_oi"
					: !d.etapa.depoisDe(quem.equals("lurdes") ? Etapa.POSTE : Etapa.ROUPAS) ? "_oi0"                      // ainda nem se conheceram
					: d.etapa == Etapa.IR_PRACA || d.etapa == Etapa.NONATO || d.etapa == Etapa.FLORES ? "_oi2" : "_oi"));
	}

	static void pediu(ServerPlayer j, String o) {
		Dados d = dados(j.server);
		if (o.equals("viu") && d.etapa.filme()) {                                               // depois de cada filme vem sempre a etapa seguinte
			DEPOIS.clear();
			avancar(j, Etapa.values()[d.etapa.ordinal() + 1]);
		}
	}
}
