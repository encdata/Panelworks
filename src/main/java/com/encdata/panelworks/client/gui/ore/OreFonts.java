package com.encdata.panelworks.client.gui.ore;

import java.util.Objects;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;

public final class OreFonts {
    private OreFonts() {}

    public static Font font(Font base, ResourceLocation resource) {
        Objects.requireNonNull(base);
        Objects.requireNonNull(resource);
        return resource.equals(Style.DEFAULT_FONT) ? base : new OreFontView(base, resource);
    }

    static Style styleFor(Style style, ResourceLocation fallback) {
        return style.getFont().equals(Style.DEFAULT_FONT) ? style.withFont(fallback) : style;
    }
}
