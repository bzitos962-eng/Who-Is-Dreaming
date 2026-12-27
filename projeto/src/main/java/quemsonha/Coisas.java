package quemsonha;

import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

/** Tudo o que o mod poe no jogo: blocos, itens, criaturas e sons. */
public class Coisas {
	public static final Block POTE_COMIDA = bloco("pote_comida", false, 3, 0, 3, 13, 5, 13), POTE_AGUA = bloco("pote_agua", false, 3, 0, 3, 13, 5, 13),
			CAMA_CABECA = bloco("cama_cabeca", true, 0, 0, 0, 16, 9, 16), CAMA_PE = bloco("cama_pe", true, 0, 0, 0, 16, 9, 16),
			CORTINA = por("cortina", new Aparelho.Cortina(base())),
			LIVRO = bloco("livro", false, 2, 0, 2, 14, 5, 14), QUADRO = bloco("quadro", false, 1, 1, 0, 15, 15, 2),
			PLANTA = bloco("planta", true, 4, 0, 4, 12, 15, 12), LOUCA = bloco("louca", false, 2, 0, 2, 14, 7, 14),
			PIA = bloco("pia", true, 0, 0, 0, 16, 16, 16), ARMARIO = bloco("armario", true, 0, 0, 0, 16, 16, 15),
			GANCHO = bloco("gancho", false, 4, 0, 0, 12, 16, 3), BOLINHA = bloco("bolinha", false, 5, 0, 5, 11, 6, 11),
			ROUPA = bloco("roupa", false, 1, 0, 1, 15, 3, 15), VARAL = bloco("varal", false, 0, 0, 6, 16, 16, 10),
			SAPATINHO = bloco("sapatinho", false, 5, 0, 3, 11, 5, 13), MESA = bloco("mesa", true, 0, 0, 0, 16, 14, 16),
			CADEIRA = bloco("cadeira", true, 2, 0, 2, 14, 16, 14), SOFA = bloco("sofa", true, 0, 0, 0, 16, 15, 15),
			BERCO = bloco("berco", true, 0, 0, 1, 16, 15, 15), RADIO = bloco("radio", true, 2, 0, 4, 14, 9, 12),
			PIA_BANHEIRO = bloco("pia_banheiro", true, 2, 0, 0, 14, 14, 13), ESPELHO = bloco("espelho", false, 2, 3, 0, 14, 16, 1), PRIVADA = bloco("privada", true, 4, 0, 0, 12, 9, 13),
			LETREIRO = bloco("letreiro", false, 0, 0, 0, 16, 16, 3), CARTAZ = bloco("cartaz", false, 0, 0, 0, 16, 16, 1),
			PAO_MESA = bloco("pao_mesa", false, 2, -2, 3, 14, 6, 13),
			FOGAO = bloco("fogao", true, 0, 0, 0, 16, 15, 15), BOX = por("box", new Aparelho.Box(base())), CHUVEIRO = por("chuveiro", new Aparelho.Chuveiro(base())),
			JARRA_PIA = bloco("jarra_pia", false, 4, 0, 4, 14, 9, 12), BANCO_A = bloco("banco_a", true, 0, 0, 0, 16, 9, 15), BANCO_B = bloco("banco_b", true, 0, 0, 0, 16, 9, 15), VASO = bloco("vaso", true, 3, 0, 3, 13, 12, 13),
			FERRAMENTAS = bloco("ferramentas", true, 2, 0, 4, 14, 10, 12), BALDE = bloco("balde", true, 4, 0, 4, 12, 10, 12), MALA = bloco("mala", true, 1, 0, 4, 15, 12, 12), BILHETE = bloco("bilhete", false, 3, 0, 4, 13, 2, 12),
			TRILHO = bloco("trilho", true, 0, 0, 0, 16, 3, 16), PLACA_ESTACAO = bloco("placa_estacao", false, 0, 0, 0, 16, 16, 2), RELOGIO = bloco("relogio", false, 0, 0, 0, 16, 16, 3),
			CAMINHA = bloco("caminha", true, 0, 0, 0, 16, 2.6, 16), ALMOFADA = bloco("almofada", false, 0, 0, 0, 16, 4, 16),
			BARCO = bloco("barco", true, 0, 0, 0, 16, 9, 16), BOIA = bloco("boia", false, 1, 0, 1, 15, 5, 15), PECA = bloco("peca", false, 1, 0, 4, 15, 5, 12), BANCO_M = bloco("banco_m", true, 0, 0, 0, 16, 9, 15), BARQUINHO = bloco("barquinho", false, 3, 0, 3, 13, 7, 13),
			RACAO_CHAO = bloco("racao_chao", false, 4, 0, 4, 12, 14, 12), BOLO = bloco("bolo", false, 2, -2, 2, 14, 11, 14), BALAO = bloco("balao", false, 4, 0, 4, 12, 16, 12),
			LEITO = bloco("leito", true, 0, 0, 0, 16, 10, 16), MONITOR = bloco("monitor", true, 1, 0, 1, 15, 16, 15), SORO = bloco("soro", false, 5, 0, 5, 11, 16, 11);
	public static final Item RACAO = item("racao"), JARRA = item("jarra"), JARRA_CHEIA = item("jarra_cheia"), PAO = item("pao"), PAOZINHO = item("paozinho"), GUIA = item("guia"), BEBE = item("bebe"), FLORES = item("flores"), I_BALDE = item("balde"), MARTELO = item("martelo"), TABUA = item("tabua"), GUIA_BOCA = item("guia_boca"), I_BILHETE = item("i_bilhete"), I_BOIA = item("i_boia"), REMO = item("remo"), BANQUINHO = item("banquinho"), POTE_VAZIO = item("pote_vazio"), POTE_CHEIO = item("pote_cheio"), FATIA = item("fatia"), I_BARQUINHO = item("i_barquinho");
	public static final Item I_LIVRO = item("i_livro"), I_LOUCA = item("i_louca"), I_SAPATINHO = item("i_sapatinho"), I_ROUPA_0 = item("i_roupa_0"), I_ROUPA_1 = item("i_roupa_1"), I_ROUPA_2 = item("i_roupa_2");
	public static final Item I_BOLA = Registry.register(BuiltInRegistries.ITEM, QuemSonha.id("i_bola"), new Bola.Jogar(new Item.Properties().stacksTo(1)));

