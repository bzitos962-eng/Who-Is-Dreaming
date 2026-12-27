package quemsonha.cliente;

import java.util.ArrayDeque;
import java.util.List;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import quemsonha.Bairro;
import quemsonha.Cachorro;
import quemsonha.Coisas;
import quemsonha.Pessoa;
import quemsonha.QuemSonha;
import quemsonha.Rede;

/** Tudo o que aparece por cima do mundo: objetivo, falas, o que da para fazer, tela escura e nome do capitulo. */
public class Tela {
	private static Rede.Estado estado;
	private static int desde, tempo;
	private static final ArrayDeque<Fila> FALAS = new ArrayDeque<>();
	private record Fila(String chave, int chegou) {
	}

	private static String fala;
	/** o nome do cachorro que a pessoa escolheu: entra no lugar de %s nos textos */
	private static String nome = "";
	/** qual dos cachorros e o da historia */
	static int cao;
	private static int falou;
	/** a letra da fala, escolhida quando ela comeca: nao muda no meio da frase */
	private static String letraFala = "fala";
	/** o objetivo so aparece depois que a conversa acaba */
	private static boolean apareceu;
	/** a tela escura: escurece ate SOME, fica, e clareia a partir de VOLTA (tiques contados desde quando comecou) */
	private static int escuro = -1, some, volta, clareia;
	private static String cartao;
	private static int passaros = 100;

	static void zerar() {
		Nevoa.zerar();
		Final.zerar();
		estado = null;
		calar();
	}

	private static void semFalas() {
		FALAS.clear();
		fala = null;
	}

	private static void calar() {
		semFalas();
		escuro = -1;
		cartao = null;
		Filme.parar();
	}

	static void estado(Rede.Estado e) {
		if (estado == null || estado.total() < 0 || !estado.etapa().equals(e.etapa()))
			apareceu = false;
		estado = e;
	}

	static void aviso(String o) {
		String oque = o.substring(o.indexOf(':') + 1);
		switch (o.substring(0, Math.max(0, o.indexOf(':')))) {
			case "fala" -> FALAS.add(new Fila(oque, tempo));
			case "cala" -> semFalas();                                                     // so as falas; cartao e filme continuam
			case "cao" -> {
				cao = Integer.parseInt(oque);
				nome = I18n.get("tela.quemsonha.cao." + Cachorro.PELOS[cao]);
			}
			case "nevoa" -> Nevoa.pedir(Integer.parseInt(oque));
			case "sumir" -> Sumico.ate(Double.parseDouble(oque));
			case "cor" -> Nevoa.colorir(Integer.parseInt(oque));
			case "filme" -> {
				semFalas();
				Filme.comecar(oque);
			}
			case "tela" -> {
				switch (oque) {
					case "some" -> escuro(28, 100000, 1, null);
					case "volta" -> escuro(0, 14, 45, null);
					case "capitulo1", "capitulo2", "capitulo3", "capitulo4", "capitulo5", "capitulo6" -> {
						semFalas();
						escuro(0, 85, 40, oque);
					}
					case "fim1" -> escuro(30, 100000, 1, null);                              // dormiu: so escurece, sem letreiro; a manha seguinte clareia
					case "fim2" -> escuro(30, 100000, 1, null);
					case "final" -> {
						semFalas();
						escuro(0, 100000, 1, null);
						Final.comecar();
					}
					default -> {
					}
				}
			}
			default -> calar();
		}
	}

	static void escurecer() {
		escuro(0, 100000, 1, null);
	}

	private static void escuro(int some, int volta, int clareia, String cartao) {
		escuro = 0;
		Tela.some = some;
		Tela.volta = volta;
		Tela.clareia = clareia;
		Tela.cartao = cartao;
	}

	/** o filme comecou e cuida da propria tela escura */
	static void soltar() {
		escuro = -1;
	}

	private static float preto(float parte) {
		if (escuro < 0)
			return 0;
		float t = escuro + parte;
		return t < some ? t / some : t < volta ? 1 : Mth.clamp(1 - (t - volta) / clareia, 0, 1);
	}

