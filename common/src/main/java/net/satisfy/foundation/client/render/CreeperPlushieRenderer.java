package net.satisfy.foundation.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.satisfy.foundation.gift.CreeperPlushieBlockEntity;

public class CreeperPlushieRenderer implements BlockEntityRenderer<CreeperPlushieBlockEntity> {
    private static final float FLASHES = 10.0F;
    private final BlockRenderDispatcher dispatcher;

    public CreeperPlushieRenderer(BlockEntityRendererProvider.Context context) {
        this.dispatcher = context.getBlockRenderDispatcher();
    }

    @Override
    public void render(CreeperPlushieBlockEntity entity, float partialTick, PoseStack poseStack, MultiBufferSource buffers, int light, int overlay) {
        float squeeze = Mth.sin(entity.getProgress(CreeperPlushieBlockEntity.SQUEEZE, partialTick) * Mth.PI);
        float prank = entity.getProgress(CreeperPlushieBlockEntity.PRANK, partialTick);
        float swell = prank * prank;
        float wobble = 1.0F + Mth.sin(prank * 50.0F) * swell * 0.03F;
        float width = (1.0F + squeeze * 0.2F + swell * 0.35F) * wobble;
        float height = (1.0F - squeeze * 0.4F + swell * 0.2F) / wobble;
        boolean flash = (int) (prank * FLASHES) % 2 == 1;
        BlockState state = entity.getBlockState();
        poseStack.pushPose();
        poseStack.translate(0.5F, 0.0F, 0.5F);
        poseStack.scale(width, height, width);
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        this.dispatcher.getModelRenderer().renderModel(poseStack.last(), buffers.getBuffer(ItemBlockRenderTypes.getRenderType(state, false)), state, this.dispatcher.getBlockModel(state), 1.0F, 1.0F, 1.0F, light, flash ? OverlayTexture.pack(OverlayTexture.u(0.8F), OverlayTexture.v(false)) : OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    @Override
    public boolean shouldRenderOffScreen(CreeperPlushieBlockEntity entity) {
        return true;
    }
}
