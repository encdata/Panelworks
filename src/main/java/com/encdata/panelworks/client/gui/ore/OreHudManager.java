package com.encdata.panelworks.client.gui.ore;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.client.InputType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import org.lwjgl.glfw.GLFW;

public final class OreHudManager {
    private static final Map<ResourceLocation, OreHudLayer> LAYERS = new LinkedHashMap<>();
    private static final Set<ResourceLocation> EVENT_LAYERS = new HashSet<>();
    private static final OreHudInputGuard inputGuard = new OreHudInputGuard();
    private static KeyMapping interactionKey;
    private static OreHudLayer activeLayer;
    private static boolean restoreMouse;
    private static Object lastLevel;
    private static double previousMouseX;
    private static double previousMouseY;

    private OreHudManager() {}

    public static synchronized void register(OreHudLayer layer) {
        Objects.requireNonNull(layer);
        if (LAYERS.putIfAbsent(layer.id(), layer) != null) {
            throw new IllegalArgumentException("hud id already registered " + layer.id());
        }
    }

    public static void register(RegisterGuiLayersEvent event, OreHudLayer layer) {
        register(layer);
        registerOn(event, layer, null, true);
    }

    public static void registerAbove(RegisterGuiLayersEvent event, ResourceLocation after, OreHudLayer layer) {
        register(layer);
        registerOn(event, layer, after, true);
    }

    public static void registerBelow(RegisterGuiLayersEvent event, ResourceLocation before, OreHudLayer layer) {
        register(layer);
        registerOn(event, layer, before, false);
    }

    static void registerPending(RegisterGuiLayersEvent event) {
        List<OreHudLayer> layers;
        synchronized (OreHudManager.class) {
            layers = new ArrayList<>(LAYERS.values());
        }
        for (OreHudLayer layer : layers) {
            registerOn(event, layer, null, true);
        }
    }

    private static void registerOn(RegisterGuiLayersEvent event, OreHudLayer layer,
                                   ResourceLocation relativeTo, boolean above) {
        synchronized (EVENT_LAYERS) {
            if (EVENT_LAYERS.contains(layer.id())) return;
            LayeredDraw.Layer renderer = (graphics, delta) -> draw(layer, graphics, delta);
            if (relativeTo == null) {
                if (above) event.registerAboveAll(layer.id(), renderer);
                else event.registerBelowAll(layer.id(), renderer);
            } else if (above) event.registerAbove(relativeTo, layer.id(), renderer);
            else event.registerBelow(relativeTo, layer.id(), renderer);
            EVENT_LAYERS.add(layer.id());
        }
    }

    static void registerInteractionKey(RegisterKeyMappingsEvent event) {
        interactionKey = new KeyMapping("key.panelworks.hud_interact", GLFW.GLFW_KEY_F7,
                "key.categories.panelworks");
        event.register(interactionKey);
    }

    public static synchronized OreHudLayer find(ResourceLocation id) { return LAYERS.get(id); }
    public static boolean isInteracting() { return activeLayer != null; }

    public static boolean startInteraction(ResourceLocation id) {
        Minecraft minecraft = Minecraft.getInstance();
        OreHudLayer layer = find(id);
        if (layer == null || !layer.canInteract(context(minecraft))) return false;
        stopInteraction();
        activeLayer = layer;
        restoreMouse = minecraft.mouseHandler.isMouseGrabbed();
        KeyMapping.releaseAll();
        minecraft.mouseHandler.releaseMouse();
        previousMouseX = guiX(minecraft);
        previousMouseY = guiY(minecraft);
        return true;
    }

    public static void stopInteraction() {
        if (activeLayer == null) return;
        activeLayer.host().cancel();
        activeLayer = null;
        KeyMapping.releaseAll();
        Minecraft minecraft = Minecraft.getInstance();
        if (restoreMouse && minecraft.screen == null && minecraft.level != null
                && minecraft.isWindowActive() && minecraft.getOverlay() == null) {
            minecraft.mouseHandler.grabMouse();
        }
        restoreMouse = false;
        KeyMapping.releaseAll();
    }

