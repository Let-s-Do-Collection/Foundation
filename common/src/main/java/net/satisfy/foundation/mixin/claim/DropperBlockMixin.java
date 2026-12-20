package net.satisfy.foundation.mixin.claim;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.DropperBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.foundation.claim.ClaimProtection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DropperBlock.class)
public abstract class DropperBlockMixin {
    @Inject(method = "dispenseFrom", at = @At("HEAD"), cancellable = true)
    private void foundation$guardClaims(ServerLevel level, BlockState state, BlockPos pos, CallbackInfo ci) {
        if (state.hasProperty(DispenserBlock.FACING)) {
            BlockPos target = pos.relative(state.getValue(DispenserBlock.FACING));
            if (ClaimProtection.crosses(level, pos, target) || ClaimProtection.crossesContainer(level, pos, target)) {
                ci.cancel();
            }
        }
    }
}
