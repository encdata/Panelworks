package com.encdata.panelworks.client.gui.ore;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.navigation.ScreenRectangle;

public final class OreGrid implements OreResizableLayout, Renderable {
    public enum Alignment { START, CENTER, END, STRETCH }
    public enum Overflow { CLIP, VISIBLE }
    public enum TrackType { FIXED, CONTENT, FLEX }

    public record Insets(int left, int top, int right, int bottom) {
        public static final Insets ZERO = new Insets(0, 0, 0, 0);

        public Insets {
            if (left < 0 || top < 0 || right < 0 || bottom < 0) {
                throw new IllegalArgumentException("insets must be nonnegative");
            }
        }

        public static Insets all(int value) { return new Insets(value, value, value, value); }
        int width() { return Math.addExact(left, right); }
        int height() { return Math.addExact(top, bottom); }
    }

    public record Track(TrackType type, int minimum, int maximum, double weight) {
        public Track {
            Objects.requireNonNull(type);
            limits(minimum, maximum);
            if (!Double.isFinite(weight) || weight <= 0) throw new IllegalArgumentException("weight must be positive");
            if (type == TrackType.FIXED && minimum != maximum) throw new IllegalArgumentException("fixed track needs one size");
        }

        public static Track fixed(int pixels) { return new Track(TrackType.FIXED, pixels, pixels, 1); }
        public static Track content() { return content(0, Integer.MAX_VALUE); }
        public static Track content(int minimum, int maximum) { return new Track(TrackType.CONTENT, minimum, maximum, 1); }
        public static Track flex(double weight) { return flex(weight, 0, Integer.MAX_VALUE); }
        public static Track flex(double weight, int minimum, int maximum) {
            return new Track(TrackType.FLEX, minimum, maximum, weight);
        }
    }

    public record Cell(int minimumWidth, int maximumWidth, int minimumHeight, int maximumHeight,
                       Insets padding, Insets margin, Alignment horizontal, Alignment vertical, Overflow overflow) {
        public static final Cell DEFAULT = new Cell(0, Integer.MAX_VALUE, 0, Integer.MAX_VALUE,
                Insets.ZERO, Insets.ZERO, Alignment.STRETCH, Alignment.START, Overflow.CLIP);

        public Cell {
            limits(minimumWidth, maximumWidth);
            limits(minimumHeight, maximumHeight);
            Objects.requireNonNull(padding);
            Objects.requireNonNull(margin);
            Objects.requireNonNull(horizontal);
            Objects.requireNonNull(vertical);
            Objects.requireNonNull(overflow);
        }

        public Cell width(int min, int max) { return new Cell(min, max, minimumHeight, maximumHeight, padding, margin, horizontal, vertical, overflow); }
        public Cell height(int min, int max) { return new Cell(minimumWidth, maximumWidth, min, max, padding, margin, horizontal, vertical, overflow); }
        public Cell padding(int pixels) { return padding(Insets.all(pixels)); }
        public Cell padding(Insets value) { return new Cell(minimumWidth, maximumWidth, minimumHeight, maximumHeight, value, margin, horizontal, vertical, overflow); }
        public Cell margin(int pixels) { return new Cell(minimumWidth, maximumWidth, minimumHeight, maximumHeight, padding, Insets.all(pixels), horizontal, vertical, overflow); }
        public Cell align(Alignment x, Alignment y) { return new Cell(minimumWidth, maximumWidth, minimumHeight, maximumHeight, padding, margin, x, y, overflow); }
        public Cell overflow(Overflow value) { return new Cell(minimumWidth, maximumWidth, minimumHeight, maximumHeight, padding, margin, horizontal, vertical, value); }
    }

    private static final class Placement {
        final LayoutElement child;
        final int row, column, rows, columns;
        final Cell cell;
        ScreenRectangle bounds = new ScreenRectangle(0, 0, 0, 0);

        Placement(LayoutElement child, int row, int column, int rows, int columns, Cell cell) {
            this.child = child;
            this.row = row;
            this.column = column;
            this.rows = rows;
            this.columns = columns;
            this.cell = cell;
        }
    }