    static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        if (lastLevel != minecraft.level) {
            stopInteraction();
            inputGuard.clear();
            lastLevel = minecraft.level;
        }
        if (!minecraft.isWindowActive()) inputGuard.clear();
        if (activeLayer != null && !activeLayer.canInteract(context(minecraft))) stopInteraction();
    }

    static void screenOpening() { stopInteraction(); }

    private static void draw(OreHudLayer layer, GuiGraphics graphics, DeltaTracker delta) {
        Minecraft minecraft = Minecraft.getInstance();
        if (activeLayer != null && !activeLayer.canInteract(context(minecraft))) stopInteraction();
        int mouseX = (int) guiX(minecraft);
        int mouseY = (int) guiY(minecraft);
        layer.render(graphics, delta, context(minecraft), activeLayer == layer, mouseX, mouseY);
    }

    public static boolean key(long window, int key, int scan, int action, int modifiers) {
        Minecraft minecraft = Minecraft.getInstance();
        if (window != minecraft.getWindow().getWindow()) return false;
        if (activeLayer == null && !isInteractionKey(key, scan)) {
            return inputGuard.suppressAfterExit(key, action) && minecraft.screen == null;
        }
        boolean toggle = interactionKey != null && interactionKey.matches(key, scan)
                && action == GLFW.GLFW_PRESS && !context(minecraft).screenOpen();
        if (toggle) {
            if (activeLayer != null) {
                inputGuard.consumed(key, action);
                stopInteraction();
                return true;
            } else {
                OreHudLayer[] layers;
                synchronized (OreHudManager.class) {
                    layers = LAYERS.values().toArray(OreHudLayer[]::new);
                }
                for (int index = layers.length - 1; index >= 0; index--) {
                    if (startInteraction(layers[index].id())) break;
                }
            }
            if (activeLayer != null) {
                inputGuard.consumed(key, action);
                return true;
            }
            return false;
        }
        if (activeLayer != null && !activeLayer.canInteract(context(minecraft))) stopInteraction();
        if (activeLayer == null) {
            return inputGuard.suppressAfterExit(key, action) && minecraft.screen == null;
        }
        if (key == GLFW.GLFW_KEY_F1) { stopInteraction(); return false; }
        if (key == GLFW.GLFW_KEY_F2) return false;
        inputGuard.consumed(key, action);
        if (action == GLFW.GLFW_RELEASE) activeLayer.host().keyReleased(key, scan, modifiers);
        else {
            minecraft.setLastInputType(key == GLFW.GLFW_KEY_TAB ? InputType.KEYBOARD_TAB : InputType.KEYBOARD_ARROW);
            if (key == GLFW.GLFW_KEY_ESCAPE) stopInteraction();
            else activeLayer.host().keyPressed(key, scan, modifiers);
        }
        return true;
    }

    private static boolean isInteractionKey(int key, int scan) {
        return interactionKey != null && interactionKey.matches(key, scan);
    }

    public static boolean character(long window, int codepoint, int modifiers) {
        if (activeLayer == null) return false;
        Minecraft minecraft = Minecraft.getInstance();
        if (window != minecraft.getWindow().getWindow()) return false;
        if (Character.isValidCodePoint(codepoint)) {
            for (char character : Character.toChars(codepoint)) activeLayer.host().charTyped(character, modifiers);
        }
        return true;
    }

    public static boolean mouseButton(long window, int button, int action, int modifiers) {
        if (activeLayer == null) return false;
        Minecraft minecraft = Minecraft.getInstance();
        if (window != minecraft.getWindow().getWindow()) return false;
        double x = guiX(minecraft), y = guiY(minecraft);
        if (action == GLFW.GLFW_RELEASE) activeLayer.host().mouseReleased(x, y, button);
        else activeLayer.host().mouseClicked(x, y, button);
        return true;
    }

    public static boolean scroll(long window, double horizontal, double vertical) {
        if (activeLayer == null) return false;
        Minecraft minecraft = Minecraft.getInstance();
        if (window != minecraft.getWindow().getWindow()) return false;
        activeLayer.host().mouseScrolled(guiX(minecraft), guiY(minecraft), horizontal, vertical);
        return true;
    }

    public static void move(long window, double x, double y) {
        if (activeLayer == null) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (window != minecraft.getWindow().getWindow()) return;
        double scaledX = x * minecraft.getWindow().getGuiScaledWidth() / minecraft.getWindow().getScreenWidth();
        double scaledY = y * minecraft.getWindow().getGuiScaledHeight() / minecraft.getWindow().getScreenHeight();
        activeLayer.host().mouseMoved(scaledX, scaledY, scaledX - previousMouseX, scaledY - previousMouseY);
        previousMouseX = scaledX;
        previousMouseY = scaledY;
    }

    private static OreHudContext context(Minecraft minecraft) {
        Screen screen = minecraft.screen;
        OreHudScreen type = screen == null ? OreHudScreen.NONE
                : screen instanceof ChatScreen ? OreHudScreen.CHAT
                : screen instanceof AbstractContainerScreen<?> ? OreHudScreen.INVENTORY
                : screen instanceof PauseScreen ? OreHudScreen.PAUSE_MENU
                : screen instanceof TitleScreen ? OreHudScreen.MAIN_MENU : OreHudScreen.OTHER;
        return new OreHudContext(minecraft.level != null && minecraft.player != null,
                screen != null, minecraft.options.hideGui, minecraft.player != null && minecraft.player.isSpectator(),
                minecraft.isWindowActive(), minecraft.getOverlay() != null, type);
    }

    private static double guiX(Minecraft minecraft) {
        return minecraft.mouseHandler.xpos() * minecraft.getWindow().getGuiScaledWidth()
                / minecraft.getWindow().getScreenWidth();
    }

    private static double guiY(Minecraft minecraft) {
        return minecraft.mouseHandler.ypos() * minecraft.getWindow().getGuiScaledHeight()
                / minecraft.getWindow().getScreenHeight();
    }
}
