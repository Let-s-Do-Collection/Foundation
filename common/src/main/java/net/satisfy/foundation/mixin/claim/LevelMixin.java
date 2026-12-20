package net.satisfy.foundation.mixin.claim;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.satisfy.foundation.claim.ClaimProtection;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Level.class)
public abstract class LevelMixin {
    @Inject(method = "destroyBlock(Lnet/minecraft/core/BlockPos;ZLnet/minecraft/world/entity/Entity;I)Z", at = @At("HEAD"), cancellable = true)
    private void foundation$guardClaims(BlockPos pos, boolean drop, @Nullable Entity entity, int recursionLeft, CallbackInfoReturnable<Boolean> cir) {
        if (ClaimProtection.griefDenied((Level) (Object) this, pos, entity)) {
            cir.setReturnValue(false);
        }
    }
}
