package pl.kartel.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class Hud {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private Hud() {
    }

    public static void draw(GuiGraphicsExtractor graphics, Config config) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            return;
        }
        int y = 6;
        if (config.isEnabled(Module.FPS)) {
            y = line(graphics, "FPS: " + client.getFps(), y);
        }
        if (config.isEnabled(Module.COORDINATES)) {
            y = line(graphics, String.format(Locale.ROOT, "XYZ: %.1f %.1f %.1f",
                    client.player.getX(), client.player.getY(), client.player.getZ()), y);
        }
        if (config.isEnabled(Module.DIRECTION)) {
            y = line(graphics, "Kierunek: " + client.player.getDirection().getName(), y);
        }
        if (config.isEnabled(Module.CLOCK)) {
            line(graphics, LocalTime.now().format(TIME), y);
        }
    }

    private static int line(GuiGraphicsExtractor graphics, String text, int y) {
        int width = Minecraft.getInstance().font.width(text);
        graphics.fill(4, y - 2, 12 + width, y + 10, 0xB0101014);
        graphics.fill(4, y - 2, 6, y + 10, 0xFFE0142C);
        graphics.text(Minecraft.getInstance().font, text, 9, y, 0xFFFFFFFF, true);
        return y + 14;
    }
}
