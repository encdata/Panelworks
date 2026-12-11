package com.encdata.panelworks.client.gui.ore;

import net.minecraft.client.model.geom.EntityModelSet;

@FunctionalInterface
public interface OrePlayerModelFactory {
    OrePlayerModel create(EntityModelSet models, OrePlayerAppearance.Geometry geometry);
}
