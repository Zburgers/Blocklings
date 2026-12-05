package com.willr27.blocklings.client.renderer.entity;

import com.willr27.blocklings.client.renderer.entity.layer.BlocklingHeldItemLayer;
import com.willr27.blocklings.client.renderer.entity.model.BlocklingModel;
import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.entity.blockling.BlocklingHand;
import com.willr27.blocklings.util.ToolUtil;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;

public final class BlocklingRenderer extends MobRenderer<BlocklingEntity, BlocklingRenderState, BlocklingModel>
{
    private final ItemModelResolver items;

    public BlocklingRenderer(EntityRendererProvider.Context context)
    {
        super(context, new BlocklingModel(context.bakeLayer(BlocklingModel.LAYER_LOCATION)), 0.5F);
        items = context.getItemModelResolver();
        addLayer(new BlocklingHeldItemLayer(this));
    }

    @Override
    public BlocklingRenderState createRenderState()
    {
        return new BlocklingRenderState();
    }

    @Override
    public void extractRenderState(BlocklingEntity blockling, BlocklingRenderState state, float partialTicks)
    {
        super.extractRenderState(blockling, state, partialTicks);
        state.scale = blockling.getBlocklingScale();
        state.texture = BlocklingTextures.get(blockling.getNaturalBlocklingType(), blockling.getBlocklingType(), blockling.getBlocklingTypeVariant());
        state.hand = blockling.getStats().hand.getValue();
        state.attackingHand = blockling.getEquipment().findAttackingHand();
        state.hasTarget = blockling.getTarget() != null;
        state.mainAttack = blockling.getActions().attack.isRunning(BlocklingHand.MAIN);
        state.offAttack = blockling.getActions().attack.isRunning(BlocklingHand.OFF);
        state.gathering = blockling.getActions().gather.isRunning();
        state.attackProgress = Mth.lerp(partialTicks, blockling.getActions().attack.percentThroughHandAction(-1),
                blockling.getActions().attack.percentThroughHandAction());
        var main = blockling.getMainHandItem();
        var off = blockling.getOffhandItem();
        state.mainWeapon = ToolUtil.isWeapon(main);
        state.offWeapon = ToolUtil.isWeapon(off);
        items.updateForLiving(state.mainHand, main, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, blockling);
        items.updateForLiving(state.offHand, off, ItemDisplayContext.THIRD_PERSON_LEFT_HAND, blockling);
    }

    @Override
    public Identifier getTextureLocation(BlocklingRenderState state)
    {
        return state.texture;
    }
}
