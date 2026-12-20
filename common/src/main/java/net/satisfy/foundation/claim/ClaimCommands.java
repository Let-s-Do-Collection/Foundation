package net.satisfy.foundation.claim;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import dev.architectury.event.events.common.CommandRegistrationEvent;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.satisfy.foundation.platform.PlatformHelper;
import net.minecraft.world.phys.Vec3;

public final class ClaimCommands {
    private static final SimpleCommandExceptionType NO_CLAIM_HERE = new SimpleCommandExceptionType(Component.translatable("commands.foundation.claims.none_here"));
    private static final SimpleCommandExceptionType UNKNOWN_CLAIM = new SimpleCommandExceptionType(Component.translatable("commands.foundation.claims.unknown"));

    private ClaimCommands() {
    }

    public static void init() {
        CommandRegistrationEvent.EVENT.register((dispatcher, registry, selection) -> register(dispatcher));
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("claims")
                .then(Commands.literal("machines")
                        .executes(context -> machines(context, null))
                        .then(Commands.argument("player", GameProfileArgument.gameProfile())
                                .requires(source -> source.hasPermission(2))
                                .executes(context -> machines(context, GameProfileArgument.getGameProfiles(context, "player")))))
                .then(Commands.literal("bypass")
                        .requires(source -> source.hasPermission(2))
                        .executes(ClaimCommands::bypass))
                .then(Commands.literal("list")
                        .requires(source -> source.hasPermission(2))
                        .executes(context -> list(context, null))
                        .then(Commands.argument("player", GameProfileArgument.gameProfile())
                                .executes(context -> list(context, GameProfileArgument.getGameProfiles(context, "player")))))
                .then(Commands.literal("info")
                        .requires(source -> source.hasPermission(2))
                        .executes(ClaimCommands::info))
                .then(Commands.literal("remove")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("here")
                                .executes(context -> remove(context, here(context))))
                        .then(Commands.literal("id")
                                .then(Commands.argument("id", StringArgumentType.word())
                                        .suggests((context, builder) -> SharedSuggestionProvider.suggest(data(context).all().stream().map(Claim::id), builder))
                                        .executes(context -> remove(context, byId(context))))))
                .then(Commands.literal("removeall")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", GameProfileArgument.gameProfile())
                                .executes(context -> removeAll(context, GameProfileArgument.getGameProfiles(context, "player")))))
                .then(Commands.literal("transfer")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("here")
                                .then(Commands.literal("server")
                                        .executes(context -> transfer(context, here(context), Claim.SERVER, Claim.SERVER_NAME)))
                                .then(Commands.argument("player", GameProfileArgument.gameProfile())
                                        .executes(context -> transferTo(context, here(context), GameProfileArgument.getGameProfiles(context, "player"))))))
                .then(Commands.literal("rename")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("here")
                                .then(Commands.argument("name", StringArgumentType.greedyString())
                                        .executes(context -> rename(context, here(context), StringArgumentType.getString(context, "name"))))))
                .then(Commands.literal("limit")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("player", GameProfileArgument.gameProfile())
                                .executes(context -> showLimit(context, GameProfileArgument.getGameProfiles(context, "player")))
                                .then(Commands.argument("claims", IntegerArgumentType.integer(0, 1000))
                                        .then(Commands.argument("chunks", IntegerArgumentType.integer(0, 100000))
                                                .executes(context -> setLimit(context, GameProfileArgument.getGameProfiles(context, "player"), IntegerArgumentType.getInteger(context, "claims"), IntegerArgumentType.getInteger(context, "chunks"), -1))
                                                .then(Commands.argument("loaded", IntegerArgumentType.integer(0, 64))
                                                        .executes(context -> setLimit(context, GameProfileArgument.getGameProfiles(context, "player"), IntegerArgumentType.getInteger(context, "claims"), IntegerArgumentType.getInteger(context, "chunks"), IntegerArgumentType.getInteger(context, "loaded"))))))))
                .then(Commands.literal("expire")
                        .requires(source -> source.hasPermission(2))
                        .executes(ClaimCommands::expire)));
    }

    private static ClaimData data(CommandContext<CommandSourceStack> context) {
        return ClaimData.get(context.getSource().getServer());
    }

    private static Claim here(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Vec3 pos = context.getSource().getPosition();
        String dimension = context.getSource().getLevel().dimension().location().toString();
        Claim claim = anyAt(data(context).all(), dimension, (int) Math.floor(pos.x), (int) Math.floor(pos.z));
        if (claim == null) {
            throw NO_CLAIM_HERE.create();
        }
        return claim;
    }

    private static Claim anyAt(List<Claim> claims, String dimension, int x, int z) {
        Claim found = null;
        for (Claim claim : claims) {
            if (claim.dimension().equals(dimension) && claim.contains(x, z) && (found == null || found.shared())) {
                found = claim;
            }
        }
        return found;
    }

    private static Claim byId(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Claim claim = data(context).get(StringArgumentType.getString(context, "id"));
        if (claim == null) {
            throw UNKNOWN_CLAIM.create();
        }
        return claim;
    }

    private static int list(CommandContext<CommandSourceStack> context, Collection<GameProfile> players) {
        List<Claim> claims = data(context).all().stream()
                .filter(claim -> players == null || players.stream().anyMatch(profile -> profile.getId().equals(claim.owner())))
                .sorted(Comparator.comparing(Claim::ownerName).thenComparing(Claim::name))
                .toList();
        CommandSourceStack source = context.getSource();
        if (claims.isEmpty()) {
            source.sendSuccess(() -> Component.translatable("commands.foundation.claims.list_empty").withStyle(ChatFormatting.GRAY), false);
            return 0;
        }
        source.sendSuccess(() -> Component.translatable("commands.foundation.claims.list_header", claims.size()).withStyle(ChatFormatting.GOLD), false);
        for (Claim claim : claims) {
            source.sendSuccess(() -> line(claim), false);
        }
        return claims.size();
    }

    private static MutableComponent line(Claim claim) {
        String teleport = "/execute in " + claim.dimension() + " run tp @s " + claim.centerX() + " ~ " + claim.centerZ();
        MutableComponent kind = Component.translatable(claim.shared() ? "commands.foundation.claims.kind_shared" : "commands.foundation.claims.kind_claim").withStyle(claim.shared() ? ChatFormatting.GRAY : ChatFormatting.GREEN);
        MutableComponent text = Component.translatable("commands.foundation.claims.line", kind, claim.name(), claim.ownerName(), claim.chunks(), claim.centerX(), claim.centerZ(), claim.dimension());
        MutableComponent remove = Component.translatable("commands.foundation.claims.remove_button").withStyle(Style.EMPTY.withColor(ChatFormatting.RED)
                .withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/claims remove id " + claim.id()))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.literal(claim.id()))));
        return text.withStyle(Style.EMPTY.withClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, teleport))
                .withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, Component.translatable("commands.foundation.claims.teleport_hint")))).append(" ").append(remove);
    }

    private static int info(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Claim claim = here(context);
        ClaimData data = data(context);
        CommandSourceStack source = context.getSource();
        source.sendSuccess(() -> line(claim), false);
        if (!claim.server()) {
            List<String> friends = data.friends(claim.owner()).values().stream().sorted().toList();
            source.sendSuccess(() -> Component.translatable("commands.foundation.claims.friends", friends.isEmpty() ? "-" : String.join(", ", friends)).withStyle(ChatFormatting.GRAY), false);
        }
        return 1;
    }

    private static int remove(CommandContext<CommandSourceStack> context, Claim claim) {
        MinecraftServer server = context.getSource().getServer();
        ClaimData.get(server).remove(claim.id());
        ClaimSync.sendAll(server);
        context.getSource().sendSuccess(() -> Component.translatable("commands.foundation.claims.removed", claim.name(), claim.ownerName()), true);
        return 1;
    }

    private static int removeAll(CommandContext<CommandSourceStack> context, Collection<GameProfile> players) {
        MinecraftServer server = context.getSource().getServer();
        ClaimData data = ClaimData.get(server);
        int removed = 0;
        for (Claim claim : data.all()) {
            if (players.stream().anyMatch(profile -> profile.getId().equals(claim.owner()))) {
                data.remove(claim.id());
                removed++;
            }
        }
        ClaimSync.sendAll(server);
        int count = removed;
        context.getSource().sendSuccess(() -> Component.translatable("commands.foundation.claims.removed_all", count), true);
        return removed;
    }

    private static int transferTo(CommandContext<CommandSourceStack> context, Claim claim, Collection<GameProfile> players) {
        GameProfile profile = players.iterator().next();
        return transfer(context, claim, profile.getId(), profile.getName());
    }

    private static int transfer(CommandContext<CommandSourceStack> context, Claim claim, UUID owner, String ownerName) {
        MinecraftServer server = context.getSource().getServer();
        ClaimData.get(server).put(claim.withOwner(owner, ownerName));
        ClaimSync.sendAll(server);
        context.getSource().sendSuccess(() -> Component.translatable("commands.foundation.claims.transferred", claim.name(), ownerName), true);
        return 1;
    }

    private static int rename(CommandContext<CommandSourceStack> context, Claim claim, String name) {
        String trimmed = name.strip();
        if (trimmed.length() > 40) {
            trimmed = trimmed.substring(0, 40);
        }
        String finalName = trimmed;
        MinecraftServer server = context.getSource().getServer();
        ClaimData.get(server).put(claim.withName(finalName));
        ClaimSync.sendAll(server);
        context.getSource().sendSuccess(() -> Component.translatable("commands.foundation.claims.renamed", claim.name(), finalName), true);
        return 1;
    }

    private static int showLimit(CommandContext<CommandSourceStack> context, Collection<GameProfile> players) {
        ClaimData data = data(context);
        for (GameProfile profile : players) {
            ClaimData.Bonus bonus = data.bonus(profile.getId());
            context.getSource().sendSuccess(() -> Component.translatable("commands.foundation.claims.limit", profile.getName(), Claims.maxCount(data, profile.getId()), bonus.claims(), Claims.maxChunks(data, profile.getId()), bonus.chunks(), ClaimChunks.limit(data, profile.getId()), bonus.loaded()), false);
        }
        return players.size();
    }

    private static int setLimit(CommandContext<CommandSourceStack> context, Collection<GameProfile> players, int claims, int chunks, int loaded) {
        MinecraftServer server = context.getSource().getServer();
        ClaimData data = ClaimData.get(server);
        for (GameProfile profile : players) {
            int extraLoaded = loaded < 0 ? data.bonus(profile.getId()).loaded() : loaded;
            data.setBonus(profile.getId(), new ClaimData.Bonus(claims, chunks, extraLoaded));
            ServerPlayer online = server.getPlayerList().getPlayer(profile.getId());
            if (online != null) {
                Claims.limitsChanged(online);
            }
            context.getSource().sendSuccess(() -> Component.translatable("commands.foundation.claims.limit_set", profile.getName(), claims, chunks, extraLoaded), true);
        }
        ClaimChunks.sync(server);
        return players.size();
    }

    private static int expire(CommandContext<CommandSourceStack> context) {
        if (PlatformHelper.claimExpiryDays() <= 0) {
            context.getSource().sendSuccess(() -> Component.translatable("commands.foundation.claims.expire_off").withStyle(ChatFormatting.GRAY), false);
            return 0;
        }
        int removed = Claims.expire(context.getSource().getServer());
        context.getSource().sendSuccess(() -> Component.translatable("commands.foundation.claims.expired", removed), true);
        return removed;
    }

    private static int bypass(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        ServerPlayer player = context.getSource().getPlayerOrException();
        boolean on = data(context).toggleBypass(player.getUUID());
        context.getSource().sendSuccess(() -> Component.translatable(on ? "commands.foundation.claims.bypass_on" : "commands.foundation.claims.bypass_off").withStyle(on ? ChatFormatting.GOLD : ChatFormatting.GRAY), true);
        return on ? 1 : 0;
    }

    private static int machines(CommandContext<CommandSourceStack> context, Collection<GameProfile> players) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ClaimData data = data(context);
        List<UUID> owners = players == null ? List.of(source.getPlayerOrException().getUUID()) : players.stream().map(GameProfile::getId).toList();
        long now = System.currentTimeMillis();
        int shown = 0;
        for (UUID owner : owners) {
            List<ClaimData.Blocked> entries = data.blocked(owner);
            for (int i = entries.size() - 1; i >= 0; i--) {
                ClaimData.Blocked entry = entries.get(i);
                long minutes = Math.max(0, (now - entry.time()) / 60_000L);
                source.sendSuccess(() -> Component.translatable("commands.foundation.claims.machine_line", entry.machine(), entry.x(), entry.y(), entry.z(), entry.dimension(), minutes).withStyle(ChatFormatting.GRAY), false);
                shown++;
            }
        }
        if (shown == 0) {
            source.sendSuccess(() -> Component.translatable("commands.foundation.claims.machines_empty").withStyle(ChatFormatting.GRAY), false);
        }
        return shown;
    }
}
