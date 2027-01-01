package pl.kartel.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class HudEditorScreen extends Screen {
    private final Config config;
    private final Screen parent;
    private Module dragging;

    public HudEditorScreen(Config config, Screen parent) {
        super(Component.literal("Edytor HUD"));
        this.config = config;
        this.parent = parent;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        graphics.fill(0, 0, width, height, 0x30000000);
        Draw.rounded(graphics, width / 2 - 174, 12, 348, 42, 0xE8171B28);
        graphics.centeredText(font, "EDYTOR HUD", width / 2, 21, config.accent());
        graphics.centeredText(font, "Przytrzymaj lewy przycisk i przeciągnij moduł",
                width / 2, 37, Draw.GREY);

        Minecraft client = Minecraft.getInstance();
        for (Module module : Module.values()) {
            if (!module.onHud() || !config.isEnabled(module)) continue;
            var values = Hud.preview(module, client);
            if (values.isEmpty()) continue;

            String value = values.get(0);
            if (!config.showLabel(module) && value.contains(":")) {
                value = value.substring(value.indexOf(':') + 1).trim();
            }

            int x = config.hudX(module);
            int y = config.hudY(module);
            int boxWidth = client.font.width(value) + 22;
            int color = dragging == module ? 0xF04A5874 : 0xD92A3448;
            Draw.rounded(graphics, x, y, boxWidth, 20, color);
            graphics.fill(x + 2, y + 3, x + 4, y + 17, config.accent());
            graphics.text(font, value, x + 9, y + 6, Draw.WHITE, true);
        }
        super.extractRenderState(graphics);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            double mouseX = event.x();
            double mouseY = event.y();
            Minecraft client = Minecraft.getInstance();

            for (int i = Module.values().length - 1; i >= 0; i--) {
                Module module = Module.values()[i];
                if (!module.onHud() || !config.isEnabled(module)) continue;
                var values = Hud.preview(module, client);
                if (values.isEmpty()) continue;

                int boxWidth = 0;
                for (String line : values) {
                    if (!config.showLabel(module) && line.contains(":")) {
                        line = line.substring(line.indexOf(':') + 1).trim();
                    }
                    boxWidth = Math.max(boxWidth, client.font.width(line) + 22);
                }
                int x = config.hudX(module), y = config.hudY(module);
                int boxHeight = Math.max(20, values.size() * 20);
                if (mouseX >= x && mouseX <= x + boxWidth && mouseY >= y && mouseY <= y + boxHeight) {
                    dragging = module;
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        if (dragging != null && event.button() == 0) {
            int newX = config.hudX(dragging) + (int) Math.round(deltaX);
            int newY = config.hudY(dragging) + (int) Math.round(deltaY);
            config.setHudPosition(dragging,
                    Math.clamp(newX, 0, Math.max(0, width - 30)),
                    Math.clamp(newY, 0, Math.max(0, height - 24)));
            return true;
        }
        return super.mouseDragged(event, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == 0 && dragging != null) {
            dragging = null;
            return true;
        }
        return super.mouseReleased(event);
    }

    @Override
    public void onClose() {
        minecraft.gui.setScreen(parent);
    }
}
