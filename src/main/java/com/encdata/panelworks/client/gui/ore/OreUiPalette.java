package com.encdata.panelworks.client.gui.ore;

public enum OreUiPalette {
    GENERAL(0xFFD0D1D5, 0xFFB1B2B6, 0xFFB1B2B6, 0xFFE3E3E5, 0xFF59595B, 0xFFFFFFFF),
    COLORED(0xFF387E24, 0xFF275B1A, 0xFF1C4A12, 0xFF50913D, 0xFF1D4D13, 0xFFFFFFFF),
    DESTRUCTIVE(0xFFC93636, 0xFFC02D2D, 0xFFAD1D1D, 0xFFD04A4B, 0xFFAD1D1D, 0xFFFFFFFF),
    WARNING(0xFFE1B922, 0xFFC09A0D, 0xFFC09A0D, 0xFFE7C85B, 0xFFB87919, 0xFFFFFFFF),
    REALMS(0xFF7345E5, 0xFF5D2CC6, 0xFF4A1CAC, 0xFF8E4AEB, 0xFF4A1CAC, 0xFFFFFFFF);

    private final int normal;
    private final int hover;
    private final int pressed;
    private final int outline;
    private final int shadow;
    private final int foreground;

    OreUiPalette(int normal, int hover, int pressed, int outline, int shadow, int foreground) {
        this.normal = normal;
        this.hover = hover;
        this.pressed = pressed;
        this.outline = outline;
        this.shadow = shadow;
        this.foreground = foreground;
    }

    public int fill(boolean enabled, boolean hovered, boolean down) {
        if (!enabled) return 0xFF5A5A5A;
        if (down) return pressed;
        return hovered ? hover : normal;
    }

    public int edge(boolean hovered, boolean down) {
        if (this == COLORED && down) return 0xFF6B935F;
        if (!hovered) return outline;
        return switch (this) {
            case COLORED -> 0xFF6B935F;
            case DESTRUCTIVE -> 0xFFD98180;
            case REALMS -> 0xFF9242E2;
            default -> outline;
        };
    }

    public int highlight(boolean hovered) {
        int rgb = this == REALMS ? 0x00FAB0FF : 0x00FFFFFF;
        return rgb | (hovered ? 0x66000000 : 0x33000000);
    }

    public int shadow() { return shadow; }
    public int foreground(boolean enabled) { return enabled ? foreground : (foreground & 0x00FFFFFF) | 0x80000000; }
}
