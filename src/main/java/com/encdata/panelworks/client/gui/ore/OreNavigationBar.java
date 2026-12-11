package com.encdata.panelworks.client.gui.ore;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.IntConsumer;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.network.chat.Component;

public final class OreNavigationBar extends LinearLayout {
    private final List<OreButton> tabs = new ArrayList<>();
    private final IntConsumer onSelect;
    private int selected = -1;

    public OreNavigationBar(IntConsumer onSelect) {
        super(0, 0, Orientation.HORIZONTAL);
        this.onSelect = Objects.requireNonNull(onSelect);
    }

    public OreButton addTab(Component label) {
        int index = tabs.size();
        OreButton tab = new OreButton(0, 0, 80, 22, label, OreUiPalette.GENERAL,
                ignored -> select(index));
        tab.setStyle(OreButton.Style.NAVIGATION);
        tabs.add(tab);
        addChild(tab);
        if (selected < 0) select(0);
        return tab;
    }

    public void select(int index) {
        if (index < 0 || index >= tabs.size()) return;
        selected = index;
        for (int tab = 0; tab < tabs.size(); tab++) tabs.get(tab).setSelected(tab == index);
        onSelect.accept(index);
    }

    public int selectedIndex() { return selected; }
}
