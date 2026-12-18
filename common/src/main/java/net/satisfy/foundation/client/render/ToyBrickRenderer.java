package net.satisfy.foundation.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.satisfy.foundation.client.GiftColors;
import net.satisfy.foundation.gift.PlacedBrick;
import net.satisfy.foundation.gift.ToyBrickBlockEntity;

public class ToyBrickRenderer implements BlockEntityRenderer<ToyBrickBlockEntity> {
    private final BlockRenderDispatcher dispatcher;

    public ToyBrickRenderer(BlockEntityRendererProvider.Context context) {
        this.dispatcher = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(ToyBrickBlockEntity entity, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        BlockPos pos = entity.getBlockPos();
        for (PlacedBrick brick : entity.getBricks()) {
            if (!brick.owner().equals(pos)) {
                continue;
            }
            BlockState state = entity.getBlockState();
            int color = GiftColors.brick(brick.color());
            Vec3 center = brick.bounds().getBottomCenter().subtract(Vec3.atLowerCornerOf(pos));
            poseStack.pushPose();
            poseStack.translate(center.x, center.y, center.z);
            if (brick.alongX()) {
                poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
            }
            poseStack.translate(-0.5F, 0.0F, -0.5F);
            this.dispatcher.getModelRenderer().renderModel(poseStack.last(), buffers.getBuffer(ItemBlockRenderTypes.getRenderType(state, false)), state, this.dispatcher.getBlockModel(state),
                    (color >> 16 & 0xFF) / 255.0F, (color >> 8 & 0xFF) / 255.0F, (color & 0xFF) / 255.0F, light, overlay);
            poseStack.popPose();
        }
    }

    @Override
    public boolean shouldRenderOffScreen(ToyBrickBlockEntity entity) {
        return true;
    }
}
