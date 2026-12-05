package com.willr27.blocklings.network.messages;

import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.entity.blockling.task.BlocklingTasks;
import com.willr27.blocklings.network.BlocklingMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public class TaskTypeMessage extends BlocklingMessage<TaskTypeMessage>
{
    /**
     * The task id.
     */
    private UUID taskId;

    /**
     * The task type id to set the task's type to.
     */
    private UUID taskTypeId;

    /**
     * Empty constructor used ONLY for decoding.
     */
    public TaskTypeMessage()
    {
        super(null);
    }

    /**
     * @param blockling the blockling.
     * @param taskId the task id.
     * @param taskTypeId the task type id to set the task's type to.
     */
    public TaskTypeMessage(BlocklingEntity blockling, UUID taskId, UUID taskTypeId)
    {
        super(blockling);
        this.taskId = taskId;
        this.taskTypeId = taskTypeId;
    }

    @Override
    public void encode(FriendlyByteBuf buf)
    {
        super.encode(buf);

        buf.writeUUID(taskId);
        buf.writeUUID(taskTypeId);
    }

    @Override
    public void decode(FriendlyByteBuf buf)
    {
        super.decode(buf);

        taskId = buf.readUUID();
        taskTypeId = buf.readUUID();
    }

    @Override
    protected void handle(Player player, BlocklingEntity blockling)
    {
        var task = blockling.getTasks().getTask(taskId);
        var type = BlocklingTasks.getTaskType(taskTypeId);
        if (task != null && type != null && (player.level().isClientSide() || blockling.getTasks().isUnlocked(type)))
        {
            task.setType(type, false);
        }
    }
}