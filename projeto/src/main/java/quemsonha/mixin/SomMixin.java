package quemsonha.mixin;

import com.mojang.blaze3d.audio.Library;

import net.minecraft.client.Minecraft;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.ALC10;
import org.lwjgl.openal.SOFTHRTF;
import org.lwjgl.openal.SOFTReopenDevice;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** quando o Windows derruba ou troca a saida de som, o Minecraft reiniciava o som inteiro e a musica cortava: aqui a saida e reaberta, e tudo continua de onde estava */
@Mixin(Library.class)
abstract class SomMixin {
	@Unique
	private static final org.slf4j.Logger LOG = LoggerFactory.getLogger("quemsonha");
	/** AL_STOP_SOURCES_ON_DISCONNECT_SOFT */
	@Unique
	private static final int PARA_SE_CAIR = 0x19AB;
	@Shadow
	private long currentDevice;
	@Unique
	private int tentou;

	@Inject(method = "init", at = @At("TAIL"))
	private void quemsonha$segura(String s, boolean b, CallbackInfo c) {
		tentou = 0;
		AL10.alGetError();
		AL10.alDisable(PARA_SE_CAIR);
		if (AL10.alGetError() != AL10.AL_NO_ERROR)
			LOG.info("som: nao da para segurar a musica quando a saida cai");
	}

	@Inject(method = "isCurrentDeviceDisconnected", at = @At("RETURN"), cancellable = true)
	private void quemsonha$caiu(CallbackInfoReturnable<Boolean> c) {
		if (!c.getReturnValueZ())
			return;
		if (++tentou % 10 == 1 && quemsonha$reabrir())
			c.setReturnValue(false);
		else if (tentou < 60)                                                               // a saida pode demorar um pouco para voltar
			c.setReturnValue(false);
	}

	@Inject(method = "hasDefaultDeviceChanged", at = @At("RETURN"), cancellable = true)
	private void quemsonha$trocou(CallbackInfoReturnable<Boolean> c) {
		if (c.getReturnValueZ() && quemsonha$reabrir())
			c.setReturnValue(false);
	}

	@Unique
	private boolean quemsonha$reabrir() {
		if (currentDevice == 0 || !ALC10.alcIsExtensionPresent(currentDevice, "ALC_SOFT_reopen_device"))
			return false;
		var o = Minecraft.getInstance().options;
		String qual = o.soundDevice().get();
		int[] jeito = { SOFTHRTF.ALC_HRTF_SOFT, o.directionalAudio().get() ? 1 : 0, 0 };
		boolean foi = !qual.isEmpty() && SOFTReopenDevice.alcReopenDeviceSOFT(currentDevice, qual, jeito) || SOFTReopenDevice.alcReopenDeviceSOFT(currentDevice, (CharSequence) null, jeito);
		ALC10.alcGetError(currentDevice);
		if (foi)
			tentou = 0;
		LOG.info("som: a saida caiu ou mudou, {}", foi ? "reaberta sem parar a musica" : "ainda nao voltou");
		return foi;
	}
}
