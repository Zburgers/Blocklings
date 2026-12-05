package com.willr27.blocklings.util;

import com.willr27.blocklings.Blocklings;
import com.willr27.blocklings.config.BlocklingsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.world.Container;
import com.google.common.base.Suppliers;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;
import java.util.*;

/**
 * A class containing utility functions for blocks.
 */
public class BlockUtil
{
    /**
     * The most recent world to load (used to then lazy load the list of valid containers).
     */
    @Nullable
    public static Level latestWorld;

    /**
     * The list of blocks that are considered containers.
     */
    public static Supplier<List<Block>> CONTAINERS = Suppliers.memoize(BlockUtil::createContainersList);

    /**
     * @return the set of blocks that are regarded as containers.
     */
    public static List<Block> createContainersList()
    {
        Blocklings.LOGGER.info("Creating valid containers set.");

        if (latestWorld == null)
        {
            Blocklings.LOGGER.error("Tried to initialise valid containers set before a world was loaded!");

            return new ArrayList<>();
        }

        List<Block> containers = new ArrayList<>();
        BlockPos posToReplace = new BlockPos(0, 0, 0);

        for (Block block : BuiltInRegistries.BLOCK)
        {
            if (!block.defaultBlockState().hasBlockEntity())
            {
                continue;
            }

            BlockEntity blockEntity = ((EntityBlock) block).newBlockEntity(posToReplace, block.defaultBlockState());

            if (blockEntity == null)
            {
                continue;
            }

            if (blockEntity instanceof Container)
            {
                containers.add(block);
            }
        }

        return containers;
    }

    /**
     * Checks if the given block is a container.
     *
     * @param block the block to check.
     * @return true if the block is a container, false otherwise.
     */
    public static boolean isContainer(Block block)
    {
        return CONTAINERS.get().contains(block);
    }

    /**
     * The list of blocks that are considered ores.
     */
    public static Supplier<Set<Block>> ORES = Suppliers.memoize(BlockUtil::createOresList);

    /**
     * @return the list of blocks that are regarded as ores.
     */
    public static Set<Block> createOresList()
    {
        Blocklings.LOGGER.info("Creating ores list.");

        Set<Block> ores = new HashSet<>();

        List<? extends String> additionalBlocks = BlocklingsConfig.COMMON.additionalOres;
        List<? extends String> excludedBlocks = BlocklingsConfig.COMMON.excludedOres;

        ores.clear();

        for (Block block : BuiltInRegistries.BLOCK.stream().toList())
        {
            if (!block.defaultBlockState().is(ConventionalBlockTags.ORES))
            {
                continue;
            }

            if (excludedBlocks.contains(BuiltInRegistries.BLOCK.getKey(block).toString()))
            {
                continue;
            }

            ores.add(block);
        }

        for (String entry : additionalBlocks)
        {
            Runnable warn = () -> Blocklings.LOGGER.warn("Skipping additional ore \"" + entry + "\".");

            Block block = BuiltInRegistries.BLOCK.getValue(Identifier.parse(entry));

            if (block == Blocks.AIR)
            {
                warn.run();

                continue;
            }

            if (excludedBlocks.contains(entry))
            {
                warn.run();

                continue;
            }

            ores.add(block);
        }

        return ores;
    }

    /**
     * @param block the block to check.
     * @return true if the block is an ore.
     */
    public static boolean isOre(Block block)
    {
        return ORES.get().contains(block);
    }

    /**
     * @param blockItem a block in item form.
     * @return true if the block item is an ore.
     */
    public static boolean isOre(Item blockItem)
    {
        return getOre(blockItem) != null;
    }

    /**
     * Gets the block of the given block item.
     *
     * @param blockItem a block in item form.
     * @return the block if it is an ore else null.
     */
    @Nullable
    public static Block getOre(Item blockItem)
    {
        for (Block ore : ORES.get())
        {
            if (new ItemStack(ore).getItem() == blockItem)
            {
                return ore;
            }
        }

        return null;
    }

