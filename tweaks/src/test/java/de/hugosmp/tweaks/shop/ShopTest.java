package de.hugosmp.tweaks.shop;

import com.google.gson.Gson;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemLore;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ShopTest {
    @BeforeAll
    static void setup() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(VanillaRegistries.createWorldLookup())
                .forEach(pending -> pending.apply());
    }

    @Test
    void selectionMatchesIconsAndCancelsInGaps() {
        for (int i = 0; i < 8; i++) {
            double a = i * Math.PI / 4;
            assertEquals(i, ShopWheelScreen.hit(Math.sin(a) * 88, -Math.cos(a) * 88, 128));
            double gap = a + Math.PI / 8;
            assertEquals(-1, ShopWheelScreen.hit(Math.sin(gap) * 88, -Math.cos(gap) * 88, 128));
        }
        assertEquals(-1, ShopWheelScreen.hit(0, 0, 128));
        assertEquals(-1, ShopWheelScreen.hit(0, -130, 128));
    }

    @Test
    void wheelRoundTripsDuplicatesAndRejectsInvalidEntries() {
        var wheel = WheelEntry.defaults();
        wheel[0] = new WheelEntry(ShopItem.BREAD, 1000);
        wheel[1] = new WheelEntry(ShopItem.BREAD, 14);
        var gson = new Gson();
        assertArrayEquals(wheel, WheelEntry.normalized(gson.fromJson(gson.toJson(wheel), WheelEntry[].class)));
        wheel[0] = new WheelEntry(ShopItem.BREAD, 1001);
        wheel[1] = new WheelEntry(ShopItem.BREAD, 0);
        wheel[3] = null;
        assertArrayEquals(WheelEntry.defaults(), WheelEntry.normalized(wheel));
        assertThrows(IllegalArgumentException.class, () -> new ShopPurchase(WheelEntry.EMPTY));
    }

    @Test
    void plansEveryQuantityWithEachStackSize() {
        for (int maxStack : new int[] {1, 16, 64}) {
            for (int goal = 1; goal <= 1000; goal++) {
                int amount = 1;
                for (var step : QuantityPlan.plan(goal, maxStack, 1000)) {
                    amount = switch (step.slot()) {
                        case 10 -> amount - 10;
                        case 11 -> amount - 1;
                        case 15 -> amount + 1;
                        case 16 -> amount + 10;
                        case 17 -> maxStack;
                        default -> throw new AssertionError();
                    };
                    assertEquals(amount, step.quantity());
                    assertTrue(amount >= 1 && amount <= 1000);
                }
                assertEquals(goal, amount);
            }
        }
        assertEquals(2, QuantityPlan.plan(12, 64, 896).size());
        assertEquals(4, QuantityPlan.plan(14, 64, 871).size());
        assertEquals("=16", QuantityPlan.plan(16, 16, 32).getFirst().label());
        assertThrows(IllegalArgumentException.class, () -> QuantityPlan.plan(17, 16, 16));
        assertThrows(IllegalArgumentException.class, () -> QuantityPlan.plan(1001, 64, 2000));
    }

    @Test
    void readsOnlyUnambiguousNumbers() {
        assertEquals(1000, ShopMenus.singleNumber("Menge: 1.000"));
        assertEquals(1000, ShopMenus.singleNumber("Quantity: 1,000"));
        assertEquals(12000, ShopMenus.singleNumber("($12 000)"));
        assertEquals(-1, ShopMenus.singleNumber("1 / 2"));
        assertEquals(-1, ShopMenus.singleNumber("n/a"));
    }

    private static ItemStack shop(Item type, String title, String lore) {
        var stack = new ItemStack(type);
        var values = new CompoundTag();
        values.putString("minecraft:secured", "shop");
        var root = new CompoundTag();
        root.put("PublicBukkitValues", values);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(root));
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(title));
        if (lore != null) stack.set(DataComponents.LORE, new ItemLore(List.of(Component.literal(lore))));
        return stack;
    }

    private static List<ItemStack> emptyMenu() {
        return new ArrayList<>(Collections.nCopies(63, ItemStack.EMPTY));
    }

    private static ShopPurchase navigate(ShopItem item, int quantity) {
        var p = new ShopPurchase(new WheelEntry(item, quantity));
        var main = emptyMenu();
        main.set(12, shop(Items.NETHERRACK, "A", null));
        main.set(13, shop(Items.TOTEM_OF_UNDYING, "B", null));
        main.set(14, shop(Items.COOKED_PORKCHOP, "C", null));
        var category = emptyMenu();
        category.set(22, shop(Items.STAINED_GLASS_PANE.red(), "←", null));
        category.set(item.slot, shop(item.item, "X", "$10"));
        assertEquals(item.category, p.advance(main, new ShopMenus(main)));
        assertEquals(ShopPurchase.WAIT, p.advance(main, new ShopMenus(main)));
        assertEquals(item.slot, p.advance(category, new ShopMenus(category)));
        return p;
    }

    private static List<ItemStack> buy(ShopItem item, int quantity) {
        var slots = emptyMenu();
        var green = Items.STAINED_GLASS_PANE.lime();
        var red = Items.STAINED_GLASS_PANE.red();
        slots.set(10, shop(red, "-10", null));
        slots.set(11, shop(red, "-1", null));
        slots.set(13, shop(item.item, "X", "$" + quantity * 10));
        slots.set(15, shop(green, "+1", null));
        slots.set(16, shop(green, "+10", null));
        slots.set(17, shop(green, "=" + item.item.getDefaultMaxStackSize(), null));
        slots.set(21, shop(red, "✗", null));
        slots.set(23, shop(green, "✓ $" + quantity * 10, "× " + quantity));
        slots.set(25, shop(Items.HOPPER, "...", null));
        return slots;
    }

    @Test
    void buysOnceThenWaitsForAllStacksEvenWhenTheMenuStaysOpen() {
        for (var item : ShopItem.values()) {
            if (item == ShopItem.EMPTY) continue;
            int stackSize = item.item.getDefaultMaxStackSize();
            int goal = switch (stackSize) { case 1 -> 3; case 16 -> 26; default -> 1000; };
            var p = navigate(item, goal);
            int n = 1;
            for (int step = 0; step < 110; step++) {
                var slots = buy(item, n);
                var view = new ShopMenus(slots);
                int click = p.advance(slots, view);
                assertEquals(ShopPurchase.WAIT, p.advance(slots, view));
                if (click == 23) {
                    assertEquals(goal, n);
                    int left = n;
                    for (int i = 27; left > 0; i++) {
                        int added = Math.min(stackSize, left);
                        slots.set(i, new ItemStack(item.item, added));
                        left -= added;
                        assertEquals(left == 0 ? ShopPurchase.SUCCESS : ShopPurchase.WAIT, p.advance(slots, view));
                    }
                    break;
                }
                n = switch (click) {
                    case 16 -> n + 10;
                    case 15 -> n + 1;
                    case 17 -> stackSize;
                    case 11 -> n - 1;
                    case 10 -> n - 10;
                    default -> throw new AssertionError(item + " " + n + " " + click);
                };
            }
            assertTrue(p.buySent());
        }
    }

    @Test
    void stopsBeforeWrongPriceWrongItemOrWrongAmountAndRejectsFullInventory() {
        var item = ShopItem.BREAD;
        var wrongPrice = buy(item, 1);
        wrongPrice.set(23, shop(Items.STAINED_GLASS_PANE.lime(), "$999", "× 1"));
        for (var slots : List.of(wrongPrice, buy(ShopItem.QUARTZ, 1), buy(item, 2), emptyMenu())) {
            var p = navigate(item, 1);
            assertEquals(ShopPurchase.INVALID, p.advance(slots, new ShopMenus(slots)));
            assertFalse(p.buySent());
        }
        var full = buy(item, 1);
        Collections.fill(full.subList(27, 63), new ItemStack(Items.STONE, 64));
        assertEquals(ShopPurchase.NO_SPACE, navigate(item, 1).advance(full, new ShopMenus(full)));
    }
}
