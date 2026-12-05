package com.willr27.blocklings.entity.blockling.task.config.range;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.willr27.blocklings.client.gui.control.BaseControl;
import com.willr27.blocklings.client.gui.control.controls.config.FloatRangeControl;
import com.willr27.blocklings.client.gui.util.GuiUtil;
import com.willr27.blocklings.entity.blockling.goal.BlocklingGoal;
import com.willr27.blocklings.util.Version;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.List;

/**
 * Configures an float range property.
 */
public class FloatRangeProperty extends RangeProperty<Float>
{
    /**
     * @param id            the id of the property (used for serialising\deserialising).
     * @param goal          the associated task's goal.
     * @param name          the name of the property.
     * @param desc          the description of the property.
     * @param min           the minimum value of the range.
     * @param max           the maximum value of the range.
     * @param startingValue the range starting value.
     */
    public FloatRangeProperty(String id, BlocklingGoal goal, Component name, Component desc, float min, float max, float startingValue)
    {
        super(id, goal, name, desc, min, max, startingValue);
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag propertyTag)
    {
        propertyTag.putFloat("value", value);

        return super.writeToNBT(propertyTag);
    }

    @Override
    public void readFromNBT(CompoundTag propertyTag, Version tagVersion)
    {
        value = propertyTag.getFloatOr("value", 0.0F);

        super.readFromNBT(propertyTag, tagVersion);
    }

    @Override
    public void encode(FriendlyByteBuf buf)
    {
        super.encode(buf);

        buf.writeFloat(min);
        buf.writeFloat(max);
        buf.writeFloat(value);
    }

    @Override
    public void decode(FriendlyByteBuf buf)
    {
        super.decode(buf);

        min = buf.readFloat();
        max = buf.readFloat();
        value = buf.readFloat();
    }

    @Override
    @Environment(EnvType.CLIENT)
    public BaseControl createControl()
    {
        FloatRangeControl range = new FloatRangeControl(min, max, value)
        {
            @Override
            public void onRenderTooltip(GuiGraphicsExtractor poseStack, double mouseX, double mouseY, float partialTicks)
            {
                if (!grabberControl.isPressed())
                {
                    List<FormattedCharSequence> tooltip = GuiUtil.get().split(desc.copy().withStyle(ChatFormatting.GRAY), 200);
                    tooltip.add(0, name.copy().withStyle(ChatFormatting.WHITE).getVisualOrderText());

                    renderTooltip(poseStack, mouseX, mouseY, tooltip);
                }
            }

            @Override
            public void setValue(Float value, boolean updateGrabberPosition, boolean postEvent)
            {
                value = Math.round(value * 10.0f) / 10.0f;

                super.setValue(value, updateGrabberPosition, postEvent);

                FloatRangeProperty.this.setValue(getValue(), true);
            }
        };
        range.valueFieldControl.setWidth(26);

        return range;
    }
}
