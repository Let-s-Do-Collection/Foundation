package net.satisfy.foundation.client;

import dev.architectury.registry.client.rendering.ColorHandlerRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.DyeColor;
import net.satisfy.foundation.gift.ToyBrickBlock;
import net.satisfy.foundation.registry.FoundationBlocks;
import net.satisfy.foundation.registry.FoundationItems;

public final class GiftColors {
    private static final int RED = 0xD23C32;
    private static final int GREEN = 0x3FA33A;
    private static final int YELLOW = 0xF2C230;

    private GiftColors() {
    }

    public static int brick(DyeColor color) {
        return switch (color) {
            case GREEN -> GREEN;
            case YELLOW -> YELLOW;
            default -> RED;
        };
    }

    public static void init() {
        ColorHandlerRegistry.registerBlockColors((state, level, pos, tintIndex) -> brick(state.getValue(ToyBrickBlock.COLOR)), FoundationBlocks.TOY_BRICK);
        ColorHandlerRegistry.registerItemColors((stack, tintIndex) -> FastColor.ARGB32.opaque(brick(stack.getOrDefault(DataComponents.BASE_COLOR, DyeColor.RED))),
                FoundationItems.TOY_BRICK);
    }
}
