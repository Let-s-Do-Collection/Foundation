package net.satisfy.foundation.claim.network;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class RequestLimit {
    private final int max;
    private final long window;
    private final Map<UUID, Deque<Long>> recent = new HashMap<>();

    public RequestLimit(int max, long window) {
        this.max = max;
        this.window = window;
    }

    public boolean allow(UUID player) {
        long now = System.currentTimeMillis();
        Deque<Long> times = recent.computeIfAbsent(player, key -> new ArrayDeque<>());
        while (!times.isEmpty() && now - times.peekFirst() > window) {
            times.pollFirst();
        }
        if (times.size() >= max) {
            return false;
        }
        times.addLast(now);
        return true;
    }

    public void forget(UUID player) {
        recent.remove(player);
    }
}
