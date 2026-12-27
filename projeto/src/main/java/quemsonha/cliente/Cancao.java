package quemsonha.cliente;

import java.util.concurrent.CompletableFuture;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;

/** A musica de um filme: comeca no ponto pedido (para continuar de onde estava, se o computador trocar a saida de som) e some aos poucos junto com a cena. */
class Cancao extends AbstractTickableSoundInstance {
	private final float cheio, segundos;

	Cancao(SoundEvent s, float volume, float segundos) {
		super(s, SoundSource.MASTER, SoundInstance.createUnseededRandom());
		cheio = this.volume = volume;
		this.segundos = segundos;
		relative = true;
		attenuation = Attenuation.NONE;
	}

	@Override
	public void tick() {
		volume = cheio * Mth.clamp(Filme.falta() / 40F, 0.02F, 1);
	}

	@Override
	public CompletableFuture<AudioStream> getAudioStream(SoundBufferLibrary l, ResourceLocation id, boolean repete) {
		return l.getStream(id, repete).thenApply(a -> {
			try {
				var f = a.getFormat();
				for (long pular = (long) (segundos * f.getSampleRate()) * f.getFrameSize(); pular > 0;) {
					int leu = a.read((int) Math.min(pular, 16384)).remaining();
					if (leu == 0)
						break;
					pular -= leu;
				}
			} catch (java.io.IOException e) {
				throw new java.util.concurrent.CompletionException(e);
			}
			return a;
		});
	}
}
