package pl.kartel.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ClientSettingsScreen extends Screen {
    private final Config config;
    private final Screen parent;

    public ClientSettingsScreen(Config config, Screen parent) {
        super(Component.literal("Wygląd KartelClient"));
        this.config = config;
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 110;
        int y = height / 2 - 70;
        addRenderableWidget(Button.builder(themeLabel(), b -> {
            config.nextTheme();
            b.setMessage(themeLabel());
        }).pos(x, y).size(220, 22).build());
        addRenderableWidget(Button.builder(opacityLabel(), b -> {
            config.changeOpacity(10);
            if (config.opacity() >= 100) config.changeOpacity(-100);
            b.setMessage(opacityLabel());
        }).pos(x, y + 30).size(220, 22).build());
        addRenderableWidget(Button.builder(scaleLabel(), b -> {
            config.changeHudScale(0.1f);
            if (config.hudScale() > 1.95f) config.changeHudScale(-1.5f);
            b.setMessage(scaleLabel());
        }).pos(x, y + 60).size(220, 22).build());
        addRenderableWidget(Button.builder(Component.literal("Wróć"), b -> minecraft.gui.setScreen(parent))
                .pos(x, y + 100).size(220, 22).build());
    }

    private Component themeLabel() {
        return Component.literal("Motyw: " + config.theme().name());
    }
    private Component opacityLabel() {
        return Component.literal("Przezroczystość HUD: " + config.opacity() + "%");
    }
    private Component scaleLabel() {
        return Component.literal("Skala HUD: " + Math.round(config.hudScale() * 100) + "%");
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        int x = width / 2 - 135, y = height / 2 - 105;
        Draw.rounded(graphics, x, y, 270, 210, 0xF00D0D12);
        Draw.rounded(graphics, x, y, 270, 4, config.accent());
        graphics.centeredText(font, "WYGLĄD KARTELCLIENT", width / 2, y + 18, config.accent());
        graphics.centeredText(font, "Motyw, przezroczystość i skala HUD", width / 2, y + 36, Draw.GREY);
        super.extractRenderState(graphics);
    }
}
