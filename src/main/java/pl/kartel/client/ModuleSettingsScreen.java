package pl.kartel.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ModuleSettingsScreen extends Screen {
    private final Config config;
    private final Module module;
    private final Screen parent;

    public ModuleSettingsScreen(Config config, Module module, Screen parent) {
        super(Component.literal("Ustawienia modułu"));
        this.config = config;
        this.module = module;
        this.parent = parent;
    }

    @Override
    protected void init() {
        int x = width / 2 - 105;
        int y = height / 2 - 58;
        addRenderableWidget(Button.builder(Component.literal("Moduł: " +
                (config.isEnabled(module) ? "WŁĄCZONY" : "WYŁĄCZONY")), b -> {
            config.toggle(module);
            b.setMessage(Component.literal("Moduł: " +
                    (config.isEnabled(module) ? "WŁĄCZONY" : "WYŁĄCZONY")));
        }).pos(x, y).size(210, 22).build());

        if (module.onHud()) {
            addRenderableWidget(Button.builder(labelSetting(), b -> {
                config.toggleLabel(module);
                b.setMessage(labelSetting());
            }).pos(x, y + 30).size(210, 22).build());
        }

        addRenderableWidget(Button.builder(Component.literal("Wróć"), b -> minecraft.gui.setScreen(parent))
                .pos(x, y + 76).size(210, 22).build());
    }

    private Component labelSetting() {
        return Component.literal("Etykieta: " + (config.showLabel(module) ? "WŁ." : "WYŁ."));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        int x = width / 2 - 125, y = height / 2 - 92;
        Draw.rounded(graphics, x, y, 250, 184, 0xF00D0D12);
        Draw.rounded(graphics, x, y, 250, 4, config.accent());
        graphics.centeredText(font, module.title, width / 2, y + 18, Draw.WHITE);
        graphics.centeredText(font, "Ustawienia modułu", width / 2, y + 34, Draw.GREY);
        super.extractRenderState(graphics);
    }
}
