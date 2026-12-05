package com.willr27.blocklings.block;

import com.willr27.blocklings.Blocklings;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class BlocklingsBlocks
{
    private static final ResourceKey<Block> LIGHT_KEY = ResourceKey.create(Registries.BLOCK, Blocklings.id("light"));
    public static final Block LIGHT = Registry.register(BuiltInRegistries.BLOCK, LIGHT_KEY,
            new LightBlock(BlockBehaviour.Properties.of().setId(LIGHT_KEY).replaceable()
                    .noLootTable().noOcclusion().noCollision().lightLevel(state -> 15)));

    public static void register()
    {
        // Loads the static registry entries during initialization.
    }
}
