package pl.kartel.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import java.util.Arrays;
import java.util.List;\nimport java.util.HashMap;\nimport java.util.Map;

public final class MenuScreen extends Screen {
    private final Config config;
    private Module.Category category = Module.Category.ALL;\n    private final Map<Module, Long> animationStarted = new HashMap<>();\n    private final Map<Module, Boolean> animationFrom = new HashMap<>();

    public MenuScreen(Config config) {
        super(Component.literal("KartelClient"));
        this.config = config;
    }

    private int panelWidth() { return Math.min(500, width - 20); }
    private int panelHeight() { return Math.min(370, height - 20); }
    private int left() { return (width - panelWidth()) / 2; }
    private int top() { return (height - panelHeight()) / 2; }

    private List<Module> visibleModules() {
        return Arrays.stream(Module.values())
                .filter(m -> category == Module.Category.ALL || m.category == category)
                .toList();
    }

    private int cardX(int index) {
        int colWidth = (panelWidth() - 28) / 3;
        return left() + 14 + (index % 3) * colWidth;
    }

    private int cardY(int index) { return top() + 102 + (index / 3) * 27; }
    private int cardWidth() { return (panelWidth() - 28) / 3 - 6; }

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

        List<Module> list = visibleModules();
        for (int i = 0; i < list.size(); i++) {
            Module module = list.get(i);
            int bx = cardX(i), by = cardY(i);
            addRenderableWidget(Button.builder(Component.literal("⚙"), b ->
                    minecraft.gui.setScreen(new ModuleSettingsScreen(config, module, this)))
                    .pos(bx + cardWidth() - 23, by + 3).size(20, 19).build());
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

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            double mx = event.x(), my = event.y();
            List<Module> list = visibleModules();
            for (int i = 0; i < list.size(); i++) {
                int x = cardX(i), y = cardY(i);
                if (mx >= x && mx <= x + cardWidth() - 25
                        && my >= y && my <= y + 24) {
                    config.toggle(list.get(i));
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        int x = left(), y = top(), w = panelWidth(), h = panelHeight();
        int accent = config.accent();

        // Layered translucent surfaces create a lightweight glass-like look.
        Draw.rounded(graphics, x - 3, y - 2, w + 6, h + 4, 0x503B75A5);
        Draw.rounded(graphics, x, y, w, h, 0xE8171B28);
        Draw.rounded(graphics, x + 1, y + 1, w - 2, h - 2, 0xC9232938);
        graphics.fill(x + 3, y + 2, x + w - 3, y + 3, 0x55FFFFFF);
        Draw.rounded(graphics, x + 12, y + 10, w - 24, 36, 0xA8323B50);
        graphics.fill(x + 14, y + 11, x + w - 14, y + 12, 0x55FFFFFF);
        graphics.fill(x + 14, y + 16, x + 17, y + 39, accent);
        graphics.text(font, "KARTELCLIENT", x + 25, y + 20, accent, true);
        int enabled = (int) Arrays.stream(Module.values()).filter(config::isEnabled).count();
        graphics.text(font, enabled + " / " + Module.values().length + " aktywnych",
                x + w - 145, y + 22, Draw.WHITE, false);

        graphics.text(font, category == Module.Category.ALL ? "WSZYSTKIE MODUŁY" : category.title.toUpperCase(),
                x + 16, y + 84, Draw.GREY, false);

        List<Module> list = visibleModules();
        for (int i = 0; i < list.size(); i++) {
            Module module = list.get(i);
            int cx = cardX(i), cy = cardY(i), cw = cardWidth();
            boolean active = config.isEnabled(module);
            Draw.rounded(graphics, cx, cy, cw, 24, active ? 0xC9323B50 : 0xA8242A38);
            graphics.fill(cx + 2, cy + 4, cx + 4, cy + 20, active ? accent : 0xFF596171);
            String name = module.title;
            while (font.width(name) > 62 && name.length() > 4) name = name.substring(0, name.length() - 1);
            if (!name.equals(module.title)) name += "…";
            graphics.text(font, name, cx + 8, cy + 8, active ? Draw.WHITE : 0xFFB7BDCA, false);

            int sx = cx + cw - 58, sy = cy + 5;
            Draw.rounded(graphics, sx, sy, 31, 14, active ? accent : 0xFF555D6B);
            int knobX = active ? sx + 18 : sx + 3;
            Draw.rounded(graphics, knobX, sy + 2, 10, 10, 0xFFF7F8FC);
            graphics.text(font, active ? "ON" : "OFF", sx - 1, sy + 17,
                    active ? accent : Draw.GREY, false);
        }
        super.extractRenderState(graphics);
    }
}
