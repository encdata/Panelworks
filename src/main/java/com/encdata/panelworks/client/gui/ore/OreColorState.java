package com.encdata.panelworks.client.gui.ore;

import java.util.Objects;
import java.util.function.IntConsumer;

public final class OreColorState {
    private float hue;
    private float saturation;
    private float value;
    private int alpha = 0xFF;
    private final IntConsumer onChange;

    public OreColorState(int initialColor, IntConsumer onChange) {
        this.onChange = Objects.requireNonNull(onChange);
        setColor(initialColor, false);
    }

    public int color() { return alpha << 24 | OreColorMath.fromHsv(hue, saturation, value) & 0x00FFFFFF; }
    public float hue() { return hue; }
    public float saturation() { return saturation; }
    public float value() { return value; }

    public void setHue(float hue) { setHsv(hue, saturation, value); }
    public void setSaturationValue(float saturation, float value) { setHsv(hue, saturation, value); }
    public void setColor(int color) { setColor(color, true); }

    private void setColor(int color, boolean notify) {
        alpha = color >>> 24;
        float[] hsv = OreColorMath.toHsv(color);
        setHsv(hsv[0], hsv[1], hsv[2], notify);
    }

    private void setHsv(float hue, float saturation, float value) { setHsv(hue, saturation, value, true); }

    private void setHsv(float hue, float saturation, float value, boolean notify) {
        if (!Float.isFinite(hue) || !Float.isFinite(saturation) || !Float.isFinite(value)) {
            throw new IllegalArgumentException("hsv coordinates must be finite");
        }
        this.hue = (hue % 360 + 360) % 360;
        this.saturation = Math.clamp(saturation, 0, 1);
        this.value = Math.clamp(value, 0, 1);
        if (notify) onChange.accept(color());
    }
}
