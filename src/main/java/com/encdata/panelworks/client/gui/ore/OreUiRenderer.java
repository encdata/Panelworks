package com.encdata.panelworks.client.gui.ore;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

public final class OreUiRenderer {
    public static final int BACKGROUND = 0xFF1E1E1F;
    public static final int PANEL = 0xFF313233;
    public static final int HEADER = 0xFF48494A;
    public static final int RECESSED = 0xFF242425;
    public static final int TEXT = 0xFFFFFFFF;
    public static final int MUTED = 0xFFFFFFFF;
    public static final int ACCENT = 0xFF2E6BE5;

    private OreUiRenderer() {}

    public static void surface(GuiGraphics graphics, int x, int y, int width, int height,
                               int fill, int light, int dark) {
        if (width <= 0 || height <= 0) return;
        graphics.fill(x, y, x + width, y + height, fill);
        graphics.fill(x, y, x + width, y + 1, light);
        graphics.fill(x, y + 1, x + 1, y + height, light);
        graphics.fill(x + 1, y + height - 1, x + width, y + height, dark);
        graphics.fill(x + width - 1, y + 1, x + width, y + height, dark);
    }

    public static void panel(GuiGraphics graphics, int x, int y, int width, int height) {
        if (width <= 0 || height <= 0) return;
        graphics.fill(x, y, x + width, y + height, BACKGROUND);
        surface(graphics, x + 1, y + 1, width - 2, height - 2, PANEL, 0xFF515453, BACKGROUND);
    }

    public static void window(GuiGraphics graphics, int x, int y, int width, int height,
                              int headerHeight) {
        panel(graphics, x, y, width, height);
        if (headerHeight > 0 && width > 2 && height > 2) {
            int edge = Math.min(y + height - 1, y + headerHeight);
            graphics.fill(x + 1, y + 1, x + width - 1, edge, HEADER);
            graphics.fill(x + 1, edge - 1, x + width - 1, edge, 0xFF242425);
        }
    }

    public static void input(GuiGraphics graphics, int x, int y, int width, int height,
                             boolean enabled, boolean focused) {
        int field = enabled ? PANEL : 0xFFC2C4C6;
        int edge = enabled ? RECESSED : 0xFF8F9194;
        surface(graphics, x, y, width, height, field, edge, edge);
        if (focused && enabled) focus(graphics, x, y, width, height);
    }

    public static void field(GuiGraphics graphics, int x, int y, int width, int height,
                             boolean enabled, boolean focused) {
        input(graphics, x, y, width, height, enabled, focused);
    }

    public static void button(GuiGraphics graphics, int x, int y, int width, int height,
                              OreUiPalette palette, boolean enabled, boolean hovered,
                              boolean down, boolean focused) {
        if (width < 3 || height < 5) return;
        int faceTop = y + (enabled && down ? 3 : 1);
        int faceBottom = y + height - (enabled && !down ? 3 : 1);
        graphics.fill(x, y, x + width, y + height, BACKGROUND);
        if (enabled && !down) {
            graphics.fill(x + 1, faceBottom, x + width - 1, y + height - 1, palette.shadow());
        }
        int face = palette.fill(enabled, hovered, down);
        graphics.fill(x + 1, faceTop, x + width - 1, faceBottom, face);
        graphics.fill(x + 1, faceBottom - 1, x + width - 1, faceBottom,
                enabled ? palette.edge(hovered, down) : 0xFF777777);
        graphics.fill(x + 1, faceTop, x + width - 2, faceTop + 1,
                enabled ? palette.highlight(hovered) : 0x22FFFFFF);
        if (focused && enabled && !down) focus(graphics, x, y, width, height);
    }

    public static void toggle(GuiGraphics graphics, int x, int y, int width, int height,
                              boolean active, boolean enabled, boolean focused) {
        toggle(graphics, x, y, width, height, OreUiPalette.COLORED, active, enabled, focused);
    }

