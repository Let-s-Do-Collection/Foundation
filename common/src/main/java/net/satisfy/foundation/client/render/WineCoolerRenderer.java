package net.satisfy.foundation.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.satisfy.foundation.gift.GiftDecorationBlock;
import net.satisfy.foundation.gift.WineCoolerBlockEntity;
import net.satisfy.foundation.render.ClientUtil;

public class WineCoolerRenderer implements BlockEntityRenderer<WineCoolerBlockEntity> {
    private static final String FAKE_MODEL = "fake_model";
    private static final float BASE = 1.4F / 16.0F;
    private static final float OFFSET = -0.6F / 16.0F;
    private static final float LEAN = 10.0F;

    public WineCoolerRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(WineCoolerBlockEntity entity, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        if (!(entity.getBottle().getItem() instanceof BlockItem item)) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.5F, BASE, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entity.getBlockState().getValue(GiftDecorationBlock.FACING).toYRot()));
        poseStack.translate(OFFSET, 0.0F, 0.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(-LEAN));
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        ClientUtil.renderBlock(visible(item.getBlock().defaultBlockState()), poseStack, buffers, entity);
        poseStack.popPose();
    }

    private static BlockState visible(BlockState state) {
        for (Property<?> property : state.getProperties()) {
            if (property instanceof BooleanProperty fake && property.getName().equals(FAKE_MODEL)) {
                return state.setValue(fake, false);
            }
        }
        return state;
    }
}
