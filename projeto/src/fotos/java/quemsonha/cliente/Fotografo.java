package quemsonha.cliente;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import quemsonha.Bairro;
import quemsonha.Cachorro;
import quemsonha.Pessoa;
import quemsonha.Rede;

/**
 * So para testar (.\gradle.ps1 runFotos): abre o jogo numa janela escondida e sem som e obedece a run_fotos/roteiro.txt, linha por linha.
 * A primeira linha pode ser "novo" (apaga o mundo de teste). Ordens: cmd, espera, foto, filme, olha, vai, tecla, usa, alvo, quem, ate, botao, fim.
 */
public class Fotografo implements ClientModInitializer {
	private static float giros;
	private static final Logger LOG = LogUtils.getLogger();
	private static final Path ROTEIRO = Path.of("roteiro.txt"), SAIDA = Path.of("fotos");
	private static int lidas, espera, falta, passo, conta, limite, mirando, acabou, voltas, saiu;
	private static boolean escondida, aberto;
	private static String foto, filme, ate;
	private static Vec3 mira;
	/** andando de verdade, com as teclas: atras do cachorro (segue), ate um ponto (anda) ou no barco (leme) */
	private static String rumo, rumoFim;
	private static Vec3 destino, onde;
	private static double chega;
	private static int parado;

