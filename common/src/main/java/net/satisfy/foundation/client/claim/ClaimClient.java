package net.satisfy.foundation.client.claim;

import dev.architectury.networking.NetworkManager;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.satisfy.foundation.claim.Claim;
import net.satisfy.foundation.claim.network.ClaimChunkPayload;
import net.satisfy.foundation.claim.network.ClaimRequestPayload;
import net.satisfy.foundation.claim.network.ClaimSettingsPayload;
import net.satisfy.foundation.claim.network.ClaimsPayload;
import org.jetbrains.annotations.Nullable;

public final class ClaimClient {
    private static final Map<String, Claim> CLAIMS = new HashMap<>();
    private static final List<Consumer<ClaimsPayload>> LISTENERS = new CopyOnWriteArrayList<>();

    private ClaimClient() {
    }

    public static void onChange(Consumer<ClaimsPayload> listener) {
        LISTENERS.add(listener);
    }

    public static void receive(ClaimsPayload payload) {
        if (payload.reset()) {
            CLAIMS.clear();
        }
        for (String id : payload.removed()) {
            CLAIMS.remove(id);
        }
        for (Claim claim : payload.claims()) {
            CLAIMS.put(claim.id(), claim);
        }
        for (Consumer<ClaimsPayload> listener : LISTENERS) {
            listener.accept(payload);
        }
    }

    public static void reset() {
        CLAIMS.clear();
        ClaimsPayload cleared = new ClaimsPayload(true, List.of(), List.of());
        for (Consumer<ClaimsPayload> listener : LISTENERS) {
            listener.accept(cleared);
        }
    }

    @Nullable
    public static UUID self() {
        Minecraft mc = Minecraft.getInstance();
        return mc.player == null ? null : mc.player.getUUID();
    }

    @Nullable
    public static Claim claim(String id) {
        return CLAIMS.get(id);
    }

    public static Collection<Claim> all() {
        return Collections.unmodifiableCollection(CLAIMS.values());
    }

    @Nullable
    public static Claim at(String dimension, int x, int z) {
        for (Claim claim : CLAIMS.values()) {
            if (claim.dimension().equals(dimension) && claim.contains(x, z)) {
                return claim;
            }
        }
        return null;
    }

    public static List<Claim> in(String dimension) {
        List<Claim> out = new ArrayList<>();
        for (Claim claim : CLAIMS.values()) {
            if (claim.dimension().equals(dimension)) {
                out.add(claim);
            }
        }
        return out;
    }

    public static boolean canRequest() {
        return NetworkManager.canServerReceive(ClaimRequestPayload.TYPE);
    }

    public static boolean request(Claim claim) {
        if (!canRequest()) {
            return false;
        }
        NetworkManager.sendToServer(new ClaimRequestPayload(false, claim));
        return true;
    }

    public static void remove(String id, String dimension) {
        if (CLAIMS.containsKey(id) && canRequest()) {
            NetworkManager.sendToServer(new ClaimRequestPayload(true, new Claim(id, new UUID(0, 0), "", "", 0, dimension, 0, 0, 0, 0, new byte[0], false, 0, new long[0])));
        }
    }

    public static boolean canConfigure(@Nullable Claim claim) {
        Minecraft mc = Minecraft.getInstance();
        return claim != null && !claim.shared() && mc.player != null && (claim.owner().equals(mc.player.getUUID()) || mc.player.hasPermissions(2)) && NetworkManager.canServerReceive(ClaimSettingsPayload.TYPE);
    }

    public static void configure(Claim claim, int flags) {
        if (canConfigure(claim)) {
            NetworkManager.sendToServer(new ClaimSettingsPayload(claim.id(), flags));
        }
    }

    public static int loadedBy(UUID owner) {
        int count = 0;
        for (Claim claim : CLAIMS.values()) {
            if (!claim.shared() && claim.owner().equals(owner)) {
                count += claim.loaded().length;
            }
        }
        return count;
    }

    public static void setLoaded(Claim claim, int chunkX, int chunkZ, boolean load) {
        if (canConfigure(claim) && NetworkManager.canServerReceive(ClaimChunkPayload.TYPE)) {
            NetworkManager.sendToServer(new ClaimChunkPayload(claim.id(), chunkX, chunkZ, load));
        }
    }
}
