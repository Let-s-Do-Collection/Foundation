package net.satisfy.foundation.claim.network;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.satisfy.foundation.Foundation;
import org.jetbrains.annotations.NotNull;

public record FriendsPayload(List<Friend> friends, int location) implements CustomPacketPayload {
    private static final int MAX = 256;
    public static final Type<FriendsPayload> TYPE = new Type<>(Foundation.identifier("friends"));
    public static final StreamCodec<FriendlyByteBuf, FriendsPayload> CODEC = StreamCodec.of((buf, payload) -> {
        buf.writeVarInt(payload.friends().size());
        for (Friend friend : payload.friends()) {
            buf.writeUUID(friend.id());
            buf.writeUtf(friend.name(), 16);
        }
        buf.writeVarInt(payload.location());
    }, buf -> {
        int size = Math.min(MAX, buf.readVarInt());
        List<Friend> friends = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            friends.add(new Friend(buf.readUUID(), buf.readUtf(16)));
        }
        return new FriendsPayload(friends, buf.readVarInt());
    });

    public record Friend(UUID id, String name) {
    }

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
