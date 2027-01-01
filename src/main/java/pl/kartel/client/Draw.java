package pl.kartel.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class Draw {
    public static final int RED = 0xFFE0142C;
    public static final int WHITE = 0xFFFFFFFF;
    public static final int GREY = 0xFF9A9AA5;

    private Draw() {
    }

    public static void rounded(GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color) {
        graphics.fill(x + 2, y, x + width - 2, y + 1, color);
        graphics.fill(x + 1, y + 1, x + width - 1, y + 2, color);
        graphics.fill(x, y + 2, x + width, y + height - 2, color);
        graphics.fill(x + 1, y + height - 2, x + width - 1, y + height - 1, color);
        graphics.fill(x + 2, y + height - 1, x + width - 2, y + height, color);
    }

    public static boolean inside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }
}
