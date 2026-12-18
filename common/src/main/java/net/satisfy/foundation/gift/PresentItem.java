package net.satisfy.foundation.gift;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.satisfy.foundation.registry.FoundationItems;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class PresentItem extends GiftItem {
    public PresentItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel server)) {
            return InteractionResultHolder.success(stack);
        }
        GiftSeal seal = stack.get(FoundationItems.GIFT_SEAL.get());
        if (seal == null || !GiftSeal.isEarned(stack)) {
            return InteractionResultHolder.fail(stack);
        }
        Season season = Season.byName(GiftCodes.season(seal.code()));
        stack.shrink(1);
        for (ItemStack content : season.unpack(seal)) {
            if (!player.getInventory().add(content)) {
                player.drop(content, false);
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 0.5F, 1.4F);
        server.sendParticles(ParticleTypes.FIREWORK, player.getX(), player.getY(0.8D), player.getZ(), 24, 0.3D, 0.3D, 0.3D, 0.08D);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("tooltip.foundation.gift.open").withStyle(ChatFormatting.GRAY));
    }
}
