package net.satisfy.foundation.claim.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.satisfy.foundation.Foundation;
import org.jetbrains.annotations.NotNull;

public record ClaimChunkPayload(String id, int chunkX, int chunkZ, boolean load) implements CustomPacketPayload {
    public static final Type<ClaimChunkPayload> TYPE = new Type<>(Foundation.identifier("claim_chunk"));
    public static final StreamCodec<FriendlyByteBuf, ClaimChunkPayload> CODEC = StreamCodec.of((buf, payload) -> {
        buf.writeUtf(payload.id(), 64);
        buf.writeVarInt(payload.chunkX());
        buf.writeVarInt(payload.chunkZ());
        buf.writeBoolean(payload.load());
    }, buf -> new ClaimChunkPayload(buf.readUtf(64), buf.readVarInt(), buf.readVarInt(), buf.readBoolean()));

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
