package com.willr27.blocklings.mixin;

import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.entity.blockling.skill.skills.CombatSkills;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Consumer;

@Mixin(LivingEntity.class)
public abstract class LivingEntityLootMixin
{
    @WrapOperation(method = "dropFromLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;ZLnet/minecraft/resources/ResourceKey;)V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;dropFromLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;ZLnet/minecraft/resources/ResourceKey;Ljava/util/function/Consumer;)V"))
    private void blocklings$collectHuntLoot(LivingEntity victim, ServerLevel level, DamageSource source, boolean playerKilled,
            ResourceKey<LootTable> lootTable, Consumer<ItemStack> drops, Operation<Void> original)
    {
        if (!(source.getEntity() instanceof BlocklingEntity hunter) || !hunter.wasLastAttackHunt
                || !hunter.getSkills().getSkill(CombatSkills.HUNTER).isBought())
        {
            original.call(victim, level, source, playerKilled, lootTable, drops);
            return;
        }

        original.call(victim, level, source, playerKilled, lootTable, (Consumer<ItemStack>) stack ->
        {
            var remaining = hunter.getEquipment().addItem(stack);
            // The 1.18 hook applies the Hunter bonus to the remaining drops.
            if (victim instanceof Animal && (hunter.getSkills().getSkill(CombatSkills.ANIMAL_HUNTER).isBought()
                    || hunter.getSkills().getSkill(CombatSkills.MONSTER_HUNTER).isBought()))
            {
                remaining.setCount(remaining.getCount() * 2);
            }
            remaining = hunter.getEquipment().addItem(remaining);
            if (!remaining.isEmpty())
            {
                hunter.dropItemStack(remaining);
            }
        });
    }
}
