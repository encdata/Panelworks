package com.encdata.panelworks.client.gui.ore.input;

import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import org.joml.Quaternionf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityRenderDispatcher.class)
public interface OreEntityRenderDispatcherAccessor {
    @Accessor("cameraOrientation") Quaternionf panelworks$getCameraOrientation();
    @Accessor("cameraOrientation") void panelworks$setCameraOrientation(Quaternionf orientation);
    @Accessor("shouldRenderShadow") boolean panelworks$getRenderShadow();
    @Accessor("shouldRenderShadow") void panelworks$setRenderShadow(boolean enabled);
    @Accessor("renderHitBoxes") boolean panelworks$getRenderHitBoxes();
    @Accessor("renderHitBoxes") void panelworks$setRenderHitBoxes(boolean enabled);
}
