package de.derdavidoo.hugosmptweaks.tpa;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class TpaKeybindHandler {

    private static final Pattern TPA_PATTERN = Pattern.compile(
            "^\\[HugoSMP]\\s+([A-Za-z0-9_]{3,16})\\s+hat dir eine Teleportations.?Anfrage gesendet!"
    );

    private static final Pattern TPAHERE_PATTERN = Pattern.compile(
            "^\\[HugoSMP]\\s+([A-Za-z0-9_]{3,16})\\s+hat gefragt, ob du dich zu ihm teleportieren möchtest!"
    );

    private static String lastMessage;
    private static long lastMessageTime;

    private TpaKeybindHandler() {
    }

    public static void handleAccept(String commandPrefix) {
        TpaState.expireIfNeeded();
        if (Minecraft.getInstance().player != null && TpaState.lastTpaPlayer != null) {
            Minecraft.getInstance().player.connection.sendCommand(commandPrefix + " " + TpaState.lastTpaPlayer);
            TpaState.lastTpaPlayer = null;
        }
    }

    public static void processSystemMessage(String message, String acceptTpaKeyName, String acceptTpahereKeyName) {
        if (isDuplicate(message)) return;

        Matcher matcher = TPA_PATTERN.matcher(message);
        if (matcher.find()) {
            TpaState.lastTpaPlayer = matcher.group(1);
            TpaState.lastTpaExpiresAtMs = System.currentTimeMillis() + TpaState.TPA_TTL_MS;
            TpaRequestToast.show(
                    Component.translatable("text.hugosmptweaks.tpa.title", TpaState.lastTpaPlayer),
                    Component.translatable("text.hugosmptweaks.tpa.subtitle", acceptTpaKeyName),
                    new ItemStack(Items.ENDER_PEARL),
                    5000
            );
            return;
        }

        matcher = TPAHERE_PATTERN.matcher(message);
        if (matcher.find()) {
            TpaState.lastTpaPlayer = matcher.group(1);
            TpaState.lastTpaExpiresAtMs = System.currentTimeMillis() + TpaState.TPA_TTL_MS;
            TpaRequestToast.show(
                    Component.translatable("text.hugosmptweaks.tpahere.title", TpaState.lastTpaPlayer),
                    Component.translatable("text.hugosmptweaks.tpa.subtitle", acceptTpahereKeyName),
                    new ItemStack(Items.TARGET),
                    5000
            );
        }
    }

    private static boolean isDuplicate(String message) {
        long now = System.currentTimeMillis();
        if (message.equals(lastMessage) && (now - lastMessageTime) < 750) {
            return true;
        }
        lastMessage = message;
        lastMessageTime = now;
        return false;
    }
}
