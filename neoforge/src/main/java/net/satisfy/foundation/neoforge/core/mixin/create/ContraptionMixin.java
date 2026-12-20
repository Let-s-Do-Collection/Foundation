package net.satisfy.foundation.neoforge.core.mixin.create;

import com.simibubi.create.content.contraptions.Contraption;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.foundation.claim.ClaimProtection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Contraption.class)
public abstract class ContraptionMixin {
    @Shadow(remap = false)
    public BlockPos anchor;

    @Inject(method = "movementAllowed", at = @At("RETURN"), cancellable = true, remap = false)
    private void foundation$guardClaims(BlockState state, Level level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && ClaimProtection.crosses(level, anchor, pos)) {
            cir.setReturnValue(false);
        }
    }
}
