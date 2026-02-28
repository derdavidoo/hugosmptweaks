package de.derdavidoo.hugosmptweaks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastManager;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class TpaRequestToast implements Toast {

    private final Component title;
    private final Component subtitle;
    private final ItemStack icon;
    private final long durationMs;

    private Visibility wantedVisibility = Visibility.SHOW;

    public TpaRequestToast(Component title, Component subtitle, ItemStack icon, long durationMs) {
        this.title = title;
        this.subtitle = subtitle;
        this.icon = (icon == null || icon.isEmpty()) ? new ItemStack(Items.ENDER_PEARL) : icon.copy();
        this.durationMs = Math.max(1000L, durationMs);
    }

    @Override
    public Visibility getWantedVisibility() {
        return wantedVisibility;
    }

    @Override
    public void update(ToastManager manager, long timeVisibleMs) {
        if (timeVisibleMs >= durationMs) {
            wantedVisibility = Visibility.HIDE;
        }
    }

    @Override
    public void render(GuiGraphics graphics, Font font, long timeVisibleMs) {
        int w = width();
        int h = height();

        // Hauptfläche (leicht transparent, dunkel)
        graphics.fill(0, 0, w, h, 0xCC101014);

        // Rahmen
        graphics.fill(0, 0, w, 1, 0xFF0A0A0A);          // top
        graphics.fill(0, 0, 1, h, 0xFF0A0A0A);          // left
        graphics.fill(0, h - 1, w, h, 0xFF0A0A0A);      // bottom
        graphics.fill(w - 1, 0, w, h, 0xFF0A0A0A);      // right

        // Separator zwischen Icon und Text
        graphics.fill(26, 4, 27, h - 4, 0x553A3A3A);

        // Icon
        graphics.renderItem(icon, 8, 8);

        // Text
        graphics.drawString(font, title, 30, 7, 0xFFFFFF, false);
        graphics.drawString(font, subtitle, 30, 18, 0xAAAAAA, false);
    }

    @Override
    public int width() {
        return 160;
    }

    @Override
    public int height() {
        return 32;
    }

    // ---- Convenience Overloads ----

    /** Default icon + default duration (3000ms) */
    public static void show(Component title, Component subtitle) {
        show(title, subtitle, new ItemStack(Items.ENDER_PEARL), 3000);
    }

    /** Custom icon + default duration (3000ms) */
    public static void show(Component title, Component subtitle, ItemStack icon) {
        show(title, subtitle, icon, 3000);
    }

    /** Custom icon + custom duration */
    public static void show(Component title, Component subtitle, ItemStack icon, int durationMs) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) return;

        mc.getToastManager().addToast(
                new TpaRequestToast(title, subtitle, icon, durationMs)
        );
    }
}