	@Override
	public void onInitializeClient() {
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			try {
				tique(mc);
			} catch (IOException e) {
				throw new IllegalStateException(e);
			}
		});
	}

	/** errou uma vez, para: o resto so repetiria o erro */
	private static void falhou(Minecraft mc, String o, Object... q) {
		LOG.error("FALHOU: " + o, q);
		acabou = 3;
		foto = "falhou";
	}

	private static void tique(Minecraft mc) throws IOException {
		if (acabou > 0 && --acabou == 0)
			mc.stop();
		if (acabou > 0 && foto == null)
			return;
		if (!escondida) {
			escondida = true;
			GLFW.glfwSetWindowTitle(mc.getWindow().getWindow(), "Quem Esta Sonhando: teste automatico (fecha sozinho)");
			GLFW.glfwHideWindow(mc.getWindow().getWindow());
			mc.options.pauseOnLostFocus = false;
		}
		if (foto != null) {
			Files.createDirectories(SAIDA);
			try (NativeImage n = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
				n.writeToFile(SAIDA.resolve(foto + ".png"));
			}
			foto = null;
		}
		List<String> l = Files.readAllLines(ROTEIRO);
		if (!aberto && mc.screen instanceof Canil && mc.getOverlay() == null) {           // a primeira tela do jogo
			if (!l.get(0).startsWith("menu")) {
				Canil.escolheu = true;
				mc.setScreen(new Inicio());
				return;
			}
			switch (++espera) {
				case 20 -> foto = "canil";
				case 25 -> apertar(mc, "cao.cinza");
				case 32 -> foto = "canil2";
				case 40 -> {
					espera = 0;
					apertar(mc, "comecar");
				}
				default -> {
				}
			}
			return;
		}
		if (!aberto && l.get(0).equals("capa")) {                                       // a rua com o cachorro passeando, sem botoes: para a capa e o icone
			if (mc.getOverlay() != null)
				return;
			if (++espera == 1)
				mc.setScreen(new net.minecraft.client.gui.screens.Screen(net.minecraft.network.chat.Component.empty()) {
					@Override
					public void render(net.minecraft.client.gui.GuiGraphics g, int mx, int my, float parte) {
						Fundo.desenhar(g, mx, my);
					}
				});
			if (espera == 2)
				mouse(mc, 900, 560);
			if (espera % 30 == 0)
				foto = "c" + String.format("%03d", espera);
			if (espera == 640)
				mc.stop();
			return;
		}
		if (!aberto && l.get(0).equals("passeio")) {                                    // so o menu: fotos ao longo do passeio do cachorro, depois as opcoes
			if (mc.getOverlay() != null || espera == 0 && !(mc.screen instanceof TitleScreen))
				return;
			if (espera == 1 || espera == 100 || espera == 500)                          // o mouse, so para o jogo (nao mexe no do computador)
				mouse(mc, espera == 1 ? 1200 : espera == 100 ? 640 : 60, espera == 1 ? 80 : espera == 100 ? 330 : 650);
			if (++espera % 40 == 0 && espera <= 840)
				foto = "p" + String.format("%03d", espera);
			if (espera == 325 || espera == 580) {                                        // carinho no cachorro do menu, andando ou sentado
				boolean fez = false;
				for (int x = 0; x < mc.screen.width && !fez; x += 6)
					fez = Fundo.carinho(x, mc.screen.height * 0.8);
				LOG.info("CHEGOU carinho no menu {}", fez);
			}
			if (espera == 332)
				foto = "carinho";
			if (espera == 850)
				mc.setScreen(new net.minecraft.client.gui.screens.options.OptionsScreen(mc.screen, mc.options));
			if (espera == 870)
				foto = "opcoes";
			if (espera == 880)
				mc.stop();
			return;
		}
		if (!aberto && l.get(0).startsWith("menu")) {                                    // "menu continuar" ou "menu novo": pelos botoes, como a pessoa faz
			if (mc.getOverlay() != null || espera == 0 && !(mc.screen instanceof TitleScreen))
				return;
			boolean novo = l.get(0).endsWith("novo");
			switch (++espera) {
				case 20 -> foto = "menu";
				case 25 -> apertar(mc, "historia");
				case 35 -> foto = "escolha";
				case 40 -> apertar(mc, novo ? "novo" : "continuar");
				case 50 -> foto = novo ? "certeza" : null;
				case 55 -> {
					if (mc.screen instanceof Escolha e && e.certeza)   // sem nada salvo, nao pergunta
						apertar(mc, "sim");
					if (!novo)
						espera = 199;
				}
				case 200, 91 -> {
					espera = 0;
					lidas = 1;
					aberto = true;
				}
				default -> {
				}
			}
			return;
		}
		if (!aberto) {
			if (!(mc.screen instanceof TitleScreen) || mc.getOverlay() != null)
				return;
			if (l.get(0).equals("novo")) {
				Path m = Path.of("saves/quem_esta_sonhando");
				if (Files.exists(m))
					try (var a = Files.walk(m)) {
						a.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
					}
			}
			if (++espera == 20)
				foto = "menu";
			if (espera < 25)
				return;
			espera = 0;
			aberto = true;
			Entrada.abrir(mc);
			return;
		}
		if (saiu > 0) {                                                                // "sair": salvar e voltar ao menu, como no botao da pausa
			if (++saiu == 30)
				foto = "de_volta";
			if (saiu == 40)
				mc.stop();
			return;
		}
		if (mc.player == null || mc.level == null) {
			if (++limite % 600 == 0)
				LOG.info("PARADO na tela {}", mc.screen);
			return;
		}
		if (mira != null) {                                                            // vira a cabeca, espera um instante e clica de verdade
			olhar(mc, mira);
			if (--mirando == 0) {
				LOG.info("CLICA em {}", mc.hitResult == null ? null : mc.hitResult.getType() == HitResult.Type.BLOCK ? ((net.minecraft.world.phys.BlockHitResult) mc.hitResult).getBlockPos() : mc.hitResult.getLocation());
				KeyMapping.click(mc.options.keyUse.getDefaultKey());
				mira = null;
				espera = 6;
			}
			return;
		}
		if (Filme.passando())                                                               // ninguem pode dar tranco no filme
			for (quemsonha.Pessoa q : Filme.ELENCO)
				if (q != null) {
					float giro = Math.abs(net.minecraft.util.Mth.wrapDegrees(q.yBodyRot - q.yBodyRotO)), cabeca = Math.abs(net.minecraft.util.Mth.wrapDegrees(q.yHeadRot - q.yHeadRotO));
					giros += giro;
					if (Filme.t % 100 == 0) {
						LOG.info("GIRO no filme ate {}: {} graus", Filme.t, (int) giros);
					}
					if (Filme.t > 2 && (giro > 9.5F || cabeca > 13))
						LOG.info("TRANCO em {} de {}: corpo {} cabeca {}", Filme.t, q.quem(), giro, cabeca);
				}
		if (filme != null) {
			if (conta % passo == 0)
				foto = filme + "_" + String.format("%03d", conta);
			if (++conta >= falta)
				filme = null;
			return;
		}
		if (rumo != null) {
			rumar(mc);
			return;
		}
		if (ate != null) {
			if (!Tela.etapa().equals(ate)) {
				if (--limite > 0)
					return;
				falhou(mc, "esperava a etapa {} e esta em {}", ate, Tela.etapa());
			} else
				LOG.info("CHEGOU em {}", ate);
			ate = null;
		}
		if (espera > 0) {
			espera--;
			return;
		}
		while (lidas < l.size() && espera == 0 && filme == null && foto == null && mira == null && ate == null && rumo == null)
			faz(mc, l.get(lidas++).trim());
	}

	private static void solta(Minecraft mc) {
		for (String k : List.of("forward", "left", "right", "jump"))
			tecla(mc, k).setDown(false);
		rumo = null;
	}

	private static void rumar(Minecraft mc) {
		if (Tela.etapa().equals(rumoFim)) {
			LOG.info("CHEGOU em {}", rumoFim);
			solta(mc);
			return;
		}
		if (--limite < 0) {
			String q = rumo;
			solta(mc);
			falhou(mc, "{} nao chegou em {} (etapa {}), parou em {}", q, rumoFim == null ? destino : rumoFim, Tela.etapa(), mc.player.position());
			return;
		}
		Vec3 eu = mc.player.position();
		if (rumo.equals("segue"))
			for (Entity e : mc.level.entitiesForRendering())
				if (e instanceof Cachorro)
					destino = e.position();
		double d = Math.hypot(destino.x - eu.x, destino.z - eu.z);
		if (!rumo.equals("segue") && d < chega) {
			LOG.info("CHEGOU ao ponto {}", destino);
			solta(mc);
			return;
		}
		if (rumo.equals("leme")) {
			Entity b = mc.player.getVehicle();
			if (b == null)
				return;
			float erro = net.minecraft.util.Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(destino.z - eu.z, destino.x - eu.x)) - 90 - b.getYRot());
			tecla(mc, "left").setDown(erro < -6);
			tecla(mc, "right").setDown(erro > 6);
			tecla(mc, "forward").setDown(Math.abs(erro) < 50);
			mc.player.setYRot(b.getYRot());
			mc.player.setXRot(12);
			return;
		}
		boolean anda = d > (rumo.equals("segue") ? 2.6 : chega);
		if (rumo.equals("anda") && limite % 20 == 0)                                         // o cachorro vai do lado, um pouco a frente?
			for (Entity e : mc.level.entitiesForRendering())
				if (e instanceof Cachorro) {
					Vec3 r = destino.subtract(eu).multiply(1, 0, 1).normalize(), c = e.position().subtract(eu);
					LOG.info(String.format("LADO frente %.1f lado %.1f", c.dot(r), c.dot(new Vec3(-r.z, 0, r.x))));
				}
		mc.player.setYRot((float) Math.toDegrees(Math.atan2(destino.z - eu.z, destino.x - eu.x)) - 90);
		mc.player.setXRot(12);
		tecla(mc, "forward").setDown(anda);
		tecla(mc, "jump").setDown(anda && mc.player.horizontalCollision);
		parado = anda && onde != null && onde.subtract(eu).horizontalDistance() < 0.03 ? parado + 1 : 0;
		onde = eu;
		if (parado > 50) {
			LOG.info("EMPACOU em {} indo para {}", eu, destino);
			ir(mc, destino);
			parado = 0;
		}
	}

	private static void mouse(Minecraft mc, double x, double y) {
		try {
			for (String n : List.of("xpos", "ypos")) {
				var c = net.minecraft.client.MouseHandler.class.getDeclaredField(n);
				c.setAccessible(true);
				c.setDouble(mc.mouseHandler, n.equals("xpos") ? x : y);
			}
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException(e);
		}
	}

	private static void apertar(Minecraft mc, String o) {
		for (var w : mc.screen.children())
			if (w instanceof Button b && b.getMessage().getString().equals(net.minecraft.network.chat.Component.translatable("tela.quemsonha." + (o.contains(".") ? o : "menu." + o)).getString())) {
				LOG.info("APERTA {}", o);
				b.onPress();
				return;
			}
		falhou(mc, "sem o botao {}", o);
	}

	private static void olhar(Minecraft mc, Vec3 v) {
		Vec3 d = v.subtract(mc.player.getEyePosition());
		mc.player.setYRot((float) Math.toDegrees(Math.atan2(d.z, d.x)) - 90);
		mc.player.setXRot((float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())));
	}

	private static void ir(Minecraft mc, Vec3 v) {
		mc.player.connection.sendCommand(String.format(Locale.ROOT, "tp @s %.2f %.2f %.2f", v.x, v.y, v.z));
	}

	/** acha um lugar de pe, perto, de onde da para ver e alcancar o alvo; se nao houver, o jogador tambem nao teria */
	private static void alvo(Minecraft mc, int qual) {
		var alvos = Tela.alvos();
		if (alvos.size() <= qual) {
			falhou(mc, "sem alvo {} na etapa {}", qual, Tela.etapa());
			return;
		}
		Rede.Alvo a = alvos.get(qual);
		var forma = mc.level.getBlockState(a.onde()).getShape(mc.level, a.onde());
		Vec3 c = forma.isEmpty() ? Vec3.atCenterOf(a.onde()) : forma.bounds().getCenter().add(Vec3.atLowerCornerOf(a.onde()));
		double piso = a.onde().getY() > 120 ? 144 : 64;
		for (double r = 1.2; r < 3; r += 0.4)
			for (int g = 0; g < 360; g += 30) {
				Vec3 p = new Vec3(c.x + r * Math.cos(Math.toRadians(g)), piso, c.z + r * Math.sin(Math.toRadians(g)));
				if (!mc.level.noBlockCollision(mc.player, new AABB(p.x - 0.3, piso + 0.01, p.z - 0.3, p.x + 0.3, piso + 1.8, p.z + 0.3)))
					continue;
				var h = mc.level.clip(new ClipContext(p.add(0, 1.62, 0), c.add(c.subtract(p.add(0, 1.62, 0)).scale(0.15)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
				if (h.getType() != HitResult.Type.BLOCK || !Bairro.principal(h.getBlockPos()).equals(a.onde()))
					continue;
				ir(mc, p);
				mira = c;
				mirando = 8;
				LOG.info("ALVO {} em {}", a.faz(), a.onde());
				return;
			}
		falhou(mc, "nao da para alcancar {} em {}", a.faz(), a.onde());
	}

	private static void faz(Minecraft mc, String o) {
		if (o.isEmpty() || o.startsWith("#") || o.equals("novo"))
			return;
		LOG.info("ROTEIRO {}  [{}]", o, Tela.etapa());
		String[] p = o.split(" ");
		switch (p[0]) {
			case "cmd" -> mc.player.connection.sendCommand(o.substring(4));
			case "espera" -> espera = Integer.parseInt(p[1]);
			case "foto" -> foto = p[1];
			case "filme" -> {                                                          // filme nome tiques passo
				filme = p[1];
				falta = Integer.parseInt(p[2]);
				passo = Integer.parseInt(p[3]);
				conta = 0;
			}
			case "olha" -> {
				mc.player.setYRot(Float.parseFloat(p[1]));
				mc.player.setXRot(Float.parseFloat(p[2]));
			}
			case "vai" -> ir(mc, new Vec3(Double.parseDouble(p[1]), Double.parseDouble(p[2]), Double.parseDouble(p[3])));
			case "segue" -> {                                                          // segue etapa tiques
				rumo = "segue";
				rumoFim = p[1];
				limite = Integer.parseInt(p[2]);
			}
			case "anda", "leme" -> {                                                   // anda x z raio tiques; leme = o mesmo, remando
				rumo = p[0];
				rumoFim = null;
				destino = new Vec3(Double.parseDouble(p[1]), mc.player.getY() > 120 ? 144 : 64, Double.parseDouble(p[2]));
				chega = Double.parseDouble(p[3]);
				limite = Integer.parseInt(p[4]);
			}
			case "barco" -> mc.level.entitiesForRendering().forEach(e -> {
				if (e instanceof net.minecraft.world.entity.vehicle.Boat) {
					mira = e.position().add(0, 0.3, 0);
					mirando = 8;
				}
			});
			case "tecla" -> tecla(mc, p[1]).setDown(p[2].equals("1"));
			case "usa" -> KeyMapping.click(mc.options.keyUse.getDefaultKey());
			case "alvo" -> alvo(mc, p.length > 1 ? Integer.parseInt(p[1]) : 0);
			case "enquanto" -> {                                                       // enquanto etapa: vai fazendo o que houver para fazer nela
				if (Tela.etapa().equals(p[1])) {
					if (++voltas > 40)
						falhou(mc, "{} nao acaba", p[1]);
					lidas--;
					alvo(mc, 0);
				}
			}
			case "perto" -> mc.level.entitiesForRendering().forEach(e -> {             // o cachorro veio junto?
				if (e instanceof Cachorro c) {
					LOG.info("PERTO: cachorro a {} blocos", mc.player.distanceTo(c));
					if (mc.player.distanceTo(c) > Float.parseFloat(p[1]))
						falhou(mc, "o cachorro ficou para tras, a {} blocos", mc.player.distanceTo(c));
				}
			});
			case "preso" -> mc.level.entitiesForRendering().forEach(e -> {             // a guia tem de continuar presa, mesmo de longe
				if (e instanceof Cachorro c) {
					LOG.info("PRESO {} a {} blocos", c.isLeashed(), mc.player.distanceTo(c));
					if (!c.isLeashed())
						falhou(mc, "a guia se soltou a {} blocos", mc.player.distanceTo(c));
				}
			});
			case "bola" -> mc.level.entitiesForRendering().forEach(e -> {
				if (e instanceof quemsonha.Bola)
					olhar(mc, e.position().add(0, 0.1, 0));
			});
			case "cachorro" -> mc.level.entitiesForRendering().forEach(e -> {          // so olha para ele
				if (e instanceof Cachorro)
					olhar(mc, e.position().add(0, 0.5, 0));
			});
			case "ate" -> {                                                            // ate etapa tiques: espera a historia chegar la
				ate = p[1];
				limite = Integer.parseInt(p[2]) + 700;                                    // o objetivo espera a conversa acabar
			}
			case "quem" -> {
				for (Entity e : mc.level.entitiesForRendering())
					if (e instanceof Cachorro && p[1].equals("cachorro") || e instanceof Pessoa q && q.quem().equals(p[1])) {
						if (e.distanceTo(mc.player) > 3)
							ir(mc, p.length > 3 ? new Vec3(Double.parseDouble(p[2]), 64, Double.parseDouble(p[3])) : e.position().add(1.5, 0, 0.6));
						mira = e.position().add(0, e.getBbHeight() * 0.7, 0);
						mirando = 8;
						return;
					}
				falhou(mc, "nao achei {}", p[1]);
			}
			case "botao" -> mc.screen.children().stream().filter(Button.class::isInstance).findFirst().ifPresent(b -> ((Button) b).onPress());
			case "onde" -> {
				LOG.info("EU {} {}", mc.player.position(), mc.level.getDayTime());
				mc.level.entitiesForRendering().forEach(e -> LOG.info("  {} {}", e.getType(), e.position()));
			}
			case "gui" -> mc.options.hideGui = p[1].equals("0");
			case "pausa" -> mc.pauseGame(false);
			case "sair" -> {
				mc.level.disconnect();
				mc.disconnect();
				mc.setScreen(new TitleScreen());
				saiu = 1;
			}
			case "fim" -> mc.stop();
			default -> falhou(mc, "nao entendi {}", o);
		}
	}

	private static KeyMapping tecla(Minecraft mc, String n) {
		for (KeyMapping k : mc.options.keyMappings)
			if (k.getName().endsWith(n))
				return k;
		throw new IllegalArgumentException(n);
	}
}
