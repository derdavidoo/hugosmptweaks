package de.derdavidoo.hugosmptweaks;

public class ChatFilterRule {
    public String triggerText;
    public boolean enabled;

    public ChatFilterRule(String triggerText, boolean enabled){
        this.triggerText = triggerText;
        this.enabled = enabled;
    }
}
