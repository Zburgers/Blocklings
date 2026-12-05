package com.willr27.blocklings.network.messages;

import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.network.BlocklingMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public class WhitelistIsUnlockedMessage extends BlocklingMessage<WhitelistIsUnlockedMessage>
{
    /**
     * The associated task id.
     */
    private UUID taskId;

    /**
     * The whitelist id.
     */
    private int whitelistId;

    /**
     * Whether the whitelist is unlocked.
     */
    private boolean isUnlocked;

    /**
     * Empty constructor used ONLY for decoding.
     */
    public WhitelistIsUnlockedMessage()
    {
        super(null);
    }

    /**
     * @param blockling the blockling.
     * @param taskId the task id.
     * @param whitelistId the whitelist id.
     * @param isUnlocked whether the whitelist is unlocked.
     */
    public WhitelistIsUnlockedMessage(BlocklingEntity blockling, UUID taskId, int whitelistId, boolean isUnlocked)
    {
        super(blockling);
        this.taskId = taskId;
        this.whitelistId = whitelistId;
        this.isUnlocked = isUnlocked;
    }

    @Override
    public void encode(FriendlyByteBuf buf)
    {
        super.encode(buf);

        buf.writeUUID(taskId);
        buf.writeInt(whitelistId);
        buf.writeBoolean(isUnlocked);
    }

    @Override
    public void decode(FriendlyByteBuf buf)
    {
        super.decode(buf);

        taskId = buf.readUUID();
        whitelistId = buf.readInt();
        isUnlocked = buf.readBoolean();
    }

    @Override
    protected void handle(Player player, BlocklingEntity blockling)
    {
        blockling.getTasks().getTask(taskId).getGoal().whitelists.get(whitelistId).setIsUnlocked(isUnlocked, false);
    }
}