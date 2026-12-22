package net.satisfy.foundation.recipe;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

class RecipeUnlockSavedDataTest {
    private static final UUID PLAYER = new UUID(1L, 2L);
    private static final ResourceLocation STEW = ResourceLocation.parse("farm_and_charm:stew");
    private static final ResourceLocation BREAD = ResourceLocation.parse("bakery:bread");

    @Test
    void factoryRestoresSavedRecipes() {
        RecipeUnlockSavedData data = new RecipeUnlockSavedData();
        data.setPlayerRecipes(PLAYER, new HashSet<>(Set.of(STEW, BREAD)));
        CompoundTag tag = data.save(new CompoundTag(), null);
        RecipeUnlockSavedData loaded = RecipeUnlockSavedData.factory().deserializer().apply(tag, null);
        assertEquals(Set.of(STEW, BREAD), loaded.getPlayerRecipes(PLAYER));
    }

    @Test
    void otherDimensionsAreMerged() {
        RecipeUnlockSavedData overworld = new RecipeUnlockSavedData();
        overworld.setPlayerRecipes(PLAYER, new HashSet<>(Set.of(STEW)));
        RecipeUnlockSavedData nether = new RecipeUnlockSavedData();
        nether.setPlayerRecipes(PLAYER, new HashSet<>(Set.of(BREAD)));
        nether.moveInto(overworld);
        assertEquals(Set.of(STEW, BREAD), overworld.getPlayerRecipes(PLAYER));
        assertTrue(nether.getPlayerRecipes(PLAYER).isEmpty());
    }
}
