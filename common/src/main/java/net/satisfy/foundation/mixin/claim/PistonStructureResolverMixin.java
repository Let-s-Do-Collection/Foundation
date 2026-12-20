package net.satisfy.foundation.mixin.claim;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.piston.PistonStructureResolver;
import net.satisfy.foundation.claim.ClaimProtection;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PistonStructureResolver.class)
public abstract class PistonStructureResolverMixin {
    @Shadow
    @Final
    private Level level;
    @Shadow
    @Final
    private BlockPos pistonPos;
    @Shadow
    @Final
    private BlockPos startPos;
    @Shadow
    @Final
    private Direction pushDirection;
    @Shadow
    @Final
    private List<BlockPos> toPush;
    @Shadow
    @Final
    private List<BlockPos> toDestroy;

    @Inject(method = "resolve", at = @At("RETURN"), cancellable = true)
    private void foundation$guardClaims(CallbackInfoReturnable<Boolean> cir) {
        if (!cir.getReturnValue()) {
            return;
        }
        if (ClaimProtection.crosses(level, pistonPos, startPos)) {
            cir.setReturnValue(false);
            return;
        }
        for (BlockPos pos : toPush) {
            if (ClaimProtection.crosses(level, pistonPos, pos) || ClaimProtection.crosses(level, pistonPos, pos.relative(pushDirection))) {
                cir.setReturnValue(false);
                return;
            }
        }
        for (BlockPos pos : toDestroy) {
            if (ClaimProtection.crosses(level, pistonPos, pos)) {
                cir.setReturnValue(false);
                return;
            }
        }
    }
}
