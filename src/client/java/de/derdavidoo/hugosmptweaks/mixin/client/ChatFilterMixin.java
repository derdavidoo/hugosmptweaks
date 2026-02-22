package de.derdavidoo.hugosmptweaks.mixin.client;

import de.derdavidoo.hugosmptweaks.ChatFilterRule;
import de.derdavidoo.hugosmptweaks.ConfigManager;
import de.derdavidoo.hugosmptweaks.ModConfig;
import de.derdavidoo.hugosmptweaks.ServerCheck;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.*;
import java.util.regex.Pattern;

@Mixin(ClientPacketListener.class)
public class ChatFilterMixin {

    public ChatFilterRule[] RULES = new ChatFilterRule[]{
            new ChatFilterRule(Pattern.compile("^\\[HugoSMP\\].*", Pattern.CASE_INSENSITIVE),() -> ConfigManager.CONFIG.systemChatEnabled),
            new ChatFilterRule(Pattern.compile("^\\[Nachricht\\].*", Pattern.CASE_INSENSITIVE),() -> ConfigManager.CONFIG.msgChatEnabled),
            new ChatFilterRule(Pattern.compile("^\\[Freunde\\].*", Pattern.CASE_INSENSITIVE),() -> ConfigManager.CONFIG.friendChatEnabled),
            new ChatFilterRule(Pattern.compile("^\\[Clan\\].*", Pattern.CASE_INSENSITIVE),() -> ConfigManager.CONFIG.clanChatEnabled),
            new ChatFilterRule(Pattern.compile("^\\s*\\[\\d{2}\\.\\d{2}\\.\\d{2}\\]\\s*\\(\\d{2}:\\d{2}\\).*"),() -> true),
            new ChatFilterRule(Pattern.compile("^- .*"),() -> true),

            // TODO: Man sieht seine eigenen msgs nich wenn pub chat aus
            // TODO: [Info] Tag
            // TODO: fixen: wenn man den server wechselt (z.b.) /rtp sieht man msgs klappt filter kurz net
    };

    @Inject(method = "handleSystemChat", at = @At("HEAD"), cancellable = true)
    private void onSystemChat(ClientboundSystemChatPacket packet, CallbackInfo ci) {
        if (!ServerCheck.isHugoSMP()) return;

        Component message = packet.content();
        String text = message.getString();

        if (shouldCancel(text)) {
            ci.cancel();
        }
    }

    @Inject(method = "handlePlayerChat", at = @At("HEAD"), cancellable = true)
    private void onPlayerChat(ClientboundPlayerChatPacket packet, CallbackInfo ci) {
        if (!ServerCheck.isHugoSMP()) return;

        String text = packet.unsignedContent() != null ? packet.unsignedContent().getString() : packet.body().content();

        if (shouldCancel(text)) {
            ci.cancel();
        }
    }

    @Inject(method = "handleDisguisedChat", at = @At("HEAD"), cancellable = true)
    private void onDisguisedChat(ClientboundDisguisedChatPacket packet, CallbackInfo ci) {
        if (!ServerCheck.isHugoSMP()) return;

        String text = packet.message().getString();

        if (shouldCancel(text)) ci.cancel();
    }

    private boolean shouldCancel(String messageText) {
        if (isPublicChat(RULES, messageText)) {
            return !ConfigManager.CONFIG.publicChatEnabled;
        }
        for (ChatFilterRule currentRule : RULES) {
            if (!currentRule.isEnabled() && currentRule.pattern.matcher(messageText).matches()) return true;
        }
        return false;
    }

    public boolean isPublicChat(ChatFilterRule[] rules, String messageText){
        for(ChatFilterRule currentRule : rules){
            if (currentRule.pattern.matcher(messageText).matches()) return false;
        }
        return true;
    }
}
