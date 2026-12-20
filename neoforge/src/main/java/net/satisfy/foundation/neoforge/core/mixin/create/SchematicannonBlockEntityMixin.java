package net.satisfy.foundation.neoforge.core.mixin.create;

import com.simibubi.create.content.schematics.cannon.SchematicannonBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.foundation.claim.ClaimProtection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SchematicannonBlockEntity.class)
public abstract class SchematicannonBlockEntityMixin {
    @Inject(method = "shouldPlace", at = @At("RETURN"), cancellable = true, remap = false)
    private void foundation$guardClaims(BlockPos pos, BlockState state, BlockEntity blockEntity, BlockState toReplace, BlockState toReplaceOther, boolean isNormalCube, CallbackInfoReturnable<Boolean> cir) {
        BlockEntity self = (BlockEntity) (Object) this;
        if (cir.getReturnValueZ() && self.getLevel() != null && ClaimProtection.crosses(self.getLevel(), self.getBlockPos(), pos)) {
            cir.setReturnValue(false);
        }
    }
}
