package pl.kartel.client;

public enum Module {
    FPS("FPS", Category.HUD, true),
    COORDINATES("Coordinates", Category.HUD, true),
    DIRECTION("Direction", Category.HUD, true),
    CLOCK("Clock", Category.HUD, true),
    PING("Ping", Category.HUD, false),
    CPS("CPS", Category.HUD, false),
    KEYSTROKES("Keystrokes", Category.HUD, false),
    ARMOR("Armor HUD", Category.HUD, false),
    POTIONS("Potion HUD", Category.HUD, false),
    BIOME("Biome", Category.HUD, false),
    TOTEMS("Totem Counter", Category.PVP, false),
    ARROWS("Arrow Counter", Category.PVP, false),
    TOGGLE_SPRINT("Toggle Sprint", Category.MOVEMENT, false),
    TOGGLE_SNEAK("Toggle Sneak", Category.MOVEMENT, false),
    SPEED("Speedometer", Category.MOVEMENT, false),
    JUMPS("Jump Counter", Category.MOVEMENT, false),
    AUTO_RESPAWN("Auto Respawn", Category.PLAYER, false);

    public enum Category {
        HUD("HUD"), PVP("PvP"), MOVEMENT("Ruch"), PLAYER("Gracz");

        public final String title;

        Category(String title) {
            this.title = title;
        }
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
