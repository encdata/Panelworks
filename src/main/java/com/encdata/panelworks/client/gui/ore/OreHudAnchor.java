package com.encdata.panelworks.client.gui.ore;

public enum OreHudAnchor {
    TOP_LEFT, TOP_CENTER, TOP_RIGHT, CENTER_LEFT, CENTER, CENTER_RIGHT,
    BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT;

    public int x(int screenWidth, int layerWidth, int inset, int offset) {
        int base = switch (this) {
            case TOP_LEFT, CENTER_LEFT, BOTTOM_LEFT -> inset;
            case TOP_CENTER, CENTER, BOTTOM_CENTER -> (screenWidth - layerWidth) / 2;
            case TOP_RIGHT, CENTER_RIGHT, BOTTOM_RIGHT -> screenWidth - layerWidth - inset;
        };
        return base + offset;
    }

    public int y(int screenHeight, int layerHeight, int inset, int offset) {
        int base = switch (this) {
            case TOP_LEFT, TOP_CENTER, TOP_RIGHT -> inset;
            case CENTER_LEFT, CENTER, CENTER_RIGHT -> (screenHeight - layerHeight) / 2;
            case BOTTOM_LEFT, BOTTOM_CENTER, BOTTOM_RIGHT -> screenHeight - layerHeight - inset;
        };
        return base + offset;
    }
}
