package de.hugosmp.tweaks.mixin;

import de.hugosmp.tweaks.HugoSmpTweaks;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardInput.class)
abstract class KeyboardInputMixin extends ClientInput {
    // Suppress only this tick's movement. Vanilla can read held keys again on the next tick.
    @Inject(method = "tick", at = @At("RETURN"))
    private void hugosmpTweaks$blockShopMovement(CallbackInfo callback) {
        if (HugoSmpTweaks.isShopping()) {
            keyPresses = Input.EMPTY;
            moveVector = Vec2.ZERO;
        }
    }
}
