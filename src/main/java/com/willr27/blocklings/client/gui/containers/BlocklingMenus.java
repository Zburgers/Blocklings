package com.willr27.blocklings.client.gui.containers;

import com.willr27.blocklings.Blocklings;
import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuProvider;
import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

public final class BlocklingMenus
{
    public static final ExtendedMenuType<EquipmentContainer, Integer> EQUIPMENT = new ExtendedMenuType<>(
            (id, inventory, entityId) -> new EquipmentContainer(id, inventory.player, blockling(inventory.player, entityId)),
            ByteBufCodecs.VAR_INT);

    private static BlocklingEntity blockling(Player player, int entityId)
    {
        if (player.level().getEntity(entityId) instanceof BlocklingEntity blockling)
        {
            return blockling;
        }
        throw new IllegalStateException("Blockling equipment menu opened for unknown entity id " + entityId);
    }

    public static void register()
    {
        Registry.register(BuiltInRegistries.MENU, Blocklings.id("equipment"), EQUIPMENT);
    }

    public static void open(ServerPlayer player, BlocklingEntity blockling)
    {
        player.openMenu(new ExtendedMenuProvider<Integer>()
        {
            @Override
            public Integer getScreenOpeningData(ServerPlayer viewingPlayer)
            {
                return blockling.getId();
            }

            @Override
            public Component getDisplayName()
            {
                return Blocklings.translate("tab.equipment");
            }

            @Override
            public AbstractContainerMenu createMenu(int id, Inventory inventory, Player viewingPlayer)
            {
                return new EquipmentContainer(id, viewingPlayer, blockling);
            }
        });
    }
}
