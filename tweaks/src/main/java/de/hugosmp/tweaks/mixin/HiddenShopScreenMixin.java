package de.hugosmp.tweaks.mixin;

import de.hugosmp.tweaks.HugoSmpTweaks;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
abstract class HiddenShopScreenMixin {
    // Keep the server's menu active for automated clicks without ever displaying its screen.
    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void hugosmpTweaks$hideShopScreen(Screen screen, CallbackInfo callback) {
        if (HugoSmpTweaks.isShopping() && screen instanceof ContainerScreen container
                && container.getMenu().getRowCount() == 3) {
            callback.cancel();
        }
    }

    private static net.minecraft.client.Minecraft minecraft() {
        return net.minecraft.client.Minecraft.getInstance();
    }
}
