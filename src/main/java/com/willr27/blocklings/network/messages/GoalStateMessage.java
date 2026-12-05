package com.willr27.blocklings.network.messages;

import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.entity.blockling.goal.BlocklingGoal;
import com.willr27.blocklings.network.BlocklingMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;

import java.util.UUID;

public class GoalStateMessage extends BlocklingMessage<GoalStateMessage>
{
    /**
     * The id of the goal.
     */
    private UUID goalId;

    /**
     * The new state of the goal.
     */
    private BlocklingGoal.State state;

    /**
     * Empty constructor used ONLY for decoding.
     */
    public GoalStateMessage()
    {
        super(null);
    }

    /**
     * @param blockling the blockling.
     * @param goalId the id of the goal.
     * @param state the new state of the goal.
     */
    public GoalStateMessage(BlocklingEntity blockling, UUID goalId, BlocklingGoal.State state)
    {
        super(blockling);
        this.goalId = goalId;
        this.state = state;
    }

    @Override
    public void encode(FriendlyByteBuf buf)
    {
        super.encode(buf);

        buf.writeUUID(goalId);
        buf.writeEnum(state);
    }

    @Override
    public void decode(FriendlyByteBuf buf)
    {
        super.decode(buf);

        goalId = buf.readUUID();
        state = buf.readEnum(BlocklingGoal.State.class);
    }

    @Override
    protected void handle(Player player, BlocklingEntity blockling)
    {
        var task = blockling.getTasks().getTask(goalId);
        if (task != null && task.isConfigured() && (player.level().isClientSide() || state != BlocklingGoal.State.ACTIVE))
        {
            task.getGoal().setState(state, false);
        }
    }
}