package com.willr27.blocklings.client.gui.control.event.events;

import com.willr27.blocklings.util.event.IEvent;
import net.minecraft.world.item.Item;


/**
 * An event used when an item is remove from a control.
 */
public class ItemRemovedEvent implements IEvent
{
    /**
     * The item that was removed.
     */
    public final Item item;

    /**
     * @param item the item that was removed.
     */
    public ItemRemovedEvent(Item item)
    {
        this.item = item;
    }
}
