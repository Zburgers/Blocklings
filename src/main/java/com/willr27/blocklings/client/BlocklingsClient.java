package com.willr27.blocklings.client;

import com.willr27.blocklings.client.gui.containers.BlocklingMenus;
import com.willr27.blocklings.client.gui.containers.EquipmentContainer;
import com.willr27.blocklings.client.gui.control.controls.config.ContainerControl;
import com.willr27.blocklings.client.gui.control.controls.config.PatrolPointControl;
import com.willr27.blocklings.client.gui.screen.screens.EquipmentScreen;
import com.willr27.blocklings.client.renderer.entity.BlocklingRenderer;
import com.willr27.blocklings.client.renderer.entity.model.BlocklingModel;
import com.willr27.blocklings.entity.BlocklingsEntityTypes;
import com.willr27.blocklings.item.BlocklingWhistleItem;
import com.willr27.blocklings.network.NetworkHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;

public final class BlocklingsClient implements ClientModInitializer
{
    @Override
    public void onInitializeClient()
    {
        ModelLayerRegistry.registerModelLayer(BlocklingModel.LAYER_LOCATION, BlocklingModel::createBodyLayer);
        EntityRendererRegistry.register(BlocklingsEntityTypes.BLOCKLING, BlocklingRenderer::new);
        MenuScreens.<EquipmentContainer, EquipmentScreen>register(BlocklingMenus.EQUIPMENT, (menu, inventory, title) -> new EquipmentScreen(menu.blockling, menu));
        NetworkHandler.clientboundTypes().forEach(type ->
                ClientPlayNetworking.registerGlobalReceiver(type, (message, context) -> message.handle(context.player())));
        NetworkHandler.setClientTransport(message ->
        {
            if (ClientPlayNetworking.canSend(message.type()))
            {
                ClientPlayNetworking.send(message);
            }
        });
        UseBlockCallback.EVENT.register((player, world, hand, hit) ->
        {
            if (world.isClientSide() && (ContainerControl.handleContainerSelect(player, hand == InteractionHand.OFF_HAND, hit.getBlockPos())
                    || PatrolPointControl.handlePatrolPointSelect(player, hand == InteractionHand.OFF_HAND, hit.getBlockPos())))
            {
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });
        AttackBlockCallback.EVENT.register((player, world, hand, pos, direction) ->
        {
            if (world.isClientSide() && (ContainerControl.handleContainerSelect(player, true, null)
                    || PatrolPointControl.handlePatrolPointSelect(player, true, null)))
            {
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });
        UseEntityCallback.EVENT.register((player, world, hand, entity, hit) ->
        {
            if (world.isClientSide() && (ContainerControl.handleContainerSelect(player, true, null)
                    || PatrolPointControl.handlePatrolPointSelect(player, true, null)))
            {
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });
    }
}
