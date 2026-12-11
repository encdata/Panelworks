package com.encdata.panelworks.client.gui.ore;

import java.util.function.IntConsumer;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.network.chat.Component;

public final class OrePagination extends LinearLayout {
    private final OreButton previous;
    private final OreButton next;
    private final OreLabel counter;
    private final IntConsumer onPageChange;
    private int page;
    private int pageCount;

    public OrePagination(IntConsumer onPageChange) {
        super(0, 0, Orientation.HORIZONTAL);
        this.onPageChange = onPageChange;
        previous = new OreButton(0, 0, 24, 20, Component.empty(), OreUiPalette.GENERAL,
                ignored -> setPage(page - 1));
        previous.setIcon(OreIcons.CHEVRON_LEFT.texture(), true);
        next = new OreButton(0, 0, 24, 20, Component.empty(), OreUiPalette.GENERAL,
                ignored -> setPage(page + 1));
        next.setIcon(OreIcons.CHEVRON_RIGHT.texture(), true);
        counter = new OreLabel(0, 0, 48, 20, Component.empty(), OreUiRenderer.TEXT,
                OreLabel.Decoration.NONE);
        counter.setCentered(true);
        addChild(previous);
        addChild(counter);
        addChild(next);
    }

    public void setPageCount(int count) {
        pageCount = Math.max(0, count);
        setPage(Math.min(page, Math.max(0, pageCount - 1)));
    }

    public void setPage(int page) {
        int maximum = Math.max(0, pageCount - 1);
        int updated = Math.clamp(page, 0, maximum);
        boolean changed = updated != this.page;
        this.page = updated;
        previous.active = pageCount > 0 && this.page > 0;
        next.active = pageCount > 0 && this.page < maximum;
        counter.setText(Component.translatable("oreui.pagination.page", pageCount == 0 ? 0 : this.page + 1, pageCount));
        if (changed) onPageChange.accept(this.page);
    }

    public int page() { return page; }
}
