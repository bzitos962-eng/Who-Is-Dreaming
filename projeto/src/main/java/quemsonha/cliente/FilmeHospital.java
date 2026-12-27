package quemsonha.cliente;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import quemsonha.Coisas;
import quemsonha.Pessoa;

/** O hospital, pelos olhos de quem esta deitado. Capitulo 5: a enfermeira, a familia e ela. Capitulo 6 (adeus): so ela, e a despedida. */
class FilmeHospital implements Cena {
	private static final int Z = 200;                                                      // Filme.v soma 400; o quarto fica em 600
	private final boolean adeus;
	private Pessoa ela, enfermeira, filho, neta;
	private int bip;

	FilmeHospital(boolean adeus) {
		this.adeus = adeus;
	}

	@Override
	public int fim() {
		return adeus ? 1120 : 1330;
	}

	@Override
	public SoundEvent musica() {
		return Coisas.ADEUS;
	}

	@Override
	public float volume() {
		return adeus ? 0.5F : 0.26F;
	}

	@Override
	public String efeito() {
		return "leito3";
	}

	@Override
	public boolean pronto(ClientLevel m) {
		return m.getBlockState(BlockPos.containing(v(4.5, 0, 2.5))).is(Coisas.LEITO);
	}

	private static Vec3 v(double x, double y, double z) {
		return Filme.v(x, y, Z + z);
	}

	@Override
	public void comecou(ClientLevel m) {
		ela = Filme.ela = Filme.pessoa(m, "ela_velha", Pessoa.SENTADA);
		if (adeus)
			return;
		enfermeira = Filme.pessoa(m, "enfermeira", Pessoa.MAOS);
		filho = Filme.pessoa(m, "filho_adulto", Pessoa.PARADA);
		neta = Filme.pessoa(m, "neta", Pessoa.PARADA);
	}

	private static final Vec3 OLHO = v(4.5, 0.98, 1.05), PE = v(4.4, 0.95, 5.2), MONITOR = v(2.7, 1.12, 2.5), ELA = v(6.05, 1.02, 2.45), TETO = v(4.5, 2.9, 3.4);

	private static Vec3 vira(double a, Object... p) {
		Vec3 r = (Vec3) p[0];
		for (int i = 1; i < p.length; i += 2)
			r = r.lerp((Vec3) p[i + 1], Filme.suave(a, (Integer) p[i], (Integer) p[i] + 45));
		return r;
	}

	@Override
	public Vec3[] quadro(double a) {
		Vec3 olha = adeus ? vira(a, TETO, 70, ELA, 860, PE) : vira(a, TETO, 60, MONITOR, 270, PE, 760, ELA);
		return new Vec3[] { OLHO.add(0, Math.sin(a * 0.05) * 0.008, 0), olha };                    // a respiracao
	}

	@Override
	public float palpebra(float a) {
		double p = 1 - 0.75 * Filme.suave(a, 20, 60) - 0.25 * Filme.suave(a, 80, 110) + 0.7 * Filme.suave(a, 62, 70) * (1 - Filme.suave(a, 72, 82));
		for (int b : adeus ? new int[] { 300, 470, 640, 760 } : new int[] { 330, 610, 980 })              // piscadas, cada vez mais demoradas
			p += 0.95 * Filme.suave(a, b, b + 7) * (1 - Filme.suave(a, b + 9, b + (adeus ? 34 : 20)));
		p += adeus ? 0.35 * Filme.suave(a, 780, 880) + 0.65 * Filme.suave(a, 960, 1060) : Filme.suave(a, 1190, 1280);
		return (float) Mth.clamp(p, 0, 1);
	}

	private static void ver(int quanto) {
		Nevoa.efeito("leito" + quanto);
	}

