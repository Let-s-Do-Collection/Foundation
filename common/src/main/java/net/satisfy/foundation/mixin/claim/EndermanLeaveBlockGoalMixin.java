package net.satisfy.foundation.mixin.claim;

import net.minecraft.world.entity.monster.EnderMan;
import net.satisfy.foundation.claim.ClaimProtection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.world.entity.monster.EnderMan$EndermanLeaveBlockGoal")
public abstract class EndermanLeaveBlockGoalMixin {
    @Shadow
    @Final
    private EnderMan enderman;

    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
    private void foundation$guardClaims(CallbackInfoReturnable<Boolean> cir) {
        if (ClaimProtection.near(enderman.level(), enderman.blockPosition(), 3)) {
            cir.setReturnValue(false);
        }
    }
}
