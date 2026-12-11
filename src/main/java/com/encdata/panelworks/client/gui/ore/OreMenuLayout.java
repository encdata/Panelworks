package com.encdata.panelworks.client.gui.ore;

import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.navigation.ScreenRectangle;

public final class OreMenuLayout implements OreResizableLayout, Renderable {
    public enum Region { HEADER, SIDEBAR, PREVIEW, BODY, FOOTER }

    private final OreGrid grid;
    private final Map<Region, LayoutElement> regions;
    private final int inset;

    OreMenuLayout(OreGrid grid, Map<Region, LayoutElement> regions, int inset) {
        this.grid = grid;
        this.regions = Map.copyOf(regions);
        this.inset = inset;
    }

    public OreGrid grid() { return grid; }
    public boolean has(Region region) { return regions.containsKey(region); }
    public LayoutElement element(Region region) {
        LayoutElement element = regions.get(region);
        if (element == null) throw new IllegalArgumentException("region is not part of this layout");
        return element;
    }
    public ScreenRectangle bounds(Region region) { return grid.cellBounds(element(region)); }
    public ScreenRectangle contentBounds(Region region) {
        ScreenRectangle bounds = bounds(region);
        int horizontal = Math.min(inset, bounds.width() / 2);
        int vertical = Math.min(inset, bounds.height() / 2);
        return new ScreenRectangle(bounds.left() + horizontal, bounds.top() + vertical,
                Math.max(0, bounds.width() - horizontal * 2), Math.max(0, bounds.height() - vertical * 2));
    }
    public void setSize(int width, int height) { grid.setSize(width, height); }
    public void setWidth(int width) { grid.setWidth(width); }
    public void setHeight(int height) { grid.setHeight(height); }
    @Override public void arrangeElements() { grid.arrangeElements(); }
    @Override public int getX() { return grid.getX(); }
    @Override public int getY() { return grid.getY(); }
    @Override public int getWidth() { return grid.getWidth(); }
    @Override public int getHeight() { return grid.getHeight(); }
    @Override public void setX(int x) { grid.setX(x); }
    @Override public void setY(int y) { grid.setY(y); }
    @Override public void visitChildren(Consumer<LayoutElement> visitor) { grid.visitChildren(visitor); }
    @Override public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        grid.render(graphics, mouseX, mouseY, partialTick);
    }
}
