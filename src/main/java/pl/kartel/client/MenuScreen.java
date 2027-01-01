package pl.kartel.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class MenuScreen extends Screen {
    private final Config config;

    public MenuScreen(Config config) {
        super(Component.literal("KartelClient"));
        this.config = config;
    }

    @Override
    protected void init() {
        int x = this.width / 2 - 80;
        int y = 40;
        for (Module module : Module.values()) {
            addRenderableWidget(Button.builder(label(module), button -> {
                config.toggle(module);
                button.setMessage(label(module));
            }).pos(x, y).size(160, 20).build());
            y += 24;
        }
        addRenderableWidget(Button.builder(Component.literal("Przywr\u00f3\u0107 domy\u015blne"), button -> {
            config.reset();
            rebuildWidgets();
        }).pos(x, y + 6).size(160, 20).build());
    }

    private Component label(Module module) {
        return Component.literal(module.title + ": " + (config.isEnabled(module) ? "ON" : "OFF"));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        int x = this.width / 2 - 92;
        graphics.fill(x, 14, x + 184, 76 + Module.values().length * 24, 0xE0101014);
        graphics.fill(x, 14, x + 184, 17, 0xFFE0142C);
        graphics.centeredText(this.font, "KartelClient 0.1.0", this.width / 2, 24, 0xFFFFFFFF);
        super.extractRenderState(graphics);
    }
}
