package com.willr27.blocklings.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;

public abstract class Message implements CustomPacketPayload
{
    public abstract void encode(FriendlyByteBuf buffer);

    public abstract void handle(Player player);

    @Override
    public final Type<? extends CustomPacketPayload> type()
    {
        return NetworkHandler.typeOf(getClass());
    }
}
