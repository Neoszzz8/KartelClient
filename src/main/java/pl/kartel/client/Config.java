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

    public static Config load() {
        if (Files.exists(FILE)) {
            try {
                Config config = GSON.fromJson(Files.readString(FILE), Config.class);
                if (config != null && config.modules != null) {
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

    public void reset() {
        modules.clear();
        save();
    }

    private void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            KartelClient.LOGGER.warn("Nie udalo sie zapisac konfiguracji", e);
        }
    }
}
