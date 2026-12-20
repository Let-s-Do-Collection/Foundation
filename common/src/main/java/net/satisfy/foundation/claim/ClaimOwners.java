package net.satisfy.foundation.claim;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.Nullable;

public final class ClaimOwners {
    private static final List<ClaimOwner> OWNERS = new CopyOnWriteArrayList<>();

    private ClaimOwners() {
    }

    public static void register(ClaimOwner owner) {
        OWNERS.add(owner);
    }

    public static boolean any() {
        return !OWNERS.isEmpty();
    }

    public static boolean handles(UUID owner) {
        for (ClaimOwner entry : OWNERS) {
            if (entry.handles(owner)) {
                return true;
            }
        }
        return false;
    }

    public static boolean isMember(@Nullable MinecraftServer server, UUID owner, UUID player) {
        if (server == null) {
            return false;
        }
        for (ClaimOwner entry : OWNERS) {
            if (entry.handles(owner) && entry.isMember(server, owner, player)) {
                return true;
            }
        }
        return false;
    }

    public static boolean protects(Claim claim) {
        return handles(claim.owner());
    }
}
