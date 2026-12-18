package net.satisfy.foundation.gift;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satisfy.foundation.registry.FoundationBlocks;
import net.satisfy.foundation.registry.FoundationSounds;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ToyBrickBlock extends Block implements EntityBlock {
    public static final EnumProperty<DyeColor> COLOR = EnumProperty.create("color", DyeColor.class, ToyBrickItem.COLORS);
    private static final float DAMAGE = 1.0F;
    private static final double HOP = 0.32D;
    private static final double NUDGE = 0.01D;

    public ToyBrickBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(COLOR, DyeColor.RED));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(COLOR);
    }

    @Override
    public @NotNull BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ToyBrickBlockEntity(pos, state);
    }

    @Override
    protected @NotNull RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return level.getBlockEntity(pos) instanceof ToyBrickBlockEntity bricks ? bricks.getShape() : Shapes.empty();
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty() || !player.mayBuild()) {
            return InteractionResult.PASS;
        }
        PlacedBrick brick = target(level, hit);
        if (brick == null) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            detach(level, brick);
            ItemStack stack = brick.stack().copy();
            if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
            level.playSound(null, pos, FoundationSounds.TOY_BRICK_DETACH.get(), SoundSource.BLOCKS, 0.8F, 0.9F + level.random.nextFloat() * 0.2F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected @NotNull List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof ToyBrickBlockEntity bricks ? bricks.copyStacks() : List.of();
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!level.isClientSide && !state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof ToyBrickBlockEntity bricks) {
            for (PlacedBrick brick : List.copyOf(bricks.getBricks())) {
                for (BlockPos other : brick.blocks()) {
                    if (!other.equals(pos)) {
                        removeFrom(level, other, brick.id());
                    }
                }
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (!level.isClientSide && entity instanceof LivingEntity living && !living.isSteppingCarefully() && living.getItemBySlot(EquipmentSlot.FEET).isEmpty()) {
            if (living instanceof Player player) {
                hurt(level, player);
            } else if (living instanceof Enemy && living instanceof Mob mob && !mob.isNoAi()) {
                hop(mob);
                mob.playAmbientSound();
            }
        }
        super.stepOn(level, pos, state, entity);
    }

    @Nullable
    public static PlacedBrick target(Level level, BlockHitResult hit) {
        Vec3 point = hit.getLocation().subtract(Vec3.atLowerCornerOf(hit.getDirection().getNormal()).scale(NUDGE));
        int cellX = Mth.floor(point.x * PlacedBrick.CELLS);
        int cellY = Mth.floor(point.y * PlacedBrick.CELLS);
        int cellZ = Mth.floor(point.z * PlacedBrick.CELLS);
        return level.getBlockEntity(PlacedBrick.blockOf(cellX, cellY, cellZ)) instanceof ToyBrickBlockEntity bricks ? bricks.brickAt(cellX, cellY, cellZ) : null;
    }

    @Nullable
    public static PlacedBrick fit(Level level, Player player, ItemStack stack, BlockHitResult hit, Direction facing, boolean rotated) {
        Direction face = hit.getDirection();
        Vec3 point = hit.getLocation().add(Vec3.atLowerCornerOf(face.getNormal()).scale(NUDGE)).scale(PlacedBrick.CELLS);
        int cellY = Mth.floor(point.y);
        boolean alongX = (facing.getAxis() == Direction.Axis.X) != rotated;
        for (int originX : origins(face, Direction.Axis.X, point.x)) {
            for (int originZ : origins(face, Direction.Axis.Z, point.z)) {
                PlacedBrick brick = new PlacedBrick(level.random.nextInt(), stack, alongX, originX, cellY, originZ);
                if (fits(level, player, brick)) {
                    return brick;
                }
            }
        }
        return null;
    }

    private static int[] origins(Direction face, Direction.Axis axis, double coordinate) {
        int cell = Mth.floor(coordinate);
        int preferred;
        if (face.getAxis() == axis) {
            preferred = face.getAxisDirection() == Direction.AxisDirection.POSITIVE ? cell : cell - PlacedBrick.LENGTH + 1;
        } else {
            preferred = coordinate - cell >= 0.5D ? cell : cell - 1;
        }
        return new int[]{preferred, preferred == cell ? cell - 1 : cell};
    }

    private static boolean fits(Level level, Player player, PlacedBrick brick) {
        for (BlockPos pos : brick.blocks()) {
            if (!level.getWorldBorder().isWithinBounds(pos) || level.isOutsideBuildHeight(pos) || !level.mayInteract(player, pos)) {
                return false;
            }
            BlockState state = level.getBlockState(pos);
            if (state.is(FoundationBlocks.TOY_BRICK.get())) {
                if (!(level.getBlockEntity(pos) instanceof ToyBrickBlockEntity bricks) || (brick.mask(pos) & bricks.occupiedMask()) != 0L) {
                    return false;
                }
            } else if (!state.canBeReplaced() || !state.getFluidState().isEmpty()) {
                return false;
            }
        }
        return level.isUnobstructed(null, Shapes.create(brick.bounds()));
    }

    public static void place(Level level, PlacedBrick brick) {
        BlockState state = FoundationBlocks.TOY_BRICK.get().defaultBlockState();
        for (BlockPos pos : brick.blocks()) {
            if (!level.getBlockState(pos).is(state.getBlock())) {
                level.setBlock(pos, state, Block.UPDATE_ALL);
            }
            if (level.getBlockEntity(pos) instanceof ToyBrickBlockEntity bricks) {
                bricks.add(brick);
            }
        }
    }

    public static void detach(Level level, PlacedBrick brick) {
        for (BlockPos pos : brick.blocks()) {
            removeFrom(level, pos, brick.id());
        }
    }

    private static void removeFrom(Level level, BlockPos pos, int id) {
        if (level.getBlockEntity(pos) instanceof ToyBrickBlockEntity bricks && bricks.remove(id) && bricks.isEmpty()) {
            level.removeBlock(pos, false);
        }
    }

    private static void hurt(Level level, Player player) {
        boolean safe = player.getHealth() > DAMAGE;
        if (safe && player.hurt(level.damageSources().generic(), DAMAGE)) {
            hop(player);
        }
    }

    private static void hop(LivingEntity entity) {
        Vec3 motion = entity.getDeltaMovement();
        entity.setDeltaMovement(motion.x, HOP, motion.z);
        entity.hurtMarked = true;
    }
}
