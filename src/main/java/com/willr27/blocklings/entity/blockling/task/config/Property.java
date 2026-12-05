package com.willr27.blocklings.entity.blockling.task.config;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import com.willr27.blocklings.client.gui.control.BaseControl;
import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.entity.blockling.goal.BlocklingGoal;
import com.willr27.blocklings.entity.blockling.task.Task;
import com.willr27.blocklings.network.BlocklingMessage;
import com.willr27.blocklings.util.IReadWriteNBT;
import com.willr27.blocklings.util.Version;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import org.jspecify.annotations.Nullable;
import java.util.UUID;

/**
 * Used to provide a UI control and handle configuring part of a task.
 */
public abstract class Property implements IReadWriteNBT
{
    /**
     * The id of the property (used for syncing between serialising\deserialising).
     */
    public final UUID id;

    /**
     * The associated task's goal.
     */
    public final BlocklingGoal goal;

    /**
     * The name of the property.
     */
    public final Component name;

    /**
     * The description of the property.
     */
    public final Component desc;

    /**
     * Whether the property is enabled.
     */
    private boolean isEnabled = true;

    /**
     * @param id the id of the property (used for syncing between serialising\deserialising).
     * @param goal the associated task's goal.
     * @param name the name of the property.
     * @param desc the description of the property.
     */
    public Property(String id, BlocklingGoal goal, Component name, Component desc)
    {
        this.id = UUID.fromString(id);
        this.goal = goal;
        this.name = name;
        this.desc = desc;
    }

    @Override
    public CompoundTag writeToNBT(CompoundTag propertyTag)
    {
        propertyTag.store("id", net.minecraft.core.UUIDUtil.CODEC, id);
        propertyTag.putBoolean("is_enabled", isEnabled);

        return propertyTag;
    }

    @Override
    public void readFromNBT(CompoundTag propertyTag, Version tagVersion)
    {
        setEnabled(propertyTag.getBooleanOr("is_enabled", false), false);
    }

    /**
     * Encodes the message.
     *
     * @param buf the buffer to encode to.
     */
    public void encode(FriendlyByteBuf buf)
    {
        buf.writeBoolean(isEnabled);
    }

    /**
     * Decodes the message.
     *
     * @param buf the buffer to decode from.
     */
    public void decode(FriendlyByteBuf buf)
    {
        setEnabled(buf.readBoolean(), false);
    }

    /**
     * @return whether the property is enabled.
     */
    public boolean isEnabled()
    {
        return isEnabled;
    }

    /**
     * Sets whether the property is enabled and syncs to the client/server.
     *
     * @param enabled whether the property is enabled.
     */
    public void setEnabled(boolean enabled)
    {
        isEnabled = enabled;
    }

    /**
     * Sets whether the property is enabled.
     *
     * @param enabled whether the property is enabled.
     * @param sync whether to sync to the client/server.
     */
    public void setEnabled(boolean enabled, boolean sync)
    {
        isEnabled = enabled;

        if (sync)
        {
            new TaskPropertyMessage(this).sync();
        }
    }

    /**
     * @return a new instance of the control used to configure the property.
     */
    @Environment(EnvType.CLIENT)
    public abstract BaseControl createControl();

    /**
     * Used to sync properties between the client and server.
     */
    public static class TaskPropertyMessage extends BlocklingMessage<TaskPropertyMessage>
    {
        /**
         * The remaining buffer used to pass to the property to decode.
         */
        @Nullable
        private byte[] propertyData;

        /**
         * The property (could be null on the receiving end if the client and server are no synced).
         */
        @Nullable
        protected Property property;

        /**
         * The associated task id.
         */
        @Nullable
        private UUID taskId;

        /**
         * The index of the property.
         */
        private int propertyIndex;

        /**
         * Empty constructor used ONLY for decoding.
         */
        public TaskPropertyMessage()
        {
            super(null);
        }

        /**
         * @param property the property.
         */
        public TaskPropertyMessage(Property property)
        {
            super(property.goal.blockling);
            this.property = property;
        }

        @Override
        public void encode(FriendlyByteBuf buf)
        {
            super.encode(buf);

            if (propertyData != null)
            {
                buf.writeUUID(taskId);
                buf.writeInt(propertyIndex);
                buf.writeBytes(propertyData);
            }
            else
            {
                buf.writeUUID(property.goal.getTask().id);
                buf.writeInt(property.goal.getTask().getGoal().properties.indexOf(property));
                property.encode(buf);
            }
        }

        @Override
        public void decode(FriendlyByteBuf buf)
        {
            super.decode(buf);

            taskId = buf.readUUID();
            propertyIndex = buf.readInt();

            propertyData = new byte[buf.readableBytes()];
            buf.readBytes(propertyData);
        }

        @Override
        protected void handle(Player player, BlocklingEntity blockling)
        {
            Task task = blockling.getTasks().getTask(taskId);

            if (task != null && task.isConfigured())
            {
                var properties = task.getGoal().properties;
                if (propertyIndex < 0 || propertyIndex >= properties.size())
                {
                    return;
                }
                var input = new FriendlyByteBuf(Unpooled.wrappedBuffer(propertyData));
                try
                {
                    properties.get(propertyIndex).decode(input);
                }
                finally
                {
                    input.release();
                }
            }
        }
    }
}