	public static boolean limpa() {
		Minecraft mc = Minecraft.getInstance();
		return estado != null && QuemSonha.aqui(mc.level) && !mc.player.isCreative();
	}

	public static boolean escura() {
		return Filme.passando() || preto(0) > 0.5F;
	}

	public static String etapa() {
		return estado == null || estado.total() < 0 ? "" : estado.etapa();
	}

	public static List<Rede.Alvo> alvos() {
		return estado == null ? List.of() : estado.alvos();
	}

	public static String quem() {
		return estado == null ? "" : estado.quem();
	}

	static boolean alvo(BlockPos p) {
		BlockPos q = Bairro.principal(p);
		return alvos().stream().anyMatch(a -> a.onde().equals(q));
	}

	static void tique(Minecraft mc) {
		if (mc.level == null || mc.player == null || !QuemSonha.aqui(mc.level) || mc.isPaused())
			return;
		tempo++;
		mc.getToasts().clear();                                                             // nada de "nova receita" no meio da historia
		if (limpa()) {
			mc.player.getInventory().selected = 0;                                      // a mao e sempre a da historia
			if (mc.screen instanceof InventoryScreen)
				mc.setScreen(null);
		}
		if (escuro >= 0 && ++escuro > volta + clareia)
			escuro = -1;
		if (fala != null && ++falou > dura(fala))
			fala = null;
		while (!FALAS.isEmpty() && tempo - FALAS.peek().chegou > 1200)                      // quem corre na historia nao escuta conversa velha
			FALAS.poll();
		if (fala == null && !FALAS.isEmpty() && preto(0) < 0.6F) {
			fala = FALAS.poll().chave;
			falou = 0;
			letraFala = !Filme.passando() && !estado.etapa().startsWith("flashback") ? "fala" : fala.startsWith("trem") ? "maquina" : fala.startsWith("filme") ? "carta" : fala.startsWith("nadar") ? "agua" : fala.startsWith("festa") ? "festa" : fala.startsWith("leito") || fala.startsWith("adeus") ? "leito" : "fala";
		}
		if (!apareceu && estado != null && estado.total() >= 0 && (fala == null && FALAS.isEmpty() || estado.etapa().startsWith("manha") || estado.etapa().equals("acordar"))) {
			apareceu = true;
			desde = tempo;
		}
		if (escuro >= 0 && escuro < some && cartao == null)                                 // a tela vai escurecer para um filme: a musica de fundo some junto, sem cortar
			Musica.sumir(mc);
		if (tempo % 9 == 0 && !escura())
			for (Rede.Alvo a : alvos()) {                                                // um brilho em cima do que da para mexer
				brilho(mc.level, a.onde());
			}
		BlockPos f = quemsonha.Praca.FONTE;                                                   // o chafariz da praca
		if (!Filme.passando() && mc.player.blockPosition().closerThan(f, 24)) {
			var r = mc.level.random;
			for (int i = 0; i < 5; i++) {
				double g = r.nextDouble() * Math.PI * 2;
				mc.level.addParticle(ParticleTypes.SPLASH, f.getX() + 0.5 + Math.cos(g) * 0.3, f.getY() + 2.6, f.getZ() + 0.5 + Math.sin(g) * 0.3, Math.cos(g) * 0.12, 0.25, Math.sin(g) * 0.12);
			}
			if (tempo % 45 == 0)
				mc.level.playLocalSound(f, net.minecraft.sounds.SoundEvents.WATER_AMBIENT, SoundSource.AMBIENT, 0.35F, 1.1F, false);
		}
		if (Nevoa.forca(0) > 0.5F && tempo % 190 == 0 && !Filme.passando())                         // no branco so tem vento
			mc.getSoundManager().play(SimpleSoundInstance.forUI(Coisas.VENTO, 1, 0.3F));
		if (mc.player.getX() < -62 && tempo % 70 == 0 && !Filme.passando())                         // a agua do lago
			mc.level.playLocalSound(-84, 64, mc.player.getZ(), net.minecraft.sounds.SoundEvents.WATER_AMBIENT, SoundSource.AMBIENT, 0.5F, 0.9F, false);
		Final.tique(mc);
		if (--passaros < 0 && Nevoa.forca(0) < 0.3F) {
			passaros = 220 + mc.level.random.nextInt(260);
			if (!Filme.passando() && mc.level.getDayTime() < 12300 && mc.level.getDayTime() > 200) {
				var r = mc.level.random;
				boolean fora = mc.level.canSeeSky(mc.player.blockPosition().above());
				mc.getSoundManager().play(new SimpleSoundInstance(Coisas.PASSAROS, SoundSource.AMBIENT, fora ? 0.5F : 0.16F, 0.92F + r.nextFloat() * 0.16F, r, mc.player.getX() + r.nextInt(17) - 8, mc.player.getY() + 6, mc.player.getZ() + r.nextInt(17) - 8));
			}
		}
	}

