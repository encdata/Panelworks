package com.encdata.panelworks.client.gui.ore;

import net.minecraft.client.gui.layouts.Layout;

public interface OreResizableLayout extends Layout {
    void setWidth(int width);
    void setHeight(int height);

    default void setSize(int width, int height) {
        setWidth(width);
        setHeight(height);
    }
}
