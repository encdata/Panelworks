package com.encdata.panelworks.client.gui.ore;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.gui.GuiGraphics;

public final class OreImageCard extends OreCard {
    public OreImageCard(int x, int y, int width, int previewHeight, Component title,
                        Component subtitle, ResourceLocation image, OnPress onPress) {
        super(x, y, width, previewHeight, title, subtitle,
                (graphics, bounds, mouseX, mouseY, partialTick) -> drawImage(graphics, bounds, image),
                onPress);
    }

    private static void drawImage(GuiGraphics graphics, ScreenRectangle bounds, ResourceLocation image) {
        graphics.blit(image, bounds.left(), bounds.top(), 0, 0,
                bounds.width(), bounds.height(), bounds.width(), bounds.height());
    }
}
