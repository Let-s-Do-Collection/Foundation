package net.satisfy.foundation.claim;

import dev.architectury.event.events.common.TickEvent;
import dev.architectury.event.events.client.ClientPlayerEvent;
import dev.architectury.networking.NetworkManager;
import net.satisfy.foundation.client.claim.ClaimClient;
import net.satisfy.foundation.client.claim.ClientFriends;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.satisfy.foundation.claim.network.ClaimsPayload;
import org.jetbrains.annotations.Nullable;

public final class ClaimSync {
    private static final int INTERVAL = 10;
    static final int CLAIMS_PER_PACKET = 24;
    private static final Map<UUID, Map<String, Claim>> SENT = new HashMap<>();
    private static boolean pending;

    private ClaimSync() {
    }

    static void init() {
        if (Platform.getEnvironment() == Env.CLIENT) {
            NetworkManager.registerReceiver(NetworkManager.s2c(), ClaimsPayload.TYPE, ClaimsPayload.CODEC, (payload, context) -> context.queue(() -> ClaimClient.receive(payload)));
            ClientPlayerEvent.CLIENT_PLAYER_QUIT.register(player -> {
                ClaimClient.reset();
                ClientFriends.reset();
            });
        } else {
            NetworkManager.registerS2CPayloadType(ClaimsPayload.TYPE, ClaimsPayload.CODEC);
        }
        TickEvent.SERVER_POST.register(server -> {
            if (pending && server.getTickCount() % INTERVAL == 0) {
                pending = false;
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    update(player);
                }
            }
        });
    }

    static void forget(UUID player) {
        SENT.remove(player);
    }

    static void send(ServerPlayer player) {
        SENT.remove(player.getUUID());
        update(player);
    }

    static void sendAll(MinecraftServer server) {
        ClaimChunks.sync(server);
        pending = true;
    }

    private static void update(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null || !NetworkManager.canPlayerReceive(player, ClaimsPayload.TYPE)) {
            return;
        }
        Map<String, Claim> known = SENT.get(player.getUUID());
        List<Claim> visible = ClaimAccess.visible(ClaimData.get(server), player);
        SENT.put(player.getUUID(), index(visible));
        for (ClaimsPayload payload : changes(known, visible)) {
            NetworkManager.sendToPlayer(player, payload);
        }
    }

    private static Map<String, Claim> index(List<Claim> claims) {
        Map<String, Claim> index = new HashMap<>();
        claims.forEach(claim -> index.put(claim.id(), claim));
        return index;
    }

    static List<ClaimsPayload> changes(@Nullable Map<String, Claim> known, List<Claim> visible) {
        boolean reset = known == null;
        List<Claim> changed = reset ? visible : visible.stream().filter(claim -> known.get(claim.id()) != claim).toList();
        Set<String> ids = index(visible).keySet();
        List<String> removed = reset ? List.of() : known.keySet().stream().filter(id -> !ids.contains(id)).toList();
        List<ClaimsPayload> packets = new ArrayList<>();
        if (!reset && changed.isEmpty() && removed.isEmpty()) {
            return packets;
        }
        int from = 0;
        do {
            int to = Math.min(changed.size(), from + CLAIMS_PER_PACKET);
            packets.add(new ClaimsPayload(reset && from == 0, from == 0 ? removed : List.of(), List.copyOf(changed.subList(from, to))));
            from = to;
        } while (from < changed.size());
        return packets;
    }
}
