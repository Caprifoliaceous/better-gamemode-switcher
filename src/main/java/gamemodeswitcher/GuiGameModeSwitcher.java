package gamemodeswitcher;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.GameType;

import org.lwjgl.input.Keyboard;

public class GuiGameModeSwitcher extends GuiScreen
{
	private static final ResourceLocation TEXTURE = new ResourceLocation("gamemodeswitcher", "textures/gui/gamemode_switcher.png");
	private static final String TEXTURE_PATH = "/assets/gamemodeswitcher/textures/gui/gamemode_switcher.png";
	private static final int ALL_SLOTS_WIDTH = Icon.values().length * 30 - 5;
	private static final String SELECT_KEY = "Press \u00a7b[F4]\u00a7r to select next game mode";

	private static GameType previousGameType = GameType.NOT_SET;
	private static boolean textureLoaded;

	private final Icon initial;
	private Icon hovered;
	private int firstMouseX;
	private int firstMouseY;
	private boolean setFirstMousePos;

	public GuiGameModeSwitcher()
	{
		this.initial = Icon.fromGameType(getDefaultSelected());
	}

	private static GameType getDefaultSelected()
	{
		Minecraft mc = Minecraft.getMinecraft();
		GameType current = mc.playerController.getCurrentGameType();
		GameType previous = previousGameType;
		if (previous == GameType.NOT_SET)
		{
			previous = current == GameType.CREATIVE ? GameType.SURVIVAL : GameType.CREATIVE;
		}
		return previous;
	}

	public static void onGameTypeSet(GameType oldType, GameType newType)
	{
		if (newType != oldType)
		{
			previousGameType = oldType;
		}
	}

	@Override
	public void initGui()
	{
		this.hovered = this.initial != null ? this.initial : Icon.fromGameType(this.mc.playerController.getCurrentGameType());
		ensureTexture();
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks)
	{
		if (!Keyboard.isKeyDown(Keyboard.KEY_F3))
		{
			this.switchToHoveredGameMode();
			this.mc.displayGuiScreen(null);
			return;
		}

		GlStateManager.disableDepth();
		int panelX = this.width / 2 - 62;
		int panelY = this.height / 2 - 30 - 27;
		this.drawTexture(panelX, panelY, 0, 0, 125, 75);

		if (this.hovered != null)
		{
			this.drawCenteredString(this.fontRenderer, this.hovered.getDisplayName(), this.width / 2, this.height / 2 - 30 - 20, 0xFFFFFF);
		}
		this.drawCenteredString(this.fontRenderer, SELECT_KEY, this.width / 2, this.height / 2 + 5, 0xFFFFFF);

		if (!this.setFirstMousePos)
		{
			this.firstMouseX = mouseX;
			this.firstMouseY = mouseY;
			this.setFirstMousePos = true;
		}
		boolean mouseUnchanged = this.firstMouseX == mouseX && this.firstMouseY == mouseY;

		for (int i = 0; i < Icon.values().length; i++)
		{
			Icon icon = Icon.values()[i];
			int x = this.width / 2 - ALL_SLOTS_WIDTH / 2 + i * 30;
			int y = this.height / 2 - 30;
			boolean mouseOver = mouseX >= x && mouseX < x + 25 && mouseY >= y && mouseY < y + 25;
			boolean selected = icon == this.hovered;

			this.drawTexture(x, y, 0, 75, 25, 25);
			RenderHelper.enableGUIStandardItemLighting();
			this.itemRender.renderItemAndEffectIntoGUI(icon.stack, x + 5, y + 5);
			RenderHelper.disableStandardItemLighting();
			if (selected)
			{
				this.drawTexture(x, y, 25, 75, 25, 25);
			}

			if (!mouseUnchanged && (mouseOver || selected))
			{
				this.hovered = icon;
			}
		}

		GlStateManager.enableDepth();
		GlStateManager.disableBlend();
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
	}

	private void drawTexture(int x, int y, int u, int v, int width, int height)
	{
		GlStateManager.enableBlend();
		GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
		this.mc.getTextureManager().bindTexture(TEXTURE);
		Gui.drawModalRectWithCustomSizedTexture(x, y, u, v, width, height, 128.0F, 128.0F);
	}

	@Override
	protected void keyTyped(char typedChar, int keyCode)
	{
		if (keyCode == Keyboard.KEY_F4 && this.hovered != null)
		{
			this.setFirstMousePos = false;
			this.hovered = this.hovered.next();
			return;
		}
		super.keyTyped(typedChar, keyCode);
	}

	@Override
	public boolean doesGuiPauseGame()
	{
		return false;
	}

	private void switchToHoveredGameMode()
	{
		if (this.mc.player == null || this.mc.playerController == null || this.hovered == null)
		{
			return;
		}
		Icon current = Icon.fromGameType(this.mc.playerController.getCurrentGameType());
		if (current != null && this.mc.player.canUseCommand(2, "") && this.hovered != current)
		{
			this.mc.player.sendChatMessage(this.hovered.command);
		}
	}

	private static void ensureTexture()
	{
		if (textureLoaded)
		{
			return;
		}
		try (InputStream in = GuiGameModeSwitcher.class.getResourceAsStream(TEXTURE_PATH))
		{
			if (in == null)
			{
				return;
			}
			BufferedImage image = ImageIO.read(in);
			if (image == null)
			{
				return;
			}
			Minecraft.getMinecraft().getTextureManager().loadTexture(TEXTURE, new DynamicTexture(image));
			textureLoaded = true;
		}
		catch (IOException e)
		{
			throw new RuntimeException(e);
		}
	}

	private enum Icon
	{
		CREATIVE("creative", "/gamemode creative", new ItemStack(Blocks.GRASS)),
		SURVIVAL("survival", "/gamemode survival", new ItemStack(Items.IRON_SWORD)),
		ADVENTURE("adventure", "/gamemode adventure", new ItemStack(Items.MAP)),
		SPECTATOR("spectator", "/gamemode spectator", new ItemStack(Items.ENDER_EYE));

		final String name;
		final String command;
		final ItemStack stack;

		Icon(String name, String command, ItemStack stack)
		{
			this.name = name;
			this.command = command;
			this.stack = stack;
		}

		String getDisplayName()
		{
			return I18n.format("gameMode." + this.name);
		}

		Icon next()
		{
			switch (this)
			{
				case CREATIVE:
					return SURVIVAL;
				case SURVIVAL:
					return ADVENTURE;
				case ADVENTURE:
					return SPECTATOR;
				default:
					return CREATIVE;
			}
		}

		static Icon fromGameType(GameType type)
		{
			if (type == GameType.CREATIVE)
			{
				return CREATIVE;
			}
			if (type == GameType.SURVIVAL)
			{
				return SURVIVAL;
			}
			if (type == GameType.ADVENTURE)
			{
				return ADVENTURE;
			}
			if (type == GameType.SPECTATOR)
			{
				return SPECTATOR;
			}
			return null;
		}
	}
}
