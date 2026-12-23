package gamemodeswitcher.mixin;

import gamemodeswitcher.GuiGameModeSwitcher;

import net.minecraft.client.Minecraft;
import net.minecraft.util.text.Style;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;

import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin
{
	@Inject(method = "processKeyF3(I)Z", at = @At("HEAD"), cancellable = true)
	private void gamemodeswitcher$onProcessKeyF3(int key, CallbackInfoReturnable<Boolean> cir)
	{
		if (key != Keyboard.KEY_F4)
		{
			return;
		}
		Minecraft mc = Minecraft.getMinecraft();
		if (mc.player != null && mc.playerController != null)
		{
			if (mc.player.canUseCommand(2, ""))
			{
				mc.displayGuiScreen(new GuiGameModeSwitcher());
			}
			else
			{
				TextComponentString message = new TextComponentString("");
				message.appendSibling(new TextComponentTranslation("debug.prefix").setStyle(new Style().setColor(TextFormatting.YELLOW).setBold(true)));
				message.appendText(" ");
				message.appendSibling(new TextComponentString("Failed to open game mode switcher; no permission"));
				mc.ingameGUI.getChatGUI().printChatMessage(message);
			}
		}
		cir.setReturnValue(Boolean.TRUE);
	}
}
