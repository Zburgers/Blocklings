package com.willr27.blocklings.client.gui;

import com.willr27.blocklings.client.gui.containers.EquipmentContainer;
import com.willr27.blocklings.client.gui.containers.BlocklingMenus;
import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.network.BlocklingMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;
import java.util.function.BiConsumer;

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

    private static BiConsumer<BlocklingEntity, Integer> clientScreens;

    public static void setClientScreens(BiConsumer<BlocklingEntity, Integer> screens)
    {
        clientScreens = screens;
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
        else if (guiId != EQUIPMENT_ID && clientScreens != null)
        {
            clientScreens.accept(blockling, guiId);
        }
    }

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
