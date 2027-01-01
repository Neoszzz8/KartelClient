package pl.kartel.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("kartelclient.json");

    private Map<String, Boolean> modules = new HashMap<>();
    private Map<String, Boolean> labels = new HashMap<>();
    private Map<String, int[]> hudPositions = new HashMap<>();
    private String theme = "RED";
    private int opacity = 82;
    private float hudScale = 1.0f;

    public enum Theme {
        RED(0xFFE0142C), PURPLE(0xFF9B5DE5), BLUE(0xFF2787E8),
        GREEN(0xFF20B486), GOLD(0xFFE0A12C);

        public final int color;
        Theme(int color) { this.color = color; }
    }

    public static Config load() {
        if (Files.exists(FILE)) {
            try {
                Config config = GSON.fromJson(Files.readString(FILE), Config.class);
                if (config != null) {
                    if (config.modules == null) config.modules = new HashMap<>();
                    if (config.labels == null) config.labels = new HashMap<>();
                    if (config.hudPositions == null) config.hudPositions = new HashMap<>();
                    if (config.theme == null) config.theme = "RED";
                    config.opacity = Math.clamp(config.opacity, 40, 100);
                    config.hudScale = Math.clamp(config.hudScale, 0.5f, 2.0f);
                    return config;
                }
            } catch (IOException | JsonParseException e) {
                KartelClient.LOGGER.warn("Nie udalo sie wczytac konfiguracji", e);
            }
        }
        return new Config();
    }

    public boolean isEnabled(Module module) {
        return modules.getOrDefault(module.name(), module.enabledByDefault);
    }

    public void toggle(Module module) {
        modules.put(module.name(), !isEnabled(module));
        save();
    }

    public boolean showLabel(Module module) {
        return labels.getOrDefault(module.name(), true);
    }

    public void toggleLabel(Module module) {
        labels.put(module.name(), !showLabel(module));
        save();
    }

    public Theme theme() {
        try { return Theme.valueOf(theme); }
        catch (IllegalArgumentException | NullPointerException ignored) { return Theme.RED; }
    }

    public void nextTheme() {
        Theme[] themes = Theme.values();
        theme = themes[(themeIndex() + 1) % themes.length].name();
        save();
    }

    private int themeIndex() {
        Theme[] themes = Theme.values();
        for (int i = 0; i < themes.length; i++) if (themes[i].name().equals(theme)) return i;
        return 0;
    }

    public int accent() { return theme().color; }
    public int opacity() { return opacity; }
    public void changeOpacity(int amount) {
        opacity = Math.clamp(opacity + amount, 40, 100);
        save();
    }

    public float hudScale() { return hudScale; }
    public void changeHudScale(float amount) {
        hudScale = Math.clamp(hudScale + amount, 0.5f, 2.0f);
        save();
    }

    public int hudX(Module module) { return hudPositions.getOrDefault(module.name(), new int[]{8, 8 + module.ordinal() * 18})[0]; }
    public int hudY(Module module) { return hudPositions.getOrDefault(module.name(), new int[]{8, 8 + module.ordinal() * 18})[1]; }
    public void setHudPosition(Module module, int x, int y) {
        hudPositions.put(module.name(), new int[]{Math.max(0, x), Math.max(0, y)});
        save();
    }

    public void reset() {
        modules.clear();
        labels.clear();
        hudPositions.clear();
        theme = "RED";
        opacity = 82;
        hudScale = 1.0f;
        save();
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            KartelClient.LOGGER.warn("Nie udalo sie zapisac konfiguracji", e);
        }
    }
}
