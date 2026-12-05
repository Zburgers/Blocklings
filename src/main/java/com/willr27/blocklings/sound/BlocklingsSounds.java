package com.willr27.blocklings.sound;

import com.willr27.blocklings.Blocklings;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class BlocklingsSounds
{
    private static final Identifier WHISTLE_ID = Blocklings.id("blockling_whistle");
    public static final SoundEvent BLOCKLING_WHISTLE = Registry.register(BuiltInRegistries.SOUND_EVENT,
            WHISTLE_ID, SoundEvent.createVariableRangeEvent(WHISTLE_ID));

    public static void register()
    {
        // Loads the static registry entry during initialization.
    }
}
