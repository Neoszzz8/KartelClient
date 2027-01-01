package pl.kartel.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.Arrays;
import java.util.List;

public final class MenuScreen extends Screen {
    private final Config config;
    private Module.Category category = Module.Category.ALL;

    public MenuScreen(Config config) {
        super(Component.literal("KartelClient"));
        this.config = config;
    }

    private int panelWidth() { return Math.min(460, width - 24); }
    private int panelHeight() { return Math.min(360, height - 24); }
    private int left() { return (width - panelWidth()) / 2; }
    private int top() { return (height - panelHeight()) / 2; }

    @Override
    protected void init() { rebuild(); }

    private void rebuild() {
        clearWidgets();
        int x = left(), y = top(), w = panelWidth(), h = panelHeight();

        int tabWidth = (w - 28) / Module.Category.values().length;
        int tx = x + 14;
        for (Module.Category tab : Module.Category.values()) {
            final Module.Category chosen = tab;
            addRenderableWidget(Button.builder(Component.literal(tab.title), b -> {
                category = chosen;
                rebuild();
            }).pos(tx, y + 56).size(tabWidth - 3, 21).build());
            tx += tabWidth;
        }

        List<Module> list = Arrays.stream(Module.values())
                .filter(m -> category == Module.Category.ALL || m.category == category)
                .toList();

        int columns = 3;
        int colWidth = (w - 28) / columns;
        for (int i = 0; i < list.size(); i++) {
            Module module = list.get(i);
            int col = i % columns, row = i / columns;
            int bx = x + 14 + col * colWidth;
            int by = y + 102 + row * 27;
            int buttonWidth = Math.max(70, colWidth - 27);
            addRenderableWidget(Button.builder(label(module), b -> {
                config.toggle(module);
                b.setMessage(label(module));
            }).pos(bx, by).size(buttonWidth, 22).build());
            addRenderableWidget(Button.builder(Component.literal("⚙"), b ->
                    minecraft.gui.setScreen(new ModuleSettingsScreen(config, module, this)))
                    .pos(bx + buttonWidth + 3, by).size(22, 22).build());
        }

        int footerY = y + h - 34;
        addRenderableWidget(Button.builder(Component.literal("Edytuj HUD"),
                b -> minecraft.gui.setScreen(new HudEditorScreen(config, this)))
                .pos(x + 14, footerY).size(104, 23).build());
        addRenderableWidget(Button.builder(Component.literal("Wygląd"),
                b -> minecraft.gui.setScreen(new ClientSettingsScreen(config, this)))
                .pos(x + 124, footerY).size(78, 23).build());
        addRenderableWidget(Button.builder(Component.literal("Reset"),
                b -> { config.reset(); rebuild(); })
                .pos(x + w - 164, footerY).size(66, 23).build());
        addRenderableWidget(Button.builder(Component.literal("Zamknij"), b -> onClose())
                .pos(x + w - 92, footerY).size(78, 23).build());
    }

    private Component label(Module module) {
        return Component.literal((config.isEnabled(module) ? "● " : "○ ") + module.title);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        int x = left(), y = top(), w = panelWidth(), h = panelHeight();
        int accent = config.accent();
        Draw.rounded(graphics, x - 2, y - 2, w + 4, h + 4, 0x503B75A5);
        Draw.rounded(graphics, x, y, w, h, 0xE8171B28);
        Draw.rounded(graphics, x + 1, y + 1, w - 2, h - 2, 0xA8202635);
        graphics.fill(x + 2, y + 2, x + w - 2, y + 3, 0x45FFFFFF);

        Draw.rounded(graphics, x + 12, y + 10, w - 24, 36, 0xA8323B50);
        graphics.fill(x + 14, y + 11, x + w - 14, y + 12, 0x55FFFFFF);
        graphics.fill(x + 14, y + 16, x + 17, y + 39, accent);
        graphics.text(font, "KARTELCLIENT", x + 25, y + 20, accent, true);
        int enabled = (int) Arrays.stream(Module.values()).filter(config::isEnabled).count();
        graphics.text(font, enabled + " / " + Module.values().length + " aktywnych",
                x + w - 145, y + 22, Draw.WHITE, false);
        graphics.text(font, category == Module.Category.ALL ? "WSZYSTKIE MODUŁY" : category.title.toUpperCase(),
                x + 16, y + 84, Draw.GREY, false);
        super.extractRenderState(graphics);
    }
}
