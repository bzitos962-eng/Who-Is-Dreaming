package quemsonha.cliente;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.CatRenderer;
import quemsonha.Coisas;
import quemsonha.Historia;
import quemsonha.QuemSonha;
import quemsonha.Rede;

public class Cliente implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		quemsonha.Cachorro.naFrente = c -> Tela.alvos().stream().anyMatch(a -> c.distanceToSqr(a.onde().getCenter()) < 6);
		EntityRendererRegistry.register(Coisas.CACHORRO, Desenhos.DoCachorro::new);
		EntityRendererRegistry.register(Coisas.PESSOA, Desenhos.DaPessoa::new);
		EntityRendererRegistry.register(Coisas.GATO, CatRenderer::new);
		EntityRendererRegistry.register(Coisas.BOLA, Desenhos.DaBola::new);
		BlockRenderLayerMap.INSTANCE.putBlock(Coisas.QUADRO, RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(Coisas.VASO, RenderType.cutout());
		BlockRenderLayerMap.INSTANCE.putBlock(Coisas.BOX, RenderType.translucent());
		BlockRenderLayerMap.INSTANCE.putBlock(Coisas.SORO, RenderType.translucent());
		ClientPlayNetworking.registerGlobalReceiver(Rede.Estado.TIPO, (e, c) -> Tela.estado(e));
		ClientPlayNetworking.registerGlobalReceiver(Rede.Aviso.TIPO, (a, c) -> Tela.aviso(a.o()));
		ClientPlayConnectionEvents.DISCONNECT.register((h, mc) -> mc.execute(Tela::zerar));
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			Tela.tique(mc);
			Filme.tique(mc);
			Nevoa.tique(mc);
			if (QuemSonha.aqui(mc.level))                                                 // sem silencios longos: outra musica logo em seguida (no filme, so a cancao)
				mc.getMusicManager().nextSongDelay = Filme.passando() ? 100 : Math.min(mc.getMusicManager().nextSongDelay, 160);
		});
		HudRenderCallback.EVENT.register(Tela::desenhar);
		Historia.alvoNaTela = Tela::alvo;
	}
}
