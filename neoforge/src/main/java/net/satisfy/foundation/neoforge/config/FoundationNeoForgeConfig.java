package net.satisfy.foundation.neoforge.config;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.neoforge.common.ModConfigSpec;

public class FoundationNeoForgeConfig {
    public static final ModConfigSpec COMMON_CONFIG;
    private static final Map<String, ModConfigSpec.ConfigValue<?>> CLAIM_OPTIONS = new HashMap<>();
    public static final ModConfigSpec.BooleanValue ENABLE_CLAIMS;
    public static final ModConfigSpec.IntValue CLAIM_MAX_COUNT;
    public static final ModConfigSpec.IntValue CLAIM_MAX_CHUNKS;
    public static final ModConfigSpec.BooleanValue CLAIM_PROTECT_BLOCKS;
    public static final ModConfigSpec.BooleanValue CLAIM_PROTECT_INTERACTIONS;
    public static final ModConfigSpec.BooleanValue CLAIM_PROTECT_ENTITIES;
    public static final ModConfigSpec.BooleanValue CLAIM_PROTECT_EXPLOSIONS;
    public static final ModConfigSpec.BooleanValue CLAIM_ALLOW_TEAM;
    public static final ModConfigSpec.IntValue CLAIM_MAX_FRIENDS;
    public static final ModConfigSpec.BooleanValue CLAIM_PROTECT_PVP;
    public static final ModConfigSpec.BooleanValue CLAIM_PROTECT_MOB_GRIEFING;
    public static final ModConfigSpec.BooleanValue CLAIM_PROTECT_TELEPORTS;
    public static final ModConfigSpec.IntValue CLAIM_EXPIRY_DAYS;
    public static final ModConfigSpec.IntValue CLAIM_MAX_LOADED_CHUNKS;
    public static final ModConfigSpec.BooleanValue ENABLE_OFFLINE_CHUNK_LOADING;
    public static final ModConfigSpec.BooleanValue ENABLE_AREA_SHARING;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> CLAIM_DIMENSION_BLACKLIST;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> CLAIM_DIMENSION_WHITELIST;
    public static final ModConfigSpec.BooleanValue CLAIM_PROTECT_PORTALS;
    public static final ModConfigSpec.BooleanValue ENABLE_NO_WILDERNESS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> NO_WILDERNESS_DIMENSIONS;
    public static final ModConfigSpec.IntValue CLAIM_TEAM_MAX_CHUNKS;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> CLAIM_TRUSTED_MACHINES;
    public static final ModConfigSpec.IntValue CLAIM_MACHINE_LOG_DAYS;
    public static final ModConfigSpec.IntValue CLAIM_LOADED_CHUNK_EXPIRY_DAYS;
    public static final ModConfigSpec.BooleanValue ENABLE_IMPROVED_TOOLTIPS;
    public static final ModConfigSpec.BooleanValue ENABLE_RARITY_COLORS;
    public static final ModConfigSpec.BooleanValue SHOW_ITEM_INFO;
    public static final ModConfigSpec.BooleanValue SHOW_ARMOR_SET_INFO;
    public static final ModConfigSpec.BooleanValue ENABLE_ATTRIBUTE_ICONS;
    public static final ModConfigSpec.BooleanValue SHOW_BLOCK_NOTICES;
    public static final ModConfigSpec.BooleanValue SHOW_TUTORIALS;
    public static final ModConfigSpec.BooleanValue SHOW_WINE_COOLER_INFO;
    public static final ModConfigSpec.BooleanValue SHOW_TOY_BRICK_INFO;
    public static final ModConfigSpec.BooleanValue ENABLE_DETAILED_TEXTURES;

