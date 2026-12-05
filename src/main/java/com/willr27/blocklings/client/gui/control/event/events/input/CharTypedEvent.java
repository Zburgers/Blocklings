package com.willr27.blocklings.client.gui.control.event.events.input;

import com.willr27.blocklings.util.event.HandleableEvent;

/**
 * A char typed event.
 */
public class CharTypedEvent extends HandleableEvent
{
    /**
     * The char typed.
     */
    public final int character;

    /**
     * The key code.
     */
    public final int keyCode;

    /**
     * @param charTyped the char typed.
     * @param keyCode the key code.
     */
    public CharTypedEvent(int charTyped, int keyCode)
    {
        this.character = charTyped;
        this.keyCode = keyCode;
    }
}
