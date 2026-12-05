package com.willr27.blocklings.mixin;

import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.entity.blockling.BlocklingType;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin
{
    @Inject(method = "getEnchantmentLevel", at = @At("RETURN"), cancellable = true)
    private static void blocklings$lapisLooting(Holder<Enchantment> enchantment, LivingEntity entity,
            CallbackInfoReturnable<Integer> callback)
    {
        if (enchantment.is(Enchantments.LOOTING) && entity instanceof BlocklingEntity blockling
                && (blockling.getNaturalBlocklingType() == BlocklingType.LAPIS || blockling.getBlocklingType() == BlocklingType.LAPIS))
        {
            callback.setReturnValue(callback.getReturnValueI() + 1);
        }
    }
}
