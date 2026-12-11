package com.encdata.panelworks.client.gui.ore;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import com.encdata.panelworks.Panelworks;
import org.lwjgl.opengl.GL11;

public final class OrePixelIcons {
    public enum Animation { LOADING, PROGRESS }
    public enum Icon {
        TICK(OreIcons.CHECKMARK), CROSS(OreIcons.CROSS), OFF(OreIcons.OFF), ON(OreIcons.ON),
        CHEVRON_DOWN(OreIcons.CHEVRON_DOWN), ARROW_DOWN(OreIcons.ARROW_DOWN),
        ARROW_RIGHT(OreIcons.ARROW_RIGHT), ARROW_UP(OreIcons.ARROW_UP), ARROW_LEFT(OreIcons.ARROW_LEFT),
        CHEVRON_UP(OreIcons.CHEVRON_UP), CHEVRON_LEFT(OreIcons.CHEVRON_LEFT),
        CHEVRON_RIGHT(OreIcons.CHEVRON_RIGHT), CIRCLE(OreIcons.CIRCLE);

        private final OreIcons image;
        Icon(OreIcons image) { this.image = image; }
        public OreIcons image() { return image; }
    }

    public static final int FRAME_SIZE = 15;
    private static final int FRAMES = 16;

    private OrePixelIcons() {}

    public static void draw(GuiGraphics graphics, Icon icon, int x, int y, int size, int color) {
        if (size < 7 && (icon == Icon.ARROW_UP || icon == Icon.ARROW_DOWN)) {
            if (size < 3) return;
            int left = x + (size - 3) / 2;
            int top = y + (size - 2) / 2;
            boolean up = icon == Icon.ARROW_UP;
            graphics.fill(left + 1, top + (up ? 0 : 1), left + 2, top + (up ? 1 : 2), color);
            graphics.fill(left, top + (up ? 1 : 0), left + 3, top + (up ? 2 : 1), color);
            return;
        }
        icon.image.draw(graphics, x, y, size, color);
    }

    public static int loadingFrame(long elapsedMillis) { return Math.floorMod(Math.floorDiv(elapsedMillis, 100), FRAMES); }

    public static int progressFrame(double progress) {
        if (!Double.isFinite(progress) || progress <= 0) return -1;
        return (int) Math.ceil(Math.min(1, progress) * FRAMES) - 1;
    }

    public static void loader(GuiGraphics graphics, int frame, int x, int y, int size, int color) {
        drawFrame(graphics, Animation.LOADING, frame, x, y, size, color);
    }

    public static void progressRing(GuiGraphics graphics, int frame, int x, int y, int size, int color) {
        if (frame >= 0) drawFrame(graphics, Animation.PROGRESS, frame, x, y, size, color);
    }

    public static void drawAnimation(GuiGraphics graphics, Animation animation,
                                     int x, int y, int size, int frame) {
        drawFrame(graphics, animation, frame, x, y, size, 0xFFFFFFFF);
    }

    public static int frame(long ticks, float partialTick, int framesPerSecond) {
        long currentFrame = (long) Math.floor((ticks + partialTick) * framesPerSecond / 20.0);
        return (int) Math.floorMod(currentFrame, FRAMES);
    }

    private static void drawFrame(GuiGraphics graphics, Animation animation,
                                  int frame, int x, int y, int size, int color) {
        if (size <= 0) return;
        int index = Math.floorMod(frame, FRAMES);
        ResourceLocation texture = ResourceLocation.fromNamespaceAndPath(Panelworks.MOD_ID,
                "textures/gui/" + animation.name().toLowerCase(java.util.Locale.ROOT) + ".png");
        int inset = size < 7 ? 4 : 0;
        int sourceSize = size < 7 ? 7 : FRAME_SIZE;
        int drawSize = size < 7 || size < FRAME_SIZE
                ? size : FRAME_SIZE * Math.max(1, size / FRAME_SIZE);
        int offset = size < 7 ? 0 : Math.floorDiv(size - drawSize, 2);
        Minecraft.getInstance().getTextureManager().getTexture(texture).setFilter(false, false);
        float[] previous = RenderSystem.getShaderColor().clone();
        boolean blendEnabled = GL11.glIsEnabled(GL11.GL_BLEND);
        graphics.setColor((color >>> 16 & 255) / 255F, (color >>> 8 & 255) / 255F,
                (color & 255) / 255F, (color >>> 24 & 255) / 255F);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        try {
            graphics.blit(texture, x + offset, y + offset, drawSize, drawSize,
                    inset, index * FRAME_SIZE + inset, sourceSize, sourceSize,
                    FRAME_SIZE, FRAME_SIZE * FRAMES);
        } finally {
            graphics.setColor(previous[0], previous[1], previous[2], previous[3]);
            if (!blendEnabled) RenderSystem.disableBlend();
        }
    }
}
