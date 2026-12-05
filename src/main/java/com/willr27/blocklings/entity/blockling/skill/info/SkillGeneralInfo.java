package com.willr27.blocklings.entity.blockling.skill.info;

import com.willr27.blocklings.Blocklings;
import com.willr27.blocklings.entity.blockling.skill.Skill;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;


/**
 * Info regarding the general properties of a skill.
 */
public class SkillGeneralInfo
{
    /**
     * The skill's type.
     */
    public final Skill.Type type;

    /**
     * The skill's name's translation text component.
     */
    public final MutableComponent name;

    /**
     * The skill's description's translation text component.
     */
    public final MutableComponent desc;

    /**
     * @param type the skill's type.
     * @param key the skill's key.
     */
    public SkillGeneralInfo(Skill.Type type, String key)
    {
        this.type = type;
        this.name = Blocklings.translate("skill." + key + ".name");
        this.desc = Blocklings.translate("skill." + key + ".desc");
    }

    /**
     * A blocklings translation text component for skills.
     */

}
