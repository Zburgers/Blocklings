package com.willr27.blocklings.mixin;

import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.network.SpawnDataMessage;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(ServerEntity.class)
public abstract class ServerEntityMixin
{
    @Shadow @Final private Entity entity;

    @Inject(method = "addPairing", at = @At("RETURN"))
    private void blocklings$sendState(ServerPlayer player, CallbackInfo callback)
    {
        if (entity instanceof BlocklingEntity blockling)
        {
            SpawnDataMessage payload = new SpawnDataMessage(blockling);
            if (ServerPlayNetworking.canSend(player, payload.type()))
            {
                ServerPlayNetworking.send(player, payload);
            }
        }
    }
}
