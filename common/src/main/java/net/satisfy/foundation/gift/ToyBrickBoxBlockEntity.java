package net.satisfy.foundation.gift;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.foundation.registry.FoundationBlockEntities;

public class ToyBrickBoxBlockEntity extends GiftBlockEntity {
    public static final int ANIMATE = 1;
    public static final int WIGGLE = 0;
    public static final int TIP = 1;
    public static final int PLOP = 2;
    public static final int SETTLE = 3;
    private static final int[] TICKS = {12, 14, 10, 14};

    private int animation;
    private long start = Long.MIN_VALUE;

    public ToyBrickBoxBlockEntity(BlockPos pos, BlockState state) {
        super(FoundationBlockEntities.TOY_BRICK_BOX.get(), pos, state);
    }

    public static int takeAnimation(RandomSource random) {
        return random.nextBoolean() ? WIGGLE : TIP;
    }

    public static int insertAnimation(RandomSource random) {
        return random.nextBoolean() ? PLOP : SETTLE;
    }

    public int getAnimation() {
        return this.animation;
    }

    public float getProgress(float partialTick) {
        if (this.level == null) {
            return 0.0F;
        }
        float progress = (this.level.getGameTime() - this.start + partialTick) / TICKS[this.animation];
        return progress >= 0.0F && progress < 1.0F ? progress : 0.0F;
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id != ANIMATE) {
            return super.triggerEvent(id, param);
        }
        if (this.level != null && this.level.isClientSide) {
            this.animation = param >= 0 && param < TICKS.length ? param : WIGGLE;
            this.start = this.level.getGameTime();
        }
        return true;
    }
}
