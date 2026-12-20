package net.satisfy.foundation.mixin.claim;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.entity.projectile.ThrownEnderpearl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.phys.HitResult;
import net.satisfy.foundation.claim.ClaimProtection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ThrownEnderpearl.class)
public abstract class ThrownEnderpearlMixin extends ThrowableItemProjectile {
    private ThrownEnderpearlMixin(EntityType<? extends ThrowableItemProjectile> type, Level level) {
        super(type, level);
    }

    @Inject(method = "onHit", at = @At("HEAD"), cancellable = true)
    private void foundation$guardClaims(HitResult result, CallbackInfo ci) {
        if (!level().isClientSide() && getOwner() instanceof Player player && ClaimProtection.teleportDenied(player, result.getLocation().x, result.getLocation().z)) {
            if (!player.getAbilities().instabuild && !player.getInventory().add(new ItemStack(Items.ENDER_PEARL))) {
                player.drop(new ItemStack(Items.ENDER_PEARL), false);
            }
            discard();
            ci.cancel();
        }
    }
}
