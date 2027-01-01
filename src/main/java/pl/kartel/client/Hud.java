package pl.kartel.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class Hud {
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final EquipmentSlot[] ARMOR = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private Hud() {
    }

    public static void draw(GuiGraphicsExtractor graphics, Config config) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null) {
            return;
        }
        int cps = Stats.cps(client);
        for (Module module : Module.values()) {
            if (!module.onHud() || !config.isEnabled(module)) {
                continue;
            }
            Config.Position position = config.position(module);
            graphics.pose().pushMatrix();
            graphics.pose().translate(position.x, position.y);
            graphics.pose().scale(position.scale);
            if (module == Module.ARMOR) {
                armor(graphics, client.player);
            } else if (module == Module.KEYSTROKES) {
                keys(graphics, client);
            } else {
                int y = 0;
                for (String text : text(module, client, cps)) {
                    box(graphics, client, text, y);
                    y += 15;
                }
            }
            graphics.pose().popMatrix();
        }
    }

    private static List<String> text(Module module, Minecraft client, int cps) {
        LocalPlayer player = client.player;
        List<String> lines = new ArrayList<>();
        switch (module) {
            case FPS -> lines.add("FPS: " + client.getFps());
            case COORDINATES -> lines.add(String.format(Locale.ROOT, "XYZ: %.1f %.1f %.1f",
                    player.getX(), player.getY(), player.getZ()));
            case DIRECTION -> lines.add("Kierunek: " + player.getDirection().getName());
            case CLOCK -> lines.add(LocalTime.now().format(TIME));
            case PING -> {
                var info = client.getConnection() == null ? null
                        : client.getConnection().getPlayerInfo(player.getUUID());
                lines.add("Ping: " + (info == null ? "-" : info.getLatency() + " ms"));
            }
            case CPS -> lines.add("CPS: " + cps);
            case BIOME -> lines.add("Biom: " + player.level().getBiome(player.blockPosition())
                    .unwrapKey().map(key -> key.identifier().getPath()).orElse("-"));
            case TOTEMS -> lines.add("Totemy: " + count(player, Items.TOTEM_OF_UNDYING));
            case ARROWS -> lines.add("Strza\u0142y: " + count(player, Items.ARROW));
            case SPEED -> lines.add(String.format(Locale.ROOT, "%.1f b/s", Stats.speed));
            case JUMPS -> lines.add("Skoki: " + Stats.jumps);
            case POTIONS -> {
                for (MobEffectInstance effect : player.getActiveEffects()) {
                    int seconds = effect.getDuration() / 20;
                    lines.add(effect.getEffect().value().getDisplayName().getString()
                            + " " + (effect.getAmplifier() + 1)
                            + (effect.isInfiniteDuration() ? ""
                            : String.format(Locale.ROOT, " %d:%02d", seconds / 60, seconds % 60)));
                }
            }
            default -> {
            }
        }
        return lines;
    }

    private static int count(LocalPlayer player, net.minecraft.world.item.Item item) {
        int total = 0;
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (stack.is(item)) {
                total += stack.getCount();
            }
        }
        return total;
    }

    private static void box(GuiGraphicsExtractor graphics, Minecraft client, String text, int y) {
        int width = client.font.width(text) + 10;
        Draw.rounded(graphics, 0, y, width, 13, 0xC0101014);
        graphics.fill(0, y + 2, 2, y + 11, Draw.RED);
        graphics.text(client.font, text, 6, y + 3, Draw.WHITE, true);
    }

    private static void armor(GuiGraphicsExtractor graphics, LocalPlayer player) {
        int y = 0;
        for (EquipmentSlot slot : ARMOR) {
            ItemStack stack = player.getItemBySlot(slot);
            Draw.rounded(graphics, 0, y, 56, 18, 0xC0101014);
            if (!stack.isEmpty()) {
                graphics.item(stack, 2, y + 1);
                if (stack.isDamageableItem()) {
                    graphics.text(Minecraft.getInstance().font,
                            String.valueOf(stack.getMaxDamage() - stack.getDamageValue()),
                            22, y + 5, Draw.WHITE, true);
                }
            }
            y += 19;
        }
    }

    private static void keys(GuiGraphicsExtractor graphics, Minecraft client) {
        key(graphics, client, "W", 21, 0, 20, client.options.keyUp.isDown());
        key(graphics, client, "A", 0, 21, 20, client.options.keyLeft.isDown());
        key(graphics, client, "S", 21, 21, 20, client.options.keyDown.isDown());
        key(graphics, client, "D", 42, 21, 20, client.options.keyRight.isDown());
        key(graphics, client, "SPACJA", 0, 42, 62, client.options.keyJump.isDown());
    }

    private static void key(GuiGraphicsExtractor graphics, Minecraft client, String label,
                            int x, int y, int width, boolean down) {
        Draw.rounded(graphics, x, y, width, 20, down ? Draw.RED : 0xC0101014);
        graphics.centeredText(client.font, label, x + width / 2, y + 6, Draw.WHITE);
    }
}
