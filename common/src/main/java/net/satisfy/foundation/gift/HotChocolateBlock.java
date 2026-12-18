package net.satisfy.foundation.gift;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.satisfy.foundation.registry.FoundationParticles;

public class HotChocolateBlock extends GiftDecorationBlock {
    public HotChocolateBlock(Properties properties) {
        super(properties, Shapes.or(Block.box(5, 0, 5, 11, 1, 11), Block.box(6, 1, 6, 10, 5, 10)));
    }

    @Override
    protected boolean emitsParticles() {
        return true;
    }

    @Override
    protected void emitParticles(Level level, BlockPos pos, BlockState state, RandomSource random) {
        if (random.nextInt(7) == 0) {
            level.addParticle(FoundationParticles.MUG_STEAM.get(), pos.getX() + 0.5D + (random.nextDouble() - 0.5D) * 0.12D, pos.getY() + 0.34D, pos.getZ() + 0.5D + (random.nextDouble() - 0.5D) * 0.12D, 0.0D, 0.0D, 0.0D);
        }
    }
}
