package com.willr27.blocklings.network.messages;

import com.willr27.blocklings.Blocklings;
import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.entity.blockling.goal.BlocklingGoal;
import com.willr27.blocklings.network.BlocklingMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

/**
 * A message used to sync something between a goal on the client/server.
 */
public abstract class GoalMessage<T extends BlocklingMessage<T>, G> extends BlocklingMessage<T>
{
    /**
     * The task id associated with the goal.
     */
    private UUID taskId;

    /**
     * Empty constructor used ONLY for decoding.
     */
    public GoalMessage()
    {
        super(null);
    }

    /**
     * @param blockling the blockling associated with the goal.
     * @param taskId the task id associated with the goal.
     */
    public GoalMessage(BlocklingEntity blockling, UUID taskId)
    {
        super(blockling);
        this.taskId = taskId;
    }

    @Override
    public void encode(FriendlyByteBuf buf)
    {
        super.encode(buf);

        buf.writeUUID(taskId);
    }

    @Override
    public void decode(FriendlyByteBuf buf)
    {
        super.decode(buf);

        taskId = buf.readUUID();
    }

    @Override
    protected void handle(Player player, BlocklingEntity blockling)
    {
        var task = blockling.getTasks().getTask(taskId);
        if (task == null || !task.isConfigured())
        {
            return;
        }
        BlocklingGoal goal = task.getGoal();

        try
        {
            handle(player, blockling, (G) goal);
        }
        catch (ClassCastException e)
        {
            Blocklings.LOGGER.error("Error handling goal message: " + e.getMessage());
        }
    }

    /**
     * Handles the message.
     *
     * @param player the player.
     * @param blockling the blockling.
     * @param goal the goal.
     */
    protected abstract void handle(Player player, BlocklingEntity blockling, G goal);
}
