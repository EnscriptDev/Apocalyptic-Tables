package dev.enscript.apocalyptictables;

import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraftforge.client.gui.widget.ExtendedButton;
import net.minecraftforge.client.gui.widget.ForgeSlider;

final class AbundanceScreen extends Screen {
    private final Screen parent;
    private Abundance selected = Settings.ABUNDANCE.get();
    private MultiLineLabel description;

    AbundanceScreen(Screen parent) {
        super(ClientSetup.text("title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int size = Math.min(240, width - 32);
        int x = (width - size) / 2;
        int y = height / 2 - 22;
        int buttonWidth = (size - 6) / 2;
        int textWidth = width - 24;
        var heading = MultiLineLabel.create(font, title);
        var scope = MultiLineLabel.create(font, ClientSetup.text("scope"), textWidth);
        addRenderableOnly((graphics, mouseX, mouseY, partialTick) -> {
            renderBackground(graphics);
            heading.renderCentered(graphics, width / 2, y - 36);
            scope.renderCentered(graphics, width / 2, y - 21, 10, 0xA0A0A0);
            description.renderCentered(graphics, width / 2, y + 29, 10, 0xD0D0D0);
        });

        addRenderableWidget(slider(x, y, size, selected, tier -> {
            selected = tier;
            var hint = ClientSetup.text(tier.name().toLowerCase(Locale.ROOT) + ".hint");
            description = MultiLineLabel.create(font, hint, textWidth);
        }));

        addRenderableWidget(new ExtendedButton(x, y + 58, buttonWidth, 20, CommonComponents.GUI_DONE, button -> {
            Settings.ABUNDANCE.set(selected);
            Settings.COMMON.save();
            onClose();
        }));
        addRenderableWidget(new ExtendedButton(x + size - buttonWidth, y + 58, buttonWidth, 20,
                CommonComponents.GUI_CANCEL, button -> onClose()));
    }

    static ForgeSlider slider(int x, int y, int width, Abundance initial, Consumer<Abundance> onChange) {
        var tiers = Abundance.values();
        var label = ClientSetup.text("title");
        return new ForgeSlider(x, y, width, 20, label, label, 0, tiers.length - 1, initial.ordinal(), true) {
            @Override
            protected void updateMessage() {
                var tier = tiers[getValueInt()];
                setMessage(ClientSetup.text(tier.name().toLowerCase(Locale.ROOT)));
                onChange.accept(tier);
            }
        };
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
