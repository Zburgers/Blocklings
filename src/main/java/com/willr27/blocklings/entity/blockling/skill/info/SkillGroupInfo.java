package com.willr27.blocklings.entity.blockling.skill.info;

import com.willr27.blocklings.Blocklings;
import com.willr27.blocklings.client.gui.texture.Textures;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;

import java.util.UUID;

/**
 * Info regarding a skill group.
 */
public class SkillGroupInfo
{
    /**
     * The skill group's id.
     */
    public final UUID id;

    /**
     * The skill group's key.
     */
    public final String key;

    /**
     * The skill group's background texture.
     */
    public final Textures.Skills.Tiles backgroundTexture;

    /**
     * The skill group's gui title.
     */
    public final MutableComponent guiTitle;

    /**
     * @param id the skill group's id in string form.
     * @param key the skill group's key.
     * @param backgroundTexture the skill group's background texture.
     */
    public SkillGroupInfo(String id, String key, Textures.Skills.Tiles backgroundTexture)
    {
        this.id = UUID.fromString(id);
        this.key = key;
        this.backgroundTexture = backgroundTexture;
        this.guiTitle = Blocklings.translate("skill_group." + key + ".gui_title");
    }
}
