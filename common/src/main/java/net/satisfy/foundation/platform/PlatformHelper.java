package net.satisfy.foundation.platform;

import dev.architectury.injectables.annotations.ExpectPlatform;
import java.util.List;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

public class PlatformHelper {
    @ExpectPlatform
    public static boolean enableImprovedTooltips() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean enableRarityColors() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean showItemInfo() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean showArmorSetInfo() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean enableAttributeIcons() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean showBlockNotices() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean showTutorials() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean showWineCoolerInfo() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean showToyBrickInfo() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean enableClaims() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static int claimMaxCount() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static int claimMaxChunks() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean claimProtectBlocks() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean claimProtectInteractions() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean claimProtectEntities() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean claimProtectExplosions() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean claimAllowTeam() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static int claimMaxFriends() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean claimProtectPvp() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean claimProtectMobGriefing() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean claimProtectTeleports() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static int claimExpiryDays() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static int claimMaxLoadedChunks() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean enableOfflineChunkLoading() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean enableAreaSharing() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static List<String> claimDimensionBlacklist() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static List<String> claimDimensionWhitelist() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean claimProtectPortals() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean enableNoWilderness() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static List<String> noWildernessDimensions() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static int claimTeamMaxChunks() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static List<String> claimTrustedMachines() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static int claimMachineLogDays() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static int claimLoadedChunkExpiryDays() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static Object getClaimOption(String key) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static void setClaimOption(String key, Object value) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static void saveClaimOptions() {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean isFakePlayer(Player player) {
        throw new AssertionError();
    }

    @ExpectPlatform
    @Nullable
    public static UUID fakePlayerOwner(Player player) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static int grantedLimit(ServerPlayer player, String key) {
        throw new AssertionError();
    }

    @ExpectPlatform
    public static boolean enableDetailedTextures() {
        throw new AssertionError();
    }
}
