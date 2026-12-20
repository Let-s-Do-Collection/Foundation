package net.satisfy.foundation.mixin.claim;

import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.BasePressurePlateBlock;
import net.minecraft.world.phys.AABB;
import net.satisfy.foundation.claim.ClaimProtection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(BasePressurePlateBlock.class)
public abstract class PressurePlateMixin {
    @ModifyArg(method = "getEntityCount", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;getEntitiesOfClass(Ljava/lang/Class;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;)Ljava/util/List;"), index = 2)
    private static Predicate<? super Entity> foundation$ignoreForeignProjectiles(Class<? extends Entity> type, AABB box, Predicate<? super Entity> filter) {
        BlockPos pos = BlockPos.containing(box.getCenter());
        return entity -> filter.test(entity) && !ClaimProtection.projectileDenied(entity.level(), pos, entity);
    }
}