    private final Track[] rowTracks;
    private final Track[] columnTracks;
    private final List<Placement> placements = new ArrayList<>();
    private Insets padding = Insets.ZERO;
    private int columnGap;
    private int rowGap;
    private int x;
    private int y;
    private int requestedWidth = -1;
    private int requestedHeight = -1;
    private int contentWidth;
    private int contentHeight;

    public OreGrid(int rows, int columns) {
        if (rows < 1 || columns < 1) throw new IllegalArgumentException("grid dimensions must be positive");
        rowTracks = new Track[rows];
        columnTracks = new Track[columns];
        Arrays.fill(rowTracks, Track.content());
        Arrays.fill(columnTracks, Track.flex(1));
    }

    public OreGrid row(int index, Track track) { rowTracks[index] = Objects.requireNonNull(track); return this; }
    public OreGrid column(int index, Track track) { columnTracks[index] = Objects.requireNonNull(track); return this; }
    public OreGrid gap(int pixels) { return gaps(pixels, pixels); }
    public OreGrid gaps(int horizontal, int vertical) {
        if (horizontal < 0 || vertical < 0) throw new IllegalArgumentException("gaps must be nonnegative");
        columnGap = horizontal;
        rowGap = vertical;
        return this;
    }
    public OreGrid padding(int pixels) { return padding(Insets.all(pixels)); }
    public OreGrid padding(Insets value) { padding = Objects.requireNonNull(value); return this; }

    public <T extends LayoutElement> T add(T child, int row, int column) {
        return add(child, row, column, 1, 1, Cell.DEFAULT);
    }

    public <T extends LayoutElement> T add(T child, int row, int column, Cell cell) {
        return add(child, row, column, 1, 1, cell);
    }

    public <T extends LayoutElement> T add(T child, int row, int column, int rowSpan, int columnSpan, Cell cell) {
        Objects.requireNonNull(child);
        Objects.requireNonNull(cell);
        if (hasCycle(child, this)) throw new IllegalArgumentException("grid layout cycle");
        if (row < 0 || column < 0 || rowSpan < 1 || columnSpan < 1
                || rowSpan > rowTracks.length - row || columnSpan > columnTracks.length - column) {
            throw new IllegalArgumentException("placement exceeds grid bounds");
        }
        IdentityHashMap<AbstractWidget, Boolean> owned = widgets(child);
        for (Placement placement : placements) {
            if (placement.child == child) throw new IllegalArgumentException("child already belongs to this grid");
            boolean rowOverlap = row < placement.row + placement.rows && row + rowSpan > placement.row;
            boolean columnOverlap = column < placement.column + placement.columns && column + columnSpan > placement.column;
            if (rowOverlap && columnOverlap) throw new IllegalArgumentException("grid placements overlap");
            placement.child.visitWidgets(widget -> {
                if (owned.containsKey(widget)) throw new IllegalArgumentException("widget already has a grid owner");
            });
        }
        placements.add(new Placement(child, row, column, rowSpan, columnSpan, cell));
        placements.sort(Comparator.comparingInt((Placement p) -> p.row).thenComparingInt(p -> p.column));
        return child;
    }

    public void setWidth(int width) { requestedWidth = nonnegative(width); arrangeElements(); }
    public void setHeight(int height) { requestedHeight = nonnegative(height); arrangeElements(); }
    public void setSize(int width, int height) {
        requestedWidth = nonnegative(width);
        requestedHeight = nonnegative(height);
        arrangeElements();
    }
    public void fitContent() { requestedWidth = requestedHeight = -1; arrangeElements(); }
    public int getContentWidth() { return contentWidth; }
    public int getContentHeight() { return contentHeight; }
    public ScreenRectangle cellBounds(LayoutElement child) { return placement(child).bounds; }

