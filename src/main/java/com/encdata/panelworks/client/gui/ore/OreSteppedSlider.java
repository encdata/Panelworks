package com.encdata.panelworks.client.gui.ore;

import java.util.function.DoubleConsumer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class OreSteppedSlider extends OreSlider {
    private int steps;
    private boolean stepMarks;

    public OreSteppedSlider(int x, int y, int width, int height, Component label, int steps,
                            double initialValue, boolean stepMarks, DoubleConsumer onChange) {
        super(x, y, width, height, label, initialValue, steps, onChange);
        if (steps < 1 || steps > 1000) throw new IllegalArgumentException("steps must be between 1 and 1000");
        this.steps = steps;
        this.stepMarks = stepMarks;
    }

    public OreSteppedSlider(Component label, int steps, double initialValue, boolean stepMarks,
                            DoubleConsumer onChange) {
        this(0, 0, 150, 34, label, steps, initialValue, stepMarks, onChange);
    }

    public int getSteps() { return steps; }
    public int getStep() { return (int) Math.round(progress() * steps); }
    public boolean hasStepMarks() { return stepMarks; }
    public void setStepMarks(boolean visible) { stepMarks = visible; }

    public void setSteps(int steps) {
        if (steps < 1 || steps > 1000) throw new IllegalArgumentException("steps must be between 1 and 1000");
        this.steps = steps;
        setIntervals(steps);
    }

    public void setStep(int step) {
        setProgress((double) Math.clamp(step, 0, steps) / steps);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!active || !visible || !isFocused()) return super.keyPressed(keyCode, scanCode, modifiers);
        switch (keyCode) {
            case GLFW.GLFW_KEY_LEFT, GLFW.GLFW_KEY_DOWN -> setStep(getStep() - 1);
            case GLFW.GLFW_KEY_RIGHT, GLFW.GLFW_KEY_UP -> setStep(getStep() + 1);
            case GLFW.GLFW_KEY_HOME -> setStep(0);
            case GLFW.GLFW_KEY_END -> setStep(steps);
            default -> { return super.keyPressed(keyCode, scanCode, modifiers); }
        }
        return true;
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.renderWidget(graphics, mouseX, mouseY, partialTick);
        if (!stepMarks || steps < 2) return;
        int trackY = getY() + (captionVisible() ? height - 9 : Math.max(0, (height - 7) / 2));
        int firstX = getX() + 7;
        int span = Math.max(1, width - 15);
        int markStride = steps > 64 ? (int) Math.ceil(steps / 64.0) : 1;
        for (int step = 0; step <= steps; step += markStride) {
            int x = firstX + (int) Math.round((double) step / steps * span);
            graphics.fill(x, trackY + 2, x + 1, trackY + 6, 0xAA1E1E1F);
        }
        int lastX = firstX + span;
        graphics.fill(lastX, trackY + 2, lastX + 1, trackY + 6, 0xAA1E1E1F);
    }
}
