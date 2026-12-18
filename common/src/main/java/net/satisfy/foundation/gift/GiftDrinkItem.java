package net.satisfy.foundation.gift;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.satisfy.foundation.food.EffectDrinkItem;

import java.util.List;

public class GiftDrinkItem extends EffectDrinkItem {
    public GiftDrinkItem(Properties properties, boolean returnBottle) {
        super(properties, 0, returnBottle);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        GiftSeal.dissolveUnlessEarned(stack, level, entity);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        GiftSeal.appendTooltip(stack, tooltip);
    }
}
