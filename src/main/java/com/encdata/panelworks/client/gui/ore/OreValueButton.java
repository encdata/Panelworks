package com.encdata.panelworks.client.gui.ore;

import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public final class OreValueButton extends Button {
    private final Component label;
    private Component value;
    private Integer swatchColor;
    private boolean pointerDown;
    private Font textFont;

    public OreValueButton(int x, int y, int width, int height, Component label, Component value, OnPress action) {
        super(x, y, width, height, label, action, DEFAULT_NARRATION);
        this.label = Objects.requireNonNull(label);
        setValue(value);
    }

    public Component getValue() { return value; }
    public Integer getSwatchColor() { return swatchColor; }
    public void setValue(Component value) {
        this.value = Objects.requireNonNull(value);
        setMessage(Component.translatable("oreui.control.value", label, value));
    }
    public void setSwatchColor(Integer color) { swatchColor = color; }
    public void setFont(Font font) { textFont = font; }

    @Override public void onClick(double mouseX, double mouseY) { pointerDown = true; super.onClick(mouseX, mouseY); }
    @Override public void onRelease(double mouseX, double mouseY) { pointerDown = false; super.onRelease(mouseX, mouseY); }
    @Override public void setFocused(boolean focused) {
        super.setFocused(focused);
        if (!focused) pointerDown = false;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        boolean highlighted = active && (isHovered() || isFocused());
        if (highlighted) {
            graphics.fill(getX(), getY(), getX() + width, getY() + height,
                    pointerDown ? 0xFF242425 : 0xFF313233);
        } else {
            graphics.fill(getX(), getY() + height - 1, getX() + width, getY() + height, 0x30515453);
        }
        if (isFocused() && active) OreUiRenderer.focus(graphics, getX(), getY(), width, height);
        int textColor = active ? OreUiRenderer.TEXT : OreUiRenderer.MUTED;
        Font font = textFont == null ? Minecraft.getInstance().font : textFont;
        int labelEnd = getX() + width * 55 / 100 - 4;
        graphics.enableScissor(getX() + 5, getY(), Math.max(getX() + 5, labelEnd), getY() + height);
        try {
            graphics.drawString(font, label, getX() + 6, getY() + (height - font.lineHeight) / 2, textColor, false);
        } finally {
            graphics.disableScissor();
        }
        int valueRight = getX() + width - 18;
        if (swatchColor != null) {
            OreUiRenderer.surface(graphics, valueRight - 22, getY() + (height - 12) / 2,
                    22, 12, swatchColor | 0xFF000000, 0xFFFFFFFF, 0xFF59595B);
        } else {
            int valueWidth = font.width(value);
            int valueLeft = Math.max(labelEnd + 2, valueRight - valueWidth);
            graphics.enableScissor(labelEnd + 2, getY(), valueRight, getY() + height);
            try {
                graphics.drawString(font, value, valueLeft, getY() + (height - font.lineHeight) / 2, textColor, false);
            } finally {
                graphics.disableScissor();
            }
        }
        OreIcons.CHEVRON_RIGHT.draw(graphics, getX() + width - 13, getY() + (height - 10) / 2, 10, textColor);
    }
}