    @Override
    public void arrangeElements() {
        int[] widths = measure(columnTracks, true);
        for (Placement p : placements) {
            int free = Math.max(0, span(widths, p.column, p.columns, columnGap) - horizontalInsets(p.cell));
            int desired = p.cell.horizontal == Alignment.STRETCH ? free : p.child.getWidth();
            setWidth(p.child, Math.clamp(desired, p.cell.minimumWidth, p.cell.maximumWidth));
        }
        int[] heights = measure(rowTracks, false);
        contentWidth = Math.addExact(total(widths, columnGap), padding.width());
        contentHeight = Math.addExact(total(heights, rowGap), padding.height());
        for (Placement p : placements) {
            int cellX = x + padding.left + offset(widths, p.column, columnGap);
            int cellY = y + padding.top + offset(heights, p.row, rowGap);
            int cellWidth = span(widths, p.column, p.columns, columnGap);
            int cellHeight = span(heights, p.row, p.rows, rowGap);
            p.bounds = new ScreenRectangle(cellX, cellY, cellWidth, cellHeight);
            int innerWidth = Math.max(0, cellWidth - horizontalInsets(p.cell));
            int innerHeight = Math.max(0, cellHeight - verticalInsets(p.cell));
            int desiredWidth = p.cell.horizontal == Alignment.STRETCH ? innerWidth : p.child.getWidth();
            int desiredHeight = p.cell.vertical == Alignment.STRETCH ? innerHeight : p.child.getHeight();
            setWidth(p.child, Math.clamp(desiredWidth, p.cell.minimumWidth, p.cell.maximumWidth));
            setHeight(p.child, Math.clamp(desiredHeight, p.cell.minimumHeight, p.cell.maximumHeight));
            p.child.setPosition(cellX + p.cell.margin.left + p.cell.padding.left
                            + aligned(innerWidth - p.child.getWidth(), p.cell.horizontal),
                    cellY + p.cell.margin.top + p.cell.padding.top
                            + aligned(innerHeight - p.child.getHeight(), p.cell.vertical));
        }
    }

    private int[] measure(Track[] tracks, boolean horizontal) {
        int[] sizes = new int[tracks.length];
        for (int index = 0; index < tracks.length; index++) sizes[index] = tracks[index].minimum;
        int gap = horizontal ? columnGap : rowGap;
        List<Placement> ordered = new ArrayList<>(placements);
        ordered.sort(Comparator.comparingInt(placement -> horizontal ? placement.columns : placement.rows));
        for (Placement p : ordered) {
            int start = horizontal ? p.column : p.row;
            int count = horizontal ? p.columns : p.rows;
            boolean contentTrack = false;
            for (int i = start; i < start + count; i++) contentTrack |= tracks[i].type == TrackType.CONTENT;
            int limit = horizontal ? requestedWidth : requestedHeight;
            int desired = horizontal ? p.child.getWidth() : p.child.getHeight();
            int minimum = horizontal ? p.cell.minimumWidth : p.cell.minimumHeight;
            int maximum = horizontal ? p.cell.maximumWidth : p.cell.maximumHeight;
            int insets = horizontal ? horizontalInsets(p.cell) : verticalInsets(p.cell);
            int demand = Math.addExact(contentTrack || limit < 0 ? Math.clamp(desired, minimum, maximum) : minimum,
                    insets);
            allocate(sizes, tracks, start, count,
                    Math.max(0, demand - span(sizes, start, count, gap)), false);
        }
        int limit = horizontal ? requestedWidth : requestedHeight;
        if (limit >= 0) {
            int available = Math.max(0, limit - (horizontal ? padding.width() : padding.height()));
            allocate(sizes, tracks, 0, tracks.length, Math.max(0, available - total(sizes, gap)), true);
        }
        return sizes;
    }

    private static void allocate(int[] sizes, Track[] tracks, int start, int count, int amount, boolean flexOnly) {
        while (amount > 0) {
            double weightTotal = 0;
            for (int index = start; index < start + count; index++) {
                if (canGrow(tracks[index], sizes[index], flexOnly)) {
                    weightTotal += weight(tracks[index], flexOnly);
                }
            }
            if (weightTotal == 0) return;

            int budget = amount;
            boolean capped = false;
            for (int index = start; index < start + count; index++) {
                Track track = tracks[index];
                if (!canGrow(track, sizes[index], flexOnly)) continue;
                double ideal = budget * weight(track, flexOnly) / weightTotal;
                int remainingCapacity = track.maximum - sizes[index];
                if (ideal >= remainingCapacity) {
                    sizes[index] += remainingCapacity;
                    amount -= remainingCapacity;
                    capped = true;
                }
            }
            if (capped) continue;

            double[] fractions = new double[tracks.length];
            boolean[] roundedUp = new boolean[tracks.length];
            int assigned = 0;
            for (int index = start; index < start + count; index++) {
                Track track = tracks[index];
                if (!canGrow(track, sizes[index], flexOnly)) continue;
                double ideal = budget * weight(track, flexOnly) / weightTotal;
                int whole = (int) ideal;
                sizes[index] += whole;
                assigned += whole;
                fractions[index] = ideal - whole;
            }
            amount -= assigned;
            while (amount > 0) {
                int best = -1;
                for (int index = start; index < start + count; index++) {
                    if (roundedUp[index] || !canGrow(tracks[index], sizes[index], flexOnly)) continue;
                    if (best < 0 || fractions[index] > fractions[best]) best = index;
                }
                if (best < 0) break;
                sizes[best]++;
                roundedUp[best] = true;
                amount--;
            }
        }
    }

