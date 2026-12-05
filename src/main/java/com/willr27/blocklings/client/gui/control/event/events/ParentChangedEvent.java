package com.willr27.blocklings.client.gui.control.event.events;

import com.willr27.blocklings.client.gui.control.BaseControl;
import com.willr27.blocklings.util.event.IEvent;

import org.jspecify.annotations.Nullable;

/**
 * An event fired when a control's parent changes.
 */
public class ParentChangedEvent implements IEvent
{
    /**
     * The old parent.
     */
    @Nullable
    public final BaseControl oldParent;

    /**
     * The new parent.
     */
    @Nullable
    public final BaseControl newParent;

    /**
     * @param oldParent the old parent.
     * @param newParent the new parent.
     */
    public ParentChangedEvent(@Nullable BaseControl oldParent, @Nullable BaseControl newParent)
    {
        this.oldParent = oldParent;
        this.newParent = newParent;
    }
}
