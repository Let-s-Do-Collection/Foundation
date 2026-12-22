package net.satisfy.foundation.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;

final class DoubleBlocks {
    private DoubleBlocks() {
    }

    static void scheduleIfOrphaned(BlockState state, EnumProperty<DoubleBlockHalf> property, LevelAccessor level, BlockPos pos) {
        if (isOrphaned(state, property, level, pos)) {
            level.scheduleTick(pos, state.getBlock(), 1);
        }
    }

    static void removeIfOrphaned(BlockState state, EnumProperty<DoubleBlockHalf> property, ServerLevel level, BlockPos pos) {
        if (isOrphaned(state, property, level, pos)) {
            level.destroyBlock(pos, state.getValue(property) == DoubleBlockHalf.LOWER);
        }
    }

    private static boolean isOrphaned(BlockState state, EnumProperty<DoubleBlockHalf> property, BlockGetter level, BlockPos pos) {
        DoubleBlockHalf half = state.getValue(property);
        BlockState other = level.getBlockState(pos.relative(half == DoubleBlockHalf.LOWER ? Direction.UP : Direction.DOWN));
        return !other.is(state.getBlock()) || other.getValue(property) == half;
    }
}