    private static double weight(Track track, boolean flexOnly) {
        return flexOnly ? track.weight : 1;
    }

    private static boolean canGrow(Track track, int size, boolean flexOnly) {
        return size < track.maximum && track.type != TrackType.FIXED && (!flexOnly || track.type == TrackType.FLEX);
    }

    public boolean acceptsInput(AbstractWidget widget, double mouseX, double mouseY) {
        for (Placement p : placements) {
            boolean[] owns = {false};
            p.child.visitWidgets(candidate -> owns[0] |= candidate == widget);
            if (!owns[0]) continue;
            if (p.cell.overflow == Overflow.CLIP && !contains(p.bounds, mouseX, mouseY)) return false;
            return nestedAccepts(p.child, widget, mouseX, mouseY);
        }
        return false;
    }

    public boolean scrollAt(double mouseX, double mouseY, double amount) {
        for (Placement placement : placements) {
            if (!contains(placement.bounds, mouseX, mouseY)) continue;
            if (placement.child instanceof OreScrollPanel panel && panel.scroll(mouseX, mouseY, amount)) return true;
            if (placement.child instanceof OreGrid grid && grid.scrollAt(mouseX, mouseY, amount)) return true;
            if (placement.child instanceof Layout nested) {
                boolean[] scrolled = {false};
                nested.visitChildren(child -> {
                    if (child instanceof OreScrollPanel panel) scrolled[0] |= panel.scroll(mouseX, mouseY, amount);
                    else if (child instanceof OreGrid grid) scrolled[0] |= grid.scrollAt(mouseX, mouseY, amount);
                });
                if (scrolled[0]) return true;
            }
        }
        return false;
    }

    private static boolean nestedAccepts(LayoutElement element, AbstractWidget widget, double x, double y) {
        if (element instanceof OreScrollPanel panel) return panel.acceptsInput(widget, x, y);
        if (element instanceof OreGrid grid) return grid.acceptsInput(widget, x, y);
        if (element instanceof Layout layout) {
            boolean[] found = {false};
            layout.visitChildren(child -> found[0] |= nestedAccepts(child, widget, x, y));
            return found[0];
        }
        boolean[] found = {false};
        element.visitWidgets(candidate -> found[0] |= candidate == widget);
        return found[0];
    }

    public static boolean contains(ScreenRectangle bounds, double x, double y) {
        return x >= bounds.left() && y >= bounds.top() && x < bounds.right() && y < bounds.bottom();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        for (Placement p : placements) {
            boolean clip = p.cell.overflow == Overflow.CLIP;
            if (clip) graphics.enableScissor(p.bounds.left(), p.bounds.top(), p.bounds.right(), p.bounds.bottom());
            boolean inside = !clip || contains(p.bounds, mouseX, mouseY);
            try {
                renderChild(p.child, graphics, inside ? mouseX : Integer.MIN_VALUE,
                        inside ? mouseY : Integer.MIN_VALUE, partialTick);
            } finally {
                if (clip) graphics.disableScissor();
            }
        }
        renderFocusOutlines(graphics);
    }

    static void renderChild(LayoutElement child, GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (child instanceof OreScrollPanel panel) {
            panel.render(graphics, mouseX, mouseY, partialTick);
        } else if (child instanceof OreGrid grid) {
            grid.render(graphics, mouseX, mouseY, partialTick);
        } else {
            if (child instanceof Renderable renderable) renderable.render(graphics, mouseX, mouseY, partialTick);
            if (child instanceof Layout layout) layout.visitChildren(nested -> renderChild(nested, graphics, mouseX, mouseY, partialTick));
            else if (!(child instanceof AbstractWidget)) child.visitWidgets(widget -> widget.render(graphics, mouseX, mouseY, partialTick));
        }
    }

