package de.derdavidoo.hugosmptweaks;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;

public class HugoSMPTweaksClient implements ClientModInitializer {

	public static final Path CONFIG_FILE = FabricLoader.getInstance().getConfigDir().resolve("hugosmptweaks.json");

	@Override
	public void onInitializeClient() {
		Keybinds.register();
		ConfigManager.load(CONFIG_FILE);

		ClientSendMessageEvents.MODIFY_COMMAND.register((command) -> {
			if (!command.startsWith("pay ")) return command;

			return convertPayAmount(command);
		});
    }

	private String convertPayAmount(String cmd) {
		String[] parts = cmd.split(" ");
		if (parts.length < 3) return cmd;

		String amount = parts[2].toLowerCase();

		try {
			if (amount.endsWith("k")) {
				double v = Double.parseDouble(amount.substring(0, amount.length() - 1));
				parts[2] = String.valueOf((long) (v * 1000));
			} else if (amount.endsWith("m")) {
				double v = Double.parseDouble(amount.substring(0, amount.length() - 1));
				parts[2] = String.valueOf((long) (v * 1_000_000));
			}
		} catch (NumberFormatException ignored) {
			return cmd;
		}

		return String.join(" ", parts);
	}
}