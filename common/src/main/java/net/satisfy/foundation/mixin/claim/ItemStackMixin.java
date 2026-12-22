package net.satisfy.foundation.mixin.claim;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.satisfy.foundation.claim.ClaimProtection;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Inject(method = "useOn", at = @At("HEAD"), cancellable = true)
    private void foundation$guardClaims(UseOnContext context, CallbackInfoReturnable<InteractionResult> cir) {
        if (ClaimProtection.placeDenied(context)) {
            if (context.getPlayer() instanceof ServerPlayer player) {
                player.containerMenu.sendAllDataToRemote();
            }
            cir.setReturnValue(InteractionResult.FAIL);
        }
    }
}
