package net.satisfy.foundation.neoforge.core.mixin.create;

import com.simibubi.create.content.kinetics.mechanicalArm.ArmBlockEntity;
import com.simibubi.create.content.kinetics.mechanicalArm.ArmInteractionPoint;
import java.util.List;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.satisfy.foundation.claim.ClaimProtection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ArmBlockEntity.class)
public abstract class ArmBlockEntityMixin {
    @Shadow(remap = false)
    List<ArmInteractionPoint> inputs;
    @Shadow(remap = false)
    List<ArmInteractionPoint> outputs;

    @Inject(method = "initInteractionPoints", at = @At("RETURN"), remap = false)
    private void foundation$guardClaims(CallbackInfo ci) {
        BlockEntity self = (BlockEntity) (Object) this;
        if (self.getLevel() == null) {
            return;
        }
        inputs.removeIf(point -> ClaimProtection.crossesContainer(self.getLevel(), self.getBlockPos(), point.getPos()));
        outputs.removeIf(point -> ClaimProtection.crossesContainer(self.getLevel(), self.getBlockPos(), point.getPos()));
    }
}
