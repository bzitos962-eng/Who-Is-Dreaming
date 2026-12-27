package quemsonha;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** O que o servidor conta para a tela, e o que a tela responde. */
public class Rede {
	/** um lugar em que da para mexer agora, e o nome do que se faz ali */
	public record Alvo(BlockPos onde, String faz) {
	}

	/** etapa da historia, quanto ja foi feito e de quanto (0 = nao conta), onde mexer, e com quem ("" = ninguem) */
	public record Estado(String etapa, int feito, int total, List<Alvo> alvos, String quem) implements CustomPacketPayload {
		public static final Type<Estado> TIPO = new Type<>(QuemSonha.id("estado"));
		static final StreamCodec<RegistryFriendlyByteBuf, Estado> CODIGO = StreamCodec.of((b, e) -> {
			b.writeUtf(e.etapa).writeVarInt(e.feito).writeVarInt(e.total).writeVarInt(e.alvos.size());
			for (Alvo a : e.alvos)
				b.writeBlockPos(a.onde).writeUtf(a.faz);
			b.writeUtf(e.quem);
		}, b -> {
			String t = b.readUtf();
			int f = b.readVarInt(), de = b.readVarInt(), n = b.readVarInt();
			List<Alvo> l = new ArrayList<>();
			for (int i = 0; i < n; i++)
				l.add(new Alvo(b.readBlockPos(), b.readUtf()));
			return new Estado(t, f, de, l, b.readUtf());
		});

		@Override
		public Type<Estado> type() {
			return TIPO;
		}
	}

	/** um acontecimento: "fala:chave", "tela:...", "filme:nome", "calar" */
	public record Aviso(String o) implements CustomPacketPayload {
		public static final Type<Aviso> TIPO = new Type<>(QuemSonha.id("aviso"));
		static final StreamCodec<RegistryFriendlyByteBuf, Aviso> CODIGO = StreamCodec.of((b, a) -> b.writeUtf(a.o), b -> new Aviso(b.readUtf()));

		@Override
		public Type<Aviso> type() {
			return TIPO;
		}
	}

	/** a tela avisa: "viu" (acabou o filme) */
	public record Pedido(String o) implements CustomPacketPayload {
		public static final Type<Pedido> TIPO = new Type<>(QuemSonha.id("pedido"));
		static final StreamCodec<RegistryFriendlyByteBuf, Pedido> CODIGO = StreamCodec.of((b, a) -> b.writeUtf(a.o), b -> new Pedido(b.readUtf(32)));

		@Override
		public Type<Pedido> type() {
			return TIPO;
		}
	}

	static void registrar() {
		PayloadTypeRegistry.playS2C().register(Estado.TIPO, Estado.CODIGO);
		PayloadTypeRegistry.playS2C().register(Aviso.TIPO, Aviso.CODIGO);
		PayloadTypeRegistry.playC2S().register(Pedido.TIPO, Pedido.CODIGO);
		ServerPlayNetworking.registerGlobalReceiver(Pedido.TIPO, (p, c) -> {
			if (QuemSonha.aqui(c.player().level()))
				Historia.pediu(c.player(), p.o);
		});
	}

	static void avisar(ServerPlayer j, String o) {
		mandar(j, new Aviso(o));
	}

	static void mandar(ServerPlayer j, CustomPacketPayload o) {
		if (ServerPlayNetworking.canSend(j, o.type()))
			ServerPlayNetworking.send(j, o);
	}
}
