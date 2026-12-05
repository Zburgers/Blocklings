package com.willr27.blocklings.util;

import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Holder;
import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.entity.blockling.BlocklingType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import org.jspecify.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * A utility class for working with tools.
 */
public class ToolUtil
{
    /**
     * The list of tools that are classed as weapons.
     */
    private static final List<Item> WEAPONS = new ArrayList<>();

    /**
     * The list of tools that are classed as pickaxes.
     */
    private static final List<Item> PICKAXES = new ArrayList<>();

    /**
     * The list of tools that are classed as axes.
     */
    private static final List<Item> AXES = new ArrayList<>();

    /**
     * The list of tools that are classed as hoes.
     */
    private static final List<Item> HOES = new ArrayList<>();

    /**
     * The list of all items that are classed as tools.
     */
    private static final List<Item> TOOLS = new ArrayList<>();

    /**
     * Initialises the lists of tools.
     */
    public static void init()
    {
        WEAPONS.clear();
        PICKAXES.clear();
        AXES.clear();
        HOES.clear();

        TOOLS.clear();
        WEAPONS.addAll(BuiltInRegistries.ITEM.stream().filter(item -> item.getDefaultInstance().is(ItemTags.SWORDS)).toList());
        PICKAXES.addAll(BuiltInRegistries.ITEM.stream().filter(item -> item.getDefaultInstance().is(ItemTags.PICKAXES) || item.isCorrectToolForDrops(item.getDefaultInstance(), Blocks.COAL_ORE.defaultBlockState())).toList());
        AXES.addAll(BuiltInRegistries.ITEM.stream().filter(item -> item.getDefaultInstance().is(ItemTags.AXES) || item.isCorrectToolForDrops(item.getDefaultInstance(), Blocks.OAK_LOG.defaultBlockState())).toList());
        HOES.addAll(BuiltInRegistries.ITEM.stream().filter(item -> item.getDefaultInstance().is(ItemTags.HOES) || item.isCorrectToolForDrops(item.getDefaultInstance(), Blocks.HAY_BLOCK.defaultBlockState())).toList());

        TOOLS.addAll(WEAPONS);
        TOOLS.addAll(PICKAXES);
        TOOLS.addAll(AXES);
        TOOLS.addAll(HOES);
    }

    /**
     * @return true if the given item is a weapon.
     */
    public static boolean isWeapon(ItemStack stack)
    {
        return isWeapon(stack.getItem());
    }

    /**
     * @return true if the given item is a weapon.
     */
    public static boolean isWeapon(Item item)
    {
        return WEAPONS.contains(item);
    }

    /**
     * @return true if the given item is a pickaxe.
     */
    public static boolean isPickaxe(ItemStack stack)
    {
        return isPickaxe(stack.getItem());
    }

    /**
     * @return true if the given item is a pickaxe.
     */
    public static boolean isPickaxe(Item item)
    {
        return PICKAXES.contains(item);
    }

    /**
     * @return true if the given item is a axe.
     */
    public static boolean isAxe(ItemStack stack)
    {
        return isAxe(stack.getItem());
    }

    /**
     * @return true if the given item is a axe.
     */
    public static boolean isAxe(Item item)
    {
        return AXES.contains(item);
    }

    /**
     * @return true if the given item is a hoe.
     */
    public static boolean isHoe(ItemStack stack)
    {
        return isHoe(stack.getItem());
    }

    /**
     * @return true if the given item is a hoe.
     */
    public static boolean isHoe(Item item)
    {
        return HOES.contains(item);
    }

    /**
     * @return true if the given item is a tool.
     */
    public static boolean isTool(ItemStack stack)
    {
        return isTool(stack.getItem());
    }

    /**
     * @return true if the given item is a tool.
     */
    public static boolean isTool(Item item)
    {
        return TOOLS.contains(item);
    }

    /** @return true when the stack is an available tool. */
    public static boolean isUseableTool(ItemStack stack)
    {
        return isTool(stack);
    }

