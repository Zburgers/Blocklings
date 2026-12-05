package com.willr27.blocklings.client.gui;

import com.willr27.blocklings.Blocklings;
import com.willr27.blocklings.client.gui.control.controls.TabbedUIControl;
import com.willr27.blocklings.client.gui.screen.BlocklingsScreen;
import com.willr27.blocklings.client.gui.screen.screens.*;
import com.willr27.blocklings.client.gui.containers.EquipmentContainer;
import com.willr27.blocklings.client.gui.containers.BlocklingMenus;
import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.entity.blockling.skill.BlocklingSkills;
import com.willr27.blocklings.network.BlocklingMessage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

import org.jspecify.annotations.Nullable;
import java.util.UUID;

/**
 * Used to handle opening screens and containers.
 */
public class BlocklingGuiHandler
{
    public static final int STATS_ID = 0;
    public static final int TASKS_ID = 1;
    public static final int EQUIPMENT_ID = 2;
//    public static final int UTILITY_ID = 3;
    public static final int GENERAL_ID = 4;
    public static final int COMBAT_ID = 5;
    public static final int MINING_ID = 6;
    public static final int WOODCUTTING_ID = 7;
    public static final int FARMING_ID = 8;

    /**
     * The blockling.
     */
    public final BlocklingEntity blockling;

    /**
     * The gui id of the most recently open gui.
     */
    private int recentGuiId = STATS_ID;

    /**
     * @param blockling the blockling.
     */
    public BlocklingGuiHandler(BlocklingEntity blockling)
    {
        this.blockling = blockling;
    }

    /**
     * Opens the given screen on the client.
     */
    public static void openScreen(Screen screen)
    {
        Minecraft.getInstance().gui.setScreen(screen);

        if (screen instanceof BlocklingsScreen)
        {
            BlocklingsScreen blocklingsScreen = (BlocklingsScreen) screen;

            // If the blockling is dead or dying, properly close the gui in case it was closed without the proper onClose() call.
            // This might happen when configuring a container and the blockling dies.
            if (blocklingsScreen.blockling.isDeadOrDying())
            {
                blocklingsScreen.onClose();
            }
        }
    }

    /**
     * Opens the most recent blockling gui.
     * Syncs to the client/server.
     *
     * @param player the player opening the gui.
     */
    public void openGui(Player player)
    {
        openGui(recentGuiId, -1, player);
    }

    /**
     * Opens the blockling gui based on the given gui id.
     * Syncs to the client/server.
     *
     * @param guiId the gui id of the gui to open.
     * @param player the player opening the gui.
     */
    public void openGui(int guiId, Player player)
    {
        openGui(guiId, -1, player);
    }

    /**
     * Opens the blockling gui based on the given gui id.
     * Syncs to the client/server if sync is true.
     *
     * @param guiId the gui id of the gui to open.
     * @param windowId the window id for the container if there is one.
     * @param player the player opening the gui.
     */
    private void openGui(int guiId, int windowId, Player player)
    {
        if (guiId < STATS_ID || guiId == 3 || guiId > FARMING_ID)
        {
            return;
        }
        recentGuiId = guiId;
        if (player instanceof ServerPlayer serverPlayer)
        {
            if (guiId == EQUIPMENT_ID)
            {
                BlocklingMenus.open(serverPlayer, blockling);
                return;
            }
            if (serverPlayer.containerMenu instanceof EquipmentContainer)
            {
                serverPlayer.closeContainer();
            }
            new OpenMessage(blockling, guiId, 0, player.getUUID()).sendToClient(player);
        }
        else if (windowId == -1)
        {
            new OpenMessage(blockling, guiId, -1, player.getUUID()).sendToServer();
        }
        else if (guiId != EQUIPMENT_ID)
        {
            Screen screen = createScreen(guiId, null, player);
            if (screen != null)
            {
                openScreen(screen);
            }
        }
    }

    /**
     * Creates a new instance of the screen with the given id.
     *
     * @param guiId the id of the screen to create.
     * @param container the container to pass to the screen if it needs one.
     * @param player the player to pass to the screen.
     * @return the screen or null if gui id is not recognised.
     */
    @Nullable
    private Screen createScreen(int guiId, @Nullable AbstractContainerMenu container, Player player)
    {
        switch (guiId)
        {
            case STATS_ID: return new StatsScreen(blockling);
            case TASKS_ID: return new TasksScreen(blockling);
            case EQUIPMENT_ID: return new EquipmentScreen(blockling, (EquipmentContainer) container);
            case GENERAL_ID: return new SkillsScreen(blockling, BlocklingSkills.Groups.GENERAL, TabbedUIControl.Tab.GENERAL);
            case COMBAT_ID: return new SkillsScreen(blockling, BlocklingSkills.Groups.COMBAT, TabbedUIControl.Tab.COMBAT);
            case MINING_ID: return new SkillsScreen(blockling, BlocklingSkills.Groups.MINING, TabbedUIControl.Tab.MINING);
            case WOODCUTTING_ID: return new SkillsScreen(blockling, BlocklingSkills.Groups.WOODCUTTING, TabbedUIControl.Tab.WOODCUTTING);
            case FARMING_ID: return new SkillsScreen(blockling, BlocklingSkills.Groups.FARMING, TabbedUIControl.Tab.FARMING);
        }

        return null;
    }

    /**
     * @return the most recently opened gui id.
     */
    public int getRecentGuiId()
    {
        return recentGuiId;
    }

    /**
     * The message used to sync opening a gui across the client/server.
     */
    public static class OpenMessage extends BlocklingMessage<OpenMessage>
    {
        /**
         * The gui id.
         */
        private int guiId;

        /**
         * The window id.
         */
        private int windowId;

        /**
         * The id of the player opening the gui.
         */
        private UUID playerId;

        /**
         * Empty constructor used ONLY for decoding.
         */
        public OpenMessage()
        {
            super(null);
        }

        /**
         * @param blockling the blockling.
         * @param guiId the gui id.
         * @param windowId the window id.
         */
        public OpenMessage(BlocklingEntity blockling, int guiId, int windowId, UUID playerId)
        {
            super(blockling, false);
            this.guiId = guiId;
            this.windowId = windowId;
            this.playerId = playerId;
        }

        @Override
        public void encode(FriendlyByteBuf buf)
        {
            super.encode(buf);

            buf.writeInt(guiId);
            buf.writeInt(windowId);
            buf.writeUUID(playerId);
        }

        @Override
        public void decode(FriendlyByteBuf buf)
        {
            super.decode(buf);

            guiId = buf.readInt();
            windowId = buf.readInt();
            playerId = buf.readUUID();
        }

        @Override
        protected void handle(Player player, BlocklingEntity blockling)
        {
            if (blockling.level().isClientSide())
            {
                blockling.guiHandler.openGui(guiId, windowId, player);
            }
            else
            {
                if (player.getUUID().equals(playerId))
                {
                    blockling.guiHandler.openGui(guiId, -1, player);
                }
            }
        }
    }
}
