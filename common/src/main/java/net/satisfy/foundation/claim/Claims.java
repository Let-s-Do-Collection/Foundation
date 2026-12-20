package net.satisfy.foundation.claim;

import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.event.events.common.TickEvent;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.satisfy.foundation.platform.PlatformHelper;

public final class Claims {
    static final long DAY = 86_400_000L;
    private static final int EXPIRY_CHECK = 36000;
    private static final List<Consumer<ServerPlayer>> LIMIT_LISTENERS = new CopyOnWriteArrayList<>();

    private Claims() {
    }

    public static void init() {
        ClaimSync.init();
        ClaimFriends.init();
        ClaimRequests.init();
        ClaimProtection.init();
        ClaimCommands.init();
        PlayerEvent.PLAYER_JOIN.register(Claims::join);
        PlayerEvent.PLAYER_QUIT.register(Claims::quit);
        LifecycleEvent.SERVER_STARTED.register(server -> {
            expire(server);
            ClaimChunks.sync(server);
        });
        TickEvent.SERVER_POST.register(server -> {
            if (server.getTickCount() % EXPIRY_CHECK == 0) {
                expire(server);
                ClaimData.get(server).pruneBlocked(System.currentTimeMillis() - PlatformHelper.claimMachineLogDays() * DAY);
                ClaimChunks.sync(server);
            }
        });
    }

    private static void join(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        ClaimData data = ClaimData.get(server);
        data.seen(player.getUUID(), System.currentTimeMillis());
        refreshGranted(player);
        String name = player.getGameProfile().getName();
        boolean renamed = false;
        for (Claim claim : data.all()) {
            if (claim.owner().equals(player.getUUID()) && !claim.ownerName().equals(name)) {
                data.put(claim.withOwner(claim.owner(), name));
                renamed = true;
            }
        }
        if (renamed) {
            ClaimSync.sendAll(server);
        } else {
            ClaimChunks.sync(server);
            ClaimSync.send(player);
        }
        ClaimFriends.send(player);
    }

    private static void quit(ServerPlayer player) {
        ClaimSync.forget(player.getUUID());
        ClaimFriends.forget(player.getUUID());
        ClaimRequests.forget(player.getUUID());
        ClaimProtection.forget(player.getUUID());
        MinecraftServer server = player.getServer();
        if (server != null) {
            ClaimData.get(server).seen(player.getUUID(), System.currentTimeMillis());
            ClaimChunks.sync(server, player.getUUID());
        }
    }

    public static int expire(MinecraftServer server) {
        int days = PlatformHelper.claimExpiryDays();
        if (days <= 0 || !PlatformHelper.enableClaims()) {
            return 0;
        }
        ClaimData data = ClaimData.get(server);
        long now = System.currentTimeMillis();
        long cutoff = now - days * DAY;
        int removed = 0;
        for (Claim claim : data.all()) {
            if (claim.server() || claim.shared() || ClaimOwners.handles(claim.owner()) || server.getPlayerList().getPlayer(claim.owner()) != null) {
                continue;
            }
            Long seen = data.lastSeen(claim.owner());
            if (seen == null) {
                data.seen(claim.owner(), now);
            } else if (seen < cutoff) {
                data.remove(claim.id());
                removed++;
            }
        }
        if (removed > 0) {
            ClaimSync.sendAll(server);
        }
        return removed;
    }

    static void refreshGranted(ServerPlayer player) {
        MinecraftServer server = player.getServer();
        if (server != null) {
            ClaimData.get(server).setGranted(player.getUUID(), new ClaimData.Granted(PlatformHelper.grantedLimit(player, "max_count"), PlatformHelper.grantedLimit(player, "max_chunks"), PlatformHelper.grantedLimit(player, "max_loaded")));
        }
    }

    public static void place(MinecraftServer server, Claim claim) {
        ClaimData.get(server).put(claim);
        ClaimSync.sendAll(server);
    }

    public static void remove(MinecraftServer server, String id) {
        ClaimData data = ClaimData.get(server);
        if (data.get(id) != null) {
            data.remove(id);
            ClaimSync.sendAll(server);
        }
    }

    public static int maxCount(ClaimData data, UUID player) {
        int granted = data.granted(player).claims();
        return (granted >= 0 ? granted : PlatformHelper.claimMaxCount()) + data.bonus(player).claims();
    }

    public static int maxChunks(ClaimData data, UUID player) {
        int granted = data.granted(player).chunks();
        return (granted >= 0 ? granted : PlatformHelper.claimMaxChunks()) + data.bonus(player).chunks();
    }

    public static void onLimitsChanged(Consumer<ServerPlayer> listener) {
        LIMIT_LISTENERS.add(listener);
    }

    static void limitsChanged(ServerPlayer player) {
        for (Consumer<ServerPlayer> listener : LIMIT_LISTENERS) {
            listener.accept(player);
        }
    }

    static void tell(ServerPlayer player, String key, ChatFormatting color, Object... args) {
        player.displayClientMessage(Component.translatable(key, args).withStyle(color), true);
    }
}