    /**
     * @return the default attack speed of the given tool.
     */
    public static float getDefaultToolAttackSpeed(ItemStack stack)
    {
        return getToolAttackSpeed(stack, null);
    }

    /**
     * @param entity the target entity.
     * @return the attack speed of the given tool.
     */
    public static float getToolAttackSpeed(ItemStack stack, @Nullable LivingEntity entity)
    {
        return 4.0F + baseModifier(stack, Attributes.ATTACK_SPEED, "base_attack_speed");
    }

    /**
     * @return the default base damage of the given tool.
     */
    public static float getDefaultToolBaseDamage(ItemStack stack)
    {
        return getToolBaseDamage(stack, null);
    }

    /**
     * @param entity the target entity.
     * @return the base damage of the given tool.
     */
    public static float getToolBaseDamage(ItemStack stack, LivingEntity entity)
    {
        return 0.0F + baseModifier(stack, Attributes.ATTACK_DAMAGE, "base_attack_damage");
    }

    private static float baseModifier(ItemStack stack, Holder<Attribute> attribute, String modifierId)
    {
        if (!isUseableTool(stack))
        {
            return 0.0F;
        }
        Identifier id = Identifier.withDefaultNamespace(modifierId);
        float[] result = {0.0F};
        stack.forEachModifier(EquipmentSlot.MAINHAND, (type, modifier) ->
        {
            if (type.equals(attribute) && modifier.id().equals(id))
            {
                result[0] = (float) modifier.amount();
            }
        });
        return result[0];
    }

    public static float getToolEnchantmentDamage(ServerLevel level, ItemStack stack, Entity target, DamageSource source)
    {
        return EnchantmentHelper.modifyDamage(level, stack, target, source, 0.0F);
    }

    public static int enchantmentLevel(ItemStack stack, ResourceKey<Enchantment> key)
    {
        return stack.getEnchantments().entrySet().stream().filter(entry -> entry.getKey().is(key))
                .mapToInt(entry -> entry.getIntValue()).findFirst().orElse(0);
    }

    public static float getToolKnockbackLevel(ItemStack stack)
    {
        return enchantmentLevel(stack, Enchantments.KNOCKBACK);
    }

    public static int getToolFireAspectLevel(ItemStack stack)
    {
        return enchantmentLevel(stack, Enchantments.FIRE_ASPECT);
    }

    /**
     * @return the harvest speed for the given tool against stone, including enchantments.
     */
    public static float getDefaultToolMiningSpeedWithEnchantments(ItemStack stack)
    {
        return getDefaultToolMiningSpeed(stack) + getToolEnchantmentHarvestSpeed(stack);
    }

    /**
     * @return the harvest speed for the given tool against wood, including enchantments.
     */
    public static float getDefaultToolWoodcuttingSpeedWithEnchantments(ItemStack stack)
    {
        return getDefaultToolWoodcuttingSpeed(stack) + getToolEnchantmentHarvestSpeed(stack);
    }

    /**
     * @return the harvest speed for the given tool against crops, including enchantments.
     */
    public static float getDefaultToolFarmingSpeedWithEnchantments(ItemStack stack)
    {
        return getDefaultToolFarmingSpeed(stack) + getToolEnchantmentHarvestSpeed(stack);
    }

    /**
     * @return the harvest speed for the given tool against the given block state, including enchantments.
     */
    public static float getToolHarvestSpeedWithEnchantments(ItemStack stack, BlockState blockState)
    {
        return getToolHarvestSpeed(stack, blockState) + getToolEnchantmentHarvestSpeed(stack);
    }

    /**
     * @return the harvest speed for the given tool against stone (for reference a wooden pickaxe is 2.0f and diamond pickaxe is 8.0f).
     */
    public static float getDefaultToolMiningSpeed(ItemStack stack)
    {
        return getToolHarvestSpeed(stack, Blocks.STONE.defaultBlockState());
    }

