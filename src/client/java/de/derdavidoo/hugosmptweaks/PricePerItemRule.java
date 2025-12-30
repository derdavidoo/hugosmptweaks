package de.derdavidoo.hugosmptweaks;

public class PricePerItemRule {

    public String triggerText;
    public String label;
    public int moneyColor;
    public int labelColor;

    public PricePerItemRule(String triggerText, String label, int textColor, int labelColor){
        this.triggerText = triggerText;
        this.label = label;
        this.moneyColor = textColor;
        this.labelColor = labelColor;
    }
}
