package de.hugosmp.tweaks.shop;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

// Slots are zero-based, as in MultiPlayerGameMode.handleContainerInput.
public enum ShopItem {
    EMPTY(null, -1, -1),
    BLAZE_ROD(Items.BLAZE_ROD, 12, 9),
    NETHER_WART(Items.NETHER_WART, 12, 10),
    GLOWSTONE_DUST(Items.GLOWSTONE_DUST, 12, 11),
    MAGMA_CREAM(Items.MAGMA_CREAM, 12, 12),
    GHAST_TEAR(Items.GHAST_TEAR, 12, 13),
    QUARTZ(Items.QUARTZ, 12, 14),
    SOUL_SAND(Items.SOUL_SAND, 12, 15),
    MAGMA_BLOCK(Items.MAGMA_BLOCK, 12, 16),
    CRYING_OBSIDIAN(Items.CRYING_OBSIDIAN, 12, 17),
    OBSIDIAN(Items.OBSIDIAN, 13, 9),
    GLOWSTONE(Items.GLOWSTONE, 13, 10),
    TOTEM_OF_UNDYING(Items.TOTEM_OF_UNDYING, 13, 11),
    ENDER_PEARL(Items.ENDER_PEARL, 13, 12),
    GOLDEN_APPLE(Items.GOLDEN_APPLE, 13, 13),
    EXPERIENCE_BOTTLE(Items.EXPERIENCE_BOTTLE, 13, 14),
    ENDER_CHEST(Items.ENDER_CHEST, 13, 15),
    SHIELD(Items.SHIELD, 13, 16),
    ARROW(Items.ARROW, 13, 17),
    POTATO(Items.POTATO, 14, 9),
    SWEET_BERRIES(Items.SWEET_BERRIES, 14, 10),
    MELON_SLICE(Items.MELON_SLICE, 14, 11),
    CARROT(Items.CARROT, 14, 12),
    BREAD(Items.BREAD, 14, 13),
    APPLE(Items.APPLE, 14, 14),
    COOKED_CHICKEN(Items.COOKED_CHICKEN, 14, 15),
    COOKED_BEEF(Items.COOKED_BEEF, 14, 16),
    COOKED_PORKCHOP(Items.COOKED_PORKCHOP, 14, 17);

    final Item item;
    final int category;
    final int slot;

    ShopItem(Item item, int category, int slot) {
        this.item = item;
        this.category = category;
        this.slot = slot;
    }

    public Component label() {
        return this == EMPTY ? Component.translatable("hugosmp_tweaks.shop.empty")
                : Component.translatable(item.getDescriptionId());
    }
}
