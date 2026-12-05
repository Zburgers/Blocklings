package com.willr27.blocklings.network;

import com.willr27.blocklings.Blocklings;
import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;

/** Sends the current state to a player who starts tracking a Blockling. */
public final class SpawnDataMessage extends BlocklingMessage<SpawnDataMessage>
{
    private CompoundTag state;

    public SpawnDataMessage()
    {
        super(null, false);
    }

    public SpawnDataMessage(BlocklingEntity blockling)
    {
        super(blockling, false);
        state = blockling.writeToNBT();
    }

    @Override
    public void encode(FriendlyByteBuf buffer)
    {
        super.encode(buffer);
        buffer.writeNbt(state);
    }

    @Override
    public void decode(FriendlyByteBuf buffer)
    {
        super.decode(buffer);
        state = buffer.readNbt();
    }

    @Override
    protected void handle(Player player, BlocklingEntity blockling)
    {
        if (state != null)
        {
            blockling.readFromNBT(state, Blocklings.VERSION);
        }
    }
}
