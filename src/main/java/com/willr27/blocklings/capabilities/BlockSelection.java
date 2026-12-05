package com.willr27.blocklings.capabilities;

import com.willr27.blocklings.Blocklings;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.world.entity.player.Player;

/** The short-lived state of selecting a task position in the world. */
public final class BlockSelection
{
    private static final AttachmentType<Boolean> SELECTING = AttachmentRegistry.create(Blocklings.id("selecting_block"));

    public static void start(Player player)
    {
        player.setAttached(SELECTING, true);
    }

    public static boolean finish(Player player)
    {
        return Boolean.TRUE.equals(player.removeAttached(SELECTING));
    }
}
