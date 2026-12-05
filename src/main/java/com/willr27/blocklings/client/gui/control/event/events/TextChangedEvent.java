package com.willr27.blocklings.client.gui.control.event.events;

import com.willr27.blocklings.util.event.IEvent;


/**
 * An event used when a text control's text changes.
 */
public class TextChangedEvent implements IEvent
{
    /**
     * The old text.
     */
    public final String oldText;

    /**
     * The new text.
     */
    public final String newText;

    /**
     * @param oldText the old text.
     * @param newText the new text.
     */
    public TextChangedEvent(String oldText, String newText)
    {
        this.oldText = oldText;
        this.newText = newText;
    }
}
