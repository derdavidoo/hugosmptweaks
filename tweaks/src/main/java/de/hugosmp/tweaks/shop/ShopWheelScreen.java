package de.hugosmp.tweaks.shop;

import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

final class ShopWheelScreen extends Screen {
    private static final Identifier WHEEL = Identifier.fromNamespaceAndPath("hugosmp_tweaks", "textures/gui/wheel.png");
    private static final Identifier SELECTED = Identifier.fromNamespaceAndPath("hugosmp_tweaks", "textures/gui/wheel_selected.png");
    private static final double ARC = Math.PI * 2 / WheelEntry.SIZE;
    private static final int MINT = 0xFF82F5D4;
    private final WheelEntry[] entries;
    private final ItemStack[] icons = new ItemStack[WheelEntry.SIZE];
    private final KeyMapping binding;
    private final Consumer<WheelEntry> onChoose;
    private boolean done;

    ShopWheelScreen(WheelEntry[] entries, KeyMapping binding, Consumer<WheelEntry> onChoose) {
        super(Component.translatable("hugosmp_tweaks.shop.title"));
        this.entries = entries.clone();
        this.binding = binding;
        this.onChoose = onChoose;
        for (int i = 0; i < entries.length; i++) {
            if (entries[i].valid()) icons[i] = entries[i].item().item.getDefaultInstance();
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        if (!minecraft.isWindowActive() || minecraft.player == null || !minecraft.player.isAlive()) onClose();
    }

    private int radius() {
        return Math.min(128, Math.min(width - 12, height - 42) / 2);
    }

    static int hit(double x, double y, int radius) {
        double distance = Math.hypot(x, y);
        if (radius < 1 || distance < radius * 52 / 128.0 || distance > radius * 126 / 128.0) return -1;
        double angle = Math.atan2(x, -y);
        int index = (int) Math.round(angle / ARC);
        double edge = ARC / 2 - Math.abs(angle - index * ARC);
        if (distance * Math.sin(edge) < radius * 1.55 / 128) return -1;
        return Math.floorMod(index, WheelEntry.SIZE);
    }

    private int selected(double x, double y) {
        int index = hit(x - width / 2, y - height / 2, radius());
        return index >= 0 && icons[index] != null ? index : -1;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int cx = width / 2, cy = height / 2, r = radius();
        int selected = selected(mouseX, mouseY);
        g.fill(0, 0, width, height, 0x53060B13);
        g.nextStratum();
        g.pose().pushMatrix();
        g.pose().translate(cx, cy);
        ring(g, WHEEL, r);
        if (selected >= 0) {
            g.nextStratum();
            g.pose().rotate((float) (ARC * selected));
            ring(g, SELECTED, r);
        }
        g.pose().popMatrix();
        g.nextStratum();
        for (int i = 0; i < icons.length; i++) {
            int x = cx + (int) Math.round(Math.sin(i * ARC) * r * .69);
            int y = cy - (int) Math.round(Math.cos(i * ARC) * r * .69);
            if (icons[i] == null) {
                g.fill(x - 2, y - 2, x + 2, y + 2, 0xFF455567);
                continue;
            }
            g.item(icons[i], x - 8, y - 13);
            g.centeredText(font, "×" + entries[i].quantity(), x, y + 6, i == selected ? MINT : 0xFFDFE7F0);
        }

        if (selected >= 0) {
            g.item(icons[selected], cx - 8, cy - 14);
            g.centeredText(font, "×" + entries[selected].quantity(), cx, cy + 7, MINT);
            g.centeredText(font, entries[selected].item().label(), cx, cy - r - 12, 0xFFFFFFFF);
            g.centeredText(font, Component.translatable("hugosmp_tweaks.shop.release"), cx, cy + r + 5, MINT);
        } else {
            g.centeredText(font, title, cx, cy - 4, 0xFFDFE7F0);
            g.centeredText(font, Component.translatable("hugosmp_tweaks.shop.cancel"), cx, cy + r + 5, 0xFFDFE7F0);
        }
    }

    private static void ring(GuiGraphicsExtractor g, Identifier id, int r) {
        g.blit(RenderPipelines.GUI_TEXTURED, id, -r, -r, 0, 0, 2 * r, 2 * r, 2 * r, 2 * r);
    }

    @Override
    public boolean keyReleased(KeyEvent event) {
        if (!binding.matches(event)) return super.keyReleased(event);
        var mouse = minecraft.mouseHandler;
        var window = minecraft.getWindow();
        return release(mouse.getScaledXPos(window), mouse.getScaledYPos(window));
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (!binding.matchesMouse(event)) return super.mouseReleased(event);
        return release(event.x(), event.y());
    }

    private boolean release(double x, double y) {
        if (done || minecraft.gui.screen() != this) return true;
        done = true;
        int index = selected(x, y);
        onClose();
        if (index >= 0 && minecraft.isWindowActive()) onChoose.accept(entries[index]);
        return true;
    }
}
