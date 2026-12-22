package net.satisfy.foundation.claim;

import com.mojang.authlib.GameProfile;
import dev.architectury.event.events.common.CommandRegistrationEvent;
import dev.architectury.networking.NetworkManager;
import net.satisfy.foundation.client.claim.ClientFriends;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.StringUtil;
import net.satisfy.foundation.claim.network.FriendRequestPayload;
import net.satisfy.foundation.claim.network.FriendsPayload;
import net.satisfy.foundation.claim.network.RequestLimit;
import net.satisfy.foundation.platform.PlatformHelper;

public final class ClaimFriends {
    private static final List<String> GHOSTS = List.of("Wanderer", "Cartographer", "Hermit", "Ranger", "Bard");
    private static final RequestLimit REQUESTS = new RequestLimit(10, 10_000);
    private static final Set<UUID> LOOKUPS = new HashSet<>();

    private ClaimFriends() {
    }

    static void init() {
        if (Platform.getEnvironment() == Env.CLIENT) {
            NetworkManager.registerReceiver(NetworkManager.s2c(), FriendsPayload.TYPE, FriendsPayload.CODEC, (payload, context) -> context.queue(() -> ClientFriends.receive(payload)));
        } else {
            NetworkManager.registerS2CPayloadType(FriendsPayload.TYPE, FriendsPayload.CODEC);
        }
        NetworkManager.registerReceiver(NetworkManager.c2s(), FriendRequestPayload.TYPE, FriendRequestPayload.CODEC, (payload, context) -> context.queue(() -> {
            if (context.getPlayer() instanceof ServerPlayer player) {
                if (REQUESTS.allow(player.getUUID())) {
                    handle(player, payload);
                } else {
                    Claims.tell(player, "message.foundation.claims.too_fast", ChatFormatting.RED);
                }
            }
        }));
        if (Platform.isDevelopmentEnvironment()) {
            CommandRegistrationEvent.EVENT.register((dispatcher, registry, selection) -> dispatcher.register(Commands.literal("ghostfriends").executes(context -> {
                ServerPlayer player = context.getSource().getPlayerOrException();
                ClaimData data = ClaimData.get(player.getServer());
                for (String name : GHOSTS) {
                    data.addFriend(player.getUUID(), UUIDUtil.createOfflinePlayerUUID(name), name);
                }
                send(player);
                context.getSource().sendSuccess(() -> Component.literal(GHOSTS.size() + " ghost friends added"), false);
                return GHOSTS.size();
            })));
        }
    }

    static void forget(UUID player) {
        REQUESTS.forget(player);
        LOOKUPS.remove(player);
    }

    private static void handle(ServerPlayer player, FriendRequestPayload payload) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        ClaimData data = ClaimData.get(server);
        if (payload.location() >= 0 && payload.location() < Claim.Access.values().length) {
            Claim.Access mode = Claim.Access.values()[payload.location()];
            data.setLocation(player.getUUID(), mode == Claim.Access.EVERYONE ? null : mode);
            send(player);
            return;
        }
        if (payload.remove()) {
            String name = data.friends(player.getUUID()).get(payload.id());
            if (name != null) {
                data.removeFriend(player.getUUID(), payload.id());
                ClaimSync.sendAll(server);
                send(player);
                Claims.tell(player, "message.foundation.claims.friend_removed", ChatFormatting.GRAY, name);
            }
            return;
        }
        if (!PlatformHelper.enableClaims()) {
            Claims.tell(player, "message.foundation.claims.claim_disabled", ChatFormatting.RED);
            return;
        }
        String name = payload.name().strip();
        ServerPlayer online = server.getPlayerList().getPlayerByName(name);
        if (online != null) {
            add(player, online.getGameProfile());
            return;
        }
        UUID id = player.getUUID();
        if (name.isEmpty() || !StringUtil.isValidPlayerName(name) || server.getProfileCache() == null) {
            Claims.tell(player, "message.foundation.claims.friend_unknown", ChatFormatting.RED, name);
            return;
        }
        if (!LOOKUPS.add(id)) {
            Claims.tell(player, "message.foundation.claims.too_fast", ChatFormatting.RED);
            return;
        }
        server.getProfileCache().getAsync(name).whenCompleteAsync((found, error) -> {
            LOOKUPS.remove(id);
            ServerPlayer current = server.getPlayerList().getPlayer(id);
            if (current == null) {
                return;
            }
            GameProfile profile = found == null ? null : found.orElse(null);
            if (profile == null && Platform.isDevelopmentEnvironment() && name.matches("[A-Za-z0-9_]{3,16}")) {
                profile = new GameProfile(UUIDUtil.createOfflinePlayerUUID(name), name);
            }
            if (profile == null) {
                Claims.tell(current, "message.foundation.claims.friend_unknown", ChatFormatting.RED, name);
            } else {
                add(current, profile);
            }
        }, server);
    }

    private static void add(ServerPlayer player, GameProfile profile) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        ClaimData data = ClaimData.get(server);
        if (profile.getId().equals(player.getUUID())) {
            return;
        }
        Map<UUID, String> current = data.friends(player.getUUID());
        if (!current.containsKey(profile.getId()) && current.size() >= PlatformHelper.claimMaxFriends()) {
            Claims.tell(player, "message.foundation.claims.friend_too_many", ChatFormatting.RED, PlatformHelper.claimMaxFriends());
            return;
        }
        data.addFriend(player.getUUID(), profile.getId(), profile.getName());
        ClaimSync.sendAll(server);
        send(player);
        Claims.tell(player, "message.foundation.claims.friend_added", ChatFormatting.GREEN, profile.getName());
        ServerPlayer friend = server.getPlayerList().getPlayer(profile.getId());
        if (friend != null) {
            Claims.tell(friend, "message.foundation.claims.friend_added_you", ChatFormatting.GREEN, player.getGameProfile().getName());
        }
    }

    static void send(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || !NetworkManager.canPlayerReceive(player, FriendsPayload.TYPE)) {
            return;
        }
        List<FriendsPayload.Friend> friends = new ArrayList<>();
        ClaimData data = ClaimData.get(server);
        data.friends(player.getUUID()).forEach((id, name) -> friends.add(new FriendsPayload.Friend(id, name)));
        Claim.Access location = data.location(player.getUUID());
        NetworkManager.sendToPlayer(player, new FriendsPayload(friends, location == null ? 0 : location.ordinal()));
    }
}
