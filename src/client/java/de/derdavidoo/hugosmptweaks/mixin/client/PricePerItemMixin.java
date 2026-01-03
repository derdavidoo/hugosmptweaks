package de.derdavidoo.hugosmptweaks.mixin.client;

import de.derdavidoo.hugosmptweaks.ConfigManager;
import de.derdavidoo.hugosmptweaks.ModConfig;
import de.derdavidoo.hugosmptweaks.PricePerItemRule;
import de.derdavidoo.hugosmptweaks.ServerCheck;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.Locale;

@Mixin(ItemStack.class)
public class PricePerItemMixin {

    public PricePerItemRule[] RULES = new PricePerItemRule[]{
            new PricePerItemRule("Wert:","Pro Item: ", () -> ConfigManager.CONFIG.valuePerItemColor, 0xFFAAAAAA, () -> ConfigManager.CONFIG.valuePerItemEnabled),
            new PricePerItemRule("Preis:","Pro Item: ",() -> ConfigManager.CONFIG.ahPerItemColor, 0xFFFFFFFF, () -> ConfigManager.CONFIG.ahPerItemEnabled),
    };



    @Inject(method = "getTooltipLines", at = @At("RETURN"))
    public void addLineToTooltip(CallbackInfoReturnable<List<Component>> cir){

        ItemStack itemStack = (ItemStack) (Object) this;
        int itemCount = itemStack.getCount();

        if (ConfigManager.CONFIG.pricePerItemEnabled && ServerCheck.isHugoSMP() && itemCount > 1){

            List<Component> TooltipLines = cir.getReturnValue();

            for (int i = 1; i < TooltipLines.size(); i++) {
                Component currentLine = TooltipLines.get(i);

                for (PricePerItemRule currentRule : RULES) {
                    String currentLineString = currentLine.getString();
                    if (!currentLineString.startsWith(currentRule.triggerText) || !currentRule.isEnabled()) continue;

                    String onlyDigitsString = currentLineString.replaceAll("[^0-9.,]", "").replace(",", "");
                    double stackPrice;
                    try {
                        stackPrice = Double.parseDouble(onlyDigitsString);
                    } catch (Exception e) {
                        continue;
                    }

                    double pricePerItem = stackPrice / itemCount;

                    String formattedPricePerItem = String.format(Locale.US, "%.2f", pricePerItem);
                    if (formattedPricePerItem.endsWith(".00")) {
                        formattedPricePerItem = formattedPricePerItem.substring(0, formattedPricePerItem.length() - 3);
                    }

                    Component pricePerItemLine = Component.literal(currentRule.label).withColor(currentRule.labelColor)
                            .append(Component.literal("$").withColor(currentRule.getMoneyColor()))
                            .append(Component.literal(formattedPricePerItem).withColor(currentRule.getMoneyColor()));

                    TooltipLines.add(i + 1, pricePerItemLine);
                    i++;
                    break;
                }
            }
        }
    }
}
