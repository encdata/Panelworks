package com.encdata.panelworks.client.gui.ore;

import java.util.function.IntConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class OreScrollbar extends AbstractWidget {
    public enum Axis { VERTICAL, HORIZONTAL }

    private final Axis axis;
    private final IntConsumer onScroll;
    private int contentSize;
    private int viewportSize;
    private int offset;
    private boolean dragging;
    private double dragStart;
    private int offsetStart;

    public OreScrollbar(int x, int y, int width, int height, Axis axis,
                        IntConsumer onScroll) {
        super(x, y, width, height, Component.empty());
        this.axis = axis;
        this.onScroll = onScroll;
    }

    public void setMetrics(int contentSize, int viewportSize, int offset) {
        this.contentSize = Math.max(0, contentSize);
        this.viewportSize = Math.max(0, viewportSize);
        setOffset(offset);
    }

    public int offset() { return offset; }

    public void setOffset(int offset) {
        int maximum = Math.max(0, contentSize - viewportSize);
        int next = Math.clamp(offset, 0, maximum);
        if (next == this.offset) return;
        this.offset = next;
        onScroll.accept(next);
    }

    private int trackLength() { return axis == Axis.VERTICAL ? height : width; }
    private int crossLength() { return axis == Axis.VERTICAL ? width : height; }
    private int thumbLength() {
        if (contentSize <= 0 || contentSize <= viewportSize) return trackLength();
        return Math.min(trackLength(), Math.max(12, trackLength() * viewportSize / contentSize));
    }
    private int thumbStart() {
        int travel = trackLength() - thumbLength();
        int maximum = Math.max(1, contentSize - viewportSize);
        return travel <= 0 ? 0 : (int) Math.round(travel * offset / (double) maximum);
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        double point = axis == Axis.VERTICAL ? mouseY - getY() : mouseX - getX();
        int thumbStart = thumbStart();
        if (point >= thumbStart && point < thumbStart + thumbLength()) {
            dragging = true;
            dragStart = point;
            offsetStart = offset;
        } else {
            setOffset(offset + (point < thumbStart ? -viewportSize : viewportSize));
        }
    }

    @Override
    protected void onDrag(double mouseX, double mouseY, double deltaX, double deltaY) {
        if (!dragging) return;
        double point = axis == Axis.VERTICAL ? mouseY - getY() : mouseX - getX();
        int travel = Math.max(1, trackLength() - thumbLength());
        int maximum = Math.max(0, contentSize - viewportSize);
        setOffset(offsetStart + (int) Math.round((point - dragStart) * maximum / travel));
    }

    @Override
    public void onRelease(double mouseX, double mouseY) { dragging = false; }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (!isMouseOver(mouseX, mouseY)) return false;
        double scroll = axis == Axis.VERTICAL ? vertical : horizontal;
        if (scroll == 0) return false;
        setOffset(offset - (int) Math.signum(scroll) * Math.max(1, viewportSize / 8));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!active || !visible || !isFocused()) return super.keyPressed(keyCode, scanCode, modifiers);
        if (keyCode == GLFW.GLFW_KEY_HOME) setOffset(0);
        else if (keyCode == GLFW.GLFW_KEY_END) setOffset(contentSize - viewportSize);
        else if (keyCode == GLFW.GLFW_KEY_PAGE_UP) setOffset(offset - viewportSize);
        else if (keyCode == GLFW.GLFW_KEY_PAGE_DOWN) setOffset(offset + viewportSize);
        else if ((axis == Axis.VERTICAL && keyCode == GLFW.GLFW_KEY_UP)
                || (axis == Axis.HORIZONTAL && keyCode == GLFW.GLFW_KEY_LEFT)) {
            setOffset(offset - Math.max(1, viewportSize / 8));
        } else if ((axis == Axis.VERTICAL && keyCode == GLFW.GLFW_KEY_DOWN)
                || (axis == Axis.HORIZONTAL && keyCode == GLFW.GLFW_KEY_RIGHT)) {
            setOffset(offset + Math.max(1, viewportSize / 8));
        } else return super.keyPressed(keyCode, scanCode, modifiers);
        return true;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        boolean vertical = axis == Axis.VERTICAL;
        graphics.fill(getX(), getY(), getX() + width, getY() + height, OreUiRenderer.RECESSED);
        if (contentSize <= viewportSize) {
            if (isFocused() && active) OreUiRenderer.focus(graphics, getX(), getY(), width, height);
            return;
        }
        int start = thumbStart();
        int size = thumbLength();
        int x = vertical ? getX() + 1 : getX() + start;
        int y = vertical ? getY() + start : getY() + 1;
        int thumbWidth = vertical ? Math.max(1, width - 2) : size;
        int thumbHeight = vertical ? size : Math.max(1, height - 2);
        OreUiRenderer.surface(graphics, x, y, thumbWidth, thumbHeight,
                isHovered() || dragging ? 0xFFB1B2B6 : 0xFF8C8D90,
                0xFFE3E3E5, 0xFF59595B);
        if (isFocused() && active) OreUiRenderer.focus(graphics, getX(), getY(), width, height);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
