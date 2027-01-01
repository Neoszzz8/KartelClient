package pl.kartel.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.Items;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Hud {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private Hud() {}

    public static void draw(GuiGraphicsExtractor graphics, Config config) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) return;

        graphics.pose().pushMatrix();
        graphics.pose().scale(config.hudScale());
        int y = 6;
        int accent = config.accent();
        int background = ((config.opacity() * 255 / 100) << 24) | 0x00101014;

        for (Module module : Module.values()) {
            if (!module.onHud() || !config.isEnabled(module)) continue;
            for (String value : values(module, client)) {
                String text = config.showLabel(module) ? value : value.substring(value.indexOf(":") >= 0
                        ? value.indexOf(":") + 1 : 0).trim();
                y = line(graphics, client, text, y, accent, background);
            }
        }
        graphics.pose().popMatrix();
    }

    private static List<String> values(Module module, Minecraft client) {
        var player = client.player;
        List<String> result = new ArrayList<>();
        switch (module) {
            case FPS -> result.add("FPS: " + client.getFps());
            case COORDINATES -> result.add(String.format(Locale.ROOT, "XYZ: %.1f %.1f %.1f",
                    player.getX(), player.getY(), player.getZ()));
            case DIRECTION -> result.add("Kierunek: " + player.getDirection().getName());
            case CLOCK -> result.add("Godzina: " + LocalTime.now().format(TIME));
            case PING -> {
                var info = client.getConnection() == null ? null
                        : client.getConnection().getPlayerInfo(player.getUUID());
                result.add("Ping: " + (info == null ? "-" : info.getLatency() + " ms"));
            }
            case CPS -> result.add("CPS: " + Stats.cps());
            case TOTEMS -> result.add("Totemy: " + count(player, Items.TOTEM_OF_UNDYING));
            case ARROWS -> result.add("Strzały: " + count(player, Items.ARROW));
            case SPEED -> result.add(String.format(Locale.ROOT, "Prędkość: %.1f bl/s", Stats.speed));
            case JUMPS -> result.add("Skoki: " + Stats.jumps);
            case BIOME -> result.add("Biom: " + player.level().getBiome(player.blockPosition())
                    .unwrapKey().map(key -> key.identifier().getPath()).orElse("-"));
            case SESSION -> result.add("Sesja: " + Stats.sessionTime());
            default -> { }
        }
        return result;
    }

    private static int count(net.minecraft.client.player.LocalPlayer player, net.minecraft.world.item.Item item) {
        int total = 0;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            var stack = player.getInventory().getItem(slot);
            if (stack.is(item)) total += stack.getCount();
        }
        return total;
    }

    private static int line(GuiGraphicsExtractor graphics, Minecraft client, String text,
                            int y, int accent, int background) {
        int width = client.font.width(text);
        Draw.rounded(graphics, 4, y - 2, width + 10, 13, background);
        graphics.fill(4, y, 6, y + 9, accent);
        graphics.text(client.font, text, 9, y, Draw.WHITE, true);
        return y + 15;
    }
}
