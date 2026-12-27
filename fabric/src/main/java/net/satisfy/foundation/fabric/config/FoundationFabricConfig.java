package net.satisfy.foundation.fabric.config;

import java.util.ArrayList;
import java.util.List;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

@Config(name = "foundation")
@Config.Gui.Background("foundation:textures/block/tablecloth.png")
public class FoundationFabricConfig implements ConfigData {
    @ConfigEntry.Gui.CollapsibleObject
    public ClaimsSettings claims = new ClaimsSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public InfoTooltipSettings infoTooltips = new InfoTooltipSettings();

    @ConfigEntry.Gui.CollapsibleObject
    public MiscSettings misc = new MiscSettings();

    public static class ClaimsSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean enableClaims = false;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 64)
        public int claimMaxCount = 3;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 4096)
        public int claimMaxChunks = 256;

        @ConfigEntry.Gui.Tooltip
        public boolean claimProtectBlocks = true;

        @ConfigEntry.Gui.Tooltip
        public boolean claimProtectInteractions = true;

        @ConfigEntry.Gui.Tooltip
        public boolean claimProtectEntities = true;

        @ConfigEntry.Gui.Tooltip
        public boolean claimProtectExplosions = true;

        @ConfigEntry.Gui.Tooltip
        public boolean claimAllowTeam = true;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 64)
        public int claimMaxFriends = 16;

        @ConfigEntry.Gui.Tooltip
        public boolean claimProtectPvp = true;

        @ConfigEntry.Gui.Tooltip
        public boolean claimProtectMobGriefing = true;

        @ConfigEntry.Gui.Tooltip
        public boolean claimProtectTeleports = true;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 3650)
        public int claimExpiryDays = 0;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 64)
        public int claimMaxLoadedChunks = 2;

        @ConfigEntry.Gui.Tooltip
        public boolean enableOfflineChunkLoading = true;

        @ConfigEntry.Gui.Tooltip
        public boolean enableAreaSharing = true;

        @ConfigEntry.Gui.Tooltip
        public List<String> claimDimensionBlacklist = new ArrayList<>();

        @ConfigEntry.Gui.Tooltip
        public List<String> claimDimensionWhitelist = new ArrayList<>();

        @ConfigEntry.Gui.Tooltip
        public boolean claimProtectPortals = true;

        @ConfigEntry.Gui.Tooltip
        public boolean enableNoWilderness = false;

        @ConfigEntry.Gui.Tooltip
        public List<String> noWildernessDimensions = new ArrayList<>();

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 100000)
        public int claimTeamMaxChunks = 0;

        @ConfigEntry.Gui.Tooltip
        public List<String> claimTrustedMachines = new ArrayList<>();

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 1, max = 90)
        public int claimMachineLogDays = 7;

        @ConfigEntry.Gui.Tooltip
        @ConfigEntry.BoundedDiscrete(min = 0, max = 3650)
        public int claimLoadedChunkExpiryDays = 0;
    }

    public static class InfoTooltipSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean enableImprovedTooltips = true;

        @ConfigEntry.Gui.Tooltip
        public boolean enableRarityColors = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showItemInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showArmorSetInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean enableAttributeIcons = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showBlockNotices = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showTutorials = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showWineCoolerInfo = true;

        @ConfigEntry.Gui.Tooltip
        public boolean showToyBrickInfo = true;
    }

    public static class MiscSettings {
        @ConfigEntry.Gui.Tooltip
        public boolean enableDetailedTextures = true;
    }
}
