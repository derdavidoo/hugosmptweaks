package de.hugosmp.tweaks.shop;

import java.util.Deque;

// Each call receives a synchronized menu state. A click advances exactly one stage.
final class ShopPurchase {
    static final int WAIT = -1, SUCCESS = -2, INVALID = -3, NO_SPACE = -4;
    private enum Stage { MAIN, CATEGORY, QUANTITY, RECEIPT }
    private Stage stage = Stage.MAIN;
    private final ShopItem target;
    private final int goal;
    private int expected = 1;
    private int price;
    private int before;
    private Object lastMenu;
    private Deque<QuantityPlan.Step> steps;

    ShopPurchase(WheelEntry selection) {
        if (!selection.valid()) throw new IllegalArgumentException();
        target = selection.item();
        goal = selection.quantity();
    }

    boolean buySent() {
        return stage == Stage.RECEIPT;
    }

    boolean awaitingReplacement(Object menu) {
        return !buySent() && lastMenu == menu;
    }

    int advance(Object menu, ShopMenus view) {
        if (buySent()) {
            if (menu != lastMenu || !view.purchase(target)) return INVALID;
            return view.owned(target) - before == goal ? SUCCESS : WAIT;
        }
        // HugoSMP opens a fresh menu on each navigation and quantity change.
        // Ignore local prediction and repeated ticks of the old menu.
        if (awaitingReplacement(menu)) return WAIT;
        int click;
        switch (stage) {
            case MAIN -> {
                if (!view.main()) return INVALID;
                click = target.category;
                stage = Stage.CATEGORY;
            }
            case CATEGORY -> {
                if (!view.category(target)) return INVALID;
                price = view.unitPrice(target);
                if (price <= 0) return INVALID;
                click = target.slot;
                stage = Stage.QUANTITY;
            }
            case QUANTITY -> {
                if (!view.purchase(target) || view.quantity() != expected || !view.pricesMatch(price, expected)) {
                    return INVALID;
                }
                int capacity = view.capacity(target);
                if (goal > capacity) return NO_SPACE;
                if (steps == null) steps = QuantityPlan.plan(goal, target.item.getDefaultMaxStackSize(), capacity);
                if (steps.isEmpty()) {
                    if (expected != goal) return INVALID;
                    before = view.owned(target);
                    click = 23;
                    stage = Stage.RECEIPT;
                } else {
                    var next = steps.removeFirst();
                    if (!view.allows(next)) return INVALID;
                    expected = next.quantity();
                    click = next.slot();
                }
            }
            default -> throw new IllegalStateException();
        }
        lastMenu = menu;
        return click;
    }
}
