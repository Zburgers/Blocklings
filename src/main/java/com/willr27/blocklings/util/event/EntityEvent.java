package com.willr27.blocklings.util.event;

import net.minecraft.world.entity.Mob;


/**
 * An event relating to an entity.
 */
public class EntityEvent<T extends Mob> extends HandleableEvent
{
    /**
     * The entity.
     */
    public final T entity;

    /**
     * @param entity the entity.
     */
    public EntityEvent(T entity)
    {
        this.entity = entity;
    }
}
