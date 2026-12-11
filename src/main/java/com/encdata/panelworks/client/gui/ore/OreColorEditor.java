package com.encdata.panelworks.client.gui.ore;

import java.util.function.IntConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public final class OreColorEditor extends AbstractWidget {
    private final OreColorState color;
    private boolean dragging;

    public OreColorEditor(int x, int y, int width, int height, int initial, IntConsumer onChange) {
        super(x, y, width, height, Component.translatable("oreui.color.editor"));
        color = new OreColorState(initial, onChange);
    }

    public int color() { return color.color(); }
    public void setColor(int color) { this.color.setColor(color); }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!active || !visible || button != 0 || !isMouseOver(mouseX, mouseY)) return false;
        dragging = true;
        update(mouseX, mouseY);
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (!active || !visible || !dragging || button != 0) return false;
        update(mouseX, mouseY);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (!dragging || button != 0) return false;
        dragging = false;
        return true;
    }

    private void update(double mouseX, double mouseY) {
        int barX = getX() + width - 12;
        if (mouseX >= barX) {
            color.setHue((float) Math.clamp((mouseY - getY()) / Math.max(1, height), 0, 1) * 360);
            return;
        }
        float saturation = (float) Math.clamp((mouseX - getX()) / Math.max(1, width - 16), 0, 1);
        float value = 1 - (float) Math.clamp((mouseY - getY()) / Math.max(1, height), 0, 1);
        color.setSaturationValue(saturation, value);
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int squareWidth = width - 16;
        graphics.fill(getX(), getY(), getX() + squareWidth, getY() + height,
                OreColorMath.fromHsv(color.hue(), 1, 1));
        for (int x = 0; x < squareWidth; x++) {
            int alpha = 255 - x * 255 / Math.max(1, squareWidth - 1);
            graphics.fill(getX() + x, getY(), getX() + x + 1, getY() + height, alpha << 24 | 0x00FFFFFF);
        }
        for (int y = 0; y < height; y++) {
            int alpha = y * 255 / Math.max(1, height - 1);
            graphics.fill(getX(), getY() + y, getX() + squareWidth, getY() + y + 1, alpha << 24);
        }
        int barX = getX() + width - 12;
        for (int y = 0; y < height; y++) {
            graphics.fill(barX, getY() + y, getX() + width, getY() + y + 1,
                    OreColorMath.fromHsv(y * 360F / Math.max(1, height), 1, 1));
        }
        int markerX = getX() + Math.round(color.saturation() * Math.max(0, squareWidth - 1));
        int markerY = getY() + Math.round((1 - color.value()) * Math.max(0, height - 1));
        graphics.fill(markerX - 2, markerY - 2, markerX + 3, markerY + 3, 0xFFFFFFFF);
        OreUiRenderer.outline(graphics, markerX - 1, markerY - 1, 3, 3, OreUiRenderer.BACKGROUND);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) { defaultButtonNarrationText(output); }
}