    public static boolean enableClaims = false;
    public static int claimMaxCount = 3;
    public static int claimMaxChunks = 256;
    public static boolean claimProtectBlocks = true;
    public static boolean claimProtectInteractions = true;
    public static boolean claimProtectEntities = true;
    public static boolean claimProtectExplosions = true;
    public static boolean claimAllowTeam = true;
    public static int claimMaxFriends = 16;
    public static boolean claimProtectPvp = true;
    public static boolean claimProtectMobGriefing = true;
    public static boolean claimProtectTeleports = true;
    public static int claimExpiryDays = 0;
    public static int claimMaxLoadedChunks = 2;
    public static boolean enableOfflineChunkLoading = true;
    public static boolean enableAreaSharing = true;
    public static List<String> claimDimensionBlacklist = new ArrayList<>();
    public static List<String> claimDimensionWhitelist = new ArrayList<>();
    public static boolean claimProtectPortals = true;
    public static boolean enableNoWilderness = false;
    public static List<String> noWildernessDimensions = new ArrayList<>();
    public static int claimTeamMaxChunks = 0;
    public static List<String> claimTrustedMachines = new ArrayList<>();
    public static int claimMachineLogDays = 7;
    public static int claimLoadedChunkExpiryDays = 0;
    public static boolean enableImprovedTooltips = true;
    public static boolean enableRarityColors = true;
    public static boolean showItemInfo = true;
    public static boolean showArmorSetInfo = true;
    public static boolean enableAttributeIcons = true;
    public static boolean showBlockNotices = true;
    public static boolean showTutorials = true;
    public static boolean showWineCoolerInfo = true;
    public static boolean showToyBrickInfo = true;
    public static boolean enableDetailedTextures = true;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("Lets players claim land and protects it from others.").push("Claims");
        ENABLE_CLAIMS = builder.comment("Players can claim territories they marked on their map. Nobody else can change anything inside a claim.").define("enableClaims", false);
        CLAIM_MAX_COUNT = builder.comment("How many territories each player may claim.").defineInRange("claimMaxCount", 3, 1, 64);
        CLAIM_MAX_CHUNKS = builder.comment("Largest size of one claim in chunks. One chunk is 16 × 16 blocks.").defineInRange("claimMaxChunks", 256, 1, 4096);
        CLAIM_PROTECT_BLOCKS = builder.comment("Others cannot break or place blocks or trample farmland inside a claim.").define("claimProtectBlocks", true);
        CLAIM_PROTECT_INTERACTIONS = builder.comment("Others cannot use chests, doors, buttons or other blocks inside a claim. Crafting tables and similar blocks stay usable.").define("claimProtectInteractions", true);
        CLAIM_PROTECT_ENTITIES = builder.comment("Others cannot hurt, ride, shear, milk or leash animals, use boats and minecarts, or touch item frames and armor stands inside a claim, also not with arrows or fishing rods. Villagers can still be traded with, and monsters can always be fought.").define("claimProtectEntities", true);
        CLAIM_PROTECT_EXPLOSIONS = builder.comment("Explosions do not destroy blocks, animals or decorations inside a claim.").define("claimProtectExplosions", true);
        CLAIM_ALLOW_TEAM = builder.comment("Players in the same team as the owner may do everything inside the claim.").define("claimAllowTeam", true);
        CLAIM_MAX_FRIENDS = builder.comment("How many friends each player may add. Friends may do everything inside all claims of that player.").defineInRange("claimMaxFriends", 16, 1, 64);
        CLAIM_PROTECT_PVP = builder.comment("Players cannot hurt each other inside a claim, not even with arrows. The owner can allow fighting in single claims.").define("claimProtectPvp", true);
        CLAIM_PROTECT_MOB_GRIEFING = builder.comment("Ravagers, withers, silverfish and zombies cannot break blocks or doors inside a claim, and animals cannot trample farmland.").define("claimProtectMobGriefing", true);
        CLAIM_PROTECT_TELEPORTS = builder.comment("Other players cannot get into a claim with ender pearls or chorus fruit.").define("claimProtectTeleports", true);
        CLAIM_EXPIRY_DAYS = builder.comment("After how many days without logging in a player loses their claims. 0 = claims never expire.").defineInRange("claimExpiryDays", 0, 0, 3650);
        CLAIM_MAX_LOADED_CHUNKS = builder.comment("How many chunks of their claims each player can keep loaded at all times. 0 = only players who got extra chunks with /claims limit.").defineInRange("claimMaxLoadedChunks", 2, 0, 64);
        ENABLE_OFFLINE_CHUNK_LOADING = builder.comment("Loaded chunks stay loaded while their owner is offline. When this is off, they only stay loaded while the owner is online.").define("enableOfflineChunkLoading", true);
        ENABLE_AREA_SHARING = builder.comment("Players can share the territories they marked on their map, so everyone sees their names. Shared territories are not protected.").define("enableAreaSharing", true);
        CLAIM_DIMENSION_BLACKLIST = builder.comment("Dimensions where players can't claim land, listed by their id, for example minecraft:the_end. Use othermod:* for every dimension of a mod.").defineListAllowEmpty("claimDimensionBlacklist", List.of(), () -> "", value -> value instanceof String);
        CLAIM_DIMENSION_WHITELIST = builder.comment("If this list is not empty, players can only claim land in these dimensions. Same format as Blocked Dimensions.").defineListAllowEmpty("claimDimensionWhitelist", List.of(), () -> "", value -> value instanceof String);
        CLAIM_PROTECT_PORTALS = builder.comment("No Nether portal is created inside a claim where the traveller is not allowed to build. The traveller then stays where they are.").define("claimProtectPortals", true);
        ENABLE_NO_WILDERNESS = builder.comment("Players can only build and use blocks inside claims where they are allowed. Blocks in the claim_public tag stay usable everywhere.").define("enableNoWilderness", false);
        NO_WILDERNESS_DIMENSIONS = builder.comment("Dimensions where players can only build inside claims, listed by their id. If this list is not empty, it is used instead of Build Only in Claims.").defineListAllowEmpty("noWildernessDimensions", List.of(), () -> "", value -> value instanceof String);
        CLAIM_TEAM_MAX_CHUNKS = builder.comment("How many chunks all members of a scoreboard team can claim together. 0 = no team limit.").defineInRange("claimTeamMaxChunks", 0, 0, 100000);
        CLAIM_TRUSTED_MACHINES = builder.comment("Names of machine players from other mods that may work in every claim, for example [Mining Turtle].").defineListAllowEmpty("claimTrustedMachines", List.of(), () -> "", value -> value instanceof String);
        CLAIM_MACHINE_LOG_DAYS = builder.comment("How many days blocked machine actions stay in the log that /claims machines shows.").defineInRange("claimMachineLogDays", 7, 1, 90);
        CLAIM_LOADED_CHUNK_EXPIRY_DAYS = builder.comment("After how many days without logging in a player's loaded chunks stop being loaded. Their claims stay. 0 = never.").defineInRange("claimLoadedChunkExpiryDays", 0, 0, 3650);
        builder.pop();

