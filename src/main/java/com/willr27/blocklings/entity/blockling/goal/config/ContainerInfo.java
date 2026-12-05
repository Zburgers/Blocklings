package com.willr27.blocklings.entity.blockling.goal.config;

import com.willr27.blocklings.util.Version;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;

/**
 * A class used to store information about a container.
 */
public class ContainerInfo
{
    /**
     * The position of the container.
     */
    private BlockPos blockPos = BlockPos.ZERO;

    /**
     * The block of the container.
     */
    private Block block = Blocks.AIR;

    /**
     * The list of sides to interact with in priority order.
     */
    private List<Direction> sides = new ArrayList<>();

    /**
     */
    public ContainerInfo()
    {
    }

    /**
     * @param containerInfo the container info to copy.
     */
    public ContainerInfo(ContainerInfo containerInfo)
    {
        this(containerInfo.blockPos, containerInfo.block, containerInfo.sides);
    }

    /**
     * @param blockPos the position of the container.
     * @param block the block of the container.
     * @param sides the list of sides to interact with in priority order.
     */
    public ContainerInfo(BlockPos blockPos, Block block, List<Direction> sides)
    {
        this.blockPos = blockPos;
        this.block = block;
        this.sides.addAll(sides);
    }

    /**
     * Writes the container info to a compound tag.
     *
     * @return the compound tag.
     */
    public CompoundTag writeToNBT()
    {
        CompoundTag compound = new CompoundTag();
        compound.putInt("x", getX());
        compound.putInt("y", getY());
        compound.putInt("z", getZ());
        compound.putString("block", BuiltInRegistries.BLOCK.getKey(block).toString());
        compound.putInt("sides", sides.size());

        for (int i = 0; i < sides.size(); i++)
        {
            compound.putInt("side" + i, sides.get(i).ordinal());
        }

        return compound;
    }

    /**
     * Reads a container info from a containerInfoTag tag.
     *
     * @param containerInfoTag the container info tag.
     * @param tagVersion the version of the tag.
     */
    public void readFromNBT(CompoundTag containerInfoTag, Version tagVersion)
    {
        setBlockPos(new BlockPos(containerInfoTag.getIntOr("x", 0), containerInfoTag.getIntOr("y", 0), containerInfoTag.getIntOr("z", 0)));
        setBlock(BuiltInRegistries.BLOCK.getValue(Identifier.parse(containerInfoTag.getStringOr("block", ""))));
        int size = containerInfoTag.getIntOr("sides", 0);

        for (int i = 0; i < size; i++)
        {
            getSides().add(Direction.values()[containerInfoTag.getIntOr("side" + i, 0)]);
        }
    }

    /**
     * Writes the container info to a buffer.
     *
     * @param buf the buffer to write to.
     */
    public void encode(FriendlyByteBuf buf)
    {
        buf.writeBlockPos(blockPos);
        buf.writeIdentifier(BuiltInRegistries.BLOCK.getKey(block));
        buf.writeVarInt(sides.size());

        for (Direction side : sides)
        {
            buf.writeEnum(side);
        }
    }

    /**
     * Reads a container info from a buffer.
     *
     * @param buf the buffer to read from.
     * @return the container info.
     */
    public void decode(FriendlyByteBuf buf)
    {
        setBlockPos(buf.readBlockPos());
        setBlock(BuiltInRegistries.BLOCK.getValue(buf.readIdentifier()));
        int size = buf.readVarInt();

        for (int i = 0; i < size; i++)
        {
            getSides().add(buf.readEnum(Direction.class));
        }
    }

    /**
     * @return whether the container info is configured with a block and sides to interact with.
     */
    public boolean isConfigured()
    {
        return getBlock() != Blocks.AIR && !getSides().isEmpty();
    }

    /**
     * @return the x coordinate of the container.
     */
    public int getX()
    {
        return blockPos.getX();
    }

    /**
     * Sets the x coordinate of the container.
     */
    public void setX(int x)
    {
        this.blockPos = new BlockPos(x, blockPos.getY(), blockPos.getZ());
    }

    /**
     * @return the y coordinate of the container.
     */
    public int getY()
    {
        return blockPos.getY();
    }

    /**
     * Sets the y coordinate of the container.
     */
    public void setY(int y)
    {
        this.blockPos = new BlockPos(blockPos.getX(), y, blockPos.getZ());
    }

    /**
     * @return the z coordinate of the container.
     */
    public int getZ()
    {
        return blockPos.getZ();
    }

    /**
     * Sets the z coordinate of the container.
     */
    public void setZ(int z)
    {
        this.blockPos = new BlockPos(blockPos.getX(), blockPos.getY(), z);
    }

    /**
     * @return the position of the container.
     */
    public BlockPos getBlockPos()
    {
        return blockPos;
    }

    /**
     * Sets the position of the container.
     */
    public void setBlockPos(BlockPos blockPos)
    {
        this.blockPos = blockPos;
    }

    /**
     * @return the block of the container.
     */
    public Block getBlock()
    {
        return block;
    }

    /**
     * Sets the block of the container.
     */
    public void setBlock(Block block)
    {
        this.block = block;
    }

    /**
     * @return the list of sides to interact with in priority order.
     */
    public List<Direction> getSides()
    {
        return sides;
    }

    /**
     * Sets the list of sides to interact with in priority order.
     */
    public void setSides(List<Direction> sides)
    {
        this.sides = sides;
    }
}
