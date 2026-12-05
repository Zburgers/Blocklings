package com.willr27.blocklings.network.messages;

import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.network.BlocklingMessage;
import com.willr27.blocklings.util.PacketBufferUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import org.jspecify.annotations.Nullable;

/**
 * A message used to sync the blockling's name from the client to the server.
 */
public class BlocklingNameMessage extends BlocklingMessage<BlocklingNameMessage>
{
    /**
     * The blockling's name.
     */
    private String name = "";

    /**
     * Empty constructor used ONLY for decoding.
     */
    public BlocklingNameMessage()
    {
        super(null);
    }

    /**
     * @param blockling the blockling.
     * @param name the blockling's name.
     */
    public BlocklingNameMessage(BlocklingEntity blockling, @Nullable MutableComponent name)
    {
        super(blockling, false);
        this.name = name == null ? "" : name.getString();
    }

    @Override
    public void encode(FriendlyByteBuf buf)
    {
        super.encode(buf);

        PacketBufferUtils.writeString(buf, name);
    }

    @Override
    public void decode(FriendlyByteBuf buf)
    {
        super.decode(buf);

        name = PacketBufferUtils.readString(buf);
    }

    @Override
    protected void handle(Player player, BlocklingEntity blockling)
    {
        blockling.setCustomName(name.equals("") ? null : Component.literal(name), false);
    }
}