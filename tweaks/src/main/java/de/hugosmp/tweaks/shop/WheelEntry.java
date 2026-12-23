package de.hugosmp.tweaks.shop;

import java.util.Arrays;

public record WheelEntry(ShopItem item, int quantity) {
    public static final int SIZE = 8;
    public static final int MAX_QUANTITY = 1000;
    public static final WheelEntry EMPTY = new WheelEntry(ShopItem.EMPTY, 1);

    public boolean valid() {
        return item != null && item != ShopItem.EMPTY && quantity >= 1 && quantity <= MAX_QUANTITY;
    }

    public static WheelEntry[] defaults() {
        var entries = new WheelEntry[SIZE];
        Arrays.fill(entries, EMPTY);
        return entries;
    }

    public static WheelEntry[] normalized(WheelEntry[] saved) {
        var entries = defaults();
        if (saved != null) {
            for (int i = 0; i < Math.min(SIZE, saved.length); i++) {
                var entry = saved[i];
                if (entry != null && entry.item != null && entry.quantity >= 1
                        && entry.quantity <= MAX_QUANTITY) entries[i] = entry;
            }
        }
        return entries;
    }
}
