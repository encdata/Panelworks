package com.encdata.panelworks.client.gui.ore;

import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public final class OreToggle extends Button {
    public enum Kind { CHECKBOX, RADIO, SWITCH }

    private final Component label;
    private final Kind kind;
    private final Consumer<Boolean> listener;
    private OreUiPalette palette = OreUiPalette.COLORED;
    private boolean checked;
    private boolean mixed;
    private boolean symbols;
    private Font textFont;

    public OreToggle(int x, int y, int width, int height, Component label, Kind kind,
                     boolean initial, Consumer<Boolean> listener) {
        super(x, y, width, height, label, button -> {}, Button.DEFAULT_NARRATION);
        this.label = Objects.requireNonNull(label);
        this.kind = Objects.requireNonNull(kind);
        checked = initial;
        this.listener = Objects.requireNonNull(listener);
        updateMessage();
    }

    public boolean isChecked() { return checked; }
    public boolean isMixed() { return mixed; }
    public void setPalette(OreUiPalette palette) { this.palette = Objects.requireNonNull(palette); }
    public void setSymbols(boolean symbols) { this.symbols = symbols; }
    public void setFont(Font font) { textFont = font; }
    public void setMixed(boolean mixed) { this.mixed = kind == Kind.CHECKBOX && mixed; }

    public void setChecked(boolean value) {
        if (checked == value) return;
        checked = value;
        mixed = false;
        updateMessage();
        listener.accept(value);
    }

    private void updateMessage() {
        setMessage(Component.translatable("oreui.control.state", label,
                Component.translatable(checked ? "options.on" : "options.off")));
    }

    @Override
    public void onPress() {
        if (kind == Kind.RADIO) setChecked(true);
        else setChecked(!checked);
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int left = getX() + 4;
        int textX;
        switch (kind) {
            case SWITCH -> {
                int trackWidth = 36;
                int trackHeight = 18;
                int top = getY() + (height - trackHeight) / 2;
                OreUiRenderer.toggle(graphics, left, top, trackWidth, trackHeight, palette,
                        checked, active, isFocused());
                if (symbols) {
                    int iconX = checked ? left + 3 : left + trackWidth - 11;
                    OreIcons icon = checked ? OreIcons.CHECKMARK : OreIcons.CROSS;
                    icon.draw(graphics, iconX, top + 5, 8, active ? 0xFFFFFFFF : 0xFFBFC0C3);
                }
                textX = left + trackWidth + 7;
            }
            case CHECKBOX -> {
                int size = 14;
                OreUiRenderer.checkbox(graphics, left, getY() + (height - size) / 2, size, palette,
                        checked, mixed, active, isFocused());
                textX = left + size + 7;
            }
            case RADIO -> {
                int size = 14;
                OreUiRenderer.radio(graphics, left, getY() + (height - size) / 2, size, palette,
                        checked, active, isFocused());
                textX = left + size + 7;
            }
            default -> throw new IllegalStateException("unknown toggle kind");
        }
        int color = active ? OreUiRenderer.TEXT : OreUiRenderer.MUTED;
        graphics.drawString(activeFont(), label, textX,
                getY() + (height - 8) / 2, color, false);
    }

    private Font activeFont() { return textFont == null ? Minecraft.getInstance().font : textFont; }
}