	/** o brilho sai de cima e dos lados livres, nunca de dentro do movel (la ele nao se ve) */
	private static void brilho(net.minecraft.client.multiplayer.ClientLevel m, BlockPos p) {
		var r = m.random;
		var forma = m.getBlockState(p).getShape(m, p);
		var c = forma.isEmpty() ? new net.minecraft.world.phys.AABB(0.2, 0.2, 0.2, 0.8, 0.8, 0.8) : forma.bounds();
		double x = Mth.lerp(0.15 + r.nextDouble() * 0.7, c.minX, c.maxX), y = c.maxY + 0.08 + r.nextDouble() * 0.12, z = Mth.lerp(0.15 + r.nextDouble() * 0.7, c.minZ, c.maxZ);
		var lado = net.minecraft.core.Direction.Plane.HORIZONTAL.getRandomDirection(r);
		if (r.nextBoolean() && m.getBlockState(p.relative(lado)).getCollisionShape(m, p.relative(lado)).isEmpty()) {
			y = Mth.lerp(r.nextDouble(), c.minY, c.maxY);
			if (lado.getStepX() != 0)
				x = lado.getStepX() > 0 ? c.maxX + 0.12 : c.minX - 0.12;
			else
				z = lado.getStepZ() > 0 ? c.maxZ + 0.12 : c.minZ - 0.12;
		}
		m.addParticle(ParticleTypes.END_ROD, true, p.getX() + x, p.getY() + y, p.getZ() + z, 0, 0.012, 0);
	}

	private static String ler(String chave) {
		return I18n.get("fala.quemsonha." + chave, nome);
	}

	/** falas compridas ficam mais tempo */
	static int dura(String chave) {
		return quemsonha.Historia.dura(chave);
	}

	static void texto(GuiGraphics g, Font f, String t, float x, float y, float tamanho, int cor, float forca) {
		int a = (int) (255 * Mth.clamp(forca, 0, 1));
		if (a < 8)
			return;
		g.pose().pushPose();
		g.pose().translate(x, y, 0);
		g.pose().scale(tamanho, tamanho, 1);
		g.drawString(f, t, -f.width(t) / 2, 0, a << 24 | cor);
		g.pose().popPose();
	}

