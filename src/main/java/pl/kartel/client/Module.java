package pl.kartel.client;

public enum Module {
    FPS("FPS", Category.HUD, true),
    COORDINATES("Coordinates", Category.HUD, true),
    DIRECTION("Direction", Category.HUD, true),
    CLOCK("Clock", Category.HUD, true),
    PING("Ping", Category.PVP, false),
    CPS("CPS", Category.PVP, false),
    TOTEMS("Totem Counter", Category.PVP, false),
    ARROWS("Arrow Counter", Category.PVP, false),
    TOGGLE_SPRINT("Toggle Sprint", Category.MOVEMENT, false),
    TOGGLE_SNEAK("Toggle Sneak", Category.MOVEMENT, false),
    SPEED("Speedometer", Category.MOVEMENT, false),
    JUMPS("Jump Counter", Category.MOVEMENT, false),
    AUTO_RESPAWN("Auto Respawn", Category.PLAYER, false),
    BIOME("Biome", Category.INFO, false),
    SESSION("Session Time", Category.INFO, false),
    ARMOR_STATUS("Armor Status", Category.PVP, false),
    MEMORY("RAM Usage", Category.INFO, false),
    HEALTH("Health", Category.HUD, false),
    HUNGER("Hunger", Category.HUD, false),
    EXPERIENCE("Experience", Category.INFO, false),
    DAY_COUNTER("World Days", Category.INFO, false),
    KEYSTROKES("Keystrokes", Category.HUD, false),
    SATURATION("Food Saturation", Category.HUD, false),
    ENDER_PEARLS("Ender Pearls", Category.PVP, false),
    GOLDEN_APPLES("Golden Apples", Category.PVP, false),
    EFFECTS("Potion Effects", Category.HUD, false),
    PEARL_COOLDOWN("Pearl Cooldown", Category.PVP, false),
    BLOCK_POSITION("Block Position", Category.HUD, false),
    WORLD_TICKS("World Ticks", Category.INFO, false),
    OFFHAND_ITEM("Offhand Item", Category.PVP, false),
    SHIELD_STATUS("Shield Status", Category.PVP, false);

    public enum Category {
        ALL("Wszystkie"), HUD("HUD"), PVP("PvP"), VISUAL("Wygląd"), MOVEMENT("Ruch"), PLAYER("Gracz"), INFO("Info"), TOOLS("Narzędzia");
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
        return this != TOGGLE_SPRINT && this != TOGGLE_SNEAK && this != AUTO_RESPAWN;
    }
}
