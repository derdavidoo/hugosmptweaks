package de.hugosmp.tweaks.shop;

import java.util.ArrayDeque;
import java.util.Deque;

final class QuantityPlan {
    record Step(int slot, String label, int quantity) {}

    // Shortest path in the bounded set of quantities. Never exceed available space,
    // even temporarily. The rightmost button sets a quantity instead of adding it.
    static Deque<Step> plan(int goal, int stackSize, int capacity) {
        int max = Math.min(WheelEntry.MAX_QUANTITY, capacity);
        if (goal < 1 || goal > max || stackSize < 1) throw new IllegalArgumentException();
        int[] previous = new int[max + 1];
        Step[] via = new Step[max + 1];
        int[] queue = new int[max];
        queue[0] = 1;
        previous[1] = 1;
        int tail = 1;
        for (int head = 0; previous[goal] == 0; head++) {
            int from = queue[head];
            Step[] actions = {
                    new Step(16, "+10", from + 10), new Step(15, "+1", from + 1),
                    new Step(17, "=" + stackSize, stackSize),
                    new Step(10, "-10", from - 10), new Step(11, "-1", from - 1)
            };
            for (var action : actions) {
                int to = action.quantity();
                if (to < 1 || to > max || previous[to] != 0) continue;
                previous[to] = from;
                via[to] = action;
                queue[tail++] = to;
            }
        }
        var steps = new ArrayDeque<Step>();
        for (int n = goal; n != 1; n = previous[n]) steps.addFirst(via[n]);
        return steps;
    }

    private QuantityPlan() {}
}
