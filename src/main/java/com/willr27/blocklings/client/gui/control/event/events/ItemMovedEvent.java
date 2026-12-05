package com.willr27.blocklings.client.gui.control.event.events;

import com.willr27.blocklings.util.event.IEvent;
import net.minecraft.world.item.Item;


/**
 * An event used when an item is moved.
 */
public class ItemMovedEvent implements IEvent
{
    /**
     * The item that was moved.
     */
    public final Item movedItem;

    /**
     * The closest item that the moved item was move to.
     */
    public final Item closestItem;

    /**
     * Whether to insert the moved item before or after the closest item.
     */
    public final boolean insertBefore;

    /**
     * @param movedItem the item that was moved.
     * @param closestItem the closest item that the moved item was move to.
     * @param insertBefore whether to insert the moved item before or after the closest item.
     */
    public ItemMovedEvent(Item movedItem, Item closestItem, boolean insertBefore)
    {
        this.movedItem = movedItem;
        this.closestItem = closestItem;
        this.insertBefore = insertBefore;
    }
}
