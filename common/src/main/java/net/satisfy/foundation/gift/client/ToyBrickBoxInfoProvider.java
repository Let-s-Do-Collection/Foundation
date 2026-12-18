package net.satisfy.foundation.gift.client;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.gift.ToyBrickBoxBlock;
import net.satisfy.foundation.overlay.BlockInfoProvider;
import net.satisfy.foundation.overlay.InfoSection;
import net.satisfy.foundation.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class ToyBrickBoxInfoProvider implements BlockInfoProvider {
    @Override
    public List<InfoSection> describe(Level level, BlockPos pos, BlockState state, @Nullable BlockHitResult hit) {
        if (!PlatformHelper.showToyBrickInfo() || !(state.getBlock() instanceof ToyBrickBoxBlock)) {
            return List.of();
        }
        int bricks = state.getValue(ToyBrickBoxBlock.BRICKS);
        List<InfoSection> sections = new ArrayList<>();
        if (bricks > 0) {
            sections.add(InfoSection.title(Component.translatable("hud.foundation.toy_brick_box.bricks", bricks, ToyBrickBoxBlock.MAX_BRICKS).withStyle(ChatFormatting.GRAY)));
            sections.add(hint("hint_take"));
        }
        if (bricks < ToyBrickBoxBlock.MAX_BRICKS) {
            sections.add(hint("hint_return"));
        }
        return sections;
    }

    private static InfoSection hint(String key) {
        return InfoSection.title(Component.translatable("hud.foundation.toy_brick_box." + key).withStyle(ChatFormatting.GRAY));
    }
}
