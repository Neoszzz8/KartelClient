package pl.kartel.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class HudEditorScreen extends Screen {
    private final Config config;
    private Module dragged;
    private int offsetX;
    private int offsetY;

    public HudEditorScreen(Config config) {
        super(Component.literal("Edytor HUD"));
        this.config = config;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        for (Module module : Module.values()) {
            if (module.onHud() && config.isEnabled(module)) {
                Config.Position position = config.position(module);
                Draw.rounded(graphics, position.x - 3, position.y - 3, 10, 10, Draw.RED);
            }
        }
        graphics.centeredText(this.font, "Przeci\u0105gnij czerwony punkt. K\u00f3\u0142ko myszy zmienia rozmiar. ESC zapisuje.",
                this.width / 2, this.height / 2, Draw.WHITE);
    }

    private Module at(double mouseX, double mouseY) {
        for (Module module : Module.values()) {
            if (module.onHud() && config.isEnabled(module)) {
                Config.Position position = config.position(module);
                if (Draw.inside(mouseX, mouseY, position.x - 3, position.y - 3, 40, 14)) {
                    return module;
                }
            }
        }
        return null;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        dragged = at(event.x(), event.y());
        if (dragged != null) {
            offsetX = (int) event.x() - config.position(dragged).x;
            offsetY = (int) event.y() - config.position(dragged).y;
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (dragged == null) {
            return super.mouseDragged(event, dragX, dragY);
        }
        Config.Position position = config.position(dragged);
        position.x = Math.clamp((int) event.x() - offsetX, 0, this.width - 10);
        position.y = Math.clamp((int) event.y() - offsetY, 0, this.height - 10);
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragged = null;
        config.save();
        return super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        Module module = at(mouseX, mouseY);
        if (module == null) {
            return false;
        }
        Config.Position position = config.position(module);
        position.scale = Math.clamp(position.scale + (float) scrollY * 0.1f, 0.5f, 2.5f);
        config.save();
        return true;
    }

    @Override
    public void onClose() {
        config.save();
        super.onClose();
    }
}
