package com.willr27.blocklings.client.gui.control.controls.config;

import com.willr27.blocklings.Blocklings;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;
import com.mojang.blaze3d.vertex.PoseStack;
import com.willr27.blocklings.client.gui.control.controls.BlockControl;
import com.willr27.blocklings.client.gui.control.event.events.input.MouseReleasedEvent;
import com.willr27.blocklings.client.gui.util.GuiUtil;
import com.willr27.blocklings.client.gui.util.ScissorStack;
import com.willr27.blocklings.util.event.IEvent;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import org.jspecify.annotations.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * A control used to select the side of a block.
 */
public class BlockSideSelectionControl extends BlockControl
{
    /**
     * The selected directions in priority order.
     */
    private List<Direction> selectedDirections = new ArrayList<>();

    /**
     */
    public BlockSideSelectionControl()
    {
        super();
    }

    @Override
    protected void onRender(GuiGraphicsExtractor poseStack, ScissorStack scissorStack, double mouseX, double mouseY, float partialTicks)
    {
        super.onRender(poseStack, scissorStack, mouseX, mouseY, partialTicks);

        Direction hovered = getDirectionMouseIsOver();
        poseStack.pose().pushMatrix();
        poseStack.pose().scale(GuiUtil.get().getGuiScale());
        Quaternionf view = new Quaternionf(rotationQuat.x, -rotationQuat.y, rotationQuat.z, -rotationQuat.w);
        for (Direction direction : Direction.values())
        {
            Vector3f normal = faceNormal(direction);
            view.transform(normal);
            if (normal.z <= 0.0F)
            {
                continue;
            }
            int left = Math.round(x + normal.x * scale / 2);
            int top = Math.round(y + normal.y * scale / 2);
            if (direction == hovered)
            {
                poseStack.fill(left - 5, top - 5, left + 6, top + 6, 0x55ffffff);
            }
            int priority = selectedDirections.indexOf(direction);
            if (priority >= 0)
            {
                poseStack.centeredText(Minecraft.getInstance().font, Integer.toString(priority + 1), left, top - 4, 0xffffffff);
            }
        }
        poseStack.pose().popMatrix();
    }

    private static Vector3f faceNormal(Direction side)
    {
        return switch (side)
        {
            case NORTH -> new Vector3f(0, 0, 1);
            case SOUTH -> new Vector3f(0, 0, -1);
            case UP -> new Vector3f(0, -1, 0);
            case DOWN -> new Vector3f(0, 1, 0);
            case WEST -> new Vector3f(-1, 0, 0);
            case EAST -> new Vector3f(1, 0, 0);
        };
    }

    /**
     * Calculates the dot product of a segment and a plane.
     *
     * @param segmentPoint the start/end point of the segment.
     * @param planePoint a point on the plane.
     * @param planeNormal the normal of the plane.
     * @return the dot product.
     */
    private float calcSegmentPlaneDotProduct(Vector4f segmentPoint, Vector4f planePoint, Vector4f planeNormal)
    {
        Vector3f segmentMinusPlanePoint = new Vector3f(segmentPoint.x() - planePoint.x(), segmentPoint.y() - planePoint.y(), segmentPoint.z() - planePoint.z());
        Vector3f planeNormal3f = new Vector3f(planeNormal.x(), planeNormal.y(), planeNormal.z());

        return segmentMinusPlanePoint.dot(planeNormal3f);
    }

    @Override
    public void onRenderTooltip(GuiGraphicsExtractor poseStack, double mouseX, double mouseY, float partialTicks)
    {
        Direction mouseOverDirection = getDirectionMouseIsOver();

        if (mouseOverDirection != null)
        {
            switch (mouseOverDirection)
            {
                case NORTH:
                    renderTooltip(poseStack, mouseX, mouseY, Blocklings.translate("direction.front"));
                    break;
                case SOUTH:
                    renderTooltip(poseStack, mouseX, mouseY, Blocklings.translate("direction.back"));
                    break;
                case WEST:
                    renderTooltip(poseStack, mouseX, mouseY, Blocklings.translate("direction.left"));
                    break;
                case EAST:
                    renderTooltip(poseStack, mouseX, mouseY, Blocklings.translate("direction.right"));
                    break;
                case UP:
                    renderTooltip(poseStack, mouseX, mouseY, Blocklings.translate("direction.top"));
                    break;
                case DOWN:
                    renderTooltip(poseStack, mouseX, mouseY, Blocklings.translate("direction.bottom"));
                    break;
            }
        }
    }

