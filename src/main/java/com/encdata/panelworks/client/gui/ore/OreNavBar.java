package com.encdata.panelworks.client.gui.ore;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;

public final class OreNavBar implements OreResizableLayout, Renderable {
    private final Component title;
    private final List<OreButton> leftActions = new ArrayList<>();
    private final List<OreButton> rightActions = new ArrayList<>();
    private Component status;
    private Font font = Minecraft.getInstance().font;
    private int x;
    private int y;
    private int width;
    private int height;

    public OreNavBar(Component title) {
        this.title = Objects.requireNonNull(title);
    }

    public OreButton addBackAction(Component text, Runnable action) {
        return addAction(leftActions, text, action);
    }

    public OreButton addStatusAction(Component text, Runnable action) {
        return addAction(rightActions, text, action);
    }

    private OreButton addAction(List<OreButton> actions, Component text, Runnable action) {
        Objects.requireNonNull(action);
        OreButton button = new OreButton(0, 0, 22, 20, text, OreUiPalette.GENERAL,
                ignored -> action.run());
        button.setStyle(OreButton.Style.FLAT);
        actions.add(button);
        arrangeElements();
        return button;
    }

    public void setStatus(Component status) { this.status = status; }
    public void setFont(Font font) { this.font = Objects.requireNonNull(font); }

    @Override
    public void arrangeElements() {
        int actionX = x + 8;
        for (OreButton action : leftActions) {
            int actionY = y + Math.max(0, (height - action.getHeight()) / 2);
            action.setPosition(actionX, actionY);
            actionX += action.getWidth() + 4;
        }
        actionX = x + width - 8;
        for (int index = rightActions.size() - 1; index >= 0; index--) {
            OreButton action = rightActions.get(index);
            int actionY = y + Math.max(0, (height - action.getHeight()) / 2);
            actionX -= action.getWidth();
            action.setPosition(actionX, actionY);
            actionX -= 4;
        }
    }

    @Override public void visitChildren(Consumer<LayoutElement> visitor) {
        leftActions.forEach(visitor);
        rightActions.forEach(visitor);
    }
    @Override public void visitWidgets(Consumer<AbstractWidget> visitor) {
        leftActions.forEach(visitor);
        rightActions.forEach(visitor);
    }
    @Override public int getX() { return x; }
    @Override public int getY() { return y; }
    @Override public int getWidth() { return width; }
    @Override public int getHeight() { return height; }

    @Override
    public void setX(int x) {
        this.x = x;
        arrangeElements();
    }

    @Override
    public void setY(int y) {
        this.y = y;
        arrangeElements();
    }

    @Override
    public void setWidth(int width) {
        this.width = Math.max(0, width);
        arrangeElements();
    }

    @Override
    public void setHeight(int height) {
        this.height = Math.max(0, height);
        arrangeElements();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (width <= 0 || height <= 0) return;
        graphics.fill(x + 8, y + 6, x + 10, y + height - 6, OreUiRenderer.ACCENT);

        int titleX = x + 16 + leftActions.size() * 26;
        int rightLimit = rightActions.isEmpty() ? x + width - 8 : rightActions.getFirst().getX() - 4;
        int statusWidth = status == null ? 0 : Math.min(font.width(status), Math.max(0, (rightLimit - titleX - 16) / 2));
        int statusX = rightLimit - statusWidth;
        int titleWidth = Math.max(0, statusX - titleX - (statusWidth == 0 ? 0 : 10));
        if (titleWidth > 0) {
            Component styledTitle = title.copy().withStyle(Style.EMPTY.withBold(true));
            var line = font.split(styledTitle, titleWidth).getFirst();
            int titleY = y + Math.max(0, (height - font.lineHeight) / 2);
            graphics.enableScissor(titleX, y, titleX + titleWidth, y + height);
            try {
                graphics.drawString(font, line, titleX, titleY, OreUiRenderer.TEXT, false);
            } finally {
                graphics.disableScissor();
            }
        }
        if (statusWidth > 0) {
            int statusY = y + Math.max(0, (height - font.lineHeight) / 2);
            var line = font.split(status, statusWidth).getFirst();
            graphics.drawString(font, line, statusX, statusY, OreUiRenderer.MUTED, false);
        }
    }
}
