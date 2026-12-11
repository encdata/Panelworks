package com.encdata.panelworks.client.gui.ore;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;

public class OreEditBox extends EditBox {
    private static final int PADDING = 7;
    private final Font fieldFont;
    private boolean search;

    public OreEditBox(Font font, int x, int y, int width, int height, Component label) {
        super(font, x, y, width, height, label);
        fieldFont = font;
        setBordered(false);
        setTextShadow(false);
        setTextColor(OreUiRenderer.TEXT);
        setTextColorUneditable(OreUiRenderer.MUTED);
    }

    public OreEditBox search() {
        search = true;
        return this;
    }

    public boolean isSearchField() { return search; }

    @Override
    public int getInnerWidth() {
        return Math.max(0, width - textInset() - PADDING);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        super.onClick(mouseX - textInset(), mouseY);
    }

    @Override
    public int getScreenX(int position) {
        return super.getScreenX(position) + textInset();
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        OreUiRenderer.input(graphics, getX(), getY(), width, height, active, isFocused());
        if (search) {
            OreIcons.SEARCH.draw(graphics, getX() + PADDING, getY() + (height - 12) / 2,
                    12, active ? OreUiRenderer.TEXT : OreUiRenderer.MUTED);
        }
        int offsetY = Math.max(0, (height - fieldFont.lineHeight) / 2);
        graphics.enableScissor(getX() + textInset(), getY() + 2, getX() + width - PADDING, getY() + height - 2);
        graphics.pose().pushPose();
        try {
            graphics.pose().translate(textInset(), offsetY, 0);
            super.renderWidget(graphics, mouseX, mouseY, partialTick);
        } finally {
            graphics.pose().popPose();
            graphics.disableScissor();
        }
        if (visible && isFocused() && active) OreUiRenderer.focus(graphics, getX(), getY(), width, height);
    }

    private int textInset() { return search ? 27 : PADDING; }
}