    @Override
    protected void onMouseReleased(MouseReleasedEvent e)
    {
        if (isPressed() && ((dragAmount < 5.0 && e.button == GLFW.GLFW_MOUSE_BUTTON_1) || dragAmount == 0.0))
        {
            Direction mouseOverDirection = getDirectionMouseIsOver();

            if (mouseOverDirection != null)
            {
                List<Direction> oldSelectedDirections = new ArrayList<>(selectedDirections);

                if (selectedDirections.contains(mouseOverDirection))
                {
                    selectedDirections.remove(mouseOverDirection);
                }
                else
                {
                    selectedDirections.add(mouseOverDirection);
                }

                eventBus.post(this, new DirectionListChangedEvent(oldSelectedDirections, new ArrayList<>(selectedDirections)));
            }
        }
    }

    @Nullable
    public Direction getDirectionMouseIsOver()
    {
        float screenMouseX = (float) (GuiUtil.get().getPixelMouseX() / getGuiScale());
        float screenMouseY = (float) (GuiUtil.get().getPixelMouseY() / getGuiScale());

        float scale = this.scale;
        if (scale <= 0.0F) return null;
        float width = scale / 2.0f;
        float widthSquared = width * width;
        double cubeDiagFromCenterToCorner = Math.sqrt(widthSquared + widthSquared + widthSquared);
        int z = (int) (getRenderZ() + cubeDiagFromCenterToCorner);

        PoseStack pointPoseStack = new PoseStack();
        pointPoseStack.translate(x, y, z);
        pointPoseStack.mulPose(new Quaternionf(rotationQuat.x, -rotationQuat.y, rotationQuat.z, -rotationQuat.w));
        PoseStack normalPoseStack = new PoseStack();
        normalPoseStack.mulPose(new Quaternionf(rotationQuat.x, -rotationQuat.y, rotationQuat.z, -rotationQuat.w));

        Vector4f frontPlanePoint = new Vector4f(0, 0, scale/2.0f, 1);
        Vector4f frontPlaneNormal = new Vector4f(0, 0, 1, 1);
        Vector4f backPlanePoint = new Vector4f(0, 0, -scale/2.0f, 1);
        Vector4f backPlaneNormal = new Vector4f(0, 0, -1, 1);
        Vector4f topPlanePoint = new Vector4f(0, -scale/2.0f, 0, 1);
        Vector4f topPlaneNormal = new Vector4f(0, -1, 0, 1);
        Vector4f bottomPlanePoint = new Vector4f(0, scale/2.0f, 0, 1);
        Vector4f bottomPlaneNormal = new Vector4f(0, 1, 0, 1);
        Vector4f leftPlanePoint = new Vector4f(-scale/2.0f, 0, 0, 1);
        Vector4f leftPlaneNormal = new Vector4f(-1, 0, 0, 1);
        Vector4f rightPlanePoint = new Vector4f(scale/2.0f, 0, 0, 1);
        Vector4f rightPlaneNormal = new Vector4f(1, 0, 0, 1);
        pointPoseStack.last().pose().transform(frontPlanePoint);
        normalPoseStack.last().pose().transform(frontPlaneNormal);
        pointPoseStack.last().pose().transform(backPlanePoint);
        normalPoseStack.last().pose().transform(backPlaneNormal);
        pointPoseStack.last().pose().transform(topPlanePoint);
        normalPoseStack.last().pose().transform(topPlaneNormal);
        pointPoseStack.last().pose().transform(bottomPlanePoint);
        normalPoseStack.last().pose().transform(bottomPlaneNormal);
        pointPoseStack.last().pose().transform(leftPlanePoint);
        normalPoseStack.last().pose().transform(leftPlaneNormal);
        pointPoseStack.last().pose().transform(rightPlanePoint);
        normalPoseStack.last().pose().transform(rightPlaneNormal);

        float step = scale / 100.0f;
        float max = (float) cubeDiagFromCenterToCorner + z;

        for (float f = max + step; f > -max - step; f-=step)
        {
            Vector4f segmentStart = new Vector4f(screenMouseX, screenMouseY, f, 1);
            Vector4f segmentEnd = new Vector4f(screenMouseX, screenMouseY, f-step, 1);

            float startFrontPlaneDot = calcSegmentPlaneDotProduct(segmentStart, frontPlanePoint, frontPlaneNormal);
            float endFrontPlaneDot = calcSegmentPlaneDotProduct(segmentEnd, frontPlanePoint, frontPlaneNormal);
            float startBackPlaneDot = calcSegmentPlaneDotProduct(segmentStart, backPlanePoint, backPlaneNormal);
            float endBackPlaneDot = calcSegmentPlaneDotProduct(segmentEnd, backPlanePoint, backPlaneNormal);
            float startTopPlaneDot = calcSegmentPlaneDotProduct(segmentStart, topPlanePoint, topPlaneNormal);
            float endTopPlaneDot = calcSegmentPlaneDotProduct(segmentEnd, topPlanePoint, topPlaneNormal);
            float startBottomPlaneDot = calcSegmentPlaneDotProduct(segmentStart, bottomPlanePoint, bottomPlaneNormal);
            float endBottomPlaneDot = calcSegmentPlaneDotProduct(segmentEnd, bottomPlanePoint, bottomPlaneNormal);
            float startLeftPlaneDot = calcSegmentPlaneDotProduct(segmentStart, leftPlanePoint, leftPlaneNormal);
            float endLeftPlaneDot = calcSegmentPlaneDotProduct(segmentEnd, leftPlanePoint, leftPlaneNormal);
            float startRightPlaneDot = calcSegmentPlaneDotProduct(segmentStart, rightPlanePoint, rightPlaneNormal);
            float endRightPlaneDot = calcSegmentPlaneDotProduct(segmentEnd, rightPlanePoint, rightPlaneNormal);

            if (endFrontPlaneDot < 0 && endBackPlaneDot < 0 && endTopPlaneDot < 0 && endBottomPlaneDot < 0 && endLeftPlaneDot < 0 && endRightPlaneDot < 0)
            {
                if (startFrontPlaneDot * endFrontPlaneDot < 0)
                {
                    return Direction.NORTH;
                }
                else if (startBackPlaneDot * endBackPlaneDot < 0)
                {
                    return Direction.SOUTH;
                }
                else if (startTopPlaneDot * endTopPlaneDot < 0)
                {
                    return Direction.UP;
                }
                else if (startBottomPlaneDot * endBottomPlaneDot < 0)
                {
                    return Direction.DOWN;
                }
                else if (startLeftPlaneDot * endLeftPlaneDot < 0)
                {
                    return Direction.WEST;
                }
                else if (startRightPlaneDot * endRightPlaneDot < 0)
                {
                    return Direction.EAST;
                }

                break;
            }
        }

        return null;
    }

    /**
     * @return the list of directions that are currently selected.
     */
    public List<Direction> getSelectedDirections()
    {
        return selectedDirections;
    }

    /**
     * Sets the list of directions that are currently selected.
     *
     * @param selectedDirections the list of directions that are currently selected.
     */
    public void setSelectedDirections(List<Direction> selectedDirections)
    {
        this.selectedDirections = selectedDirections;
    }

    /**
     * An event that is fired when the list of directions is changed.
     */
    public static class DirectionListChangedEvent implements IEvent
    {
        /**
         * The list of directions that were previously selected.
         */
        public final List<Direction> oldDirections;

        /**
         * The list of directions that are now selected.
         */
        public final List<Direction> newDirections;

        /**
         * @param oldDirections The list of directions that were previously selected.
         * @param newDirections The list of directions that are now selected.
         */
        public DirectionListChangedEvent(List<Direction> oldDirections, List<Direction> newDirections)
        {
            this.oldDirections = oldDirections;
            this.newDirections = newDirections;
        }
    }
}
