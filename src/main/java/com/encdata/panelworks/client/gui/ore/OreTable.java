package com.encdata.panelworks.client.gui.ore;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class OreTable extends AbstractWidget {
    public record Row(Component heading, List<Component> cells) {
        public Row {
            Objects.requireNonNull(heading);
            cells = List.copyOf(cells);
        }
    }

    private final List<Component> columns;
    private final List<Row> rows = new ArrayList<>();
    private final List<Comparator<Component>> comparators;
    private int sortColumn = -1;
    private int activeColumn;
    private boolean ascending = true;
    private int firstRow;
    private Font textFont;

    public OreTable(int x, int y, int width, int height,
                    List<Component> columns, List<Comparator<Component>> comparators) {
        super(x, y, width, height, Component.empty());
        this.columns = List.copyOf(columns);
        if (this.columns.isEmpty()) throw new IllegalArgumentException("table needs at least one column");
        this.comparators = Collections.unmodifiableList(new ArrayList<>(comparators));
        textFont = Minecraft.getInstance().font;
    }

    public void setFont(Font font) { textFont = java.util.Objects.requireNonNull(font); }

    public List<Row> rows() { return List.copyOf(rows); }
    public void setRows(List<Row> rows) {
        for (Row row : rows) {
            Objects.requireNonNull(row);
            if (row.cells().size() != columns.size() - 1) {
                throw new IllegalArgumentException("row cell count must match the table columns");
            }
        }
        this.rows.clear();
        this.rows.addAll(rows);
        firstRow = 0;
    }

    public void sortBy(int column) {
        if (column < 0 || column >= columns.size()) return;
        activeColumn = column;
        if (sortColumn == column) ascending = !ascending;
        else {
            sortColumn = column;
            ascending = true;
        }
        Comparator<Row> comparator = Comparator.comparing(
                row -> cell(row, column).getString(), String.CASE_INSENSITIVE_ORDER);
        if (column < comparators.size() && comparators.get(column) != null) {
            Comparator<Component> custom = comparators.get(column);
            comparator = (left, right) -> custom.compare(cell(left, column), cell(right, column));
        }
        if (!ascending) comparator = comparator.reversed();
        rows.sort(comparator);
    }

    private Component cell(Row row, int column) {
        return column == 0 ? row.heading() : row.cells().get(column - 1);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!active || !visible || !isMouseOver(mouseX, mouseY)) return false;
        if (mouseY < getY() + 19 && button == GLFW.GLFW_MOUSE_BUTTON_1) {
            int columnWidth = Math.max(1, (width - 2) / columns.size());
            int column = Math.clamp((int) (mouseX - getX() - 1) / columnWidth, 0, columns.size() - 1);
            sortBy(column);
            return true;
        }
        return true;
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (!isMouseOver(mouseX, mouseY)) return false;
        int visibleRows = Math.max(1, (height - 20) / 18);
        firstRow = Math.max(0, Math.min(rows.size() - visibleRows, firstRow - (int) Math.signum(vertical)));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!active || !visible || !isFocused()) return super.keyPressed(keyCode, scanCode, modifiers);
        if (keyCode == GLFW.GLFW_KEY_LEFT) activeColumn = Math.max(0, activeColumn - 1);
        else if (keyCode == GLFW.GLFW_KEY_RIGHT) activeColumn = Math.min(columns.size() - 1, activeColumn + 1);
        else if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER
                || keyCode == GLFW.GLFW_KEY_SPACE) {
            sortBy(activeColumn);
        } else return super.keyPressed(keyCode, scanCode, modifiers);
        return true;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        OreUiRenderer.panel(graphics, getX(), getY(), width, height);
        graphics.fill(getX() + 1, getY() + 1, getX() + width - 1, getY() + 19, OreUiRenderer.HEADER);
        int columnWidth = Math.max(1, (width - 2) / Math.max(1, columns.size()));
        for (int i = 0; i < columns.size(); i++) {
            int x = getX() + 5 + i * columnWidth;
            if (isFocused() && activeColumn == i) {
                OreUiRenderer.outline(graphics, getX() + 1 + i * columnWidth, getY() + 1,
                        columnWidth, 18, OreUiRenderer.TEXT);
            }
            graphics.drawString(textFont,
                    columns.get(i), x, getY() + 5, OreUiRenderer.TEXT, false);
        }
        graphics.enableScissor(getX() + 1, getY() + 19, getX() + width - 1, getY() + height - 1);
        try {
            int visibleRows = Math.max(1, (height - 20) / 18);
            for (int i = 0; i < visibleRows && firstRow + i < rows.size(); i++) {
                Row row = rows.get(firstRow + i);
                int y = getY() + 21 + i * 18;
                if ((i & 1) == 1) graphics.fill(getX() + 1, y - 2, getX() + width - 1, y + 15, 0x22333333);
                for (int column = 0; column < columns.size(); column++) {
                    graphics.drawString(textFont,
                            cell(row, column), getX() + 5 + column * columnWidth, y,
                            active ? OreUiRenderer.TEXT : OreUiRenderer.MUTED, false);
                }
            }
        } finally {
            graphics.disableScissor();
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE,
                Component.translatable("oreui.table.summary", rows.size(), columns.get(activeColumn)));
    }
}
