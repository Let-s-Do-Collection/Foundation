package net.satisfy.foundation.mixin.claim;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.FishingHook;
import net.satisfy.foundation.claim.ClaimProtection;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FishingHook.class)
public abstract class FishingHookMixin {
    @Shadow
    @Nullable
    public abstract Player getPlayerOwner();

    @Inject(method = "pullEntity", at = @At("HEAD"), cancellable = true)
    private void foundation$guardClaims(Entity entity, CallbackInfo ci) {
        if (!entity.level().isClientSide() && ClaimProtection.pullDenied(getPlayerOwner(), entity)) {
            ci.cancel();
        }
    }
}