	static void desenhar(GuiGraphics g, DeltaTracker d) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || !QuemSonha.aqui(mc.level))
			return;
		if (estado == null) {                                                            // acabou de entrar: escuro ate a historia responder
			g.fill(0, 0, g.guiWidth(), g.guiHeight(), 0xFF060508);
			return;
		}
		float parte = d.getGameTimeDeltaPartialTick(false);
		int w = g.guiWidth(), h = g.guiHeight();
		Font f = mc.font;
		boolean filme = Filme.passando();
		if (!escura() && !estado.etapa().startsWith("flashback") && !mc.options.hideGui) {      // F1 esconde, como no resto do jogo
			objetivo(g, f, parte);
			dica(g, f, w, h);
		}
		float p = Math.max(preto(parte), Filme.preto(parte));
		float olho = Filme.palpebra(parte);
		if (Filme.olho()) {                                                              // as palpebras
			int b = (int) (h * 0.52F * olho);
			for (int i = 0; i < 10; i++) {
				int faixa = b + i * h / 90;
				g.fill(0, 0, w, faixa, 0x30060508);
				g.fill(0, h - faixa, w, h, 0x30060508);
			}
			g.fill(0, 0, w, b, 0xFF060508);
			g.fill(0, h - b, w, h, 0xFF060508);
		} else if (filme) {
			int b = h / 9;
			g.fill(0, 0, w, b, 0xFF000000);
			g.fill(0, h - b, w, h, 0xFF000000);
		}
		if (p > 0.004F)
			g.fill(0, 0, w, h, (int) (255 * p) << 24 | 0x060508);
		if (cartao != null && escuro >= 0) {
			float t = escuro + parte - some, q = Math.min((t - 8) / 18, (volta + 12 - some - t) / 18);
			texto(g, f, letra(I18n.get("tela.quemsonha." + cartao + ".numero"), "fala").getVisualOrderText(), w / 2F, h * 0.39F, 0xB9AE98, q);
			texto(g, f, letra(I18n.get("tela.quemsonha." + cartao + ".nome"), "titulo").getVisualOrderText(), w / 2F, h * 0.39F + 28, 0xF3E3BF, q);
		}
		Final.desenhar(g, f, w, h, parte);
		if (fala != null && (filme || !mc.options.hideGui))
			falar(g, f, w, h, parte);
	}

	private static void objetivo(GuiGraphics g, Font f, float parte) {
		if (!apareceu || estado.total() < 0 || estado.etapa().startsWith("fim") || estado.etapa().equals("velho") || estado.etapa().equals("sentar") && estado.alvos().isEmpty())                                                 // acabou o capitulo: basta o letreiro no meio da tela
			return;
		float q = Mth.clamp((tempo - desde + parte - 6) / 14, 0, 1), s = 1 - (1 - q) * (1 - q);
		String t = I18n.get("objetivo.quemsonha." + estado.etapa(), nome) + (estado.total() > 0 ? "  " + estado.feito() + "/" + estado.total() : "");
		int a = (int) (255 * q), x = 12 - (int) ((1 - s) * 14), larg = f.width(t);
		if (a < 8)
			return;
		g.fillGradient(0, 8, x + larg + 22, 28, (int) (a * 0.42F) << 24 | 0x100C08, (int) (a * 0.28F) << 24 | 0x100C08);
		g.fill(0, 8, 2, 28, a << 24 | 0xF0B860);
		g.drawString(f, t, x, 14, a << 24 | 0xFFF6E4);
		if (!estado.etapa().equals("casa") || estado.alvos().isEmpty())
			return;
		Rede.Alvo o = estado.alvos().get(0);                                             // bem pequeno: a tarefa de agora e o comodo (as outras tambem valem)
		int ox = o.onde().getX();
		String agora = I18n.get("tela.quemsonha.agora", I18n.get("faz.quemsonha." + o.faz()), I18n.get("tela.quemsonha." + (ox < -3 ? "quarto" : ox > 4 ? "cozinha" : "sala")));
		g.pose().pushPose();
		g.pose().translate(x, 32, 0);
		g.pose().scale(0.75F, 0.75F, 1);
		g.fill(-4, -3, f.width(agora) + 4, 11, (int) (a * 0.35F) << 24 | 0x100C08);
		g.drawString(f, agora, 0, 0, a << 24 | 0xE0D4BC);
		g.pose().popPose();
	}

	/** embaixo da mira: o que o botao direito faz agora */
	private static void dica(GuiGraphics g, Font f, int w, int h) {
		Minecraft mc = Minecraft.getInstance();
		HitResult r = mc.hitResult;
		String faz = null;
		if (r instanceof BlockHitResult b && r.getType() == HitResult.Type.BLOCK) {
			BlockPos p = Bairro.principal(b.getBlockPos());
			for (Rede.Alvo a : estado.alvos())
				if (a.onde().equals(p))
					faz = a.faz();
		} else if (r instanceof EntityHitResult x && x.getEntity().getType() == Coisas.GATO)
			faz = "gato";
		else if (r instanceof EntityHitResult e && !estado.quem().isEmpty())
			if (e.getEntity() instanceof Cachorro && estado.quem().equals("cachorro") || e.getEntity() instanceof Pessoa q && q.quem().equals(estado.quem()) || e.getEntity() instanceof net.minecraft.world.entity.vehicle.Boat && estado.quem().equals("barco"))
				faz = I18n.exists("faz.quemsonha." + estado.etapa() + "_" + estado.quem()) ? estado.etapa() + "_" + estado.quem() : estado.quem();
		if (faz == null && estado.total() >= 0 && (estado.etapa().equals("jogar") && mc.player.getZ() < -23 || estado.etapa().equals("jogar3") && mc.player.getX() < -60) && mc.player.getMainHandItem().is(Coisas.I_BOLA))
			faz = "jogar";
		if (faz == null || escura())
			return;
		String t = I18n.get("faz.quemsonha." + faz, nome), b = I18n.get("tela.quemsonha.botao_direito");
		int lb = f.width(b), l = lb + f.width(t) + 16, x = w / 2 - l / 2, y = h / 2 + 16;
		g.fill(x - 4, y - 4, x + l + 4, y + 12, 0x70100C08);
		g.fill(x - 1, y - 2, x + lb + 5, y + 10, 0xC0F0B860);
		g.drawString(f, b, x + 2, y, 0xFF2A1C0A, false);
		g.drawString(f, t, x + lb + 11, y, 0xFFFFF6E4);
	}

	/** cada momento com a sua letra: o dia a dia, a carta (flashback do bebe) e a maquina de escrever (flashback da estacao) */
	private static void falar(GuiGraphics g, Font f, int w, int h, float parte) {
		String t = ler(fala), quem = null, letra = letraFala;
		int i = t.indexOf('|');
		if (i > 0) {
			quem = t.substring(0, i);
			t = t.substring(i + 1);
		}
		boolean filme = Filme.passando();
		int cor = letra.equals("fala") ? 0xFFF8EA : letra.equals("maquina") ? 0xF2E4C6 : 0xFFE6C2, linha = letra.equals("carta") ? 17 : 15;
		float q = Math.min((falou + parte) / 7, (dura(fala) - falou - parte) / 9);
		int larg = Math.min(320, w - 40);
		var linhas = f.split(letra(t, letra), larg);
		while (linhas.size() > 1 && larg > 100 && f.split(letra(t, letra), larg - 6).size() == linhas.size())      // linhas parecidas, sem palavra sozinha embaixo
			larg -= 6;
		linhas = f.split(letra(t, letra), larg);
		float y = h - (filme ? h / 9F + 10 : 34) - linhas.size() * linha;
		int a = (int) (130 * Mth.clamp(q, 0, 1)), alto = (int) y - (quem == null ? 18 : 34), pe = filme ? h - h / 9 : h, meio = Math.min((int) y + 4, pe);
		g.fillGradient(0, alto, w, meio, 0x00100C08, a << 24 | 0x100C08);                  // um escurinho atras: da para ler ate com o fundo claro
		g.fill(0, meio, w, pe, a << 24 | 0x100C08);
		if (quem != null)
			texto(g, f, letra(quem, letra).getVisualOrderText(), w / 2F, y - linha, 0xF0B860, q);
		for (var l : linhas) {
			texto(g, f, l, w / 2F, y, cor, q);
			y += linha;
		}
	}

	/** o texto numa das letras de assets/quemsonha/font (ferramentas/gerar_fontes.py), na versao feita para a escala da interface */
	static Component letra(String t, String qual) {
		int e = Mth.clamp((int) Math.round(Minecraft.getInstance().getWindow().getGuiScale()), 1, 6);
		return Component.literal(t).withStyle(s -> s.withFont(QuemSonha.id(qual + "_" + e)));
	}

	/** no meio, encostado nos pontos da tela para nao borrar */
	static void texto(GuiGraphics g, Font f, FormattedCharSequence t, float x, float y, int cor, float forca) {
		int a = (int) (255 * Mth.clamp(forca, 0, 1));
		if (a < 8)
			return;
		double e = Minecraft.getInstance().getWindow().getGuiScale();
		g.pose().pushPose();
		g.pose().translate(Math.round((x - f.width(t) / 2F) * e) / e, Math.round(y * e) / e, 0);
		g.drawString(f, t, 0, 0, a << 24 | cor);
		g.pose().popPose();
	}

}
