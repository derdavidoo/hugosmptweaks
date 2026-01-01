package de.derdavidoo.hugosmptweaks;

import java.util.function.Supplier;

public class ChatFilterRule {
    public String triggerText;
    public Supplier<Boolean> enabled;

    public ChatFilterRule(String triggerText, Supplier<Boolean> enabled){
        this.triggerText = triggerText;
        this.enabled = enabled;
    }

    public boolean isEnabled() {
        return enabled.get();
    }
}
