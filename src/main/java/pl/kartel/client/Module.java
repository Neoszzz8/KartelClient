package pl.kartel.client;

public enum Module {
    FPS("FPS", Category.HUD, true),
    COORDINATES("Koordynaty", Category.HUD, true),
    DIRECTION("Kierunek", Category.HUD, true),
    CLOCK("Zegar", Category.HUD, true),
    PING("Ping", Category.PVP, false),
    CPS("CPS", Category.PVP, false),
    TOTEMS("Licznik totemów", Category.PVP, false),
    ARROWS("Licznik strzał", Category.PVP, false),
    AUTO_RESPAWN("Auto respawn", Category.TOOLS, false),
    BIOME("Biom", Category.VISUAL, false),
    SESSION("Czas sesji", Category.TOOLS, false),
    ARMOR_STATUS("Stan zbroi", Category.PVP, false),
    MEMORY("Użycie RAM", Category.TOOLS, false),
    HEALTH("Zdrowie", Category.HUD, false),
    HUNGER("Głód", Category.HUD, false),
    KEYSTROKES("Klawisze", Category.HUD, false),
    SATURATION("Nasycenie", Category.HUD, false),
    ENDER_PEARLS("Ender perły", Category.PVP, false),
    GOLDEN_APPLES("Złote jabłka", Category.PVP, false),
    EFFECTS("Efekty mikstur", Category.HUD, false),
    PEARL_COOLDOWN("Cooldown perły", Category.PVP, false),
    OFFHAND_ITEM("Przedmiot w drugiej ręce", Category.PVP, false),
    SHIELD_STATUS("Stan tarczy", Category.PVP, false);

    public enum Category {
        ALL("Wszystkie"), ENABLED("Włączone"), PVP("Walka"), VISUAL("Wygląd"), HUD("HUD"), SOUND("Dźwięki"), TOOLS("Narzędzia");

        public final String title;
        Category(String title) { this.title = title; }
    }

    public final String title;
    public final Category category;
    public final boolean enabledByDefault;

    Module(String title, Category category, boolean enabledByDefault) {
        this.title = title;
        this.category = category;
        this.enabledByDefault = enabledByDefault;
    }

    public boolean onHud() {
        return this != AUTO_RESPAWN;
    }
}
