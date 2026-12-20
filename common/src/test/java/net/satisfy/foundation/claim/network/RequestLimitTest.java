package net.satisfy.foundation.claim.network;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class RequestLimitTest {
    @Test
    void limitsEachPlayerOnTheirOwn() {
        RequestLimit limit = new RequestLimit(2, 60_000);
        UUID first = new UUID(0, 1);
        UUID second = new UUID(0, 2);
        assertTrue(limit.allow(first));
        assertTrue(limit.allow(first));
        assertFalse(limit.allow(first));
        assertTrue(limit.allow(second));
        limit.forget(first);
        assertTrue(limit.allow(first));
    }
}
