package com.encdata.panelworks.client.gui.ore;

import java.util.Objects;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class OreColorPicker extends OreButton {
    private final Component label;
    private final IntConsumer onChange;
    private int color;

    public OreColorPicker(int x, int y, int width, int height, Component label,
                          int initialColor, IntConsumer onChange) {
        super(x, y, width, height, label, OreUiPalette.GENERAL, button -> {});
        this.label = label;
        this.onChange = Objects.requireNonNull(onChange);
        this.color = initialColor;
        setStyle(Style.MENU);
        setLeadingColor(initialColor);
    }

    public int color() { return color; }
    public void setColor(int color) {
        if (this.color == color) return;
        this.color = color;
        setLeadingColor(color);
        onChange.accept(color);
    }

    public static String format(int color) { return "#" + OreColorMath.toHex(color); }

    public static int parse(String value) { return OreColorMath.fromHex(value); }

    @Override
    public void onPress() {
        Screen parent = Minecraft.getInstance().screen;
        OrePopupScreen popup = new OrePopupScreen(parent, label);
        popup.setSize(220, 172);
        OreTextField hex = new OreTextField(Minecraft.getInstance().font, 0, 0, 188, 20,
                Component.translatable("oreui.color.hex"));
        hex.setCenteredText(true);
        hex.setTextShadow(false);
        hex.setMaxLength(9);
        hex.setValue(format(color));
        hex.setFilter(value -> value.matches("#?[0-9a-fA-F]{0,8}"));
        boolean[] refreshing = {false};
        OreColorEditor editor = new OreColorEditor(0, 0, 188, 76, color, value -> {
            setColor(value);
            refreshing[0] = true;
            hex.setValue(format(value));
            refreshing[0] = false;
        });
        popup.addBody(editor, 12, 32);
        hex.setResponder(value -> {
            if (refreshing[0] || !value.matches("#?([0-9a-fA-F]{6}|[0-9a-fA-F]{8})")) return;
            int updated = parse(value);
            refreshing[0] = true;
            editor.setColor(updated);
            refreshing[0] = false;
        });
        popup.addBody(hex, 12, 120);
        OreButton close = new OreButton(0, 0, 64, 20, Component.translatable("gui.done"),
                OreUiPalette.GENERAL, ignored -> popup.onClose());
        popup.addAction(close, 146, 146);
        Minecraft.getInstance().setScreen(popup);
    }

}
