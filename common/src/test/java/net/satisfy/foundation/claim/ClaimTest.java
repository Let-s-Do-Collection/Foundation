package net.satisfy.foundation.claim;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import java.util.Random;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

class ClaimTest {
    private static void assertSame(Claim expected, Claim actual) {
        assertEquals(expected.save(), actual.save());
    }

    private static Claim sample() {
        return new Claim("id", TestClaims.OWNER, "Owner", "Home", 0xABCDEF, TestClaims.OVERWORLD, -33, 70, 9, 9, new byte[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 1}, false, Claim.PVP | Claim.MACHINES, new long[]{7, -7});
    }

    @Test
    void countsExactlyTheCellsInside() {
        Random random = new Random(1);
        for (int run = 0; run < 500; run++) {
            int width = 1 + random.nextInt(40);
            int height = 1 + random.nextInt(40);
            byte[] bits = new byte[(width * height + 7) / 8];
            random.nextBytes(bits);
            Claim claim = TestClaims.of("id", TestClaims.OWNER, TestClaims.OVERWORLD, 0, 0, width, height, bits, false);
            int expected = 0;
            for (int j = 0; j < height; j++) {
                for (int i = 0; i < width; i++) {
                    expected += claim.cell(i, j) ? 1 : 0;
                }
            }
            assertEquals(expected, claim.cellCount());
        }
    }

    @Test
    void containsStopsAtTheBorder() {
        Claim claim = TestClaims.square("id", TestClaims.OWNER, -8, -8, 4);
        assertTrue(claim.contains(-8, -8));
        assertTrue(claim.contains(7, 7));
        assertFalse(claim.contains(-9, 0));
        assertFalse(claim.contains(8, 0));
        assertFalse(claim.contains(0, 8));
    }

    @Test
    void touchesOnlyItsOwnChunks() {
        Claim claim = TestClaims.square("id", TestClaims.OWNER, -16, -16, 4);
        assertTrue(claim.touchesChunk(-1, -1));
        assertFalse(claim.touchesChunk(0, 0));
        assertEquals(1, claim.chunks());
    }

    @Test
    void shortBitsNeverReadOutside() {
        Claim claim = TestClaims.of("id", TestClaims.OWNER, TestClaims.OVERWORLD, 0, 0, 100, 100, new byte[]{(byte) 0xFF}, false);
        assertEquals(8, claim.cellCount());
        assertFalse(claim.cell(99, 99));
    }

    @Test
    void survivesSavingAndNetwork() {
        Claim claim = sample();
        assertSame(claim, Claim.load(claim.save()));
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        claim.write(buf);
        assertSame(claim, Claim.read(buf));
        assertEquals(0, buf.readableBytes());
    }

    @Test
    void brokenCellDataBecomesEmpty() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        buf.writeByteArray(new byte[]{1, 2, 3, 4});
        assertArrayEquals(new byte[16], ClaimBits.read(buf, 16));
    }

    @Test
    void oversizedCellDataIsCutOrRejected() {
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        ClaimBits.write(buf, new byte[1000]);
        assertEquals(16, ClaimBits.read(buf, 16).length);
        ClaimBits.write(buf, new byte[100_000]);
        assertThrows(DecoderException.class, () -> ClaimBits.read(buf, 16));
    }

    @Test
    void unknownFlagsAreDropped() {
        CompoundTag tag = sample().save();
        tag.putInt("flags", -1);
        assertEquals(Claim.ALL_FLAGS, Claim.load(tag).flags());
        assertEquals(Claim.ALL_FLAGS, sample().withFlags(-1).flags());
    }

    @Test
    void rulesDoNotOverwriteEachOther() {
        for (Claim.Rule rule : Claim.Rule.values()) {
            for (Claim.Access access : Claim.Access.values()) {
                int flags = rule.write(Claim.ALL_FLAGS & 0x3F, access);
                assertEquals(access, rule.read(flags));
                assertEquals(0x3F, flags & 0x3F);
                for (Claim.Rule other : Claim.Rule.values()) {
                    if (other != rule) {
                        assertEquals(other.read(0), other.read(flags));
                    }
                }
            }
        }
    }
}
