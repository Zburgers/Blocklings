package com.willr27.blocklings.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.willr27.blocklings.Blocklings;
import com.willr27.blocklings.entity.blockling.goal.goals.gather.BlocklingWoodcutGoal;
import com.willr27.blocklings.util.WorldUtil;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class BlocklingsConfig
{
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static Common COMMON = new Common();
    public static Client CLIENT = new Client();

    public static void init()
    {
        Path directory = FabricLoader.getInstance().getConfigDir();
        COMMON = load(directory.resolve("blocklings-common.json"), new Common(), Common.class);
        CLIENT = load(directory.resolve("blocklings-client.json"), new Client(), Client.class);
        COMMON.defaultMinLeavesToLogRatio = Math.clamp(COMMON.defaultMinLeavesToLogRatio,
                BlocklingWoodcutGoal.MIN_MIN_LEAVES_TO_LOGS_RATIO, BlocklingWoodcutGoal.MAX_MIN_LEAVES_TO_LOGS_RATIO);
        COMMON.additionalOres = validIds(COMMON.additionalOres);
        COMMON.excludedOres = validIds(COMMON.excludedOres);
        COMMON.customTrees = validIds(COMMON.customTrees);
        COMMON.additionalCrops = validIds(COMMON.additionalCrops);
        COMMON.excludedCrops = validIds(COMMON.excludedCrops);
    }

    private static List<String> validIds(List<String> values)
    {
        return values == null ? List.of() : values.stream().filter(value -> value != null && !value.isBlank()).toList();
    }

    private static <T> T load(Path path, T defaults, Class<T> type)
    {
        try
        {
            if (Files.notExists(path))
            {
                Files.createDirectories(path.getParent());
                Files.writeString(path, GSON.toJson(defaults) + "\n");
                return defaults;
            }

            T value = GSON.fromJson(Files.readString(path), type);
            return value == null ? defaults : value;
        }
        catch (IOException | JsonParseException exception)
        {
            Blocklings.LOGGER.warn("Could not read Blocklings config at {}. Using defaults.", path, exception);
            return defaults;
        }
    }

    public static final class Common
    {
        public List<String> additionalOres = List.of();
        public List<String> excludedOres = List.of();
        public double defaultMinLeavesToLogRatio = WorldUtil.DEFAULT_MIN_LEAVES_TO_LOGS_RATIO;
        /** Entries have the form [namespace:log; namespace:leaves; namespace:sapling]. */
        public List<String> customTrees = List.of();
        public List<String> additionalCrops = List.of();
        public List<String> excludedCrops = List.of();
    }

    public static final class Client
    {
        public boolean disableDirtyBlocklings = false;
    }
}
