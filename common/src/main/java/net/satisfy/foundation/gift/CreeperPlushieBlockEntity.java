package net.satisfy.foundation.gift;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.foundation.registry.FoundationBlockEntities;

public class CreeperPlushieBlockEntity extends GiftBlockEntity {
    public static final int SQUEEZE = 1;
    public static final int PRANK = 2;
    public static final int SQUEEZE_TICKS = 10;
    public static final int PRANK_TICKS = 30;

    private int animation;
    private long start;

    public CreeperPlushieBlockEntity(BlockPos pos, BlockState state) {
        super(FoundationBlockEntities.CREEPER_PLUSHIE.get(), pos, state);
    }

    public float getProgress(int animation, float partialTick) {
        if (this.animation != animation || this.level == null) {
            return 0.0F;
        }
        float progress = (this.level.getGameTime() - this.start + partialTick) / (animation == PRANK ? PRANK_TICKS : SQUEEZE_TICKS);
        return progress >= 0.0F && progress < 1.0F ? progress : 0.0F;
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id != SQUEEZE && id != PRANK) {
            return super.triggerEvent(id, param);
        }
        if (this.level != null && this.level.isClientSide) {
            this.animation = id;
            this.start = this.level.getGameTime();
        }
        return true;
    }
}
