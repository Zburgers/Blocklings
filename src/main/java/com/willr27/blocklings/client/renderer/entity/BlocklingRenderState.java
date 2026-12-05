package com.willr27.blocklings.client.renderer.entity;

import com.willr27.blocklings.entity.blockling.BlocklingHand;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.resources.Identifier;

public final class BlocklingRenderState extends LivingEntityRenderState
{
    public final ItemStackRenderState mainHand = new ItemStackRenderState();
    public final ItemStackRenderState offHand = new ItemStackRenderState();
    public BlocklingHand hand;
    public BlocklingHand attackingHand;
    public boolean mainWeapon;
    public boolean offWeapon;
    public boolean hasTarget;
    public boolean mainAttack;
    public boolean offAttack;
    public boolean gathering;
    public float attackProgress;
    public Identifier texture;
}