	public static final EntityType<Cachorro> CACHORRO = criatura("cachorro", EntityType.Builder.of(Cachorro::new, MobCategory.MISC).sized(0.6F, 0.85F).clientTrackingRange(10).noSave());
	public static final EntityType<Pessoa> PESSOA = criatura("pessoa", EntityType.Builder.<Pessoa>of(Pessoa::new, MobCategory.MISC).sized(0.6F, 1.8F).clientTrackingRange(10).noSave());
	public static final EntityType<Bola> BOLA = criatura("bola", EntityType.Builder.<Bola>of(Bola::new, MobCategory.MISC).sized(0.25F, 0.25F).clientTrackingRange(6).updateInterval(2).noSave());

	public static final EntityType<Cat> GATO = criatura("gato", EntityType.Builder.of(Cat::new, MobCategory.MISC).sized(0.6F, 0.7F).clientTrackingRange(8).noSave());

	public static final SoundEvent NINAR = som("ninar"), PASSAROS = som("passaros"), LEMBRANCA = som("lembranca"), VALSA = som("valsa"), APITO = som("apito"), TREM = som("trem"), LAGO = som("lago"), FESTA = som("festa"), ADEUS = som("adeus"), BIP = som("bip"), VENTO = som("vento");

	private static Properties base() {
		return Properties.of().noOcclusion().strength(-1, 3600000).sound(SoundType.WOOD).isViewBlocking((s, m, p) -> false).isSuffocating((s, m, p) -> false);
	}

	private static Block bloco(String nome, boolean solido, double... forma) {
		return por(nome, new Aparelho(base(), solido, forma));
	}

	private static Block por(String nome, Block b) {
		return Registry.register(BuiltInRegistries.BLOCK, QuemSonha.id(nome), b);
	}

	private static Item item(String nome) {
		return Registry.register(BuiltInRegistries.ITEM, QuemSonha.id(nome), new Item(new Item.Properties().stacksTo(1)));
	}

	private static SoundEvent som(String nome) {
		return Registry.register(BuiltInRegistries.SOUND_EVENT, QuemSonha.id(nome), SoundEvent.createVariableRangeEvent(QuemSonha.id(nome)));
	}

	private static <T extends Entity> EntityType<T> criatura(String nome, EntityType.Builder<T> b) {
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, QuemSonha.id(nome), b.build(nome));
	}

	static void registrar() {
		FabricDefaultAttributeRegistry.register(GATO, Cat.createAttributes());
		FabricDefaultAttributeRegistry.register(CACHORRO, Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.3).add(Attributes.MAX_HEALTH, 40).add(Attributes.ATTACK_DAMAGE, 0).add(Attributes.STEP_HEIGHT, 1));
		FabricDefaultAttributeRegistry.register(PESSOA, Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.25));
	}

	/** flores7 = buque com as flores 1, 2 e 4 (cada uma e um bit); so "flores" = todas */
	static ItemStack pilha(String nome) {
		Item i = naMao(nome.startsWith("flores") ? "flores" : nome);
		if (i == null)
			return ItemStack.EMPTY;
		ItemStack p = new ItemStack(i);
		if (nome.startsWith("flores") && nome.length() > 6)
			p.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(Integer.parseInt(nome.substring(6))));
		return p;
	}

	/** o que aparece na mao da pessoa: o nome guardado no progresso vira o item */
	static Item naMao(String nome) {
		return switch (nome) {
			case "racao" -> RACAO;
			case "jarra", "jarra_vazia" -> JARRA;
			case "jarra_cheia" -> JARRA_CHEIA;
			case "pao" -> PAO;
			case "paozinho" -> PAOZINHO;
			case "livro" -> I_LIVRO;
			case "louca" -> I_LOUCA;
			case "bola" -> I_BOLA;
			case "roupa0" -> I_ROUPA_0;
			case "roupa1" -> I_ROUPA_1;
			case "roupa2" -> I_ROUPA_2;
			case "sapatinho" -> I_SAPATINHO;
			case "flores" -> FLORES;
			case "balde" -> I_BALDE;
			case "martelo" -> MARTELO;
			case "tabua" -> TABUA;
			case "bilhete" -> I_BILHETE;
			case "pote_vazio" -> POTE_VAZIO;
			case "pote_cheio" -> POTE_CHEIO;
			case "peca0" -> TABUA;
			case "peca1" -> REMO;
			case "peca2" -> BANQUINHO;
			case "boia" -> I_BOIA;
			case "barquinho" -> I_BARQUINHO;
			default -> null;
		};
	}
}
