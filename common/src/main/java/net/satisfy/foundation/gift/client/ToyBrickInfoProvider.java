package net.satisfy.foundation.gift.client;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.gift.ToyBrickBlock;
import net.satisfy.foundation.overlay.BlockInfoProvider;
import net.satisfy.foundation.overlay.InfoSection;
import net.satisfy.foundation.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ToyBrickInfoProvider implements BlockInfoProvider {
    @Override
    public List<InfoSection> describe(Level level, BlockPos pos, BlockState state, @Nullable BlockHitResult hit) {
        if (!PlatformHelper.showToyBrickInfo() || !(state.getBlock() instanceof ToyBrickBlock)) {
            return List.of();
        }
        return List.of(hint("hint_attach"), hint("hint_take"));
    }

    private static InfoSection hint(String key) {
        return InfoSection.title(Component.translatable("hud.foundation.toy_brick." + key).withStyle(ChatFormatting.GRAY));
    }
}
