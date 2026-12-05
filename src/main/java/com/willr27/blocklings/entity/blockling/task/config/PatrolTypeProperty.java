package com.willr27.blocklings.entity.blockling.task.config;

import com.willr27.blocklings.Blocklings;
import com.willr27.blocklings.client.gui.control.BaseControl;
import com.willr27.blocklings.client.gui.control.controls.SingleSelectorStrip;
import com.willr27.blocklings.client.gui.control.controls.config.ItemsConfigurationControl;
import com.willr27.blocklings.client.gui.control.event.events.SelectionChangedEvent;
import com.willr27.blocklings.entity.blockling.goal.BlocklingGoal;
import com.willr27.blocklings.entity.blockling.goal.config.iteminfo.OrderedItemInfoSet;
import com.willr27.blocklings.util.Version;
import com.willr27.blocklings.util.event.EventHandler;
import com.willr27.blocklings.util.event.IEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

import java.util.Arrays;

/**
 * Used to configure the patrol type property.
 */
public class PatrolTypeProperty extends Property
{
    /**
     * Invoked when the type of item configuration is changed.
     */
    public final EventHandler<Type> onTypeChanged = new EventHandler<>();

    /**
     * The current patrol type.
     */
    private Type type = Type.RETRACE;

    /**
     * @param id the id of the property (used for syncing between serialising\deserialising).
     * @param goal the associated task's goal.
     * @param name the name of the property.
     * @param desc the description of the property.
     */
    public PatrolTypeProperty(String id, BlocklingGoal goal, Component name, Component desc)
    {
        super(id, goal, name, desc);
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag propertyTag)
    {
        propertyTag.putInt("type", type.ordinal());

        return super.writeToNBT(propertyTag);
    }

    @Override
    public void readFromNBT(CompoundTag propertyTag, Version tagVersion)
    {
        setType(Type.values()[propertyTag.getIntOr("type", 0)], false);

        super.readFromNBT(propertyTag, tagVersion);
    }

    @Override
    public void encode(FriendlyByteBuf buf)
    {
        super.encode(buf);

        buf.writeInt(type.ordinal());
    }

    @Override
    public void decode(FriendlyByteBuf buf)
    {
        super.decode(buf);

        setType(Type.values()[buf.readInt()], false);
    }

    @Override
    public BaseControl createControl()
    {
        SingleSelectorStrip<Type> selector = new SingleSelectorStrip<>();
        selector.setOptions(Arrays.asList(Type.values()));
        selector.setWidthPercentage(1.0);
        selector.setSelectedOption(getType());
        selector.eventBus.subscribe(SelectionChangedEvent.class, (BaseControl c, SelectionChangedEvent<Type> e) ->
        {
            setType(e.newItem, true);
        });

        return selector;
    }

    /**
     * @return the current type of item configuration.
     */
    public Type getType()
    {
        return type;
    }

    /**
     * Sets the current type of item configuration and syncs to the client/server.
     *
     * @param type the new type.
     */
    public void setType(Type type)
    {
        setType(type, true);
    }

    /**
     * Sets the current type of item configuration.
     *
     * @param type the new type.
     * @param sync whether to sync to the client/server.
     */
    public void setType(Type type, boolean sync)
    {
        if (this.type.equals(type))
        {
            return;
        }

        this.type = type;

        onTypeChanged.handle(type);

        if (sync)
        {
            new TaskPropertyMessage(this).sync();
        }
    }

    /**
     * The different types of item configuration.
     */
    public enum Type implements IEvent
    {
        RETRACE,
        LOOP;

        @Override
        public String toString()
        {
            return Blocklings.translate("task.property.patrol_type." + name().toLowerCase()).getString();
        }
    }
}
