package pl.kartel.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Font;

public final class Draw {
    public static final int WHITE = 0xFFFFFFFF;
    public static final int GREY = 0xFF9A9AA5;
    private Draw() {}

    public static void rounded(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        if (w <= 0 || h <= 0) return;
        int r = Math.min(6, Math.min(w / 2, h / 2));
        g.fill(x + r, y, x + w - r, y + 1, color);
        g.fill(x + 2, y + 1, x + w - 2, y + 2, color);
        g.fill(x + 1, y + 2, x + w - 1, y + h - 2, color);
        g.fill(x + 2, y + h - 2, x + w - 2, y + h - 1, color);
        g.fill(x + r, y + h - 1, x + w - r, y + h, color);
    }

    public static void button(GuiGraphicsExtractor g, int x, int y, int w, int h,
                              String label, boolean active, int accent, Font font) {
        rounded(g, x, y, w, h, active ? 0xFF35445B : 0xFF29313F);
        if (active) rounded(g, x + 5, y + 5, 3, h - 10, accent);
        g.text(font, label, x + (w - font.width(label)) / 2, y + (h - 8) / 2,
                active ? WHITE : 0xFFD0D5DF, false);
    }

    public static void toggle(GuiGraphicsExtractor g, int x, int y, boolean enabled, int accent) {
        rounded(g, x, y, 36, 19, enabled ? accent : 0xFF4A5362);
        rounded(g, x + (enabled ? 19 : 2), y + 2, 15, 15, 0xFFF6F8FC);
    }
}
