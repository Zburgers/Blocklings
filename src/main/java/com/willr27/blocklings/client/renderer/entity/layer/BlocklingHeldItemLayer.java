package com.willr27.blocklings.client.renderer.entity.layer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.willr27.blocklings.client.renderer.entity.BlocklingRenderState;
import com.willr27.blocklings.client.renderer.entity.BlocklingRenderer;
import com.willr27.blocklings.client.renderer.entity.model.BlocklingModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.HumanoidArm;

public final class BlocklingHeldItemLayer extends RenderLayer<BlocklingRenderState, BlocklingModel>
{
    public BlocklingHeldItemLayer(BlocklingRenderer renderer)
    {
        super(renderer);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, BlocklingRenderState state, float yRot, float xRot)
    {
        submitHand(pose, collector, state.mainHand, HumanoidArm.RIGHT, state.mainWeapon, light, state.outlineColor);
        submitHand(pose, collector, state.offHand, HumanoidArm.LEFT, state.offWeapon, light, state.outlineColor);
    }

    private void submitHand(PoseStack pose, SubmitNodeCollector collector, ItemStackRenderState item, HumanoidArm arm,
            boolean weapon, int light, int outline)
    {
        if (item.isEmpty())
        {
            return;
        }
        pose.pushPose();
        getParentModel().translateToHand(arm, pose);
        pose.mulPose(Axis.YP.rotationDegrees(180.0F));
        pose.mulPose(Axis.XP.rotationDegrees(190.0F));
        pose.translate((arm == HumanoidArm.LEFT ? 1.0F : -1.0F) / 16.0F, -0.1F, weapon ? -0.3044F : -0.3552F);
        item.submit(pose, collector, light, OverlayTexture.NO_OVERLAY, outline);
        pose.popPose();
    }
}
