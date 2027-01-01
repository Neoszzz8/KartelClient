package pl.kartel.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.List;

public final class HudEditorScreen extends Screen {
    private final Config config;
    private final Screen parent;
    private Module dragging;

    public HudEditorScreen(Config config, Screen parent) {
        super(Component.literal("Edytor HUD"));
        this.config = config;
        this.parent = parent;
    }

    private static String display(Module module, String value, Config config) {
        if (!config.showLabel(module) && value.contains(":")) {
            return value.substring(value.indexOf(':') + 1).trim();
        }
        return value;
    }

    private int boxWidth(Module module, List<String> values, Minecraft client) {
        int w = 0;
        for (String line : values) {
            w = Math.max(w, client.font.width(display(module, line, config)) + 22);
        }
        return w;
    }

    private int boxHeight(List<String> values) {
        return Math.max(20, values.size() * 20);
    }

    private boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        graphics.fill(0, 0, width, height, 0x52070A12);
        Draw.rounded(graphics, width / 2 - 220, 12, 440, 46, 0xE8171B28);
        graphics.text(font, "EDYTOR HUD", width / 2 - 202, 21, config.accent(), true);
        graphics.text(font, "Przeciągnij element • prawy klik przywraca pozycję",
                width / 2 - 202, 37, Draw.GREY, false);
        Draw.button(graphics, width / 2 + 111, 22, 96, 25, "ZAPISZ / WRÓĆ", false, config.accent(), font);

        Minecraft client = Minecraft.getInstance();
        for (Module module : Module.values()) {
            if (!module.onHud() || !config.isEnabled(module)) continue;
            List<String> values = Hud.preview(module, client);
            if (values.isEmpty()) continue;
            int x = config.hudX(module), y = config.hudY(module);
            int w = boxWidth(module, values, client), h = boxHeight(values);
            Draw.rounded(graphics, x, y, w, h, dragging == module ? 0xF04A5874 : 0xD92A3448);
            graphics.fill(x + 2, y + 3, x + 4, y + h - 3, config.accent());
            for (int i = 0; i < values.size(); i++) {
                String line = display(module, values.get(i), config);
                graphics.text(font, line, x + 9, y + 6 + i * 20, Draw.WHITE, true);
            }
        }
        super.extractRenderState(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        if (event.button() == 1 && inside(mx, my, width / 2 + 111, 22, 96, 25)) {
            onClose();
            return true;
        }

        Minecraft client = Minecraft.getInstance();
        if (event.button() == 3) {
            for (int i = Module.values().length - 1; i >= 0; i--) {
                Module module = Module.values()[i];
                if (!module.onHud() || !config.isEnabled(module)) continue;
                List<String> values = Hud.preview(module, client);
                if (values.isEmpty()) continue;
                int x = config.hudX(module), y = config.hudY(module);
                if (inside(mx, my, x, y, boxWidth(module, values, client), boxHeight(values))) {
                    config.setHudPosition(module, 8, 8 + module.ordinal() * 18);
                    return true;
                }
            }
        }

        if (event.isLeftMouse()) {
            for (int i = Module.values().length - 1; i >= 0; i--) {
                Module module = Module.values()[i];
                if (!module.onHud() || !config.isEnabled(module)) continue;
                List<String> values = Hud.preview(module, client);
                if (values.isEmpty()) continue;
                int x = config.hudX(module), y = config.hudY(module);
                if (inside(mx, my, x, y, boxWidth(module, values, client), boxHeight(values))) {
                    dragging = module;
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
        if (dragging != null && event.isLeftMouse()) {
            config.setHudPosition(dragging,
                    Math.clamp(config.hudX(dragging) + (int) Math.round(deltaX), 0, Math.max(0, width - 30)),
                    Math.clamp(config.hudY(dragging) + (int) Math.round(deltaY), 0, Math.max(0, height - 24)));
            return true;
        }
        return super.mouseDragged(event, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.isLeftMouse() && dragging != null) {
            dragging = null;
            return true;
        }
        return super.mouseReleased(event);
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
