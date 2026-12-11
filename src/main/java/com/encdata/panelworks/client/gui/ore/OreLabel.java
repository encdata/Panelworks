package com.encdata.panelworks.client.gui.ore;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public final class OreLabel extends AbstractWidget {
    public enum Decoration { NONE, DIVIDER, TAG, BADGE, STATUS }

    private Component text;
    private int color;
    private Decoration decoration;
    private boolean centered;
    private Font font;

    public OreLabel(int x, int y, int width, int height, Component text) {
        this(Minecraft.getInstance().font, x, y, width, height, text, OreUiRenderer.TEXT, Decoration.NONE);
    }

    public OreLabel(int x, int y, int width, int height, Component text,
                    int color, Decoration decoration) {
        this(Minecraft.getInstance().font, x, y, width, height, text, color, decoration);
    }

    public OreLabel(Font font, int x, int y, int width, int height, Component text) {
        this(font, x, y, width, height, text, OreUiRenderer.TEXT, Decoration.NONE);
    }

    public OreLabel(Font font, int x, int y, int width, int height, Component text,
                    int color, Decoration decoration) {
        super(x, y, width, height, text);
        this.font = font;
        this.text = text;
        this.color = color;
        this.decoration = decoration;
    }

    public void setText(Component text) { this.text = text; setMessage(text); }
    public void setFont(Font font) { this.font = java.util.Objects.requireNonNull(font); }
    public void setTextColor(int color) { this.color = color; }
    public void setDecoration(Decoration decoration) { this.decoration = decoration; }
    public void setCentered(boolean centered) { this.centered = centered; }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int textColor = active ? color : OreUiRenderer.MUTED;
        if (decoration == Decoration.DIVIDER) {
            graphics.fill(getX(), getY() + height / 2, getX() + width, getY() + height / 2 + 1, 0xFF59595B);
            return;
        }
        if (decoration == Decoration.TAG || decoration == Decoration.BADGE || decoration == Decoration.STATUS) {
            int boxWidth = Math.min(width, font.width(text) + 8);
            graphics.fill(getX(), getY(), getX() + boxWidth, getY() + height, decoration == Decoration.STATUS ? 0xFF387E24 : OreUiRenderer.HEADER);
        }
        List<FormattedCharSequence> lines = font.split(text,
                Math.max(1, width - (decoration == Decoration.NONE ? 0 : 8)));
        int y = getY() + Math.max(0, (height - lines.size() * font.lineHeight) / 2);
        for (var line : lines) {
            if (centered) graphics.drawCenteredString(font, line,
                    getX() + width / 2, y, textColor);
            else graphics.drawString(font, line, getX() + 4, y, textColor, false);
            y += font.lineHeight;
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
