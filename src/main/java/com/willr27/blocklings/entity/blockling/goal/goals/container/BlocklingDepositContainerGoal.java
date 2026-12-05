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
 * Finds nearby containers and deposits items into them.
 */
public class BlocklingDepositContainerGoal extends BlocklingContainerGoal
{
    /**
     * @param taskId    the taskId associated with the goal's task.
     * @param blockling the blockling.
     * @param tasks     the blockling tasks.
     */
    public BlocklingDepositContainerGoal(UUID taskId, BlocklingEntity blockling, BlocklingTasks tasks)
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
        int remainingDepositAmount = getTransferAmount();

        // Loop through each item and try to take it from the blockling's inventory.
        for (ItemInfo itemInfo : itemInfoSet)
        {
            // If we have deposited all the items we can then stop.
            if (remainingDepositAmount <= 0)
            {
                break;
            }

            Item item = itemInfo.getItem();

            // Skip any items that are not in the container's inventory.
            if (itemConfigurationTypeProperty.getType() == ItemConfigurationTypeProperty.Type.SIMPLE && !hasItemInInventory(item))
            {
                continue;
            }

            int startInventoryAmount = itemInfo.getStartInventoryAmount() != null ? itemInfo.getStartInventoryAmount() : 0;
            int startContainerAmount = itemInfo.getStartContainerAmount() != null ? itemInfo.getStartContainerAmount() : Integer.MAX_VALUE;
            int stopInventoryAmount = itemInfo.getStopInventoryAmount() != null ? itemInfo.getStopInventoryAmount() : 0;
            int stopContainerAmount = itemInfo.getStopContainerAmount() != null ? itemInfo.getStopContainerAmount() : Integer.MAX_VALUE;

            // Loop through each selected side of the container (in priority order) and try to deposit the item in it.
            for (Direction direction : containerInfo.getSides())
            {
                Storage<ItemVariant> itemHandler = getItemStorage(tileEntity, direction);

                // Something has probably gone wrong if the item handler is null, but we have to check.
                if (itemHandler == null)
                {
                    return false;
                }

                int amountOfSpaceInContainerForItem;
                try (Transaction transaction = Transaction.openOuter())
                {
                    amountOfSpaceInContainerForItem = (int) itemHandler.insert(ItemVariant.of(item), remainingDepositAmount, transaction);
                }

                // If there is no space in the container for the item then continue to the next direction.
                if (amountOfSpaceInContainerForItem == 0)
                {
                    continue;
                }

                // If we are using the advanced configuration check the item's inventory and container amounts.
                if (itemConfigurationTypeProperty.getType() == ItemConfigurationTypeProperty.Type.ADVANCED)
                {
                    int inventoryAmount = countItemsInInventory(item);
                    int containerAmount = countItemsInContainer(itemHandler, item);

                    // We always want to check if the stop amounts have been reached.
                    if (inventoryAmount <= stopInventoryAmount || containerAmount >= stopContainerAmount)
                    {
                        continue;
                    }

                    // If the task is not currently executing then we want to check if the start amounts have been reached.
                    else
                    {
                        if (inventoryAmount <= startInventoryAmount || containerAmount >= startContainerAmount)
                        {
                            continue;
                        }
                    }

                    // Make sure we don't deposit more items than the user has configured.
                    remainingDepositAmount = Math.min(remainingDepositAmount, Math.min(inventoryAmount - stopInventoryAmount, stopContainerAmount - containerAmount));
                }

                // If we have deposited all the items we can then stop.
                if (remainingDepositAmount <= 0)
                {
                    break;
                }

                // Only try to deposit what is needed and the container has room for.
                int amountToDeposit = Math.min(remainingDepositAmount, amountOfSpaceInContainerForItem);
                ItemStack stackLeftToDeposit = new ItemStack(item, amountToDeposit);

                ItemStack available = inv.takeItem(stackLeftToDeposit, true);
                if (available.isEmpty()) continue;
                int amountTaken;
                try (Transaction transaction = Transaction.openOuter())
                {
                    amountTaken = (int) itemHandler.insert(ItemVariant.of(available), available.getCount(), transaction);
                    if (amountTaken == 0)
                    {
                        continue;
                    }
                    if (simulate)
                    {
                        return true;
                    }
                    inv.takeItem(available.copyWithCount(amountTaken), false);
                    transaction.commit();
                }

                // Update the amount of items we have taken.
                remainingDepositAmount -= amountTaken;
            }
        }

        return remainingDepositAmount < getTransferAmount();
    }

    @Override
    public boolean hasItemsToTransfer()
    {
        for (ItemInfo itemInfo : itemInfoSet)
        {
            if (hasItemInInventory(itemInfo.getItem()))
            {
                return true;
            }
        }

        return false;
    }

    @Override
    public boolean isTakeItems()
    {
        return false;
    }
}
