package com.willr27.blocklings.network.messages;

import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.network.BlocklingMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public class TaskPriorityMessage extends BlocklingMessage<TaskPriorityMessage>
{
    /**
     * The task id.
     */
    private UUID taskId;

    /**
     * The task priority.
     */
    private int priority;

    /**
     * Empty constructor used ONLY for decoding.
     */
    public TaskPriorityMessage()
    {
        super(null);
    }

    /**
     * @param blockling the blockling.
     * @param taskId the task id.
     * @param priority the task priority.
     */
    public TaskPriorityMessage(BlocklingEntity blockling, UUID taskId, int priority)
    {
        super(blockling);
        this.taskId = taskId;
        this.priority = priority;
    }

    @Override
    public void encode(FriendlyByteBuf buf)
    {
        super.encode(buf);

        buf.writeUUID(taskId);
        buf.writeInt(priority);
    }

    @Override
    public void decode(FriendlyByteBuf buf)
    {
        super.decode(buf);

        taskId = buf.readUUID();
        priority = buf.readInt();
    }

    @Override
    protected void handle(Player player, BlocklingEntity blockling)
    {
        var task = blockling.getTasks().getTask(taskId);
        if (task != null)
        {
            task.setPriority(priority, false);
        }
    }
}