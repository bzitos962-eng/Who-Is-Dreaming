package quemsonha;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Gente: os vizinhos (ficam no lugar e olham para quem passa) e as pessoas dos flashbacks (guiadas pelo filme, so na tela). */
public class Pessoa extends PathfinderMob {
	public static final int PARADA = 0, COM_BEBE = 1, ABAIXADA = 2, MAOS = 3, ACENA = 4, SENTADA = 5, NADANDO = 6, SEGURA = 7, CARINHO = 8;
	private static final EntityDataAccessor<String> QUEM = SynchedEntityData.defineId(Pessoa.class, EntityDataSerializers.STRING);
	private static final EntityDataAccessor<Integer> POSE = SynchedEntityData.defineId(Pessoa.class, EntityDataSerializers.INT);
	/** no filme: quem manda no corpo e a camera */
	public boolean guiada;
	/** de 0 a 1: o quanto o corpo esta em cada pose (uma sai enquanto a outra entra, sem saltos) */
	private final float[] jeito = new float[9], jeitoAntes = new float[9];

	public Pessoa(EntityType<? extends Pessoa> t, Level m) {
		super(t, m);
		setPersistenceRequired();
	}

	public Pessoa(Level m, String quem, int pose) {
		this(Coisas.PESSOA, m);
		entityData.set(QUEM, quem);
		entityData.set(POSE, pose);
		jeito[pose] = jeitoAntes[pose] = 1;
	}

	public float jeito(int pose, float parte) {
		return net.minecraft.util.Mth.lerp(parte, jeitoAntes[pose], jeito[pose]);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder b) {
		super.defineSynchedData(b);
		b.define(QUEM, "ele");
		b.define(POSE, PARADA);
	}

	public String quem() {
		return entityData.get(QUEM);
	}

	public int pose() {
		return entityData.get(POSE);
	}

	public void pose(int p) {
		entityData.set(POSE, p);
	}

	@Override
	protected void registerGoals() {
		goalSelector.addGoal(1, new LookAtPlayerGoal(this, Player.class, 9, 1));
		goalSelector.addGoal(2, new RandomLookAroundGoal(this));
	}

	@Override
	public void tick() {
		super.tick();
		for (int i = 0; i < jeito.length; i++) {
			jeitoAntes[i] = jeito[i];
			jeito[i] = net.minecraft.util.Mth.approach(jeito[i], pose() == i ? 1 : 0, 0.1F);
		}
	}

	/** no filme o Minecraft nao vira o corpo para onde a cabeca olha: os dois brigavam e a pessoa tremia, girando */
	@Override
	protected float tickHeadTurn(float giro, float anda) {
		if (quem().equals("velho")) {                                                          // sentado no banco: so a cabeca vira
			yBodyRot = getYRot();
			return 0;
		}
		return guiada ? 0 : super.tickHeadTurn(giro, anda);
	}

	@Override
	public void calculateEntityAnimation(boolean voa) {
		if (!guiada)
			super.calculateEntityAnimation(voa);
	}

	@Override
	protected InteractionResult mobInteract(Player j, InteractionHand h) {
		if (h == InteractionHand.MAIN_HAND && j instanceof ServerPlayer s)
			Historia.conversar(s, quem());
		return InteractionResult.sidedSuccess(level().isClientSide);
	}

	@Override
	public boolean isInvulnerableTo(DamageSource d) {
		return true;
	}

	@Override
	public boolean isPushable() {
		return false;
	}

	@Override
	protected void doPush(net.minecraft.world.entity.Entity e) {
	}
}
