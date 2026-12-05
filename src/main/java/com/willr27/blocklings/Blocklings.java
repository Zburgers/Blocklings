package com.willr27.blocklings;

import com.willr27.blocklings.block.BlocklingsBlocks;
import com.willr27.blocklings.command.BlocklingsCommands;
import com.willr27.blocklings.config.BlocklingsConfig;
import com.willr27.blocklings.entity.BlocklingsEntityTypes;
import com.willr27.blocklings.entity.EntityGeneration;
import com.willr27.blocklings.entity.blockling.BlocklingType;
import com.willr27.blocklings.item.BlocklingsItems;
import com.willr27.blocklings.network.NetworkHandler;
import com.willr27.blocklings.sound.BlocklingsSounds;
import com.willr27.blocklings.util.Version;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class Blocklings implements ModInitializer
{
    public static final String MODID = "blocklings";
    public static final Version VERSION = new Version(FabricLoader.getInstance().getModContainer(MODID)
            .orElseThrow().getMetadata().getVersion().getFriendlyString().split("\\+", 2)[0]);
    public static final Logger LOGGER = LogManager.getLogger(MODID);

    public static Identifier id(String path)
    {
        return Identifier.fromNamespaceAndPath(MODID, path);
    }

    public static MutableComponent translate(String key, Object... arguments)
    {
        return Component.translatable(MODID + "." + key, arguments);
    }

    @Override
    public void onInitialize()
    {
        BlocklingsConfig.init();
        BlocklingsBlocks.register();
        BlocklingsEntityTypes.register();
        BlocklingsItems.register();
        BlocklingsSounds.register();
        com.willr27.blocklings.client.gui.containers.BlocklingMenus.register();
        NetworkHandler.init();
        BlocklingsCommands.init();
        BlocklingType.init();
        EntityGeneration.init();
    }
}
