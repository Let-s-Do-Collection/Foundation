package net.satisfy.foundation.gift;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.registry.FoundationSounds;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class ToyBrickItem extends GiftItem {
    public static final List<DyeColor> COLORS = List.of(DyeColor.RED, DyeColor.GREEN, DyeColor.YELLOW);

    public ToyBrickItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        Level level = context.getLevel();
        if (player == null || !player.mayBuild()) {
            return InteractionResult.PASS;
        }
        ItemStack stack = context.getItemInHand();
        BlockHitResult hit = new BlockHitResult(context.getClickLocation(), context.getClickedFace(), context.getClickedPos(), context.isInside());
        PlacedBrick brick = ToyBrickBlock.fit(level, player, stack.copyWithCount(1), hit, context.getHorizontalDirection(), player.isSecondaryUseActive());
        if (brick == null) {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide) {
            ToyBrickBlock.place(level, brick);
            level.playSound(null, BlockPos.containing(brick.bounds().getCenter()), FoundationSounds.TOY_BRICK_ATTACH.get(), SoundSource.BLOCKS, 0.8F, 0.9F + level.random.nextFloat() * 0.2F);
            stack.consume(1, player);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public @NotNull Component getName(ItemStack stack) {
        DyeColor color = stack.get(DataComponents.BASE_COLOR);
        Component name = super.getName(stack);
        return color == null ? name : Component.translatable("item.foundation.toy_brick.colored", Component.translatable("color.minecraft." + color.getName()), name);
    }
}
