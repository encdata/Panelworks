package com.encdata.panelworks.client.gui.ore;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.network.chat.Component;

public final class OreSection extends LinearLayout implements Renderable {
    private final Font font;
    private final Component heading;

    public OreSection(Font font, Component heading) {
        super(0, 0, Orientation.VERTICAL);
        this.font = font;
        this.heading = heading;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        OreUiRenderer.panel(graphics, getX(), getY(), getWidth(), getHeight());
        graphics.drawString(font, heading, getX() + 7, getY() + 5, OreUiRenderer.TEXT, false);
    }
}
