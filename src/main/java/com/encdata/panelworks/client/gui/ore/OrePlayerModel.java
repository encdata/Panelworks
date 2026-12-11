package com.encdata.panelworks.client.gui.ore;

import java.util.Objects;
import java.util.List;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;

public record OrePlayerModel(ModelPart root, PlayerModel<LivingEntity> model, List<ModelPart> parts) {
    public OrePlayerModel(ModelPart root, PlayerModel<LivingEntity> model) {
        this(root, model, root.getAllParts().toList());
    }

    public OrePlayerModel {
        Objects.requireNonNull(root);
        Objects.requireNonNull(model);
        parts = List.copyOf(parts);
    }

    public static OrePlayerModel bake(EntityModelSet models, OrePlayerAppearance.Geometry geometry) {
        boolean slim = geometry == OrePlayerAppearance.Geometry.SLIM;
        ModelPart root = models.bakeLayer(slim ? ModelLayers.PLAYER_SLIM : ModelLayers.PLAYER);
        return new OrePlayerModel(root, new PlayerModel<>(root, slim));
    }
}
