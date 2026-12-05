package com.willr27.blocklings.entity;

import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.levelgen.Heightmap;

public final class EntityGeneration
{
    public static void init()
    {
        SpawnPlacements.register(BlocklingsEntityTypes.BLOCKLING, SpawnPlacementTypes.ON_GROUND,
                Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlocklingEntity::checkBlocklingSpawnRules);
        BiomeModifications.addSpawn(context -> true, BlocklingsEntityTypes.BLOCKLING.getCategory(),
                BlocklingsEntityTypes.BLOCKLING, 1, 1, 1);
    }
}
