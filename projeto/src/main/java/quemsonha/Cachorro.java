package quemsonha;

import java.util.EnumSet;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.OpenDoorGoal;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.entity.animal.Wolf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** O parceiro. Nunca se machuca; segue quem joga, come, busca a bolinha, para para cheirar e leva ate as lembrancas. */
public class Cachorro extends Wolf {
	/** os cachorros para escolher, e o tamanho de cada um */
	public static final String[] PELOS = { "caramelo", "preto", "malhado", "cinza", "branco" };
	public static final float[] TAMANHO = { 1, 0.95F, 1, 1.08F, 0.9F };

	enum Modo { SEGUIR, IR, BUSCAR, GUIAR, FICAR }

	private static final EntityDataAccessor<Integer> SUJO = SynchedEntityData.defineId(Cachorro.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> PELO = SynchedEntityData.defineId(Cachorro.class, EntityDataSerializers.INT);
	private Modo modo = Modo.SEGUIR;
	private List<Vec3> caminho = List.of();
	private int ponto, tempo, cheira, come, preso, andando;
	private Vec3 inicio = Vec3.ZERO, antes = Vec3.ZERO;
	/** o fim do caminho e so um lugar (a praca, o lago): basta a pessoa chegar, com ou sem ele na frente */
	private boolean passeio;
	private Bola bola;
	private Runnable depois;

	public Cachorro(EntityType<? extends Cachorro> t, Level m) {
		super(t, m);
		setTame(true, false);
		setPersistenceRequired();
		if (getNavigation() instanceof GroundPathNavigation g) {
			g.setCanOpenDoors(true);
			g.setCanPassDoors(true);
		}
	}

	/** a pressa que da a mesma velocidade de uma pessoa andando */
	private static final double PASSO = 1.6;
	private boolean bebe, esperando;
	private int parou;
	private Vec3 ondeEstava = Vec3.ZERO, rumo = Vec3.ZERO;

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(0, new FloatGoal(this));
		goalSelector.addGoal(1, new OpenDoorGoal(this, true));
		goalSelector.addGoal(2, new Vontade());
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder b) {
		super.defineSynchedData(b);
		b.define(SUJO, 0);
		b.define(PELO, 0);
	}

	public int pelo() {
		return Math.floorMod(entityData.get(PELO), PELOS.length);
	}

	void vestir(int n) {
		entityData.set(PELO, n);
	}

	/** quanta lama tem no pelo, de 0 a 3 */
	public int sujo() {
		return entityData.get(SUJO);
	}

	void sujar(int n) {
		entityData.set(SUJO, n);
	}

	/** entra de novo no mundo, sendo o mesmo cachorro com a mesma ordem: para quando o jogo o perdeu de vista */
	void renascer(ServerLevel m, Vec3 v) {
		stopRiding();
		discard();
		unsetRemoved();
		moveTo(v.x, v.y, v.z, getYRot(), 0);
		m.addFreshEntity(this);
	}

	/** chegou onde a historia mandou e esta esperando ali */
	boolean parado() {
		return modo == Modo.FICAR;
	}

