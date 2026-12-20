package net.satisfy.foundation.mixin.claim;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.decoration.BlockAttachedEntity;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.satisfy.foundation.claim.ClaimProtection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({VehicleEntity.class, BlockAttachedEntity.class, ItemFrame.class, ArmorStand.class})
public abstract class AttachedEntityHurtMixin {
    @Inject(method = "hurt", at = @At("HEAD"), cancellable = true)
    private void foundation$guardClaims(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (ClaimProtection.entityHurtDenied((Entity) (Object) this, source)) {
            cir.setReturnValue(false);
        }
    }
}