        builder.comment("Item tooltips and notices. Only affects your own screen.").push("Info Tooltips");
        ENABLE_IMPROVED_TOOLTIPS = builder.comment("Items with a rarity get a framed tooltip with their icon next to the name.").define("enableImprovedTooltips", true);
        ENABLE_RARITY_COLORS = builder.comment("Item names are colored by their rarity, in tooltips and above the hotbar.").define("enableRarityColors", true);
        SHOW_ITEM_INFO = builder.comment("Shows extra tooltip lines like Can be placed and the details while holding Shift.").define("showItemInfo", true);
        SHOW_ARMOR_SET_INFO = builder.comment("Shows which pieces of an armor set you are wearing and its set bonus.").define("showArmorSetInfo", true);
        ENABLE_ATTRIBUTE_ICONS = builder.comment("Item attributes like armor and attack damage show an icon in front of their value.").define("enableAttributeIcons", true);
        SHOW_BLOCK_NOTICES = builder.comment("Shows a short confirmation next to a block after you use it.").define("showBlockNotices", true);
        SHOW_TUTORIALS = builder.comment("Shows short step-by-step tips at the top of the screen. Each tip appears only once.").define("showTutorials", true);
        SHOW_WINE_COOLER_INFO = builder.comment("Shows what is inside a Wine Cooler while you look at it.").define("showWineCoolerInfo", true);
        SHOW_TOY_BRICK_INFO = builder.comment("Shows what you can do with Toy Bricks and the Toy Brick Box while you look at them.").define("showToyBrickInfo", true);
        builder.pop();

        builder.comment("How menus look.").push("Misc");
        ENABLE_DETAILED_TEXTURES = builder.comment("Menus and the recipe book of all Let's Do mods use detailed textures. Turn it off for the plain Minecraft look. Only affects your own screen.").define("enableDetailedTextures", true);
        builder.pop();

