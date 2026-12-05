package com.willr27.blocklings.client.gui.util;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.List;

/**
 * Contains fully implemented methods for {@link GuiUtil}.
 */
public class FullGuiUtil extends GuiUtil
{
    /**
     * The instance of {@link Minecraft}.
     */
    private static final Minecraft mc = Minecraft.getInstance();

    @Override
    public float getGuiScale()
    {
        return (float) Minecraft.getInstance().getWindow().getGuiScale();
    }

    @Override
    public float getMaxGuiScale()
    {
        return (float) Minecraft.getInstance().getWindow().calculateScale(0, Minecraft.getInstance().isEnforceUnicode());
    }

    @Override
    public int getPixelMouseX()
    {
        return (int) Minecraft.getInstance().mouseHandler.xpos();
    }

    @Override
    public int getPixelMouseY()
    {
        return (int) Minecraft.getInstance().mouseHandler.ypos();
    }

    @Override
    public boolean isKeyDown(int key)
    {
        return InputConstants.isKeyDown(Minecraft.getInstance().getWindow(), key);
    }

    @Override
    public boolean isKeyDown(KeyMapping key)
    {
        return isKeyDown(key.getDefaultKey().getValue());
    }

    @Override
    public boolean isControlKeyDown()
    {
        return isKeyDown(GLFW.GLFW_KEY_RIGHT_CONTROL) || isKeyDown(GLFW.GLFW_KEY_LEFT_CONTROL);
    }

    @Override
    public boolean isCrouchKeyDown()
    {
        return isKeyDown(mc.options.keyShift);
    }

    @Override
    public boolean isCloseKey(int key)
    {
        return key == GLFW.GLFW_KEY_ESCAPE || key == mc.options.keyInventory.getDefaultKey().getValue();
    }

    @Override
    public boolean isUnfocusTextFieldKey(int key)
    {
        return key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER;
    }

    @Override
    public FormattedText trimWithEllipsis(FormattedText text, int width)
    {
        if (text.getString().equals(trim(text, width).getString()))
        {
            return text;
        }
        else
        {
            return FormattedText.composite(trim(text, width - mc.font.width("...")), Component.literal("..."));
        }
    }

    @Override
    public FormattedText trim(FormattedText text, int width)
    {
        return Minecraft.getInstance().font.substrByWidth(text, width);
    }

    @Override
    public List<FormattedCharSequence> split(FormattedText text, int width)
    {
        return new ArrayList<>(mc.font.split(text, width));
    }

    @Override
    public List<String> split(String text, int width)
    {
        return mc.font.getSplitter().splitLines(text, width, Style.EMPTY).stream().map(FormattedText::getString).toList();
    }

    @Override
    public int getTextWidth(String text)
    {
        return mc.font.width(text);
    }

    @Override
    public int getTextWidth(FormattedCharSequence text)
    {
        return mc.font.width(text);
    }

    @Override
    public int getLineHeight()
    {
        return mc.font.lineHeight;
    }

    @Override
    public void renderShadowedText(GuiGraphicsExtractor graphics, FormattedCharSequence text, int x, int y, int color)
    {
        graphics.text(mc.font, text, x, y, color | 0xff000000, true);
    }

    @Override
    public void renderText(GuiGraphicsExtractor graphics, FormattedCharSequence text, int x, int y, int color)
    {
        graphics.text(mc.font, text, x, y, color | 0xff000000, false);
    }

    @Override
    public void renderEntityOnScreen(GuiGraphicsExtractor graphics, LivingEntity entity, int x, int y,
            float mouseX, float mouseY, float scale, boolean scaleToBoundingBox)
    {
        int size = Math.max(1, Math.round(scale));
        if (scaleToBoundingBox)
        {
            size = Math.max(1, Math.round(size / Math.max(entity.getBbWidth(), entity.getBbHeight())));
        }
        InventoryScreen.extractEntityInInventoryFollowsMouse(graphics,
                x - size, y - size * 2, x + size, y, size, 0.0F, mouseX, mouseY, entity);
    }

    @Override
    public void renderItemStack(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, double z, float scale)
    {
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        graphics.pose().scale(scale, scale);
        graphics.fakeItem(stack, 0, 0);
        graphics.pose().popMatrix();
    }
}
