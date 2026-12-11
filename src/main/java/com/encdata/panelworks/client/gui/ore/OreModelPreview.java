package com.encdata.panelworks.client.gui.ore;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.network.chat.Component;
import java.util.Objects;
import org.lwjgl.glfw.GLFW;

public class OreModelPreview extends AbstractWidget {
    @FunctionalInterface
    public interface ModelRenderer {
        void render(GuiGraphics graphics, ScreenRectangle bounds, float yaw, float pitch, float roll,
                    int mouseX, int mouseY, float partialTick);
    }

    private record Camera(float yaw, float pitch, float roll, float zoom, float offsetX, float offsetY, float offsetZ) {}

    private ModelRenderer renderer;
    private float yaw;
    private float pitch;
    private float roll;
    private float cameraZoom = 1;
    private float offsetX;
    private float offsetY;
    private float offsetZ;
    private Camera homeCamera;
    private Camera transitionFrom;
    private Camera transitionTo;
    private long transitionStartNanos;
    private double transitionDurationSeconds;
    private boolean interactive;
    private boolean zoomToCursor = true;
    private boolean background = true;
    private boolean rotating;
    private float yawVelocity;
    private float pitchVelocity;
    private long lastDragNanos;
    private long lastInertiaNanos;
    private boolean animationRunning = true;
    private long lastAnimationNanos;
    private long animationRemainderNanos;
    private double animationSeconds;

    public OreModelPreview(int x, int y, int width, int height, Component narration, ModelRenderer renderer) {
        super(x, y, width, height, narration);
        this.renderer = renderer;
    }

    public float yaw() { return yaw; }
    public float pitch() { return pitch; }
    public float roll() { return roll; }
    public float zoom() { return cameraZoom; }
    public float modelScale() { return cameraZoom; }
    public boolean isInteractive() { return interactive; }
    public boolean isAnimationRunning() { return animationRunning; }
    public void setAnimationRunning(boolean running) {
        if (animationRunning == running) return;
        animationRunning = running;
        lastAnimationNanos = 0;
    }
    protected final double animationSeconds() { return animationSeconds; }
    protected void onAnimationTicks(int ticks, float partialTick) {}
    protected final void setModelRenderer(ModelRenderer renderer) { this.renderer = Objects.requireNonNull(renderer); }
    public void setRotation(float pitch, float yaw) { setRotation(pitch, yaw, roll); }
    public void setRotation(float pitch, float yaw, float roll) {
        if (!Float.isFinite(yaw) || !Float.isFinite(pitch) || !Float.isFinite(roll)) {
            throw new IllegalArgumentException("rotation must be finite");
        }
        interruptTransition();
        yawVelocity = 0;
        pitchVelocity = 0;
        this.yaw = yaw;
        this.pitch = Math.clamp(pitch, -60, 60);
        this.roll = roll;
    }

    public void setInteractive(boolean interactive) {
        updateCameraTransition();
        interruptTransition();
        this.interactive = interactive;
        rotating = false;
        yawVelocity = 0;
        pitchVelocity = 0;
        if (interactive) homeCamera = camera();
        else setFocused(false);
    }

    @Override
    public ComponentPath nextFocusPath(FocusNavigationEvent event) {
        return interactive ? super.nextFocusPath(event) : null;
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(interactive && focused);
        if (!focused) rotating = false;
    }

    public void setZoomToCursor(boolean enabled) { zoomToCursor = enabled; }
    public boolean isZoomToCursor() { return zoomToCursor; }

    public void setModelScale(float scale) {
        if (!Float.isFinite(scale) || scale <= 0) throw new IllegalArgumentException("model scale must be finite and positive");
        interruptTransition();
        cameraZoom = scale;
    }

    public void setBackground(boolean visible) { background = visible; }

    public void setModelOffset(float x, float y, float z) {
        requireFinite(x, y, z);
        interruptTransition();
        offsetX = x;
        offsetY = y;
        offsetZ = z;
    }

    public void setCameraTransitionDuration(double seconds) {
        if (!Double.isFinite(seconds) || seconds < 0) throw new IllegalArgumentException("duration must be finite and nonnegative");
        updateCameraTransition();
        interruptTransition();
        transitionDurationSeconds = seconds;
    }

    public void focusView(float targetY, float zoom) {
        if (!Float.isFinite(targetY) || !Float.isFinite(zoom) || zoom <= 0) {
            throw new IllegalArgumentException("focus and zoom must be finite and zoom must be positive");
        }
        yawVelocity = 0;
        pitchVelocity = 0;
        float targetZoom = Math.clamp(zoom, 0.75F, 4.0F);
        animateTo(new Camera(yaw, pitch, roll, targetZoom, 0,
                targetY * pixelsPerModelUnit() * targetZoom, 0));
    }