    /**
     * Represents the 3 blocks that make up a tree.
     */
    public static class TreeTuple
    {
        /**
         * The block that makes up the trunk of the tree.
         */
        public final Block log;

        /**
         * The block that makes up the leaves of the tree.
         */
        public final Block leaves;

        /**
         * The sapling block for the tree.
         */
        public final Block sapling;

        /**
         * @param log the log block.
         * @param leaves the leaves block.
         * @param sapling the sapling block.
         */
        public TreeTuple(Block log, Block leaves, Block sapling)
        {
            this.log = log;
            this.leaves = leaves;
            this.sapling = sapling;
        }

        @Override
        public boolean equals(Object obj)
        {
            if (obj instanceof TreeTuple)
            {
                TreeTuple tree = (TreeTuple) obj;

                return tree.log == log && tree.leaves == leaves && tree.sapling == sapling;
            }

            return super.equals(obj);
        }
    }

    /**
     * The list of trees.
     */
    public static Supplier<List<TreeTuple>> TREES = Suppliers.memoize(BlockUtil::createTreesList);

    /**
     * @return the list of trees.
     */
    public static List<TreeTuple> createTreesList()
    {
        Blocklings.LOGGER.info("Creating trees list.");

        List<TreeTuple> trees = new ArrayList<>();

        List<? extends String> customTrees = BlocklingsConfig.COMMON.customTrees;

        trees.clear();

        trees.add(new TreeTuple(Blocks.ACACIA_LOG, Blocks.ACACIA_LEAVES, Blocks.ACACIA_SAPLING));
        trees.add(new TreeTuple(Blocks.BIRCH_LOG, Blocks.BIRCH_LEAVES, Blocks.BIRCH_SAPLING));
        trees.add(new TreeTuple(Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_LEAVES, Blocks.DARK_OAK_SAPLING));
        trees.add(new TreeTuple(Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES, Blocks.JUNGLE_SAPLING));
        trees.add(new TreeTuple(Blocks.OAK_LOG, Blocks.OAK_LEAVES, Blocks.OAK_SAPLING));
        trees.add(new TreeTuple(Blocks.SPRUCE_LOG, Blocks.SPRUCE_LEAVES, Blocks.SPRUCE_SAPLING));

        for (String treeString : customTrees)
        {
            Runnable warn = () -> Blocklings.LOGGER.warn("The custom tree \"" + treeString + "\" is invalid and won't be added. Should look like \"[minecraft:oak_log; minecraft:oak_leaf; minecraft:oak_sapling]\".");

            if (!treeString.startsWith("[") || !treeString.endsWith("]") || treeString.length() < 10)
            {
                warn.run();

                continue;
            }

            String[] splitTreeString = treeString.substring(1, treeString.length() - 1).split("; ");

            if (splitTreeString.length != 3)
            {
                warn.run();

                continue;
            }

            Block log = BuiltInRegistries.BLOCK.getValue(Identifier.parse(splitTreeString[0]));
            Block leaves = BuiltInRegistries.BLOCK.getValue(Identifier.parse(splitTreeString[1]));
            Block sapling = BuiltInRegistries.BLOCK.getValue(Identifier.parse(splitTreeString[2]));

            if (log == Blocks.AIR || leaves == Blocks.AIR || sapling == Blocks.AIR)
            {
                warn.run();

                continue;
            }

            TreeTuple tree = new TreeTuple(log, leaves, sapling);

            if (!trees.contains(tree))
            {
                trees.add(tree);
            }
        }

        return trees;
    }

    /**
     * @param block the block to check.
     * @return true if the block is a log.
     */
    public static boolean isLog(Block block)
    {
        return TREES.get().stream().anyMatch(tree -> tree.log == block);
    }

    /**
     * @param blockItem a block in item form.
     * @return true if the block item is a log.
     */
    public static boolean isLog(Item blockItem)
    {
        return getLog(blockItem) != null;
    }

    /**
     * Gets the block of the given block item.
     *
     * @param blockItem a block in item form.
     * @return the block if it is a log else null.
     */
    @Nullable
    public static Block getLog(Item blockItem)
    {
        for (TreeTuple tree : TREES.get())
        {
            if (new ItemStack(tree.log).getItem() == blockItem)
            {
                return tree.log;
            }
        }

        return null;
    }

