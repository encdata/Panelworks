package com.encdata.panelworks.client.gui.ore;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.resources.ResourceLocation;

public final class OrePreviewTexture implements AutoCloseable {
    private final TextureManager manager;
    private final ResourceLocation location;
    private boolean closed;

    private OrePreviewTexture(TextureManager manager, ResourceLocation location) {
        this.manager = manager;
        this.location = location;
    }

    public static OrePreviewTexture register(NativeImage image) {
        RenderSystem.assertOnRenderThread();
        Objects.requireNonNull(image);
        if (image.getWidth() != 64 || image.getHeight() != 64) {
            throw new IllegalArgumentException("player preview skins must be 64 by 64 pixels");
        }
        TextureManager manager = Minecraft.getInstance().getTextureManager();
        DynamicTexture texture;
        try {
            texture = new DynamicTexture(image);
        } catch (RuntimeException | Error exception) {
            image.close();
            throw exception;
        }
        try {
            return new OrePreviewTexture(manager, manager.register("panelworks_preview_skin", texture));
        } catch (RuntimeException | Error exception) {
            texture.close();
            throw exception;
        }
    }

    public ResourceLocation location() {
        if (closed) throw new IllegalStateException("player preview texture is closed");
        return location;
    }

    public boolean isClosed() { return closed; }

    @Override
    public void close() {
        RenderSystem.assertOnRenderThread();
        if (closed) return;
        closed = true;
        manager.release(location);
    }
}
