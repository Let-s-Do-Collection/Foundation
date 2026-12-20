package net.satisfy.foundation.neoforge.core.mixin.create;

import com.simibubi.create.content.logistics.chute.ChuteBlockEntity;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.items.IItemHandler;
import net.satisfy.foundation.claim.ClaimProtection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChuteBlockEntity.class)
public abstract class ChuteBlockEntityMixin {
    @Inject(method = "grabCapability", at = @At("RETURN"), cancellable = true, remap = false)
    private void foundation$guardClaims(Direction side, CallbackInfoReturnable<IItemHandler> cir) {
        BlockEntity self = (BlockEntity) (Object) this;
        if (cir.getReturnValue() != null && self.getLevel() != null && ClaimProtection.crossesContainer(self.getLevel(), self.getBlockPos(), self.getBlockPos().relative(side))) {
            cir.setReturnValue(null);
        }
    }
}
