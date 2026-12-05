package com.willr27.blocklings.entity.blockling.goal.config.iteminfo;

import com.willr27.blocklings.util.event.IEvent;


/**
 * An event used when an item info is added.
 */
public class ItemInfoAddedEvent implements IEvent
{
    /**
     * The item info that was added.
     */
    public final ItemInfo itemInfo;

    /**
     * Whether the item info should be added to the beginning of the list.
     */
    public boolean addFirst = false;

    /**
     * @param itemInfo the item info that was added.
     * @param addFirst whether the item info should be added to the beginning of the list.
     */
    public ItemInfoAddedEvent(ItemInfo itemInfo, boolean addFirst)
    {
        this.itemInfo = itemInfo;
        this.addFirst = addFirst;
    }
}
