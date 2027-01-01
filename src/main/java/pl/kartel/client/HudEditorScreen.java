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
    private int dragOffsetX;
    private int dragOffsetY;

    public HudEditorScreen(Config config, Screen parent) {
        super(Component.literal("Edytor HUD"));
        this.config = config;
        this.parent = parent;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        Draw.rounded(graphics, width / 2 - 190, 12, 380, 42, 0xD91B2333);
        graphics.centeredText(font, "EDYTOR HUD • PRZECIĄGAJ ELEMENTY",
                width / 2, 24, config.accent());
        graphics.centeredText(font, "Zapis pozycji następuje automatycznie",
                width / 2, 39, Draw.GREY);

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
            Draw.rounded(graphics, x, y, boxWidth, 19, 0xD92A3448);
            graphics.fill(x + 2, y + 3, x + 4, y + 16, config.accent());
            Draw.text(graphics, font, value, x + 9, y + 6, Draw.WHITE, true);
            graphics.fill(x + boxWidth - 5, y + 2, x + boxWidth - 3, y + 17, 0x70FFFFFF);
        }
        super.extractRenderState(graphics);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.isLeftMouse()) {
            double mouseX = event.x();
            double mouseY = event.y();

            for (Module module : Module.values()) {
                if (!module.onHud() || !config.isEnabled(module)) continue;

                int x = config.hudX(module);
                int y = config.hudY(module);
                if (mouseX >= x && mouseX <= x + 240 && mouseY >= y && mouseY <= y + 22) {
                    dragging = module;
                    dragOffsetX = (int) mouseX - x;
                    dragOffsetY = (int) mouseY - y;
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
                    (int) event.x() - dragOffsetX,
                    (int) event.y() - dragOffsetY);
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
}
