package com.encdata.panelworks.client.gui.ore;

import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;

public class OreCard extends Button {
    @FunctionalInterface
    public interface Preview { void render(GuiGraphics graphics, ScreenRectangle bounds, int mouseX, int mouseY, float partialTick); }

    private final Component subtitle;
    private final Preview preview;
    private int previewHeight;
    private boolean selected;
    private Component badge;
    private Component hoverDescription;
    private Font textFont;

    public OreCard(int x, int y, int width, int previewHeight, Component title,
                   Component subtitle, Preview preview, OnPress onPress) {
        super(x, y, width, previewHeight + 26, title, onPress, DEFAULT_NARRATION);
        this.previewHeight = previewHeight;
        this.subtitle = Objects.requireNonNull(subtitle);
        this.preview = preview;
        textFont = Minecraft.getInstance().font;
    }

    public void setSelected(boolean selected) { this.selected = selected; }
    public void setBadge(Component badge) { this.badge = badge; }
    public void setHoverDescription(Component description) { hoverDescription = description; }
    public Component hoverDescription() { return hoverDescription; }
    public void setFont(Font font) { textFont = Objects.requireNonNull(font); }

    @Override
    public void setWidth(int width) {
        super.setWidth(width);
        previewHeight = Math.max(0, width - 26);
        super.setHeight(width);
    }

    public ScreenRectangle previewBounds() {
        return new ScreenRectangle(getX() + 1, getY() + 1, Math.max(0, width - 2), previewHeight);
    }

    public ScreenRectangle captionBounds() {
        return new ScreenRectangle(getX() + 1, getY() + previewHeight + 1,
                Math.max(0, width - 2), Math.max(0, height - previewHeight - 2));
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        OreUiRenderer.card(graphics, getX(), getY(), width, height, isHovered(), selected);
        ScreenRectangle bounds = previewBounds();
        if (preview != null) {
            graphics.enableScissor(bounds.left(), bounds.top(), bounds.right(), bounds.bottom());
            graphics.pose().pushPose();
            try {
                preview.render(graphics, bounds, mouseX, mouseY, partialTick);
            } finally {
                graphics.pose().popPose();
                graphics.disableScissor();
            }
        }
        Font font = textFont;
        int captionY = getY() + previewHeight + 4;
        graphics.drawCenteredString(font, getMessage(), getX() + width / 2, captionY,
                active ? OreUiRenderer.TEXT : OreUiRenderer.MUTED);
        if (!subtitle.getString().isEmpty()) {
            graphics.drawCenteredString(font, subtitle, getX() + width / 2, captionY + 10,
                    OreUiRenderer.MUTED);
        }
        if (badge != null) {
            int badgeWidth = font.width(badge) + 6;
            OreUiRenderer.surface(graphics, getX() + width - badgeWidth - 3, getY() + 3,
                    badgeWidth, 12, OreUiRenderer.ACCENT, 0xFF6FA2FF, 0xFF174080);
            graphics.drawCenteredString(font, badge, getX() + width - badgeWidth / 2 - 3, getY() + 5,
                    OreUiRenderer.TEXT);
        }
        if (isFocused() && active) OreUiRenderer.focus(graphics, getX(), getY(), width, height);
    }
}
