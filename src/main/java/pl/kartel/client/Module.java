package pl.kartel.client;

public enum Module {
    FPS("FPS", true),
    TPS("TPS", true),
    PING("Ping", true);

    public enum Category {
        ALL("Wszystkie"), HUD("HUD");
        public final String title;
        Category(String title) { this.title = title; }
    }

    public final String title;
    public final Category category = Category.HUD;
    public final boolean enabledByDefault;

    Module(String title, boolean enabledByDefault) {
        this.title = title;
        this.enabledByDefault = enabledByDefault;
    }

    public boolean onHud() { return true; }
}
