package com.encdata.panelworks.client.gui.ore;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.IntUnaryOperator;
import com.mojang.blaze3d.platform.InputConstants;
import java.util.function.IntConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class OreDropdownScreen extends Screen {
    private final Screen parent;
    private final int anchorX;
    private final int anchorY;
    private final int anchorWidth;
    private final int anchorHeight;
    private final List<Component> options;
    private final int selected;
    private final IntConsumer onSelect;
    private final IntUnaryOperator choiceTextColor;
    private final List<OreButton> rows = new ArrayList<>();
    private final Set<Integer> openingKeys = new HashSet<>();
    private int left;
    private int top;
    private int panelWidth;
    private int rowHeight;
    private int firstVisible;
    private int activeIndex;
    private int visibleRows;

    public OreDropdownScreen(Screen parent, int x, int y, int width, int height,
                             List<Component> options, int selected, IntConsumer onSelect) {
        this(parent, x, y, width, height, options, selected,
                index -> OreUiRenderer.TEXT, onSelect);
    }

    public OreDropdownScreen(Screen parent, int x, int y, int width, int height,
                             List<Component> options, int selected,
                             IntUnaryOperator choiceTextColor, IntConsumer onSelect) {
        super(Component.empty());
        this.parent = parent;
        anchorX = x;
        anchorY = y;
        anchorWidth = width;
        anchorHeight = height;
        this.options = List.copyOf(options);
        this.selected = selected;
        this.choiceTextColor = choiceTextColor;
        this.onSelect = onSelect;
    }

    @Override
    protected void init() {
        for (int key : new int[] {GLFW.GLFW_KEY_ENTER, GLFW.GLFW_KEY_KP_ENTER, GLFW.GLFW_KEY_SPACE}) {
            if (InputConstants.isKeyDown(minecraft.getWindow().getWindow(), key)) openingKeys.add(key);
        }
        rowHeight = 22;
        panelWidth = Math.min(Math.max(anchorWidth, 120), Math.max(1, width - 8));
        left = Math.clamp(anchorX, 4, Math.max(4, width - panelWidth - 4));
        int below = Math.max(1, height - anchorY - anchorHeight - 4);
        int above = Math.max(1, anchorY - 4);
        int wantedRows = Math.min(8, options.size());
        boolean placeAbove = below < wantedRows * rowHeight + 2 && above > below;
        int available = placeAbove ? above : below;
        visibleRows = Math.min(wantedRows, Math.max(1, (available - 2) / rowHeight));
        int panelHeight = visibleRows * rowHeight + 2;
        top = placeAbove ? anchorY - panelHeight : anchorY + anchorHeight;
        top = Math.clamp(top, 4, Math.max(4, height - panelHeight - 4));
        activeIndex = Math.clamp(selected, 0, Math.max(0, options.size() - 1));
        firstVisible = Math.clamp(activeIndex - visibleRows / 2, 0, Math.max(0, options.size() - visibleRows));
        refreshRows();
    }

    private void refreshRows() {
        for (OreButton row : rows) removeWidget(row);
        rows.clear();
        for (int rowIndex = 0; rowIndex < visibleRows; rowIndex++) {
            int optionIndex = firstVisible + rowIndex;
            OreButton row = new OreButton(left + 1, top + 1 + rowIndex * rowHeight, panelWidth - 2, rowHeight,
                    options.get(optionIndex), OreUiPalette.GENERAL, ignored -> choose(optionIndex));
            row.setStyle(OreButton.Style.MENU);
            row.setTextColor(choiceTextColor.applyAsInt(optionIndex));
            row.setSelected(optionIndex == activeIndex);
            rows.add(addWidget(row));
        }
    }

    private void moveSelection(int amount) {
        if (options.isEmpty()) return;
        activeIndex = Math.clamp(activeIndex + amount, 0, options.size() - 1);
        if (activeIndex < firstVisible) firstVisible = activeIndex;
        else if (activeIndex >= firstVisible + visibleRows) firstVisible = activeIndex - visibleRows + 1;
        refreshRows();
    }

    private void choose(int index) {
        onSelect.accept(index);
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (parent != null) parent.render(graphics, mouseX, mouseY, partialTick);
        else graphics.fill(0, 0, width, height, 0xB2000000);
        int height = visibleRows * rowHeight + 2;
        OreUiRenderer.panel(graphics, left, top, panelWidth, height);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        boolean inside = mouseX >= left && mouseX < left + panelWidth
                && mouseY >= top && mouseY < top + visibleRows * rowHeight + 2;
        if (!inside) {
            Minecraft.getInstance().setScreen(parent);
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (options.size() <= visibleRows || mouseX < left || mouseX >= left + panelWidth
                || mouseY < top || mouseY >= top + visibleRows * rowHeight + 2) return false;
        firstVisible = Math.clamp(firstVisible - (int) Math.signum(vertical), 0, options.size() - visibleRows);
        refreshRows();
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (openingKeys.contains(keyCode)) return true;
        if (keyCode == GLFW.GLFW_KEY_UP) { moveSelection(-1); return true; }
        if (keyCode == GLFW.GLFW_KEY_DOWN) { moveSelection(1); return true; }
        if (keyCode == GLFW.GLFW_KEY_HOME) { activeIndex = 0; firstVisible = 0; refreshRows(); return true; }
        if (keyCode == GLFW.GLFW_KEY_END) {
            activeIndex = Math.max(0, options.size() - 1);
            firstVisible = Math.max(0, options.size() - visibleRows);
            refreshRows();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER || keyCode == GLFW.GLFW_KEY_SPACE) {
            if (!options.isEmpty()) choose(activeIndex);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (openingKeys.remove(keyCode)) return true;
        return super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public void removed() {
        openingKeys.clear();
        super.removed();
    }
}
