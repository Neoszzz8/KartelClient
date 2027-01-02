package pl.kartel.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import java.util.Arrays;
import java.util.List;

public final class MenuScreen extends Screen {
    private final Config config;

    public MenuScreen(Config config) {
        super(Component.literal("KartelClient"));
        this.config = config;
    }

    private int panelWidth() { return Math.min(500, width - 24); }
    private int panelHeight() { return Math.min(300, height - 24); }
    private int left() { return (width - panelWidth()) / 2; }
    private int top() { return (height - panelHeight()) / 2; }
    private List<Module> modules() { return Arrays.asList(Module.values()); }

    @Override protected void init() {}

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        int mx = (int) event.x(), my = (int) event.y();
        int x = left(), y = top(), w = panelWidth(), h = panelHeight();

        for (int i = 0; i < Module.values().length; i++) {
            int cy = y + 100 + i * 48;
            int cx = x + 18;
            if (mx >= cx && mx <= x + w - 18 && my >= cy && my <= cy + 38) {
                Module module = Module.values()[i];
                if (mx >= x + w - 104) minecraft.gui.setScreen(new ModuleSettingsScreen(config, module, this));
                else config.toggle(module);
                return true;
            }
        }

        int by = y + h - 43;
        if (my >= by && my <= by + 27) {
            if (mx >= x + 18 && mx <= x + 145) minecraft.gui.setScreen(new HudEditorScreen(config, this));
            else if (mx >= x + 153 && mx <= x + 270) minecraft.gui.setScreen(new ClientSettingsScreen(config, this));
            else if (mx >= x + w - 110) onClose();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        int x = left(), y = top(), w = panelWidth(), h = panelHeight(), accent = config.accent();
        Draw.rounded(g, x - 3, y - 2, w + 6, h + 4, 0x553B75A5);
        Draw.rounded(g, x, y, w, h, 0xF0141925);
        Draw.rounded(g, x + 1, y + 1, w - 2, h - 2, 0xE9232938);
        Draw.rounded(g, x + 18, y + 16, 36, 36, 0xFF252F43);
        g.fill(x + 27, y + 23, x + 31, y + 45, accent);
        g.fill(x + 31, y + 32, x + 46, y + 36, accent);
        g.text(font, "KARTEL", x + 66, y + 20, Draw.WHITE, true);
        g.text(font, "CLIENT", x + 66, y + 34, accent, true);
        g.text(font, "3 MODUŁY", x + w - 88, y + 31, Draw.GREY, false);
        g.text(font, "HUD MODULES", x + 20, y + 72, Draw.GREY, false);

        for (int i = 0; i < Module.values().length; i++) {
            Module module = Module.values()[i];
            int cy = y + 96 + i * 48;
            boolean enabled = config.isEnabled(module);
            Draw.rounded(g, x + 18, cy, w - 36, 38, 0xFF222938);
            g.fill(x + 25, cy + 9, x + 28, cy + 29, enabled ? accent : 0xFF596171);
            g.text(font, module.title, x + 39, cy + 8, Draw.WHITE, true);
            g.text(font, "Wartość na ekranie", x + 39, cy + 21, Draw.GREY, false);
            Draw.button(g, x + w - 144, cy + 7, 74, 24,
                    enabled ? "ON" : "OFF", enabled, accent, font);
            Draw.button(g, x + w - 62, cy + 7, 44, 24, "⚙", false, accent, font);
        }

        int by = y + h - 43;
        Draw.button(g, x + 18, by, 127, 27, "Edytuj HUD", false, accent, font);
        Draw.button(g, x + 153, by, 117, 27, "Wygląd", false, accent, font);
        Draw.button(g, x + w - 110, by, 92, 27, "Zamknij", false, accent, font);
        super.extractRenderState(g);
    }
}
