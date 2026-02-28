package de.derdavidoo.hugosmptweaks;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

public class Keybinds {

    public static KeyMapping OPEN_CONFIG;
    public static KeyMapping DEBUG;
    public static KeyMapping ACCEPT_TPA;
    public static KeyMapping ACCEPT_TPAHERE;

    public static String lastTpaPlayer;
    public static long lastTpaExpiresAtMs;
    public static final long TPA_TTL_MS = 30_000;

    public static void expireIfNeeded() {
        if (lastTpaPlayer != null && System.currentTimeMillis() >= lastTpaExpiresAtMs) {
            lastTpaPlayer = null;
            lastTpaExpiresAtMs = 0;
        }
    }

    public static void register() {
        OPEN_CONFIG = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.hugosmptweaks.open_config",
                InputConstants.Type.KEYSYM,
                InputConstants.UNKNOWN.getValue(),
                "category.hugosmptweaks"
        ));

        DEBUG = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.hugosmptweaks.debug",
                InputConstants.Type.KEYSYM,
                InputConstants.UNKNOWN.getValue(),
                "category.hugosmptweaks"
        ));

        ACCEPT_TPA = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.hugosmptweaks.accept_tpa",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_RETURN,
                "category.hugosmptweaks"
        ));

        ACCEPT_TPAHERE = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.hugosmptweaks.accept_tpahere",
                InputConstants.Type.KEYSYM,
                InputConstants.KEY_RETURN,
                "category.hugosmptweaks"
        ));


        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_CONFIG.consumeClick()) {
                Minecraft mc = Minecraft.getInstance();
                mc.setScreen(ConfigScreen.create(mc.screen));
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (DEBUG.consumeClick()) {}
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            expireIfNeeded();
            while (ACCEPT_TPA.consumeClick()) {
                if (Minecraft.getInstance().player != null && lastTpaPlayer != null) {
                    Minecraft.getInstance().player.connection.sendCommand("tpaccept " + lastTpaPlayer);
                    lastTpaPlayer = null;
                }
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            expireIfNeeded();
            while (ACCEPT_TPAHERE.consumeClick()) {
                if (Minecraft.getInstance().player != null && lastTpaPlayer != null) {
                    Minecraft.getInstance().player.connection.sendCommand("tpaccept " + lastTpaPlayer);
                    lastTpaPlayer = null;
                }
            }
        });


    }
}