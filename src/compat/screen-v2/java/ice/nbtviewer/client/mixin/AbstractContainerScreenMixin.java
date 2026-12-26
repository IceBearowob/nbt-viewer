package ice.nbtviewer.client.mixin;

import ice.nbtviewer.client.NbtViewerClient;
import ice.nbtviewer.client.NbtViewerConfig;
import ice.nbtviewer.client.compat.HoveredItemProvider;
import ice.nbtviewer.client.compat.NbtViewerCompat;
import ice.nbtviewer.client.gui.NbtScreen;
import ice.nbtviewer.client.util.NbtCapture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin implements HoveredItemProvider {
	@Shadow protected abstract SlotWidget getHoveredSlot();
	@Shadow protected abstract SlotWidget getFocusedSlotWidget();

	@Override
	public ItemStack nbtViewer$getHoveredItem() {
		SlotWidget slotWidget = getHoveredSlot();
		if (slotWidget == null) {
			slotWidget = getFocusedSlotWidget();
		}
		return slotWidget != null ? slotWidget.slot().getItem() : ItemStack.EMPTY;
	}

	@Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
	private void nbtViewer$showItemNbt(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
		if (!NbtViewerConfig.enabled() || !NbtViewerClient.showNbt.matches(event)) {
			return;
		}
		ItemStack stack = nbtViewer$getHoveredItem();
		if (stack.isEmpty()) {
			return;
		}
		CompoundTag tag = NbtCapture.captureItem(Minecraft.getInstance(), stack);
		Minecraft.getInstance().execute(() -> NbtViewerCompat.setScreen(
			Minecraft.getInstance(), new NbtScreen(stack.getHoverName(), tag)));
		cir.setReturnValue(true);
	}
}
