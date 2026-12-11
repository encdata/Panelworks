package com.encdata.panelworks.client.gui.ore;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class OreButton extends Button {
    public enum Style { RAISED, FLAT, NAVIGATION, SELECTABLE, MENU }

    private OreUiPalette palette;
    private Style style = Style.RAISED;
    private ResourceLocation icon;
    private int iconColor = 0xFFFFFFFF;
    private Integer leadingColor;
    private boolean iconOnly;
    private boolean selected;
    private Component badge;
    private boolean pointerDown;
    private int heldKey = -1;
    private Font textFont;
    private int textColor;
    private boolean hasTextColor;

    public OreButton(int x, int y, int width, int height, Component label,
                     OreUiPalette palette, OnPress action) {
        super(x, y, width, height, label, action, DEFAULT_NARRATION);
        this.palette = palette;
    }

    public void setStyle(Style style) { this.style = style; }
    public void setPalette(OreUiPalette palette) { this.palette = Objects.requireNonNull(palette); }
    public void setSelected(boolean selected) { this.selected = selected; }
    public boolean selected() { return selected; }
    public void setBadge(Component badge) { this.badge = badge; }
    public void setFont(Font font) { textFont = font; }
    public void setTextColor(int color) { textColor = color; hasTextColor = true; }
    protected void setLeadingColor(int color) { leadingColor = color; }

    public void setIcon(ResourceLocation texture, boolean iconOnly) {
        this.icon = texture;
        this.iconOnly = iconOnly;
    }

    public void setIconColor(int color) { iconColor = color; }

    @Override
    public void onClick(double mouseX, double mouseY) {
        pointerDown = true;
        super.onClick(mouseX, mouseY);
    }

    @Override
    public void onRelease(double mouseX, double mouseY) {
        pointerDown = false;
        super.onRelease(mouseX, mouseY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!active || !visible || !isFocused() || !CommonInputs.selected(keyCode)) return false;
        if (heldKey == -1) {
            heldKey = keyCode;
            super.keyPressed(keyCode, scanCode, modifiers);
        }
        return true;
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (keyCode == heldKey) {
            heldKey = -1;
            return true;
        }
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        if (!focused) {
            pointerDown = false;
            heldKey = -1;
        }
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        boolean down = active && isFocused() && (pointerDown || heldKey != -1);
        switch (style) {
            case RAISED -> OreUiRenderer.button(graphics, getX(), getY(), width, height, palette,
                    active, isHovered(), down, isFocused());
            case FLAT -> {
                if (isHovered() || isFocused()) graphics.fill(getX(), getY(), getX() + width,
                        getY() + height, down ? OreUiRenderer.BACKGROUND : OreUiRenderer.PANEL);
                if (isFocused() && active) OreUiRenderer.focus(graphics, getX(), getY(), width, height);
            }
            case NAVIGATION -> {
                if (selected || isHovered()) graphics.fill(getX(), getY(), getX() + width,
                        getY() + height, selected ? 0xFF48494A : OreUiRenderer.PANEL);
                if (selected) graphics.fill(getX() + 4, getY() + height - 2,
                        getX() + width - 4, getY() + height - 1, 0xFF387E24);
                if (isFocused() && active) OreUiRenderer.focus(graphics, getX(), getY(), width, height);
            }
            case SELECTABLE -> OreUiRenderer.card(graphics, getX(), getY(), width, height,
                    isHovered(), selected);
            case MENU -> {
                graphics.fill(getX(), getY(), getX() + width, getY() + height,
                        selected ? 0xFF48494A : isHovered() ? OreUiRenderer.RECESSED : OreUiRenderer.PANEL);
                if (selected) graphics.fill(getX(), getY() + 2, getX() + 2, getY() + height - 2, 0xFF387E24);
                if (isFocused() && active) OreUiRenderer.focus(graphics, getX(), getY(), width, height);
            }
        }
        int foreground = hasTextColor
                ? active ? textColor : (textColor & 0x00FFFFFF) | 0x80000000
                : palette.foreground(active);
        Font font = textFont == null ? Minecraft.getInstance().font : textFont;
        int textWidth = font.width(getMessage());
        if (icon != null) {
            int groupWidth = iconOnly ? 16 : 16 + 5 + textWidth;
            int iconX = getX() + (width - groupWidth) / 2;
            int iconY = getY() + (height - 16) / 2 + (down ? 1 : 0);
            float[] previous = RenderSystem.getShaderColor().clone();
            graphics.setColor((iconColor >>> 16 & 255) / 255.0F,
                    (iconColor >>> 8 & 255) / 255.0F,
                    (iconColor & 255) / 255.0F,
                    (iconColor >>> 24 & 255) / 255.0F);
            try {
                graphics.blit(icon, iconX, iconY, 0, 0, 16, 16, 16, 16);
            } finally {
                graphics.setColor(previous[0], previous[1], previous[2], previous[3]);
            }
            if (iconOnly) return;
            graphics.drawString(font, getMessage(), iconX + 21,
                    getY() + (height - font.lineHeight) / 2 + (down ? 1 : 0), foreground, false);
            return;
        }
        if (leadingColor == null) {
            graphics.drawCenteredString(font, getMessage(), getX() + width / 2,
                    getY() + (height - font.lineHeight) / 2 + (down ? 1 : 0), foreground);
        } else {
            int groupWidth = Math.min(width, 16 + textWidth);
            int groupLeft = getX() + (width - groupWidth) / 2;
            int swatchSize = Math.min(10, Math.max(4, height - 8));
            OreUiRenderer.surface(graphics, groupLeft, getY() + (height - swatchSize) / 2 + (down ? 1 : 0),
                    swatchSize, swatchSize, leadingColor, 0xFFE3E3E5, 0xFF59595B);
            graphics.drawString(font, getMessage(), groupLeft + 16,
                    getY() + (height - font.lineHeight) / 2 + (down ? 1 : 0), foreground, false);
        }
        if (badge != null) {
            int badgeWidth = font.width(badge) + 6;
            int badgeX = getX() + width - badgeWidth - 2;
            OreUiRenderer.surface(graphics, badgeX, getY() + 2, badgeWidth, 12,
                    palette.fill(active, isHovered(), false), palette.edge(isHovered(), false), palette.shadow());
            graphics.drawCenteredString(font, badge, badgeX + badgeWidth / 2, getY() + 4, foreground);
        }
    }
}
