package com.encdata.panelworks.client.gui.ore;

import java.util.Locale;
import java.util.Objects;
import java.util.function.DoubleSupplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.network.chat.Component;

public final class OreStatBar extends AbstractWidget {
    public record Values(double current, double maximum) {
        public Values {
            maximum = Double.isFinite(maximum) && maximum > 0 ? maximum : 0;
            current = Double.isFinite(current) ? Math.clamp(current, 0, maximum) : 0;
        }
        public double fraction() { return maximum > 0 ? current / maximum : 0; }
    }

    private final DoubleSupplier current;
    private final DoubleSupplier maximum;
    private final int color;
    private Font textFont;

    public OreStatBar(Component label, int color, DoubleSupplier current, DoubleSupplier maximum) {
        super(0, 0, 100, 20, label);
        this.color = color | 0xFF000000;
        this.current = Objects.requireNonNull(current);
        this.maximum = Objects.requireNonNull(maximum);
        textFont = Minecraft.getInstance().font;
    }

    public Values values() { return new Values(current.getAsDouble(), maximum.getAsDouble()); }
    public int color() { return color; }
    public void setFont(Font font) { textFont = Objects.requireNonNull(font); }

    private Component caption(Values values) {
        return Component.translatable("oreui.stat.value", getMessage(), format(values.current()), format(values.maximum()));
    }

    private static String format(double value) {
        return value == Math.rint(value) ? String.format(Locale.ROOT, "%.0f", value)
                : String.format(Locale.ROOT, "%.1f", value);
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (width < 3 || height < 3) return;
        Values values = values();
        OreUiRenderer.field(graphics, getX(), getY(), width, height, true, false);
        int fillWidth = (int) Math.round((width - 2) * values.fraction());
        if (fillWidth > 0) graphics.fill(getX() + 1, getY() + 1, getX() + 1 + fillWidth, getY() + height - 1, color);
        Component text = caption(values);
        Font font = textFont;
        graphics.enableScissor(getX() + 1, getY() + 1, getX() + width - 1, getY() + height - 1);
        try {
            graphics.drawCenteredString(font, text, getX() + width / 2,
                    getY() + (height - font.lineHeight) / 2, 0xFFFFFFFF);
        } finally {
            graphics.disableScissor();
        }
    }

    @Override public boolean mouseClicked(double mouseX, double mouseY, int button) { return false; }
    @Override public ComponentPath nextFocusPath(FocusNavigationEvent event) { return null; }
    @Override protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, caption(values()));
    }
}
