package net.satisfy.foundation.gift;

import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satisfy.foundation.util.ShapeUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.Map;

public class CreeperPlushieBlock extends GiftDecorationBlock {
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final int PRANK_RARITY = 10;
    private static final DyeColor[] CONFETTI = {DyeColor.RED, DyeColor.YELLOW, DyeColor.LIME, DyeColor.LIGHT_BLUE, DyeColor.PINK};

    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;

    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(2, 0, 4, 6, 4, 8),
            Block.box(10, 0, 4, 14, 4, 8),
            Block.box(4, 1, 6, 12, 9, 10),
            Block.box(4, 9, 4, 12, 17, 12),
            Block.box(4, 17, 4, 13, 19, 13),
            Block.box(5, 19, 5, 12, 21, 12),
            Block.box(7, 21, 7, 10, 22, 10));
    private static final Map<Direction, VoxelShape> LOWER_SHAPES = rotated(Shapes.join(SHAPE, Shapes.block(), BooleanOp.AND));
    private static final Map<Direction, VoxelShape> UPPER_SHAPES = rotated(Shapes.join(SHAPE.move(0, -1, 0), Shapes.block(), BooleanOp.AND));

    public CreeperPlushieBlock(Properties properties) {
        super(properties, SHAPE);
        this.registerDefaultState(this.defaultBlockState().setValue(POWERED, false).setValue(HALF, DoubleBlockHalf.LOWER));
    }

    private static Map<Direction, VoxelShape> rotated(VoxelShape shape) {
        return Util.make(new EnumMap<>(Direction.class), map -> {
            for (Direction direction : Direction.Plane.HORIZONTAL) {
                map.put(direction, ShapeUtil.rotateShape(Direction.NORTH, direction, shape).optimize());
            }
        });
    }

    private static boolean isLower(BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER;
    }

    private static BlockPos base(BlockState state, BlockPos pos) {
        return isLower(state) ? pos : pos.below();
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return (isLower(state) ? LOWER_SHAPES : UPPER_SHAPES).get(state.getValue(FACING));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(POWERED, HALF);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        if (pos.getY() >= level.getMaxBuildHeight() - 1 || !level.getBlockState(pos.above()).canBeReplaced(context)) {
            return null;
        }
        BlockState state = super.getStateForPlacement(context);
        return state == null ? null : state.setValue(HALF, DoubleBlockHalf.LOWER).setValue(POWERED, level.hasNeighborSignal(pos) || level.hasNeighborSignal(pos.above()));
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
        super.setPlacedBy(level, pos, state, placer, stack);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (isLower(state)) {
            return super.canSurvive(state, level, pos);
        }
        BlockState below = level.getBlockState(pos.below());
        return below.is(this) && isLower(below);
    }

    @Override
    protected @NotNull BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        boolean lower = isLower(state);
        if (direction == (lower ? Direction.UP : Direction.DOWN)) {
            return neighbor.is(this) && isLower(neighbor) != lower ? state : Blocks.AIR.defaultBlockState();
        }
        return lower ? super.updateShape(state, direction, neighbor, level, pos, neighborPos) : state;
    }

    @Override
    public @NotNull BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && !isLower(state)) {
            BlockPos below = pos.below();
            BlockState lower = level.getBlockState(below);
            if (lower.is(this) && isLower(lower)) {
                level.destroyBlock(below, !player.isCreative(), player);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isLower(state) ? new CreeperPlushieBlockEntity(pos, state) : null;
    }

    @Override
    protected @NotNull RenderShape getRenderShape(BlockState state) {
        return isLower(state) ? RenderShape.ENTITYBLOCK_ANIMATED : RenderShape.INVISIBLE;
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos clicked, Player player, BlockHitResult hit) {
        BlockPos pos = base(state, clicked);
        if (!level.isClientSide && !this.isPranking(level, pos)) {
            if (level.random.nextInt(PRANK_RARITY) == 0) {
                this.prank(level, pos);
            } else {
                play(level, pos, SoundEvents.CREEPER_HURT, 0.5F, 1.8F);
                level.blockEvent(pos, this, CreeperPlushieBlockEntity.SQUEEZE, 0);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void neighborChanged(BlockState changed, Level level, BlockPos clicked, Block neighbor, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(changed, level, clicked, neighbor, neighborPos, movedByPiston);
        BlockPos pos = base(changed, clicked);
        BlockState state = level.getBlockState(pos);
        if (!state.is(this)) {
            return;
        }
        boolean powered = level.hasNeighborSignal(pos) || level.hasNeighborSignal(pos.above());
        if (!level.isClientSide && powered != state.getValue(POWERED)) {
            level.setBlock(pos, state.setValue(POWERED, powered), Block.UPDATE_CLIENTS);
            if (powered && !this.isPranking(level, pos)) {
                this.prank(level, pos);
            }
        }
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        BlockEntity entity = level.getBlockEntity(pos);
        return entity != null && entity.triggerEvent(id, param);
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        Vec3 center = pos.getCenter().add(0.0D, 0.2D, 0.0D);
        play(level, pos, SoundEvents.FIREWORK_ROCKET_BLAST, 1.0F, 1.2F);
        play(level, pos, SoundEvents.CREEPER_HURT, 0.5F, 1.8F);
        level.sendParticles(ParticleTypes.POOF, center.x, center.y, center.z, 12, 0.2D, 0.2D, 0.2D, 0.05D);
        level.sendParticles(ParticleTypes.SNOWFLAKE, center.x, center.y, center.z, 40, 0.3D, 0.3D, 0.3D, 0.12D);
        for (DyeColor color : CONFETTI) {
            level.sendParticles(new DustParticleOptions(Vec3.fromRGB24(color.getTextureDiffuseColor()).toVector3f(), 1.0F), center.x, center.y + 0.3D, center.z, 10, 0.6D, 0.5D, 0.6D, 0.0D);
        }
        level.blockEvent(pos, this, CreeperPlushieBlockEntity.SQUEEZE, 0);
    }

    private boolean isPranking(Level level, BlockPos pos) {
        return level.getBlockTicks().hasScheduledTick(pos, this);
    }

    private void prank(Level level, BlockPos pos) {
        play(level, pos, SoundEvents.CREEPER_PRIMED, 1.0F, 0.5F);
        level.blockEvent(pos, this, CreeperPlushieBlockEntity.PRANK, 0);
        level.scheduleTick(pos, this, CreeperPlushieBlockEntity.PRANK_TICKS);
    }

    private static void play(Level level, BlockPos pos, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, pos, sound, SoundSource.BLOCKS, volume, pitch);
    }
}