    public static void toggle(GuiGraphics graphics, int x, int y, int width, int height,
                              OreUiPalette palette, boolean active, boolean enabled, boolean focused) {
        int track = active ? palette.fill(enabled, false, false) : 0xFF6D6E70;
        graphics.fill(x, y, x + width, y + height, BACKGROUND);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, track);
        int knob = Math.max(4, height - 6);
        int knobX = active ? x + width - knob - 3 : x + 3;
        int knobY = y + (height - knob) / 2;
        int knobColor = enabled ? 0xFFE3E3E5 : 0xFFBFC0C3;
        graphics.fill(knobX - 1, knobY - 1, knobX + knob + 1, knobY + knob + 1, BACKGROUND);
        graphics.fill(knobX, knobY, knobX + knob, knobY + knob, knobColor);
        if (focused && enabled) focus(graphics, x, y, width, height);
    }

    public static void checkbox(GuiGraphics graphics, int x, int y, int size,
                                boolean checked, boolean mixed, boolean enabled, boolean focused) {
        checkbox(graphics, x, y, size, OreUiPalette.COLORED, checked, mixed, enabled, focused);
    }

    public static void checkbox(GuiGraphics graphics, int x, int y, int size, OreUiPalette palette,
                                boolean checked, boolean mixed, boolean enabled, boolean focused) {
        int edge = enabled ? 0xFF59595B : 0xFF777777;
        surface(graphics, x, y, size, size, RECESSED, edge, BACKGROUND);
        if (checked || mixed) {
            int mark = enabled ? palette.fill(true, false, false) : 0xFF8C8D90;
            if (mixed) {
                graphics.fill(x + 4, y + size / 2 - 1, x + size - 4, y + size / 2 + 2, mark);
            } else {
                int inset = Math.max(3, size / 4);
                graphics.fill(x + inset, y + inset, x + size - inset, y + size - inset, mark);
            }
        }
        if (focused && enabled) focus(graphics, x, y, size, size);
    }

    public static void radio(GuiGraphics graphics, int x, int y, int size,
                             boolean selected, boolean enabled, boolean focused) {
        radio(graphics, x, y, size, OreUiPalette.COLORED, selected, enabled, focused);
    }

    public static void radio(GuiGraphics graphics, int x, int y, int size, OreUiPalette palette,
                             boolean selected, boolean enabled, boolean focused) {
        int color = enabled ? RECESSED : 0xFF5A5A5A;
        graphics.fill(x + 1, y, x + size - 1, y + size, color);
        graphics.fill(x, y + 1, x + size, y + size - 1, color);
        if (selected) {
            int inset = Math.max(3, size / 4);
            int centerX = x + size / 2;
            int centerY = y + size / 2;
            int mark = palette.fill(enabled, false, false);
            graphics.fill(centerX - inset + 1, centerY - inset, centerX + inset, centerY + inset, mark);
            graphics.fill(centerX - inset, centerY - inset + 1, centerX + inset, centerY + inset - 1, mark);
        }
        if (focused && enabled) focus(graphics, x, y, size, size);
    }

    public static void sliderTrack(GuiGraphics graphics, int x, int y, int width,
                                   double fraction, boolean enabled) {
        if (width < 4) return;
        surface(graphics, x, y, width, 7, 0xFF8C8D90, 0xFFA3A4A6, 0xFF6D6D6E);
        int progress = (int) Math.round((width - 2) * Math.clamp(fraction, 0, 1));
        if (progress > 0) {
            surface(graphics, x + 1, y + 1, progress, 5,
                    enabled ? 0xFF387E24 : 0xFFB1B2B5,
                    enabled ? 0xFF50913D : 0xFF8C8D90, 0xFF1C4A12);
        }
    }

    public static void progress(GuiGraphics graphics, int x, int y, int width, int height,
                                double fraction, boolean outlined) {
        if (width <= 0 || height <= 0) return;
        int body = outlined ? BACKGROUND : PANEL;
        graphics.fill(x, y, x + width, y + height, body);
        int fill = (int) Math.round(Math.clamp(fraction, 0, 1) * Math.max(0, width - 2));
        if (fill > 0 && height > 2) {
            graphics.fill(x + 1, y + 1, x + 1 + fill, y + height - 1, ACCENT);
            graphics.fill(x + 1, y + 1, x + 1 + fill, y + 2, 0xFF6FA2FF);
        }
        if (outlined) outline(graphics, x, y, width, height, 0xFFBFC0C3);
    }

    public static void card(GuiGraphics graphics, int x, int y, int width, int height,
                            boolean hovered, boolean selected) {
        panel(graphics, x, y, width, height);
        if (hovered) outline(graphics, x, y, width, height, 0xFFE3E3E5);
        if (selected) outline(graphics, x, y, width, height, 0xFF387E24);
    }

    public static void focus(GuiGraphics graphics, int x, int y, int width, int height) {
        outline(graphics, x - 2, y - 2, width + 4, height + 4, TEXT);
    }

    public static void outline(GuiGraphics graphics, int x, int y, int width, int height, int color) {
        if (width <= 0 || height <= 0) return;
        graphics.fill(x, y, x + width, y + 1, color);
        graphics.fill(x, y + height - 1, x + width, y + height, color);
        graphics.fill(x, y, x + 1, y + height, color);
        graphics.fill(x + width - 1, y, x + width, y + height, color);
    }

    public static void centered(GuiGraphics graphics, Font font, Component text,
                                int x, int top, int width, int height, int color) {
        graphics.drawCenteredString(font, text, x + width / 2,
                top + Math.max(0, (height - font.lineHeight) / 2), color);
    }
}
