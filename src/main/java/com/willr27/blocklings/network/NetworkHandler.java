package com.willr27.blocklings.network;

import com.willr27.blocklings.Blocklings;
import com.willr27.blocklings.client.gui.BlocklingGuiHandler;
import com.willr27.blocklings.entity.blockling.action.Action;
import com.willr27.blocklings.entity.blockling.attribute.Attribute;
import com.willr27.blocklings.entity.blockling.attribute.attributes.EnumAttribute;
import com.willr27.blocklings.entity.blockling.attribute.attributes.numbers.FloatAttribute;
import com.willr27.blocklings.entity.blockling.attribute.attributes.numbers.IntAttribute;
import com.willr27.blocklings.entity.blockling.attribute.attributes.numbers.ModifiableFloatAttribute;
import com.willr27.blocklings.entity.blockling.attribute.attributes.numbers.ModifiableIntAttribute;
import com.willr27.blocklings.entity.blockling.goal.config.iteminfo.OrderedItemInfoSet;
import com.willr27.blocklings.entity.blockling.goal.config.patrol.OrderedPatrolPointList;
import com.willr27.blocklings.entity.blockling.goal.goals.container.BlocklingContainerGoal;
import com.willr27.blocklings.entity.blockling.task.config.Property;
import com.willr27.blocklings.network.messages.*;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class NetworkHandler
{
    private static final Map<Class<?>, CustomPacketPayload.Type<?>> TYPES = new HashMap<>();
    private static final List<CustomPacketPayload.Type<Message>> CLIENTBOUND = new ArrayList<>();
    private static Consumer<Message> clientTransport;

    public static void init()
    {
        register("attribute_is_enabled", Attribute.IsEnabledMessage.class, Attribute.IsEnabledMessage::new, false);
        register("enum_attribute", EnumAttribute.Message.class, EnumAttribute.Message::new, false);
        register("float_attribute_value", FloatAttribute.ValueMessage.class, FloatAttribute.ValueMessage::new, false);
        register("modifiable_float_attribute_base_value", ModifiableFloatAttribute.BaseValueMessage.class, ModifiableFloatAttribute.BaseValueMessage::new, false);
        register("int_attribute_value", IntAttribute.ValueMessage.class, IntAttribute.ValueMessage::new, false);
        register("modifiable_int_attribute_base_value", ModifiableIntAttribute.BaseValueMessage.class, ModifiableIntAttribute.BaseValueMessage::new, false);
        register("action_count", Action.CountMessage.class, Action.CountMessage::new, false);
        register("blockling_attack_target", BlocklingAttackTargetMessage.class, BlocklingAttackTargetMessage::new, false);
        register("blockling_gui_handler_open", BlocklingGuiHandler.OpenMessage.class, BlocklingGuiHandler.OpenMessage::new, true);
        register("blockling_name", BlocklingNameMessage.class, BlocklingNameMessage::new, true);
        register("blockling_scale", BlocklingScaleMessage.class, BlocklingScaleMessage::new, false);
        register("blockling_type", BlocklingTypeMessage.class, BlocklingTypeMessage::new, false);
        register("equipment_inventory", EquipmentInventoryMessage.class, EquipmentInventoryMessage::new, false);
        register("goal_state", GoalStateMessage.class, GoalStateMessage::new, true);
        register("skill_state", SkillStateMessage.class, SkillStateMessage::new, false);
        register("skill_try_buy", SkillTryBuyMessage.class, SkillTryBuyMessage::new, true);
        register("task_create", TaskCreateMessage.class, TaskCreateMessage::new, true);
        register("task_priority", TaskPriorityMessage.class, TaskPriorityMessage::new, true);
        register("task_remove", TaskRemoveMessage.class, TaskRemoveMessage::new, true);
        register("task_custom_name", TaskCustomNameMessage.class, TaskCustomNameMessage::new, true);
        register("property_task_property", Property.TaskPropertyMessage.class, Property.TaskPropertyMessage::new, true);
        register("task_swap_priority", TaskSwapPriorityMessage.class, TaskSwapPriorityMessage::new, true);
        register("task_type", TaskTypeMessage.class, TaskTypeMessage::new, true);
        register("task_type_is_unlocked", TaskTypeIsUnlockedMessage.class, TaskTypeIsUnlockedMessage::new, false);
        register("ordered_item_info_set_add_item_info_info", OrderedItemInfoSet.AddItemInfoInfoMessage.class, OrderedItemInfoSet.AddItemInfoInfoMessage::new, true);
        register("ordered_item_info_set_remove_item_info_info", OrderedItemInfoSet.RemoveItemInfoInfoMessage.class, OrderedItemInfoSet.RemoveItemInfoInfoMessage::new, true);
        register("ordered_item_info_set_move_item_info_info", OrderedItemInfoSet.MoveItemInfoInfoMessage.class, OrderedItemInfoSet.MoveItemInfoInfoMessage::new, true);
        register("ordered_item_info_set_set_item_info_info", OrderedItemInfoSet.SetItemInfoInfoMessage.class, OrderedItemInfoSet.SetItemInfoInfoMessage::new, true);
        register("ordered_patrol_point_list_add_patrol_point", OrderedPatrolPointList.AddPatrolPointMessage.class, OrderedPatrolPointList.AddPatrolPointMessage::new, true);
        register("ordered_patrol_point_list_remove_patrol_point", OrderedPatrolPointList.RemovePatrolPointMessage.class, OrderedPatrolPointList.RemovePatrolPointMessage::new, true);
        register("ordered_patrol_point_list_move_patrol_point", OrderedPatrolPointList.MovePatrolPointMessage.class, OrderedPatrolPointList.MovePatrolPointMessage::new, true);
        register("ordered_patrol_point_list_update_patrol_point", OrderedPatrolPointList.UpdatePatrolPointMessage.class, OrderedPatrolPointList.UpdatePatrolPointMessage::new, true);
        register("whitelist_all", WhitelistAllMessage.class, WhitelistAllMessage::new, true);
        register("whitelist_is_unlocked", WhitelistIsUnlockedMessage.class, WhitelistIsUnlockedMessage::new, false);
        register("whitelist_single", WhitelistSingleMessage.class, WhitelistSingleMessage::new, true);
        register("blockling_container_goal_container_goal_container_add_remove", BlocklingContainerGoal.ContainerGoalContainerAddRemoveMessage.class, BlocklingContainerGoal.ContainerGoalContainerAddRemoveMessage::new, true);
        register("blockling_container_goal_container_goal_container", BlocklingContainerGoal.ContainerGoalContainerMessage.class, BlocklingContainerGoal.ContainerGoalContainerMessage::new, true);
        register("blockling_container_goal_container_goal_container_move", BlocklingContainerGoal.ContainerGoalContainerMoveMessage.class, BlocklingContainerGoal.ContainerGoalContainerMoveMessage::new, true);
        register("spawn_data", SpawnDataMessage.class, SpawnDataMessage::new, false);
    }

    private static <T extends BlocklingMessage<?>> void register(String name, Class<T> messageClass,
            Supplier<T> factory, boolean serverbound)
    {
        CustomPacketPayload.Type<T> type = new CustomPacketPayload.Type<>(Blocklings.id(name));
        TYPES.put(messageClass, type);
        StreamCodec<RegistryFriendlyByteBuf, T> codec = StreamCodec.of((buffer, message) -> message.encode(buffer), buffer ->
        {
            T message = factory.get();
            message.decode(buffer);
            return message;
        });
        PayloadTypeRegistry.clientboundPlay().register(type, codec);
        addClientbound(type);
        if (serverbound)
        {
            PayloadTypeRegistry.serverboundPlay().register(type, codec);
            ServerPlayNetworking.registerGlobalReceiver(type, (message, context) -> message.handle(context.player()));
        }
    }

    @SuppressWarnings("unchecked")
    private static void addClientbound(CustomPacketPayload.Type<?> type)
    {
        CLIENTBOUND.add((CustomPacketPayload.Type<Message>) type);
    }

    public static List<CustomPacketPayload.Type<Message>> clientboundTypes()
    {
        return List.copyOf(CLIENTBOUND);
    }

    public static void setClientTransport(Consumer<Message> transport)
    {
        clientTransport = transport;
    }

    static CustomPacketPayload.Type<?> typeOf(Class<?> messageClass)
    {
        return TYPES.get(messageClass);
    }

    static boolean shouldRelay(Message message)
    {
        return !(message instanceof BlocklingGuiHandler.OpenMessage || message instanceof TaskCreateMessage || message instanceof SkillTryBuyMessage);
    }

    public static void sendToServer(Message message)
    {
        if (clientTransport != null)
        {
            clientTransport.accept(message);
        }
    }

    public static void sendToClient(Player player, Message message)
    {
        if (player instanceof ServerPlayer serverPlayer && ServerPlayNetworking.canSend(serverPlayer, message.type()))
        {
            ServerPlayNetworking.send(serverPlayer, message);
        }
    }

    public static void sendToAllClients(Level world, Message message, List<Player> playersToIgnore)
    {
        if (message instanceof BlocklingMessage<?> blocklingMessage && blocklingMessage.blockling != null && !world.isClientSide())
        {
            for (ServerPlayer player : PlayerLookup.tracking(blocklingMessage.blockling))
            {
                if (!playersToIgnore.contains(player))
                {
                    sendToClient(player, message);
                }
            }
        }
    }

    public static void sync(Level world, Message message)
    {
        if (world.isClientSide())
        {
            sendToServer(message);
        }
        else
        {
            sendToAllClients(world, message, List.of());
        }
    }
}
