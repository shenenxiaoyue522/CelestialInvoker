package com.xiaoyue.celestial_invoker.content.client.helper;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

public class ItemBarHelper {

    public static float getPercent(float current, float max) {
        return current / max;
    }

    public static void drawProgressBar(GuiGraphics guiGraphics, int x, int y, float progress, int barColor, int backgroundColor, BarDirection direction) {
        progress = Mth.clamp(progress, 0f, 1f);
        int barWidth = direction == BarDirection.LEFT_TO_RIGHT ? 13 : 1;
        int barHeight = direction == BarDirection.LEFT_TO_RIGHT ? 1 : 13;
        guiGraphics.fill(x, y, x + barWidth, y + barHeight, backgroundColor);
        if (direction == BarDirection.LEFT_TO_RIGHT) {
            int progressWidth = (int) (barWidth * progress);
            drawBarSegment(guiGraphics, x, y, progressWidth, barHeight, barColor);
        } else if (direction == BarDirection.BOTTOM_TO_TOP) {
            int progressHeight = (int) (barHeight * progress);
            int startY = y + barHeight - progressHeight;
            drawBarSegment(guiGraphics, x, startY, barWidth, progressHeight, barColor);
        }
    }

    private static void drawBarSegment(GuiGraphics guiGraphics, int x, int y, int width, int height, int color) {
        if (width <= 0 || height <= 0) return;
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        PoseStack pose = guiGraphics.pose();
        pose.pushPose();
        pose.translate(0, 0, 200);
        guiGraphics.fill(x, y, x + width, y + height, color);
        pose.popPose();
        RenderSystem.disableBlend();
    }

    public static void drawDurabilityLikeBar(GuiGraphics guiGraphics, int x, int y, float progress) {
        int color = calculateDurabilityColor(progress);
        drawProgressBar(guiGraphics, x, y, progress, color, 0xff000000, BarDirection.LEFT_TO_RIGHT);
    }

    public static int calculateDurabilityColor(float progress) {
        if (progress > 0.5f) {
            float ratio = (progress - 0.5f) * 2.0f;
            int r = (int)(255 * (1 - ratio));
            int g = 255;
            return 0xFF000000 | (r << 16) | (g << 8);
        } else {
            float ratio = progress * 2.0f;
            int r = 255;
            int g = (int)(255 * ratio);
            return 0xFF000000 | (r << 16) | (g << 8);
        }
    }

    public enum BarDirection {
        LEFT_TO_RIGHT,
        BOTTOM_TO_TOP
    }
}
