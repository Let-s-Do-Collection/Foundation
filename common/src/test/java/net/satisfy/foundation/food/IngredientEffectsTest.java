package net.satisfy.foundation.food;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.mojang.datafixers.util.Pair;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class IngredientEffectsTest {
    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void readingEffectsLeavesTheIngredientAlone() {
        ItemStack flesh = new ItemStack(Items.ROTTEN_FLESH);
        assertTrue(IngredientEffects.getEffects(flesh).isEmpty());
        assertTrue(ItemStack.isSameItemSameComponents(new ItemStack(Items.ROTTEN_FLESH), flesh));
    }

    @Test
    void addingAnEffectKeepsTheBowl() {
        ItemStack stew = new ItemStack(Items.MUSHROOM_STEW);
        IngredientEffects.addEffect(stew, Pair.of(new MobEffectInstance(MobEffects.REGENERATION, 100), 1.0F));
        FoodProperties food = stew.get(DataComponents.FOOD);
        assertEquals(1, food.effects().size());
        assertTrue(food.usingConvertsTo().isPresent());
    }
}
