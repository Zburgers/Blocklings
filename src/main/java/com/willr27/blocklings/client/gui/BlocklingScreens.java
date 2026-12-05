package com.willr27.blocklings.client.gui;

import com.willr27.blocklings.client.gui.control.controls.TabbedUIControl.Tab;
import com.willr27.blocklings.client.gui.screen.BlocklingsScreen;
import com.willr27.blocklings.client.gui.screen.screens.SkillsScreen;
import com.willr27.blocklings.client.gui.screen.screens.StatsScreen;
import com.willr27.blocklings.client.gui.screen.screens.TasksScreen;
import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.entity.blockling.skill.BlocklingSkills.Groups;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import static com.willr27.blocklings.client.gui.BlocklingGuiHandler.*;

@Environment(EnvType.CLIENT)
public final class BlocklingScreens
{
    public static void openTab(BlocklingEntity blockling, int tab)
    {
        Screen screen = switch (tab)
        {
            case STATS_ID -> new StatsScreen(blockling);
            case TASKS_ID -> new TasksScreen(blockling);
            case GENERAL_ID -> new SkillsScreen(blockling, Groups.GENERAL, Tab.GENERAL);
            case COMBAT_ID -> new SkillsScreen(blockling, Groups.COMBAT, Tab.COMBAT);
            case MINING_ID -> new SkillsScreen(blockling, Groups.MINING, Tab.MINING);
            case WOODCUTTING_ID -> new SkillsScreen(blockling, Groups.WOODCUTTING, Tab.WOODCUTTING);
            case FARMING_ID -> new SkillsScreen(blockling, Groups.FARMING, Tab.FARMING);
            default -> null;
        };
        if (screen != null)
        {
            openScreen(screen);
        }
    }

    public static void openScreen(Screen screen)
    {
        Minecraft.getInstance().gui.setScreen(screen);
        if (screen instanceof BlocklingsScreen blocklingScreen && blocklingScreen.blockling.isDeadOrDying())
        {
            screen.onClose();
        }
    }
}
