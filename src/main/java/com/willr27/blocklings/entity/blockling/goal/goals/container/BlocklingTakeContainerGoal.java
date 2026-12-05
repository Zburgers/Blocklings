package com.willr27.blocklings.entity.blockling.goal.goals.container;

import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.entity.blockling.goal.config.ContainerInfo;
import com.willr27.blocklings.entity.blockling.goal.config.iteminfo.ItemInfo;
import com.willr27.blocklings.entity.blockling.task.BlocklingTasks;
import com.willr27.blocklings.entity.blockling.task.config.ItemConfigurationTypeProperty;
import com.willr27.blocklings.inventory.AbstractInventory;
import net.minecraft.core.Direction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;

import java.util.UUID;

/**
 * Finds nearby containers and takes items from them.
 */
public class BlocklingTakeContainerGoal extends BlocklingContainerGoal
{
    /**
     * @param taskId    the taskId associated with the goal's task.
     * @param blockling the blockling.
     * @param tasks     the blockling tasks.
     */
    public BlocklingTakeContainerGoal(UUID taskId, BlocklingEntity blockling, BlocklingTasks tasks)
    {
        super(taskId, blockling, tasks);
    }

    @Override
    protected boolean tryTransferItems(ContainerInfo containerInfo, boolean simulate)
    {
        BlockEntity tileEntity = containerAsTileEntity(containerInfo);

        if (tileEntity == null)
        {
            return false;
        }

        AbstractInventory inv = blockling.getEquipment();
        int remainingTakeAmount = getTransferAmount();

        // Loop through each item and try to take it from the container.
        for (ItemInfo itemInfo : itemInfoSet)
        {
            // If we have taken all the items we can then stop.
            if (remainingTakeAmount <= 0)
            {
                break;
            }

            int startInventoryAmount = itemInfo.getStartInventoryAmount() != null ? itemInfo.getStartInventoryAmount() : Integer.MAX_VALUE;
            int startContainerAmount = itemInfo.getStartContainerAmount() != null ? itemInfo.getStartContainerAmount() : 0;
            int stopInventoryAmount = itemInfo.getStopInventoryAmount() != null ? itemInfo.getStopInventoryAmount() : Integer.MAX_VALUE;
            int stopContainerAmount = itemInfo.getStopContainerAmount() != null ? itemInfo.getStopContainerAmount() : 0;
            Item item = itemInfo.getItem();

            ItemStack remainingStack = new ItemStack(item, remainingTakeAmount);
            int amountOfSpaceInInventoryForItem = remainingStack.getCount() - inv.addItem(remainingStack, true).getCount();

            // If there is no space in the inventory for the item then skip it.
            if (amountOfSpaceInInventoryForItem == 0)
            {
                continue;
            }

            // Loop through each selected side of the container (in priority order) and try to take the item from it.
            for (Direction direction : containerInfo.getSides())
            {
                // If there is no space in the inventory for the item then skip it. We need to check again here as we
                // may have taken some items from the container in the previous loop.
                if (amountOfSpaceInInventoryForItem == 0)
                {
                    continue;
                }

                Storage<ItemVariant> itemHandler = getItemStorage(tileEntity, direction);

                // Something has probably gone wrong if the item handler is null, but we have to check.
                if (itemHandler == null)
                {
                    return false;
                }

                // Skip any items that are not in the container.
                if (itemConfigurationTypeProperty.getType() == ItemConfigurationTypeProperty.Type.SIMPLE && !hasItemInContainer(itemHandler, item))
                {
                    continue;
                }

                // If we are using the advanced configuration check the item's inventory and container amounts.
                if (itemConfigurationTypeProperty.getType() == ItemConfigurationTypeProperty.Type.ADVANCED)
                {
                    int inventoryAmount = countItemsInInventory(item);
                    int containerAmount = countItemsInContainer(itemHandler, item);

                    // We always want to check if the stop amounts have been reached.
                    if (inventoryAmount >= stopInventoryAmount || containerAmount <= stopContainerAmount)
                    {
                        continue;
                    }

                    // If the task is not currently executing then we want to check if the start amounts have been reached.
                    if (getState() != State.ACTIVE)
                    {
                        if (inventoryAmount >= startInventoryAmount || containerAmount <= startContainerAmount)
                        {
                            continue;
                        }
                    }

                    // Make sure we don't deposit more items than the user has configured.
                    remainingTakeAmount = Math.min(remainingTakeAmount, Math.min(stopInventoryAmount - inventoryAmount, containerAmount - stopContainerAmount));
                }

                // If we have taken all the items we can then stop.
                if (remainingTakeAmount <= 0)
                {
                    break;
                }

                // Only try to take what is needed and the blockling has room for.
                int amountToTake = Math.min(remainingTakeAmount, amountOfSpaceInInventoryForItem);
                int amountTaken = 0;
                try (Transaction transaction = Transaction.openOuter())
                {
                    var views = new java.util.ArrayList<net.fabricmc.fabric.api.transfer.v1.storage.StorageView<ItemVariant>>();
                    itemHandler.nonEmptyViews().forEach(views::add);
                    for (var view : views.reversed())
                    {
                        if (amountTaken >= amountToTake) break;
                        ItemVariant variant = view.getResource();
                        if (variant.getItem() == item)
                        {
                            int extracted = (int) view.extract(variant, amountToTake - amountTaken, transaction);
                            if (extracted > 0)
                            {
                                if (simulate) return true;
                                ItemStack remainder = inv.addItem(variant.toStack(extracted), false);
                                if (!remainder.isEmpty()) blockling.dropItemStack(remainder);
                                amountTaken += extracted;
                            }
                        }
                    }
                    transaction.commit();
                }

                // Update the amount of items we have taken.
                remainingTakeAmount -= amountTaken;
                amountOfSpaceInInventoryForItem -= amountTaken;
            }
        }

        return remainingTakeAmount < getTransferAmount();
    }

    @Override
    public boolean hasItemsToTransfer()
    {
        for (ItemInfo itemInfo : itemInfoSet)
        {
            for (ContainerInfo containerInfo : containerInfos)
            {
                BlockEntity tileEntity = containerAsTileEntity(containerInfo);

                if (tileEntity == null)
                {
                    return false;
                }

                for (Direction direction : containerInfo.getSides())
                {
                    Storage<ItemVariant> itemHandler = getItemStorage(tileEntity, direction);

                    if (itemHandler == null)
                    {
                        return false;
                    }

                    if (hasItemInContainer(itemHandler, itemInfo.getItem()))
                    {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    @Override
    public boolean isTakeItems()
    {
        return true;
    }
}
