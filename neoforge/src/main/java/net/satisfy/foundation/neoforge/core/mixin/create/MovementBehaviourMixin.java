package net.satisfy.foundation.neoforge.core.mixin.create;

import com.simibubi.create.content.contraptions.actors.harvester.HarvesterMovementBehaviour;
import com.simibubi.create.content.contraptions.actors.plough.PloughMovementBehaviour;
import com.simibubi.create.content.contraptions.actors.roller.RollerMovementBehaviour;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.behaviour.dispenser.DropperMovementBehaviour;
import com.simibubi.create.content.kinetics.base.BlockBreakingMovementBehaviour;
import com.simibubi.create.content.kinetics.deployer.DeployerMovementBehaviour;
import com.simibubi.create.content.kinetics.saw.SawMovementBehaviour;
import net.minecraft.core.BlockPos;
import net.satisfy.foundation.claim.ClaimProtection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({BlockBreakingMovementBehaviour.class, SawMovementBehaviour.class, RollerMovementBehaviour.class, PloughMovementBehaviour.class, HarvesterMovementBehaviour.class, DeployerMovementBehaviour.class, DropperMovementBehaviour.class})
public abstract class MovementBehaviourMixin {
    @Inject(method = "visitNewPosition", at = @At("HEAD"), cancellable = true, remap = false)
    private void foundation$guardClaims(MovementContext context, BlockPos pos, CallbackInfo ci) {
        if (context.contraption != null && ClaimProtection.crosses(context.world, context.contraption.anchor, pos)) {
            ci.cancel();
        }
    }
}
