package de.derdavidoo.hugosmptweaks;

import com.mojang.blaze3d.platform.InputConstants;
import de.derdavidoo.hugosmptweaks.config.ConfigScreen;
import de.derdavidoo.hugosmptweaks.tpa.TpaKeybindHandler;
import de.derdavidoo.hugosmptweaks.tpa.TpaState;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

public class Keybinds {

    public static KeyMapping OPEN_CONFIG;
    public static KeyMapping ACCEPT_TPA;
    public static KeyMapping ACCEPT_TPAHERE;

    public static void register() {
        OPEN_CONFIG = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.hugosmptweaks.open_config",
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
                InputConstants.KEY_BACKSLASH,
                "category.hugosmptweaks"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (OPEN_CONFIG.consumeClick()) {
                Minecraft mc = Minecraft.getInstance();
                mc.setScreen(ConfigScreen.create(mc.screen));
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            TpaState.expireIfNeeded();
            while (ACCEPT_TPA.consumeClick()) {
                TpaKeybindHandler.handleAccept("tpaccept");
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            TpaState.expireIfNeeded();
            while (ACCEPT_TPAHERE.consumeClick()) {
                TpaKeybindHandler.handleAccept("tpaccept");
            }
        });
    }
}