        COMMON_CONFIG = builder.build();
        collectClaimOptions(COMMON_CONFIG.getValues());
    }

    public static void onLoad(ModConfigEvent.Loading event) {
        sync();
    }

    public static void onReload(ModConfigEvent.Reloading event) {
        sync();
    }

    public static void sync() {
        enableImprovedTooltips = ENABLE_IMPROVED_TOOLTIPS.get();
        enableRarityColors = ENABLE_RARITY_COLORS.get();
        showItemInfo = SHOW_ITEM_INFO.get();
        showArmorSetInfo = SHOW_ARMOR_SET_INFO.get();
        enableAttributeIcons = ENABLE_ATTRIBUTE_ICONS.get();
        showBlockNotices = SHOW_BLOCK_NOTICES.get();
        showTutorials = SHOW_TUTORIALS.get();
        showWineCoolerInfo = SHOW_WINE_COOLER_INFO.get();
        showToyBrickInfo = SHOW_TOY_BRICK_INFO.get();
        enableDetailedTextures = ENABLE_DETAILED_TEXTURES.get();
        enableClaims = ENABLE_CLAIMS.get();
        claimMaxCount = CLAIM_MAX_COUNT.get();
        claimMaxChunks = CLAIM_MAX_CHUNKS.get();
        claimProtectBlocks = CLAIM_PROTECT_BLOCKS.get();
        claimProtectInteractions = CLAIM_PROTECT_INTERACTIONS.get();
        claimProtectEntities = CLAIM_PROTECT_ENTITIES.get();
        claimProtectExplosions = CLAIM_PROTECT_EXPLOSIONS.get();
        claimAllowTeam = CLAIM_ALLOW_TEAM.get();
        claimMaxFriends = CLAIM_MAX_FRIENDS.get();
        claimProtectPvp = CLAIM_PROTECT_PVP.get();
        claimProtectMobGriefing = CLAIM_PROTECT_MOB_GRIEFING.get();
        claimProtectTeleports = CLAIM_PROTECT_TELEPORTS.get();
        claimExpiryDays = CLAIM_EXPIRY_DAYS.get();
        claimMaxLoadedChunks = CLAIM_MAX_LOADED_CHUNKS.get();
        enableOfflineChunkLoading = ENABLE_OFFLINE_CHUNK_LOADING.get();
        enableAreaSharing = ENABLE_AREA_SHARING.get();
        claimDimensionBlacklist = new ArrayList<>(CLAIM_DIMENSION_BLACKLIST.get());
        claimDimensionWhitelist = new ArrayList<>(CLAIM_DIMENSION_WHITELIST.get());
        claimProtectPortals = CLAIM_PROTECT_PORTALS.get();
        enableNoWilderness = ENABLE_NO_WILDERNESS.get();
        noWildernessDimensions = new ArrayList<>(NO_WILDERNESS_DIMENSIONS.get());
        claimTeamMaxChunks = CLAIM_TEAM_MAX_CHUNKS.get();
        claimTrustedMachines = new ArrayList<>(CLAIM_TRUSTED_MACHINES.get());
        claimMachineLogDays = CLAIM_MACHINE_LOG_DAYS.get();
        claimLoadedChunkExpiryDays = CLAIM_LOADED_CHUNK_EXPIRY_DAYS.get();
    }

    private static void collectClaimOptions(UnmodifiableConfig values) {
        for (Object value : values.valueMap().values()) {
            if (value instanceof ModConfigSpec.ConfigValue<?> option && option.getPath().getFirst().equals("Claims")) {
                CLAIM_OPTIONS.put(option.getPath().getLast(), option);
            } else if (value instanceof UnmodifiableConfig group) {
                collectClaimOptions(group);
            }
        }
    }

    public static Object getClaimOption(String key) {
        if (!CLAIM_OPTIONS.containsKey(key)) {
            return null;
        }
        try {
            return FoundationNeoForgeConfig.class.getField(key).get(null);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }
    }

    @SuppressWarnings("unchecked")
    public static void setClaimOption(String key, Object value) {
        ModConfigSpec.ConfigValue<Object> option = (ModConfigSpec.ConfigValue<Object>) CLAIM_OPTIONS.get(key);
        if (option != null) {
            option.set(value);
        }
    }

    public static void saveClaimOptions() {
        COMMON_CONFIG.save();
        sync();
    }
}
