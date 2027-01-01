package pl.kartel.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class Draw {
    public static final int WHITE = 0xFFFFFFFF;
    public static final int GREY = 0xFF9A9AA5;
    private Draw() {}

    public static void rounded(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        if (w <= 0 || h <= 0) return;
        int r = Math.min(5, Math.min(w / 2, h / 2));
        g.fill(x + r, y, x + w - r, y + 1, color);
        g.fill(x + 2, y + 1, x + w - 2, y + 2, color);
        g.fill(x + 1, y + 2, x + w - 1, y + h - 2, color);
        g.fill(x + 2, y + h - 2, x + w - 2, y + h - 1, color);
        g.fill(x + r, y + h - 1, x + w - r, y + h, color);
    }

    public static void button(GuiGraphicsExtractor g, int x, int y, int w, int h,
                              String label, boolean active, int accent, net.minecraft.client.gui.Font font) {
        rounded(g, x, y, w, h, active ? 0xFF30394B : 0xFF222938);
        if (active) g.fill(x + 5, y + 5, x + 7, y + h - 5, accent);
        g.text(font, label, x + (w - font.width(label)) / 2, y + (h - 8) / 2,
                active ? WHITE : 0xFFD0D5DF, false);
    }
}