package com.encdata.panelworks.client.gui;

import java.util.Objects;

public final class GuiTheme {
    public static final GuiTheme MINECRAFT = new GuiTheme(
            0xFF000000, 0xFFC6C6C6, 0xFFFFFFFF, 0xFF555555, 0xFF000000,
            0xFF373737, 0xFF8B8B8B, 0xFF373737, 0xFFFFFFFF,
            0xFF8C8C8C, true,
            0xFF8B8B8B, 0xFFE0E0E0,
            0xFF373737, 0xFF8B8B8B, 0xFF9A9A9A, 0xFF555555,
            0xFF9F4852, 0xFF4C6FA8,
            0xFF373737, 0xFFB0B0B0, 0xFF4B4B4B, 0xFF4C8AC4,
            0xFF202020, false
    );

    public static final GuiTheme BRASS = new GuiTheme(
            0xFFE2B44F, 0xFF39251A, 0xFF795135, 0xFF24170F, 0xFF1B110B,
            0xFFD6A448, 0xFF4B3020, 0xFF291A12, 0xFF9A7042,
            0xFF714A2C, false,
            0xFF67452F, 0xFF4B3020,
            0xFFD6A448, 0xFF553722, 0xFF714A2C, 0xFF291A12,
            0xFF9F4852, 0xFF4C6FA8,
            0xFF291A12, 0xFFB98A4B, 0xFF39251A, 0xFFC38A3D,
            0xFFFFE2A3, true
    );

    public static final GuiTheme ORE_UI = new GuiTheme(
            0xFF1E1E1F, 0xFF313233, 0xFF515453, 0xFF242425, 0xFF1E1E1F,
            0xFF1E1E1F, 0xFF313233, 0xFF242425, 0xFF515453,
            0xFF48494A, false,
            0xFF1E1E1F, 0xFF313233,
            0xFF1E1E1F, 0xFFD0D1D5, 0xFFB1B2B6, 0xFF59595B,
            0xFF387E24, 0xFF7345E5,
            0xFF242425, 0xFF515453, 0xFF1C4A12, 0xFF2E6BE5,
            0xFFFFFFFF, false
    );

    private final int outerBorder;
    private final int windowFace;
    private final int windowHighlight;
    private final int windowShadow;
    private final int windowOutline;
    private final int slotBorder;
    private final int slotFace;
    private final int slotShadow;
    private final int slotHighlight;
    private final int slotCorner;
    private final boolean recessedSlots;
    private final int panelBorder;
    private final int panelFace;
    private final int buttonBorder;
    private final int buttonFace;
    private final int buttonHover;
    private final int buttonShadow;
    private final int accentPrimary;
    private final int accentSecondary;
    private final int progressFace;
    private final int progressHighlight;
    private final int progressShadow;
    private final int progressFill;
    private final int text;
    private final boolean woodGrain;

    private GuiTheme(int outerBorder, int windowFace, int windowHighlight, int windowShadow, int windowOutline,
                     int slotBorder, int slotFace, int slotShadow, int slotHighlight,
                     int slotCorner, boolean recessedSlots,
                     int panelBorder, int panelFace,
                     int buttonBorder, int buttonFace, int buttonHover, int buttonShadow,
                     int accentPrimary, int accentSecondary,
                     int progressFace, int progressHighlight, int progressShadow, int progressFill,
                     int text, boolean woodGrain) {
        this.outerBorder = outerBorder;
        this.windowFace = windowFace;
        this.windowHighlight = windowHighlight;
        this.windowShadow = windowShadow;
        this.windowOutline = windowOutline;
        this.slotBorder = slotBorder;
        this.slotFace = slotFace;
        this.slotShadow = slotShadow;
        this.slotHighlight = slotHighlight;
        this.slotCorner = slotCorner;
        this.recessedSlots = recessedSlots;
        this.panelBorder = panelBorder;
        this.panelFace = panelFace;
        this.buttonBorder = buttonBorder;
        this.buttonFace = buttonFace;
        this.buttonHover = buttonHover;
        this.buttonShadow = buttonShadow;
        this.accentPrimary = accentPrimary;
        this.accentSecondary = accentSecondary;
        this.progressFace = progressFace;
        this.progressHighlight = progressHighlight;
        this.progressShadow = progressShadow;
        this.progressFill = progressFill;
        this.text = text;
        this.woodGrain = woodGrain;
    }

    public static Builder builder() {
        return builder(MINECRAFT);
    }

    public static Builder builder(GuiTheme base) {
        return new Builder(Objects.requireNonNull(base));
    }

