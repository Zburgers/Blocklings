package com.willr27.blocklings.network;

import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

import org.jspecify.annotations.Nullable;
import java.util.List;

public abstract class BlocklingMessage<T extends BlocklingMessage<T>> extends Message
{
    /**
     * The blockling.
     */
    @Nullable
    protected BlocklingEntity blockling;

    /**
     * The blockling's entity id.
     */
    protected int blocklingId;

    /**
     * Determines whether messages received on the server should be synced back to all other clients.
     */
    private boolean syncBackToClients = true;

    /**
     * @param blockling the blockling.
     */
    protected BlocklingMessage(@Nullable BlocklingEntity blockling)
    {
        this.blockling = blockling;

        if (blockling != null)
        {
            blocklingId = blockling.getId();

        }
    }

    /**
     * @param blockling the blockling.
     * @param syncBackToClients determines whether messages received on the server should be synced back to all other clients.
     */
    protected BlocklingMessage(@Nullable BlocklingEntity blockling, boolean syncBackToClients)
    {
        this(blockling);
        this.syncBackToClients = syncBackToClients;
    }

    /**
     * Encodes the message.
     *
     * @param buf the buffer to encode to.
     */
    public void encode(FriendlyByteBuf buf)
    {
        buf.writeInt(blocklingId);
    }

    /**
     * Decodes the message.
     *
     * @param buf the buffer to decode from.
     */
    public void decode(FriendlyByteBuf buf)
    {
        blocklingId = buf.readInt();
        syncBackToClients = NetworkHandler.shouldRelay(this);
    }

    /**
     * Handles the message when received on the client/server.
     *
     * @param ctx the network context.
     */
    @Override
    public final void handle(Player player)
    {
        if (!(player.level().getEntity(blocklingId) instanceof BlocklingEntity found) || found.isRemoved())
        {
            return;
        }
        if (player instanceof ServerPlayer && (!found.isOwnedBy(player) || found.distanceToSqr(player) > 64.0))
        {
            return;
        }

        blockling = found;
        handle(player, found);
        if (player instanceof ServerPlayer && syncBackToClients)
        {
            sendToAllClients(List.of(player));
        }
    }

    /**
     * Handles the message when received on the client/server/
     *
     * @param player the player.
     * @param blockling the blockling.
     */
    protected abstract void handle(Player player, BlocklingEntity blockling);

    /**
     * Sends the message either to the server or all player's clients.
     */
    public void sync()
    {
        NetworkHandler.sync(blockling.level(), this);
    }

    /**
     * Sends the message to the server.
     */
    public void sendToServer()
    {
        NetworkHandler.sendToServer(this);
    }

    /**
     * Sends the message to the player's client.
     *
     * @param player the player to send the message to.
     */
    public void sendToClient(Player player)
    {
        NetworkHandler.sendToClient(player, this);
    }

    /**
     * Sends the given message to every player's client except the given players.
     *
     * @param playersToIgnore the players to not send the message to.
     */
    public void sendToAllClients(List<Player> playersToIgnore)
    {
        NetworkHandler.sendToAllClients(blockling.level(), this, playersToIgnore);
    }
}
