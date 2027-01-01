package pl.kartel.client;

public enum Module {
    FPS("FPS", true),
    COORDINATES("Coordinates", true),
    DIRECTION("Direction", true),
    CLOCK("Clock", true),
    TOGGLE_SPRINT("Toggle Sprint", false);

    public final String title;
    public final boolean enabledByDefault;

    Module(String title, boolean enabledByDefault) {
        this.title = title;
        this.enabledByDefault = enabledByDefault;
    }
}
