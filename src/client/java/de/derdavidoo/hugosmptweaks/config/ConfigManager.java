package de.derdavidoo.hugosmptweaks.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigManager {

    private static final Logger LOGGER = LoggerFactory.getLogger("hugosmptweaks-config");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static ModConfig CONFIG = new ModConfig();

    private ConfigManager() {
    }

    public static void load(Path configFile) {
        if (!Files.exists(configFile)) {
            save(configFile);
            return;
        }

        try {
            String configJson = Files.readString(configFile);
            ModConfig loaded = GSON.fromJson(configJson, ModConfig.class);
            if (loaded != null) {
                CONFIG = loaded;
            }
        } catch (IOException e) {
            LOGGER.warn("Failed to read config file {}: {}", configFile, e.getMessage());
        } catch (Exception e) {
            LOGGER.error("Failed to parse config file {}: {}", configFile, e.getMessage());
        }
    }

    public static void save(Path configFile) {
        try {
            Files.createDirectories(configFile.getParent());
            Files.writeString(configFile, GSON.toJson(CONFIG));
        } catch (IOException e) {
            LOGGER.warn("Failed to write config file {}: {}", configFile, e.getMessage());
        }
    }
}
