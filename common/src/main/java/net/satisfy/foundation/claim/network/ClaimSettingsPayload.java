package net.satisfy.foundation.claim.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.satisfy.foundation.Foundation;
import org.jetbrains.annotations.NotNull;

public record ClaimSettingsPayload(String id, int flags) implements CustomPacketPayload {
    public static final Type<ClaimSettingsPayload> TYPE = new Type<>(Foundation.identifier("claim_settings"));
    public static final StreamCodec<FriendlyByteBuf, ClaimSettingsPayload> CODEC = StreamCodec.of((buf, payload) -> {
        buf.writeUtf(payload.id(), 64);
        buf.writeVarInt(payload.flags());
    }, buf -> new ClaimSettingsPayload(buf.readUtf(64), buf.readVarInt()));

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
