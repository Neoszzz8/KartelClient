package pl.kartel.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Arrays;
import java.util.List;

public final class MenuScreen extends Screen {
    private static final int WIDTH = 420;
    private static final int HEIGHT = 286;
    private final Config config;
    private Module.Category category = Module.Category.HUD;

    public MenuScreen(Config config) {
        super(Component.literal("KartelClient"));
        this.config = config;
    }

    private int left() { return (width - WIDTH) / 2; }
    private int top() { return (height - HEIGHT) / 2; }

    @Override
    protected void init() {
        rebuild();
    }

    private void rebuild() {
        clearWidgets();
        int x = left(), y = top();
        int tabX = x + 12;
        for (Module.Category tab : Module.Category.values()) {
            final Module.Category selected = tab;
            addRenderableWidget(Button.builder(Component.literal(tab.title), b -> {
                category = selected;
                rebuild();
            }).pos(tabX, y + 48).size(74, 20).build());
            tabX += 79;
        }

        List<Module> modules = Arrays.stream(Module.values())
                .filter(module -> module.category == category).toList();
        for (int i = 0; i < modules.size(); i++) {
            Module module = modules.get(i);
            int col = i % 2, row = i / 2;
            int bx = x + 14 + col * 196;
            int by = y + 82 + row * 32;
            addRenderableWidget(Button.builder(label(module), b -> {
                config.toggle(module);
                b.setMessage(label(module));
            }).pos(bx, by).size(158, 24).build());
            addRenderableWidget(Button.builder(Component.literal("⚙"), b ->
                    minecraft.gui.setScreen(new ModuleSettingsScreen(config, module, this)))
                    .pos(bx + 162, by).size(28, 24).build());
        }

        addRenderableWidget(Button.builder(Component.literal("Wygląd GUI / HUD"),
                b -> minecraft.gui.setScreen(new ClientSettingsScreen(config, this)))
                .pos(x + 14, y + HEIGHT - 38).size(150, 24).build());
        addRenderableWidget(Button.builder(Component.literal("Reset ustawień"), b -> {
            config.reset();
            rebuild();
        }).pos(x + 172, y + HEIGHT - 38).size(112, 24).build());
        addRenderableWidget(Button.builder(Component.literal("Zamknij"), b -> onClose())
                .pos(x + WIDTH - 130, y + HEIGHT - 38).size(116, 24).build());
    }

    private Component label(Module module) {
        return Component.literal(module.title + "  [" + (config.isEnabled(module) ? "ON" : "OFF") + "]");
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        int x = left(), y = top();
        int accent = config.accent();
        Draw.rounded(graphics, x, y, WIDTH, HEIGHT, 0xF00D0D12);
        Draw.rounded(graphics, x, y, WIDTH, 4, accent);
        Draw.rounded(graphics, x + 8, y + 8, WIDTH - 16, 32, 0xFF17171D);
        graphics.text(font, "KARTELCLIENT", x + 18, y + 15, accent, true);
        graphics.text(font, "0.3.1  •  " + category.title, x + WIDTH - 126, y + 17, Draw.GREY, false);
        super.extractRenderState(graphics);
    }
}
