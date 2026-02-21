package de.derdavidoo.hugosmptweaks.mixin.client;

import de.derdavidoo.hugosmptweaks.ChatFilterRule;
import de.derdavidoo.hugosmptweaks.ConfigManager;
import de.derdavidoo.hugosmptweaks.ModConfig;
import de.derdavidoo.hugosmptweaks.ServerCheck;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.*;

@Mixin(ChatComponent.class)
public class ChatFilterMixin {

    public ChatFilterRule[] RULES = new ChatFilterRule[]{
            new ChatFilterRule("[HugoSMP]",() -> ConfigManager.CONFIG.systemChatEnabled),
            new ChatFilterRule("[Nachricht]",() -> ConfigManager.CONFIG.msgChatEnabled),
            new ChatFilterRule("[Freunde]",() -> ConfigManager.CONFIG.friendChatEnabled),
            new ChatFilterRule("[Clan]",() -> ConfigManager.CONFIG.clanChatEnabled),
            new ChatFilterRule("[Debug]", () -> true)

            // TODO: filter adden wenn ein spieler Items verkauft / kauft. -> Zählen noch zu public chat
            // TODO: Man sieht gelistete homes bei /homes nicht wenn public chat aus
            // TODO: Man sieht seine eigenen msgs nich wenn pub chat aus
            // TODO: [Info] Tag
    };

    public boolean isPublicChat(ChatFilterRule[] rules, String messageText){
        for(ChatFilterRule currentRule : rules){
            if (messageText.startsWith(currentRule.triggerText)) return false;
        }
        return true;
    }

    @Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;)V", at = @At("HEAD"), cancellable = true)
    private void filterChat(Component message, CallbackInfo ci){
        if (!ServerCheck.isHugoSMP()) return;

        String messageText = message.getString();
        System.out.println(messageText);

        if (isPublicChat(RULES,messageText)){
            if (ConfigManager.CONFIG.publicChatEnabled) return;
            else ci.cancel();
        }

        for (ChatFilterRule currentRule : RULES){
            if (!currentRule.isEnabled() && messageText.startsWith(currentRule.triggerText)) ci.cancel();
        }

    }
}
