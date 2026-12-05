package com.willr27.blocklings.entity;

import com.willr27.blocklings.Blocklings;
import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class BlocklingsEntityTypes
{
    private static final ResourceKey<EntityType<?>> BLOCKLING_KEY = ResourceKey.create(Registries.ENTITY_TYPE, Blocklings.id("blockling"));
    public static final EntityType<BlocklingEntity> BLOCKLING = Registry.register(BuiltInRegistries.ENTITY_TYPE, BLOCKLING_KEY,
            EntityType.Builder.of(BlocklingEntity::new, MobCategory.CREATURE).sized(1.0f, 1.0f).build(BLOCKLING_KEY));

    public static void register()
    {
        FabricDefaultAttributeRegistry.register(BLOCKLING, BlocklingEntity.createAttributes());
    }
}
