package com.encdata.panelworks.client.gui.ore;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.lwjgl.glfw.GLFW;

public final class OreWidgetHost {
    private final List<AbstractWidget> widgets = new ArrayList<>();
    private final List<Position> localPositions = new ArrayList<>();
    private AbstractWidget focused;
    private AbstractWidget pointerTarget;
    private int originX;
    private int originY;
    private ScreenRectangle bounds = new ScreenRectangle(0, 0, 0, 0);

    public <T extends AbstractWidget> T add(T widget) {
        widgets.add(widget);
        localPositions.add(new Position(widget.getX(), widget.getY()));
        return widget;
    }

    public List<AbstractWidget> widgets() { return List.copyOf(widgets); }

    void setBounds(ScreenRectangle bounds) { this.bounds = bounds; }

    public void positionAt(int x, int y) {
        originX = x;
        originY = y;
        for (int i = 0; i < widgets.size(); i++) {
            Position local = localPositions.get(i);
            widgets.get(i).setPosition(x + local.x(), y + local.y());
        }
    }

    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        for (AbstractWidget widget : widgets) {
            if (mouseX == Integer.MIN_VALUE) widget.render(graphics, -1, -1, partialTick);
            else widget.render(graphics, mouseX, mouseY, partialTick);
        }
    }

    public boolean mouseClicked(double x, double y, int button) {
        if (button != GLFW.GLFW_MOUSE_BUTTON_LEFT) return false;
        if (!OreGrid.contains(bounds, x, y)) {
            focus(null);
            pointerTarget = null;
            return false;
        }
        for (int index = widgets.size() - 1; index >= 0; index--) {
            AbstractWidget widget = widgets.get(index);
            if (!widget.isMouseOver(x, y) || !widget.active || !widget.visible) continue;
            focus(widget);
            pointerTarget = widget;
            return widget.mouseClicked(x, y, button);
        }
        focus(null);
        pointerTarget = null;
        return false;
    }

    public void mouseReleased(double x, double y, int button) {
        if (pointerTarget != null) pointerTarget.mouseReleased(x, y, button);
        pointerTarget = null;
    }

    public void mouseMoved(double x, double y, double dx, double dy) {
        if (pointerTarget != null) pointerTarget.mouseDragged(x, y, GLFW.GLFW_MOUSE_BUTTON_LEFT, dx, dy);
    }

    public boolean mouseScrolled(double x, double y, double horizontal, double vertical) {
        if (!OreGrid.contains(bounds, x, y)) return false;
        for (int index = widgets.size() - 1; index >= 0; index--) {
            AbstractWidget widget = widgets.get(index);
            if (widget.isMouseOver(x, y) && widget.mouseScrolled(x, y, horizontal, vertical)) return true;
        }
        return false;
    }

    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key == GLFW.GLFW_KEY_TAB) {
            moveFocus((modifiers & GLFW.GLFW_MOD_SHIFT) != 0 ? -1 : 1);
            return true;
        }
        return focused != null && focused.keyPressed(key, scanCode, modifiers);
    }

    public boolean keyReleased(int key, int scanCode, int modifiers) {
        return focused != null && focused.keyReleased(key, scanCode, modifiers);
    }

    public boolean charTyped(char character, int modifiers) {
        return focused != null && focused.charTyped(character, modifiers);
    }

    public void cancel() {
        pointerTarget = null;
        focus(null);
    }

    private void focus(AbstractWidget widget) {
        if (focused == widget) return;
        if (focused != null) focused.setFocused(false);
        focused = widget;
        if (focused != null) focused.setFocused(true);
    }

    private void moveFocus(int direction) {
        List<AbstractWidget> focusable = widgets.stream()
                .filter(widget -> widget.visible && widget.active)
                .toList();
        if (focusable.isEmpty()) return;
        int current = focusable.indexOf(focused);
        int next = Math.floorMod(current + direction, focusable.size());
        focus(focusable.get(next));
    }

    private record Position(int x, int y) {}
}
