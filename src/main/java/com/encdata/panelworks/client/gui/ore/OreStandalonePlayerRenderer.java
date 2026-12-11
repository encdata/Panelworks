package com.encdata.panelworks.client.gui.ore;

import com.mojang.math.Axis;
import com.mojang.blaze3d.platform.Lighting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

final class OreStandalonePlayerRenderer {
    private EntityModelSet bakedFrom;
    private OrePlayerModel model;
    private OrePlayerAppearance.Geometry geometry;
    private OrePlayerModelFactory factory;
    private long bakedGeneration = -1;

    void setFactory(OrePlayerModelFactory factory) {
        this.factory = factory;
        model = null;
        bakedFrom = null;
        geometry = null;
        bakedGeneration = -1;
    }

    void render(GuiGraphics graphics, ScreenRectangle bounds, OrePlayerAppearance appearance,
                float yaw, float pitch, float roll, float scale, OrePlayerPose playerPose,
                BiConsumer<PlayerModel<?>, OrePlayerPose> poseModifier,
                Consumer<OrePlayerRenderContext> layer) {
        Minecraft minecraft = Minecraft.getInstance();
        OrePlayerModel holder = model(minecraft.getEntityModels(), appearance.geometry());
        PlayerModel<?> playerModel = holder.model();
        for (var part : holder.parts()) {
            part.resetPose();
            part.visible = true;
            part.skipDraw = false;
        }
        playerModel.young = false;
        playerModel.riding = false;
        playerModel.attackTime = playerPose.swingProgress();
        playerModel.crouching = playerPose.crouching();
        playerModel.swimAmount = 0;
        playerModel.leftArmPose = playerModel.rightArmPose = HumanoidModel.ArmPose.EMPTY;
        float age = (float) (playerPose.seconds() * 20.0);
        playerModel.head.xRot = playerPose.lookPitch() * Mth.DEG_TO_RAD;
        playerModel.head.yRot = playerPose.lookYaw() * Mth.DEG_TO_RAD;
        if (playerPose.walking()) {
            playerModel.rightArm.xRot = Mth.cos(age * 0.6662F + Mth.PI) * 0.6F;
            playerModel.leftArm.xRot = Mth.cos(age * 0.6662F) * 0.6F;
            playerModel.rightLeg.xRot = Mth.cos(age * 0.6662F) * 0.84F;
            playerModel.leftLeg.xRot = Mth.cos(age * 0.6662F + Mth.PI) * 0.84F;
        }
        playerModel.rightArm.zRot += Mth.cos(age * 0.09F) * 0.05F + 0.05F;
        playerModel.leftArm.zRot -= Mth.cos(age * 0.09F) * 0.05F + 0.05F;
        playerModel.rightArm.xRot += Mth.sin(age * 0.067F) * 0.05F;
        playerModel.leftArm.xRot -= Mth.sin(age * 0.067F) * 0.05F;
        if (playerPose.crouching()) {
            playerModel.body.xRot = 0.5F;
            playerModel.rightArm.xRot += 0.4F;
            playerModel.leftArm.xRot += 0.4F;
            playerModel.rightLeg.z = playerModel.leftLeg.z = 4;
            playerModel.rightLeg.y = playerModel.leftLeg.y = 12.2F;
            playerModel.head.y = 4.2F;
            playerModel.body.y = 3.2F;
            playerModel.leftArm.y += 3.2F;
            playerModel.rightArm.y += 3.2F;
        }
        if (playerPose.swingProgress() > 0) {
            var arm = playerPose.swingArm() == HumanoidArm.LEFT ? playerModel.leftArm : playerModel.rightArm;
            arm.xRot -= Mth.sin(Mth.sqrt(playerPose.swingProgress()) * Mth.PI) * 1.2F;
            arm.zRot += Mth.sin(playerPose.swingProgress() * Mth.PI) * -0.4F;
        }
        poseModifier.accept(playerModel, playerPose);
        playerModel.hat.visible = appearance.layers().hat();
        playerModel.jacket.visible = appearance.layers().jacket();
        playerModel.leftSleeve.visible = appearance.layers().leftSleeve();
        playerModel.rightSleeve.visible = appearance.layers().rightSleeve();
        playerModel.leftPants.visible = appearance.layers().leftPants();
        playerModel.rightPants.visible = appearance.layers().rightPants();
        playerModel.hat.copyFrom(playerModel.head);
        playerModel.jacket.copyFrom(playerModel.body);
        playerModel.leftSleeve.copyFrom(playerModel.leftArm);
        playerModel.rightSleeve.copyFrom(playerModel.rightArm);
        playerModel.leftPants.copyFrom(playerModel.leftLeg);
        playerModel.rightPants.copyFrom(playerModel.rightLeg);

        float fit = Math.max(1, Math.min(bounds.height(), bounds.width() * 2)) * scale;
        var pose = graphics.pose();
        Lighting.setupForEntityInInventory();
        pose.pushPose();
        try {
            pose.translate(bounds.left() + bounds.width() / 2.0F, bounds.top() + bounds.height() / 2.0F, 150);
            pose.mulPose(Axis.YP.rotationDegrees(180 + yaw));
            pose.mulPose(Axis.XP.rotationDegrees(pitch));
            pose.mulPose(Axis.ZP.rotationDegrees(roll));
            pose.scale(-fit, -fit, fit);
            pose.translate(0, -0.5F, 0);
            var consumer = graphics.bufferSource().getBuffer(RenderType.entityCutoutNoCull(appearance.texture()));
            playerModel.renderToBuffer(pose, consumer, LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xFFFFFFFF);
            graphics.flush();
            layer.accept(new OrePlayerRenderContext(playerModel, pose, graphics.bufferSource(), appearance,
                    playerPose, LightTexture.FULL_BRIGHT));
        } finally {
            pose.popPose();
            Lighting.setupFor3DItems();
        }
    }

    private OrePlayerModel model(EntityModelSet modelSet, OrePlayerAppearance.Geometry requestedGeometry) {
        long generation = OrePreviewResources.generation();
        if (model == null || bakedFrom != modelSet || geometry != requestedGeometry || bakedGeneration != generation) {
            if (factory == null) {
                model = OrePlayerModel.bake(modelSet, requestedGeometry);
            } else {
                model = Objects.requireNonNull(factory.create(modelSet, requestedGeometry));
            }
            bakedFrom = modelSet;
            geometry = requestedGeometry;
            bakedGeneration = generation;
        }
        return model;
    }
}
