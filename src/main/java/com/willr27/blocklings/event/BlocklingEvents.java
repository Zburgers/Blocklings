package com.willr27.blocklings.event;

import com.willr27.blocklings.entity.blockling.BlocklingType;
import com.willr27.blocklings.util.BlockUtil;
import com.willr27.blocklings.util.EntityUtil;
import com.willr27.blocklings.util.ToolUtil;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLevelEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

public final class BlocklingEvents
{
    public static void register()
    {
        BlocklingType.init();
        ServerLevelEvents.LOAD.register((server, level) ->
        {
            EntityUtil.latestWorld = level;
            BlockUtil.latestWorld = level;
            ToolUtil.init();
        });
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resources, success) ->
        {
            if (success)
            {
                ToolUtil.init();
            }
        });
    }
}
