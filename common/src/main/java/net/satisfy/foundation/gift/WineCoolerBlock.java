package net.satisfy.foundation.gift;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.registry.FoundationParticles;
import net.satisfy.foundation.registry.FoundationTags;
import org.jetbrains.annotations.NotNull;

public class WineCoolerBlock extends GiftDecorationBlock {
    public static final BooleanProperty ICE = BooleanProperty.create("ice");

    public WineCoolerBlock(Properties properties) {
        super(properties, Block.box(4, 0, 4, 12, 10, 12));
        this.registerDefaultState(this.defaultBlockState().setValue(ICE, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(ICE);
    }

    @Override
    public @NotNull BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new WineCoolerBlockEntity(pos, state);
    }

    @Override
    protected @NotNull ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        boolean ice = stack.is(FoundationTags.WINE_COOLER_ICE);
        boolean bottle = stack.is(FoundationTags.WINE_COOLER_BOTTLES) && stack.getItem() instanceof BlockItem;
        if (!ice && !bottle || !player.mayBuild() || !(level.getBlockEntity(pos) instanceof WineCoolerBlockEntity cooler)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (ice ? cooler.hasIce() : cooler.hasBottle()) {
            return ItemInteractionResult.CONSUME;
        }
        if (!level.isClientSide) {
            ItemStack added = stack.copyWithCount(1);
            stack.consume(1, player);
            if (ice) {
                cooler.setIce(added);
                level.setBlockAndUpdate(pos, state.setValue(ICE, true));
                play(level, pos, SoundEvents.GLASS_PLACE, 1.4F);
            } else {
                cooler.setBottle(added);
                play(level, pos, SoundEvents.BOTTLE_FILL, 1.0F);
            }
        }
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.getMainHandItem().isEmpty() || !player.mayBuild() || !(level.getBlockEntity(pos) instanceof WineCoolerBlockEntity cooler) || cooler.isEmpty()) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            ItemStack taken = cooler.takeBottle();
            if (taken.isEmpty()) {
                taken = cooler.takeIce();
                level.setBlockAndUpdate(pos, state.setValue(ICE, false));
                play(level, pos, SoundEvents.GLASS_HIT, 1.4F);
            } else {
                play(level, pos, SoundEvents.BOTTLE_EMPTY, 1.0F);
            }
            if (!player.getInventory().add(taken)) {
                player.drop(taken, false);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static void play(Level level, BlockPos pos, SoundEvent sound, float pitch) {
        level.playSound(null, pos, sound, SoundSource.BLOCKS, 0.8F, pitch);
    }

    @Override
    protected boolean emitsParticles() {
        return true;
    }

    @Override
    protected void emitParticles(Level level, BlockPos pos, BlockState state, RandomSource random) {
        if (!state.getValue(ICE)) {
            return;
        }
        if (random.nextInt(5) == 0) {
            double angle = random.nextDouble() * Math.PI * 2.0D;
            double x = Math.cos(angle);
            double z = Math.sin(angle);
            level.addParticle(FoundationParticles.COLD_MIST.get(), pos.getX() + 0.5D + x * 0.22D, pos.getY() + 0.66D, pos.getZ() + 0.5D + z * 0.22D, x * 0.016D, 0.0D, z * 0.016D);
        }
        if (random.nextInt(12) == 0) {
            level.addParticle(FoundationParticles.FROST_SPARKLE.get(), pos.getX() + 0.22D + random.nextDouble() * 0.56D, pos.getY() + 0.5D + random.nextDouble() * 0.3D, pos.getZ() + 0.22D + random.nextDouble() * 0.56D, 0.0D, 0.0D, 0.0D);
        }
    }
}
