package net.satisfy.foundation.claim.network;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.satisfy.foundation.Foundation;
import net.satisfy.foundation.claim.Claim;
import org.jetbrains.annotations.NotNull;

public record ClaimsPayload(boolean reset, List<String> removed, List<Claim> claims) implements CustomPacketPayload {
    public static final Type<ClaimsPayload> TYPE = new Type<>(Foundation.identifier("claims"));
    public static final StreamCodec<FriendlyByteBuf, ClaimsPayload> CODEC = StreamCodec.of((buf, payload) -> {
        buf.writeBoolean(payload.reset());
        buf.writeCollection(payload.removed(), FriendlyByteBuf::writeUtf);
        buf.writeVarInt(payload.claims().size());
        payload.claims().forEach(claim -> claim.write(buf));
    }, buf -> {
        boolean reset = buf.readBoolean();
        List<String> removed = buf.readList(FriendlyByteBuf::readUtf);
        int size = buf.readVarInt();
        List<Claim> claims = new ArrayList<>();
        for (int i = 0; i < size; i++) {
            claims.add(Claim.read(buf));
        }
        return new ClaimsPayload(reset, removed, claims);
    });

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
