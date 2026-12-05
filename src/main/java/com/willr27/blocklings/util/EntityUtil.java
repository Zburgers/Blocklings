package com.willr27.blocklings.util;

import net.minecraft.world.entity.EntitySpawnReason;
import com.willr27.blocklings.Blocklings;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.navigation.FlyingPathNavigation;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.fish.WaterAnimal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import com.google.common.base.Suppliers;
import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * Contains utility methods pertinent to entities.
 */
public class EntityUtil
{
    /**
     * The most recent world to load (used to then lazy load the list of valid attack targets).
     */
    @Nullable
    public static Level latestWorld;

    /**
     * A map of entities that should be deemed attackable by a blockling in game.
     */
    public static final Supplier<Map<Identifier, Entity>> VALID_ATTACK_TARGETS = Suppliers.memoize(EntityUtil::createValidAttackTargetsMap);

    /**
     * @return the map of valid attack targets.
     */
    public static Map<Identifier, Entity> createValidAttackTargetsMap()
    {
        Blocklings.LOGGER.info("Creating valid attack targets map.");

        if (latestWorld == null)
        {
            Blocklings.LOGGER.error("Tried to initialise valid attack targets list before a world was loaded!");

            return new TreeMap<>();
        }

        Map<Identifier, Entity> validAttackTargets = new TreeMap<>();

        for (Identifier entry : BuiltInRegistries.ENTITY_TYPE.keySet())
        {
            Entity entity = BuiltInRegistries.ENTITY_TYPE.getValue(entry).create(latestWorld, EntitySpawnReason.LOAD);

            if (entity != null)
            {
                if (isValidAttackTarget(entity))
                {
                    validAttackTargets.put(entry, entity);
                }
            }
            else
            {
                Blocklings.LOGGER.warn("Failed to create entity: " + entry);
            }
        }

        return validAttackTargets;
    }

    /**
     * @param type the entity type to create an instance of.
     * @param world the world to create the entity in.
     * @return an instance of the given entity type.
     */
    public static Entity create(Identifier type, Level world)
    {
        return Objects.requireNonNull(BuiltInRegistries.ENTITY_TYPE.getValue(type).create(world, EntitySpawnReason.LOAD));
    }

    /**
     * @param entity the entity to check.
     * @return true if the entity is deemed attackable by a blockling in game.
     */
    public static boolean isValidAttackTarget(Entity entity)
    {
        if (!(entity instanceof Mob))
        {
           return false;
        }
        else if (entity instanceof Mob mob && mob.getNavigation() instanceof FlyingPathNavigation)
        {
            return false;
        }
        else if (entity instanceof WaterAnimal)
        {
            return false;
        }

        return true;
    }

    /**
     * @return true if the given entity can see the given block pos.
     */
    public static boolean canSee(LivingEntity entity, BlockPos blockPos)
    {
        Vec3 entityPos = new Vec3(entity.getX(), entity.getEyeY(), entity.getZ());

        // Check each corner of the block for a more robust result.
        for (double x = 0.05; x < 1.0; x += 0.9)
        {
            for (double y = 0.05; y < 1.0; y += 0.9)
            {
                for (double z = 0.05; z < 1.0; z += 0.9)
                {
                    Vec3 targetPos = new Vec3(blockPos.getX() + x, blockPos.getY() + y, blockPos.getZ() + z);
                    BlockHitResult result = entity.level().clip(new ClipContext(entityPos, targetPos, ClipContext.Block.OUTLINE, ClipContext.Fluid.ANY, entity));

                    if (result.getType() != BlockHitResult.Type.MISS)
                    {
                        if (result.getBlockPos().equals(blockPos))
                        {
                            return true;
                        }
                    }
                }
            }
        }

        return false;
    }

    /**
     * @return true if the given entity is within range of the center of the given block pos.
     */
    public static boolean isInRange(LivingEntity entity, BlockPos blockPos, float rangeSq)
    {
        return (float) BlockUtil.distanceSq(entity.blockPosition(), blockPos) < rangeSq;
    }
}
