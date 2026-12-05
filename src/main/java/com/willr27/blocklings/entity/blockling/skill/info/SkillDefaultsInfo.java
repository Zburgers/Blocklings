package com.willr27.blocklings.entity.blockling.skill.info;

import com.willr27.blocklings.entity.blockling.skill.Skill;


/**
 * Info regarding the default values for a skill.
 */
public class SkillDefaultsInfo
{
    /**
     * The default state of a skill.
     */
    public final Skill.State defaultState;

    /**
     * @param defaultState the default state of a skill.
     */
    public SkillDefaultsInfo(Skill.State defaultState)
    {
        this.defaultState = defaultState;
    }
}
