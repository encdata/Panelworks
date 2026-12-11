package com.encdata.panelworks.client.gui.ore;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class OreModalScreen extends OrePopupScreen {
    private boolean confirmed;

    public OreModalScreen(Screen parent, Component title) {
        super(parent, title);
    }

    public OreModalScreen(Screen parent, Component title, ResourceLocation font) {
        super(parent, title, font);
    }

    public Button addConfirm(Component text, Runnable action, int x, int y, int width) {
        OreButton button = new OreButton(0, 0, width, 20, text, OreUiPalette.GENERAL, ignored -> {
            if (!confirmed) return;
            action.run();
            onClose();
        });
        button.setFont(font());
        button.active = false;
        addAction(button, x, y);
        return button;
    }

    public OreToggle addConfirmation(Component text, int x, int y, Button confirmButton) {
        OreToggle toggle = new OreToggle(0, 0, 190, 20, text, OreToggle.Kind.CHECKBOX,
                false, value -> {
                    confirmed = value;
                    confirmButton.active = value;
                });
        toggle.setFont(font());
        addBody(toggle, x, y);
        return toggle;
    }
}
