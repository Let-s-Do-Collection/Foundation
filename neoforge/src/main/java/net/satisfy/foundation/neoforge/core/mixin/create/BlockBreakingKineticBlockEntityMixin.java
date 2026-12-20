package net.satisfy.foundation.neoforge.core.mixin.create;

import com.simibubi.create.content.kinetics.base.BlockBreakingKineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.foundation.claim.ClaimProtection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockBreakingKineticBlockEntity.class)
public abstract class BlockBreakingKineticBlockEntityMixin {
    @Shadow(remap = false)
    protected BlockPos breakingPos;

    @Inject(method = "canBreak", at = @At("RETURN"), cancellable = true, remap = false)
    private void foundation$guardClaims(BlockState state, float strength, CallbackInfoReturnable<Boolean> cir) {
        BlockEntity self = (BlockEntity) (Object) this;
        if (cir.getReturnValueZ() && breakingPos != null && self.getLevel() != null && ClaimProtection.crosses(self.getLevel(), self.getBlockPos(), breakingPos)) {
            cir.setReturnValue(false);
        }
    }
}
