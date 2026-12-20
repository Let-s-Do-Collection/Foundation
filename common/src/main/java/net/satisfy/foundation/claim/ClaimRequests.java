package net.satisfy.foundation.claim;

import dev.architectury.networking.NetworkManager;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.scores.PlayerTeam;
import net.satisfy.foundation.claim.network.ClaimChunkPayload;
import net.satisfy.foundation.claim.network.ClaimRequestPayload;
import net.satisfy.foundation.claim.network.ClaimSettingsPayload;
import net.satisfy.foundation.claim.network.RequestLimit;
import net.satisfy.foundation.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

public final class ClaimRequests {
    private static final int MAX_NAME = 40;
    private static final int MAX_SHARED = 64;
    private static final int WORLD_LIMIT = 30_000_000;
    private static final RequestLimit REQUESTS = new RequestLimit(20, 10_000);

    private ClaimRequests() {
    }

    static void init() {
        NetworkManager.registerReceiver(NetworkManager.c2s(), ClaimRequestPayload.TYPE, ClaimRequestPayload.CODEC, (payload, context) -> context.queue(() -> {
            if (context.getPlayer() instanceof ServerPlayer player) {
                request(player, () -> handle(player, payload));
            }
        }));
        NetworkManager.registerReceiver(NetworkManager.c2s(), ClaimChunkPayload.TYPE, ClaimChunkPayload.CODEC, (payload, context) -> context.queue(() -> {
            if (context.getPlayer() instanceof ServerPlayer player) {
                request(player, () -> ClaimChunks.toggle(player, payload));
            }
        }));
        NetworkManager.registerReceiver(NetworkManager.c2s(), ClaimSettingsPayload.TYPE, ClaimSettingsPayload.CODEC, (payload, context) -> context.queue(() -> {
            if (context.getPlayer() instanceof ServerPlayer player) {
                request(player, () -> handleSettings(player, payload));
            }
        }));
    }

    static void forget(UUID player) {
        REQUESTS.forget(player);
    }

    private static void request(ServerPlayer player, Runnable action) {
        if (REQUESTS.allow(player.getUUID())) {
            action.run();
        } else {
            Claims.tell(player, "message.foundation.claims.too_fast", ChatFormatting.RED);
        }
    }

