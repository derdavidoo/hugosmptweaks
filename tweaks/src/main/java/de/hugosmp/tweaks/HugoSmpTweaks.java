package de.hugosmp.tweaks;

import com.mojang.blaze3d.platform.InputConstants;
import de.hugosmp.tweaks.shop.ShopController;
import de.hugosmp.tweaks.shop.WheelEntry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Util;

public final class HugoSmpTweaks implements ClientModInitializer {
    private static ShopController shop;
    private KeyMapping accept;
    private TpaToast current;

    public static boolean isShopping() {
        return shop != null && shop.isBuying() && HugoServer.active(Minecraft.getInstance());
    }

    @Override
    public void onInitializeClient() {
        TweaksConfig.HANDLER.load();
        UnitPrices.register();
        var config = TweaksConfig.HANDLER.instance();
        config.shopWheel = WheelEntry.normalized(config.shopWheel);
        var category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("hugosmp_tweaks", "general"));
        shop = new ShopController(category, () -> TweaksConfig.HANDLER.instance().shopWheel);
        accept = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.hugosmp_tweaks.accept_tpa", InputConstants.KEY_H, category));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        ClientPlayConnectionEvents.DISCONNECT.register((connection, client) -> clear());
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            if (HugoServer.active(Minecraft.getInstance()) && TweaksConfig.HANDLER.instance().tpaNotifications) {
                TpaRequest.parse(message, overlay).ifPresent(this::showRequest);
            }
        });
        ClientSendMessageEvents.COMMAND.register(command -> {
            if (current != null && current.request().answeredBy(command)) clear();
        });
    }

    private void showRequest(TpaRequest request) {
        Minecraft client = Minecraft.getInstance();
        var connection = client.getConnection();
        if (connection == null) return;
        clear();
        current = new TpaToast(client.font, request, accept, () -> {
            if (client.getConnection() == connection && HugoServer.active(client)) connection.sendCommand(request.acceptCommand());
        });
        client.gui.toastManager().addToast(current);
    }

    private void tick(Minecraft client) {
        if (current != null && (!HugoServer.active(client) || !TweaksConfig.HANDLER.instance().tpaNotifications || current.finished())) {
            clear();
        }
        while (accept.consumeClick()) {
            if (current != null && client.gui.screen() == null && !client.gui.hud.isHidden()
                    && client.getConnection() != null) {
                current.accept(Util.getMillis());
            }
        }
    }

    private void clear() {
        if (current != null) current.dismiss();
        current = null;
    }
}
