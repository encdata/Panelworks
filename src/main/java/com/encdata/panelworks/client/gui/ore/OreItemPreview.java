package com.encdata.panelworks.client.gui.ore;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.math.Axis;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class OreItemPreview extends OreModelPreview {
    private ItemStack stack;
    private ItemDisplayContext displayContext = ItemDisplayContext.GROUND;
    private boolean floating;
    private float bobAmplitude = 3;
    private float bobSpeed = 0.5F;
    private float rotationSpeed = 30;
    private float modelScale = 1;

    public OreItemPreview(int x, int y, int width, int height, ItemStack stack) {
        super(x, y, width, height, Objects.requireNonNull(stack).getHoverName(),
                (graphics, bounds, yaw, pitch, roll, mouseX, mouseY, partial) -> {});
        this.stack = stack.copy();
        setModelRenderer(this::renderModel);
        setRotation(20, 35);
    }

    public void setItem(ItemStack item) {
        stack = Objects.requireNonNull(item).copy();
        setMessage(stack.getHoverName());
    }
    public ItemStack getItem() { return stack.copy(); }
    public void setDisplayContext(ItemDisplayContext context) { displayContext = Objects.requireNonNull(context); }
    public ItemDisplayContext getDisplayContext() { return displayContext; }
    public void setFloating(boolean enabled) { floating = enabled; }
    public boolean isFloating() { return floating; }
    public void setBobAmplitude(float pixels) { bobAmplitude = nonnegative(pixels); }
    public void setBobSpeed(float cyclesPerSecond) { bobSpeed = nonnegative(cyclesPerSecond); }
    public void setRotationSpeed(float degreesPerSecond) { rotationSpeed = finite(degreesPerSecond); }
    public void setModelScale(float scale) {
        if (finite(scale) <= 0) throw new IllegalArgumentException("model scale must be positive");
        modelScale = scale;
    }

    @Override
    protected boolean hasModel() { return !stack.isEmpty(); }

    private void renderModel(GuiGraphics graphics, ScreenRectangle bounds, float yaw, float pitch, float roll,
                             int mouseX, int mouseY, float partialTick) {
        if (stack.isEmpty()) return;
        Minecraft minecraft = Minecraft.getInstance();
        BakedModel model = minecraft.getItemRenderer().getModel(stack, minecraft.level, null, 0);
        var transform = model.getTransforms().getTransform(displayContext);
        float itemScale = Math.max(Math.abs(transform.scale.x()),
                Math.max(Math.abs(transform.scale.y()), Math.abs(transform.scale.z())));
        float fit = Math.max(1, Math.min(bounds.width(), bounds.height()) - 16) * 0.6F
                / Math.max(0.01F, itemScale) * modelScale;
        double seconds = animationSeconds();
        float bob = floating ? (float) Math.sin(seconds * bobSpeed * Math.PI * 2) * bobAmplitude : 0;
        float spin = floating ? (float) (seconds * rotationSpeed % 360.0) : 0;
        var pose = graphics.pose();
        pose.pushPose();
        try {
            pose.translate(bounds.left() + bounds.width() / 2.0F, bounds.top() + bounds.height() / 2.0F + bob, 150);
            pose.scale(fit, -fit, fit);
            pose.mulPose(Axis.XP.rotationDegrees(pitch));
            pose.mulPose(Axis.YP.rotationDegrees(yaw + spin));
            pose.mulPose(Axis.ZP.rotationDegrees(roll));
            pose.translate(-transform.translation.x(), -transform.translation.y(), -transform.translation.z());
            if (!model.usesBlockLight()) Lighting.setupForFlatItems();
            minecraft.getItemRenderer().render(stack, displayContext, false, pose, graphics.bufferSource(),
                    LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, model);
        } finally {
            Lighting.setupFor3DItems();
            pose.popPose();
        }
    }

    private static float nonnegative(float value) {
        if (!Float.isFinite(value) || value < 0) throw new IllegalArgumentException("value must be finite and nonnegative");
        return value;
    }

    private static float finite(float value) {
        if (!Float.isFinite(value)) throw new IllegalArgumentException("value must be finite");
        return value;
    }
}