    /**
     * @return the harvest speed for the given tool against wood.
     */
    public static float getDefaultToolWoodcuttingSpeed(ItemStack stack)
    {
        return getToolHarvestSpeed(stack, Blocks.OAK_LOG.defaultBlockState());
    }

    /**
     * @return the harvest speed for the given tool against crops.
     */
    public static float getDefaultToolFarmingSpeed(ItemStack stack)
    {
        return getToolHarvestSpeed(stack, Blocks.HAY_BLOCK.defaultBlockState());
    }

    /**
     * @return the harvest speed of the given stack against the given block state.
     */
    public static float getToolHarvestSpeed(ItemStack stack, BlockState blockState)
    {
        return isUseableTool(stack) ? stack.getDestroySpeed(blockState) : 0.0F;
    }

    /**
     * @return the default attack/mining/woodcutting/farming speed for the given tool and tool type.
     */
    public static float getDefaultToolSpeed(ItemStack stack, com.willr27.blocklings.util.ToolType toolType)
    {
        switch (toolType)
        {
            case WEAPON:
                return getDefaultToolAttackSpeed(stack);
            case PICKAXE:
                return getDefaultToolMiningSpeed(stack);
            case AXE:
                return getDefaultToolWoodcuttingSpeed(stack);
            case HOE:
                return getDefaultToolFarmingSpeed(stack);
            default:
                return 0.0f;
        }
    }

    /**
     * @return the attack/mining/woodcutting/farming speed for the given tool and tool type.
     */
    public static float getToolHarvestSpeed(ItemStack stack, ToolContext context)
    {
        switch (context.toolType)
        {
            case WEAPON:
                return getToolAttackSpeed(stack, context.entity);
            case PICKAXE:
            case AXE:
            case HOE:
                return getToolHarvestSpeed(stack, context.blockState);
            default:
                return 0.0f;
        }
    }

    /**
     * @return the harvest speed for the given tool from only its enchantments.
     */
    public static float getToolEnchantmentHarvestSpeed(ItemStack stack)
    {
        int level = enchantmentLevel(stack, Enchantments.EFFICIENCY);

        if (level > 0)
        {
            return level * level + 1.0f;
        }

        return 0.0f;
    }

    /**
     * @return true if the given tool can harvest the given block.
     */
    public static boolean canToolHarvest(ItemStack stack, BlockState blockState)
    {
        if (BlockUtil.isCrop(blockState.getBlock()) && ToolUtil.isHoe(stack))
        {
            return true;
        }

        if (BlockUtil.isOre(blockState.getBlock()) && !ToolUtil.isPickaxe(stack))
        {
            return false;
        }
        else if (BlockUtil.isLog(blockState.getBlock()) && !ToolUtil.isAxe(stack))
        {
            return false;
        }

        return stack.isCorrectToolForDrops(blockState);
    }

    /**
     * Damages the given tool by the given amount.
     *
     * @param stack the tool to damage.
     * @param blockling the blockling equipping the tool.
     * @param damage the amount of damage to apply.
     * @return true if the stack was destroyed.
     */
    public static boolean damageTool(ItemStack stack, BlocklingEntity blockling, int damage)
    {
        if (!(blockling.level() instanceof ServerLevel level) || !stack.isDamageableItem())
        {
            return false;
        }
        ItemStack copy = stack.copy();
        if (blockling.getNaturalBlocklingType() == BlocklingType.DIAMOND || blockling.getBlocklingType() == BlocklingType.DIAMOND)
        {
            var unbreaking = level.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT)
                    .getOrThrow(Enchantments.UNBREAKING);
            copy.enchant(unbreaking, enchantmentLevel(copy, Enchantments.UNBREAKING) + 1);
        }
        copy.hurtAndBreak(damage, level, null, item -> {});
        if (copy.isEmpty())
        {
            return true;
        }
        stack.setDamageValue(copy.getDamageValue());
        return false;
    }
}
