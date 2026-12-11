package com.encdata.panelworks.client.gui.ore;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.Toast;
import net.minecraft.client.gui.components.toasts.ToastComponent;
import net.minecraft.network.chat.Component;

public record OreToast(Component title, Component detail) implements Toast {
    @Override
    public Visibility render(GuiGraphics graphics, ToastComponent component, long timeVisible) {
        OreUiRenderer.window(graphics, 0, 0, width(), height(), 20);
        graphics.drawString(component.getMinecraft().font, title, 8, 6, OreUiRenderer.TEXT, false);
        graphics.drawString(component.getMinecraft().font, detail, 8, 26, OreUiRenderer.MUTED, false);
        return timeVisible >= (long) (5000 * component.getNotificationDisplayTimeMultiplier())
                ? Visibility.HIDE : Visibility.SHOW;
    }
}
