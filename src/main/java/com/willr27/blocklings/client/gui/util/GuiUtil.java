package com.willr27.blocklings.client.gui.util;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.willr27.blocklings.client.gui.texture.Texture;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.opengl.GL11;

import org.jspecify.annotations.Nullable;
import java.util.List;

/**
 * Contains useful methods related to guis.
 */
public abstract class GuiUtil
{
    /**
     * The instance of {@link GuiUtil}.
     */
    @Nullable
    private static GuiUtil instance;

    /**
     * @return the instance of {@link GuiUtil}.
     */
    public static GuiUtil get()
    {
        if (instance == null)
        {
            instance = new FullGuiUtil();
        }
        return instance;
    }

    /**
     * @return the current gui scale.
     */
    public abstract float getGuiScale();

    /**
     * @return the maximum gui scale.
     */
    public abstract float getMaxGuiScale();

    /**
     * @return the current mouse pixel x coordinate.
     */
    public abstract int getPixelMouseX();

    /**
     * @return the current mouse pixel y coordinate.
     */
    public abstract int getPixelMouseY();

    /**
     * @return whether the given key is currently pressed.
     */
    public abstract boolean isKeyDown(int key);

    /**
     * @return whether the given key is currently pressed.
     */
    public abstract boolean isKeyDown(KeyMapping key);

    /**
     * @return whether the control key is currently pressed.
     */
    public abstract boolean isControlKeyDown();

    /**
     * @return whether the shift key is currently pressed.
     */
    public abstract boolean isCrouchKeyDown();

    /**
     * @param key the key to check.
     * @return whether the given key is the close key.
     */
    public abstract boolean isCloseKey(int key);

    /**
     * @param key the key to check.
     * @return whether the given key is a key to unfocus a text field.
     */
    public abstract boolean isUnfocusTextFieldKey(int key);

    /**
     * Trims the given text to fit within the given width and replaces the last characters with ellipsis.
     *
     * @param text the text to trim.
     * @param width the width to trim the text to.
     * @return the trimmed text.
     */
    public abstract FormattedText trimWithEllipsis(FormattedText text, int width);

    /**
     * Trims the given text to fit within the given width.
     *
     * @param text the text to trim.
     * @param width the width to trim the text to.
     * @return the trimmed text.
     */
    public abstract FormattedText trim(FormattedText text, int width);

    /**
     * Trims the given text to fit within the given width.
     *
     * @param text the text to split.
     * @param width the width to split the text to.
     * @return the split text.
     */
    public abstract List<FormattedCharSequence> split(FormattedText text, int width);

    /**
     * Splits the given text to fit within the given width.
     *
     * @param text the text to split.
     * @param width the width to split the text to.
     * @return the split text.
     */
    public abstract List<String> split(String text, int width);

    /**
     * @return the width of the given text.
     */
    public abstract int getTextWidth(String text);

    /**
     * @return the width of the given text.
     */
    public abstract int getTextWidth(FormattedCharSequence text);

    /**
     * @return the line height of the current font renderer.
     */
    public abstract int getLineHeight();

    /**
     * Renders shadowed text.
     *
     * @param poseStack the pose stack.
     * @param text the text to render.
     * @param x the x position to render the text at.
     * @param y the y position to render the text at.
     * @param color the color to render the text in.
     */
    public abstract void renderShadowedText(GuiGraphicsExtractor poseStack, FormattedCharSequence text, int x, int y, int color);

    /**
     * Renders shadowed text.
     *
     * @param poseStack the pose stack.
     * @param text the text to render.
     * @param x the x position to render the text at.
     * @param y the y position to render the text at.
     * @param color the color to render the text in.
     */
    public abstract void renderText(GuiGraphicsExtractor poseStack, FormattedCharSequence text, int x, int y, int color);

    /**
     * Binds the given texture.
     *
     * @param texture the texture to bind.
     */

    /**
     * Binds the given texture.
     *
     * @param texture the texture to bind.
     */

    /**
     * Renders an entity on the screen.
     *
     * @param poseStack the pose stack.
     * @param entity the entity to render.
     * @param screenX the screen x position to render the entity at (0 is center of entity).
     * @param screenY the screen y position to render the entity at (0 is feet level).
     * @param screenMouseX the screen mouse x position.
     * @param screenMouseY the screen mouse y position
     * @param scale the scale to render the entity at (scale of 1 means 1/16 block to 1 screen pixel).
     * @param scaleToBoundingBox whether to scale the entity based on its bounding box (essentially scale up/down relatively to a single block hitbox).
     */
    public abstract void renderEntityOnScreen(GuiGraphicsExtractor poseStack, LivingEntity entity, int screenX, int screenY, float screenMouseX, float screenMouseY, float scale, boolean scaleToBoundingBox);

    /**
     * Renders an item stack on the screen.
     *
     * @param poseStack the pose stack.
     * @param stack the item stack to render.
     * @param x the screen x position to render the item stack at.
     * @param y the screen y position to render the item stack at.
     * @param scale the scale to render the item stack at (scale of 1 means 1/16 block to 1 screen pixel).
     * @param z the z position to render the item stack at.
     */
    public abstract void renderItemStack(GuiGraphicsExtractor poseStack, ItemStack stack, int x, int y, double z, float scale);

}
