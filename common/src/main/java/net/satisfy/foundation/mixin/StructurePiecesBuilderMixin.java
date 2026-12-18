package net.satisfy.foundation.mixin;

import net.minecraft.world.level.levelgen.structure.StructurePiece;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.satisfy.foundation.village.VillageBuildings;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(StructurePiecesBuilder.class)
public abstract class StructurePiecesBuilderMixin {
    @Shadow
    @Final
    private List<StructurePiece> pieces;

    @Inject(method = "addPiece", at = @At("HEAD"), cancellable = true)
    private void foundation$limitVillageBuildings(StructurePiece piece, CallbackInfo ci) {
        if (VillageBuildings.isFull(piece, pieces)) {
            ci.cancel();
        }
    }
}
