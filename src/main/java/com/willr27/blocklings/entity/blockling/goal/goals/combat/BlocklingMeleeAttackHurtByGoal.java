package com.willr27.blocklings.entity.blockling.goal.goals.combat;

import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.entity.blockling.task.BlocklingTasks;
import net.minecraft.world.entity.LivingEntity;

import java.util.UUID;

/**
 * Attacks the last entity to attack the blockling using melee.
 */
public class BlocklingMeleeAttackHurtByGoal extends BlocklingMeleeAttackGoal
{
    /**
     * @param id the id associated with the goal's task.
     * @param blockling the blockling.
     * @param tasks the blockling tasks.
     */
    public BlocklingMeleeAttackHurtByGoal(UUID id, BlocklingEntity blockling, BlocklingTasks tasks)
    {
        super(id, blockling, tasks);
    }

    @Override
    public void recalcTarget()
    {
        if (!blockling.isTame())
        {
            setTarget(null);

            return;
        }

        LivingEntity attacker = blockling.getLastHurtByMob();

        if (attacker == null)
        {
            setTarget(null);

            return;
        }

        if (!isValidTarget(attacker))
        {
            setTarget(null);

            return;
        }

        setTarget(attacker);
    }
}
