package net.satisfy.foundation.neoforge.core.mixin.create;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.inventory.CapManipulationBehaviourBase;
import net.createmod.catnip.math.BlockFace;
import net.minecraft.world.level.Level;
import net.satisfy.foundation.claim.ClaimProtection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CapManipulationBehaviourBase.class)
public abstract class CapManipulationBehaviourBaseMixin {
    @Shadow(remap = false)
    protected Object targetCapability;

    @Shadow(remap = false)
    public abstract BlockFace getTarget();

    @Inject(method = "findNewCapability", at = @At("RETURN"), remap = false)
    private void foundation$guardClaims(CallbackInfo ci) {
        BlockEntityBehaviour self = (BlockEntityBehaviour) (Object) this;
        Level level = self.getWorld();
        if (targetCapability != null && level != null && ClaimProtection.crossesContainer(level, self.getPos(), getTarget().getOpposite().getPos())) {
            targetCapability = null;
        }
    }
}
