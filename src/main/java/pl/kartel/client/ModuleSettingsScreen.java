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
        this.config = config;
        this.module = module;
        this.parent = parent;
    }

    private int x() { return width / 2 - 160; }
    private int y() { return height / 2 - 132; }
    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
        if (e.isLeftMouse()) {
            if (inside(e.x(), e.y(), x() + 20, y() + 104, 280, 34)) {
                config.toggle(module);
                return true;
            }
            if (module.onHud() && inside(e.x(), e.y(), x() + 20, y() + 148, 280, 34)) {
                config.toggleLabel(module);
                return true;
            }
            if (inside(e.x(), e.y(), x() + 20, y() + 214, 280, 30)) {
                minecraft.gui.setScreen(parent);
                return true;
            }
        }
        return super.mouseClicked(e, doubleClick);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        int x = x(), y = y();
        g.fill(0, 0, width, height, 0x78070A12);
        Draw.rounded(g, x - 3, y - 2, 326, 282, 0x443B75A5);
        Draw.rounded(g, x, y, 320, 276, 0xF0191F2B);
        Draw.rounded(g, x + 20, y + 18, 38, 38, 0xFF293449);
        g.text(font, "K", x + 33, y + 30, config.accent(), true);
        g.text(font, "USTAWIENIA MODUŁU", x + 70, y + 22, Draw.GREY, false);
        g.text(font, module.title, x + 70, y + 36, Draw.WHITE, true);
        Draw.rounded(g, x + 20, y + 72, 280, 1, 0x335D687A);
        g.text(font, "Stan modułu", x + 22, y + 88, Draw.GREY, false);
        Draw.button(g, x + 20, y + 104, 280, 34,
                config.isEnabled(module) ? "WŁĄCZONY  •  KLIKNIJ, ABY WYŁĄCZYĆ" : "WYŁĄCZONY  •  KLIKNIJ, ABY WŁĄCZYĆ",
                config.isEnabled(module), config.accent(), font);
        if (module.onHud()) {
            g.text(font, "Etykieta na HUD", x + 22, y + 140, Draw.GREY, false);
            Draw.button(g, x + 20, y + 148, 280, 34,
                    config.showLabel(module) ? "ETYKIETA WŁĄCZONA" : "ETYKIETA WYŁĄCZONA",
                    config.showLabel(module), config.accent(), font);
        }
        Draw.button(g, x + 20, y + 214, 280, 30, "WRÓĆ DO MODUŁÓW", false, config.accent(), font);
        super.extractRenderState(g);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