	/** o que ele leva na boca (dar a ordem antes: cada ordem nova esvazia a boca) */
	void naBoca(Item i) {
		setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(i));
	}

	/** parou com a tabua na boca, abanando o rabo: vem me pegar */
	void provocar() {
		ficar();
		naBoca(Coisas.TABUA);
		latir(SoundEvents.WOLF_PANT, 1, 1.2F);
	}

	// ---- ordens da historia

	void seguir() {
		mudar(Modo.SEGUIR, null);
	}

	void ficar() {
		mudar(Modo.FICAR, null);
	}

	/** vai ate la e entao faz alguma coisa */
	void ir(Vec3 onde, Runnable chegou) {
		mudar(Modo.IR, chegou);
		caminho = List.of(onde);
	}

	void buscar(Bola b, Runnable trouxe) {
		mudar(Modo.BUSCAR, trouxe);
		bola = b;
	}

	/** vai na frente, de ponto em ponto, e espera quem joga */
	void guiar(List<Vec3> pontos, Runnable chegou) {
		mudar(Modo.GUIAR, chegou);
		caminho = pontos;
		inicio = position();
		passeio = false;
	}

	/** vai junto ate um lugar: a historia segue assim que a pessoa chega la, mesmo que ela passe na frente dele */
	void levar(List<Vec3> pontos, Runnable chegou) {
		guiar(pontos, chegou);
		passeio = true;
	}

	void cheirar(int tiques) {
		cheira = tiques;
	}

	void comer(int tiques) {
		bebe = false;
		come = tiques;
	}

	/** como comer, mas so agua */
	void beber(int tiques) {
		come = tiques;
		bebe = true;
	}

	void pedir(boolean sim) {
		setIsInterested(sim);
	}

	void latir(SoundEvent s, float volume, float tom) {
		playSound(s, volume, tom);
	}

	void particulas(ParticleOptions p, int quantas) {
		if (level() instanceof ServerLevel m)
			m.sendParticles(p, getX(), getY() + 0.9, getZ(), quantas, 0.3, 0.25, 0.3, 0.02);
	}

	private void mudar(Modo m, Runnable d) {
		modo = m;
		depois = d;
		tempo = ponto = cheira = come = preso = andando = 0;
		getNavigation().stop();
		setInSittingPose(false);
		if (m != Modo.BUSCAR)
			setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
	}

	/** acabou a ordem: volta a seguir e avisa a historia (que pode dar outra ordem na hora) */
	private void acabou() {
		Runnable r = depois;
		mudar(Modo.SEGUIR, null);
		if (r != null)
			r.run();
	}

	private class Vontade extends Goal {
		Vontade() {
			setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
		}

		@Override
		public boolean canUse() {
			return true;
		}

		@Override
		public boolean requiresUpdateEveryTick() {
			return true;
		}

		@Override
		public void tick() {
			Player j = level().getNearestPlayer(Cachorro.this, 200);
			if (j == null)
				return;
			tempo++;
			if (isPassenger()) {                                                    // no barquinho: sentado, olhando a agua
				getNavigation().stop();
				return;
			}
			if (come > 0) {
				comendo();
				return;
			}
			if (cheira > 0) {
				cheirando();
				return;
			}
			double longe = distanceTo(j);
			Vec3 passo = j.position().subtract(ondeEstava).multiply(1, 0, 1);
			ondeEstava = j.position();
			rumo = passo.lengthSqr() > 4 ? Vec3.ZERO : rumo.scale(0.85).add(passo.scale(0.15));   // para onde a pessoa vem andando
			switch (modo) {
				case SEGUIR -> {
					Vec3 junto = longe < 16 && rumo.lengthSqr() > 0.006 && level().canSeeSky(j.blockPosition()) ? aoLado(j, rumo, 3) : null;
					if (junto != null) {                                                     // na rua, vai do lado dela, um pouco a frente
						double falta = junto.subtract(position()).horizontalDistance();
						if (tempo % 4 == 0)
							getNavigation().moveTo(junto.x, junto.y, junto.z, 1);
						getNavigation().setSpeedModifier(Math.clamp(PASSO - 0.5 + falta * 0.35, 0.9, 2.5));
						break;
					}
					olhar(j);
					if (longe > 16)
						aparecer(j);
					else if (longe > 4.5 && tempo % 5 == 0)
						getNavigation().moveTo(j, longe > 9 ? 1.5 : 1.15);
					else if (longe < 2.6)
						getNavigation().stop();
				}
				case FICAR -> olhar(j);
				case IR -> {
					Vec3 p = caminho.get(0);
					if (chegou(p, 1.3)) {
						getNavigation().stop();
						acabou();
					} else
						andar(p, getMainHandItem().is(Coisas.TABUA) ? 1.65 : 1.2);
				}
				case BUSCAR -> buscando(j);
				case GUIAR -> {
					if (level().getGameTime() % 5 == 0 && adiantar(j))
						tempo = preso = andando = 0;
					Vec3 p = caminho.get(ponto);
					boolean passou = ponto == caminho.size() - 1 && passou(j, p);
					if (passou && passeio) {
						acabou();
						break;
					}
					if (chegou(p, 1.6)) {
						if (ponto == caminho.size() - 1 && longe > 6) {                          // chegou primeiro: a historia so segue quando a pessoa chega perto dele
							getNavigation().stop();
							olhar(j);
							if (tempo % 80 == 40)
								latir(SoundEvents.WOLF_AMBIENT, 1, 1.2F);
							break;
						}
						if (++ponto >= caminho.size())
							acabou();
						tempo = preso = andando = 0;
					} else if (longe > 22 && !passou && j.position().distanceTo(p) < position().distanceTo(p) - 12) {   // a pessoa foi na frente e ele ficou la atras: alcanca
						aparecer(j);
					} else if (!passou && espera(j, p, longe)) {                              // quem joga ficou para tras: espera, chamando
						preso = andando = 0;                                                    // esperar nao e estar preso
						olhar(j);
						if (++parou < 50 || longe < 3.5) {
							getNavigation().stop();
							if (longe < 3.5)
								parou = 0;
						} else if (tempo % 6 == 0)                                               // demorou: volta para buscar, em vez de ficar plantado
							getNavigation().moveTo(j, PASSO);
						if (longe > 22)
							aparecer(j);
						if (tempo % 70 == 35)
							latir(SoundEvents.WOLF_AMBIENT, 0.8F, 1.25F);
					} else {
						Vec3 d = p.subtract(position()).multiply(1, 0, 1);
						Vec3 junto = rumo.lengthSqr() > 0.006 && getZ() < 700 && d.length() > 5 && longe < 7.5 && level().canSeeSky(j.blockPosition()) ? aoLado(j, p.subtract(j.position()), 4.5) : null;
						andar(junto == null ? p : junto, 1);
						getNavigation().setSpeedModifier(Math.clamp(PASSO + (2.4 - frente(j, p)) * 0.35, 0.6, 2.5));   // no passo da pessoa
						if (tempo % 12 == 0 && level() instanceof ServerLevel m)
							m.sendParticles(ParticleTypes.END_ROD, getX(), getY() + 0.3, getZ(), 1, 0.1, 0.1, 0.1, 0.005);
					}
				}
			}
		}

		/** quantos blocos ele esta na frente da pessoa, a caminho de p */
		private double frente(Player j, Vec3 p) {
			return j.position().subtract(p).horizontalDistance() - position().subtract(p).horizontalDistance();
		}

		/** para um pouco a frente e so volta a andar quando a pessoa encosta */
		private boolean espera(Player j, Vec3 p, double longe) {
			double f = frente(j, p);
			esperando = f > 0 && longe > 7.5 || f > (esperando ? 3.2 : 4.5);
			return esperando;
		}

		/** o lugar ao lado da pessoa, um pouco a frente dela; null se ali nao da para pisar */
		private Vec3 aoLado(Player j, Vec3 direcao, double frente) {
			Vec3 d = direcao.multiply(1, 0, 1).normalize(), lado = new Vec3(-d.z, 0, d.x);
			if (position().subtract(j.position()).dot(lado) < 0)
				lado = lado.scale(-1);
			for (int s : new int[] { 1, -1 }) {
				Vec3 v = j.position().add(d.scale(frente)).add(lado.scale(1.4 * s));
				if (level().noCollision(Cachorro.this, getBoundingBox().move(v.subtract(position()))) && level().getBlockState(BlockPos.containing(v).below()).isSolid())
					return v;
			}
			return null;
		}

		private void olhar(Player j) {
			getLookControl().setLookAt(j, 30, 40);
		}

		private void andar(Vec3 p, double pressa) {
			parou = 0;
			if ((tempo % 8 == 1 || getNavigation().isDone()) && !getNavigation().moveTo(p.x, p.y, p.z, pressa))
				getMoveControl().setWantedPosition(p.x, p.y, p.z, pressa);              // nao achou caminho: vai reto
			preso = position().distanceToSqr(antes) < 0.0004 ? preso + 1 : 0;
			antes = position();
			if (preso > 25 || ++andando > 900) {                                    // ficou preso de verdade: passa pelo que esta na frente, um passo so
				Vec3 d = p.subtract(position()).multiply(1, 0, 1), alvo = p;
				for (double k = 1.5; k < d.length(); k += 1) {
					Vec3 v = position().add(d.normalize().scale(k));
					if (level().noCollision(Cachorro.this, getBoundingBox().move(v.subtract(position()))) && level().getBlockState(BlockPos.containing(v).below()).blocksMotion()) {
						alvo = v;
						break;
					}
				}
				moveTo(alvo.x, alvo.y, alvo.z, getYRot(), 0);
				preso = andando = 0;
			}
		}

		/** a pessoa ja esta mais adiante no caminho? entao ele tambem nao precisa passar pelos pontos de tras */
		private boolean adiantar(Player j) {
			if (getZ() > 700)                                                       // no mundo desaparecido o chao so nasce por onde ele passa
				return false;
			int n = ponto;
			while (n < caminho.size() - 1 && doTrecho(j, n + 1) < doTrecho(j, n) - 0.3)
				n++;
			if (distanceTo(j) > 8)                                                  // cortou caminho: vale o trecho mais perto dela
				for (int i = n + 1; i < caminho.size(); i++)
					if (doTrecho(j, i) < doTrecho(j, n) - 0.3)
						n = i;
			boolean mudou = n != ponto;
			ponto = n;
			return mudou;
		}

		/** quanto do trecho que termina no ponto i a pessoa ja andou: 0 = no comeco, 1 = no fim ou depois */
		private double andou(Player j, int i) {
			Vec3 a = i == 0 ? inicio : caminho.get(i - 1), d = caminho.get(i).subtract(a).multiply(1, 0, 1);
			return d.lengthSqr() < 0.01 ? 1 : Math.clamp(j.position().subtract(a).dot(d) / d.lengthSqr(), 0, 1);
		}

		private double doTrecho(Player j, int i) {
			Vec3 a = i == 0 ? inicio : caminho.get(i - 1);
			return a.add(caminho.get(i).subtract(a).scale(andou(j, i))).subtract(j.position()).horizontalDistance();
		}

		private boolean passou(Player j, Vec3 p) {
			return j.position().subtract(p).horizontalDistance() < 4 || andou(j, ponto) >= 1;
		}

		private boolean chegou(Vec3 p, double perto) {
			return position().subtract(p).horizontalDistance() < perto && Math.abs(getY() - p.y) < 1.6;
		}

		private void buscando(Player j) {
			if (getMainHandItem().isEmpty()) {
				if (bola == null || bola.isRemoved()) {
					pegou();
				} else {
					Vec3 p = bola.position();
					if (distanceTo(bola) < 1.3 || tempo > 200) {
						bola.discard();
						pegou();
					} else if (tempo > 6 && tempo % 4 == 0)
						getNavigation().moveTo(p.x, p.y, p.z, 1.75);
				}
			} else if (distanceTo(j) < 2.4 || tempo > 240) {
				getNavigation().stop();
				acabou();
			} else if (tempo % 5 == 0)
				getNavigation().moveTo(j, 1.45);
		}

		private void pegou() {
			setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Coisas.I_BOLA));
			latir(SoundEvents.WOLF_SHAKE, 0.4F, 1.4F);
			tempo = 0;
		}

		private void comendo() {
			getNavigation().stop();
			baixar();
			if (--come % 6 == 0) {
				latir(bebe ? SoundEvents.GENERIC_DRINK : SoundEvents.GENERIC_EAT, 0.4F, 1.2F + random.nextFloat() * 0.3F);
				if (level() instanceof ServerLevel m) {
					Vec3 v = position().add(Vec3.directionFromRotation(0, getYRot()).scale(0.7));
					m.sendParticles(bebe ? ParticleTypes.SPLASH : new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Coisas.RACAO)), v.x, v.y + 0.3, v.z, 3, 0.1, 0.05, 0.1, 0.03);
				}
			}
		}

		private void cheirando() {
			getNavigation().stop();
			baixar();
			if (--cheira % 14 == 0)
				latir(SoundEvents.FOX_SNIFF, 0.8F, 0.8F + random.nextFloat() * 0.2F);
		}

		private void baixar() {
			Vec3 v = position().add(Vec3.directionFromRotation(0, getYRot()).scale(0.9));
			getLookControl().setLookAt(v.x, v.y - 0.3, v.z, 30, 60);
		}
	}

	/** ficou longe demais: reaparece atras de quem joga */
	private void aparecer(Player j) {
		Vec3 v = Vec3.directionFromRotation(0, j.getYRot()).scale(-2.5);
		for (Vec3 p : List.of(j.position().add(v), j.position()))
			if (level().noCollision(this, getBoundingBox().move(p.subtract(position()))) && !level().getBlockState(BlockPos.containing(p).below()).isAir()) {
				moveTo(p.x, p.y, p.z, j.getYRot(), 0);
				getNavigation().stop();
				return;
			}
	}

	@Override
	public InteractionResult interactAt(Player j, Vec3 v, InteractionHand h) {
		return InteractionResult.PASS;
	}

	@Override
	public InteractionResult mobInteract(Player j, InteractionHand h) {
		if (h != InteractionHand.MAIN_HAND)
			return InteractionResult.PASS;
		if (j instanceof ServerPlayer s)
			Historia.carinho(s, this);
		return InteractionResult.sidedSuccess(level().isClientSide);
	}

	@Override
	public boolean hurt(DamageSource d, float q) {
		return false;
	}

	@Override
	public boolean isInvulnerableTo(DamageSource d) {
		return true;
	}

	@Override
	public boolean isFood(ItemStack i) {
		return false;
	}

	/** na tela: ele esta na frente de uma tarefa? Entao o clique passa por ele e chega nela */
	public static java.util.function.Predicate<Cachorro> naFrente = c -> false;

	@Override
	public boolean isPickable() {
		return super.isPickable() && !(level().isClientSide && naFrente.test(this));
	}

	/** longe demais, o jogo soltaria a guia (ela sumia e voltava): aqui ela so estica */
	@Override
	public void leashTooFarBehaviour() {
	}

	/** a guia da historia nunca cai no chao como item */
	@Override
	public void dropLeash(boolean avisa, boolean cai) {
		super.dropLeash(avisa, false);
	}

	@Override
	protected SoundEvent getAmbientSound() {
		return random.nextInt(4) == 0 ? SoundEvents.WOLF_PANT : null;
	}

	@Override
	protected void dropAllDeathLoot(ServerLevel m, DamageSource d) {
	}
}
