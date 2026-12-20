package net.satisfy.foundation.claim;

import java.util.Arrays;
import java.util.UUID;

public final class TestClaims {
    public static final String OVERWORLD = "minecraft:overworld";
    public static final UUID OWNER = new UUID(1, 1);
    public static final UUID OTHER = new UUID(2, 2);

    private TestClaims() {
    }

    public static Claim square(String id, UUID owner, int x, int z, int cells) {
        byte[] bits = new byte[(cells * cells + 7) / 8];
        Arrays.fill(bits, (byte) 0xFF);
        return of(id, owner, OVERWORLD, x, z, cells, cells, bits, false);
    }

    public static Claim of(String id, UUID owner, String dimension, int x, int z, int width, int height, byte[] bits, boolean shared) {
        return new Claim(id, owner, "Owner", "Home", 0x336699, dimension, x, z, width, height, bits, shared, 0, new long[0]);
    }
}
