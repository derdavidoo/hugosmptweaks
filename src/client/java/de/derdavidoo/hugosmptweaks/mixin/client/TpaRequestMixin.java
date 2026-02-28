package de.derdavidoo.hugosmptweaks.mixin.client;

import de.derdavidoo.hugosmptweaks.Keybinds;
import de.derdavidoo.hugosmptweaks.TpaRequestToast;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static de.derdavidoo.hugosmptweaks.Keybinds.*;

@Mixin(ClientPacketListener.class)
public class TpaRequestMixin {

    // Hyphen tolerant + sauberer MC-Name + komplette Zeile matchen
    private static final Pattern TPA_PATTERN = Pattern.compile(
            "^\\[HugoSMP]\\s+([A-Za-z0-9_]{3,16})\\s+hat dir eine Teleportations.?Anfrage gesendet!"
    );

    private static final Pattern TPAHERE_PATTERN = Pattern.compile(
            "^\\[HugoSMP]\\s+([A-Za-z0-9_]{3,16})\\s+hat gefragt, ob du dich zu ihm teleportieren möchtest!"
    );

    private static String lastMessage;
    private static long lastMessageTime;

    private static boolean isDuplicate(String message) {
        long now = System.currentTimeMillis();
        if (message.equals(lastMessage) && (now - lastMessageTime) < 750) {
            return true;
        }
        lastMessage = message;
        lastMessageTime = now;
        return false;
    }

    @Inject(method = "handleSystemChat", at = @At("HEAD"))
    private void onSystemChat(ClientboundSystemChatPacket packet, CallbackInfo ci) {
        String message = packet.content().getString();

        if (isDuplicate(message)) return;

        Matcher matcher = TPA_PATTERN.matcher(message);
        if (matcher.find()) {
            lastTpaPlayer = matcher.group(1);
            lastTpaExpiresAtMs = System.currentTimeMillis() + TPA_TTL_MS;

            String keyName = Keybinds.ACCEPT_TPA.getTranslatedKeyMessage().getString();

            TpaRequestToast.show(
                    Component.literal("TPA von " + lastTpaPlayer),
                    Component.literal("Drücke [" + keyName + "] zum Annehmen"),
                    new ItemStack(Items.ENDER_PEARL),
                    5000
            );
            return; // verhindert doppeltes Toasting, falls Texte mal ähnlich sind
        }

        matcher = TPAHERE_PATTERN.matcher(message);
        if (matcher.find()) {
            lastTpaPlayer = matcher.group(1);
            lastTpaExpiresAtMs = System.currentTimeMillis() + TPA_TTL_MS;

            String keyName = Keybinds.ACCEPT_TPAHERE.getTranslatedKeyMessage().getString();

            TpaRequestToast.show(
                    Component.literal("TPAHERE von " + lastTpaPlayer),
                    Component.literal("Drücke [" + keyName + "] zum Annehmen"),
                    new ItemStack(Items.TARGET),
                    5000
            );
        }
    }
}