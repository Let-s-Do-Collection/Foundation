package net.satisfy.foundation.gift;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import dev.architectury.platform.Platform;
import io.netty.buffer.ByteBuf;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.satisfy.foundation.overlay.BlockNotice;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.satisfy.foundation.registry.FoundationItems;

import java.util.List;

public record GiftSeal(String owner, String code) {
    public static final Codec<GiftSeal> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.string(1, 32).fieldOf("owner").forGetter(GiftSeal::owner),
            Codec.string(1, 128).fieldOf("code").forGetter(GiftSeal::code)
    ).apply(instance, GiftSeal::new));

    public static final StreamCodec<ByteBuf, GiftSeal> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(32), GiftSeal::owner,
            ByteBufCodecs.stringUtf8(128), GiftSeal::code,
            GiftSeal::new
    );

    public static boolean isEarned(ItemStack stack) {
        if (Platform.isDevelopmentEnvironment()) {
            return true;
        }
        GiftSeal seal = stack.get(FoundationItems.GIFT_SEAL.get());
        if (seal == null || !GiftCodes.isValid(seal.owner, seal.code)) {
            return false;
        }
        Season season = Season.byName(GiftCodes.season(seal.code));
        return season != null && season.includes(stack.getItem());
    }

    public static void dissolveUnlessEarned(ItemStack stack, Level level, Entity entity) {
        if (level.isClientSide || isEarned(stack)) {
            return;
        }
        Component name = stack.getHoverName();
        stack.setCount(0);
        if (entity instanceof ServerPlayer player) {
            BlockNotice.send(player, BlockPos.containing(player.getEyePosition().add(player.getLookAngle().scale(3.0D))), Component.translatable("message.foundation.gift.not_earned", name).withStyle(ChatFormatting.RED));
        }
    }

    public static void appendTooltip(ItemStack stack, List<Component> tooltip) {
        GiftSeal seal = stack.get(FoundationItems.GIFT_SEAL.get());
        if (seal != null) {
            tooltip.add(Component.translatable("tooltip.foundation.gift.found_by", seal.owner).withStyle(ChatFormatting.GRAY));
        }
    }
}
