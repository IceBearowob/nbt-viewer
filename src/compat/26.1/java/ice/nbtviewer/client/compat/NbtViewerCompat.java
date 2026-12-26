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

	public static boolean hasNoScreen(Minecraft client) {
		return client.screen == null;
	}

	public static void openScreen(Minecraft client, Screen screen) {
		client.setScreen(screen);
	}

	public static void setScreen(Minecraft client, Screen screen) {
		client.setScreen(screen);
	}
}
