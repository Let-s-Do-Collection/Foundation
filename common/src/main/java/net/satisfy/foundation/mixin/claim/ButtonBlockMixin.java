package net.satisfy.foundation.mixin.claim;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.foundation.claim.ClaimProtection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ButtonBlock.class)
public abstract class ButtonBlockMixin {
    @Inject(method = "entityInside", at = @At("HEAD"), cancellable = true)
    private void foundation$guardClaims(BlockState state, Level level, BlockPos pos, Entity entity, CallbackInfo ci) {
        if (ClaimProtection.projectileDenied(level, pos, entity)) {
            ci.cancel();
        }
    }
}
