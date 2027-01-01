package pl.kartel.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStack;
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
        int accent = config.accent();
        int background = ((config.opacity() * 255 / 100) << 24) | 0x00101018;
        graphics.pose().pushMatrix();
        graphics.pose().scale(config.hudScale());
        for (Module module : Module.values()) {
            if (!module.onHud() || !config.isEnabled(module)) continue;
            List<String> values = values(module, client);
            int x = config.hudX(module), y = config.hudY(module);
            for (String value : values) {
                String shown = config.showLabel(module)
                        ? value
                        : value.substring(value.indexOf(':') >= 0 ? value.indexOf(':') + 1 : 0).trim();
                int w = client.font.width(shown) + 18;
                Draw.rounded(graphics, x, y, w, 18, background);
                graphics.fill(x + 2, y + 4, x + 4, y + 14, accent);
                graphics.text(client.font, shown, x + 9, y + 5, Draw.WHITE, true);
                y += 20;
            }
        }
        graphics.pose().popMatrix();
    }

    public static List<String> preview(Module module, Minecraft client) {
        return values(module, client);
    }

    private static List<String> values(Module module, Minecraft client) {
        var player = client.player;
        List<String> out = new ArrayList<>();
        if (player == null) return out;
        switch (module) {
            case FPS -> out.add("FPS: " + client.getFps());
            case COORDINATES -> out.add(String.format(Locale.ROOT, "XYZ: %.1f %.1f %.1f",
                    player.getX(), player.getY(), player.getZ()));
            case BLOCK_POSITION -> out.add("Blok: " + player.blockPosition().getX() + " " + player.blockPosition().getY() + " " + player.blockPosition().getZ());
            case WORLD_TIME -> {
                long time = Math.floorMod(player.level().getDayTime(), 24000L);
                long ticks = (time + 6000L) % 24000L;
                int hours = (int) (ticks / 1000L);
                int minutes = (int) ((ticks % 1000L) * 60L / 1000L);
                out.add(String.format(Locale.ROOT, "Czas świata: %02d:%02d", hours, minutes));
            }
            case OFFHAND_ITEM -> out.add("Druga ręka: " + (player.getOffhandItem().isEmpty() ? "pusta" : player.getOffhandItem().getHoverName().getString()));
            case SHIELD_STATUS -> {
                var shield = player.getOffhandItem().is(Items.SHIELD) ? player.getOffhandItem()
                        : player.getMainHandItem().is(Items.SHIELD) ? player.getMainHandItem() : null;
                out.add("Tarcza: " + (shield == null ? "brak" : (shield.getMaxDamage() - shield.getDamageValue()) + " / " + shield.getMaxDamage()));
            }
            case DIRECTION -> out.add("Kierunek: " + player.getDirection().getName());
            case CLOCK -> out.add("Godzina: " + LocalTime.now().format(TIME));
            case PING -> {
                var info = client.getConnection() == null
                        ? null : client.getConnection().getPlayerInfo(player.getUUID());
                out.add("Ping: " + (info == null ? "-" : info.getLatency() + " ms"));
            }
            case CPS -> out.add("CPS: " + Stats.cps());
            case TOTEMS -> out.add("Totemy: " + count(player, Items.TOTEM_OF_UNDYING));
            case ARROWS -> out.add("Strzały: " + count(player, Items.ARROW));
            case SPEED -> out.add(String.format(Locale.ROOT, "Prędkość: %.1f bl/s", Stats.speed));
            case JUMPS -> out.add("Skoki: " + Stats.jumps);
            case BIOME -> out.add("Biom: " + player.level().getBiome(player.blockPosition())
                    .unwrapKey().map(key -> key.identifier().getPath()).orElse("-"));
            case SESSION -> out.add("Sesja: " + Stats.sessionTime());
            case HEALTH -> out.add(String.format(Locale.ROOT, "HP: %.1f", player.getHealth()));
            case HUNGER -> out.add("Głód: " + player.getFoodData().getFoodLevel() + "/20");
            case SATURATION -> out.add(String.format(Locale.ROOT, "Nasycenie: %.1f", player.getFoodData().getSaturationLevel()));
            case ENDER_PEARLS -> out.add("Perły: " + count(player, Items.ENDER_PEARL));
            case GOLDEN_APPLES -> out.add("Gapple: " + count(player, Items.GOLDEN_APPLE));
            case EFFECTS -> {
                for (var effect : player.getActiveEffects()) {
                    String name = effect.getEffect().value().getDisplayName().getString();
                    int level = effect.getAmplifier() + 1;
                    String duration;
                    if (effect.isInfiniteDuration()) {
                        duration = "∞";
                    } else {
                        int seconds = Math.max(0, effect.getDuration() / 20);
                        duration = String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
                    }
                    out.add(name + " " + level + ": " + duration);
                }
                if (out.isEmpty()) out.add("Efekty: brak");
            }
            case PEARL_COOLDOWN -> out.add("Cooldown perły: " + (player.getCooldowns().isOnCooldown(new ItemStack(Items.ENDER_PEARL)) ? "TAK" : "NIE"));
            case EXPERIENCE -> out.add("XP: " + player.experienceLevel);
            case DAY_COUNTER -> out.add("Dzień: " + (player.level().getGameTime() / 24000L + 1));
            case MEMORY -> {
                Runtime runtime = Runtime.getRuntime();
                out.add("RAM: " + ((runtime.totalMemory() - runtime.freeMemory()) / 1048576L) + " MB");
            }
            case ARMOR_STATUS -> {
                String[] names = {"Buty", "Nogawice", "Napierśnik", "Hełm"};
                for (int slot = 0; slot < 4; slot++) {
                    var stack = player.getItemBySlot(switch (slot) {
                        case 0 -> net.minecraft.world.entity.EquipmentSlot.FEET;
                        case 1 -> net.minecraft.world.entity.EquipmentSlot.LEGS;
                        case 2 -> net.minecraft.world.entity.EquipmentSlot.CHEST;
                        default -> net.minecraft.world.entity.EquipmentSlot.HEAD;
                    });
                    if (!stack.isEmpty()) {
                        out.add(names[slot] + ": " + (stack.getMaxDamage() - stack.getDamageValue())
                                + " / " + stack.getMaxDamage());
                    }
                }
                if (out.isEmpty()) out.add("Armor: brak");
            }
            case KEYSTROKES -> out.add("W " + (client.options.keyUp.isDown() ? "■" : "□")
                    + "  A " + (client.options.keyLeft.isDown() ? "■" : "□")
                    + "  S " + (client.options.keyDown.isDown() ? "■" : "□")
                    + "  D " + (client.options.keyRight.isDown() ? "■" : "□")
                    + "  SPACE " + (client.options.keyJump.isDown() ? "■" : "□"));
            default -> { }
        }
        return out;
    }

    private static int count(net.minecraft.client.player.LocalPlayer player,
                             net.minecraft.world.item.Item item) {
        int total = 0;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            var stack = player.getInventory().getItem(slot);
            if (stack.is(item)) total += stack.getCount();
        }
        return total;
    }
}
