package com.encdata.panelworks.client.gui.ore;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class OreKeybindButton extends OreButton {
    private final Component label;
    private final Consumer<InputConstants.Key> onBind;
    private InputConstants.Key key;

    public OreKeybindButton(int x, int y, int width, Component label, InputConstants.Key key,
                            Consumer<InputConstants.Key> onBind) {
        super(x, y, width, 20, Component.empty(), OreUiPalette.GENERAL, button -> {});
        this.label = Objects.requireNonNull(label);
        this.key = Objects.requireNonNull(key);
        this.onBind = Objects.requireNonNull(onBind);
        setStyle(Style.MENU);
        updateMessage();
    }

    public InputConstants.Key key() { return key; }

    private void updateMessage() {
        setMessage(Component.translatable("oreui.control.value", label, key.getDisplayName()));
    }

    private void bind(InputConstants.Key next) {
        if (key.equals(next)) return;
        key = next;
        updateMessage();
        onBind.accept(next);
    }

    @Override
    public void onPress() {
        Minecraft minecraft = Minecraft.getInstance();
        Screen parent = minecraft.screen;
        Set<Integer> openingKeys = new HashSet<>();
        long window = minecraft.getWindow().getWindow();
        for (int key : new int[] {GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER, GLFW.GLFW_KEY_SPACE}) {
            if (InputConstants.isKeyDown(window, key)) openingKeys.add(key);
        }
        OrePopupScreen prompt = new OrePopupScreen(parent, Component.translatable("oreui.keybind.title")) {
            @Override
            public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
                if (openingKeys.contains(keyCode)) return true;
                if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                    onClose();
                    return true;
                }
                bind(keyCode == GLFW.GLFW_KEY_BACKSPACE ? InputConstants.UNKNOWN
                        : InputConstants.getKey(keyCode, scanCode));
                onClose();
                return true;
            }

            @Override
            public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
                return openingKeys.remove(keyCode) || super.keyReleased(keyCode, scanCode, modifiers);
            }

            @Override
            public boolean mouseClicked(double mouseX, double mouseY, int button) {
                bind(InputConstants.Type.MOUSE.getOrCreate(button));
                onClose();
                return true;
            }
        };
        prompt.setSize(280, 76);
        prompt.addBody(new OreLabel(0, 0, 256, 24, Component.translatable("oreui.keybind.prompt"),
                OreUiRenderer.TEXT, OreLabel.Decoration.NONE), 12, 36);
        minecraft.setScreen(prompt);
    }
}
