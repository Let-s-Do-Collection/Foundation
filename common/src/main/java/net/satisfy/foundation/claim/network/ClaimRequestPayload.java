package net.satisfy.foundation.claim.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.satisfy.foundation.Foundation;
import net.satisfy.foundation.claim.Claim;
import org.jetbrains.annotations.NotNull;

public record ClaimRequestPayload(boolean remove, Claim claim) implements CustomPacketPayload {
    public static final Type<ClaimRequestPayload> TYPE = new Type<>(Foundation.identifier("claim_request"));
    public static final StreamCodec<FriendlyByteBuf, ClaimRequestPayload> CODEC = StreamCodec.of((buf, payload) -> {
        buf.writeBoolean(payload.remove());
        payload.claim().write(buf);
    }, buf -> new ClaimRequestPayload(buf.readBoolean(), Claim.read(buf)));

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
