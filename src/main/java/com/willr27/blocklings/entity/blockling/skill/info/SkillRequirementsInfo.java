package com.willr27.blocklings.entity.blockling.skill.info;

import com.willr27.blocklings.entity.blockling.attribute.BlocklingAttributes;

import java.util.Map;

/**
 * Info regarding a skill's requirements.
 */
public class SkillRequirementsInfo
{
    /**
     * The levels required to buy a skill.
     */
    public final Map<BlocklingAttributes.Level, Integer> levels;

    /**
     * @param levels the levels required to buy a skill.
     */
    public SkillRequirementsInfo(Map<BlocklingAttributes.Level, Integer> levels)
    {
        this.levels = levels;
    }
}
