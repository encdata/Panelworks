package com.encdata.panelworks.client.gui.ore;

import net.minecraft.world.entity.HumanoidArm;

public record OrePlayerPose(double seconds, boolean walking, boolean crouching, float lookYaw,
                            float lookPitch, HumanoidArm swingArm, float swingProgress) {}
