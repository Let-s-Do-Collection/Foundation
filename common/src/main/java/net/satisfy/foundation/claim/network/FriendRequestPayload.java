package net.satisfy.foundation.claim.network;

import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.satisfy.foundation.Foundation;
import org.jetbrains.annotations.NotNull;

public record FriendRequestPayload(boolean remove, String name, UUID id, int location) implements CustomPacketPayload {
    public static final Type<FriendRequestPayload> TYPE = new Type<>(Foundation.identifier("friend_request"));
    public static final StreamCodec<FriendlyByteBuf, FriendRequestPayload> CODEC = StreamCodec.of((buf, payload) -> {
        buf.writeBoolean(payload.remove());
        buf.writeUtf(payload.name(), 16);
        buf.writeUUID(payload.id());
        buf.writeVarInt(payload.location() + 1);
    }, buf -> new FriendRequestPayload(buf.readBoolean(), buf.readUtf(16), buf.readUUID(), buf.readVarInt() - 1));

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
