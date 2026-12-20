package net.satisfy.foundation.mixin.claim;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.satisfy.foundation.claim.ClaimProtection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
    @Inject(method = "randomTeleport", at = @At("HEAD"), cancellable = true)
    private void foundation$guardClaims(double x, double y, double z, boolean particles, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof Player player && ClaimProtection.teleportDenied(player, x, z)) {
            cir.setReturnValue(false);
        }
    }
}
