package de.hugosmp.tweaks.mixin;

import de.hugosmp.tweaks.HugoSmpTweaks;
import net.minecraft.client.MouseHandler;
import net.minecraft.util.SmoothDouble;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
abstract class MouseHandlerMixin {
    @Shadow private boolean mouseGrabbed;
    @Shadow private double accumulatedDX;
    @Shadow private double accumulatedDY;
    @Shadow @Final private SmoothDouble smoothTurnX;
    @Shadow @Final private SmoothDouble smoothTurnY;

    // The order may finish between the last mouse event and the next rendered frame.
    @Inject(method = "onMove", at = @At("TAIL"))
    private void hugosmpTweaks$discardShopMotion(CallbackInfo callback) {
        if (mouseGrabbed && HugoSmpTweaks.isShopping()) {
            accumulatedDX = 0;
            accumulatedDY = 0;
        }
    }

    // Also suppress motion already queued when the wheel closed, including cinematic smoothing.
    @Inject(method = "turnPlayer", at = @At("HEAD"), cancellable = true)
    private void hugosmpTweaks$blockShopLook(CallbackInfo callback) {
        if (HugoSmpTweaks.isShopping()) {
            smoothTurnX.reset();
            smoothTurnY.reset();
            callback.cancel();
        }
    }
}
