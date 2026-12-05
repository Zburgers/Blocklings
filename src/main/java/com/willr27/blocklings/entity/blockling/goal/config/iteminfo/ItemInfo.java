package com.willr27.blocklings.entity.blockling.goal.config.iteminfo;

import com.willr27.blocklings.util.Version;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import org.jspecify.annotations.Nullable;

/**
 * A class used to store information about an item.
 */
public class ItemInfo
{
    /**
     * The item.
     */
    private Item item = Items.AIR;

    /**
     * The amount of the item needed in the inventory before the goal will start.
     */
    @Nullable
    private Integer startInventoryAmount = null;

    /**
     * The amount of the item needed in the inventory before the goal will stop.
     */
    @Nullable
    private Integer stopInventoryAmount = null;

    /**
     * The amount of the item needed in the container before the goal will start.
     */
    @Nullable
    private Integer startContainerAmount = null;

    /**
     * The amount of the item needed in the container before the goal will stop.
     */
    @Nullable
    private Integer stopContainerAmount = null;

    /**
     */
    public ItemInfo()
    {
    }

    /**
     * @param item the item.
     */
    public ItemInfo(Item item)
    {
        this(item, null, null, null, null);
    }

    /**
     * @param item the item.
     * @param startInventoryAmount the amount of the item needed in the inventory before the goal will start.
     * @param stopInventoryAmount the amount of the item needed in the inventory before the goal will stop.
     * @param startContainerAmount the amount of the item needed in the container before the goal will start.
     * @param stopContainerAmount the amount of the item needed in the container before the goal will stop.
     */
    public ItemInfo(Item item, @Nullable Integer startInventoryAmount, @Nullable Integer stopInventoryAmount, @Nullable Integer startContainerAmount, @Nullable Integer stopContainerAmount)
    {
        this.item = item;
        this.startInventoryAmount = startInventoryAmount;
        this.stopInventoryAmount = stopInventoryAmount;
        this.startContainerAmount = startContainerAmount;
        this.stopContainerAmount = stopContainerAmount;
    }

    /**
     * Writes the item info to a tag.
     *
     * @return the tag for the item info.
     */
    public CompoundTag writeToNBT()
    {
        CompoundTag tag = new CompoundTag();

        tag.putString("item", BuiltInRegistries.ITEM.getKey(item).toString());
        if (startInventoryAmount != null) tag.putInt("min_inventory_amount", startInventoryAmount);
        if (stopInventoryAmount != null) tag.putInt("max_inventory_amount", stopInventoryAmount);
        if (startContainerAmount != null) tag.putInt("min_container_amount", startContainerAmount);
        if (stopContainerAmount != null) tag.putInt("max_container_amount", stopContainerAmount);

        return tag;
    }

    /**
     * Reads the item info from the given tag.
     *
     * @param tag the tag to read from.
     * @param version the version of the tag.
     */
    public void readFromNBT(CompoundTag tag, Version version)
    {
        item = BuiltInRegistries.ITEM.getValue(Identifier.parse(tag.getStringOr("item", "")));
        if (tag.contains("min_inventory_amount")) startInventoryAmount = tag.getIntOr("min_inventory_amount", 0);
        if (tag.contains("max_inventory_amount")) stopInventoryAmount = tag.getIntOr("max_inventory_amount", 0);
        if (tag.contains("min_container_amount")) startContainerAmount = tag.getIntOr("min_container_amount", 0);
        if (tag.contains("max_container_amount")) stopContainerAmount = tag.getIntOr("max_container_amount", 0);
    }

    /**
     * Writes the item info to the given packet buffer.
     *
     * @param buffer the packet buffer to write to.
     */
    public void encode(FriendlyByteBuf buffer)
    {
        buffer.writeIdentifier(BuiltInRegistries.ITEM.getKey(item));
        buffer.writeBoolean(startInventoryAmount != null);
        if (startInventoryAmount != null) buffer.writeInt(startInventoryAmount);
        buffer.writeBoolean(stopInventoryAmount != null);
        if (stopInventoryAmount != null) buffer.writeInt(stopInventoryAmount);
        buffer.writeBoolean(startContainerAmount != null);
        if (startContainerAmount != null) buffer.writeInt(startContainerAmount);
        buffer.writeBoolean(stopContainerAmount != null);
        if (stopContainerAmount != null) buffer.writeInt(stopContainerAmount);
    }

    /**
     * Reads the item info from the given packet buffer.
     *
     * @param buffer the packet buffer to read from.
     */
    public void decode(FriendlyByteBuf buffer)
    {
        item = BuiltInRegistries.ITEM.getValue(buffer.readIdentifier());
        if (buffer.readBoolean()) startInventoryAmount = buffer.readInt();
        if (buffer.readBoolean()) stopInventoryAmount = buffer.readInt();
        if (buffer.readBoolean()) startContainerAmount = buffer.readInt();
        if (buffer.readBoolean()) stopContainerAmount = buffer.readInt();
    }

    /**
     * @return the item.
     */
    public Item getItem()
    {
        return item;
    }

    /**
     * Sets the item.
     *
     * @param item the item.
     */
    public void setItem(Item item)
    {
        this.item = item;
    }

    /**
     * @return the amount of the item needed in the container before the goal will start.
     */
    @Nullable
    public Integer getStartInventoryAmount()
    {
        return startInventoryAmount;
    }

    /**
     * Sets the amount of the item needed in the container before the goal will start.
     *
     * @param startInventoryAmount the amount.
     */
    public void setStartInventoryAmount(@Nullable Integer startInventoryAmount)
    {
        this.startInventoryAmount = startInventoryAmount;
    }

    /**
     * @return the amount of the item needed in the container before the goal will stop.
     */
    @Nullable
    public Integer getStopInventoryAmount()
    {
        return stopInventoryAmount;
    }

    /**
     * Sets the amount of the item needed in the container before the goal will stop.
     *
     * @param stopInventoryAmount the amount.
     */
    public void setStopInventoryAmount(@Nullable Integer stopInventoryAmount)
    {
        this.stopInventoryAmount = stopInventoryAmount;
    }

    /**
     * @return the amount of the item needed in the container before the goal will start.
     */
    @Nullable
    public Integer getStartContainerAmount()
    {
        return startContainerAmount;
    }

    /**
     * Sets the amount of the item needed in the container before the goal will start.
     *
     * @param startContainerAmount the amount.
     */
    public void setStartContainerAmount(@Nullable Integer startContainerAmount)
    {
        this.startContainerAmount = startContainerAmount;
    }

    /**
     * @return the amount of the item needed in the container before the goal will stop.
     */
    @Nullable
    public Integer getStopContainerAmount()
    {
        return stopContainerAmount;
    }

    /**
     * Sets the amount of the item needed in the container before the goal will stop.
     *
     * @param stopContainerAmount the amount.
     */
    public void setStopContainerAmount(@Nullable Integer stopContainerAmount)
    {
        this.stopContainerAmount = stopContainerAmount;
    }

    @Override
    public boolean equals(Object obj)
    {
        if (obj instanceof ItemInfo)
        {
            ItemInfo other = (ItemInfo) obj;
            return item == other.item;
        }

        return false;
    }
}
