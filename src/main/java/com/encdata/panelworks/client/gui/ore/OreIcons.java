package com.encdata.panelworks.client.gui.ore;

import com.encdata.panelworks.Panelworks;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.EnumSet;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public enum OreIcons {
    ARROW_DOWN, ARROW_LEFT, ARROW_RIGHT, ARROW_UP, BAG, BRACKETS, BYTECODE,
    CARDS, CHECKMARK, CHEVRON_DOWN, CHEVRON_LEFT, CHEVRON_RIGHT, CHEVRON_UP,
    CIRCLE, CLIPBOARD, CROSS, DRAG_HANDLE, DRAG_HANDLE_LARGE, DROPLETS,
    ELLIPSIS_HORIZONTAL, ELLIPSIS_HORIZONTAL_LARGE, ELLIPSIS_VERTICAL,
    ELLIPSIS_VERTICAL_LARGE, EXIT_LEFT, EXIT_RIGHT, EXPORT, FILTER, GRID,
    GRID_LARGE, HAMMER, HANGER, HASHTAG, HASHTAG_LARGE, HOME, IMAGE, IMAGES,
    IMPORT, INFO, KEY, LANGUAGE, MAIL, MENU, MINUS, MINUS_SMALL, OFF, ON,
    PENCIL, PLAY, PLUS, PLUS_SMALL, PRESENT, QUESTION, SEARCH, SLIDERS,
    USER, USER_ADD, USERS, WARNING, PACKAGE;

    private static final EnumSet<OreIcons> SIXTEEN_PIXEL_CANVAS = EnumSet.of(
            BAG, DRAG_HANDLE_LARGE, DROPLETS, ELLIPSIS_HORIZONTAL_LARGE, ELLIPSIS_VERTICAL_LARGE,
            FILTER, HAMMER, HANGER, HASHTAG_LARGE, HOME, KEY, PENCIL, PLAY, SEARCH, USER, USER_ADD, USERS, PACKAGE);

    public int canvasSize() { return SIXTEEN_PIXEL_CANVAS.contains(this) ? 16 : 15; }

    public ResourceLocation texture(int size) { return texture(); }

    public ResourceLocation texture() {
        String file = name().toLowerCase(java.util.Locale.ROOT);
        return ResourceLocation.fromNamespaceAndPath(Panelworks.MOD_ID,
                file.equals("package") ? "textures/icons/package_16.png" : "textures/icons/native/" + file + ".png");
    }

    public void draw(GuiGraphics graphics, int x, int y, int size, int color) {
        if (size <= 0) return;
        if (size < 7 && (this == ARROW_UP || this == ARROW_DOWN)) {
            if (size < 3) return;
            int left = x + (size - 3) / 2;
            int top = y + (size - 2) / 2;
            boolean up = this == ARROW_UP;
            graphics.fill(left + 1, top + (up ? 0 : 1), left + 2, top + (up ? 1 : 2), color);
            graphics.fill(left, top + (up ? 1 : 0), left + 3, top + (up ? 2 : 1), color);
            return;
        }
        int canvas = canvasSize();
        int integerScale = size >= canvas ? Math.max(1, size / canvas) : 0;
        int drawSize = integerScale == 0 ? size : canvas * integerScale;
        int offset = Math.floorDiv(size - drawSize, 2);
        var texture = texture();
        Minecraft.getInstance().getTextureManager().getTexture(texture).setFilter(false, false);
        float red = (color >>> 16 & 255) / 255.0F;
        float green = (color >>> 8 & 255) / 255.0F;
        float blue = (color & 255) / 255.0F;
        float alpha = (color >>> 24 & 255) / 255.0F;
        float[] previous = RenderSystem.getShaderColor().clone();
        graphics.setColor(red, green, blue, alpha);
        try {
            graphics.blit(texture, x + offset, y + offset, drawSize, drawSize,
                    0, 0, canvas, canvas, canvas, canvas);
        } finally {
            graphics.setColor(previous[0], previous[1], previous[2], previous[3]);
        }
    }
}