    private static void handle(ServerPlayer player, ClaimRequestPayload payload) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        ClaimData data = ClaimData.get(server);
        Claim request = payload.claim();
        Claim existing = data.get(request.id());
        if (payload.remove()) {
            if (existing != null && (existing.owner().equals(player.getUUID()) || player.hasPermissions(2))) {
                data.remove(existing.id());
                ClaimSync.sendAll(server);
                Claims.tell(player, existing.shared() ? "message.foundation.claims.area_unshared" : "message.foundation.claims.claim_removed", ChatFormatting.GRAY, existing.name());
            }
            return;
        }
        boolean admin = player.hasPermissions(2);
        boolean serverClaim = admin && request.server();
        boolean shared = request.shared() && !serverClaim;
        if (!serverClaim && (shared ? !PlatformHelper.enableAreaSharing() : !PlatformHelper.enableClaims())) {
            Claims.tell(player, shared ? "message.foundation.claims.share_disabled" : "message.foundation.claims.claim_disabled", ChatFormatting.RED);
            return;
        }
        if (existing != null && !existing.owner().equals(player.getUUID()) && !(admin && existing.server())) {
            return;
        }
        if (!serverClaim && !shared && !ClaimAccess.claimable(request.dimension())) {
            Claims.tell(player, "message.foundation.claims.claim_dimension_blocked", ChatFormatting.RED);
            return;
        }
        ResourceLocation dimension = ResourceLocation.tryParse(request.dimension());
        if (dimension == null || server.getLevel(ResourceKey.create(Registries.DIMENSION, dimension)) == null || Math.abs((long) request.x()) > WORLD_LIMIT || Math.abs((long) request.z()) > WORLD_LIMIT) {
            return;
        }
        if (!serverClaim && Math.max(request.width(), request.height()) > Claim.MAX_PLAYER_SIDE) {
            Claims.tell(player, "message.foundation.claims.claim_too_wide", ChatFormatting.RED, Claim.MAX_PLAYER_SIDE * Claim.CELL);
            return;
        }
        if (request.width() <= 0 || request.height() <= 0 || request.id().isBlank() || request.id().length() > 64) {
            return;
        }
        String name = request.name().strip();
        if (name.isEmpty()) {
            return;
        }
        if (name.length() > MAX_NAME) {
            name = name.substring(0, MAX_NAME);
        }
        UUID owner = serverClaim ? Claim.SERVER : player.getUUID();
        String ownerName = serverClaim ? Claim.SERVER_NAME : player.getGameProfile().getName();
        Claim shape = new Claim(request.id(), owner, ownerName, name, request.color(), request.dimension(), request.x(), request.z(), request.width(), request.height(), request.bits(), shared, existing != null && !shared ? existing.flags() : 0, new long[0]);
        Claim claim = existing != null && !shared ? shape.withLoaded(Arrays.stream(existing.loaded()).filter(chunk -> shape.touchesChunk(ChunkPos.getX(chunk), ChunkPos.getZ(chunk))).toArray()) : shape;
        int chunks = claim.chunks();
        if (chunks <= 0) {
            return;
        }
        if (!serverClaim && shared) {
            if (chunks > Claim.MAX_SHARED_CHUNKS) {
                Claims.tell(player, "message.foundation.claims.claim_too_big", ChatFormatting.RED, chunks, Claim.MAX_SHARED_CHUNKS);
                return;
            }
            long sharedCount = data.all().stream().filter(other -> other.shared() && other.owner().equals(player.getUUID()) && !other.id().equals(claim.id())).count();
            if (sharedCount >= MAX_SHARED) {
                Claims.tell(player, "message.foundation.claims.share_too_many", ChatFormatting.RED, MAX_SHARED);
                return;
            }
        } else if (!serverClaim) {
            Claims.refreshGranted(player);
            int maxChunks = Claims.maxChunks(data, player.getUUID());
            int maxCount = Claims.maxCount(data, player.getUUID());
            if (chunks > maxChunks) {
                Claims.tell(player, "message.foundation.claims.claim_too_big", ChatFormatting.RED, chunks, maxChunks);
                return;
            }
            int teamMax = PlatformHelper.claimTeamMaxChunks();
            PlayerTeam team = player.getTeam();
            if (teamMax > 0 && team != null) {
                Collection<String> members = team.getPlayers();
                int teamUsed = data.all().stream().filter(other -> !other.shared() && !other.server() && !other.id().equals(claim.id()) && members.contains(other.ownerName())).mapToInt(Claim::chunks).sum();
                if (teamUsed + chunks > teamMax) {
                    Claims.tell(player, "message.foundation.claims.claim_team_too_big", ChatFormatting.RED, Math.max(0, teamMax - teamUsed), teamMax);
                    return;
                }
            }
            long owned = data.all().stream().filter(other -> !other.shared() && other.owner().equals(player.getUUID()) && !other.id().equals(claim.id())).count();
            if (owned >= maxCount) {
                Claims.tell(player, "message.foundation.claims.claim_too_many", ChatFormatting.RED, maxCount);
                return;
            }
        }
        Claim blocking = overlap(data.all(), claim);
        if (blocking != null) {
            Claims.tell(player, "message.foundation.claims.claim_overlap", ChatFormatting.RED, blocking.name(), blocking.ownerName());
            return;
        }
        data.put(claim);
        ClaimSync.sendAll(server);
        Claims.tell(player, !serverClaim && shared ? "message.foundation.claims.area_shared" : "message.foundation.claims.claim_added", ChatFormatting.GREEN, claim.name());
    }

    private static void handleSettings(ServerPlayer player, ClaimSettingsPayload payload) {
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        ClaimData data = ClaimData.get(server);
        Claim claim = data.get(payload.id());
        if (claim == null || claim.shared() || !claim.owner().equals(player.getUUID()) && !player.hasPermissions(2)) {
            return;
        }
        data.put(claim.withFlags(payload.flags()));
        ClaimSync.sendAll(server);
        Claims.tell(player, "message.foundation.claims.claim_settings_saved", ChatFormatting.GREEN, claim.name());
    }

    @Nullable
    static Claim overlap(List<Claim> claims, Claim claim) {
        for (Claim other : claims) {
            if (other.shared() || other.owner().equals(claim.owner()) || !other.dimension().equals(claim.dimension())) {
                continue;
            }
            if (other.x() >= claim.x() + claim.width() * Claim.CELL || claim.x() >= other.x() + other.width() * Claim.CELL || other.z() >= claim.z() + claim.height() * Claim.CELL || claim.z() >= other.z() + other.height() * Claim.CELL) {
                continue;
            }
            int i0 = Math.max(0, Math.floorDiv(other.x() - claim.x(), Claim.CELL));
            int j0 = Math.max(0, Math.floorDiv(other.z() - claim.z(), Claim.CELL));
            int i1 = Math.min(claim.width() - 1, Math.floorDiv(other.x() + other.width() * Claim.CELL - claim.x(), Claim.CELL));
            int j1 = Math.min(claim.height() - 1, Math.floorDiv(other.z() + other.height() * Claim.CELL - claim.z(), Claim.CELL));
            for (int j = j0; j <= j1; j++) {
                for (int i = i0; i <= i1; i++) {
                    if (claim.cell(i, j) && other.contains(claim.x() + i * Claim.CELL + Claim.CELL / 2, claim.z() + j * Claim.CELL + Claim.CELL / 2)) {
                        return other;
                    }
                }
            }
        }
        return null;
    }
}
