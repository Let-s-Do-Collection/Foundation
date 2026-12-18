package net.satisfy.foundation.gift;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

import java.util.List;

public class GiftBlockItem extends BlockItem {
    public GiftBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        GiftSeal.dissolveUnlessEarned(stack, level, entity);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        DyeColor color = stack.get(DataComponents.BASE_COLOR);
        if (color != null) {
            tooltip.add(Component.translatable("color.minecraft." + color.getName()).withStyle(ChatFormatting.GRAY));
        }
        GiftSeal.appendTooltip(stack, tooltip);
    }
}
