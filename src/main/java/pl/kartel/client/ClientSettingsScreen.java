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
        this.config = config;
        this.parent = parent;
    }

    private int x() { return width / 2 - 160; }
    private int y() { return height / 2 - 142; }
    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubleClick) {
        if (e.button() == 0) {
            if (inside(e.x(), e.y(), x() + 20, y() + 104, 280, 34)) {
                config.nextTheme();
                return true;
            }
            if (inside(e.x(), e.y(), x() + 20, y() + 150, 280, 34)) {
                config.changeOpacity(config.opacity() >= 90 ? 40 - config.opacity() : 10);
                return true;
            }
            if (inside(e.x(), e.y(), x() + 20, y() + 196, 280, 34)) {
                config.changeHudScale(config.hudScale() >= 1.95f ? -1.5f : 0.1f);
                return true;
            }
            if (inside(e.x(), e.y(), x() + 20, y() + 242, 280, 30)) {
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
        Draw.rounded(g, x - 3, y - 2, 326, 300, 0x443B75A5);
        Draw.rounded(g, x, y, 320, 294, 0xF0191F2B);
        Draw.rounded(g, x + 20, y + 18, 38, 38, 0xFF293449);
        g.text(font, "K", x + 33, y + 30, config.accent(), true);
        g.text(font, "USTAWIENIA KLIENTA", x + 70, y + 22, Draw.GREY, false);
        g.text(font, "Wygląd i czytelność interfejsu", x + 70, y + 36, Draw.WHITE, true);
        Draw.rounded(g, x + 20, y + 72, 280, 1, 0x335D687A);
        Draw.button(g, x + 20, y + 104, 280, 34, "KOLOR AKCENTU: " + config.theme().name(),
                true, config.accent(), font);
        Draw.button(g, x + 20, y + 150, 280, 34, "PRZEZROCZYSTOŚĆ HUD: " + config.opacity() + "%",
                false, config.accent(), font);
        Draw.button(g, x + 20, y + 196, 280, 34, "SKALA HUD: " + Math.round(config.hudScale() * 100) + "%",
                false, config.accent(), font);
        Draw.button(g, x + 20, y + 242, 280, 30, "WRÓĆ DO MENU", false, config.accent(), font);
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
