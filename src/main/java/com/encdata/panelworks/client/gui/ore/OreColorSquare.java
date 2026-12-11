package com.encdata.panelworks.client.gui.ore;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public final class OreColorSquare extends AbstractWidget {
    private final OreColorState state;

    public OreColorSquare(int x, int y, int width, int height, OreColorState state) {
        super(x, y, width, height, Component.translatable("oreui.color.saturation"));
        this.state = state;
    }

    @Override
    public void onClick(double mouseX, double mouseY) { update(mouseX, mouseY); }

    @Override
    protected void onDrag(double mouseX, double mouseY, double deltaX, double deltaY) { update(mouseX, mouseY); }

    private void update(double mouseX, double mouseY) {
        float saturation = (float) Math.clamp((mouseX - getX()) / Math.max(1, width - 1), 0, 1);
        float value = 1 - (float) Math.clamp((mouseY - getY()) / Math.max(1, height - 1), 0, 1);
        state.setSaturationValue(saturation, value);
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(getX(), getY(), getX() + width, getY() + height,
                OreColorMath.fromHsv(state.hue(), 1, 1));
        for (int x = 0; x < width; x++) {
            int alpha = 255 - x * 255 / Math.max(1, width - 1);
            graphics.fill(getX() + x, getY(), getX() + x + 1, getY() + height, alpha << 24 | 0x00FFFFFF);
        }
        for (int y = 0; y < height; y++) {
            int alpha = y * 255 / Math.max(1, height - 1);
            graphics.fill(getX(), getY() + y, getX() + width, getY() + y + 1, alpha << 24);
        }
        int markerX = getX() + Math.round(state.saturation() * Math.max(0, width - 1));
        int markerY = getY() + Math.round((1 - state.value()) * Math.max(0, height - 1));
        graphics.fill(markerX - 2, markerY - 2, markerX + 3, markerY + 3, 0xFFFFFFFF);
        OreUiRenderer.outline(graphics, markerX - 1, markerY - 1, 3, 3, OreUiRenderer.BACKGROUND);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) { defaultButtonNarrationText(output); }
}
