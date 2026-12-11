package com.encdata.panelworks.client.gui.ore;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

public class OreTextField extends EditBox {
    private static final int HORIZONTAL_PADDING = 10;
    private final Font fieldFont;
    private boolean centeredText;

    public OreTextField(Font font, int x, int y, int width, int height, Component label) {
        super(font, x, y, width, height, label);
        fieldFont = font;
        setBordered(false);
        setTextColor(OreUiRenderer.TEXT);
        setTextColorUneditable(OreUiRenderer.TEXT);
    }

    public void setCenteredText(boolean centered) { centeredText = centered; }

    @Override
    public int getInnerWidth() {
        return Math.max(0, width - HORIZONTAL_PADDING * 2);
    }

    private int textOffsetX() {
        if (!centeredText) return HORIZONTAL_PADDING;
        int textWidth = fieldFont.width(getValue());
        int availableWidth = width - HORIZONTAL_PADDING * 2;
        return textWidth >= availableWidth
                ? HORIZONTAL_PADDING
                : HORIZONTAL_PADDING + (availableWidth - textWidth) / 2;
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        super.onClick(mouseX - textOffsetX(), mouseY);
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        OreUiRenderer.input(graphics, getX(), getY(), width, height, active, isFocused());
        int offsetX = centeredText ? textOffsetX() : 0;
        int offsetY = Math.max(0, (height - fieldFont.lineHeight) / 2);
        graphics.enableScissor(getX() + 2, getY() + 2,
                getX() + width - HORIZONTAL_PADDING, getY() + height - 2);
        graphics.pose().pushPose();
        try {
            graphics.pose().translate(offsetX, offsetY, 0);
            super.renderWidget(graphics, mouseX - offsetX, mouseY - offsetY, partialTick);
        } finally {
            graphics.pose().popPose();
            graphics.disableScissor();
        }
    }
}
