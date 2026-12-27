package ice.nbtviewer.client.gui;

import ice.nbtviewer.client.NbtViewerConfig;
import ice.nbtviewer.client.compat.NbtViewerCompat;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/** Native Minecraft configuration screen for NBT Viewer (used via Mod Menu). */
public final class NbtViewerConfigScreen extends Screen {
    private static final int OPTION_WIDTH = 240;

    private final Screen parent;
    private HeaderAndFooterLayout layout = new HeaderAndFooterLayout(this);
    private NbtViewerConfig draft;
    private CycleButton<Boolean> showTooltipButton;

    public NbtViewerConfigScreen(Screen parent) {
        super(Component.translatable("config.nbt-viewer.title"));
        this.parent = parent;
        this.draft = NbtViewerConfig.get().copy();
    }

    @Override
    protected void init() {
        this.layout = new HeaderAndFooterLayout(this);
        this.layout.addTitleHeader(this.title, this.font);

        LinearLayout body = this.layout.addToContents(LinearLayout.vertical().spacing(8));
        body.defaultCellSetting().alignHorizontallyCenter();

        body.addChild(toggle(
            "config.nbt-viewer.enabled",
            "config.nbt-viewer.enabled.description",
            this.draft.enabled,
            value -> {
                this.draft.enabled = value;
                refreshWidgetStates();
            }
        ));

        this.showTooltipButton = body.addChild(toggle(
            "config.nbt-viewer.show_tooltip",
            "config.nbt-viewer.show_tooltip.description",
            this.draft.showItemTooltip,
            value -> this.draft.showItemTooltip = value
        ));

        LinearLayout footer = this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footer.addChild(Button.builder(
            Component.translatable("config.nbt-viewer.reset"),
            btn -> resetToDefaults()
        ).width(96).build());
        footer.addChild(Button.builder(
            CommonComponents.GUI_CANCEL,
            btn -> onClose()
        ).width(96).build());
        footer.addChild(Button.builder(
            Component.translatable("config.nbt-viewer.save"),
            btn -> saveAndClose()
        ).width(102).build());

        this.layout.visitWidgets(this::addRenderableWidget);
        repositionElements();
        refreshWidgetStates();
    }

    @Override
    protected void repositionElements() {
        this.layout.arrangeElements();
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            NbtViewerCompat.setScreen(this.minecraft, this.parent);
        }
    }

    private CycleButton<Boolean> toggle(
        String labelKey,
        String tooltipKey,
        boolean initialValue,
        java.util.function.Consumer<Boolean> onChange
    ) {
        Tooltip tooltip = Tooltip.create(Component.translatable(tooltipKey));
        return CycleButton.onOffBuilder(initialValue)
            .withTooltip(ignored -> tooltip)
            .create(0, 0, OPTION_WIDTH, 20, Component.translatable(labelKey), (btn, val) -> onChange.accept(val));
    }

    private void refreshWidgetStates() {
        if (this.showTooltipButton != null) {
            this.showTooltipButton.active = this.draft.enabled;
        }
    }

    private void resetToDefaults() {
        this.draft = new NbtViewerConfig();
        this.rebuildWidgets();
    }

    private void saveAndClose() {
        NbtViewerConfig.applyAndSave(this.draft);
        onClose();
    }
}
