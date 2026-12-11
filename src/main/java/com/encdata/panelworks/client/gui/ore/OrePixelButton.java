package com.encdata.panelworks.client.gui.ore;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public final class OrePixelButton extends Button {
    private final OreIcons icon;
    private int iconColor = 0xFFFFFFFF;
    private boolean pointerDown;

    public OrePixelButton(int x, int y, Component label, OreIcons icon, OnPress action) {
        super(x, y, 20, 18, label, action, DEFAULT_NARRATION);
        this.icon = icon;
    }

    public OrePixelButton(int x, int y, Component label, OrePixelIcons.Icon icon, OnPress action) {
        this(x, y, label, icon.image(), action);
    }

    public void setIconColor(int color) { iconColor = color; }

    @Override public void onClick(double mouseX, double mouseY) { pointerDown = true; super.onClick(mouseX, mouseY); }
    @Override public void onRelease(double mouseX, double mouseY) { pointerDown = false; super.onRelease(mouseX, mouseY); }
    @Override public void setFocused(boolean focused) {
        super.setFocused(focused);
        if (!focused) pointerDown = false;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (active && (isHovered() || isFocused())) {
            graphics.fill(getX(), getY(), getX() + width, getY() + height,
                    pointerDown ? 0x33000000 : 0x1AFFFFFF);
        }
        icon.draw(graphics, getX() + (width - 10) / 2, getY() + (height - 10) / 2, 10,
                active ? iconColor : 0xFF8C8D90);
        if (isFocused() && active) OreUiRenderer.focus(graphics, getX(), getY(), width, height);
    }
}
