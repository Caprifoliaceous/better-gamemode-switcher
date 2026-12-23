package gamemodeswitcher.mixin;

import gamemodeswitcher.GuiGameModeSwitcher;

import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.world.GameType;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerControllerMP.class)
public abstract class PlayerControllerMPMixin
{
	@Inject(method = "setGameType", at = @At("HEAD"))
	private void gamemodeswitcher$onSetGameType(GameType gameType, CallbackInfo ci)
	{
		GuiGameModeSwitcher.onGameTypeSet(((PlayerControllerMP)(Object)this).getCurrentGameType(), gameType);
	}
}
