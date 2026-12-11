package com.encdata.panelworks.client.gui.ore;

public final class OreColorMath {
    private OreColorMath() {}

    public static int fromHsv(float hue, float saturation, float value) {
        if (!Float.isFinite(hue) || !Float.isFinite(saturation) || !Float.isFinite(value)) {
            throw new IllegalArgumentException("hsv coordinates must be finite");
        }
        float h = (hue % 360 + 360) % 360 / 60;
        float s = Math.clamp(saturation, 0, 1);
        float v = Math.clamp(value, 0, 1);
        int sector = (int) h;
        float fraction = h - sector;
        float p = v * (1 - s);
        float q = v * (1 - s * fraction);
        float t = v * (1 - s * (1 - fraction));
        float r, g, b;
        switch (sector % 6) {
            case 0 -> { r = v; g = t; b = p; }
            case 1 -> { r = q; g = v; b = p; }
            case 2 -> { r = p; g = v; b = t; }
            case 3 -> { r = p; g = q; b = v; }
            case 4 -> { r = t; g = p; b = v; }
            default -> { r = v; g = p; b = q; }
        }
        return 0xFF000000 | Math.round(r * 255) << 16 | Math.round(g * 255) << 8 | Math.round(b * 255);
    }

    public static float[] toHsv(int color) {
        float red = (color >> 16 & 255) / 255F;
        float green = (color >> 8 & 255) / 255F;
        float blue = (color & 255) / 255F;
        float max = Math.max(red, Math.max(green, blue));
        float min = Math.min(red, Math.min(green, blue));
        float delta = max - min;
        float hue = delta == 0 ? 0 : max == red ? 60 * ((green - blue) / delta % 6)
                : max == green ? 60 * ((blue - red) / delta + 2)
                : 60 * ((red - green) / delta + 4);
        if (hue < 0) hue += 360;
        return new float[]{hue, max == 0 ? 0 : delta / max, max};
    }

    public static String toHex(int color) { return String.format(java.util.Locale.ROOT, "%08X", color); }
    public static int fromHex(String hex) {
        String value = hex.startsWith("#") ? hex.substring(1) : hex;
        if (!value.matches("[0-9a-fA-F]{6}([0-9a-fA-F]{2})?")) {
            throw new IllegalArgumentException("expected rgb or argb hex digits");
        }
        return (int) Long.parseLong(value.length() == 6 ? "FF" + value : value, 16);
    }
}
