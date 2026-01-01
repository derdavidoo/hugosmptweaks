package de.derdavidoo.hugosmptweaks;

import java.util.function.Supplier;

public class PricePerItemRule {

    public String triggerText;
    public String label;
    public Supplier<Integer> moneyColor;
    public int labelColor;
    public Supplier<Boolean> enabled;

    public PricePerItemRule(String triggerText, String label, Supplier<Integer> textColor, int labelColor, Supplier<Boolean> enabled){
        this.triggerText = triggerText;
        this.label = label;
        this.moneyColor = textColor;
        this.labelColor = labelColor;
        this.enabled = enabled;
    }

    public boolean isEnabled(){
        return enabled.get();
    }

    public int getMoneyColor(){
        return moneyColor.get();
    }
}
