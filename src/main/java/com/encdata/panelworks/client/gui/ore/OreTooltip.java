package com.encdata.panelworks.client.gui.ore;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.network.chat.Component;

public final class OreTooltip {
    public enum Side { TOP, BOTTOM, LEFT, RIGHT }

    private OreTooltip() {}

    public static void draw(GuiGraphics graphics, Font font, List<Component> lines,
                            int anchorX, int anchorY, Side side, int maxWidth) {
        if (lines.isEmpty()) return;
        int lineWidth = Math.max(1, maxWidth - 12);
        List<FormattedCharSequence> wrapped = lines.stream()
                .flatMap(line -> font.split(line, lineWidth).stream()).toList();
        drawWrapped(graphics, font, wrapped, anchorX, anchorY, side, maxWidth);
    }

    private static void drawWrapped(GuiGraphics graphics, Font font, List<FormattedCharSequence> lines,
                                    int anchorX, int anchorY, Side side, int maxWidth) {
        maxWidth = Math.max(1, maxWidth);
        int contentWidth = lines.stream().mapToInt(font::width).max().orElse(0);
        int width = Math.min(maxWidth, contentWidth) + 10;
        int height = lines.size() * (font.lineHeight + 1) + 8;
        int x = side == Side.LEFT ? anchorX - width - 7
                : side == Side.RIGHT ? anchorX + 7 : anchorX - width / 2;
        int y = side == Side.TOP ? anchorY - height - 7
                : side == Side.BOTTOM ? anchorY + 7 : anchorY - height / 2;
        x = Math.clamp(x, 2, Math.max(2, graphics.guiWidth() - width - 2));
        y = Math.clamp(y, 2, Math.max(2, graphics.guiHeight() - height - 2));
        graphics.fill(x, y, x + width, y + height, OreUiRenderer.BACKGROUND);
        graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, OreUiRenderer.HEADER);
        int lineY = y + 4;
        for (FormattedCharSequence line : lines) {
            graphics.enableScissor(x + 4, lineY, x + width - 4, lineY + font.lineHeight);
            graphics.drawString(font, line, x + 5, lineY, OreUiRenderer.TEXT, false);
            graphics.disableScissor();
            lineY += font.lineHeight + 1;
        }
    }
}
