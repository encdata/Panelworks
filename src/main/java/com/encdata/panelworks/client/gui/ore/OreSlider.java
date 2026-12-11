package com.encdata.panelworks.client.gui.ore;

import java.util.Objects;
import java.util.function.DoubleConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

public class OreSlider extends AbstractSliderButton {
    private final Component label;
    private final DoubleConsumer onChange;
    private int intervals;
    private boolean captionVisible = true;
    private Font textFont;

    public OreSlider(int x, int y, int width, int height, Component label,
                     double initial, DoubleConsumer onChange) {
        this(x, y, width, height, label, initial, 0, onChange);
    }

    public OreSlider(int x, int y, int width, int height, Component label,
                     double initial, int intervals, DoubleConsumer onChange) {
        super(x, y, width, height, label, initialValue(initial, intervals));
        this.label = Objects.requireNonNull(label);
        this.onChange = Objects.requireNonNull(onChange);
        this.intervals = intervals;
        updateMessage();
    }

    public double progress() { return value; }
    public void showCaption(boolean visible) { captionVisible = visible; }
    public boolean captionVisible() { return captionVisible; }
    public void setFont(Font font) { textFont = font; }
    public void setLabelVisible(boolean visible) { showCaption(visible); }
    public boolean isLabelVisible() { return captionVisible; }

    public void setIntervals(int intervals) {
        if (intervals < 0 || intervals > 1000) throw new IllegalArgumentException("invalid interval count");
        this.intervals = intervals;
        setProgress(value);
    }

    public void setProgress(double progress) {
        double next = snap(finiteUnit(progress));
        if (next == value) return;
        value = next;
        updateMessage();
        onChange.accept(value);
    }

    @Override
    protected void updateMessage() {
        int percent = (int) Math.round(value * 100);
        setMessage(Component.translatable("oreui.test.slider.value", label, percent));
    }

    @Override
    protected void applyValue() {
        double next = snap(value);
        value = next;
        updateMessage();
        onChange.accept(value);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        moveTo(mouseX);
    }

    @Override
    protected void onDrag(double mouseX, double mouseY, double deltaX, double deltaY) {
        moveTo(mouseX);
    }

    private void moveTo(double mouseX) {
        double fraction = (mouseX - getX() - 7.5) / Math.max(1, width - 15);
        setProgress(fraction);
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int trackY = getY() + (captionVisible ? height - 9 : Math.max(0, (height - 7) / 2));
        if (captionVisible) {
            graphics.enableScissor(getX(), getY(), getX() + width, getY() + Math.min(12, height));
            graphics.drawString(textFont == null ? Minecraft.getInstance().font : textFont, getMessage(), getX() + 2, getY() + 1,
                    active ? OreUiRenderer.TEXT : OreUiRenderer.MUTED, false);
            graphics.disableScissor();
        }
        OreUiRenderer.sliderTrack(graphics, getX(), trackY, width, value, active);
        int handleX = getX() + (int) Math.round(value * Math.max(0, width - 15));
        int handleY = trackY - 4;
        OreUiRenderer.surface(graphics, handleX, handleY, 15, 15,
                !active ? 0xFFB1B2B5 : isHovered() ? 0xFFB1B2B6 : 0xFFD0D1D5,
                0xFFE3E3E5, 0xFF59595B);
        if (isFocused() && active) OreUiRenderer.focus(graphics, handleX, handleY, 15, 15);
    }

    private double snap(double input) {
        return intervals > 0 ? Math.rint(input * intervals) / intervals : input;
    }

    private static double initialValue(double input, int intervals) {
        if (intervals < 0 || intervals > 1000) throw new IllegalArgumentException("invalid interval count");
        input = finiteUnit(input);
        return intervals > 0 ? Math.rint(input * intervals) / intervals : input;
    }

    private static double finiteUnit(double input) {
        if (!Double.isFinite(input)) throw new IllegalArgumentException("slider value must be finite");
        return Mth.clamp(input, 0, 1);
    }
}
