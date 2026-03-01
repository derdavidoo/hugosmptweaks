package de.derdavidoo.hugosmptweaks.chatfilter;

import de.derdavidoo.hugosmptweaks.config.ConfigManager;
import net.minecraft.client.Minecraft;

import java.util.regex.Pattern;

public class ChatFilterService {

    private final ChatFilterRule[] rules;
    private String cachedPlayerName;
    private Pattern cachedOwnMsgPattern;

    public ChatFilterService(ChatFilterRule[] rules) {
        this.rules = rules;
    }

    public boolean shouldCancel(String messageText) {
        Pattern ownMessage = getOwnMsgPattern();
        if (ownMessage != null && ownMessage.matcher(messageText).find()) {
            return false;
        }

        if (isPublicChat(messageText)) {
            return !ConfigManager.CONFIG.publicChatEnabled;
        }

        for (ChatFilterRule currentRule : rules) {
            if (!currentRule.isEnabled() && currentRule.pattern.matcher(messageText).find()) return true;
        }
        return false;
    }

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

    private boolean isPublicChat(String messageText) {
        for (ChatFilterRule currentRule : rules) {
            if (currentRule.pattern.matcher(messageText).find()) return false;
        }

        Pattern own = getOwnMsgPattern();
        if (own != null && own.matcher(messageText).find()) return false;

        return true;
    }
}
