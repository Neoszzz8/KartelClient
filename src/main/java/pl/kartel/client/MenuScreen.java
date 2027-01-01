package pl.kartel.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import java.util.Arrays;
import java.util.List;

public final class MenuScreen extends Screen {
    private static final int SIDEBAR_W = 142;
    private static final int CARD_H = 58;
    private static final int ROW_H = 66;
    private final Config config;
    private Module.Category category = Module.Category.ALL;
    private double scroll;

    public MenuScreen(Config config) {
        super(Component.literal("KartelClient"));
        this.config = config;
    }

    private int panelWidth() { return Math.min(760, width - 24); }
    private int panelHeight() { return Math.min(500, height - 24); }
    private int left() { return (width - panelWidth()) / 2; }
    private int top() { return (height - panelHeight()) / 2; }
    private int contentX() { return left() + SIDEBAR_W + 22; }
    private int contentWidth() { return panelWidth() - SIDEBAR_W - 36; }
    private int footerY() { return top() + panelHeight() - 42; }
    private int viewportTop() { return top() + 124; }
    private int viewportBottom() { return footerY() - 12; }
    private int viewportHeight() { return Math.max(60, viewportBottom() - viewportTop()); }
    private int cardWidth() { return (contentWidth() - 10) / 2; }
    private int cardX(int index) { return contentX() + (index % 2) * (cardWidth() + 10); }
    private int cardY(int index) { return viewportTop() + (index / 2) * ROW_H - (int) scroll; }
    private int categoryY(int index) { return top() + 104 + index * 42; }

    private int hudButtonX() { return contentX(); }
    private int settingsButtonX() { return contentX() + 110; }
    private int resetButtonX() { return contentX() + contentWidth() - 164; }
    private int closeButtonX() { return contentX() + contentWidth() - 82; }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    private List<Module> visibleModules() {
        return Arrays.stream(Module.values())
                .filter(m -> category == Module.Category.ALL || m.category == category)
                .toList();
    }

    private double maxScroll() {
        int rows = (visibleModules().size() + 1) / 2;
        return Math.max(0, rows * ROW_H - viewportHeight());
    }

    private void clampScroll() {
        scroll = Math.max(0, Math.min(maxScroll(), scroll));
    }

    private void setCategory(Module.Category next) {
        category = next;
        scroll = 0;
    }

