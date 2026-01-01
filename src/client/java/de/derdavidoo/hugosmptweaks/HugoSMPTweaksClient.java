package de.derdavidoo.hugosmptweaks;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;

public class HugoSMPTweaksClient implements ClientModInitializer {

	public static final Logger LOGGER = LoggerFactory.getLogger("hugosmp-tweaks");
	public static final Path CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("hugosmptweaks.json");

	@Override
	public void onInitializeClient() {
		ConfigManager.load(CONFIG_FILE);
    }
}