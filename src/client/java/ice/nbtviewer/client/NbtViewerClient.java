package ice.nbtviewer.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;

import ice.nbtviewer.client.compat.HoveredItemProvider;
import ice.nbtviewer.client.compat.NbtViewerCompat;
import ice.nbtviewer.client.gui.NbtScreen;
import ice.nbtviewer.client.util.NbtCapture;

public class NbtViewerClient implements ClientModInitializer {
	public static KeyMapping showNbt;

	@Override
	public void onInitializeClient() {
		NbtViewerConfig.load();
		showNbt = KeyMappingHelper.registerKeyMapping(NbtViewerCompat.createShowNbtKey());

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (!NbtViewerConfig.enabled()) return;
			while (showNbt.consumeClick() && NbtViewerCompat.hasNoScreen(client)) {
				NbtCapture.captureLookingAt(client).ifPresent(nbt ->
					NbtViewerCompat.openScreen(client, new NbtScreen(
						Component.translatable("screen.nbt-viewer.entity"), nbt
					))
				);
			}
		});

		ItemTooltipCallback.EVENT.register((stack, context, type, lines) -> {
			if (!NbtViewerConfig.enabled() || !NbtViewerConfig.showItemTooltip() || stack.isEmpty()) {
				return;
			}
			Minecraft client = Minecraft.getInstance();
			if (client != null
					&& NbtViewerCompat.getScreen(client) instanceof HoveredItemProvider provider
					&& provider.nbtViewer$getHoveredItem() == stack) {
				lines.add(Component.translatable(
					"tooltip.nbt-viewer.show_nbt",
					showNbt.getTranslatedKeyMessage()
				));
			}
		});
	}
}
