package com.willr27.blocklings.client.gui.control.controls.stats;

import com.willr27.blocklings.Blocklings;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.willr27.blocklings.client.gui.control.Control;
import com.willr27.blocklings.client.gui.control.controls.TextBlockControl;
import com.willr27.blocklings.client.gui.control.controls.TexturedControl;
import com.willr27.blocklings.client.gui.screen.screens.StatsScreen;
import com.willr27.blocklings.client.gui.texture.Textures;
import com.willr27.blocklings.client.gui.util.Colour;
import com.willr27.blocklings.client.gui.util.ScissorStack;
import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import com.willr27.blocklings.entity.blockling.attribute.Attribute;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Displays a blockling's health bar.
 */
public class HealthBarControl extends Control
{
    /**
     * The blockling.
     */
    private final BlocklingEntity blockling;

    /**
     * @param blockling the blockling.
     */
    public HealthBarControl(BlocklingEntity blockling)
    {
        super();
        this.blockling = blockling;

        setFitWidthToContent(true);
        setFitHeightToContent(true);

        TexturedControl backgroundHealthBarControl = new TexturedControl(Textures.Stats.HEALTH_BAR)
        {
            @Override
            public void onRender(GuiGraphicsExtractor poseStack, ScissorStack scissorStack, double mouseX, double mouseY, float partialTicks)
            {
                setTextureTint(0.5f, 0.5f, 0.5f, 1.0f);
                super.onRender(poseStack, scissorStack, mouseX, mouseY, partialTicks);
                setTextureTint(1.0f, 1.0f, 1.0f, 1.0f);
            }
        };
        backgroundHealthBarControl.setParent(this);
        backgroundHealthBarControl.setVerticalAlignment(0.5);
        backgroundHealthBarControl.setInteractive(false);

        TexturedControl colouredHealthBarControl = new TexturedControl(Textures.Stats.HEALTH_BAR)
        {
            @Override
            public void onTick()
            {
                setWidth(getBackgroundTexture().width * ((float) blockling.getStats().getHealth() / blockling.getStats().getMaxHealth()));
            }

            @Override
            public void onRender(GuiGraphicsExtractor poseStack, ScissorStack scissorStack, double mouseX, double mouseY, float partialTicks)
            {
                setTextureTint((float) (1.3f - (Math.ceil(blockling.getHealth()) / blockling.getMaxHealth())), 0.3f + (float) (Math.ceil(blockling.getHealth()) / blockling.getMaxHealth()), 0.1f, 1.0f);
                super.onRender(poseStack, scissorStack, mouseX, mouseY, partialTicks);
                setTextureTint(1.0f, 1.0f, 1.0f, 1.0f);
            }
        };
        colouredHealthBarControl.setParent(this);
        colouredHealthBarControl.setVerticalAlignment(0.5);
        colouredHealthBarControl.onTick();
        colouredHealthBarControl.setInteractive(false);
        colouredHealthBarControl.setFitWidthToContent(false);

        TextBlockControl levelTextControl = new TextBlockControl()
        {
            @Override
            public void onTick()
            {
                int r = (int) (215 - blockling.getStats().getHealthPercentage() * 150);
                int g = (int) (50 + blockling.getStats().getHealthPercentage() * 180);
                int b = 50;
                setTextColour(new Colour(r, g, b).argb());

                String healthText = blockling.getStats().getHealth() + "/" + blockling.getStats().getMaxHealth();
                setText(healthText);
            }
        };
        levelTextControl.setParent(this);
        levelTextControl.setFitWidthToContent(true);
        levelTextControl.setFitHeightToContent(true);
        levelTextControl.useDescenderlessLineHeight();
        levelTextControl.setHorizontalAlignment(0.5);
        levelTextControl.setVerticalAlignment(0.5);
        levelTextControl.setInteractive(false);
        levelTextControl.onTick();
    }

    @Override
    public void onRenderTooltip(GuiGraphicsExtractor poseStack, double mouseX, double mouseY, float partialTicks)
    {
        List<MutableComponent> tooltip = StatsScreen.createModifiableFloatAttributeTooltip(blockling.getStats().maxHealth, ChatFormatting.DARK_GREEN);
        tooltip.add(0, Component.literal(ChatFormatting.GOLD + Blocklings.translate("attribute.health.name").getString()));

        renderTooltip(poseStack, mouseX, mouseY, tooltip.stream().map(MutableComponent::getVisualOrderText).collect(Collectors.toList()));
    }

}
