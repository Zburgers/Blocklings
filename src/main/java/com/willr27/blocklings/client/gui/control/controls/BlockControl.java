package com.willr27.blocklings.client.gui.control.controls;

import com.mojang.blaze3d.platform.Lighting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.entity.state.FallingBlockRenderState;
import net.minecraft.world.entity.EntityTypes;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import com.willr27.blocklings.client.gui.control.Control;
import com.willr27.blocklings.client.gui.util.GuiUtil;
import com.willr27.blocklings.client.gui.util.ScissorStack;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;


/**
 * A control used to display a block.
 */
public class BlockControl extends Control
{
    /**
     * The previous mouse x position.
     */
    private double previousMouseX = 0.0;

    /**
     * The previous mouse y position.
     */
    private double previousMouseY = 0.0;

    /**
     * The amount dragged in the last drag.
     */
    protected double dragAmount = 0.0;

    /**
     * The amount the block is rotated.
     */
    protected Quaternionf rotationQuat = new Quaternionf();

    /**
     * The block.
     */
    private Block block = Blocks.AIR;

    /**
     * The scale to render the block at relative to size of the control.
     */
    private float blockScale = 0.6f;

    /**
     * Whether the block can be rotated with the mouse.
     */
    private boolean canMouseRotate = false;

    /**
     * The screen x position of the block.
     */
    protected float x;

    /**
     * The screen y position of the block.
     */
    protected float y;

    /**
     * The screen z position of the block.
     */
    protected float z;

    /**
     * The scale of the block.
     */
    protected float scale;

    /**
     */
    public BlockControl()
    {
        super();
        rotationQuat.mul(Axis.XP.rotationDegrees(30.0f));
        rotationQuat.mul(Axis.YP.rotationDegrees(45.0f));
    }

    @Override
    protected void onRender(GuiGraphicsExtractor poseStack, ScissorStack scissorStack, double mouseX, double mouseY, float partialTicks)
    {
        super.onRender(poseStack, scissorStack, mouseX, mouseY, partialTicks);

        double pixelMouseDeltaX = mouseX - previousMouseX;
        double pixelMouseDeltaY = mouseY - previousMouseY;
        float mouseDeltaX = (float) (pixelMouseDeltaX / getPixelScaleX());
        float mouseDeltaY = (float) (pixelMouseDeltaY / getPixelScaleY());

        if (isPressed() && canMouseRotate())
        {
            Quaternionf quat = Axis.YP.rotationDegrees((float) (mouseDeltaX * getPixelScaleX()) * 0.4f);
            quat.mul(Axis.XP.rotationDegrees((float) (mouseDeltaY * getPixelScaleY()) * 0.4f));
            quat.mul(rotationQuat);
            rotationQuat = quat;

            dragAmount += Math.abs(mouseDeltaX) + Math.abs(mouseDeltaY);
        }
        else
        {
            dragAmount = 0.0;
        }

        float guiScale = GuiUtil.get().getGuiScale();
        x = (float) ((getPixelX() + getPixelWidth() / 2.0) / guiScale);
        y = (float) ((getPixelY() + getPixelHeight() / 2.0) / guiScale);
        scale = (float) (Math.min(getPixelWidth(), getPixelHeight()) / guiScale) * getBlockScale();
        z = 0.0F;
        int left = (int) (getPixelX() / guiScale);
        int top = (int) (getPixelY() / guiScale);
        int right = (int) ((getPixelX() + getPixelWidth()) / guiScale);
        int bottom = (int) ((getPixelY() + getPixelHeight()) / guiScale);
        if (left < right && top < bottom && scale > 0)
        {
            FallingBlockRenderState state = new FallingBlockRenderState();
            state.entityType = EntityTypes.FALLING_BLOCK;
            state.movingBlockRenderState.blockState = getBlockState();
            poseStack.entity(state, scale, new Vector3f(0.0F, -0.5F, 0.0F),
                    new Quaternionf().rotateZ((float) Math.PI).mul(rotationQuat), null, left, top, right, bottom);
        }

        previousMouseX = mouseX;
        previousMouseY = mouseY;
    }

    /**
     * @return the block state.
     */
    public BlockState getBlockState()
    {
        return block.defaultBlockState();
    }

    /**
     * @return the block.
     */
    public Block getBlock()
    {
        return block;
    }

    /**
     * Sets the block.
     *
     * @param block the block.
     */
    public void setBlock(Block block)
    {
        this.block = block;
    }

    /**
     * @return the scale to render the block.
     */
    public float getBlockScale()
    {
        return blockScale;
    }

    /**
     * Sets the scale to render the block.
     *
     * @param blockScale the scale.
     */
    public void setBlockScale(float blockScale)
    {
        this.blockScale = blockScale;
    }

    /**
     * @return whether the block can be rotated with the mouse.
     */
    public boolean canMouseRotate()
    {
        return canMouseRotate;
    }

    /**
     * Sets whether the block can be rotated with the mouse.
     *
     * @param canMouseRotate whether the block can be rotated with the mouse.
     */
    public void setCanMouseRotate(boolean canMouseRotate)
    {
        this.canMouseRotate = canMouseRotate;
    }

    /**
     * @return the rotation quaternion.
     */
    public Quaternionf getRotationQuat()
    {
        return rotationQuat;
    }

    /**
     * Sets the rotation quaternion.
     *
     * @param rotationQuat the rotation quaternion.
     */
    public void setRotationQuat(Quaternionf rotationQuat)
    {
        this.rotationQuat = rotationQuat;
    }
}
