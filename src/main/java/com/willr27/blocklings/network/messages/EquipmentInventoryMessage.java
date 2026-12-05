package com.willr27.blocklings.network.messages;

import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.network.BlocklingMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;


public class EquipmentInventoryMessage extends BlocklingMessage<EquipmentInventoryMessage>
{
    /**
     * The index of the stack in the inventory.
     */
    private int index;

    /**
     *  The stack.
     */
    private ItemStack stack;

    /**
     * Empty constructor used ONLY for decoding.
     */
    public EquipmentInventoryMessage()
    {
        super(null);
    }

    /**
     * @param blockling the blockling.
     * @param index the index of the stack in the inventory.
     * @param stack the stack.
     */
    public EquipmentInventoryMessage(BlocklingEntity blockling, int index, ItemStack stack)
    {
        super(blockling);
        this.index = index;
        this.stack = stack;
    }

    @Override
    public void encode(FriendlyByteBuf buf)
    {
        super.encode(buf);

        buf.writeInt(index);
        ItemStack.OPTIONAL_STREAM_CODEC.encode((RegistryFriendlyByteBuf) buf, stack);
    }

    @Override
    public void decode(FriendlyByteBuf buf)
    {
        super.decode(buf);

        index = buf.readInt();
        stack = ItemStack.OPTIONAL_STREAM_CODEC.decode((RegistryFriendlyByteBuf) buf);
    }

    @Override
    protected void handle(Player player, BlocklingEntity blockling)
    {
        blockling.getEquipment().setItem(index, stack);
    }
}