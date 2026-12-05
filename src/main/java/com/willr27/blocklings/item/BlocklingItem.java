package com.willr27.blocklings.item;

import com.willr27.blocklings.Blocklings;
import com.willr27.blocklings.entity.BlocklingsEntityTypes;
import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.entity.blockling.attribute.BlocklingAttributes;
import com.willr27.blocklings.entity.blockling.task.BlocklingTasks;
import com.willr27.blocklings.entity.blockling.task.Task;
import com.willr27.blocklings.util.Version;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;

import java.util.Locale;
import java.util.function.Consumer;

/** A Blockling packed by its owner with its inventory and progression intact. */
public class BlocklingItem extends Item
{
    public BlocklingItem(Properties properties)
    {
        super(properties);
    }

    public static ItemStack create(BlocklingEntity blockling)
    {
        ItemStack stack = new ItemStack(BlocklingsItems.BLOCKLING);
        stack.set(DataComponents.CUSTOM_NAME, blockling.getName().copy().withStyle(ChatFormatting.GOLD));
        stack.set(DataComponents.ITEM_MODEL, Blocklings.id("blockling_" + blockling.getBlocklingType().key));

        CompoundTag data = new CompoundTag();
        data.put("blockling", blockling.writeToNBT());
        data.putString("version", Blocklings.VERSION.toString());
        data.putFloat("health", blockling.getHealth());
        data.putFloat("max_health", blockling.getMaxHealth());
        for (BlocklingAttributes.Level level : BlocklingAttributes.Level.values())
        {
            data.putInt(level.name().toLowerCase(Locale.ROOT) + "_level", blockling.getStats().getLevelAttribute(level).getValue());
        }
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
        return stack;
    }

    @Override
    public InteractionResult useOn(UseOnContext context)
    {
        if (context.getLevel().isClientSide())
        {
            return InteractionResult.SUCCESS;
        }
        if (!(context.getLevel() instanceof ServerLevel world) || context.getPlayer() == null)
        {
            return InteractionResult.FAIL;
        }

        ItemStack stack = context.getItemInHand();
        Player player = context.getPlayer();
        BlockPos position = context.getClickedPos();
        if (!world.getBlockState(position).getCollisionShape(world, position).isEmpty())
        {
            position = position.relative(context.getClickedFace());
        }

        BlocklingEntity blockling = new BlocklingEntity(BlocklingsEntityTypes.BLOCKLING, world);
        blockling.setPos(position.getX() + 0.5, position.getY(), position.getZ() + 0.5);
        if (!world.noCollision(blockling))
        {
            return InteractionResult.FAIL;
        }
        blockling.finalizeSpawn(world, world.getCurrentDifficultyAt(position), EntitySpawnReason.SPAWN_ITEM_USE, null);
        blockling.tame(player);

        CompoundTag data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        CompoundTag entity = data.getCompound("entity").orElse(data);
        CompoundTag state = entity.getCompound("blockling").orElse(null);
        if (state == null)
        {
            for (Task task : blockling.getTasks().getPrioritisedTasks())
            {
                if (task.isConfigured() && task.getType() == BlocklingTasks.WANDER)
                {
                    task.setType(BlocklingTasks.FOLLOW, false);
                }
            }
        }
        else
        {
            String version = state.getStringOr("blocklings_version", data.getStringOr("version", Blocklings.VERSION.toString()));
            blockling.readFromNBT(state, new Version(version));
            blockling.setHealth(data.getFloatOr("health", blockling.getMaxHealth()));
        }
        Component name = stack.get(DataComponents.CUSTOM_NAME);
        if (name != null)
        {
            blockling.setCustomName(Component.literal(name.getString()));
        }
        else if (data.contains("custom_name"))
        {
            blockling.setCustomName(Component.literal(data.getStringOr("custom_name", "Blockling")));
        }

        if (!world.addFreshEntity(blockling))
        {
            return InteractionResult.FAIL;
        }
        stack.consume(1, player);
        return InteractionResult.SUCCESS;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
            Consumer<Component> tooltip, TooltipFlag flag)
    {
        CompoundTag data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (data.contains("blockling") || data.contains("entity"))
        {
            tooltip.accept(Blocklings.translate("attribute.health.name").append(": ")
                    .append(data.getIntOr("health", 0) + "/" + data.getIntOr("max_health", 0)).withStyle(ChatFormatting.GREEN));
            for (BlocklingAttributes.Level level : BlocklingAttributes.Level.values())
            {
                String key = level.name().toLowerCase(Locale.ROOT) + "_level";
                tooltip.accept(Blocklings.translate("attribute." + key + ".name").append(": ")
                        .append(Integer.toString(data.getIntOr(key, 0))).withStyle(ChatFormatting.GRAY));
            }
        }
        super.appendHoverText(stack, context, display, tooltip, flag);
    }
}