    public void resetView() {
        rotating = false;
        yawVelocity = 0;
        pitchVelocity = 0;
        if (homeCamera != null) animateTo(homeCamera);
        else animateTo(new Camera(0, 0, 0, 1, 0, 0, 0));
    }

    protected float pixelsPerModelUnit() { return Math.max(1, Math.min(width, height) / 32.0F); }

    private void animateTo(Camera target) {
        updateCameraTransition();
        Camera current = camera();
        if (transitionDurationSeconds <= 0) {
            apply(target);
            interruptTransition();
            return;
        }
        transitionFrom = current;
        transitionTo = target;
        transitionStartNanos = System.nanoTime();
    }

    private void updateCameraTransition() {
        if (transitionTo == null) return;
        float linear = (float) Math.clamp((System.nanoTime() - transitionStartNanos)
                / (transitionDurationSeconds * 1_000_000_000.0), 0, 1);
        float eased = linear * linear * (3 - 2 * linear);
        Camera from = transitionFrom;
        Camera to = transitionTo;
        apply(new Camera(from.yaw + angleDelta(from.yaw, to.yaw) * eased,
                lerp(from.pitch, to.pitch, eased), from.roll + angleDelta(from.roll, to.roll) * eased,
                lerp(from.zoom, to.zoom, eased), lerp(from.offsetX, to.offsetX, eased),
                lerp(from.offsetY, to.offsetY, eased), lerp(from.offsetZ, to.offsetZ, eased)));
        if (linear >= 1) interruptTransition();
    }

    private void interruptTransition() {
        transitionFrom = null;
        transitionTo = null;
    }

    private Camera camera() { return new Camera(yaw, pitch, roll, cameraZoom, offsetX, offsetY, offsetZ); }

    private void apply(Camera camera) {
        yaw = camera.yaw;
        pitch = camera.pitch;
        roll = camera.roll;
        cameraZoom = camera.zoom;
        offsetX = camera.offsetX;
        offsetY = camera.offsetY;
        offsetZ = camera.offsetZ;
    }

    private static float lerp(float from, float to, float amount) { return from + (to - from) * amount; }
    private static float angleDelta(float from, float to) {
        return (float) (((to - from + 540) % 360) - 180);
    }
    private static void requireFinite(float... values) {
        for (float value : values) if (!Float.isFinite(value)) throw new IllegalArgumentException("camera values must be finite");
    }

    protected boolean hasModel() { return true; }
    protected Component emptyMessage() { return Component.translatable("oreui.preview.empty"); }

    protected ScreenRectangle renderBounds() {
        return new ScreenRectangle(getX() + 1, getY() + 1, Math.max(0, width - 2), Math.max(0, height - 2));
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        if (!interactive) return;
        interruptTransition();
        rotating = true;
        yawVelocity = 0;
        pitchVelocity = 0;
        lastDragNanos = System.nanoTime();
        lastInertiaNanos = lastDragNanos;
    }

    @Override
    protected void onDrag(double mouseX, double mouseY, double deltaX, double deltaY) {
        if (!rotating) return;
        long now = System.nanoTime();
        float elapsed = Math.clamp((now - lastDragNanos) / 1_000_000_000.0F, 0.004F, 0.1F);
        float yawDelta = (float) deltaX * 0.75F;
        float pitchDelta = (float) deltaY * 0.5F;
        yaw += yawDelta;
        yaw = (yaw % 360 + 360) % 360;
        pitch = Math.clamp(pitch + pitchDelta, -60, 60);
        yawVelocity = Math.clamp(yawDelta / elapsed, -540, 540);
        pitchVelocity = Math.clamp(pitchDelta / elapsed, -300, 300);
        lastDragNanos = now;
    }

