package quemsonha.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import quemsonha.cliente.Inicio;

/** onde o jogo abriria a tela inicial dele, abre a do mod */
@Mixin(Minecraft.class)
class InicioMixin {
	@Shadow
	public ClientLevel level;

	@ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
	private Screen quemsonha$inicio(Screen s) {
		return s == null && level == null || s != null && s.getClass() == TitleScreen.class ? Inicio.abrir() : s;
	}
}