    private void renderFocusOutlines(GuiGraphics graphics) {
        for (Placement p : placements) {
            boolean clip = p.cell.overflow == Overflow.CLIP;
            if (clip) graphics.enableScissor(p.bounds.left(), p.bounds.top(), p.bounds.right(), p.bounds.bottom());
            try {
                if (p.child instanceof OreGrid nested) nested.renderFocusOutlines(graphics);
                else p.child.visitWidgets(widget -> {
                    if (widget.isFocused()) {
                        OreUiRenderer.focus(graphics, widget.getX(), widget.getY(), widget.getWidth(), widget.getHeight());
                    }
                });
            } finally {
                if (clip) graphics.disableScissor();
            }
        }
    }

    private Placement placement(LayoutElement child) {
        return placements.stream().filter(p -> p.child == child).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("child is not in this grid"));
    }

    private static IdentityHashMap<AbstractWidget, Boolean> widgets(LayoutElement child) {
        IdentityHashMap<AbstractWidget, Boolean> owned = new IdentityHashMap<>();
        child.visitWidgets(widget -> owned.put(widget, Boolean.TRUE));
        return owned;
    }

    private static boolean hasCycle(LayoutElement child, LayoutElement target) {
        if (child == target) return true;
        if (!(child instanceof Layout layout)) return false;
        boolean[] cycle = {false};
        layout.visitChildren(nested -> cycle[0] |= hasCycle(nested, target));
        return cycle[0];
    }

    private static int horizontalInsets(Cell cell) { return Math.addExact(cell.padding.width(), cell.margin.width()); }
    private static int verticalInsets(Cell cell) { return Math.addExact(cell.padding.height(), cell.margin.height()); }
    private static int aligned(int extra, Alignment alignment) {
        return alignment == Alignment.END ? extra : alignment == Alignment.CENTER ? Math.floorDiv(extra, 2) : 0;
    }
    private static int total(int[] values, int gap) { return span(values, 0, values.length, gap); }
    private static int span(int[] values, int start, int count, int gap) {
        int result = Math.multiplyExact(Math.max(0, count - 1), gap);
        for (int i = start; i < start + count; i++) result = Math.addExact(result, values[i]);
        return result;
    }
    private static int offset(int[] values, int index, int gap) {
        return index == 0 ? 0 : Math.addExact(span(values, 0, index, gap), gap);
    }
    private static int nonnegative(int value) {
        if (value < 0) throw new IllegalArgumentException("size must be nonnegative");
        return value;
    }
    private static void limits(int min, int max) {
        if (min < 0 || max < min) throw new IllegalArgumentException("invalid limits");
    }

    private static void setWidth(LayoutElement element, int width) {
        if (element instanceof AbstractWidget widget) widget.setWidth(width);
        else if (element instanceof OreResizableLayout layout) layout.setWidth(width);
        else if (element instanceof Layout layout) layout.arrangeElements();
    }

    private static void setHeight(LayoutElement element, int height) {
        if (element instanceof AbstractWidget widget) widget.setHeight(height);
        else if (element instanceof OreResizableLayout layout) layout.setHeight(height);
        else if (element instanceof Layout layout) layout.arrangeElements();
    }

    @Override public int getX() { return x; }
    @Override public int getY() { return y; }
    @Override public int getWidth() { return requestedWidth < 0 ? contentWidth : requestedWidth; }
    @Override public int getHeight() { return requestedHeight < 0 ? contentHeight : requestedHeight; }
    @Override public void setX(int x) { translate(x - this.x, 0); this.x = x; }
    @Override public void setY(int y) { translate(0, y - this.y); this.y = y; }

    private void translate(int dx, int dy) {
        for (Placement p : placements) {
            p.child.setPosition(p.child.getX() + dx, p.child.getY() + dy);
            p.bounds = new ScreenRectangle(p.bounds.left() + dx, p.bounds.top() + dy, p.bounds.width(), p.bounds.height());
        }
    }

    @Override public void visitChildren(Consumer<LayoutElement> visitor) { placements.forEach(p -> visitor.accept(p.child)); }
}
