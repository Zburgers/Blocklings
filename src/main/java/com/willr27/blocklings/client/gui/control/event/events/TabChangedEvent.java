package com.willr27.blocklings.client.gui.control.event.events;

import com.willr27.blocklings.client.gui.control.BaseControl;
import com.willr27.blocklings.client.gui.control.controls.panels.TabbedPanel;
import com.willr27.blocklings.util.event.IEvent;


/**
 * An event fired when a tab is changed.
 */
public class TabChangedEvent implements IEvent
{
    /**
     * The tab control that was switched to.
     */
    public final TabbedPanel.TabControl tabControl;

    /**
     * The tab container that was switched to.
     */
    public final BaseControl containerControl;

    /**
     * @param tabControl the tab control that was switched to.
     * @param containerControl the tab container that was switched to.
     */
    public TabChangedEvent(TabbedPanel.TabControl tabControl, BaseControl containerControl)
    {
        this.tabControl = tabControl;
        this.containerControl = containerControl;
    }
}
