package de.derdavidoo.hugosmptweaks.chatfilter;

import java.util.function.Supplier;
import java.util.regex.Pattern;

public class ChatFilterRule {
    public Pattern pattern;
    public Supplier<Boolean> enabled;

    public ChatFilterRule(Pattern pattern, Supplier<Boolean> enabled) {
        this.pattern = pattern;
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled.get();
    }
}
