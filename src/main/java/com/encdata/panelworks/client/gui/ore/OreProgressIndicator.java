package com.encdata.panelworks.client.gui.ore;

import java.util.Objects;
import java.util.function.DoubleSupplier;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public final class OreProgressIndicator extends AbstractWidget {
    public enum Kind { BAR, OUTLINED_BAR, SPINNER, PIXEL_SPINNER, PIXEL_RING }

    private final Kind kind;
    private final DoubleSupplier progress;

    public OreProgressIndicator(int x, int y, int width, int height, Component label,
                                Kind kind, DoubleSupplier progress) {
        super(x, y, width, height, label);
        this.kind = Objects.requireNonNull(kind);
        this.progress = Objects.requireNonNull(progress);
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        double current = progress.getAsDouble();
        double value = Double.isFinite(current) ? Math.clamp(current, 0.0, 1.0) : 0;
        if (kind == Kind.BAR || kind == Kind.OUTLINED_BAR) {
            OreUiRenderer.progress(graphics, getX(), getY(), width, height, value,
                    kind == Kind.OUTLINED_BAR);
            return;
        }
        int iconSize = Math.max(1, Math.min(width, height));
        int left = getX() + (width - iconSize) / 2;
        int top = getY() + (height - iconSize) / 2;
        if (kind == Kind.PIXEL_SPINNER) {
            OrePixelIcons.loader(graphics, OrePixelIcons.loadingFrame(Util.getMillis()), left, top, iconSize,
                    0xFFFFFFFF);
            return;
        }
        if (kind == Kind.PIXEL_RING) {
            OrePixelIcons.progressRing(graphics, OrePixelIcons.progressFrame(value), left, top, iconSize,
                    OreUiRenderer.ACCENT);
            return;
        }
        int dots = 8;
        int radius = Math.max(2, Math.min(width, height) / 2 - 2);
        int dotSize = 2;
        int phase = (int) (Util.getMillis() / 75L % dots);
        int centerX = getX() + width / 2;
        int centerY = getY() + height / 2;
        for (int i = 0; i < dots; i++) {
            double angle = Math.PI * 2 * i / dots;
            int px = centerX + (int) Math.round(Math.cos(angle) * radius) - dotSize / 2;
            int py = centerY + (int) Math.round(Math.sin(angle) * radius) - dotSize / 2;
            int distance = Math.floorMod(i - phase, dots);
            int alpha = Math.max(45, 255 - distance * (190 / dots));
            graphics.fill(px, py, px + dotSize, py + dotSize, alpha << 24 | 0x00FFFFFF);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