    /**
     * @param block the block to check.
     * @return true if the block is leaves.
     */
    public static boolean isLeaves(Block block)
    {
        return TREES.get().stream().anyMatch(tree -> tree.leaves == block);
    }

    /**
     * @param blockItem a block in item form.
     * @return true if the block item is a leaf.
     */
    public static boolean isLeaves(Item blockItem)
    {
        return getLeaves(blockItem) != null;
    }

    /**
     * Gets the leaves block of the given log block.
     *
     * @return the block if it is leaves else null.
     */
    @Nullable
    public static Block getLeaves(Block logBlock)
    {
        for (TreeTuple tree : TREES.get())
        {
            if (tree.log == logBlock)
            {
                return tree.leaves;
            }
        }

        return null;
    }

    /**
     * Gets the block of the given block item.
     *
     * @param blockItem a block in item form.
     * @return the block if it is leaves else null.
     */
    @Nullable
    public static Block getLeaves(Item blockItem)
    {
        for (TreeTuple tree : TREES.get())
        {
            if (new ItemStack(tree.leaves).getItem() == blockItem)
            {
                return tree.leaves;
            }
        }

        return null;
    }

    /**
     * @param block the block to check.
     * @return true if the block is a sapling.
     */
    public static boolean isSapling(Block block)
    {
        return TREES.get().stream().anyMatch(tree -> tree.sapling == block);
    }

    /**
     * @param blockItem a block in item form.
     * @return true if the block item is a sapling.
     */
    public static boolean isSapling(Item blockItem)
    {
        return getSapling(blockItem) != null;
    }

    /**
     * Gets the block of the given block item.
     *
     * @param blockItem a block in item form.
     * @return the block if it is a sapling else null.
     */
    @Nullable
    public static Block getSapling(Item blockItem)
    {
        for (TreeTuple tree : TREES.get())
        {
            if (new ItemStack(tree.sapling).getItem() == blockItem)
            {
                return tree.sapling;
            }
        }

        return null;
    }

    /**
     * Gets the sapling block for the given log.
     *
     * @param logBlock the log block.
     * @return the sapling if the log block is recognised, else null.
     */
    @Nullable
    public static Block getSaplingFromLog(Block logBlock)
    {
        for (TreeTuple tree : TREES.get())
        {
            if (tree.log == logBlock)
            {
                return tree.sapling;
            }
        }

        return null;
    }

    /**
     * The list of blocks that are considered crops.
     */
    public static Supplier<Set<Block>> CROPS = Suppliers.memoize(BlockUtil::createCropsList);

    /**
     * @return the list of blocks that are regarded as crops.
     */
    public static Set<Block> createCropsList()
    {
        Blocklings.LOGGER.info("Creating crops list.");

        Set<Block> crops = new HashSet<>();

        crops.clear();

        crops.add(Blocks.WHEAT);
        crops.add(Blocks.BEETROOTS);
        crops.add(Blocks.CARROTS);
        crops.add(Blocks.POTATOES);
        crops.add(Blocks.PUMPKIN);
        crops.add(Blocks.MELON);

        for (String additionalString : BlocklingsConfig.COMMON.additionalCrops)
        {
            Runnable warn = () -> Blocklings.LOGGER.warn("Skipping additional crop \"" + additionalString + "\".");

            Block block = BuiltInRegistries.BLOCK.getValue(Identifier.parse(additionalString));

            if (block == Blocks.AIR)
            {
                warn.run();

                continue;
            }

            crops.add(block);
        }

        for (String excludedString : BlocklingsConfig.COMMON.excludedCrops)
        {
            crops.remove(BuiltInRegistries.BLOCK.getValue(Identifier.parse(excludedString)));
        }

        return crops;
    }

    /**
     * @param block the block to check.
     * @return true if the block is a crop.
     */
    public static boolean isCrop(Block block)
    {
        return CROPS.get().contains(block);
    }