    @Override
    public void onRelease(double mouseX, double mouseY) { rotating = false; }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return interactive && super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        if (!interactive || !isMouseOver(mouseX, mouseY)) return false;
        return zoom(vertical, mouseX, mouseY);
    }

    protected boolean zoom(double amount, double mouseX, double mouseY) {
        if (amount == 0) return false;
        interruptTransition();
        float oldZoom = cameraZoom;
        float newZoom = Math.clamp((float) (oldZoom * Math.exp(amount * 0.12)), 0.75F, 4.0F);
        if (zoomToCursor && oldZoom != newZoom) {
            float centerX = getX() + width / 2.0F;
            float centerY = getY() + height / 2.0F;
            offsetX = (float) (mouseX - centerX - (mouseX - centerX - offsetX) * newZoom / oldZoom);
            offsetY = (float) (mouseY - centerY - (mouseY - centerY - offsetY) * newZoom / oldZoom);
        }
        cameraZoom = newZoom;
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!interactive || !active || !visible || !isFocused()) return super.keyPressed(keyCode, scanCode, modifiers);
        int step = (modifiers & GLFW.GLFW_MOD_SHIFT) != 0 ? 10 : 5;
        if (keyCode == GLFW.GLFW_KEY_LEFT) { rotateCamera(-step, 0); return true; }
        if (keyCode == GLFW.GLFW_KEY_RIGHT) { rotateCamera(step, 0); return true; }
        if (keyCode == GLFW.GLFW_KEY_UP) { rotateCamera(0, -step); return true; }
        if (keyCode == GLFW.GLFW_KEY_DOWN) { rotateCamera(0, step); return true; }
        if (keyCode == GLFW.GLFW_KEY_HOME) { resetView(); return true; }
        if (keyCode == GLFW.GLFW_KEY_EQUAL || keyCode == GLFW.GLFW_KEY_KP_ADD) {
            zoom(1, getX() + width / 2.0, getY() + height / 2.0);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_MINUS || keyCode == GLFW.GLFW_KEY_KP_SUBTRACT) {
            zoom(-1, getX() + width / 2.0, getY() + height / 2.0);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void rotateCamera(float yawDelta, float pitchDelta) {
        interruptTransition();
        yaw = (yaw + yawDelta + 360) % 360;
        pitch = Math.clamp(pitch + pitchDelta, -60, 60);
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        updateCameraTransition();
        advanceDragInertia();
        advanceAnimationClock();
        if (background) OreUiRenderer.panel(graphics, getX(), getY(), width, height);
        if (!hasModel()) {
            graphics.drawCenteredString(Minecraft.getInstance().font,
                    emptyMessage(), getX() + width / 2,
                    getY() + height / 2 - 4, OreUiRenderer.MUTED);
            return;
        }
        ScreenRectangle bounds = renderBounds();
        graphics.enableScissor(bounds.left(), bounds.top(), bounds.right(), bounds.bottom());
        graphics.flush();
        graphics.pose().pushPose();
        try {
            graphics.pose().translate(getX() + width / 2.0F + offsetX,
                    getY() + height / 2.0F + offsetY, offsetZ);
            graphics.pose().scale(cameraZoom, cameraZoom, cameraZoom);
            graphics.pose().translate(-(getX() + width / 2.0F), -(getY() + height / 2.0F), 0);
            renderer.render(graphics, bounds, yaw, pitch, roll, mouseX, mouseY, partialTick);
        } finally {
            graphics.flush();
            graphics.pose().popPose();
            graphics.disableScissor();
        }
        if (isFocused() && active) OreUiRenderer.focus(graphics, getX(), getY(), width, height);
    }

    private void advanceDragInertia() {
        long now = System.nanoTime();
        if (lastInertiaNanos == 0) {
            lastInertiaNanos = now;
            return;
        }
        float elapsed = Math.clamp((now - lastInertiaNanos) / 1_000_000_000.0F, 0, 0.05F);
        lastInertiaNanos = now;
        if (rotating || elapsed == 0) return;
        yaw = (yaw + yawVelocity * elapsed) % 360.0F;
        if (yaw < 0) yaw += 360.0F;
        pitch = Math.clamp(pitch + pitchVelocity * elapsed, -60, 60);
        float damping = (float) Math.exp(-4.0F * elapsed);
        yawVelocity *= damping;
        pitchVelocity *= damping;
        if (Math.abs(yawVelocity) < 0.25F) yawVelocity = 0;
        if (Math.abs(pitchVelocity) < 0.25F) pitchVelocity = 0;
    }

    protected final void advanceAnimationClock() {
        long now = System.nanoTime();
        if (!animationRunning) {
            lastAnimationNanos = now;
            animationRemainderNanos = 0;
            return;
        }
        if (lastAnimationNanos == 0) {
            lastAnimationNanos = now;
            onAnimationTicks(0, 0);
            return;
        }
        long elapsed = now - lastAnimationNanos;
        lastAnimationNanos = now;
        if (elapsed <= 0 || elapsed > 250_000_000L) {
            animationRemainderNanos = 0;
            onAnimationTicks(0, 0);
            return;
        }
        animationSeconds += elapsed / 1_000_000_000.0;
        animationRemainderNanos += elapsed;
        int ticks = (int) (animationRemainderNanos / 50_000_000L);
        animationRemainderNanos %= 50_000_000L;
        onAnimationTicks(ticks, animationRemainderNanos / 50_000_000.0F);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
