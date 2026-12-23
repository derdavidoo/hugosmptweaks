package de.hugosmp.tweaks.mixin;

import de.hugosmp.tweaks.SpawnVisibility;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LevelExtractor.class)
abstract class LevelExtractorMixin {
    // Skip world rendering before the model, equipment, name tag and shadow are extracted.
    @Inject(method = "isEntityVisible", at = @At("HEAD"), cancellable = true)
    private void hugosmpTweaks$filterSpawnPlayers(Entity entity, Frustum frustum,
            double x, double y, double z, float partialTick, long time,
            CallbackInfoReturnable<Boolean> callback) {
        if (entity instanceof RemotePlayer player && SpawnVisibility.shouldHide(player)) {
            callback.setReturnValue(false);
        }
    }
}
