package pl.kartel.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.Arrays;
import java.util.List;

public final class MenuScreen extends Screen {
    private static final int WIDTH = 520, HEIGHT = 420;
    private final Config config;
    private Module.Category category = Module.Category.ALL;
    public MenuScreen(Config config) { super(Component.literal("KartelClient")); this.config = config; }
    private int left() { return (width - WIDTH) / 2; }
    private int top() { return (height - HEIGHT) / 2; }
    @Override protected void init() { rebuild(); }

    private void rebuild() {
        clearWidgets(); int x = left(), y = top(); int tx = x + 14;
        for (Module.Category tab : Module.Category.values()) {
            final Module.Category chosen = tab;
            addRenderableWidget(Button.builder(Component.literal(tab.title), b -> { category = chosen; rebuild(); }).pos(tx, y + 52).size(78, 22).build()); tx += 82;
        }
        List<Module> list = Arrays.stream(Module.values()).filter(m -> category == Module.Category.ALL || m.category == category).toList();
        int enabled = (int) Arrays.stream(Module.values()).filter(config::isEnabled).count();
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i); int col = i % 3, row = i / 3; int bx = x + 14 + col * 164, by = y + 88 + row * 31;
            addRenderableWidget(Button.builder(label(m), b -> { config.toggle(m); b.setMessage(label(m)); }).pos(bx, by).size(128, 24).build());
            addRenderableWidget(Button.builder(Component.literal("⚙"), b -> minecraft.gui.setScreen(new ModuleSettingsScreen(config, m, this))).pos(bx + 130, by).size(26, 24).build());
        }
        addRenderableWidget(Button.builder(Component.literal("Edytuj pozycje HUD"), b -> minecraft.gui.setScreen(new HudEditorScreen(config, this))).pos(x + 16, y + HEIGHT - 40).size(150, 25).build());
        addRenderableWidget(Button.builder(Component.literal("Wygląd / Liquid Glass"), b -> minecraft.gui.setScreen(new ClientSettingsScreen(config, this))).pos(x + 174, y + HEIGHT - 40).size(160, 25).build());
        addRenderableWidget(Button.builder(Component.literal("Reset"), b -> { config.reset(); rebuild(); }).pos(x + 342, y + HEIGHT - 40).size(72, 25).build());
        addRenderableWidget(Button.builder(Component.literal("Zamknij"), b -> onClose()).pos(x + WIDTH - 96, y + HEIGHT - 40).size(80, 25).build());
    }
    private Component label(Module m) { return Component.literal((config.isEnabled(m) ? "●  " : "○  ") + m.title); }
    @Override public void extractRenderState(GuiGraphicsExtractor g) {
        int x=left(), y=top(), a=config.accent();
        Draw.rounded(g,x-3,y-3,WIDTH+6,HEIGHT+6,0x603B75A5);
        Draw.rounded(g,x,y,WIDTH,HEIGHT,0xE8171B28);
        Draw.rounded(g,x+1,y+1,WIDTH-2,HEIGHT-2,0xA82A3040);
        g.fill(x+2,y+2,x+WIDTH-2,y+3,0x70FFFFFF);
        Draw.rounded(g,x+12,y+10,WIDTH-24,34,0xA83A4356);
        g.fill(x+14,y+11,x+WIDTH-14,y+12,0x70FFFFFF);
        g.text(font,"KARTELCLIENT",x+24,y+20,a,true);
        int enabled=(int)Arrays.stream(Module.values()).filter(config::isEnabled).count();
        g.text(font,"0.4.0  •  " + enabled + " / " + Module.values().length + " włączonych",x+WIDTH-215,y+21,Draw.WHITE,false);
        g.text(font,"Wszystkie moduły",x+18,y+79,Draw.GREY,false);
        super.extractRenderState(g);
    }
}
