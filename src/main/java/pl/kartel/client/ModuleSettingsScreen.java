package pl.kartel.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class ModuleSettingsScreen extends Screen {
    private final Config config;
    private final Module module;
    private final Screen parent;

    public ModuleSettingsScreen(Config config, Module module, Screen parent) {
        super(Component.literal("Ustawienia modułu"));
        this.config = config; this.module = module; this.parent = parent;
    }

    @Override protected void init() {}

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
        if (e.button() == 0) {
            int x = width / 2 - 112, y = height / 2 - 62;
            if (e.x() >= x && e.x() <= x + 224 && e.y() >= y + 38 && e.y() <= y + 66) {
                config.toggle(module); return true;
            }
            if (module.onHud() && e.x() >= x && e.x() <= x + 224 && e.y() >= y + 76 && e.y() <= y + 104) {
                config.toggleLabel(module); return true;
            }
            if (e.x() >= x && e.x() <= x + 224 && e.y() >= y + 120 && e.y() <= y + 148) {
                minecraft.gui.setScreen(parent); return true;
            }
        }
        return super.mouseClicked(e, doubleClick);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        int x = width / 2 - 140, y = height / 2 - 94;
        Draw.rounded(g, x - 3, y - 2, 286, 192, 0x553B75A5);
        Draw.rounded(g, x, y, 280, 188, 0xF0141925);
        Draw.rounded(g, x + 1, y + 1, 278, 186, 0xE9232938);
        Draw.rounded(g, width / 2 - 17, y + 14, 34, 34, 0xFF252F43);
        g.text(font, "K", width / 2 - 4, y + 23, config.accent(), true);
        g.centeredText(font, module.title, width / 2, y + 57, Draw.WHITE);
        g.centeredText(font, "USTAWIENIA MODUŁU", width / 2, y + 72, Draw.GREY);
        Draw.button(g, width / 2 - 112, y + 86, 224, 28,
                "Moduł: " + (config.isEnabled(module) ? "WŁĄCZONY" : "WYŁĄCZONY"),
                config.isEnabled(module), config.accent(), font);
        if (module.onHud()) Draw.button(g, width / 2 - 112, y + 124, 224, 28,
                "Etykieta: " + (config.showLabel(module) ? "WŁĄCZONA" : "WYŁĄCZONA"),
                config.showLabel(module), config.accent(), font);
        Draw.button(g, width / 2 - 112, y + 160, 224, 22, "Wróć", false, config.accent(), font);
        super.extractRenderState(g);
    }
}