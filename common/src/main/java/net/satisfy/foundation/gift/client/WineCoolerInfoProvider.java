package net.satisfy.foundation.gift.client;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.satisfy.foundation.gift.WineCoolerBlockEntity;
import net.satisfy.foundation.overlay.BlockInfoProvider;
import net.satisfy.foundation.overlay.InfoSection;
import net.satisfy.foundation.platform.PlatformHelper;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class WineCoolerInfoProvider implements BlockInfoProvider {
    @Override
    public List<InfoSection> describe(Level level, BlockPos pos, BlockState state, @Nullable BlockHitResult hit) {
        if (!PlatformHelper.showWineCoolerInfo() || !(level.getBlockEntity(pos) instanceof WineCoolerBlockEntity cooler)) {
            return List.of();
        }
        List<InfoSection> sections = new ArrayList<>();
        if (!cooler.isEmpty()) {
            List<ItemStack> content = new ArrayList<>();
            if (cooler.hasBottle()) {
                content.add(cooler.getBottle());
            }
            if (cooler.hasIce()) {
                content.add(cooler.getIce());
            }
            sections.add(InfoSection.icons(Component.translatable("hud.foundation.wine_cooler.in_cooler"), content, InfoSection.ROW_COLUMNS).withDecorations());
        }
        if (!cooler.hasIce()) {
            sections.add(hint("hint_ice"));
        }
        if (!cooler.hasBottle()) {
            sections.add(hint("hint_bottle"));
        }
        if (!cooler.isEmpty()) {
            sections.add(hint("hint_take"));
        }
        return sections;
    }

    private static InfoSection hint(String key) {
        return InfoSection.title(Component.translatable("hud.foundation.wine_cooler." + key).withStyle(ChatFormatting.GRAY));
    }
}
