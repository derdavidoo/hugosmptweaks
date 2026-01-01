package de.derdavidoo.hugosmptweaks.mixin.client;

import de.derdavidoo.hugosmptweaks.ChatFilterRule;
import de.derdavidoo.hugosmptweaks.ModConfig;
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
            new ChatFilterRule("[HugoSMP]",() -> ModConfig.systemChatEnabled),
            new ChatFilterRule("[Nachricht]",() -> ModConfig.msgChatEnabled),
            new ChatFilterRule("[Freunde]",() -> ModConfig.friendChatEnabled),
            new ChatFilterRule("[Clan]",() -> ModConfig.clanChatEnabled),
    };

    public boolean isPublicChat(ChatFilterRule[] rules, String messageText){
        for(ChatFilterRule currentRule : rules){
            if (messageText.contains(currentRule.triggerText)) return false;
        }
        return true;
    }

    @Inject(method = "addMessage(Lnet/minecraft/network/chat/Component;)V", at = @At("HEAD"), cancellable = true)
    private void filterChat(Component message, CallbackInfo ci){

        String messageText = message.getString();
        System.out.println(messageText);

        if (isPublicChat(RULES,messageText)){
            if (ModConfig.publicChatEnabled) return;
            else ci.cancel();
        }

        for (ChatFilterRule currentRule : RULES){
            if (!currentRule.isEnabled() && messageText.contains(currentRule.triggerText)) ci.cancel();
        }
    }
}
