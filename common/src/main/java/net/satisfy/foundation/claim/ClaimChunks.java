package net.satisfy.foundation.claim;

import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.satisfy.foundation.claim.network.ClaimChunkPayload;
import net.satisfy.foundation.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

public final class ClaimChunks {
    private ClaimChunks() {
    }

    public static int limit(ClaimData data, UUID owner) {
        if (!PlatformHelper.enableClaims()) {
            return 0;
        }
        int granted = data.granted(owner).loaded();
        return (granted >= 0 ? granted : PlatformHelper.claimMaxLoadedChunks()) + data.bonus(owner).loaded();
    }

    public static int used(ClaimData data, UUID owner) {
        int count = 0;
        for (Claim claim : data.all()) {
            if (!claim.shared() && claim.owner().equals(owner)) {
                count += claim.loaded().length;
            }
        }
        return count;
    }

    public static void toggle(ServerPlayer player, ClaimChunkPayload payload) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        ClaimData data = ClaimData.get(server);
        Claim claim = data.get(payload.id());
        if (claim == null || claim.shared() || !claim.owner().equals(player.getUUID()) && !player.hasPermissions(2)) {
            return;
        }
        long chunk = ChunkPos.asLong(payload.chunkX(), payload.chunkZ());
        if (claim.owner().equals(player.getUUID())) {
            Claims.refreshGranted(player);
        }
        int limit = limit(data, claim.owner());
        if (!payload.load()) {
            if (claim.isLoaded(chunk)) {
                data.put(claim.withLoaded(Arrays.stream(claim.loaded()).filter(value -> value != chunk).toArray()));
                ClaimSync.sendAll(server);
                Claims.tell(player, "message.foundation.claims.chunk_unloaded", ChatFormatting.GRAY);
            }
            return;
        }
        if (!PlatformHelper.enableClaims()) {
            Claims.tell(player, "message.foundation.claims.claim_disabled", ChatFormatting.RED);
            return;
        }
        if (limit <= 0 && !claim.server()) {
            Claims.tell(player, "message.foundation.claims.chunk_no_allowance", ChatFormatting.RED);
            return;
        }
        if (claim.isLoaded(chunk) || !claim.touchesChunk(payload.chunkX(), payload.chunkZ()) || claim.loaded().length >= Claim.MAX_LOADED) {
            return;
        }
        int used = used(data, claim.owner());
        if (!claim.server() && used >= limit) {
            Claims.tell(player, "message.foundation.claims.chunk_too_many", ChatFormatting.RED, limit);
            return;
        }
        long[] loaded = Arrays.copyOf(claim.loaded(), claim.loaded().length + 1);
        loaded[loaded.length - 1] = chunk;
        data.put(claim.withLoaded(loaded));
        ClaimSync.sendAll(server);
        if (claim.server()) {
            Claims.tell(player, "message.foundation.claims.chunk_loaded_server", ChatFormatting.GREEN);
        } else {
            Claims.tell(player, "message.foundation.claims.chunk_loaded", ChatFormatting.GREEN, used + 1, limit);
        }
    }

    public static void sync(MinecraftServer server) {
        sync(server, null);
    }

    public static void sync(MinecraftServer server, @Nullable UUID leaving) {
        ClaimData data = ClaimData.get(server);
        Map<String, LongOpenHashSet> wanted = new HashMap<>();
        if (PlatformHelper.enableClaims()) {
            boolean offline = PlatformHelper.enableOfflineChunkLoading();
            int idleDays = PlatformHelper.claimLoadedChunkExpiryDays();
            long cutoff = System.currentTimeMillis() - idleDays * 86_400_000L;
            Map<UUID, Integer> counts = new HashMap<>();
            Map<UUID, Integer> limits = new HashMap<>();
            for (Claim claim : data.all()) {
                if (claim.shared() || claim.loaded().length == 0) {
                    continue;
                }
                boolean away = claim.owner().equals(leaving) || server.getPlayerList().getPlayer(claim.owner()) == null;
                if (!claim.server() && away && !offline) {
                    continue;
                }
                Long seen = data.lastSeen(claim.owner());
                if (!claim.server() && away && idleDays > 0 && seen != null && seen < cutoff) {
                    continue;
                }
                LongOpenHashSet chunks = wanted.computeIfAbsent(claim.dimension(), key -> new LongOpenHashSet());
                for (long chunk : claim.loaded()) {
                    if (!claim.server()) {
                        int count = counts.merge(claim.owner(), 1, Integer::sum);
                        if (count > limits.computeIfAbsent(claim.owner(), owner -> limit(data, owner))) {
                            break;
                        }
                    }
                    chunks.add(chunk);
                }
            }
        }
        boolean changed = false;
        for (ServerLevel level : server.getAllLevels()) {
            String dimension = level.dimension().location().toString();
            LongOpenHashSet want = wanted.getOrDefault(dimension, new LongOpenHashSet());
            LongOpenHashSet have = data.forced(dimension);
            LongArrayList release = new LongArrayList();
            have.forEach(chunk -> {
                if (!want.contains(chunk)) {
                    release.add(chunk);
                }
            });
            for (long chunk : release) {
                level.setChunkForced(ChunkPos.getX(chunk), ChunkPos.getZ(chunk), false);
                have.remove(chunk);
                changed = true;
            }
            for (long chunk : want) {
                if (!have.contains(chunk) && !level.getForcedChunks().contains(chunk)) {
                    level.setChunkForced(ChunkPos.getX(chunk), ChunkPos.getZ(chunk), true);
                    have.add(chunk);
                    changed = true;
                }
            }
        }
        if (changed) {
            data.setDirty();
        }
    }
}
