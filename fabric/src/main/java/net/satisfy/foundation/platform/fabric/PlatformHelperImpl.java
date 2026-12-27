package net.satisfy.foundation.platform.fabric;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.List;
import java.util.UUID;
import me.shedaniel.autoconfig.AutoConfig;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.satisfy.foundation.fabric.config.FoundationFabricConfig;
import net.satisfy.foundation.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

public class PlatformHelperImpl extends PlatformHelper {
    private static FoundationFabricConfig config() {
        return AutoConfig.getConfigHolder(FoundationFabricConfig.class).getConfig();
    }

    public static boolean enableImprovedTooltips() {
        return config().infoTooltips.enableImprovedTooltips;
    }

    public static boolean enableRarityColors() {
        return config().infoTooltips.enableRarityColors;
    }

    public static boolean showItemInfo() {
        return config().infoTooltips.showItemInfo;
    }

    public static boolean showArmorSetInfo() {
        return config().infoTooltips.showArmorSetInfo;
    }

    public static boolean enableAttributeIcons() {
        return config().infoTooltips.enableAttributeIcons;
    }

    public static boolean showBlockNotices() {
        return config().infoTooltips.showBlockNotices;
    }

    public static boolean showTutorials() {
        return config().infoTooltips.showTutorials;
    }

    public static boolean showWineCoolerInfo() {
        return config().infoTooltips.showWineCoolerInfo;
    }

    public static boolean showToyBrickInfo() {
        return config().infoTooltips.showToyBrickInfo;
    }

    public static boolean enableClaims() {
        return config().claims.enableClaims;
    }

    public static int claimMaxCount() {
        return config().claims.claimMaxCount;
    }

    public static int claimMaxChunks() {
        return config().claims.claimMaxChunks;
    }

    public static boolean claimProtectBlocks() {
        return config().claims.claimProtectBlocks;
    }

    public static boolean claimProtectInteractions() {
        return config().claims.claimProtectInteractions;
    }

    public static boolean claimProtectEntities() {
        return config().claims.claimProtectEntities;
    }

    public static boolean claimProtectExplosions() {
        return config().claims.claimProtectExplosions;
    }

    public static boolean claimAllowTeam() {
        return config().claims.claimAllowTeam;
    }

    public static int claimMaxFriends() {
        return config().claims.claimMaxFriends;
    }

    public static boolean claimProtectPvp() {
        return config().claims.claimProtectPvp;
    }

    public static boolean claimProtectMobGriefing() {
        return config().claims.claimProtectMobGriefing;
    }

    public static boolean claimProtectTeleports() {
        return config().claims.claimProtectTeleports;
    }

    public static int claimExpiryDays() {
        return config().claims.claimExpiryDays;
    }

    public static int claimMaxLoadedChunks() {
        return config().claims.claimMaxLoadedChunks;
    }

    public static boolean enableOfflineChunkLoading() {
        return config().claims.enableOfflineChunkLoading;
    }

    public static boolean enableAreaSharing() {
        return config().claims.enableAreaSharing;
    }

    public static List<String> claimDimensionBlacklist() {
        return config().claims.claimDimensionBlacklist;
    }

    public static List<String> claimDimensionWhitelist() {
        return config().claims.claimDimensionWhitelist;
    }

    public static boolean claimProtectPortals() {
        return config().claims.claimProtectPortals;
    }

    public static boolean enableNoWilderness() {
        return config().claims.enableNoWilderness;
    }

    public static List<String> noWildernessDimensions() {
        return config().claims.noWildernessDimensions;
    }

    public static int claimTeamMaxChunks() {
        return config().claims.claimTeamMaxChunks;
    }

    public static List<String> claimTrustedMachines() {
        return config().claims.claimTrustedMachines;
    }

    public static int claimMachineLogDays() {
        return config().claims.claimMachineLogDays;
    }

    public static int claimLoadedChunkExpiryDays() {
        return config().claims.claimLoadedChunkExpiryDays;
    }

    @Nullable
    private static Field claimField(String key) {
        try {
            Field field = FoundationFabricConfig.ClaimsSettings.class.getField(key);
            return Modifier.isStatic(field.getModifiers()) ? null : field;
        } catch (NoSuchFieldException exception) {
            return null;
        }
    }

    public static Object getClaimOption(String key) {
        Field field = claimField(key);
        try {
            return field == null ? null : field.get(config().claims);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException(exception);
        }
    }

    public static void setClaimOption(String key, Object value) {
        Field field = claimField(key);
        if (field == null) {
            return;
        }
        try {
            field.set(config().claims, value);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException(exception);
        }
    }

    public static void saveClaimOptions() {
        AutoConfig.getConfigHolder(FoundationFabricConfig.class).save();
    }

    public static boolean isFakePlayer(Player player) {
        return player instanceof net.fabricmc.fabric.api.entity.FakePlayer;
    }

    @Nullable
    public static UUID fakePlayerOwner(Player player) {
        return null;
    }

    public static int grantedLimit(ServerPlayer player, String key) {
        return FabricLoader.getInstance().isModLoaded("fabric-permissions-api-v0") ? FabricPermissions.limit(player, "foundation.claims." + key) : -1;
    }

    public static boolean enableDetailedTextures() {
        return config().misc.enableDetailedTextures;
    }
}
