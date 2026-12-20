package net.satisfy.foundation.claim;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import org.junit.jupiter.api.Test;

class ClaimOwnersTest {
    private static final UUID HOUSE = UUID.fromString("00000000-0000-0000-0000-00000000aaaa");

    @Test
    void registeredOwnerIsHandled() {
        ClaimOwners.register(new ClaimOwner() {
            @Override
            public boolean handles(UUID owner) {
                return HOUSE.equals(owner);
            }

            @Override
            public boolean isMember(MinecraftServer server, UUID owner, UUID player) {
                return true;
            }
        });
        assertTrue(ClaimOwners.any());
        assertTrue(ClaimOwners.handles(HOUSE));
        assertFalse(ClaimOwners.handles(TestClaims.OWNER));
        assertFalse(ClaimOwners.isMember(null, HOUSE, TestClaims.OTHER));
    }
}
