package com.willr27.blocklings.network.messages;

import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.network.BlocklingMessage;
import com.willr27.blocklings.util.PacketBufferUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public class TaskCustomNameMessage extends BlocklingMessage<TaskCustomNameMessage>
{
    /**
     * The task id.
     */
    private UUID taskId;

    /**
     * The custom task name.
     */
    private String customName;

    /**
     * Empty constructor used ONLY for decoding.
     */
    public TaskCustomNameMessage()
    {
        super(null);
    }

    /**
     * @param blockling the blockling.
     * @param taskId the task id.
     * @param customName the custom task name.
     */
    public TaskCustomNameMessage(BlocklingEntity blockling, UUID taskId, String customName)
    {
        super(blockling);
        this.taskId = taskId;
        this.customName = customName;
    }

    @Override
    public void encode(FriendlyByteBuf buf)
    {
        super.encode(buf);

        buf.writeUUID(taskId);
        PacketBufferUtils.writeString(buf, customName);
    }

    @Override
    public void decode(FriendlyByteBuf buf)
    {
        super.decode(buf);

        taskId = buf.readUUID();
        customName = PacketBufferUtils.readString(buf);
    }

    @Override
    protected void handle(Player player, BlocklingEntity blockling)
    {
        var task = blockling.getTasks().getTask(taskId);
        if (task != null)
        {
            task.setCustomName(customName, false);
        }
    }
}