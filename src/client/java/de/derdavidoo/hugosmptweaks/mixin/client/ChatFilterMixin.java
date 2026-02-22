package de.derdavidoo.hugosmptweaks.mixin.client;

import de.derdavidoo.hugosmptweaks.ChatFilterRule;
import de.derdavidoo.hugosmptweaks.ConfigManager;
import de.derdavidoo.hugosmptweaks.ServerCheck;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.regex.Pattern;

@Mixin(ClientPacketListener.class)
public class ChatFilterMixin {

    // Regeln, die NICHT vom Player abhängen -> safe beim Class-Init
    @Unique
    private final ChatFilterRule[] RULES = new ChatFilterRule[]{
            new ChatFilterRule(Pattern.compile("^\\[HugoSMP\\].*", Pattern.CASE_INSENSITIVE), () -> ConfigManager.CONFIG.systemChatEnabled),
            new ChatFilterRule(Pattern.compile("^\\[Nachricht\\].*", Pattern.CASE_INSENSITIVE), () -> ConfigManager.CONFIG.msgChatEnabled),
            new ChatFilterRule(Pattern.compile("^\\[Freunde\\].*", Pattern.CASE_INSENSITIVE), () -> ConfigManager.CONFIG.friendChatEnabled),
            new ChatFilterRule(Pattern.compile("^\\[Clan\\].*", Pattern.CASE_INSENSITIVE), () -> ConfigManager.CONFIG.clanChatEnabled),
            new ChatFilterRule(Pattern.compile("^\\s*\\[\\d{2}\\.\\d{2}\\.\\d{2}\\]\\s*\\(\\d{2}:\\d{2}\\).*"), () -> true), // /money log
            new ChatFilterRule(Pattern.compile("^- .*"), () -> true), // homes
    };

    @Unique private String cachedPlayerName = null;
    @Unique private Pattern cachedOwnMsgPattern = null;

    @Unique
    private Pattern getOwnMsgPattern() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return null;

        String name = Minecraft.getInstance().getUser().getName();
        if (cachedOwnMsgPattern == null || cachedPlayerName == null || !cachedPlayerName.equals(name)) {
            cachedPlayerName = name;
            cachedOwnMsgPattern = Pattern.compile(
                    "^(\\[[^\\]]+\\])?\\s*" + Pattern.quote(name) + ".*"
            );
        }
        return cachedOwnMsgPattern;
    }

    @Inject(method = "handleSystemChat", at = @At("HEAD"), cancellable = true)
    private void onSystemChat(ClientboundSystemChatPacket packet, CallbackInfo ci) {
        if (!ServerCheck.isHugoSMP()) return;

        Component message = packet.content();
        String text = message.getString();

        if (shouldCancel(text)) ci.cancel();
    }

    @Inject(method = "handlePlayerChat", at = @At("HEAD"), cancellable = true)
    private void onPlayerChat(ClientboundPlayerChatPacket packet, CallbackInfo ci) {
        if (!ServerCheck.isHugoSMP()) return;

        String text = packet.unsignedContent() != null
                ? packet.unsignedContent().getString()
                : packet.body().content();

        if (shouldCancel(text)) ci.cancel();
    }

    @Inject(method = "handleDisguisedChat", at = @At("HEAD"), cancellable = true)
    private void onDisguisedChat(ClientboundDisguisedChatPacket packet, CallbackInfo ci) {
        if (!ServerCheck.isHugoSMP()) return;

        String text = packet.message().getString();
        if (shouldCancel(text)) ci.cancel();
    }

    @Unique
    private boolean shouldCancel(String messageText) {
        Pattern ownMessage = getOwnMsgPattern();
        if (ownMessage != null && ownMessage.matcher(messageText).matches()) {
            return false;
        }

        // 2) Public chat rule
        if (isPublicChat(RULES, messageText)) {
            return !ConfigManager.CONFIG.publicChatEnabled;
        }

        // 3) Regeln durchgehen
        for (ChatFilterRule currentRule : RULES) {
            if (!currentRule.isEnabled() && currentRule.pattern.matcher(messageText).matches()) return true;
        }
        return false;
    }

    @Unique
    private boolean isPublicChat(ChatFilterRule[] rules, String messageText) {
        // Wenn irgendeine Regel matcht -> nicht public
        for (ChatFilterRule currentRule : rules) {
            if (currentRule.pattern.matcher(messageText).matches()) return false;
        }

        // Auch "eigene Nachricht" zählt als nicht public (damit public-chat-toggle sie nicht killt)
        Pattern own = getOwnMsgPattern();
        if (own != null && own.matcher(messageText).matches()) return false;

        return true;
    }
}