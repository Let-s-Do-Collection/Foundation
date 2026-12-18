package net.satisfy.foundation.gift;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import dev.architectury.event.events.common.CommandRegistrationEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class RedeemCommand {
    private static final SimpleCommandExceptionType INVALID = new SimpleCommandExceptionType(Component.translatable("commands.foundation.redeem.invalid"));
    private static final SimpleCommandExceptionType ALREADY_REDEEMED = new SimpleCommandExceptionType(Component.translatable("commands.foundation.redeem.already_redeemed"));

    private RedeemCommand() {
    }

    public static void init() {
        CommandRegistrationEvent.EVENT.register((dispatcher, registry, selection) -> dispatcher.register(
                Commands.literal("letsdo").then(Commands.literal("redeem").then(Commands.argument("code", StringArgumentType.greedyString())
                        .executes(context -> redeem(context.getSource(), StringArgumentType.getString(context, "code").trim()))))));
    }

    private static int redeem(CommandSourceStack source, String code) throws CommandSyntaxException {
        ServerPlayer player = source.getPlayerOrException();
        String owner = player.getGameProfile().getName();
        Season season = GiftCodes.isValid(owner, code) ? Season.byName(GiftCodes.season(code)) : null;
        if (season == null) {
            throw INVALID.create();
        }
        if (!RedeemedGifts.get(source.getServer()).redeem(player.getUUID(), GiftCodes.event(code))) {
            throw ALREADY_REDEEMED.create();
        }
        ItemStack present = season.createPresent(new GiftSeal(owner, code));
        Component name = present.getHoverName();
        if (!player.getInventory().add(present)) {
            player.drop(present, false);
        }
        source.sendSuccess(() -> Component.translatable("commands.foundation.redeem.success", name).withStyle(ChatFormatting.GREEN), false);
        return 1;
    }
}
