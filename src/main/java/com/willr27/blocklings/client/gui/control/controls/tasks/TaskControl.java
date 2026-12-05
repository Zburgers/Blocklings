package com.willr27.blocklings.client.gui.control.controls.tasks;

import com.willr27.blocklings.Blocklings;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.willr27.blocklings.client.gui.control.Control;
import com.willr27.blocklings.client.gui.control.controls.TextBlockControl;
import com.willr27.blocklings.client.gui.control.controls.TexturedControl;
import com.willr27.blocklings.client.gui.control.controls.panels.GridPanel;
import com.willr27.blocklings.client.gui.control.event.events.input.MouseClickedEvent;
import com.willr27.blocklings.client.gui.control.event.events.input.MouseReleasedEvent;
import com.willr27.blocklings.client.gui.properties.GridDefinition;
import com.willr27.blocklings.client.gui.screen.screens.TasksScreen;
import com.willr27.blocklings.client.gui.texture.Texture;
import com.willr27.blocklings.client.gui.texture.Textures;
import com.willr27.blocklings.client.gui.util.GuiUtil;
import com.willr27.blocklings.client.gui.util.ScissorStack;
import com.willr27.blocklings.entity.blockling.goal.BlocklingGoal;
import com.willr27.blocklings.entity.blockling.task.Task;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a task.
 */
public class TaskControl extends Control
{
    /**
     * The associated task (null if used to add a task).
     */
    public final Task task;