    @Override
    protected void init() {
        clampScroll();
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (inside(mouseX, mouseY, contentX(), viewportTop(), contentWidth(), viewportHeight())) {
            scroll -= verticalAmount * ROW_H;
            clampScroll();
            return true;
        }
        if (inside(mouseX, mouseY, left() + 8, top() + 88, SIDEBAR_W, panelHeight() - 150)) {
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (!event.isLeftMouse()) return super.mouseClicked(event, doubleClick);
        double mx = event.x(), my = event.y();
        int x = left(), y = top(), w = panelWidth(), h = panelHeight();

        if (inside(mx, my, x + w - 42, y + 13, 28, 28)) {
            onClose();
            return true;
        }

        for (int i = 0; i < Module.Category.values().length; i++) {
            if (inside(mx, my, x + 12, categoryY(i), SIDEBAR_W - 12, 36)) {
                setCategory(Module.Category.values()[i]);
                return true;
            }
        }

        int fy = footerY();
        if (inside(mx, my, hudButtonX(), fy, 102, 27)) {
            minecraft.gui.setScreen(new HudEditorScreen(config, this));
            return true;
        }
        if (inside(mx, my, settingsButtonX(), fy, 102, 27)) {
            minecraft.gui.setScreen(new ClientSettingsScreen(config, this));
            return true;
        }
        if (inside(mx, my, resetButtonX(), fy, 72, 27)) {
            config.reset();
            scroll = 0;
            return true;
        }
        if (inside(mx, my, closeButtonX(), fy, 82, 27)) {
            onClose();
            return true;
        }

        if (inside(mx, my, contentX(), viewportTop(), contentWidth(), viewportHeight())) {
            List<Module> list = visibleModules();
            for (int i = list.size() - 1; i >= 0; i--) {
                Module module = list.get(i);
                int cx = cardX(i), cy = cardY(i), cw = cardWidth();
                if (cy < viewportTop() || cy + CARD_H > viewportBottom()) continue;

                // Settings button has its own hitbox and must be checked before the card toggle.
                if (inside(mx, my, cx + cw - 34, cy + 14, 26, 30)) {
                    minecraft.gui.setScreen(new ModuleSettingsScreen(config, module, this));
                    return true;
                }
                if (inside(mx, my, cx + cw - 76, cy + 12, 40, 34)) {
                    config.toggle(module);
                    return true;
                }
                if (inside(mx, my, cx, cy, cw, CARD_H)) {
                    config.toggle(module);
                    return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g) {
        int x = left(), y = top(), w = panelWidth(), h = panelHeight();
        int accent = config.accent();
        g.fill(0, 0, width, height, 0x78070A12);
        Draw.rounded(g, x - 3, y - 2, w + 6, h + 4, 0x443B75A5);
        Draw.rounded(g, x, y, w, h, 0xF010131C);
        Draw.rounded(g, x + 1, y + 1, w - 2, h - 2, 0xF0191F2B);
        Draw.rounded(g, x + 1, y + 1, SIDEBAR_W + 10, h - 2, 0xD91B202C);
        g.fill(x + SIDEBAR_W + 10, y + 12, x + SIDEBAR_W + 11, y + h - 12, 0x335D687A);

        Draw.rounded(g, x + 18, y + 18, 38, 38, 0xFF293449);
        g.text(font, "K", x + 31, y + 30, accent, true);
        g.text(font, "KARTELCLIENT", x + 66, y + 20, Draw.WHITE, true);
        g.text(font, "PVP CLIENT  •  26.4.1", x + 66, y + 34, Draw.GREY, false);
        int enabled = (int) Arrays.stream(Module.values()).filter(config::isEnabled).count();
        String status = enabled + " / " + Module.values().length + " WŁĄCZONE";
        g.text(font, status, x + w - font.width(status) - 48, y + 29, Draw.GREY, false);
        Draw.rounded(g, x + w - 42, y + 13, 28, 28, 0xFF303847);
        g.text(font, "×", x + w - 33, y + 20, Draw.WHITE, false);

        g.text(font, "KATEGORIE", x + 20, y + 78, 0xFF8994A7, false);
        for (int i = 0; i < Module.Category.values().length; i++) {
            Module.Category item = Module.Category.values()[i];
            int cy = categoryY(i);
            boolean selected = category == item;
            long count = Arrays.stream(Module.values())
                    .filter(m -> item == Module.Category.ALL || m.category == item).count();
            Draw.rounded(g, x + 12, cy, SIDEBAR_W - 12, 36,
                    selected ? 0xFF303B50 : 0x00101010);
            if (selected) Draw.rounded(g, x + 12, cy + 7, 3, 22, accent);
            g.text(font, item.title, x + 24, cy + 8,
                    selected ? Draw.WHITE : 0xFFBAC2D0, false);
            String n = String.valueOf(count);
            g.text(font, n, x + SIDEBAR_W - font.width(n) - 8, cy + 8,
                    selected ? accent : 0xFF778194, false);
        }

        int cx = contentX();
        g.text(font, category == Module.Category.ALL ? "WSZYSTKIE MODUŁY" : category.title.toUpperCase(),
                cx, y + 79, Draw.WHITE, true);
        g.text(font, "Kliknij kartę, aby przełączyć moduł • kółko myszy przewija listę",
                cx, y + 92, Draw.GREY, false);

        List<Module> list = visibleModules();
        if (list.isEmpty()) {
            Draw.rounded(g, cx, viewportTop(), contentWidth(), 120, 0xFF232B3A);
            g.centeredText(font, "MODUŁY W PRZYGOTOWANIU",
                    cx + contentWidth() / 2, viewportTop() + 40, Draw.WHITE);
        }

        for (int i = 0; i < list.size(); i++) {
            Module module = list.get(i);
            int cardX = cardX(i), cardY = cardY(i), cardW = cardWidth();
            if (cardY < viewportTop() || cardY + CARD_H > viewportBottom()) continue;
            boolean active = config.isEnabled(module);
            Draw.rounded(g, cardX, cardY, cardW, CARD_H,
                    active ? 0xFF293447 : 0xFF222936);
            if (active) Draw.rounded(g, cardX, cardY + 8, 3, 42, accent);
            Draw.rounded(g, cardX + 10, cardY + 12, 34, 34,
                    active ? 0xFF3A4962 : 0xFF303746);
            String glyph = module.title.substring(0, 1).toUpperCase();
            g.centeredText(font, glyph, cardX + 27, cardY + 25,
                    active ? accent : 0xFFB3BDCC);

            String title = module.title;
            while (font.width(title) > cardW - 142 && title.length() > 4)
                title = title.substring(0, title.length() - 1);
            if (!title.equals(module.title)) title += "…";
            g.text(font, title, cardX + 52, cardY + 15, Draw.WHITE, false);
            g.text(font, active ? "WŁĄCZONY" : "WYŁĄCZONY", cardX + 52, cardY + 32,
                    active ? accent : Draw.GREY, false);

            Draw.toggle(g, cardX + cardW - 72, cardY + 20, active, accent);
            Draw.rounded(g, cardX + cardW - 32, cardY + 17, 24, 24, 0xFF394354);
            g.text(font, "⚙", cardX + cardW - 27, cardY + 23, 0xFFE0E6F0, false);
        }

        // Scrollbar with a draggable-looking thumb; wheel scrolling is handled above.
        int totalRows = (list.size() + 1) / 2;
        int totalHeight = totalRows * ROW_H;
        if (totalHeight > viewportHeight()) {
            int trackX = cx + contentWidth() - 4;
            int trackY = viewportTop();
            int trackH = viewportHeight();
            g.fill(trackX, trackY, trackX + 2, trackY + trackH, 0x555D687A);
            int thumbH = Math.max(24, trackH * trackH / totalHeight);
            int thumbY = trackY + (int) ((trackH - thumbH) * (scroll / maxScroll()));
            Draw.rounded(g, trackX - 1, thumbY, 4, thumbH, accent);
        }

        int fy = footerY();
        Draw.button(g, hudButtonX(), fy, 102, 27, "Edytuj HUD", false, accent, font);
        Draw.button(g, settingsButtonX(), fy, 102, 27, "Ustawienia", false, accent, font);
        Draw.button(g, resetButtonX(), fy, 72, 27, "Reset", false, accent, font);
        Draw.button(g, closeButtonX(), fy, 82, 27, "Zamknij", false, accent, font);
        super.extractRenderState(g);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
