package pl.kartel.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import java.util.List;
import java.util.Locale;

public final class Hud {
    private Hud() {}

    public static void draw(GuiGraphicsExtractor graphics, Config config) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;

        graphics.pose().pushMatrix();
        graphics.pose().scale(config.hudScale());
        int accent = config.accent();
        int background = ((config.opacity() * 255 / 100) << 24) | 0x00101018;

        for (Module module : Module.values()) {
            if (!config.isEnabled(module)) continue;
            String value = value(module, client);
            String shown = config.showLabel(module) ? value : value.substring(value.indexOf(':') + 1).trim();
            int x = config.hudX(module), y = config.hudY(module);
            int w = client.font.width(shown) + 18;
            Draw.rounded(graphics, x, y, w, 20, background);
            graphics.fill(x + 2, y + 4, x + 4, y + 16, accent);
            Draw.text(graphics, client.font, shown, x + 9, y + 6, Draw.WHITE, true);
        }
        graphics.pose().popMatrix();
    }

    public static List<String> preview(Module module, Minecraft client) {
        return List.of(value(module, client));
    }

    public static String value(Module module, Minecraft client) {
        return switch (module) {
            case FPS -> "FPS: " + client.getFps();
            case TPS -> String.format(Locale.ROOT, "TPS: %.1f", Stats.tps());
            case PING -> {
                var player = client.player;
                var connection = client.getConnection();
                var info = player == null || connection == null
                        ? null : connection.getPlayerInfo(player.getUUID());
                yield "Ping: " + (info == null ? "-" : info.getLatency() + " ms");
            }
        };
    }
}
