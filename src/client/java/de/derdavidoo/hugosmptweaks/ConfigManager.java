package de.derdavidoo.hugosmptweaks;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class ConfigManager {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    public static ModConfig CONFIG = new ModConfig();

    private static Path getPath() {
        return null;
    }

    public static void load(Path configFile) {
        if (!Files.exists(configFile)){
            save(configFile);
            return;
        }

        try {
            String configJson = Files.readString(configFile);
            ModConfig loaded = GSON.fromJson(configJson, ModConfig.class);
            if (loaded != null) CONFIG = loaded;
        } catch (IOException e) {
            e.printStackTrace();
        }

    }

    public static void  save(Path configFile) {
        try {
            Files.createDirectories(configFile.getParent());
            Files.writeString(configFile, GSON.toJson(CONFIG));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
