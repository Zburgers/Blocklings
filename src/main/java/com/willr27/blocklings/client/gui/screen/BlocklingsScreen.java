package com.willr27.blocklings.client.gui.screen;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import com.willr27.blocklings.client.gui.control.controls.ScreenControl;
import com.willr27.blocklings.client.gui.control.event.events.input.*;
import com.willr27.blocklings.client.gui.util.GuiUtil;
import com.willr27.blocklings.entity.blockling.BlocklingEntity;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;


/**
 * A base screen to provide an adapter for {@link Screen}.
 */
public class BlocklingsScreen extends Screen
{
    /**
     * The blockling associated with the screen.
     */
    public final BlocklingEntity blockling;

    /**
     * The root control that contains all the sub controls on the screen.
     */
    public final ScreenControl screenControl = new ScreenControl();

    /**
     * @param blockling the blockling associated with the screen.
     */
    protected BlocklingsScreen(BlocklingEntity blockling)
    {
        super(Component.literal(""));
        this.blockling = blockling;
    }

    @Override
    protected void init()
    {
        super.init();

        screenControl.setWidth(width);
        screenControl.setHeight(height);
        screenControl.markMeasureDirty(true);
        screenControl.markArrangeDirty(true);
    }

    @Override
    public void onClose()
    {
        super.onClose();

        screenControl.forwardClose(screenControl.shouldReallyClose());
    }

    @Override
    public void tick()
    {
        screenControl.forwardTick();

        super.tick();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor poseStack, int mouseX, int mouseY, float partialTicks)
    {
        screenControl.render(poseStack, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
    {
        double mouseX = GuiUtil.get().getPixelMouseX();
        double mouseY = GuiUtil.get().getPixelMouseY();

        MouseClickedEvent e = new MouseClickedEvent(mouseX, mouseY, event.button());

        screenControl.forwardMouseClicked(e);

        if (e.isHandled() || super.mouseClicked(event, doubleClick))
        {
            return true;
        }
        else
        {
            screenControl.setPressed(true);
            screenControl.setFocused(true);

            return false;
        }
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event)
    {
        double mouseX = GuiUtil.get().getPixelMouseX();
        double mouseY = GuiUtil.get().getPixelMouseY();

        MouseReleasedEvent e = new MouseReleasedEvent(mouseX, mouseY, event.button());

        screenControl.forwardMouseReleased(e);

        return e.isHandled() || super.mouseReleased(event);
    }

    @Override
    public boolean mouseScrolled(double screenMouseX, double screenMouseY, double scrollX, double amount)
    {
        double mouseX = GuiUtil.get().getPixelMouseX();
        double mouseY = GuiUtil.get().getPixelMouseY();

        MouseScrolledEvent e = new MouseScrolledEvent(mouseX, mouseY, amount);

        screenControl.forwardMouseScrolled(e);

        return e.isHandled() || super.mouseScrolled(screenMouseX, screenMouseY, scrollX, amount);
    }

    @Override
    public boolean keyPressed(KeyEvent event)
    {
        KeyPressedEvent e = new KeyPressedEvent(event.key(), event.scancode(), event.modifiers());

        screenControl.forwardGlobalKeyPressed(e);

        if (e.isHandled() || super.keyPressed(event))
        {
            return true;
        };

        if (GuiUtil.get().isCloseKey(event.key()))
        {
            onClose();

            return true;
        }

        return false;
    }

    @Override
    public boolean keyReleased(KeyEvent event)
    {
        KeyReleasedEvent e = new KeyReleasedEvent(event.key(), event.scancode(), event.modifiers());

        screenControl.forwardGlobalKeyReleased(e);

        return e.isHandled() || super.keyReleased(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event)
    {
        CharTypedEvent e = new CharTypedEvent(event.codepoint(), 0);

        screenControl.forwardGlobalCharTyped(e);

        return e.isHandled() || super.charTyped(event);
    }
}
