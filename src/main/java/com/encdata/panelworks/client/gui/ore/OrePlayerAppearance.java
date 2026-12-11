package com.encdata.panelworks.client.gui.ore;

import java.util.Objects;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;

public record OrePlayerAppearance(ResourceLocation texture, Geometry geometry, Layers layers) {
    public enum Geometry { CLASSIC, SLIM }

    public record Layers(boolean hat, boolean jacket, boolean leftSleeve, boolean rightSleeve,
                         boolean leftPants, boolean rightPants) {
        public static final Layers ALL = new Layers(true, true, true, true, true, true);
    }

    public OrePlayerAppearance {
        Objects.requireNonNull(texture);
        Objects.requireNonNull(geometry);
        Objects.requireNonNull(layers);
    }

    public OrePlayerAppearance(ResourceLocation texture, Geometry geometry) {
        this(texture, geometry, Layers.ALL);
    }

    public static OrePlayerAppearance defaultSkin() {
        return new OrePlayerAppearance(DefaultPlayerSkin.getDefaultTexture(), Geometry.CLASSIC);
    }

    public static OrePlayerAppearance from(AbstractClientPlayer player) {
        PlayerSkin skin = Objects.requireNonNull(player).getSkin();
        Geometry geometry = skin.model() == PlayerSkin.Model.SLIM ? Geometry.SLIM : Geometry.CLASSIC;
        return new OrePlayerAppearance(skin.texture(), geometry);
    }
}
