package com.encdata.panelworks.client.gui.ore;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public final class OreHueSlider extends AbstractWidget {
    private final OreColorState state;

    public OreHueSlider(int x, int y, int width, int height, OreColorState state) {
        super(x, y, width, height, Component.translatable("oreui.color.hue"));
        this.state = state;
    }

    @Override
    public void onClick(double mouseX, double mouseY) { update(mouseY); }

    @Override
    protected void onDrag(double mouseX, double mouseY, double deltaX, double deltaY) { update(mouseY); }

    private void update(double mouseY) {
        state.setHue((float) Math.clamp((mouseY - getY()) / Math.max(1, height - 1), 0, 1) * 360);
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        for (int py = 0; py < height; py++) {
            int color = OreColorMath.fromHsv(py * 360F / Math.max(1, height), 1, 1);
            graphics.fill(getX(), getY() + py, getX() + width, getY() + py + 1, color);
        }
        int marker = getY() + Math.round(state.hue() / 360F * Math.max(0, height - 1));
        OreUiRenderer.outline(graphics, getX() - 1, marker - 2, width + 2, 5, 0xFFFFFFFF);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) { defaultButtonNarrationText(output); }
}
