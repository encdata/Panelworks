package com.encdata.panelworks.client.gui.ore;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

public record OrePlayerRenderContext(PlayerModel<?> model, PoseStack pose, MultiBufferSource buffers,
                                     OrePlayerAppearance appearance, OrePlayerPose playerPose, int packedLight) {
    public void renderSkinLayer(ResourceLocation texture, int tint) {
        model.renderToBuffer(pose, buffers.getBuffer(RenderType.entityCutoutNoCull(texture)),
                packedLight, OverlayTexture.NO_OVERLAY, tint);
    }
}
