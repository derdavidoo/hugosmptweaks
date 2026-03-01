package de.derdavidoo.hugosmptweaks.mixin.client;

import de.derdavidoo.hugosmptweaks.chatfilter.ChatFilterRule;
import de.derdavidoo.hugosmptweaks.chatfilter.ChatFilterService;
import de.derdavidoo.hugosmptweaks.config.ConfigManager;
import de.derdavidoo.hugosmptweaks.util.ServerCheck;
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

import java.util.regex.Pattern;

@Mixin(ClientPacketListener.class)
public class ChatFilterMixin {

    @Unique
    private final ChatFilterRule[] RULES = new ChatFilterRule[]{
            new ChatFilterRule(Pattern.compile("^\\[HugoSMP\\].*", Pattern.CASE_INSENSITIVE), () -> ConfigManager.CONFIG.systemChatEnabled),
            new ChatFilterRule(Pattern.compile("^\\[Nachricht\\].*", Pattern.CASE_INSENSITIVE), () -> ConfigManager.CONFIG.msgChatEnabled),
            new ChatFilterRule(Pattern.compile("^\\[Freunde\\].*", Pattern.CASE_INSENSITIVE), () -> ConfigManager.CONFIG.friendChatEnabled),
            new ChatFilterRule(Pattern.compile("^\\[Clan\\].*", Pattern.CASE_INSENSITIVE), () -> ConfigManager.CONFIG.clanChatEnabled),
            new ChatFilterRule(Pattern.compile("^\\s*\\[\\d{2}\\.\\d{2}\\.\\d{2}\\]\\s*\\(\\d{2}:\\d{2}\\).*"), () -> true),
            new ChatFilterRule(Pattern.compile("^- .*"), () -> true),
    };

    @Unique
    private final ChatFilterService chatFilterService = new ChatFilterService(RULES);

    @Inject(method = "handleSystemChat", at = @At("HEAD"), cancellable = true)
    private void onSystemChat(ClientboundSystemChatPacket packet, CallbackInfo ci) {
        if (!ServerCheck.isHugoSMP()) return;

        Component message = packet.content();
        String text = message.getString();

        if (chatFilterService.shouldCancel(text)) ci.cancel();
    }

    @Inject(method = "handlePlayerChat", at = @At("HEAD"), cancellable = true)
    private void onPlayerChat(ClientboundPlayerChatPacket packet, CallbackInfo ci) {
        if (!ServerCheck.isHugoSMP()) return;

        String text = packet.unsignedContent() != null
                ? packet.unsignedContent().getString()
                : packet.body().content();

        if (chatFilterService.shouldCancel(text)) ci.cancel();
    }

    @Inject(method = "handleDisguisedChat", at = @At("HEAD"), cancellable = true)
    private void onDisguisedChat(ClientboundDisguisedChatPacket packet, CallbackInfo ci) {
        if (!ServerCheck.isHugoSMP()) return;

        String text = packet.message().getString();
        if (chatFilterService.shouldCancel(text)) ci.cancel();
    }
}
