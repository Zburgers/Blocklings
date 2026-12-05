package com.willr27.blocklings.client.gui.control.event.events;

import com.willr27.blocklings.util.event.IEvent;

/**
 * An event used when a control loses or gains focus.
 */
public class FocusChangedEvent implements IEvent
{
    /**
     * The old focus state of the control.
     */
    public final boolean oldFocus;

    /**
     * The new focus state of the control.
     */
    public final boolean newFocus;

    /**
     * @param oldFocus the old focus state of the control.
     * @param newFocus the new focus state of the control.
     */
    public FocusChangedEvent(boolean oldFocus, boolean newFocus)
    {
        this.oldFocus = oldFocus;
        this.newFocus = newFocus;
    }
}
