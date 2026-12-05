package com.willr27.blocklings.util;

import net.minecraft.network.FriendlyByteBuf;

public final class PacketBufferUtils
{
    public static String readString(FriendlyByteBuf buffer)
    {
        return buffer.readUtf();
    }

    public static void writeString(FriendlyByteBuf buffer, String string)
    {
        buffer.writeUtf(string);
    }
}
