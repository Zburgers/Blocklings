package com.willr27.blocklings.entity.blockling.action.actions;

import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.entity.blockling.action.Action;


/**
 * An action where the target count is not known or easy to provide from a supplier.
 */
public class UnknownTargetAction extends Action
{
    /**
     * @param blockling the blockling.
     * @param key the key used to identify the action and for the underlying attribute.
     * @param authority the side that has authority over the value of the action.
     */
    public UnknownTargetAction(BlocklingEntity blockling, String key, Authority authority)
    {
        super(blockling, key, authority);
    }
}