    /**
     * @param task the associated task.
     */
    public TaskControl(Task task, TasksScreen tasksScreen)
    {
        super();
        this.task = task;

        setWidthPercentage(1.0);
        setFitHeightToContent(true);
        setDraggableY(true);

        GridPanel gridControl = new GridPanel()
        {
            @Override
            protected void onMouseClicked(MouseClickedEvent e)
            {

            }
        };
        gridControl.setParent(this);
        gridControl.setWidthPercentage(1.0);
        gridControl.setFitHeightToContent(true);
        gridControl.addRowDefinition(GridDefinition.RATIO, 1.0);
        gridControl.addColumnDefinition(GridDefinition.AUTO, 1.0);
        gridControl.addColumnDefinition(GridDefinition.RATIO, 1.0);
        gridControl.addColumnDefinition(GridDefinition.AUTO, 1.0);
        gridControl.setHoverable(false);

        Control iconBackgroundControl = new TexturedControl(Textures.Tasks.TASK_ICON_BACKGROUND_RAISED, Textures.Tasks.TASK_ICON_BACKGROUND_PRESSED);
        gridControl.addChild(iconBackgroundControl, 0, 0);

        Control iconControl = new TexturedControl(task.getType().texture)
        {
            /**
             * The icon texture.
             */
            private Texture iconTexture = getBackgroundTexture();

            @Override
            public void onHoverEnter()
            {
                iconTexture = !isDraggingOrAncestor() ? Textures.Tasks.TASK_CONFIG_ICON : iconTexture;
            }

            @Override
            public void onHoverExit()
            {
                iconTexture = task.getType().texture;
            }

            @Override
            public void onDragStart(double mouseX, double mouseY)
            {
                iconTexture = task.getType().texture;
            }

            @Override
            public void onRender(GuiGraphicsExtractor poseStack, ScissorStack scissorStack, double mouseX, double mouseY, float partialTicks)
            {
                renderTextureAsBackground(poseStack, iconTexture);
            }

            @Override
            public void onRenderTooltip(GuiGraphicsExtractor poseStack, double mouseX, double mouseY, float partialTicks)
            {
                renderTooltip(poseStack, mouseX, mouseY, getPixelScaleX(), getPixelScaleY(), Blocklings.translate("task.ui.configure"));
            }

            @Override
            protected void onMouseClicked(MouseClickedEvent e)
            {

            }

            @Override
            protected void onMouseReleased(MouseReleasedEvent e)
            {
                if (!isDraggingOrAncestor())
                {
                    tasksScreen.openConfig(task);
                }
            }
        };
        iconControl.setParent(iconBackgroundControl);

        GridPanel taskNameBackgroundGrid = new GridPanel()
        {
            @Override
            public void onRender(GuiGraphicsExtractor poseStack, ScissorStack scissorStack, double mouseX, double mouseY, float partialTicks)
            {
                renderTextureAsBackground(poseStack, Textures.Tasks.TASK_NAME_BACKGROUND);
            }

            @Override
            protected void onMouseClicked(MouseClickedEvent e)
            {

            }
        };
        gridControl.addChild(taskNameBackgroundGrid, 0, 1);
        taskNameBackgroundGrid.addRowDefinition(GridDefinition.RATIO, 1.0);
        taskNameBackgroundGrid.addColumnDefinition(GridDefinition.FIXED, 4.0);
        taskNameBackgroundGrid.addColumnDefinition(GridDefinition.RATIO, 1.0);
        taskNameBackgroundGrid.addColumnDefinition(GridDefinition.FIXED, 16.0);
        taskNameBackgroundGrid.setWidthPercentage(1.0);
        taskNameBackgroundGrid.setHeight(Textures.Tasks.TASK_NAME_BACKGROUND.height);
        taskNameBackgroundGrid.setHoverable(false);

        Control stateIconControl = new TexturedControl(Textures.Common.NODE_UNPRESSED, Textures.Common.NODE_PRESSED)
        {
            @Override
            public void onRender(GuiGraphicsExtractor poseStack, ScissorStack scissorStack, double mouseX, double mouseY, float partialTicks)
            {
                if (task.isConfigured())
                {
                    BlocklingGoal.State state = task.getGoal().getState();

                    if (state == BlocklingGoal.State.DISABLED)
                    {
                        setTextureTint(1.0f, 0.0f, 0.0f, 1.0f);
                    }
                    else if (state == BlocklingGoal.State.IDLE)
                    {
                        setTextureTint(1.0f, 0.8f, 0.0f, 1.0f);
                    }
                    if (state == BlocklingGoal.State.ACTIVE)
                    {
                        setTextureTint(0.0f, 0.7f, 0.0f, 1.0f);
                    }
                }
                else
                {
                    setTextureTint(0.6f, 0.6f, 0.6f, 1.0f);
                }

                if (task.isConfigured() && task.getGoal().getState() == BlocklingGoal.State.DISABLED)
                {
                    renderTextureAsBackground(poseStack, getPressedBackgroundTexture());
                }
                else
                {
                    renderTextureAsBackground(poseStack, getBackgroundTexture());
                }

                setTextureTint(1.0f, 1.0f, 1.0f, 1.0f);
            }

            @Override
            public void onRenderTooltip(GuiGraphicsExtractor poseStack, double mouseX, double mouseY, float partialTicks)
            {
                if (task.isConfigured())
                {
                    if (task.getGoal().getState() == BlocklingGoal.State.DISABLED)
                    {
                        renderTooltip(poseStack, mouseX, mouseY, Blocklings.translate("task.ui.enable"));
                    }
                    else
                    {
                        renderTooltip(poseStack, mouseX, mouseY, Blocklings.translate("task.ui.disable"));
                    }
                }
            }

            @Override
            protected void onMouseReleased(MouseReleasedEvent e)
            {
                if (isPressed() && !isDraggingOrAncestor())
                {
                    if (task.isConfigured())
                    {
                        if (task.getGoal().getState() == BlocklingGoal.State.DISABLED)
                        {
                            task.getGoal().setState(BlocklingGoal.State.IDLE);
                        }
                        else
                        {
                            task.getGoal().setState(BlocklingGoal.State.DISABLED);
                        }
                    }
                }

                e.setIsHandled(true);
            }
        };
        taskNameBackgroundGrid.addChild(stateIconControl, 0, 2);
        stateIconControl.setHorizontalAlignment(0.0);
        stateIconControl.setVerticalAlignment(0.5);

        TextBlockControl taskNameControl = new TextBlockControl()
        {
            @Override
            public void onTick()
            {
                setText(Component.literal(task.getCustomName()));
            }

            @Override
            protected void onMouseClicked(MouseClickedEvent e)
            {

            }
        };
        taskNameBackgroundGrid.addChild(taskNameControl, 0, 1);
        taskNameControl.setWidthPercentage(1.0);
        taskNameControl.setFitHeightToContent(true);
        taskNameControl.setVerticalAlignment(0.5);
        taskNameControl.setInteractive(false);
        taskNameControl.onTick();

        Control removeControl = new TexturedControl(Textures.Tasks.TASK_REMOVE_ICON)
        {
            @Override
            protected void onRender(GuiGraphicsExtractor poseStack, ScissorStack scissorStack, double mouseX, double mouseY, float partialTicks)
            {
                if (isPressed() && !isDragging() && getPressedBackgroundTexture() != null)
                {
                    renderTextureAsBackground(poseStack, getPressedBackgroundTexture(), 4, 4);
                }
                else
                {
                    renderTextureAsBackground(poseStack, getBackgroundTexture(), 4, 4);
                }
            }

            @Override
            public void onRenderTooltip(GuiGraphicsExtractor poseStack, double mouseX, double mouseY, float partialTicks)
            {
                renderTooltip(poseStack, mouseX, mouseY, Blocklings.translate("task.ui.remove"));
            }

            @Override
            protected void onMouseReleased(MouseReleasedEvent e)
            {
                if (isPressed() && !isDraggingOrAncestor())
                {
                    getParent().removeChild(this);
                    task.blockling.getTasks().removeTask(task);
                }
            }
        };
        gridControl.addChild(removeControl, 0, 2);
        removeControl.setFitWidthToContent(false);
        removeControl.setFitHeightToContent(false);
        removeControl.setWidth(17);
        removeControl.setHeight(20);
    }

    @Override
    public void onRenderTooltip(GuiGraphicsExtractor poseStack, double mouseX, double mouseY, float partialTicks)
    {
        List<FormattedCharSequence> tooltip = new ArrayList<>();
        tooltip.add(Component.literal(ChatFormatting.GOLD + task.getCustomName()).getVisualOrderText());
        tooltip.addAll(GuiUtil.get().split(task.getType().desc, 200).stream().toList());

        renderTooltip(poseStack, mouseX, mouseY, tooltip);
    }
}
