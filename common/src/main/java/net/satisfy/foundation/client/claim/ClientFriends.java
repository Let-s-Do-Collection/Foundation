package net.satisfy.foundation.client.claim;

import dev.architectury.networking.NetworkManager;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import net.satisfy.foundation.claim.network.FriendRequestPayload;
import net.satisfy.foundation.claim.network.FriendsPayload;

public final class ClientFriends {
    private static final List<FriendsPayload.Friend> FRIENDS = new ArrayList<>();
    private static int location;

    private ClientFriends() {
    }

    public static void receive(FriendsPayload payload) {
        FRIENDS.clear();
        FRIENDS.addAll(payload.friends());
        location = payload.location();
    }

    public static int location() {
        return location;
    }

    public static void setLocation(int mode) {
        if (available()) {
            location = mode;
            NetworkManager.sendToServer(new FriendRequestPayload(false, "", new UUID(0, 0), mode));
        }
    }

    public static void reset() {
        FRIENDS.clear();
        location = 0;
    }

    public static List<FriendsPayload.Friend> all() {
        return Collections.unmodifiableList(FRIENDS);
    }

    public static boolean contains(UUID id) {
        return FRIENDS.stream().anyMatch(friend -> friend.id().equals(id));
    }

    public static boolean available() {
        return NetworkManager.canServerReceive(FriendRequestPayload.TYPE);
    }

    public static void add(String name) {
        if (available() && !name.isBlank()) {
            NetworkManager.sendToServer(new FriendRequestPayload(false, name.strip(), new UUID(0, 0), -1));
        }
    }

    public static void remove(UUID id) {
        if (available()) {
            NetworkManager.sendToServer(new FriendRequestPayload(true, "", id, -1));
        }
    }
}
