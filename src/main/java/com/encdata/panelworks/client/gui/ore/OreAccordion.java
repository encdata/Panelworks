package com.encdata.panelworks.client.gui.ore;

import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public final class OreAccordion extends Button {
    private final Component body;
    private final Consumer<Boolean> onExpanded;
    private boolean expanded;
    private Font textFont;

    public OreAccordion(int x, int y, int width, Component heading, Component body,
                        boolean expanded, Consumer<Boolean> onExpanded) {
        super(x, y, width, 22, heading, button -> {}, DEFAULT_NARRATION);
        this.body = Objects.requireNonNull(body);
        textFont = Minecraft.getInstance().font;
        this.onExpanded = Objects.requireNonNull(onExpanded);
        setExpanded(expanded, false);
    }

    public boolean expanded() { return expanded; }
    public void setFont(Font font) {
        textFont = Objects.requireNonNull(font);
        updateHeight();
    }

    public void setExpanded(boolean value) { setExpanded(value, true); }

    private void setExpanded(boolean value, boolean notify) {
        if (expanded == value) return;
        expanded = value;
        updateHeight();
        if (notify) onExpanded.accept(expanded);
    }

    private void updateHeight() {
        int lines = textFont.split(body, Math.max(1, width - 16)).size();
        setHeight(expanded ? 24 + lines * textFont.lineHeight : 22);
    }

    @Override
    public void setWidth(int width) {
        super.setWidth(width);
        updateHeight();
    }

    @Override
    public void onPress() { setExpanded(!expanded); }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        OreUiRenderer.panel(graphics, getX(), getY(), width, height);
        graphics.drawString(textFont,
                Component.literal((expanded ? "⌄ " : "› ")).append(getMessage()),
                getX() + 6, getY() + 6, active ? OreUiRenderer.TEXT : OreUiRenderer.MUTED, false);
        if (expanded) {
            graphics.fill(getX() + 1, getY() + 21, getX() + width - 1, getY() + 22, OreUiRenderer.BACKGROUND);
            int y = getY() + 26;
            for (var line : textFont.split(body, Math.max(1, width - 16))) {
                graphics.drawString(textFont, line, getX() + 8, y,
                        OreUiRenderer.MUTED, false);
                y += textFont.lineHeight;
            }
        }
    }
}
