package quemsonha.cliente;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.phys.Vec3;

/** Um flashback: quanto dura, quem aparece, por onde a camera olha e o que acontece em cada tique. */
interface Cena {
	int fim();

	/** o cenario ja carregou? */
	boolean pronto(ClientLevel m);

	void comecou(ClientLevel m);

	/** de onde se olha e para onde */
	Vec3[] quadro(double a);

	void cena(ClientLevel m, int t);

	SoundEvent musica();

	default float volume() {
		return 0.55F;
	}

	default String efeito() {
		return "lembranca";
	}

	/** 0 = olhos abertos, 1 = fechados */
	default float palpebra(float a) {
		return 0;
	}
}