    /**
     * @param blockItem a block in item form.
     * @return true if the block item is a crop.
     */
    public static boolean isCrop(Item blockItem)
    {
        return getCrop(blockItem) != null;
    }

    /**
     * Gets the block of the given block item.
     *
     * @param blockItem a block in item form.
     * @return the block if it is a crop else null.
     */
    @Nullable
    public static Block getCrop(Item blockItem)
    {
        for (Block crop : CROPS.get())
        {
            if (new ItemStack(crop).getItem() == blockItem)
            {
                return crop;
            }
        }

        return null;
    }

    /**
     * @param world the world the block is being checked in.
     * @param block the block to check.
     * @param pos the position in the world at which to check.
     * @return true if the block can be placed at the given location.
     */
    public static boolean canPlaceAt(Level world, Block block, BlockPos pos)
    {
        return block.defaultBlockState().canSurvive(world, pos);
    }

    /**
     * @param percentage the percentage to convert to block break progress.
     * @return the block break progress.
     */
    public static int calcBlockBreakProgress(float percentage)
    {
        return (int) (10 * percentage);
    }

    /**
     * Checks whether all adjacent blocks are solid.
     *
     * @param world the world the block is in.
     * @param blockPos the block position to test.
     * @return true if all adjacent blocks are solid.
     */
    public static boolean areAllAdjacentBlocksSolid(Level world, BlockPos blockPos)
    {
        return !Arrays.stream(getAdjacentBlockPositions(blockPos)).anyMatch(blockPos1 -> !world.getBlockState(blockPos1).isSolid());
    }

    /**
     * Gets the positions adjacent to the given block pos.
     * Does not include diagonals.
     *
     * @param blockPos the position to get the adjacent positions of.
     * @return an array of the adjacent block positions.
     */
    public static BlockPos[] getAdjacentBlockPositions(BlockPos blockPos)
    {
        return new BlockPos[]
        {
            blockPos.offset(-1, 0, 0),
            blockPos.offset(1, 0, 0),
            blockPos.offset(0, -1, 0),
            blockPos.offset(0, 1, 0),
            blockPos.offset(0, 0, -1),
            blockPos.offset(0, 0, 1),
        };
    }

    /**
     * Gets the positions surrounding the given block pos.
     * Includes diagonals.
     *
     * @param blockPos the position to get the surrounding positions of.
     * @return an array of the surrounding block positions.
     */
    public static BlockPos[] getSurroundingBlockPositions(BlockPos blockPos)
    {
        return new BlockPos[]
        {
            // Blocks at the same level first.
            blockPos.offset(-1, 0, -1),
            blockPos.offset(-1, 0, 0),
            blockPos.offset(-1, 0, 1),
            blockPos.offset(0, 0, -1),
            blockPos.offset(0, 0, 1),
            blockPos.offset(1, 0, -1),
            blockPos.offset(1, 0, 0),
            blockPos.offset(1, 0, 1),
            // Then blocks below.
            blockPos.offset(-1, -1, -1),
            blockPos.offset(-1, -1, 0),
            blockPos.offset(-1, -1, 1),
            blockPos.offset(0, -1, -1),
            blockPos.offset(0, -1, 0),
            blockPos.offset(0, -1, 1),
            blockPos.offset(1, -1, -1),
            blockPos.offset(1, -1, 0),
            blockPos.offset(1, -1, 1),
            // Then blocks above.
            blockPos.offset(0, 1, -1),
            blockPos.offset(0, 1, 0),
            blockPos.offset(0, 1, 1),
            blockPos.offset(-1, 1, -1),
            blockPos.offset(-1, 1, 0),
            blockPos.offset(-1, 1, 1),
            blockPos.offset(1, 1, -1),
            blockPos.offset(1, 1, 0),
            blockPos.offset(1, 1, 1),
        };
    }

    /**
     * @return the distance squared between two blocks from center to center.
     */
    public static double distanceSq(BlockPos blockPos1, BlockPos blockPos2)
    {
        return blockPos1.distToLowCornerSqr(blockPos2.getX(), blockPos2.getY(), blockPos2.getZ());
    }
}
