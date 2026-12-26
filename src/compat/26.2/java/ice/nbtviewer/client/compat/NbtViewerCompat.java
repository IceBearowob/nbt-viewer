package ice.nbtviewer.client.compat;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.lwjgl.glfw.GLFW;

public final class NbtViewerCompat {
	private NbtViewerCompat() {}

	public static KeyMapping createShowNbtKey() {
		return new KeyMapping(
			"key.nbt-viewer.show_nbt",
			InputConstants.Type.KEYSYM,
			GLFW.GLFW_KEY_N,
			KeyMapping.Category.MISC
		);
	}

	public static Screen getScreen(Minecraft client) {
		return client.gui != null ? client.gui.screen() : null;
	}

	public static boolean hasNoScreen(Minecraft client) {
		return getScreen(client) == null;
	}

	public static void openScreen(Minecraft client, Screen screen) {
		client.setScreenAndShow(screen);
	}

	public static void setScreen(Minecraft client, Screen screen) {
		client.gui.setScreen(screen);
	}
}
