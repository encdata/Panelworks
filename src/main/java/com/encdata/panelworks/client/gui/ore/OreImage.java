package com.encdata.panelworks.client.gui.ore;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class OreImage extends AbstractWidget {
    private final ResourceLocation texture;
    private final int sourceWidth;
    private final int sourceHeight;

    public OreImage(int x, int y, int width, int height, Component narration,
                    ResourceLocation texture, int sourceWidth, int sourceHeight) {
        super(x, y, width, height, narration);
        this.texture = texture;
        this.sourceWidth = sourceWidth;
        this.sourceHeight = sourceHeight;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        graphics.blit(texture, getX(), getY(), width, height, 0, 0,
                sourceWidth, sourceHeight, sourceWidth, sourceHeight);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) { defaultButtonNarrationText(output); }
}