    public int outerBorder() { return outerBorder; }
    public int windowFace() { return windowFace; }
    public int windowHighlight() { return windowHighlight; }
    public int windowShadow() { return windowShadow; }
    public int windowOutline() { return windowOutline; }
    public int slotBorder() { return slotBorder; }
    public int slotFace() { return slotFace; }
    public int slotShadow() { return slotShadow; }
    public int slotHighlight() { return slotHighlight; }
    public int slotCorner() { return slotCorner; }
    public boolean recessedSlots() { return recessedSlots; }
    public int panelBorder() { return panelBorder; }
    public int panelFace() { return panelFace; }
    public int buttonBorder() { return buttonBorder; }
    public int buttonFace() { return buttonFace; }
    public int buttonHover() { return buttonHover; }
    public int buttonShadow() { return buttonShadow; }
    public int accentPrimary() { return accentPrimary; }
    public int accentSecondary() { return accentSecondary; }
    public int progressFace() { return progressFace; }
    public int progressHighlight() { return progressHighlight; }
    public int progressShadow() { return progressShadow; }
    public int progressFill() { return progressFill; }
    public int text() { return text; }
    public boolean woodGrain() { return woodGrain; }

    public static final class Builder {
        private int outerBorder;
        private int windowFace;
        private int windowHighlight;
        private int windowShadow;
        private int windowOutline;
        private int slotBorder;
        private int slotFace;
        private int slotShadow;
        private int slotHighlight;
        private int slotCorner;
        private boolean recessedSlots;
        private int panelBorder;
        private int panelFace;
        private int buttonBorder;
        private int buttonFace;
        private int buttonHover;
        private int buttonShadow;
        private int accentPrimary;
        private int accentSecondary;
        private int progressFace;
        private int progressHighlight;
        private int progressShadow;
        private int progressFill;
        private int text;
        private boolean woodGrain;

        private Builder(GuiTheme base) {
            outerBorder = base.outerBorder;
            windowFace = base.windowFace;
            windowHighlight = base.windowHighlight;
            windowShadow = base.windowShadow;
            windowOutline = base.windowOutline;
            slotBorder = base.slotBorder;
            slotFace = base.slotFace;
            slotShadow = base.slotShadow;
            slotHighlight = base.slotHighlight;
            slotCorner = base.slotCorner;
            recessedSlots = base.recessedSlots;
            panelBorder = base.panelBorder;
            panelFace = base.panelFace;
            buttonBorder = base.buttonBorder;
            buttonFace = base.buttonFace;
            buttonHover = base.buttonHover;
            buttonShadow = base.buttonShadow;
            accentPrimary = base.accentPrimary;
            accentSecondary = base.accentSecondary;
            progressFace = base.progressFace;
            progressHighlight = base.progressHighlight;
            progressShadow = base.progressShadow;
            progressFill = base.progressFill;
            text = base.text;
            woodGrain = base.woodGrain;
        }

        public Builder outerBorder(int color) { outerBorder = color; return this; }
        public Builder windowFace(int color) { windowFace = color; return this; }
        public Builder windowHighlight(int color) { windowHighlight = color; return this; }
        public Builder windowShadow(int color) { windowShadow = color; return this; }
        public Builder windowOutline(int color) { windowOutline = color; return this; }
        public Builder slotBorder(int color) { slotBorder = color; return this; }
        public Builder slotFace(int color) { slotFace = color; return this; }
        public Builder slotShadow(int color) { slotShadow = color; return this; }
        public Builder slotHighlight(int color) { slotHighlight = color; return this; }
        public Builder slotCorner(int color) { slotCorner = color; return this; }
        public Builder recessedSlots(boolean recessed) { recessedSlots = recessed; return this; }
        public Builder panelBorder(int color) { panelBorder = color; return this; }
        public Builder panelFace(int color) { panelFace = color; return this; }
        public Builder buttonBorder(int color) { buttonBorder = color; return this; }
        public Builder buttonFace(int color) { buttonFace = color; return this; }
        public Builder buttonHover(int color) { buttonHover = color; return this; }
        public Builder buttonShadow(int color) { buttonShadow = color; return this; }
        public Builder accentPrimary(int color) { accentPrimary = color; return this; }
        public Builder accentSecondary(int color) { accentSecondary = color; return this; }
        public Builder progressFace(int color) { progressFace = color; return this; }
        public Builder progressHighlight(int color) { progressHighlight = color; return this; }
        public Builder progressShadow(int color) { progressShadow = color; return this; }
        public Builder progressFill(int color) { progressFill = color; return this; }
        public Builder text(int color) { text = color; return this; }
        public Builder woodGrain(boolean enabled) { woodGrain = enabled; return this; }

        public GuiTheme build() {
            return new GuiTheme(
                    outerBorder, windowFace, windowHighlight, windowShadow, windowOutline,
                    slotBorder, slotFace, slotShadow, slotHighlight, slotCorner, recessedSlots,
                    panelBorder, panelFace,
                    buttonBorder, buttonFace, buttonHover, buttonShadow,
                    accentPrimary, accentSecondary,
                    progressFace, progressHighlight, progressShadow, progressFill,
                    text, woodGrain
            );
        }
    }
}
