package net.satisfy.foundation.claim;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import io.netty.buffer.Unpooled;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.FriendlyByteBuf;
import net.satisfy.foundation.claim.network.ClaimsPayload;
import org.junit.jupiter.api.Test;

class ClaimSyncTest {
    private final Claim first = TestClaims.square("a", TestClaims.OWNER, 0, 0, 4);
    private final Claim second = TestClaims.square("b", TestClaims.OWNER, 64, 0, 4);

    @Test
    void firstSyncResetsEvenWithoutClaims() {
        List<ClaimsPayload> packets = ClaimSync.changes(null, List.of());
        assertEquals(1, packets.size());
        assertTrue(packets.get(0).reset());
    }

    @Test
    void nothingChangedSendsNothing() {
        assertTrue(ClaimSync.changes(Map.of("a", first), List.of(first)).isEmpty());
    }

    @Test
    void sendsOnlyTheDifference() {
        List<ClaimsPayload> packets = ClaimSync.changes(Map.of("a", first, "b", second), List.of(first.withName("New")));
        assertEquals(1, packets.size());
        assertFalse(packets.get(0).reset());
        assertEquals(List.of("b"), packets.get(0).removed());
        assertEquals("New", packets.get(0).claims().get(0).name());
    }

    @Test
    void manyClaimsAreSplitWithoutLoss() {
        List<Claim> claims = new ArrayList<>();
        for (int i = 0; i < ClaimSync.CLAIMS_PER_PACKET * 2 + 1; i++) {
            claims.add(TestClaims.square("id" + i, TestClaims.OWNER, i * 64, 0, 4));
        }
        List<ClaimsPayload> packets = ClaimSync.changes(null, claims);
        assertEquals(3, packets.size());
        Map<String, Claim> received = new HashMap<>();
        for (ClaimsPayload payload : packets) {
            FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
            ClaimsPayload.CODEC.encode(buf, payload);
            ClaimsPayload decoded = ClaimsPayload.CODEC.decode(buf);
            assertEquals(0, buf.readableBytes());
            if (decoded.reset()) {
                received.clear();
            }
            decoded.claims().forEach(claim -> received.put(claim.id(), claim));
        }
        assertEquals(claims.size(), received.size());
    }
}
