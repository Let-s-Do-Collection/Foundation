package net.satisfy.foundation.client.gui.recipebook;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

final class PaperTextGraphics extends GuiGraphics {
    private static final int VANILLA_CURSOR_COLOR = 0xFFD0D0D0;

    private final int cursorColor;

    PaperTextGraphics(Minecraft minecraft, GuiGraphics parent, int cursorColor) {
        super(minecraft, parent.bufferSource());
        this.cursorColor = cursorColor;
        pose().last().pose().set(parent.pose().last().pose());
        pose().last().normal().set(parent.pose().last().normal());
    }

    @Override
    public int drawString(Font font, String text, int x, int y, int color, boolean shadow) {
        return super.drawString(font, text, x, y, color, false);
    }

    @Override
    public int drawString(Font font, FormattedCharSequence text, int x, int y, int color, boolean shadow) {
        return super.drawString(font, text, x, y, color, false);
    }

    @Override
    public int drawString(Font font, Component text, int x, int y, int color, boolean shadow) {
        return super.drawString(font, text, x, y, color, false);
    }

    @Override
    public void fill(RenderType renderType, int minX, int minY, int maxX, int maxY, int color) {
        super.fill(renderType, minX, minY, maxX, maxY, color == VANILLA_CURSOR_COLOR ? cursorColor : color);
    }
}
