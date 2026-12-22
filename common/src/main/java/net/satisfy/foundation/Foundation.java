package net.satisfy.foundation;

import net.satisfy.foundation.recipe.GrandmothersRecipeBookItem;
import net.satisfy.foundation.claim.Claims;
import net.satisfy.foundation.overlay.BlockNotice;
import net.minecraft.resources.ResourceLocation;
import net.satisfy.foundation.gift.RedeemCommand;
import net.satisfy.foundation.overlay.BlockInfoSync;
import net.satisfy.foundation.overlay.EntityInfoSync;
import net.satisfy.foundation.poi.BedPoi;
import net.satisfy.foundation.registry.FoundationBlockEntities;
import net.satisfy.foundation.registry.FoundationBlocks;
import net.satisfy.foundation.registry.FoundationEntities;
import net.satisfy.foundation.registry.FoundationItems;
import net.satisfy.foundation.registry.FoundationParticles;
import net.satisfy.foundation.registry.FoundationSounds;
import net.satisfy.foundation.recipe.RecipeUnlockSync;
import net.satisfy.foundation.recipe.book.PlaceRecipePacket;
import net.satisfy.foundation.text.SetTextPacket;
import net.satisfy.foundation.village.VillageBuildings;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entry point of the Foundation lib.
 * Holds the mod id and kicks off all the common registries + packets.
 */
public class Foundation {
    public static final String MOD_ID = "foundation";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    /** Call this once from the loader specific init. Registers particles, entities and the network stuff. */
    public static void init() {
        FoundationParticles.init();
        FoundationSounds.init();
        FoundationEntities.init();
        FoundationBlocks.init();
        FoundationBlockEntities.init();
        FoundationItems.init();
        BlockInfoSync.init();
        EntityInfoSync.init();
        BlockNotice.init();
        SetTextPacket.init();
        RecipeUnlockSync.init();
        GrandmothersRecipeBookItem.init();
        PlaceRecipePacket.init();
        RedeemCommand.init();
        BedPoi.init();
        VillageBuildings.init();
        Claims.init();
    }

    /** Shortcut for {@code foundation:<path>}, saves some typing. */
    public static ResourceLocation identifier(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
