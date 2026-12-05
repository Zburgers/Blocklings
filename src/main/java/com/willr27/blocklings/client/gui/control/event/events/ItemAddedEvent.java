package com.willr27.blocklings.client.gui.control.event.events;

import com.willr27.blocklings.util.event.IEvent;
import net.minecraft.world.item.Item;


/**
 * An event used when an item is added to a control.
 */
public class ItemAddedEvent implements IEvent
{
    /**
     * The item that was added.
     */
    public final Item item;

    /**
     * @param item the item that was added.
     */
    public ItemAddedEvent(Item item)
    {
        this.item = item;
    }
}
