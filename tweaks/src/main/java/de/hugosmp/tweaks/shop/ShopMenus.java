package de.hugosmp.tweaks.shop;

import java.util.List;
import java.util.regex.Pattern;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

final class ShopMenus {
    private static final Pattern NUMBER = Pattern.compile("[0-9]+(?:[.,' \\u00A0\\u202F][0-9]{3})*");
    private final List<ItemStack> slots;

    ShopMenus(List<ItemStack> slots) {
        this.slots = slots;
    }

    static boolean marked(ItemStack stack) {
        var data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.copyTag().getCompound("PublicBukkitValues")
                .flatMap(values -> values.getString("minecraft:secured")).filter("shop"::equals).isPresent();
    }

    private boolean at(int slot, Item item) {
        var stack = slots.get(slot);
        return !stack.isEmpty() && stack.getItem() == item && marked(stack);
    }

    boolean main() {
        return at(12, Items.NETHERRACK) && at(13, Items.TOTEM_OF_UNDYING) && at(14, Items.COOKED_PORKCHOP);
    }

    boolean category(ShopItem target) {
        return at(22, Items.STAINED_GLASS_PANE.red()) && at(target.slot, target.item);
    }

    boolean purchase(ShopItem target) {
        return at(13, target.item) && at(21, Items.STAINED_GLASS_PANE.red())
                && at(23, Items.STAINED_GLASS_PANE.lime()) && at(25, Items.HOPPER);
    }

    boolean allows(QuantityPlan.Step step) {
        return at(step.slot(), step.label().startsWith("-") ? Items.STAINED_GLASS_PANE.red()
                : Items.STAINED_GLASS_PANE.lime())
                && slots.get(step.slot()).getHoverName().getString().strip().equals(step.label());
    }

    // Only the buy button's lore holds the selected quantity independently of stack limits.
    int quantity() {
        return numberInLore(slots.get(23));
    }

    int unitPrice(ShopItem target) {
        return numberInLore(slots.get(target.slot));
    }

    boolean pricesMatch(int unitPrice, int quantity) {
        long total = (long) unitPrice * quantity;
        return unitPrice > 0 && total == numberInLore(slots.get(13))
                && total == singleNumber(slots.get(23).getHoverName().getString());
    }

    private static int numberInLore(ItemStack stack) {
        var lore = stack.get(DataComponents.LORE);
        if (lore == null || lore.lines().size() != 1) return -1;
        return singleNumber(lore.lines().getFirst().getString());
    }

    static int singleNumber(String text) {
        var match = NUMBER.matcher(text);
        if (!match.find()) return -1;
        String digits = match.group().replaceAll("[^0-9]", "");
        if (match.find() || digits.length() > 9) return -1;
        return Integer.parseInt(digits);
    }

    int owned(ShopItem target) {
        int count = 0;
        for (int i = 27; i < 63; i++) {
            var stack = slots.get(i);
            if (stack.getItem() == target.item && !marked(stack)) count += stack.getCount();
        }
        return count;
    }

    int capacity(ShopItem target) {
        var plain = target.item.getDefaultInstance();
        int max = target.item.getDefaultMaxStackSize();
        int space = 0;
        for (int i = 27; i < 63; i++) {
            var stack = slots.get(i);
            if (stack.isEmpty()) space += max;
            else if (ItemStack.isSameItemSameComponents(stack, plain)) space += Math.max(0, max - stack.getCount());
        }
        return space;
    }
}