	@Override
	public void cena(ClientLevel m, int t) {
		int ritmo = !adeus ? 23 : t < 700 ? 26 : t < 880 ? 34 : 46;                               // o coracao, cada vez mais calmo
		if (--bip <= 0 && (!adeus || t < 1000)) {
			bip = ritmo;
			Filme.som(Coisas.BIP, adeus ? 0.2F * Mth.clamp((1000 - t) / 250F, 0, 1) : t > 1190 ? 0.12F : 0.24F, 1);
		}
		if (adeus)
			despedida(t);
		else
			visita(t);
		Filme.andar(ela, v(adeus ? 6.0 : 6.25, 0.0, 2.45), false, 102);
		Filme.olhar(ela, 8 + (float) Math.sin(t * 0.06) * 3);
		ela.yHeadRot = ela.getYRot() + 33;                                                    // olhando para ele
		if (t > (adeus ? 100 : 740))
			chorar(m, t);
	}

	/** as lagrimas nascem nos dois olhos e escorrem pelo rosto; de vez em quando um solucinho */
	private void chorar(ClientLevel m, int t) {
		double g = Math.toRadians(ela.yHeadRot), fx = -Math.sin(g), fz = Math.cos(g);
		if (t % 170 < 24)                                                                         // o soluco: a cabeca treme de leve
			ela.setXRot(ela.getXRot() + (float) Math.sin(t * 1.9) * 2.2F);
		for (int olho = -1; olho <= 1; olho += 2)
			if ((t + (olho > 0 ? 11 : 0)) % 26 == 0) {
				double lado = olho * 0.088;
				Lagrima.cair(m, ela.getX() + fx * 0.265 + fz * lado, ela.getY() + OLHOS, ela.getZ() + fz * 0.265 - fx * lado);
			}
	}

	private static final double OLHOS = 1.5;

	private void visita(int t) {
		switch (t) {
			case 30 -> Tela.aviso("fala:leito1");
			case 75 -> ver(2);
			case 100 -> ver(1);
			case 115 -> {
				ver(0);
				Tela.aviso("fala:leito2");
			}
			case 290 -> Tela.aviso("fala:leito3");
			case 385 -> Tela.aviso("fala:leito4");
			case 395 -> {
				neta.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Coisas.I_BARQUINHO));
				neta.pose(Pessoa.ACENA);
			}
			case 500 -> Tela.aviso("fala:leito5");
			case 590 -> Tela.aviso("fala:leito6");
			case 780 -> ela.pose(Pessoa.CARINHO);
			case 810 -> Tela.aviso("fala:leito7");
			case 930 -> Tela.aviso("fala:leito8");
			case 1130 -> ver(1);
			case 1170 -> ver(3);
			case 1240 -> Filme.som(SoundEvents.WOLF_AMBIENT, 0.1F, 1.1F);                              // la longe, um latido conhecido
			default -> {
			}
		}
		Filme.andar(enfermeira, v(3.15 - 0.15 * Filme.suave(t, 200, 260), 0, 3.5 + 0.6 * Filme.suave(t, 640, 700)), false, t < 250 ? 150 : 208);
		Filme.olhar(enfermeira, t < 90 ? 20 : 14);
		Filme.andar(filho, v(4.05, 0, 5.3), false, 186);
		Filme.olhar(filho, 14);
		Filme.andar(neta, v(5.0, 0, 4.75), false, 172);
		Filme.olhar(neta, 2);
	}

	private void despedida(int t) {
		switch (t) {
			case 1 -> ela.pose(Pessoa.CARINHO);                                                     // segurando a mao dele
			case 80 -> ver(1);
			case 130 -> ver(0);
			case 230 -> Tela.aviso("fala:adeus1");
			case 360 -> ver(1);
			case 380 -> Tela.aviso("fala:adeus2");
			case 520 -> ver(2);
			case 660 -> Tela.aviso("fala:adeus3");
			case 700 -> ver(3);
			case 800 -> Tela.aviso("fala:adeus4");
			case 900 -> ver(4);
			default -> {
			}
		}
	}
}
