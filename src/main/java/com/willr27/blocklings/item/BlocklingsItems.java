package com.willr27.blocklings.item;

import com.willr27.blocklings.Blocklings;
import com.willr27.blocklings.entity.BlocklingsEntityTypes;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SpawnEggItem;

import java.util.function.Function;

public final class BlocklingsItems
{
    public static final Item BLOCKLING_SPAWN_EGG = register("blockling_spawn_egg", SpawnEggItem::new,
            new Item.Properties().spawnEgg(BlocklingsEntityTypes.BLOCKLING));
    public static final Item BLOCKLING = register("blockling", BlocklingItem::new, new Item.Properties().stacksTo(1));
    public static final Item BLOCKLING_WHISTLE = register("blockling_whistle", BlocklingWhistleItem::new, new Item.Properties().stacksTo(1));

    private static Item register(String path, Function<Item.Properties, Item> factory, Item.Properties properties)
    {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, Blocklings.id(path));
        return Registry.register(BuiltInRegistries.ITEM, key, factory.apply(properties.setId(key)));
    }

    public static void register()
    {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.SPAWN_EGGS)
                .register(output -> output.accept(BLOCKLING_SPAWN_EGG));
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(output -> output.accept(BLOCKLING_WHISTLE));
    }
}
