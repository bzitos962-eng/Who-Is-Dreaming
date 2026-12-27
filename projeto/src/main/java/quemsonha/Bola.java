package quemsonha;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** A bolinha no ar: cai, quica e para. */
public class Bola extends Entity implements ItemSupplier {
	public Bola(EntityType<? extends Bola> t, Level m) {
		super(t, m);
	}

	@Override
	public void tick() {
		super.tick();
		if (isNoGravity()) {                                                         // boiando no lago: so vai para onde a historia empurra
			Vec3 v = getDeltaMovement();
			setPos(position().add(v));
			setDeltaMovement(v.scale(0.97));
			return;
		}
		Vec3 v = getDeltaMovement().add(0, -0.045, 0);
		move(MoverType.SELF, v);
		Vec3 foi = getDeltaMovement();                                              // move() zera o lado em que bateu
		double x = horizontalCollision && Math.abs(foi.x) < 1e-6 ? -v.x * 0.5 : v.x, z = horizontalCollision && Math.abs(foi.z) < 1e-6 ? -v.z * 0.5 : v.z, y = v.y;
		if (verticalCollision) {
			y = v.y < -0.14 ? -v.y * 0.55 : 0;
			x *= 0.8;
			z *= 0.8;
			if (y > 0 && !level().isClientSide)
				level().playSound(null, getX(), getY(), getZ(), SoundEvents.SLIME_BLOCK_STEP, SoundSource.NEUTRAL, 0.25F, 1.7F);
		}
		if (isInWater())                                                            // boia
			y = Math.min(0.09, y + 0.09);
		setDeltaMovement(x * 0.985, y, z * 0.985);
	}

	public boolean parou() {
		return onGround() && getDeltaMovement().horizontalDistance() < 0.05;
	}

	@Override
	public ItemStack getItem() {
		return new ItemStack(Coisas.I_BOLA);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder b) {
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag t) {
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag t) {
	}

	/** a bolinha na mao: botao direito joga */
	public static class Jogar extends Item {
		public Jogar(Properties p) {
			super(p);
		}

		@Override
		public InteractionResultHolder<ItemStack> use(Level m, Player j, InteractionHand h) {
			ItemStack i = j.getItemInHand(h);
			if (j instanceof ServerPlayer s && !Historia.jogar(s))
				return InteractionResultHolder.pass(i);
			return InteractionResultHolder.sidedSuccess(i, m.isClientSide);
		}
	}
}
