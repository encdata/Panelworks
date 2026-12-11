package com.encdata.panelworks.client.gui.ore;

import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.BooleanSupplier;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.resources.ResourceLocation;

public final class OreHudLayer {
    private final ResourceLocation id;
    private final OreWidgetHost host = new OreWidgetHost();
    private final Set<OreHudScreen> allowedScreens = EnumSet.noneOf(OreHudScreen.class);
    private OreHudAnchor anchor = OreHudAnchor.TOP_RIGHT;
    private BooleanSupplier visibleWhen = () -> true;
    private int width = 180;
    private int height = 120;
    private int offsetX;
    private int offsetY;
    private int safeArea = 8;
    private boolean enabled = true;
    private boolean interactive;
    private boolean hideWithHud = true;
    private boolean visibleInSpectator = true;
    private boolean drawPanel = true;

    public OreHudLayer(ResourceLocation id) {
        this.id = Objects.requireNonNull(id);
    }

    public ResourceLocation id() { return id; }
    public OreHudLayer add(AbstractWidget widget) { host.add(widget); return this; }
    public OreWidgetHost host() { return host; }
    public OreHudLayer enabled(boolean value) { enabled = value; return this; }
    public OreHudLayer interactive(boolean value) { interactive = value; return this; }
    public OreHudLayer anchor(OreHudAnchor value) { anchor = Objects.requireNonNull(value); return this; }
    public OreHudLayer offset(int x, int y) { offsetX = x; offsetY = y; return this; }
    public OreHudLayer safeArea(int pixels) { safeArea = Math.max(0, pixels); return this; }
    public OreHudLayer size(int width, int height) {
        if (width < 1 || height < 1) throw new IllegalArgumentException("hud size must be positive");
        this.width = width;
        this.height = height;
        return this;
    }
    public OreHudLayer fillScreen() { width = -1; height = -1; drawPanel = false; return this; }
    public OreHudLayer panel(boolean value) { drawPanel = value; return this; }
    public OreHudLayer hideWithHud(boolean value) { hideWithHud = value; return this; }
    public OreHudLayer respectHideGui(boolean value) { return hideWithHud(value); }
    public OreHudLayer visibleInSpectator(boolean value) { visibleInSpectator = value; return this; }
    public OreHudLayer showSpectator(boolean value) { return visibleInSpectator(value); }
    public OreHudLayer visibleWhen(BooleanSupplier predicate) {
        visibleWhen = Objects.requireNonNull(predicate);
        return this;
    }
    public OreHudLayer showWithScreens(OreHudScreen... screens) {
        allowedScreens.clear();
        for (OreHudScreen screen : screens) allowedScreens.add(Objects.requireNonNull(screen));
        return this;
    }
    public OreHudLayer showWithScreens(boolean value) {
        allowedScreens.clear();
        if (value) allowedScreens.addAll(EnumSet.allOf(OreHudScreen.class));
        return this;
    }

    public boolean isDisplayed(OreHudContext context) {
        return enabled && context.worldAvailable() && !context.overlayOpen()
                && (!context.screenOpen() || allowedScreens.contains(context.screen()))
                && (!hideWithHud || !context.hideGui())
                && (visibleInSpectator || !context.spectator()) && visibleWhen.getAsBoolean();
    }

    public boolean canInteract(OreHudContext context) {
        return interactive && isDisplayed(context) && !context.screenOpen() && context.windowActive();
    }

    ScreenRectangle layout(int screenWidth, int screenHeight) {
        int layerWidth = width < 0 ? screenWidth : width;
        int layerHeight = height < 0 ? screenHeight : height;
        int x = width < 0 ? 0 : anchor.x(screenWidth, layerWidth, safeArea, offsetX);
        int y = height < 0 ? 0 : anchor.y(screenHeight, layerHeight, safeArea, offsetY);
        host.positionAt(x, y);
        ScreenRectangle bounds = new ScreenRectangle(x, y, layerWidth, layerHeight);
        host.setBounds(bounds);
        return bounds;
    }

    void render(GuiGraphics graphics, DeltaTracker delta, OreHudContext context, boolean editing,
                int mouseX, int mouseY) {
        if (!isDisplayed(context)) return;
        ScreenRectangle bounds = layout(graphics.guiWidth(), graphics.guiHeight());
        if (drawPanel) OreUiRenderer.panel(graphics, bounds.left(), bounds.top(), bounds.width(), bounds.height());
        graphics.enableScissor(bounds.left(), bounds.top(), bounds.right(), bounds.bottom());
        try {
            host.render(graphics, editing ? mouseX : Integer.MIN_VALUE,
                    editing ? mouseY : Integer.MIN_VALUE, delta.getGameTimeDeltaPartialTick(false));
        } finally {
            graphics.disableScissor();
        }
    }
}
