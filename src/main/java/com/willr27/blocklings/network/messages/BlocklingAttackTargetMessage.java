package com.willr27.blocklings.network.messages;

import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.network.BlocklingMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

import org.jspecify.annotations.Nullable;

public class BlocklingAttackTargetMessage extends BlocklingMessage<BlocklingAttackTargetMessage>
{
    /**
     * The id of the target entity. -1 if target is null.
     */
    private int targetId;

    /**
     * Empty constructor used ONLY for decoding.
     */
    public BlocklingAttackTargetMessage()
    {
        super(null);
    }

    /**
     * @param blockling the blockling.
     * @param target the target.
     */
    public BlocklingAttackTargetMessage(BlocklingEntity blockling, @Nullable LivingEntity target)
    {
        super(blockling);
        this.targetId = target != null ? target.getId() : -1;
    }

    @Override
    public void encode(FriendlyByteBuf buf)
    {
        super.encode(buf);

        buf.writeInt(targetId);
    }

    @Override
    public void decode(FriendlyByteBuf buf)
    {
        super.decode(buf);

        targetId = buf.readInt();
    }

    @Override
    protected void handle(Player player, BlocklingEntity blockling)
    {
        blockling.setTarget(targetId == -1 ? null : (LivingEntity) player.level().getEntity(targetId), false);
    }
}