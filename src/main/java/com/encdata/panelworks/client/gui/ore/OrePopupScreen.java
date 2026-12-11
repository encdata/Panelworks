package com.encdata.panelworks.client.gui.ore;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.ResourceLocation;

public class OrePopupScreen extends OreScreen {
    private final Screen parent;
    private final ResourceLocation fontId;
    private Font uiFont;
    private final List<Placement> body = new ArrayList<>();
    private final List<Placement> actions = new ArrayList<>();
    private int desiredWidth = 240;
    private int desiredHeight = 120;

    public OrePopupScreen(Screen parent, Component title) {
        this(parent, title, Style.DEFAULT_FONT);
    }

    public OrePopupScreen(Screen parent, Component title, ResourceLocation fontId) {
        super(title);
        this.parent = parent;
        this.fontId = fontId;
    }

    public Font font() {
        Font base = font == null ? Minecraft.getInstance().font : font;
        return uiFont == null ? OreFonts.font(base, fontId) : uiFont;
    }
    @Override protected Font activeFont() { return font(); }

    public void setSize(int width, int height) {
        desiredWidth = width;
        desiredHeight = height;
    }

    public <T extends AbstractWidget> T addBody(T widget, int x, int y) {
        body.add(new Placement(widget, x, y));
        return widget;
    }

    public <T extends AbstractWidget> T addAction(T widget, int x, int y) {
        actions.add(new Placement(widget, x, y));
        return widget;
    }

    @Override
    protected void init() {
        uiFont = OreFonts.font(font, fontId);
        int width = Math.max(1, Math.min(desiredWidth, this.width - 12));
        int height = Math.max(1, Math.min(desiredHeight, this.height - 12));
        setPanelSize(width, height);
        for (Placement placement : body) addPlaced(placement, width, height);
        for (Placement placement : actions) addPlaced(placement, width, height);
    }

    private void addPlaced(Placement placement, int width, int height) {
        AbstractWidget widget = placement.widget();
        if (widget instanceof OreButton button) button.setFont(font());
        if (widget instanceof OreToggle toggle) toggle.setFont(font());
        if (widget instanceof OreLabel label) label.setFont(font());
        if (widget instanceof OreValueButton button) button.setFont(font());
        if (widget instanceof OreCard card) card.setFont(font());
        if (widget instanceof OreStatBar bar) bar.setFont(font());
        if (widget instanceof OreAccordion accordion) accordion.setFont(font());
        if (widget instanceof OreSlider slider) slider.setFont(font());
        if (widget instanceof OreTable table) table.setFont(font());
        widget.setPosition((this.width - width) / 2 + placement.x(),
                (this.height - height) / 2 + placement.y());
        addRenderableWidget(widget);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    private record Placement(AbstractWidget widget, int x, int y) {}
}
