package net.satisfy.foundation.neoforge.core.mixin.create;

import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.kinetics.base.BlockBreakingMovementBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.satisfy.foundation.claim.ClaimProtection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockBreakingMovementBehaviour.class)
public abstract class BlockBreakingDamageMixin {
    @Inject(method = "damageEntities", at = @At("HEAD"), cancellable = true, remap = false)
    private void foundation$guardClaims(MovementContext context, BlockPos pos, Level level, CallbackInfo ci) {
        if (context.contraption != null && ClaimProtection.machineHurtDenied(level, context.contraption.anchor, pos)) {
            ci.cancel();
        }
    }
}
