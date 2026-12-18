package net.satisfy.foundation.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.foundation.gift.GiftDecorationBlock;
import net.satisfy.foundation.gift.ToyBrickBoxBlockEntity;

public class ToyBrickBoxRenderer implements BlockEntityRenderer<ToyBrickBoxBlockEntity> {
    private static final float PIXEL = 1.0F / 16.0F;
    private static final float WIGGLES = 4.0F;
    private static final float WIGGLE_ANGLE = 7.0F;
    private static final float WIGGLE_HOP = 1.5F * PIXEL;
    private static final float TIP_ANGLE = 16.0F;
    private static final float TIP_RATTLE = 2.0F;
    private static final float TIP_EDGE = 6.0F * PIXEL;
    private static final float PLOP_SQUASH = 0.22F;
    private static final float SETTLE_TURNS = 3.0F;
    private static final float SETTLE_ANGLE = 9.0F;
    private static final float SETTLE_HOP = 2.0F * PIXEL;

    private final BlockRenderDispatcher dispatcher;

    public ToyBrickBoxRenderer(BlockEntityRendererProvider.Context context) {
        this.dispatcher = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(ToyBrickBoxBlockEntity entity, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        float progress = entity.getProgress(partialTick);
        BlockState state = entity.getBlockState();
        float facing = state.getValue(GiftDecorationBlock.FACING).toYRot();
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing));
        if (progress > 0.0F) {
            animate(entity.getAnimation(), progress, poseStack);
        }
        poseStack.mulPose(Axis.YP.rotationDegrees(facing));
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        this.dispatcher.getModelRenderer().renderModel(poseStack.last(), buffers.getBuffer(ItemBlockRenderTypes.getRenderType(state, false)), state, this.dispatcher.getBlockModel(state), 1.0F, 1.0F, 1.0F, light, overlay);
        poseStack.popPose();
    }

    private static void animate(int animation, float progress, PoseStack poseStack) {
        float fade = 1.0F - progress;
        float arc = Mth.sin(progress * Mth.PI);
        switch (animation) {
            case ToyBrickBoxBlockEntity.TIP -> {
                float angle = arc * arc * TIP_ANGLE + Mth.sin(progress * 6.0F * Mth.PI) * TIP_RATTLE * arc;
                poseStack.translate(0.0F, 0.0F, TIP_EDGE);
                poseStack.mulPose(Axis.XP.rotationDegrees(angle));
                poseStack.translate(0.0F, 0.0F, -TIP_EDGE);
            }
            case ToyBrickBoxBlockEntity.PLOP -> {
                float squash = Mth.sin(progress * Mth.TWO_PI) * fade * PLOP_SQUASH;
                poseStack.scale(1.0F + squash * 0.5F, 1.0F - squash, 1.0F + squash * 0.5F);
            }
            case ToyBrickBoxBlockEntity.SETTLE -> {
                poseStack.translate(0.0F, Mth.sin(Math.min(progress * 2.0F, 1.0F) * Mth.PI) * SETTLE_HOP, 0.0F);
                poseStack.mulPose(Axis.YP.rotationDegrees(Mth.sin(progress * SETTLE_TURNS * Mth.TWO_PI) * SETTLE_ANGLE * fade));
            }
            default -> {
                poseStack.translate(0.0F, arc * WIGGLE_HOP, 0.0F);
                poseStack.mulPose(Axis.ZP.rotationDegrees(Mth.sin(progress * WIGGLES * Mth.TWO_PI) * WIGGLE_ANGLE * fade));
            }
        }
    }
}
