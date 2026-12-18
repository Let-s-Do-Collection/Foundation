package net.satisfy.foundation.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.satisfy.foundation.client.GiftColors;
import net.satisfy.foundation.gift.PlacedBrick;
import net.satisfy.foundation.gift.ToyBrickBlock;
import net.satisfy.foundation.gift.ToyBrickItem;
import net.satisfy.foundation.registry.FoundationBlocks;

public final class ToyBrickPreview {
    private static final float ALPHA = 0.55F;
    private static final RenderType TYPE = RenderType.entityTranslucent(TextureAtlas.LOCATION_BLOCKS);
    private static final Direction[] FACES = {null, Direction.UP, Direction.DOWN, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};

    private ToyBrickPreview() {
    }

    public static void render(PoseStack poseStack, Camera camera) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null || !(minecraft.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK || !player.mayBuild()) {
            return;
        }
        ItemStack stack = held(player);
        if (stack.isEmpty()) {
            return;
        }
        PlacedBrick brick = ToyBrickBlock.fit(minecraft.level, player, stack, hit, player.getDirection(), player.isSecondaryUseActive());
        if (brick == null) {
            return;
        }
        BlockState state = FoundationBlocks.TOY_BRICK.get().defaultBlockState();
        BakedModel model = minecraft.getBlockRenderer().getBlockModel(state);
        int color = GiftColors.brick(brick.color());
        float red = (color >> 16 & 0xFF) / 255.0F;
        float green = (color >> 8 & 0xFF) / 255.0F;
        float blue = (color & 0xFF) / 255.0F;
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        VertexConsumer consumer = buffers.getBuffer(TYPE);
        Vec3 center = brick.bounds().getBottomCenter().subtract(camera.getPosition());
        RandomSource random = RandomSource.create();
        poseStack.pushPose();
        poseStack.translate(center.x, center.y, center.z);
        if (brick.alongX()) {
            poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        }
        poseStack.translate(-0.5F, 0.0F, -0.5F);
        PoseStack.Pose pose = poseStack.last();
        for (Direction face : FACES) {
            random.setSeed(42L);
            model.getQuads(state, face, random).forEach(quad -> consumer.putBulkData(pose, quad, quad.isTinted() ? red : 1.0F, quad.isTinted() ? green : 1.0F, quad.isTinted() ? blue : 1.0F, ALPHA, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY));
        }
        poseStack.popPose();
        buffers.endBatch(TYPE);
    }

    private static ItemStack held(LocalPlayer player) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (stack.getItem() instanceof ToyBrickItem) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }
}
