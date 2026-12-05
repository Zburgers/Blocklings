package com.willr27.blocklings.network.messages;

import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.network.BlocklingMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public class TaskRemoveMessage extends BlocklingMessage<TaskRemoveMessage>
{
    /**
     * The task id.
     */
    private UUID taskId;

    /**
     * Empty constructor used ONLY for decoding.
     */
    public TaskRemoveMessage()
    {
        super(null);
    }

    /**
     * @param blockling the blockling.
     * @param taskId the task id.
     */
    public TaskRemoveMessage(BlocklingEntity blockling, UUID taskId)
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
        blockling.getTasks().removeTask(taskId, false);
    }
}