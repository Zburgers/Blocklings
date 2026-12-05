package com.willr27.blocklings.client.gui.control;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.willr27.blocklings.client.gui.texture.Texture;
import com.willr27.blocklings.client.gui.util.GuiUtil;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

/**
 * Drawing operations used by the Blocklings controls.
 */
public abstract class GuiControl
{
    private int textureTint = 0xffffffff;

    protected void setTextureTint(float red, float green, float blue, float alpha)
    {
        textureTint = net.minecraft.util.ARGB.colorFromFloat(alpha, red, green, blue);
    }

    /**
     * Renders a rectangle with a solid colour at the given position with the size.
     *
     * @param poseStack the matrix stack.
     * @param x the x position to render at.
     * @param y the y position to render at.
     * @param width the width of the rectangle.
     * @param height the height of the rectangle.
     * @param colour the colour of the rectangle.
     */
    public void renderRectangle(GuiGraphicsExtractor poseStack, double x, double y, int width, int height, int colour)
    {
        poseStack.fill((int) Math.round(x), (int) Math.round(y), (int) Math.round(x + width), (int) Math.round(y + height), colour);
    }

    /**
     * Renders a rectangle with the given width and height centered on the given position.
     *
     * @param poseStack the matrix stack.
     * @param x the x position to render at.
     * @param y the y position to render at.
     * @param width the width of the rectangle.
     * @param height the height of the rectangle.
     * @param colour the colour of the rectangle.
     */
    public void renderCenteredRectangle(GuiGraphicsExtractor poseStack, double x, double y, double width, double height, int colour)
    {
        poseStack.fill((int) Math.round(x - width / 2), (int) Math.round(y - height / 2),
                (int) Math.round(x + width / 2), (int) Math.round(y + height / 2), colour);
    }

    /**
     * Renders a texture using the given matrix stack.
     *
     * @param poseStack the matrix stack.
     * @param texture the texture to render.
     */
    protected void renderTexture(GuiGraphicsExtractor poseStack, Texture texture)
    {
        poseStack.blit(RenderPipelines.GUI_TEXTURED, texture.resourceLocation,
                0, 0, texture.x, texture.y, texture.width, texture.height,
                texture.resourceLocation.getPath().startsWith("textures/gui/sprites/widget/") ? 200 : 256,
                texture.resourceLocation.getPath().startsWith("textures/gui/sprites/widget/") ? 20 : 256, textureTint);
    }

    /**
     * Renders a texture at the given pixel position at the given scale.
     *
     * @param poseStack the matrix stack.
     * @param texture the texture to render.
     * @param x the x position to render at.
     * @param y the y position to render at.
     * @param scaleX the x scale to render at.
     * @param scaleY the y scale to render at.
     */
    protected void renderTexture(GuiGraphicsExtractor poseStack, Texture texture, double x, double y, double scaleX, double scaleY)
    {
        poseStack.pose().pushMatrix();
        poseStack.pose().translate((float) ((int) Math.round(x)), (float) ((int) Math.round(y)));
        poseStack.pose().scale((float) scaleX, (float) scaleY);
        renderTexture(poseStack, texture);
        poseStack.pose().popMatrix();
    }

    /**
     * Renders shadowed text using the given matrix stack.
     *
     * @param poseStack the matrix stack.
     * @param text the text to render.
     * @param colour the colour of the text.
     */
    protected void renderShadowedText(GuiGraphicsExtractor poseStack, FormattedCharSequence text, int colour)
    {
        GuiUtil.get().renderShadowedText(poseStack, text, 0, 0, colour);
        //RenderSystem.enableAlphaTest();
    }

    /**
     * Renders shadowed text using the given matrix stack and coordinates.
     *
     * @param poseStack the matrix stack.
     * @param text the text to render.
     * @param colour the colour of the text.
     */
    protected void renderShadowedText(GuiGraphicsExtractor poseStack, FormattedCharSequence text, int x, int y, int colour)
    {
        GuiUtil.get().renderShadowedText(poseStack, text, x, y, colour);
        //RenderSystem.enableAlphaTest();
    }

    /**
     * Renders text using the given matrix stack.
     *
     * @param poseStack the matrix stack.
     * @param text the text to render.
     * @param colour the colour of the text.
     */
    protected void renderText(GuiGraphicsExtractor poseStack, FormattedCharSequence text, int colour)
    {
        GuiUtil.get().renderText(poseStack, text, 0, 0, colour);
        //RenderSystem.enableAlphaTest();
    }

    /**
     * Renders a tooltip at the mouse position.
     *
     * @param poseStack the matrix stack.
     * @param mouseX the mouse x position.
     * @param mouseY the mouse y position.
     * @param pixelScaleX the x pixel scale.
     * @param pixelScaleY the y pixel scale.
     * @param tooltip the tooltip to render.
     */
    public void renderTooltip(GuiGraphicsExtractor poseStack, double mouseX, double mouseY, double pixelScaleX, double pixelScaleY, Component tooltip)
    {
        List<FormattedCharSequence> tooltip2 = new ArrayList<>();
        tooltip2.add(tooltip.getVisualOrderText());
        renderTooltip(poseStack, mouseX, mouseY, pixelScaleX, pixelScaleY, tooltip2);
    }

    /**
     * Renders a tooltip at the mouse position.
     *
     * @param poseStack the matrix stack.
     * @param mouseX the mouse x position.
     * @param mouseY the mouse y position.
     * @param pixelScaleX the x pixel scale.
     * @param pixelScaleY the y pixel scale.
     * @param tooltip the tooltip to render.
     */
    public void renderTooltip(GuiGraphicsExtractor poseStack, double mouseX, double mouseY, double pixelScaleX, double pixelScaleY, List<FormattedCharSequence> tooltip)
    {
        poseStack.setTooltipForNextFrame(tooltip, (int) (mouseX / GuiUtil.get().getGuiScale()), (int) (mouseY / GuiUtil.get().getGuiScale()));
    }
}
