package net.satisfy.foundation.claim;

import java.util.UUID;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;

public record Claim(String id, UUID owner, String ownerName, String name, int color, String dimension, int x, int z, int width, int height, byte[] bits, boolean shared, int flags, long[] loaded) {
    public static final int MAX_LOADED = 64;
    public static final int PVP = 1;
    public static final int PUBLIC_DOORS = 2;
    public static final int PUBLIC_CONTAINERS = 4;
    public static final int EXPLOSIONS = 8;
    public static final int MOB_GRIEFING = 16;
    public static final int MACHINES = 32;
    public static final int ALL_FLAGS = PVP | PUBLIC_DOORS | PUBLIC_CONTAINERS | EXPLOSIONS | MOB_GRIEFING | MACHINES | 0x3FF << 8;
    public static final int CELL = 4;
    public static final UUID SERVER = new UUID(0L, 1L);
    public static final String SERVER_NAME = "Server";
    public static final int MAX_SIDE = 2048;
    public static final int MAX_PLAYER_SIDE = 1024;
    public static final int MAX_SHARED_CHUNKS = 8192;

    public boolean cell(int i, int j) {
        if (i < 0 || j < 0 || i >= width || j >= height) {
            return false;
        }
        int bit = j * width + i;
        return (bit >> 3) < bits.length && (bits[bit >> 3] >> (bit & 7) & 1) != 0;
    }

    public boolean contains(int worldX, int worldZ) {
        return cell(Math.floorDiv(worldX - x, CELL), Math.floorDiv(worldZ - z, CELL));
    }

    public int cellCount() {
        int total = width * height;
        int count = 0;
        for (int i = 0; i < Math.min(bits.length, total >> 3); i++) {
            count += Integer.bitCount(bits[i] & 0xFF);
        }
        if ((total & 7) != 0 && total >> 3 < bits.length) {
            count += Integer.bitCount(bits[total >> 3] & (1 << (total & 7)) - 1);
        }
        return count;
    }

    public int chunks() {
        return (cellCount() * CELL * CELL + 255) / 256;
    }

    public boolean server() {
        return SERVER.equals(owner);
    }

    public int centerX() {
        return x + width * CELL / 2;
    }

    public int centerZ() {
        return z + height * CELL / 2;
    }

    public Claim withOwner(UUID owner, String ownerName) {
        return new Claim(id, owner, ownerName, name, color, dimension, x, z, width, height, bits, shared, flags, loaded);
    }

    public Claim withName(String name) {
        return new Claim(id, owner, ownerName, name, color, dimension, x, z, width, height, bits, shared, flags, loaded);
    }

    public Claim withFlags(int flags) {
        return new Claim(id, owner, ownerName, name, color, dimension, x, z, width, height, bits, shared, flags & ALL_FLAGS, loaded);
    }

    public Claim withLoaded(long[] loaded) {
        return new Claim(id, owner, ownerName, name, color, dimension, x, z, width, height, bits, shared, flags, loaded);
    }

    public boolean isLoaded(long chunk) {
        for (long value : loaded) {
            if (value == chunk) {
                return true;
            }
        }
        return false;
    }

    public boolean touchesChunk(int chunkX, int chunkZ) {
        for (int dz = CELL / 2; dz < 16; dz += CELL) {
            for (int dx = CELL / 2; dx < 16; dx += CELL) {
                if (contains(chunkX * 16 + dx, chunkZ * 16 + dz)) {
                    return true;
                }
            }
        }
        return false;
    }

    public boolean has(int flag) {
        return (flags & flag) != 0;
    }

    public enum Access {
        EVERYONE,
        FRIENDS,
        OWNER
    }

    public enum Rule {
        BUILD(8, Access.FRIENDS),
        USE(10, Access.FRIENDS),
        CREATURES(12, Access.FRIENDS),
        OBJECTS(14, Access.FRIENDS),
        VISIBILITY(16, Access.EVERYONE);

        private final int shift;
        private final Access fallback;

        Rule(int shift, Access fallback) {
            this.shift = shift;
            this.fallback = fallback;
        }

        public Access read(int flags) {
            int value = flags >> shift & 3;
            return value == 0 ? fallback : Access.values()[value - 1];
        }

        public int write(int flags, Access access) {
            int cleared = flags & ~(3 << shift);
            return access == fallback ? cleared : cleared | (access.ordinal() + 1) << shift;
        }
    }

    public Access access(Rule rule) {
        return rule.read(flags);
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("id", id);
        tag.putUUID("owner", owner);
        tag.putString("ownerName", ownerName);
        tag.putString("name", name);
        tag.putInt("color", color);
        tag.putString("dimension", dimension);
        tag.putInt("x", x);
        tag.putInt("z", z);
        tag.putInt("width", width);
        tag.putInt("height", height);
        tag.putByteArray("bits", bits);
        tag.putBoolean("shared", shared);
        tag.putInt("flags", flags);
        tag.putLongArray("loaded", loaded);
        return tag;
    }

    public static Claim load(CompoundTag tag) {
        return new Claim(tag.getString("id"), tag.getUUID("owner"), tag.getString("ownerName"), tag.getString("name"), tag.getInt("color"), tag.getString("dimension"), tag.getInt("x"), tag.getInt("z"), tag.getInt("width"), tag.getInt("height"), tag.getByteArray("bits"), tag.getBoolean("shared"), tag.getInt("flags") & ALL_FLAGS, tag.getLongArray("loaded"));
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeUtf(id);
        buf.writeUUID(owner);
        buf.writeUtf(ownerName);
        buf.writeUtf(name);
        buf.writeInt(color);
        buf.writeUtf(dimension);
        buf.writeInt(x);
        buf.writeInt(z);
        buf.writeVarInt(width);
        buf.writeVarInt(height);
        ClaimBits.write(buf, bits);
        buf.writeBoolean(shared);
        buf.writeVarInt(flags);
        buf.writeLongArray(loaded);
    }

    public static Claim read(FriendlyByteBuf buf) {
        String id = buf.readUtf();
        UUID owner = buf.readUUID();
        String ownerName = buf.readUtf();
        String name = buf.readUtf();
        int color = buf.readInt();
        String dimension = buf.readUtf();
        int x = buf.readInt();
        int z = buf.readInt();
        int width = Math.max(0, Math.min(MAX_SIDE, buf.readVarInt()));
        int height = Math.max(0, Math.min(MAX_SIDE, buf.readVarInt()));
        byte[] bits = ClaimBits.read(buf, (width * height + 7) / 8);
        return new Claim(id, owner, ownerName, name, color, dimension, x, z, width, height, bits, buf.readBoolean(), buf.readVarInt() & ALL_FLAGS, buf.readLongArray(null, MAX_LOADED));
    }
}
