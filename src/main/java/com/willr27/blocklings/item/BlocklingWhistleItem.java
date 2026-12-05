package com.willr27.blocklings.item;

import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.sound.BlocklingsSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/** Returns a bound, loaded Blockling to its owner. */
public class BlocklingWhistleItem extends Item
{
    private static final String BLOCKLING_UUID_KEY = "blockling_uuid";
    private static final String BLOCKLING_NAME_KEY = "blockling_name";
    private static final Map<BlocklingEntity, Set<ItemStack>> WHISTLES = new WeakHashMap<>();

    public BlocklingWhistleItem(Properties properties)
    {
        super(properties.durability(64));
    }

    public static void setBlockling(ItemStack stack, BlocklingEntity blockling)
    {
        if (!blockling.level().isClientSide())
        {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, data ->
            {
                data.store(BLOCKLING_UUID_KEY, UUIDUtil.CODEC, blockling.getUUID());
                data.putString(BLOCKLING_NAME_KEY, blockling.getName().getString());
            });
            remember(blockling, stack);
        }
    }

    private static void remember(BlocklingEntity blockling, ItemStack stack)
    {
        WHISTLES.computeIfAbsent(blockling, key -> Collections.newSetFromMap(new WeakHashMap<>())).add(stack);
    }

    public static void onBlocklingDestroyed(BlocklingEntity blockling)
    {
        Set<ItemStack> stacks = WHISTLES.remove(blockling);
        if (stacks != null)
        {
            for (ItemStack stack : stacks)
            {
                if (data(stack).read(BLOCKLING_UUID_KEY, UUIDUtil.CODEC).filter(blockling.getUUID()::equals).isPresent())
                {
                    CustomData.update(DataComponents.CUSTOM_DATA, stack, tag ->
                    {
                        tag.remove(BLOCKLING_UUID_KEY);
                        tag.remove(BLOCKLING_NAME_KEY);
                    });
                }
            }
        }
    }

    private static CompoundTag data(ItemStack stack)
    {
        return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
    }

    public static @Nullable BlocklingEntity findBlockling(ItemStack stack, Level level)
    {
        return data(stack).read(BLOCKLING_UUID_KEY, UUIDUtil.CODEC).map(level::getEntity)
                .filter(BlocklingEntity.class::isInstance).map(BlocklingEntity.class::cast).orElse(null);
    }

    @Override
    public InteractionResult use(Level world, Player player, InteractionHand hand)
    {
        ItemStack stack = player.getItemInHand(hand);
        if (world instanceof ServerLevel level)
        {
            BlocklingEntity blockling = findBlockling(stack, level);
            if (blockling != null && blockling.isOwnedBy(player))
            {
                blockling.teleportTo(player.getX(), player.getY(), player.getZ());
                stack.hurtAndBreak(1, player, hand);
                level.playSound(null, player.blockPosition(), BlocklingsSounds.BLOCKLING_WHISTLE, SoundSource.PLAYERS, 1.0F, 1.5F);
                return InteractionResult.SUCCESS;
            }
            return InteractionResult.FAIL;
        }
        // Only swing on the client when the whistle is bound; the server decides whether the recall happens.
        return data(stack).read(BLOCKLING_UUID_KEY, UUIDUtil.CODEC).isPresent() ? InteractionResult.SUCCESS : InteractionResult.FAIL;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel world, Entity entity, @Nullable EquipmentSlot slot)
    {
        BlocklingEntity blockling = findBlockling(stack, world);
        if (blockling != null)
        {
            remember(blockling, stack);
            String name = blockling.getName().getString();
            if (!name.equals(data(stack).getStringOr(BLOCKLING_NAME_KEY, "")))
            {
                CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(BLOCKLING_NAME_KEY, name));
            }
        }
    }

    @Override
    public Component getName(ItemStack stack)
    {
        return data(stack).getString(BLOCKLING_NAME_KEY).<Component>map(name ->
                super.getName(stack).copy().append(" (" + name + ")").withStyle(ChatFormatting.LIGHT_PURPLE))
                .orElseGet(() -> super.getName(stack));
    }
}
