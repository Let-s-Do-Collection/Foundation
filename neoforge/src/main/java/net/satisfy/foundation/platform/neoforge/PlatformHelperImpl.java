package net.satisfy.foundation.platform.neoforge;

import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.fml.ModList;
import net.satisfy.foundation.neoforge.NeoForgePermissions;
import net.satisfy.foundation.neoforge.compat.create.CreateCompat;
import net.satisfy.foundation.neoforge.config.FoundationNeoForgeConfig;
import net.satisfy.foundation.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

public class PlatformHelperImpl extends PlatformHelper {
    public static boolean enableImprovedTooltips() {
        return FoundationNeoForgeConfig.enableImprovedTooltips;
    }

    public static boolean enableRarityColors() {
        return FoundationNeoForgeConfig.enableRarityColors;
    }

    public static boolean showItemInfo() {
        return FoundationNeoForgeConfig.showItemInfo;
    }

    public static boolean showArmorSetInfo() {
        return FoundationNeoForgeConfig.showArmorSetInfo;
    }

    public static boolean enableAttributeIcons() {
        return FoundationNeoForgeConfig.enableAttributeIcons;
    }

    public static boolean showBlockNotices() {
        return FoundationNeoForgeConfig.showBlockNotices;
    }

    public static boolean showTutorials() {
        return FoundationNeoForgeConfig.showTutorials;
    }

    public static boolean showWineCoolerInfo() {
        return FoundationNeoForgeConfig.showWineCoolerInfo;
    }

    public static boolean showToyBrickInfo() {
        return FoundationNeoForgeConfig.showToyBrickInfo;
    }

    public static boolean enableClaims() {
        return FoundationNeoForgeConfig.enableClaims;
    }

    public static int claimMaxCount() {
        return FoundationNeoForgeConfig.claimMaxCount;
    }

    public static int claimMaxChunks() {
        return FoundationNeoForgeConfig.claimMaxChunks;
    }

    public static boolean claimProtectBlocks() {
        return FoundationNeoForgeConfig.claimProtectBlocks;
    }

    public static boolean claimProtectInteractions() {
        return FoundationNeoForgeConfig.claimProtectInteractions;
    }

    public static boolean claimProtectEntities() {
        return FoundationNeoForgeConfig.claimProtectEntities;
    }

    public static boolean claimProtectExplosions() {
        return FoundationNeoForgeConfig.claimProtectExplosions;
    }

    public static boolean claimAllowTeam() {
        return FoundationNeoForgeConfig.claimAllowTeam;
    }

    public static int claimMaxFriends() {
        return FoundationNeoForgeConfig.claimMaxFriends;
    }

    public static boolean claimProtectPvp() {
        return FoundationNeoForgeConfig.claimProtectPvp;
    }

    public static boolean claimProtectMobGriefing() {
        return FoundationNeoForgeConfig.claimProtectMobGriefing;
    }

    public static boolean claimProtectTeleports() {
        return FoundationNeoForgeConfig.claimProtectTeleports;
    }

    public static int claimExpiryDays() {
        return FoundationNeoForgeConfig.claimExpiryDays;
    }

    public static int claimMaxLoadedChunks() {
        return FoundationNeoForgeConfig.claimMaxLoadedChunks;
    }

    public static boolean enableOfflineChunkLoading() {
        return FoundationNeoForgeConfig.enableOfflineChunkLoading;
    }

    public static boolean enableAreaSharing() {
        return FoundationNeoForgeConfig.enableAreaSharing;
    }

    public static List<String> claimDimensionBlacklist() {
        return FoundationNeoForgeConfig.claimDimensionBlacklist;
    }

    public static List<String> claimDimensionWhitelist() {
        return FoundationNeoForgeConfig.claimDimensionWhitelist;
    }

    public static boolean claimProtectPortals() {
        return FoundationNeoForgeConfig.claimProtectPortals;
    }

    public static boolean enableNoWilderness() {
        return FoundationNeoForgeConfig.enableNoWilderness;
    }

    public static List<String> noWildernessDimensions() {
        return FoundationNeoForgeConfig.noWildernessDimensions;
    }

    public static int claimTeamMaxChunks() {
        return FoundationNeoForgeConfig.claimTeamMaxChunks;
    }

    public static List<String> claimTrustedMachines() {
        return FoundationNeoForgeConfig.claimTrustedMachines;
    }

    public static int claimMachineLogDays() {
        return FoundationNeoForgeConfig.claimMachineLogDays;
    }

    public static int claimLoadedChunkExpiryDays() {
        return FoundationNeoForgeConfig.claimLoadedChunkExpiryDays;
    }

    public static Object getClaimOption(String key) {
        return FoundationNeoForgeConfig.getClaimOption(key);
    }

    public static void setClaimOption(String key, Object value) {
        FoundationNeoForgeConfig.setClaimOption(key, value);
    }

    public static void saveClaimOptions() {
        FoundationNeoForgeConfig.saveClaimOptions();
    }

    public static boolean isFakePlayer(Player player) {
        return player instanceof net.neoforged.neoforge.common.util.FakePlayer;
    }

    @Nullable
    public static UUID fakePlayerOwner(Player player) {
        return ModList.get().isLoaded("create") ? CreateCompat.owner(player) : null;
    }

    public static int grantedLimit(ServerPlayer player, String key) {
        return NeoForgePermissions.value(player, "claims." + key);
    }

    public static boolean enableDetailedTextures() {
        return FoundationNeoForgeConfig.enableDetailedTextures;
    }
}
