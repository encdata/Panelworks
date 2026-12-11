package com.encdata.panelworks.client.gui.ore;

import com.mojang.math.Axis;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

public final class OreBlockPreview extends OreModelPreview {
    private BlockState state;
    private float modelScale = 1;

    public OreBlockPreview(int x, int y, int width, int height, BlockState state) {
        super(x, y, width, height, Objects.requireNonNull(state).getBlock().getName(),
                (graphics, bounds, yaw, pitch, roll, mouseX, mouseY, partial) -> {});
        this.state = state;
        setModelRenderer(this::renderModel);
        setRotation(-25, 35);
    }

    public void setBlockState(BlockState state) {
        this.state = Objects.requireNonNull(state);
        setMessage(state.getBlock().getName());
    }
    public BlockState getBlockState() { return state; }
    public void setModelScale(float scale) {
        if (!Float.isFinite(scale) || scale <= 0) throw new IllegalArgumentException("model scale must be positive");
        modelScale = scale;
    }

    @Override
    protected boolean hasModel() { return !state.isAir(); }

    private void renderModel(GuiGraphics graphics, ScreenRectangle bounds, float yaw, float pitch, float roll,
                             int mouseX, int mouseY, float partialTick) {
        if (state.isAir()) return;
        float fit = Math.max(1, Math.min(bounds.width(), bounds.height()) - 16) * 0.6F * modelScale;
        var pose = graphics.pose();
        pose.pushPose();
        try {
            pose.translate(bounds.left() + bounds.width() / 2.0F, bounds.top() + bounds.height() / 2.0F, 150);
            pose.scale(fit, -fit, fit);
            pose.mulPose(Axis.XP.rotationDegrees(pitch));
            pose.mulPose(Axis.YP.rotationDegrees(yaw));
            pose.mulPose(Axis.ZP.rotationDegrees(roll));
            pose.translate(-0.5F, -0.5F, -0.5F);
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, pose, graphics.bufferSource(),
                    LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ModelData.EMPTY, null);
        } finally {
            pose.popPose();
        }
    }
}
