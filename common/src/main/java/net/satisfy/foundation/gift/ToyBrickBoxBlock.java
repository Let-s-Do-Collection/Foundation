package net.satisfy.foundation.gift;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.registry.FoundationItems;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.satisfy.foundation.overlay.BlockNotice;
import net.satisfy.foundation.registry.FoundationSounds;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Objects;

public class ToyBrickBoxBlock extends GiftDecorationBlock {
    public static final int MAX_BRICKS = 8;
    public static final IntegerProperty BRICKS = IntegerProperty.create("bricks", 0, MAX_BRICKS);
    private static final VoxelShape SHAPE_Z = Block.box(3, 0, 2, 13, 10, 14);
    private static final VoxelShape SHAPE_X = Block.box(2, 0, 3, 14, 10, 13);

    public ToyBrickBoxBlock(Properties properties) {
        super(properties, Shapes.block());
        this.registerDefaultState(this.defaultBlockState().setValue(BRICKS, MAX_BRICKS));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(BRICKS);
    }

    @Override
    public @NotNull BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new ToyBrickBoxBlockEntity(pos, state);
    }

    @Override
    protected @NotNull RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected @NotNull VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(FACING).getAxis() == Direction.Axis.X ? SHAPE_X : SHAPE_Z;
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        super.triggerEvent(state, level, pos, id, param);
        BlockEntity entity = level.getBlockEntity(pos);
        return entity != null && entity.triggerEvent(id, param);
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        int bricks = state.getValue(BRICKS);
        if (!player.getMainHandItem().isEmpty() || bricks == 0 || !player.mayBuild()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            ItemStack brick = randomBrick(level, level.getBlockEntity(pos) instanceof GiftBlockEntity gift ? gift.copyStacks() : List.of());
            level.setBlock(pos, state.setValue(BRICKS, bricks - 1), Block.UPDATE_ALL);
            level.blockEvent(pos, this, ToyBrickBoxBlockEntity.ANIMATE, ToyBrickBoxBlockEntity.takeAnimation(level.random));
            if (!player.getInventory().add(brick)) {
                player.drop(brick, false);
            }
            if (bricks == MAX_BRICKS) {
                level.playSound(null, pos, FoundationSounds.TOY_BRICK_BOX_OPEN.get(), SoundSource.BLOCKS, 1.0F, 0.9F + level.random.nextFloat() * 0.2F);
            }
            level.playSound(null, pos, FoundationSounds.TOY_BRICK_BOX_RATTLE.get(), SoundSource.BLOCKS, 0.8F, 0.9F + level.random.nextFloat() * 0.2F);
            if (player instanceof ServerPlayer serverPlayer) {
                BlockNotice.send(serverPlayer, pos, Component.translatable("notice.foundation.toy_brick_box.left", bricks - 1, MAX_BRICKS));
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        int bricks = state.getValue(BRICKS);
        if (!(stack.getItem() instanceof ToyBrickItem) || bricks >= MAX_BRICKS || !player.mayBuild()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (!level.isClientSide) {
            level.setBlock(pos, state.setValue(BRICKS, bricks + 1), Block.UPDATE_ALL);
            stack.consume(1, player);
            level.blockEvent(pos, this, ToyBrickBoxBlockEntity.ANIMATE, ToyBrickBoxBlockEntity.insertAnimation(level.random));
            level.playSound(null, pos, FoundationSounds.TOY_BRICK_BOX_INSERT.get(), SoundSource.BLOCKS, 0.8F, 0.9F + level.random.nextFloat() * 0.2F);
            if (player instanceof ServerPlayer serverPlayer) {
                BlockNotice.send(serverPlayer, pos, Component.translatable("notice.foundation.toy_brick_box.left", bricks + 1, MAX_BRICKS));
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected @NotNull List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return super.getDrops(state, params).stream().map(stack -> {
            ItemStack box = stack.copy();
            box.set(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY.with(BRICKS, state.getValue(BRICKS)));
            return box;
        }).toList();
    }

    private static ItemStack randomBrick(Level level, List<ItemStack> box) {
        ItemStack brick = new ItemStack(FoundationItems.TOY_BRICK.get());
        brick.set(DataComponents.BASE_COLOR, ToyBrickItem.COLORS.get(level.random.nextInt(ToyBrickItem.COLORS.size())));
        box.stream().map(stack -> stack.get(FoundationItems.GIFT_SEAL.get())).filter(Objects::nonNull).findFirst().ifPresent(seal -> brick.set(FoundationItems.GIFT_SEAL.get(), seal));
        return brick;
    }
}
