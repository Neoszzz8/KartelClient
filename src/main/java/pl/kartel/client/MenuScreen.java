package pl.kartel.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.List;

public final class MenuScreen extends Screen {
    private static final int W = 340;
    private static final int H = 230;

    private final Config config;
    private Module.Category category = Module.Category.HUD;
    private final long opened = System.currentTimeMillis();

    public MenuScreen(Config config) {
        super(Component.literal("KartelClient"));
        this.config = config;
    }

    private int left() {
        return (this.width - W) / 2;
    }

    private int top() {
        return (this.height - H) / 2;
    }

    private List<Module> visible() {
        return Arrays.stream(Module.values()).filter(module -> module.category == category).toList();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        int mouseX = graphics.mouseX();
        int mouseY = graphics.mouseY();
        float progress = Math.min(1f, (System.currentTimeMillis() - opened) / 180f);
        int x = left();
        int y = top() + Math.round((1 - progress) * 14);

        Draw.rounded(graphics, x, y, W, H, 0xF00D0D10);
        Draw.rounded(graphics, x, y, 90, H, 0xFF151519);
        graphics.text(this.font, "KARTEL", x + 12, y + 12, Draw.RED, true);
        graphics.text(this.font, "CLIENT 0.2.0", x + 12, y + 23, Draw.GREY, false);

        int tabY = y + 44;
        for (Module.Category tab : Module.Category.values()) {
            boolean hover = Draw.inside(mouseX, mouseY, x + 6, tabY, 78, 18);
            if (tab == category || hover) {
                Draw.rounded(graphics, x + 6, tabY, 78, 18, tab == category ? Draw.RED : 0xFF222228);
            }
            graphics.text(this.font, tab.title, x + 14, tabY + 5, Draw.WHITE, false);
            tabY += 22;
        }

        int index = 0;
        for (Module module : visible()) {
            int cardX = x + 98 + (index % 2) * 120;
            int cardY = y + 10 + (index / 2) * 34;
            boolean on = config.isEnabled(module);
            boolean hover = Draw.inside(mouseX, mouseY, cardX, cardY, 114, 28);
            Draw.rounded(graphics, cardX, cardY, 114, 28, hover ? 0xFF26262D : 0xFF1A1A1F);
            graphics.text(this.font, module.title, cardX + 7, cardY + 10, Draw.WHITE, false);
            Draw.rounded(graphics, cardX + 91, cardY + 9, 18, 10, on ? Draw.RED : 0xFF44444D);
            Draw.rounded(graphics, cardX + (on ? 100 : 92), cardY + 10, 8, 8, Draw.WHITE);
            index++;
        }

        button(graphics, "Edytuj HUD", x + 98, y + H - 26, mouseX, mouseY);
        button(graphics, "Domy\u015blne", x + 218, y + H - 26, mouseX, mouseY);
    }

    private void button(GuiGraphicsExtractor graphics, String label, int x, int y, int mouseX, int mouseY) {
        boolean hover = Draw.inside(mouseX, mouseY, x, y, 114, 18);
        Draw.rounded(graphics, x, y, 114, 18, hover ? Draw.RED : 0xFF222228);
        graphics.centeredText(this.font, label, x + 57, y + 5, Draw.WHITE);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) {
            return super.mouseClicked(event, doubleClick);
        }
        int x = left();
        int y = top();
        int tabY = y + 44;
        for (Module.Category tab : Module.Category.values()) {
            if (Draw.inside(event.x(), event.y(), x + 6, tabY, 78, 18)) {
                category = tab;
                return true;
            }
            tabY += 22;
        }
        int index = 0;
        for (Module module : visible()) {
            if (Draw.inside(event.x(), event.y(), x + 98 + (index % 2) * 120, y + 10 + (index / 2) * 34, 114, 28)) {
                config.toggle(module);
                return true;
            }
            index++;
        }
        if (Draw.inside(event.x(), event.y(), x + 98, y + H - 26, 114, 18)) {
            this.minecraft.gui.setScreen(new HudEditorScreen(config));
            return true;
        }
        if (Draw.inside(event.x(), event.y(), x + 218, y + H - 26, 114, 18)) {
            config.reset();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }
}
