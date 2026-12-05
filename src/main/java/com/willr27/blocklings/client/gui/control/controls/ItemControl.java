package com.willr27.blocklings.client.gui.control.controls;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.willr27.blocklings.client.gui.control.Control;
import com.willr27.blocklings.client.gui.util.GuiUtil;
import com.willr27.blocklings.client.gui.util.ScissorStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;


/**
 * A control used to display an item.
 */
public class ItemControl extends Control
{
    /**
     * The item to display.
     */
    private ItemStack itemStack = ItemStack.EMPTY;

    /**
     * The scale of the item.
     */
    private float itemScale = 1.0f;

    /**
     */
    public ItemControl()
    {
        super();
    }

    @Override
    protected void onRender(GuiGraphicsExtractor poseStack, ScissorStack scissorStack, double mouseX, double mouseY, float partialTicks)
    {
        super.onRender(poseStack, scissorStack, mouseX, mouseY, partialTicks);

        float scale = (float) (Math.min(getPixelWidth(), getPixelHeight()) / getGuiScale()) * getItemScale();
        int x = (int) ((getPixelX() + getPixelWidth() / 2.0) / getGuiScale());
        int y = (int) ((getPixelY() + getPixelHeight() / 2.0) / getGuiScale());

        float z = (float) (isDraggingOrAncestor() ? getDraggedControl().getDragZ() : getRenderZ());

        GuiUtil.get().renderItemStack(poseStack, itemStack, x, y, z, scale);

        if (getForegroundColourInt() != 0xffffffff)
        {
            poseStack.pose().pushMatrix();
            
            renderRectangleAsBackground(poseStack, getForegroundColourInt());
            poseStack.pose().popMatrix();
        }
    }

    /**
     * @return the item to display.
     */
    public ItemStack getItemStack()
    {
        return itemStack;
    }

    /**
     * Sets the item to display.
     *
     * @param itemStack the item to display.
     */
    public void setItemStack(ItemStack itemStack)
    {
        this.itemStack = itemStack;
    }

    /**
     * @return the item to display.
     */
    public Item getItem()
    {
        return itemStack.getItem();
    }

    /**
     * Sets the item to display.
     *
     * @param item the item to display.
     */
    public void setItem(Item item)
    {
        setItemStack(new ItemStack(item));
    }

    /**
     * @return the scale of the item.
     */
    public float getItemScale()
    {
        return itemScale;
    }

    /**
     * Sets the scale of the item.
     *
     * @param itemScale the scale of the item.
     */
    public void setItemScale(float itemScale)
    {
        this.itemScale = itemScale;
    }
}
