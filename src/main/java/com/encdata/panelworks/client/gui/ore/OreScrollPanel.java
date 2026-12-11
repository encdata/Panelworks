package com.encdata.panelworks.client.gui.ore;

import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.navigation.ScreenRectangle;

public final class OreScrollPanel implements OreResizableLayout, Renderable {
    private final LayoutElement content;
    private final OreScrollbar scrollbar = new OreScrollbar(0, 0, 6, 20, OreScrollbar.Axis.VERTICAL,
            value -> {
                offset = value;
                placeContent();
            });
    private int x;
    private int y;
    private int width;
    private int height;
    private int contentHeight;
    private int offset;

    public OreScrollPanel(LayoutElement content) {
        this.content = Objects.requireNonNull(content);
        width = content.getWidth();
        height = content.getHeight();
        arrangeElements();
    }

    public LayoutElement content() { return content; }
    public boolean scroll(double mouseX, double mouseY, double amount) {
        ScreenRectangle viewport = viewport();
        if (!OreGrid.contains(viewport, mouseX, mouseY) || !scrollbar.visible) return false;
        scrollbar.setOffset(offset - (int) Math.round(amount * 24));
        return true;
    }

    public boolean acceptsInput(AbstractWidget widget, double mouseX, double mouseY) {
        if (widget == scrollbar) return scrollbar.visible && scrollbar.isMouseOver(mouseX, mouseY);
        if (!OreGrid.contains(viewport(), mouseX, mouseY)) return false;
        if (content instanceof OreGrid grid) return grid.acceptsInput(widget, mouseX, mouseY);
        boolean[] found = {false};
        content.visitWidgets(candidate -> found[0] |= candidate == widget);
        return found[0];
    }

    @Override
    public void arrangeElements() {
        int viewportWidth = Math.max(1, width - 8);
        if (content instanceof OreGrid grid) {
            grid.fitContent();
            grid.setWidth(viewportWidth);
            contentHeight = grid.getContentHeight();
        } else {
            resize(content, viewportWidth, content.getHeight());
            contentHeight = content.getHeight();
        }
        offset = Math.clamp(offset, 0, Math.max(0, contentHeight - height));
        scrollbar.setPosition(x + width - 6, y);
        scrollbar.setHeight(height);
        scrollbar.setMetrics(contentHeight, height, offset);
        scrollbar.visible = contentHeight > height;
        placeContent();
    }

    private void placeContent() {
        int centerOffset = content instanceof OreGrid grid
                ? Math.max(0, (viewport().width() - grid.getContentWidth()) / 2) : 0;
        content.setPosition(x + centerOffset, y - offset);
    }

    private ScreenRectangle viewport() { return new ScreenRectangle(x, y, Math.max(1, width - 8), height); }

    private static void resize(LayoutElement element, int width, int height) {
        if (element instanceof OreResizableLayout layout) layout.setSize(width, height);
        else if (element instanceof AbstractWidget widget) {
            widget.setWidth(width);
            widget.setHeight(height);
        }
    }

    @Override
    public void visitChildren(Consumer<LayoutElement> visitor) {
        visitor.accept(content);
        visitor.accept(scrollbar);
    }

    @Override
    public void visitWidgets(Consumer<AbstractWidget> visitor) {
        content.visitWidgets(visitor);
        visitor.accept(scrollbar);
    }

    @Override public int getX() { return x; }
    @Override public int getY() { return y; }
    @Override public int getWidth() { return width; }
    @Override public int getHeight() { return height; }
    @Override public void setX(int x) { this.x = x; arrangeElements(); }
    @Override public void setY(int y) { this.y = y; arrangeElements(); }
    @Override public void setWidth(int width) { this.width = Math.max(0, width); arrangeElements(); }
    @Override public void setHeight(int height) { this.height = Math.max(0, height); arrangeElements(); }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ScreenRectangle viewport = viewport();
        graphics.enableScissor(viewport.left(), viewport.top(), viewport.right(), viewport.bottom());
        try {
            if (content instanceof OreGrid grid) grid.render(graphics,
                    OreGrid.contains(viewport, mouseX, mouseY) ? mouseX : Integer.MIN_VALUE,
                    OreGrid.contains(viewport, mouseX, mouseY) ? mouseY : Integer.MIN_VALUE, partialTick);
            else if (content instanceof Renderable renderable) renderable.render(graphics, mouseX, mouseY, partialTick);
            else content.visitWidgets(widget -> widget.render(graphics, mouseX, mouseY, partialTick));
        } finally {
            graphics.disableScissor();
        }
        if (scrollbar.visible) scrollbar.render(graphics, mouseX, mouseY, partialTick);
    }
}
