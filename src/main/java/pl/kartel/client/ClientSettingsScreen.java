package pl.kartel.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class ClientSettingsScreen extends Screen {
    private final Config config;
    private final Screen parent;

    public ClientSettingsScreen(Config config, Screen parent) {
        super(Component.literal("Wygląd KartelClient"));
        this.config = config; this.parent = parent;
    }

    @Override protected void init() {}

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
        if (e.button() == 0) {
            int x = width / 2 - 120, y = height / 2 - 72;
            if (e.x() >= x && e.x() <= x + 240 && e.y() >= y + 38 && e.y() <= y + 68) {
                config.nextTheme(); return true;
            }
            if (e.x() >= x && e.x() <= x + 240 && e.y() >= y + 78 && e.y() <= y + 108) {
                config.changeOpacity(10);
                if (config.opacity() >= 100) config.changeOpacity(-100);
                return true;
            }
            if (e.x() >= x && e.x() <= x + 240 && e.y() >= y + 118 && e.y() <= y + 148) {
                config.changeHudScale(0.1f);
                if (config.hudScale() > 1.95f) config.changeHudScale(-1.5f);
                return true;
            }
            if (e.x() >= x && e.x() <= x + 240 && e.y() >= y + 158 && e.y() <= y + 186) {
                minecraft.gui.setScreen(parent); return true;
            }
        }
        return super.mouseClicked(e, doubleClick);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        int x = width / 2 - 145, y = height / 2 - 105;
        Draw.rounded(g, x - 3, y - 2, 296, 216, 0x553B75A5);
        Draw.rounded(g, x, y, 290, 212, 0xF0141925);
        Draw.rounded(g, x + 1, y + 1, 288, 210, 0xE9232938);
        Draw.rounded(g, width / 2 - 17, y + 12, 34, 34, 0xFF252F43);
        g.text(font, "K", width / 2 - 4, y + 21, config.accent(), true);
        g.centeredText(font, "WYGLĄD KARTELCLIENT", width / 2, y + 55, config.accent());
        g.centeredText(font, "Dostosuj styl interfejsu i HUD", width / 2, y + 70, Draw.GREY);
        Draw.button(g, width / 2 - 120, y + 78, 240, 28, "Motyw: " + config.theme().name(), true, config.accent(), font);
        Draw.button(g, width / 2 - 120, y + 118, 240, 28, "Przezroczystość HUD: " + config.opacity() + "%", false, config.accent(), font);
        Draw.button(g, width / 2 - 120, y + 158, 240, 28, "Skala HUD: " + Math.round(config.hudScale() * 100) + "%", false, config.accent(), font);
        Draw.button(g, width / 2 - 120, y + 188, 240, 20, "Wróć", false, config.accent(), font);
        super.extractRenderState(g);
    }
}