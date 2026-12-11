package com.encdata.panelworks.client.gui.ore;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class OreScreen extends Screen {
    private int panelWidth = 300;
    private int panelHeight = 190;

    protected OreScreen(Component title) {
        super(title);
    }

    protected void setPanelSize(int width, int height) {
        panelWidth = width;
        panelHeight = height;
    }

    protected int panelLeft() { return (width - panelWidth) / 2; }
    protected int panelTop() { return (height - panelHeight) / 2; }
    protected Font activeFont() { return font; }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.fill(0, 0, width, height, 0xA0101010);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        OreUiRenderer.window(graphics, panelLeft(), panelTop(), panelWidth, panelHeight, 25);
        graphics.drawString(activeFont(), title, panelLeft() + 10, panelTop() + 8, OreUiRenderer.TEXT, false);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
