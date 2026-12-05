package com.willr27.blocklings.entity.blockling.goal.config.iteminfo;

import com.willr27.blocklings.util.event.IEvent;


/**
 * An event used when an item info is removed.
 */
public class ItemInfoRemovedEvent implements IEvent
{
    /**
     * The item info that was removed.
     */
    public final ItemInfo itemInfo;

    /**
     * @param itemInfo the item info that was removed.
     */
    public ItemInfoRemovedEvent(ItemInfo itemInfo)
    {
        this.itemInfo = itemInfo;
    }
}
