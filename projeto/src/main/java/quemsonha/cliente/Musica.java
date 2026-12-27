package quemsonha.cliente;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.sounds.SoundSource;

/** A musica de fundo do Minecraft: abaixa aos poucos em vez de cortar. */
class Musica {
	static void sumir(Minecraft mc) {
		if (mc.getMusicManager().currentMusic instanceof AbstractSoundInstance m) {
			m.volume *= 0.85F;
			if (m.volume < 0.02F) {
				mc.getMusicManager().stopPlaying();
				return;
			}
			mc.getSoundManager().updateSourceVolume(SoundSource.MUSIC, mc.options.getSoundSourceVolume(SoundSource.MUSIC));
		}
	}
}
