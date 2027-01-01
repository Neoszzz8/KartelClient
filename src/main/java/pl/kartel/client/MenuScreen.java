package pl.kartel.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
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

    private int panelWidth() { return Math.min(520, width - 20); }
    private int panelHeight() { return Math.min(430, height - 20); }
    private int left() { return (width - panelWidth()) / 2; }
    private int top() { return (height - panelHeight()) / 2; }
    private List<Module> visibleModules() {
        return Arrays.stream(Module.values())
                .filter(m -> category == Module.Category.ALL || m.category == category).toList();
    }
    private int cardWidth() { return (panelWidth() - 38) / 3; }
    private int cardX(int i) { return left() + 14 + (i % 3) * (cardWidth() + 5); }
    private int cardY(int i) { return top() + 112 + (i / 3) * 29; }

    @Override protected void init() {}

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        int mx = (int) event.x(), my = (int) event.y();
        int x = left(), y = top(), w = panelWidth(), h = panelHeight();
        int tabW = (w - 28) / Module.Category.values().length;
        if (my >= y + 58 && my <= y + 82 && mx >= x + 14 && mx <= x + w - 14) {
            int index = Math.clamp((mx - x - 14) / tabW, 0, Module.Category.values().length - 1);
            category = Module.Category.values()[index];
            return true;
        }
        List<Module> list = visibleModules();
        for (int i = 0; i < list.size(); i++) {
            int cx = cardX(i), cy = cardY(i), cw = cardWidth();
            if (mx >= cx && mx <= cx + cw - 28 && my >= cy && my <= cy + 25) {
                config.toggle(list.get(i));
                return true;
            }
            if (mx >= cx + cw - 25 && mx <= cx + cw && my >= cy && my <= cy + 25) {
                minecraft.gui.setScreen(new ModuleSettingsScreen(config, list.get(i), this));
                return true;
            }
        }
        int fy = y + h - 34;
        if (my >= fy && my <= fy + 24) {
            if (mx >= x + 14 && mx <= x + 124) minecraft.gui.setScreen(new HudEditorScreen(config, this));
            else if (mx >= x + 130 && mx <= x + 218) minecraft.gui.setScreen(new ClientSettingsScreen(config, this));
            else if (mx >= x + w - 164 && mx <= x + w - 94) config.reset();
            else if (mx >= x + w - 90 && mx <= x + w - 14) onClose();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        int x = left(), y = top(), w = panelWidth(), h = panelHeight(), accent = config.accent();
        Draw.rounded(g, x - 3, y - 2, w + 6, h + 4, 0x553B75A5);
        Draw.rounded(g, x, y, w, h, 0xF0141925);
        Draw.rounded(g, x + 1, y + 1, w - 2, h - 2, 0xE9232938);

        // Custom K emblem and wordmark.
        Draw.rounded(g, x + 14, y + 12, 34, 34, 0xFF252F43);
        g.fill(x + 22, y + 19, x + 26, y + 39, accent);
        g.fill(x + 26, y + 27, x + 39, y + 31, accent);
        g.fill(x + 29, y + 25, x + 33, y + 28, accent);
        g.fill(x + 29, y + 31, x + 33, y + 35, accent);
        g.text(font, "KARTEL", x + 57, y + 17, Draw.WHITE, true);
        g.text(font, "CLIENT", x + 57, y + 29, accent, true);
        int enabled = (int) Arrays.stream(Module.values()).filter(config::isEnabled).count();
        String count = enabled + " / " + Module.values().length + " MODUŁÓW";
        g.text(font, count, x + w - font.width(count) - 16, y + 25, Draw.GREY, false);

        int tabW = (w - 28) / Module.Category.values().length;
        for (int i = 0; i < Module.Category.values().length; i++) {
            int tx = x + 14 + i * tabW;
            boolean selected = category == Module.Category.values()[i];
            Draw.button(g, tx, y + 58, tabW - 3, 23, Module.Category.values()[i].title,
                    selected, accent, font);
        }
        g.text(font, category == Module.Category.ALL ? "WSZYSTKIE MODUŁY" : category.title.toUpperCase(),
                x + 16, y + 91, Draw.GREY, false);

        List<Module> list = visibleModules();
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int cx = cardX(i), cy = cardY(i), cw = cardWidth();
            boolean active = config.isEnabled(m);
            Draw.rounded(g, cx, cy, cw, 25, active ? 0xFF30394B : 0xFF222938);
            g.fill(cx + 5, cy + 6, cx + 7, cy + 19, active ? accent : 0xFF596171);
            String name = m.title;
            while (font.width(name) > cw - 75 && name.length() > 3) name = name.substring(0, name.length() - 1);
            if (!name.equals(m.title)) name += "…";
            g.text(font, name, cx + 12, cy + 9, active ? Draw.WHITE : 0xFFB7BDCA, false);
            Draw.rounded(g, cx + cw - 49, cy + 5, 28, 15, active ? accent : 0xFF555D6B);
            Draw.rounded(g, cx + (active ? cw - 31 : cw - 47), cy + 7, 11, 11, 0xFFF7F8FC);
            Draw.rounded(g, cx + cw - 17, cy + 5, 16, 15, 0xFF3A4354);
            g.text(font, "⚙", cx + cw - 15, cy + 8, Draw.WHITE, false);
        }

        int fy = y + h - 34;
        Draw.button(g, x + 14, fy, 110, 23, "Edytuj HUD", false, accent, font);
        Draw.button(g, x + 130, fy, 88, 23, "Wygląd", false, accent, font);
        Draw.button(g, x + w - 164, fy, 70, 23, "Reset", false, accent, font);
        Draw.button(g, x + w - 90, fy, 76, 23, "Zamknij", false, accent, font);
        super.extractRenderState(g);
    }
}