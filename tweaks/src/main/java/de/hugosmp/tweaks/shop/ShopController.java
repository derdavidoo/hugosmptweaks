package de.hugosmp.tweaks.shop;

import com.mojang.blaze3d.platform.InputConstants;
import de.hugosmp.tweaks.HugoServer;
import java.util.Arrays;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Util;
import net.minecraft.world.inventory.ContainerInput;

public final class ShopController {
    private static final long RESPONSE_MS = 5000;
    private final KeyMapping key;
    private final Supplier<WheelEntry[]> entries;
    private ShopPurchase purchase;
    private ClientPacketListener connection;
    private long deadline;

    public ShopController(KeyMapping.Category category, Supplier<WheelEntry[]> entries) {
        this.entries = entries;
        key = KeyMappingHelper.registerKeyMapping(new KeyMapping("key.hugosmp_tweaks.shop_wheel",
                InputConstants.KEY_R, category));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> reset());
    }

    public boolean isBuying() {
        return purchase != null;
    }

    private void tick(Minecraft client) {
        boolean pressed = false;
        while (key.consumeClick()) pressed = true;
        if (purchase != null) {
            advance(client);
        } else if (pressed && key.isDown() && ready(client)) {
            var slots = entries.get();
            if (Arrays.stream(slots).noneMatch(WheelEntry::valid)) {
                notify(client, "configure");
            } else {
                client.gui.setScreen(new ShopWheelScreen(slots, key, entry -> begin(client, entry)));
            }
        }
    }

    private static boolean ready(Minecraft client) {
        return HugoServer.active(client) && client.isWindowActive() && client.gui.screen() == null && client.gui.overlay() == null
                && client.getConnection() != null && client.gameMode != null && client.player != null
                && client.player.isAlive() && !client.player.isSpectator()
                && client.player.containerMenu == client.player.inventoryMenu
                && client.player.containerMenu.getCarried().isEmpty();
    }

    private void begin(Minecraft client, WheelEntry entry) {
        if (purchase != null || !entry.valid() || !ready(client)) return;
        purchase = new ShopPurchase(entry);
        connection = client.getConnection();
        deadline = Util.getMillis() + RESPONSE_MS;
        connection.sendCommand("shop");
    }

    private void advance(Minecraft client) {
        if (!HugoServer.active(client) || client.getConnection() != connection || client.player == null || !client.player.isAlive()
                || client.gameMode == null || !client.isWindowActive() || client.gui.overlay() != null) {
            reset();
            return;
        }
        if (Util.getMillis() >= deadline) {
            notify(client, purchase.buySent() ? "unconfirmed" : "timeout");
            reset();
            return;
        }
        var screen = client.gui.screen();
        if (screen != null) {
            reset();
            return;
        }
        var menu = client.player.containerMenu;
        // /shop may need a short interval before the server sends the menu packet.
        if (menu == client.player.inventoryMenu) return;
        if (!(menu instanceof net.minecraft.world.inventory.ChestMenu chest)
                || chest.getRowCount() != 3 || chest.slots.size() != 63) {
            reset();
            return;
        }
        if (purchase.awaitingReplacement(menu) || menu.getStateId() == 0 || !menu.getCarried().isEmpty()) return;
        var view = new ShopMenus(menu.getItems());
        int action = purchase.advance(menu, view);
        if (action == ShopPurchase.WAIT) return;
        if (action == ShopPurchase.SUCCESS) {
            reset();
            client.player.closeContainer();
        } else if (action < 0) {
            notify(client, action == ShopPurchase.NO_SPACE ? "space" : "unexpected");
            reset();
        } else {
            deadline = Util.getMillis() + RESPONSE_MS;
            client.gameMode.handleContainerInput(menu.containerId, action, 0, ContainerInput.PICKUP, client.player);
        }
    }

    private void reset() {
        purchase = null;
        connection = null;
    }

    private static void notify(Minecraft client, String key) {
        client.gui.hud.setOverlayMessage(Component.translatable("hugosmp_tweaks.shop." + key), false);
    }
}
