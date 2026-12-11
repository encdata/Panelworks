package com.encdata.panelworks.client.gui.ore;

import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.navigation.ScreenRectangle;

public final class OreMenuLayouts {
    public enum Preset { SETTINGS, SIMPLE, SPLIT, MODAL, ANCHORED }

    public record Options(OreGrid.Insets padding, int gap, int headerHeight, int footerHeight,
                          int sidebarWidth, int minimumBodyWidth, int cellPadding) {
        public static final Options DEFAULT = new Options(OreGrid.Insets.all(12), 8, 26, 34, 112, 64, 2);

        public Options {
            Objects.requireNonNull(padding);
            if (gap < 0 || headerHeight < 0 || footerHeight < 0 || sidebarWidth < 0
                    || minimumBodyWidth < 0 || cellPadding < 0) {
                throw new IllegalArgumentException("menu measurements must be nonnegative");
            }
        }

        public Options padding(int pixels) { return new Options(OreGrid.Insets.all(pixels), gap, headerHeight, footerHeight, sidebarWidth, minimumBodyWidth, cellPadding); }
        public Options gap(int pixels) { return new Options(padding, pixels, headerHeight, footerHeight, sidebarWidth, minimumBodyWidth, cellPadding); }
        public Options headerHeight(int pixels) { return new Options(padding, gap, pixels, footerHeight, sidebarWidth, minimumBodyWidth, cellPadding); }
        public Options footerHeight(int pixels) { return new Options(padding, gap, headerHeight, pixels, sidebarWidth, minimumBodyWidth, cellPadding); }
        public Options sidebarWidth(int pixels) { return new Options(padding, gap, headerHeight, footerHeight, pixels, minimumBodyWidth, cellPadding); }
        public Options cellPadding(int pixels) { return new Options(padding, gap, headerHeight, footerHeight, sidebarWidth, minimumBodyWidth, pixels); }
    }

    private OreMenuLayouts() {}

    public static OreMenuLayout simple(LayoutElement header, LayoutElement body, LayoutElement footer) {
        return simple(header, body, footer, Options.DEFAULT);
    }
    public static OreMenuLayout simple(LayoutElement header, LayoutElement body, LayoutElement footer, Options options) {
        return compose(Preset.SIMPLE, header, null, body, footer, options);
    }
    public static OreMenuLayout settings(LayoutElement header, LayoutElement sidebar, LayoutElement body, LayoutElement footer) {
        return settings(header, sidebar, body, footer, Options.DEFAULT);
    }
    public static OreMenuLayout settings(LayoutElement header, LayoutElement sidebar, LayoutElement body,
                                         LayoutElement footer, Options options) {
        return compose(Preset.SETTINGS, header, sidebar, body, footer, options);
    }
    public static OreMenuLayout split(LayoutElement header, LayoutElement preview, LayoutElement body, LayoutElement footer) {
        return split(header, preview, body, footer, Options.DEFAULT);
    }
    public static OreMenuLayout split(LayoutElement header, LayoutElement preview, LayoutElement body,
                                      LayoutElement footer, Options options) {
        return compose(Preset.SPLIT, header, preview, body, footer, options);
    }
    public static OreMenuLayout modal(LayoutElement header, LayoutElement body, LayoutElement footer) {
        return modal(header, body, footer, Options.DEFAULT.padding(8).gap(4).headerHeight(20));
    }
    public static OreMenuLayout modal(LayoutElement header, LayoutElement body, LayoutElement footer, Options options) {
        return compose(Preset.MODAL, header, null, body, footer, options);
    }
    public static OreMenuLayout anchored(LayoutElement body) {
        return anchored(body, Options.DEFAULT.padding(2).gap(0));
    }
    public static OreMenuLayout anchored(LayoutElement body, Options options) {
        return compose(Preset.ANCHORED, null, null, body, null, options);
    }

    public static ScreenRectangle anchoredBounds(ScreenRectangle trigger, int screenWidth, int screenHeight,
                                                 int preferredWidth, int preferredHeight) {
        Objects.requireNonNull(trigger);
        int width = Math.clamp(preferredWidth, 1, Math.max(1, screenWidth - 16));
        int below = Math.max(1, screenHeight - trigger.bottom() - 8);
        int above = Math.max(1, trigger.top() - 8);
        boolean placeAbove = below < Math.min(preferredHeight, 74) && above > below;
        int height = Math.clamp(preferredHeight, 1, placeAbove ? above : below);
        int left = Math.clamp(trigger.left(), 8, Math.max(8, screenWidth - width - 8));
        int top = placeAbove ? trigger.top() - height : trigger.bottom() + 2;
        top = Math.clamp(top, 8, Math.max(8, screenHeight - height - 8));
        return new ScreenRectangle(left, top, width, height);
    }

    private static OreMenuLayout compose(Preset preset, LayoutElement header, LayoutElement side,
                                         LayoutElement body, LayoutElement footer, Options options) {
        Objects.requireNonNull(body);
        Objects.requireNonNull(options);
        boolean split = preset == Preset.SETTINGS || preset == Preset.SPLIT;
        boolean anchored = preset == Preset.ANCHORED;
        OreGrid.Insets panelPadding = anchored ? options.padding
                : new OreGrid.Insets(options.padding.left(), 0, options.padding.right(), options.padding.bottom());
        OreGrid grid = new OreGrid(anchored ? 1 : 3, split ? 2 : 1)
                .gaps(options.gap, options.gap).padding(panelPadding);
        OreGrid.Cell cell = OreGrid.Cell.DEFAULT.padding(options.cellPadding)
                .align(OreGrid.Alignment.STRETCH, OreGrid.Alignment.STRETCH);
        Map<OreMenuLayout.Region, LayoutElement> regions = new EnumMap<>(OreMenuLayout.Region.class);
        if (anchored) {
            grid.row(0, OreGrid.Track.flex(1));
            grid.add(body, 0, 0, cell);
            regions.put(OreMenuLayout.Region.BODY, body);
        } else {
            Objects.requireNonNull(header);
            Objects.requireNonNull(footer);
            grid.row(0, OreGrid.Track.fixed(options.headerHeight))
                    .row(1, OreGrid.Track.flex(1)).row(2, OreGrid.Track.fixed(options.footerHeight));
            grid.column(split ? 1 : 0, OreGrid.Track.flex(1, options.minimumBodyWidth, Integer.MAX_VALUE));
            grid.add(header, 0, 0, 1, split ? 2 : 1, cell);
            grid.add(body, 1, split ? 1 : 0, cell);
            grid.add(footer, 2, 0, 1, split ? 2 : 1, cell);
            regions.put(OreMenuLayout.Region.HEADER, header);
            regions.put(OreMenuLayout.Region.BODY, body);
            regions.put(OreMenuLayout.Region.FOOTER, footer);
            if (split) {
                Objects.requireNonNull(side);
                if (preset == Preset.SETTINGS) grid.column(0, OreGrid.Track.fixed(options.sidebarWidth));
                else {
                    grid.column(0, OreGrid.Track.flex(1, options.minimumBodyWidth, Integer.MAX_VALUE));
                    grid.column(1, OreGrid.Track.flex(2, options.minimumBodyWidth, Integer.MAX_VALUE));
                }
                grid.add(side, 1, 0, cell);
                regions.put(preset == Preset.SETTINGS ? OreMenuLayout.Region.SIDEBAR : OreMenuLayout.Region.PREVIEW, side);
            }
        }
        return new OreMenuLayout(grid, regions, options.cellPadding);
    }
}
