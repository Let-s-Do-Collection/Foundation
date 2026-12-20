package net.satisfy.foundation.claim;

import java.util.UUID;
import net.minecraft.server.MinecraftServer;

public interface ClaimOwner {
    boolean handles(UUID owner);

    boolean isMember(MinecraftServer server, UUID owner, UUID player);
}
